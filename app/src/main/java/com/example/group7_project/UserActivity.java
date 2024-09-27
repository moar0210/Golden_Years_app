package com.example.group7_project;

public class UserActivity {
    private String name;
    private int points;
    private String userId;
    private String repetition;


    public UserActivity() {
    }


    public UserActivity(String name, int points, String userId, String repetition) {
        this.name = name;
        this.points = points;
        this.userId = userId;
        this.repetition = repetition;
    }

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
}
