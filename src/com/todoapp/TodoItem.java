package com.todoapp;

import java.util.UUID;

public class TodoItem {
    private final String id;
    private String title;
    private boolean completed;
    private final long createdAt;

    public TodoItem(String title) {
        this.id = UUID.randomUUID().toString();
        this.title = title;
        this.completed = false;
        this.createdAt = System.currentTimeMillis();
    }

    public TodoItem(String id, String title, boolean completed, long createdAt) {
        this.id = id;
        this.title = title;
        this.completed = completed;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    // Helper for simple serialization
    @Override
    public String toString() {
        return String.format("%s|%b|%d|%s", id, completed, createdAt, escape(title));
    }

    public static TodoItem fromString(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        String[] parts = line.split("\\|", 4);
        if (parts.length < 4) {
            return null;
        }
        String id = parts[0];
        boolean completed = Boolean.parseBoolean(parts[1]);
        long createdAt = Long.parseLong(parts[2]);
        String title = unescape(parts[3]);
        return new TodoItem(id, title, completed, createdAt);
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\n", "\\n").replace("|", "\\p");
    }

    private static String unescape(String text) {
        return text.replace("\\p", "|").replace("\\n", "\n").replace("\\\\", "\\");
    }
}
