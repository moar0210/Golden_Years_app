package com.example.group7_project;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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
    private TextView pointsDisplay;
    private EditText datePickerEditText;
    private Calendar calendar;
    private LocalDate selectedDate;
    String repetition = "None";
    RadioGroup repetitionRadioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_page);

        datePickerEditText = findViewById(R.id.date_picker);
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

        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
        mAuth = FirebaseAuth.getInstance();

        pointsDisplay = findViewById(R.id.points_display);

        initializeActivities();
        setupSpinner();

        Button backButton = findViewById(R.id.back_to_main);
        backButton.setOnClickListener(view -> {
            Intent intent = new Intent(ActivityPage.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        repetitionRadioGroup = findViewById(R.id.repetitionRadioGroup);

        repetitionRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.buttonDaily) {
                repetition = "Daily";
            } else if (checkedId == R.id.buttonWeekly) {
                repetition = "Weekly";
            } else if (checkedId == R.id.buttonMonthly) {
                repetition = "Monthly";
            } else {
                repetition = "None";
            }
        });

        Button buttonAddActivity = findViewById(R.id.button_add_activity);
        buttonAddActivity.setOnClickListener(view -> {
            Spinner activitySpinner = findViewById(R.id.activity_spinner);
            int position = activitySpinner.getSelectedItemPosition();
            if (position != AdapterView.INVALID_POSITION) {
                UserActivity selectedActivity = activities.get(position);

                selectedActivity.setTimestamp(System.currentTimeMillis());
                addActivity(selectedActivity);
            } else {
                Toast.makeText(ActivityPage.this, "Please select an activity", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void initializeActivities() {
        activities = new ArrayList<>();

        activities.add(new UserActivity("Select here", 0, "", "None", ""));

        activities.add(new UserActivity("Walking", 20, "", "None", "Physical Activities"));
        activities.add(new UserActivity("Light Exercise", 20, "", "None", "Physical Activities"));

        activities.add(new UserActivity("Reading", 10, "", "None", "Mental Activities"));
        activities.add(new UserActivity("Writing", 10, "", "None", "Mental Activities"));
        activities.add(new UserActivity("Meditation", 20, "", "None", "Mental Activities"));

        activities.add(new UserActivity("Social Interactions", 20, "", "None", "Social Activities"));
        activities.add(new UserActivity("Phone Calls", 10, "", "None", "Social Activities"));
        activities.add(new UserActivity("Volunteering", 20, "", "None", "Social Activities"));

        activities.add(new UserActivity("Gardening", 20, "", "None", "Leisure Activities"));
        activities.add(new UserActivity("Music", 10, "", "None", "Leisure Activities"));
        activities.add(new UserActivity("Pet Care", 10, "", "None", "Leisure Activities"));
    }

    private void setupSpinner() {
        Spinner activitySpinner = findViewById(R.id.activity_spinner);
        ActivityNameAdapter adapter = new ActivityNameAdapter(this, activities);
        activitySpinner.setAdapter(adapter);

        activitySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                if (position == 0) {
                    pointsDisplay.setVisibility(View.GONE);
                } else {
                    UserActivity selectedActivity = activities.get(position);
                    pointsDisplay.setVisibility(View.VISIBLE);
                    pointsDisplay.setText("Points for selected activity: " + selectedActivity.getPoints());
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                pointsDisplay.setText("Please select a valid activity");
            }
        });
    }

    private void addActivity(UserActivity activity) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            activity.setUserId(currentUser.getUid());
            if (activity.getName().equals("Select here")) {
                Toast.makeText(ActivityPage.this, "Please select a valid activity", Toast.LENGTH_SHORT).show();
            } else if (!isDateSelected()) {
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
                        Spinner activitySpinner = findViewById(R.id.activity_spinner);
                        activitySpinner.setSelection(0);
                        datePickerEditText.setText("");
                        repetition = "none";
                        repetitionRadioGroup.clearCheck();
                        recreate();
                    } else {
                        Log.d("Firebase", "Error saving activity data.", task.getException());
                    }
                });
    }

    public static class ActivityNameAdapter extends ArrayAdapter<UserActivity> {
        public ActivityNameAdapter(Context context, List<UserActivity> activities) {
            super(context, android.R.layout.simple_spinner_item, activities);
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        }

        @Override
        public UserActivity getItem(int position) {
            return super.getItem(position);
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            UserActivity activity = getItem(position);

            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_spinner_dropdown_item, parent, false);
            }

            TextView textView = convertView.findViewById(android.R.id.text1);
            textView.setText(activity.getName());

            return convertView;
        }
    }
}
