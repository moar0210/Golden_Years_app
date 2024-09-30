package com.example.group7_project;

import android.content.Context;
import android.media.RouteListingPreference;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class ActivityPage extends AppCompatActivity {
    DatabaseReference activitiesRef;
    FirebaseDatabase database;
    FirebaseAuth mAuth;

    private List<UserActivity> activities;
    private TextView pointsDisplay;
    private TextView statusMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_page);

        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
        mAuth = FirebaseAuth.getInstance();

        //ref till TextViews
        pointsDisplay = findViewById(R.id.points_display);
        statusMessage = findViewById(R.id.status_message);

        initializeActivities();
        setupSpinner();

        Button buttonAddActivity = findViewById(R.id.button_add_activity);
        buttonAddActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Spinner activitySpinner = findViewById(R.id.activity_spinner);
                int position = activitySpinner.getSelectedItemPosition();
                if (position != AdapterView.INVALID_POSITION) {
                    UserActivity selectedActivity = activities.get(position);
                    addActivity(selectedActivity);
                } else {
                    statusMessage.setText("Please select an activity");
                }
            }
        });
    }

    private void initializeActivities() {
        activities = new ArrayList<>();

        activities.add(new UserActivity("", 0, "", "None", "")); //Used for spinner start.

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

        // Uppdatera poängvisningen när en aktivitet väljs
        activitySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long l) {
                UserActivity selectedActivity = activities.get(position);
                pointsDisplay.setText("Points for selected activity: " + selectedActivity.getPoints());
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {
                pointsDisplay.setText("Points for selected activity: 0");
            }
        });
    }

    private void addActivity(UserActivity activity) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            activity.setUserId(currentUser.getUid());
            if(activity.getName().isEmpty()){
                statusMessage.setText("Choose an activity");
            }
            else{
                writeActivityToDatabase(currentUser, activity);
            }

        } else {
            statusMessage.setText("User not logged in");
        }
    }


    private void writeActivityToDatabase(FirebaseUser currentUser, UserActivity activity) {
        activitiesRef = database.getReference("activities");
        activitiesRef.child(currentUser.getUid()).push().setValue(activity)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("Firebase", "Activity saved successfully.");
                        Toast.makeText(ActivityPage.this, "Activity added!", Toast.LENGTH_SHORT).show();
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
            UserActivity item = super.getItem(position);
            return item;
        }
    }
}