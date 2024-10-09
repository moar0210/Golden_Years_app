package com.example.group7_project;

public class Activity {
    private String category;
    private String commonId;
    private String date;
    private boolean done;
    private String name;
    private int points;
    private int repetition;
    private long timestamp;

    // Required empty constructor for Firebase
    public Activity() {}

    public Activity(String category, String commonId, String date, boolean done, String name, int points, int repetition, long timestamp) {
        this.category = category;
        this.commonId = commonId;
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
    public String getCommonId() { return commonId; }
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
    public int getRepetition() {
        return repetition;
    }
    public long getTimestamp() {
        return timestamp;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setCommonId(String commonId) {
        this.commonId = commonId;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public void setRepetition(int repetition) {
        this.repetition = repetition;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}

