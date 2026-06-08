package com.todoapp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.stream.Collectors;

import static com.todoapp.CustomComponents.*;

public class TodoApp extends JFrame {

    private final TodoManager todoManager;
    private final JPanel listContainer;
    private final ModernTextField inputField;
    private final JLabel statsLabel;
    private String currentFilter = "ALL"; // ALL, ACTIVE, COMPLETED

    // Filter Button variables to toggle visual active state
    private ModernButton filterAllBtn;
    private ModernButton filterActiveBtn;
    private ModernButton filterCompletedBtn;

    public TodoApp() {
        todoManager = new TodoManager();

        // Frame Setup
        setTitle("TaskFlow - Swing ToDo App");
        setSize(480, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout());

        // Header Panel (North)
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(COLOR_BG);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 24, 15, 24));

        // Title and Stats Row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setBackground(COLOR_BG);

        JPanel titleTextPanel = new JPanel();
        titleTextPanel.setLayout(new BoxLayout(titleTextPanel, BoxLayout.Y_AXIS));
        titleTextPanel.setBackground(COLOR_BG);

        JLabel titleLabel = new JLabel("TaskFlow");
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(COLOR_TEXT_PRIMARY);

        statsLabel = new JLabel("0 of 0 tasks completed");
        statsLabel.setFont(FONT_SUBTITLE);
        statsLabel.setForeground(COLOR_TEXT_MUTED);

        titleTextPanel.add(titleLabel);
        titleTextPanel.add(Box.createRigidArea(new Dimension(0, 4)));
        titleTextPanel.add(statsLabel);

        // Clear Completed Button
        ModernButton clearBtn = new ModernButton(
                "Clear Completed",
                COLOR_CARD_BG,
                COLOR_BORDER,
                COLOR_TEXT_MUTED
        );
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        clearBtn.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        clearBtn.addActionListener(e -> {
            int completedCount = (int) todoManager.getTodos().stream().filter(TodoItem::isCompleted).count();
            if (completedCount > 0) {
                todoManager.clearCompleted();
            }
        });

        titleRow.add(titleTextPanel, BorderLayout.CENTER);
        titleRow.add(clearBtn, BorderLayout.EAST);
        headerPanel.add(titleRow);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 16)));

        // Filter Bar
        JPanel filterBar = new JPanel(new GridLayout(1, 3, 8, 0));
        filterBar.setBackground(COLOR_BG);

        filterAllBtn = new ModernButton("All", COLOR_PRIMARY, COLOR_PRIMARY_HOVER, COLOR_TEXT_PRIMARY);
        filterActiveBtn = new ModernButton("Active", COLOR_CARD_BG, COLOR_BORDER, COLOR_TEXT_MUTED);
        filterCompletedBtn = new ModernButton("Completed", COLOR_CARD_BG, COLOR_BORDER, COLOR_TEXT_MUTED);

        filterAllBtn.addActionListener(e -> setFilter("ALL"));
        filterActiveBtn.addActionListener(e -> setFilter("ACTIVE"));
        filterCompletedBtn.addActionListener(e -> setFilter("COMPLETED"));

        filterBar.add(filterAllBtn);
        filterBar.add(filterActiveBtn);
        filterBar.add(filterCompletedBtn);
        headerPanel.add(filterBar);

        add(headerPanel, BorderLayout.NORTH);

        // Task List Container Scrollable (Center)
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(COLOR_BG);
        listContainer.setBorder(BorderFactory.createEmptyBorder(5, 24, 15, 24));

        JScrollPane scrollPane = new JScrollPane(listContainer);
        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);
        scrollPane.setBackground(COLOR_BG);
        scrollPane.getViewport().setBackground(COLOR_BG);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scrollPane.getVerticalScrollBar().setUnitIncrement(12);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollPane, BorderLayout.CENTER);

        // Input Panel (South)
        JPanel inputContainer = new JPanel(new BorderLayout(10, 0));
        inputContainer.setBackground(COLOR_BG);
        inputContainer.setBorder(BorderFactory.createEmptyBorder(15, 24, 20, 24));

        inputField = new ModernTextField("Add a new task...", 20);
        ModernButton addBtn = new ModernButton("+ Add Task", COLOR_PRIMARY, COLOR_PRIMARY_HOVER, COLOR_TEXT_PRIMARY);

        // Add action triggers
        ActionListener addAction = e -> handleAddTask();
        addBtn.addActionListener(addAction);
        inputField.addActionListener(addAction);

        inputContainer.add(inputField, BorderLayout.CENTER);
        inputContainer.add(addBtn, BorderLayout.EAST);
        add(inputContainer, BorderLayout.SOUTH);

        // Register listener for list updates
        todoManager.addListener(() -> {
            refreshTaskList();
            refreshStats();
        });

        // Initial paint
        refreshTaskList();
        refreshStats();
    }

    private void handleAddTask() {
        String text = inputField.getText().trim();
        if (!text.isEmpty()) {
            todoManager.addTodo(text);
            inputField.setText("");
            inputField.requestFocusInWindow();
        }
    }

    private void setFilter(String filter) {
        this.currentFilter = filter;
        
        // Update button colors based on active filter
        updateFilterButton(filterAllBtn, "ALL".equals(filter));
        updateFilterButton(filterActiveBtn, "ACTIVE".equals(filter));
        updateFilterButton(filterCompletedBtn, "COMPLETED".equals(filter));
        
        refreshTaskList();
    }

    private void updateFilterButton(ModernButton button, boolean isActive) {
        if (isActive) {
            button.setBackground(COLOR_PRIMARY);
            button.setForeground(COLOR_TEXT_PRIMARY);
        } else {
            button.setBackground(COLOR_CARD_BG);
            button.setForeground(COLOR_TEXT_MUTED);
        }
        button.repaint();
    }

    private void refreshStats() {
        List<TodoItem> all = todoManager.getTodos();
        int total = all.size();
        int completed = (int) all.stream().filter(TodoItem::isCompleted).count();
        statsLabel.setText(String.format("%d of %d tasks completed", completed, total));
    }

    private void refreshTaskList() {
        listContainer.removeAll();

        List<TodoItem> filteredList = todoManager.getTodos().stream()
                .filter(item -> {
                    if ("ACTIVE".equals(currentFilter)) return !item.isCompleted();
                    if ("COMPLETED".equals(currentFilter)) return item.isCompleted();
                    return true;
                })
                .collect(Collectors.toList());

        if (filteredList.isEmpty()) {
            // Display empty state
            showEmptyState();
        } else {
            for (TodoItem item : filteredList) {
                listContainer.add(createTaskRowPanel(item));
                listContainer.add(Box.createRigidArea(new Dimension(0, 10)));
            }
            // Vertical glue forces items to stack neatly at the top
            listContainer.add(Box.createVerticalGlue());
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private void showEmptyState() {
        JPanel emptyPanel = new JPanel();
        emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
        emptyPanel.setBackground(COLOR_BG);
        emptyPanel.setBorder(BorderFactory.createEmptyBorder(60, 20, 20, 20));

        JLabel iconLabel = new JLabel("✨");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String message;
        if ("ACTIVE".equals(currentFilter)) {
            message = "No active tasks! Clean slate.";
        } else if ("COMPLETED".equals(currentFilter)) {
            message = "No completed tasks yet.";
        } else {
            message = "All done! Enjoy your day.";
        }

        JLabel textLabel = new JLabel(message);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        textLabel.setForeground(COLOR_TEXT_MUTED);
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subLabel = new JLabel("Use the input bar below to plan your next task.");
        subLabel.setFont(FONT_SUBTITLE);
        subLabel.setForeground(new Color(0x6B, 0x72, 0x80)); // even more muted
        subLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        emptyPanel.add(iconLabel);
        emptyPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        emptyPanel.add(textLabel);
        emptyPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        emptyPanel.add(subLabel);

        listContainer.add(emptyPanel);
        listContainer.add(Box.createVerticalGlue());
    }

    private JPanel createTaskRowPanel(TodoItem item) {
        RoundedPanel rowPanel = new RoundedPanel(12, COLOR_CARD_BG);
        rowPanel.setBorderColor(COLOR_BORDER);
        rowPanel.setLayout(new BorderLayout(14, 0));
        rowPanel.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        // Checkbox (Left)
        ModernCheckBox checkBox = new ModernCheckBox(item.isCompleted(), () -> {
            todoManager.toggleTodo(item.getId());
        });
        
        // Label (Center)
        JLabel taskLabel = new JLabel();
        taskLabel.setFont(item.isCompleted() ? FONT_BODY_COMPLETED : FONT_BODY);
        
        if (item.isCompleted()) {
            taskLabel.setText("<html><s>" + escapeHtml(item.getTitle()) + "</s></html>");
            taskLabel.setForeground(COLOR_TEXT_COMPLETED);
        } else {
            taskLabel.setText(item.getTitle());
            taskLabel.setForeground(COLOR_TEXT_PRIMARY);
        }

        // Delete Button (Right)
        JButton deleteBtn = new JButton("✕"); // Unicode Multiplication Sign
        deleteBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        deleteBtn.setForeground(COLOR_TEXT_MUTED);
        deleteBtn.setOpaque(false);
        deleteBtn.setContentAreaFilled(false);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorderPainted(false);
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteBtn.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        
        deleteBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                deleteBtn.setForeground(COLOR_DANGER);
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                deleteBtn.setForeground(COLOR_TEXT_MUTED);
            }
        });
        deleteBtn.addActionListener(e -> todoManager.deleteTodo(item.getId()));

        JPanel leftGroup = new JPanel(new BorderLayout(12, 0));
        leftGroup.setBackground(COLOR_CARD_BG);
        leftGroup.add(checkBox, BorderLayout.WEST);
        leftGroup.add(taskLabel, BorderLayout.CENTER);

        rowPanel.add(leftGroup, BorderLayout.CENTER);
        rowPanel.add(deleteBtn, BorderLayout.EAST);

        return rowPanel;
    }

    private String escapeHtml(String val) {
        if (val == null) return "";
        return val.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#x27;");
    }

    public static void main(String[] args) {
        // Run UI initialization on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            // Use System L&F for basic framework setup, but custom colors and drawing are overridden
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}

            TodoApp app = new TodoApp();
            app.setVisible(true);
        });
    }
}
