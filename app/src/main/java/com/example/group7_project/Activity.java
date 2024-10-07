package com.example.group7_project;

public class Activity {
    private String category;
    private String date;
    private boolean done;
    private String name;
    private int points;
    private String repetition;
    private long timestamp;

    // Required empty constructor for Firebase
    public Activity() {}

    public Activity(String category, String date, boolean done, String name, int points, String repetition, long timestamp) {
        this.category = category;
        this.date = date;
        this.done = done;
        this.name = name;
        this.points = points;
        this.repetition = repetition;
        this.timestamp = timestamp;
    }

    // Getters for Firebase
    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }

    public boolean isDone() {
        return done;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public String getRepetition() {
        return repetition;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
