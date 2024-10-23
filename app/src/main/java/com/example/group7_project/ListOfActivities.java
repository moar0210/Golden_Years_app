package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.UUID;

public class ListOfActivities extends BaseActivity {

    private String mode;
    private List<UserActivity> activities;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_of_activitys);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) {
            mode = "regular";
        }

        initializeActivities();

        ImageView backButton = findViewById(R.id.back_button_for_activity);
        backButton.setOnClickListener(v -> {
            if ("spontaneous".equals(mode)) {
                Intent intent = new Intent(ListOfActivities.this, MainActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(ListOfActivities.this, UserActivityHabbit.class);
                startActivity(intent);
            }
            finish();
        });

        LinearLayout habitsContainer = findViewById(R.id.habits_container);
        habitsContainer.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                habitsContainer.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                findAllImageViewsAndAddClickListener(habitsContainer);
            }
        });
    }

    @Override
    public void onBackPressed() {
        if ("spontaneous".equals(mode)) {
            Intent intent = new Intent(ListOfActivities.this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            super.onBackPressed();
        }
    }

    private void findAllImageViewsAndAddClickListener(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);
            if (child instanceof ImageView) {
                ImageView imageView = (ImageView) child;
                imageView.setOnClickListener(v -> {
                    TextView textView = (TextView) ((ViewGroup) imageView.getParent()).getChildAt(1);
                    String habitName = textView.getText().toString();

                    if ("spontaneous".equals(mode)) {
                        addSpontaneousActivity(habitName);
                    } else {
                        Intent intent = new Intent(ListOfActivities.this, ActivityPage.class);
                        intent.putExtra("habitName", habitName);
                        startActivity(intent);
                    }
                });
            } else if (child instanceof ViewGroup) {
                findAllImageViewsAndAddClickListener((ViewGroup) child);
            }
        }
    }

    private void addSpontaneousActivity(String habitName) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            DatabaseReference activitiesRef = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app")
                    .getReference("activities")
                    .child(currentUser.getUid());

            UserActivity selectedActivity = findActivityByName(habitName);
            if (selectedActivity != null) {
                Map<String, Object> activityData = new HashMap<>();
                activityData.put("name", selectedActivity.getName());
                activityData.put("points", selectedActivity.getPoints());
                activityData.put("category", selectedActivity.getCategory());
                activityData.put("repetition", 0); // Once
                activityData.put("done", false);
                activityData.put("date", LocalDate.now().toString());
                activityData.put("timestamp", System.currentTimeMillis());
                activityData.put("commonId", UUID.randomUUID().toString());

                activitiesRef.push().setValue(activityData)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(ListOfActivities.this, "Spontaneous activity added!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(ListOfActivities.this, MainActivity.class);
                                startActivity(intent);
                                finish();
                            } else {
                                Toast.makeText(ListOfActivities.this, "Failed to add activity.", Toast.LENGTH_SHORT).show();
                            }
                        });
            } else {
                Toast.makeText(ListOfActivities.this, "Activity not found.", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(ListOfActivities.this, "User not authenticated.", Toast.LENGTH_SHORT).show();
        }
    }

    private void initializeActivities() {
        activities = new ArrayList<>();
        activities.add(new UserActivity("Walking", 20, "Physical Activities"));
        activities.add(new UserActivity("Light Exercise", 20, "Physical Activities"));
        activities.add(new UserActivity("Reading", 10, "Mental Activities"));
        activities.add(new UserActivity("Writing", 10, "Mental Activities"));
        activities.add(new UserActivity("Meditation", 20, "Mental Activities"));
        activities.add(new UserActivity("Social Interactions", 20, "Social Activities"));
        activities.add(new UserActivity("Phone Calls", 10, "Social Activities"));
        activities.add(new UserActivity("Volunteering", 20, "Social Activities"));
        activities.add(new UserActivity("Gardening", 20, "Leisure Activities"));
        activities.add(new UserActivity("Music", 10, "Leisure Activities"));
        activities.add(new UserActivity("Pet Care", 10, "Leisure Activities"));
    }

    private UserActivity findActivityByName(String name) {
        for (UserActivity activity : activities) {
            if (activity.getName().equals(name)) {
                return activity;
            }
        }
        return null;
    }
}
