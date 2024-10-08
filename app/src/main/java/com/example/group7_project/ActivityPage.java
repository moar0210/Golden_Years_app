package com.example.group7_project;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ActivityPage extends AppCompatActivity {
    DatabaseReference activitiesRef;
    FirebaseDatabase database;
    FirebaseAuth mAuth;

    private List<UserActivity> activities;
    private Calendar calendar;
    private LocalDate selectedDate;
    String repetition = "None";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_adctivity);

        EditText datePickerEditText = findViewById(R.id.date_picker);
        RadioButton dailyRadio = findViewById(R.id.daily_radio);
        RadioButton weeklyRadio = findViewById(R.id.weekly_radio);
        RadioButton biweeklyRadio = findViewById(R.id.biweekly_radio);
        RadioButton monthlyRadio = findViewById(R.id.monthly_radio);
        Button addActivityButton = findViewById(R.id.add_activity_button);
        ImageView backButton = findViewById(R.id.back_button);
        TextView selectedActivityLabel = findViewById(R.id.selected_activity_label);


        String habitName = getIntent().getStringExtra("habitName");
        selectedActivityLabel.setText("Selected activity: " + habitName);

        calendar = Calendar.getInstance();

        datePickerEditText.setOnClickListener(v -> {
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    ActivityPage.this,
                    (view, year1, monthOfYear, dayOfMonth) -> {
                        selectedDate = LocalDate.of(year1, monthOfYear + 1, dayOfMonth);
                        datePickerEditText.setText(selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                    },
                    year, month, day);
            datePickerDialog.show();
        });

        dailyRadio.setOnClickListener(v -> repetition = "Daily");
        weeklyRadio.setOnClickListener(v -> repetition = "Weekly");
        biweeklyRadio.setOnClickListener(v -> repetition = "Biweekly");
        monthlyRadio.setOnClickListener(v -> repetition = "Monthly");

        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
        mAuth = FirebaseAuth.getInstance();
        initializeActivities();

        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(ActivityPage.this, ListOfActivities.class);
            startActivity(intent);
            finish();
        });

        addActivityButton.setOnClickListener(view -> {
            UserActivity selectedActivity = findActivityByName(habitName);
            if (selectedActivity != null) {
                addActivity(selectedActivity);
            } else {
                Toast.makeText(ActivityPage.this, "Activity not found: " + habitName, Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(ActivityPage.this, ListOfActivities.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private UserActivity findActivityByName(String name) {
        for (UserActivity activity : activities) {
            if (activity.getName().equals(name)) {
                return activity;
            }
        }
        return null;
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

    private void addActivity(UserActivity activity) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            if (!isDateSelected()) {
                Toast.makeText(ActivityPage.this, "Please select a date", Toast.LENGTH_SHORT).show();
            } else {
                writeActivityToDatabase(currentUser, activity);
            }
        } else {
            Toast.makeText(ActivityPage.this, "User not logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isDateSelected() {
        return selectedDate != null;
    }

    private void writeActivityToDatabase(FirebaseUser currentUser, UserActivity activity) {
        activitiesRef = database.getReference("activities");

        Map<String, Object> activityData = new HashMap<>();
        activityData.put("name", activity.getName());
        activityData.put("points", activity.getPoints());
        activityData.put("category", activity.getCategory());
        activityData.put("repetition", repetition);
        activityData.put("done", false);
        activityData.put("date", selectedDate.toString());
        activityData.put("timestamp", ServerValue.TIMESTAMP);

        activitiesRef.child(currentUser.getUid()).push().setValue(activityData)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("Firebase", "Activity saved successfully.");
                        Toast.makeText(ActivityPage.this, "Activity added!", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(ActivityPage.this, ListOfActivities.class);
                        startActivity(intent);
                        finish();
                    } else {
                        Log.d("Firebase", "Error saving activity data.", task.getException());
                    }
                });
    }
}