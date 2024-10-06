package com.example.group7_project;

import java.time.LocalDate;

public class UserActivity {
    private String name;
    private int points;
    private String userId;
    private String repetition;
    private String category;
    private long timestamp;
    private LocalDate date;
    private boolean done;

    public UserActivity() {}

    public UserActivity(String name, int points, String userId, String repetition, String category, LocalDate date, boolean done) {
        this.name = name;
        this.points = points;
        this.userId = userId;
        this.repetition = repetition;
        this.category = category;
        this.date = date;
        this.done = done;
    }

    public UserActivity(String name, int points, String userId, String repetition, String category) {
        this.name = name;
        this.points = points;
        this.userId = userId;
        this.repetition = repetition;
        this.category = category;
    }

    @Override
    public String toString() {
        return getName();
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getRepetition() {
        return repetition;
    }

    public void setRepetition(String repetition) {
        this.repetition = repetition;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(String dateString) {
        this.date = LocalDate.parse(dateString);
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}