package com.example.group7_project.leaderboard;

public class UserScoreActivity {

    private String userId;
    private int score;

    public UserScoreActivity(String userId, int score) {
        this.userId = userId;
        this.score = score;
    }

    public String getUserId() {
        return userId;
    }

    public int getScore() {
        return score;
    }
}