package com.example.group7_project;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;  // Add this import
import com.google.firebase.database.ValueEventListener;

import java.time.LocalDate;  // Add this import
import java.time.ZoneId;     // Add this import
import java.time.format.DateTimeFormatter;  // Add this import
import java.time.format.DateTimeParseException;  // Add this import

public class MainActivity extends BaseActivity {

    static final int MOOD_TIMER = 17;

    ImageView setting;
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView;
    Button r_mood_button;
    LinearLayout mood_container;
    ImageView buttonActivity;

    // New variables for handling activities
    LinearLayout todaysActivitiesLayout;

    // Firebase references
    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference activitiesRef;

    StepCounterService stepCounterService;
    boolean bound = false;
    TextView stepCountTextView;

    private static final int PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 1;

    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName className, IBinder service) {
            StepCounterService.LocalBinder binder = (StepCounterService.LocalBinder) service;
            stepCounterService = binder.getService();
            bound = true;
            updateStepCount();
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            bound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home1);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        // Initialize Firebase references
        firebaseDatabase = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
        if (user != null) {
            String userId = user.getUid();
            activitiesRef = firebaseDatabase.getReference().child("activities").child(userId);
        } else {
            loginView();
        }

        setting = findViewById(R.id.nav_settings);
        textView = findViewById(R.id.username_text);
        buttonActivity = findViewById(R.id.nav_goals);
        mood_container = findViewById(R.id.mood_container);
        TextView dateTextView = findViewById(R.id.date_text);
        String currentDate = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date());
        dateTextView.setText(currentDate);

        stepCountTextView = findViewById(R.id.stepCountTextView);

        if (user != null) {
            textView.setText(user.getDisplayName());
        }

        setting.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, Settings.class);
            startActivity(intent);
            finish();
        });

        buttonActivity.setOnClickListener(view -> {
            Intent intent = new Intent(getApplicationContext(), UserActivityHabbit.class);
            startActivity(intent);
            finish();
        });

        r_mood_button = findViewById(R.id.register_mood_button);
        r_mood_button.setOnClickListener(view -> {
            Intent intent = new Intent(getApplicationContext(), MoodHandler.class);
            startActivity(intent);
            finish();
        });

        // Check for permission to track step count
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                    PERMISSION_REQUEST_ACTIVITY_RECOGNITION);
        } else {
            startStepCounterService();
        }

        // Find layout for today's activities
        todaysActivitiesLayout = findViewById(R.id.todays_activities_layout);
        if (todaysActivitiesLayout == null) {
            Log.e("MainActivity", "todaysActivitiesLayout is null! Check your XML layout.");
        } else {
            // Load today's activities
            loadTodaysActivities();
        }
    }

    // Method to load and display today's activities dynamically
    private void loadTodaysActivities() {
        // Clear existing views
        todaysActivitiesLayout.removeAllViews();

        if (user == null) {
            Log.e("MainActivity", "User is not authenticated");
            return;
        }

        activitiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (DataSnapshot activitySnapshot : dataSnapshot.getChildren()) {
                    Activity activity = activitySnapshot.getValue(Activity.class);
                    String activityKey = activitySnapshot.getKey();

                    if (activity != null) {
                        handleActivityForToday(activity, activityKey);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("MainActivity", "Failed to load activities: " + databaseError.getMessage());
            }
        });
    }

    private void handleActivityForToday(Activity activity, String activityKey) {
        String dueDateString = activity.getDate();  // Assuming the date is stored in "yyyy-MM-dd" format

        try {
            LocalDate activityDate = LocalDate.parse(dueDateString, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            if (isDateToday(activityDate)) {
                addActivityToToday(activity, activityKey);
            }
        } catch (DateTimeParseException e) {
            Log.e("MainActivity", "Error parsing due date: " + dueDateString, e);
        }
    }

    private boolean isDateToday(LocalDate date) {
        LocalDate today = LocalDate.now(ZoneId.systemDefault());
        return date.isEqual(today);
    }

    private void addActivityToToday(Activity activity, String activityKey) {
        LinearLayout taskLayout = new LinearLayout(this);
        taskLayout.setOrientation(LinearLayout.HORIZONTAL);
        taskLayout.setPadding(40, 20, 40, 20);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                900, 200

        );
        layoutParams.setMargins(0, 0, 0, 16);
        taskLayout.setLayoutParams(layoutParams);

        TextView activityTextView = new TextView(this);
        activityTextView.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                0.9f  // Adjust this weight value to control width distribution
        ));
        activityTextView.setText(activity.getName());
        activityTextView.setTextSize(20);
        activityTextView.setTextColor(0xFF333333);
        activityTextView.setPadding(16, 30, 16, 16);

        CheckBox checkBox = new CheckBox(this);
        checkBox.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));
        taskLayout.setBackgroundResource(R.drawable.border_layout);
        checkBox.setButtonDrawable(R.drawable.checkbox_selector);
        checkBox.setPadding(16, 16, 16, 16);

        if (activity.isDone()) {
            checkBox.setChecked(true);
        }

        taskLayout.addView(activityTextView);
        taskLayout.addView(checkBox);
        todaysActivitiesLayout.addView(taskLayout);

        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                markAsDone(activityKey);
            } else {
                markAsUndone(activityKey);
            }
        });
    }


    private void markAsDone(String activityKey) {
        activitiesRef.child(activityKey).child("done").setValue(true)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getApplicationContext(), "Marked as done", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(getApplicationContext(), "Failed to mark as done", Toast.LENGTH_SHORT).show());
    }

    private void markAsUndone(String activityKey) {
        activitiesRef.child(activityKey).child("done").setValue(false)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getApplicationContext(), "Marked as undone", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(getApplicationContext(), "Failed to mark as undone", Toast.LENGTH_SHORT).show());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults); // Call the superclass method first

        if (requestCode == PERMISSION_REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startStepCounterService(); // Start the service if permission is granted
            } else {
                Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show(); // Show a toast if permission is denied
            }
        }
    }

    private void startStepCounterService() {
        Intent serviceIntent = new Intent(this, StepCounterService.class);
        startService(serviceIntent);

        bindService(serviceIntent, connection, Context.BIND_AUTO_CREATE);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                == PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(this, StepCounterService.class);
            bindService(intent, connection, Context.BIND_AUTO_CREATE);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (bound) {
            unbindService(connection);
            bound = false;
        }
    }

    private void updateStepCount() {
        if (bound) {
            int stepCount = stepCounterService.getStepsTaken();
            stepCountTextView.setText("Steps: " + stepCount);
        }
    }

    private void loginView() {
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
