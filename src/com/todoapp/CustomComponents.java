package com.todoapp;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

public class CustomComponents {

    // Theme Colors
    public static final Color COLOR_BG = new Color(0x12, 0x12, 0x14);       // Deep Charcoal
    public static final Color COLOR_CARD_BG = new Color(0x1E, 0x1E, 0x24);  // Lighter Dark Grey
    public static final Color COLOR_PRIMARY = new Color(0x63, 0x66, 0xF1);  // Indigo Accent
    public static final Color COLOR_PRIMARY_HOVER = new Color(0x4F, 0x46, 0xE5); // Deep Indigo
    public static final Color COLOR_TEXT_PRIMARY = new Color(0xF3, 0xF4, 0xF6); // Off-White
    public static final Color COLOR_TEXT_MUTED = new Color(0x9C, 0xA3, 0xAF);   // Cool Grey
    public static final Color COLOR_TEXT_COMPLETED = new Color(0x4B, 0x55, 0x63); // Dark Muted Grey
    public static final Color COLOR_BORDER = new Color(0x2E, 0x2E, 0x38);     // Border outline
    public static final Color COLOR_BORDER_FOCUS = new Color(0x63, 0x66, 0xF1); // Active field border
    public static final Color COLOR_DANGER = new Color(0xEF, 0x44, 0x44);     // Coral Red
    public static final Color COLOR_DANGER_HOVER = new Color(0xDC, 0x26, 0x26); // Darker Red
    public static final Color COLOR_SUCCESS = new Color(0x10, 0xB9, 0x81);    // Emerald Green

    // Theme Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_COMPLETED = new Font("Segoe UI", Font.ITALIC, 14);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_INPUT = new Font("Segoe UI", Font.PLAIN, 14);

    /**
     * A panel with rounded corners and optional custom border.
     */
    public static class RoundedPanel extends JPanel {
        private int cornerRadius = 12;
        private Color borderColor = null;

        public RoundedPanel(int radius) {
            this.cornerRadius = radius;
            setOpaque(false);
        }

        public RoundedPanel(int radius, Color bgColor) {
            this.cornerRadius = radius;
            setBackground(bgColor);
            setOpaque(false);
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Paint background
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

            // Paint border if set
            if (borderColor != null) {
                g2d.setColor(borderColor);
                g2d.setStroke(new BasicStroke(1.2f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            }
            g2d.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * A modern text field with rounded corners, placeholder text, and focus animation.
     */
    public static class ModernTextField extends JTextField {
        private final String placeholder;
        private final int cornerRadius = 10;
        private boolean isFocused = false;

        public ModernTextField(String placeholder, int columns) {
            super(columns);
            this.placeholder = placeholder;
            setOpaque(false);
            setForeground(COLOR_TEXT_PRIMARY);
            setCaretColor(COLOR_PRIMARY);
            setFont(FONT_INPUT);
            setBackground(COLOR_BG);
            setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

            addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    isFocused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    isFocused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Background
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

            // Border (accent color on focus, dark border otherwise)
            g2d.setColor(isFocused ? COLOR_BORDER_FOCUS : COLOR_BORDER);
            g2d.setStroke(new BasicStroke(isFocused ? 1.8f : 1.0f));
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);

            g2d.dispose();
            super.paintComponent(g);

            // Placeholder Text
            if (getText().isEmpty() && !isFocusOwner()) {
                Graphics2D gText = (Graphics2D) g.create();
                gText.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                gText.setColor(COLOR_TEXT_MUTED);
                gText.setFont(getFont());
                FontMetrics fm = gText.getFontMetrics();
                int x = getInsets().left;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                gText.drawString(placeholder, x, y);
                gText.dispose();
            }
        }
    }

    /**
     * A modern custom button with rounded corners, custom palette, and hover styling.
     */
    public static class ModernButton extends JButton {
        private final int cornerRadius = 10;
        private Color normalBg;
        private Color hoverBg;
        private Color normalFg;
        private boolean isHovered = false;

        public ModernButton(String text, Color bg, Color hoverBg, Color fg) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = hoverBg;
            this.normalFg = fg;

            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(fg);
            setFont(FONT_BUTTON);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Padding inside button
            setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Paint background
            g2d.setColor(isHovered ? hoverBg : normalBg);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);

            g2d.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * A completely custom modern Checkbox component.
     */
    public static class ModernCheckBox extends JComponent {
        private boolean selected = false;
        private final int size = 20;
        private Runnable onToggle;

        public ModernCheckBox(boolean checked, Runnable onToggle) {
            this.selected = checked;
            this.onToggle = onToggle;
            setPreferredSize(new Dimension(size, size));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    selected = !selected;
                    repaint();
                    if (ModernCheckBox.this.onToggle != null) {
                        ModernCheckBox.this.onToggle.run();
                    }
                }
            });
        }

        public boolean isSelected() {
            return selected;
        }

        public void setSelected(boolean selected) {
            this.selected = selected;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            if (selected) {
                // Background circle filled (Success green or Primary color)
                g2d.setColor(COLOR_SUCCESS);
                g2d.fillOval(x, y, size, size);

                // Draw white checkmark
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                
                // Draw checkmark path
                // Offset calculation relative to size
                int cx1 = x + (int)(size * 0.25);
                int cy1 = y + (int)(size * 0.5);
                int cx2 = x + (int)(size * 0.45);
                int cy2 = y + (int)(size * 0.7);
                int cx3 = x + (int)(size * 0.75);
                int cy3 = y + (int)(size * 0.3);

                g2d.drawLine(cx1, cy1, cx2, cy2);
                g2d.drawLine(cx2, cy2, cx3, cy3);
            } else {
                // Outline circle
                g2d.setColor(COLOR_BORDER);
                g2d.setStroke(new BasicStroke(1.8f));
                g2d.drawOval(x, y, size - 1, size - 1);
            }

            g2d.dispose();
        }
    }

    /**
     * A thin, elegant scrollbar UI for the task list pane.
     */
    public static class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            c.setOpaque(false);
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }

        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // Track is transparent, matching the background
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }

            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.setColor(COLOR_BORDER);
            // Draw a thin rounded vertical/horizontal thumb
            g2d.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                    thumbBounds.width - 4, thumbBounds.height - 4,
                    8, 8);

            g2d.dispose();
        }
    }
}
