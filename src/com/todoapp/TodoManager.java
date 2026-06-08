package com.todoapp;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class TodoManager {
    private static final String DATA_FILE = "tasks.txt";
    private final List<TodoItem> todos;
    private final List<Runnable> listeners;

    public TodoManager() {
        this.todos = new ArrayList<>();
        this.listeners = new ArrayList<>();
        loadTasks();
    }

    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    private void notifyListeners() {
        for (Runnable listener : listeners) {
            listener.run();
        }
    }

    public List<TodoItem> getTodos() {
        // Return a copy to prevent concurrent modification issues
        return new ArrayList<>(todos);
    }

    public synchronized void addTodo(String title) {
        if (title == null || title.trim().isEmpty()) {
            return;
        }
        todos.add(new TodoItem(title.trim()));
        saveTasks();
        notifyListeners();
    }

    public synchronized void toggleTodo(String id) {
        for (TodoItem item : todos) {
            if (item.getId().equals(id)) {
                item.setCompleted(!item.isCompleted());
                break;
            }
        }
        saveTasks();
        notifyListeners();
    }

    public synchronized void deleteTodo(String id) {
        todos.removeIf(item -> item.getId().equals(id));
        saveTasks();
        notifyListeners();
    }

    public synchronized void clearCompleted() {
        todos.removeIf(TodoItem::isCompleted);
        saveTasks();
        notifyListeners();
    }

    public synchronized void clearAll() {
        todos.clear();
        saveTasks();
        notifyListeners();
    }

    private synchronized void saveTasks() {
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(DATA_FILE), StandardCharsets.UTF_8))) {
            for (TodoItem item : todos) {
                writer.println(item.toString());
            }
        } catch (IOException e) {
            System.err.println("Failed to save tasks: " + e.getMessage());
        }
    }

    private synchronized void loadTasks() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return;
        }
        todos.clear();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                TodoItem item = TodoItem.fromString(line);
                if (item != null) {
                    todos.add(item);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load tasks: " + e.getMessage());
        }
    }
}
