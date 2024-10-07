package com.example.group7_project;

public class WeekItem {
    private String dayName;
    private Activity activity;

    public WeekItem(String dayName) {
        this.dayName = dayName;
    }

    public WeekItem(String dayName, Activity activity) {
        this.dayName = dayName;
        this.activity = activity;
    }

    public String getDayName() {
        return dayName;
    }

    public Activity getActivity() {
        return activity;
    }

    public boolean isHeader() {
        return activity == null;
    }
}
