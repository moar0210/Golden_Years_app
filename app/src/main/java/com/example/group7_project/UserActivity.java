package com.example.group7_project;

import java.time.LocalDate;

public class UserActivity {
    private String name;
    private int points;
    private String category;
    private long timestamp;
    private LocalDate date;

    public UserActivity(String name, int points, String category) {
        this.name = name;
        this.points = points;
        this.category = category;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPoints() {  // Added getPoints() method
        return points;
    }

    public long getTimestamp() {
        return timestamp;
    }


    public void setPoints(int points) {
        this.points = points;
    }

    public String getCategory() {  // Added getCategory() method
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    
}