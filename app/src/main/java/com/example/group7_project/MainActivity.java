package com.example.group7_project;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Calendar;
import android.provider.Settings;

public class MainActivity extends BaseActivity {

    static final int MOOD_TIMER = 17;

    private static final String PREFS_NAME = "UserPrefs";
    private static final String MORNING_LOGGED = "morning_logged";
    private static final String EVENING_LOGGED = "evening_logged";
    private static final int PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 1;

    ImageView setting;
    FirebaseAuth auth;
    FirebaseUser user;
<<<<<<< HEAD
    TextView textView, currentMood;
=======
    TextView textView;
>>>>>>> Kosta
    Button r_mood_button;
    LinearLayout mood_container;
    ImageView buttonActivity;
    StepCounterService stepCounterService;
    boolean bound = false;
    TextView stepCountTextView;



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


        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if(!alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            }
        }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if(ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            }
        }



        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        setting = findViewById(R.id.nav_settings);
        textView = findViewById(R.id.username_text);
        buttonActivity = findViewById(R.id.nav_goals);
        mood_container = findViewById(R.id.mood_container);
        TextView dateTextView = findViewById(R.id.date_text);
        String currentDate = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date());
        dateTextView.setText(currentDate);

<<<<<<< HEAD
        spon_activity_btn = findViewById(R.id.spon_activity_button);

        spon_activity_btn.setOnClickListener(v -> {

            Intent intent = new Intent(getApplicationContext(), ListOfActivities.class);

            intent.putExtra("mode", "spontaneous");

            startActivity(intent);

            finish();

        });

        currentMood = findViewById(R.id.current_mood_text);
        if (user != null) {
            loadLatestMood();
        }

=======
>>>>>>> Kosta
        stepCountTextView = findViewById(R.id.stepCountTextView);

        if (user == null) {
            loginView();
        } else {
            textView.setText(user.getDisplayName());
        }

        setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(MainActivity.this, Settings.class);
                startActivity(intent);
                finish();
            }
        });

        buttonActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), UserActivityHabbit.class);
                startActivity(intent);
                finish();
            }
        });

        r_mood_button = findViewById(R.id.register_mood_button);
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);

        if (currentHour >= MOOD_TIMER) {
            mood_container.setVisibility(View.VISIBLE);
        } else {
            mood_container.setVisibility(View.GONE);
        }

        r_mood_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                markLogged("morning"); // Markera att morgon är loggad
                Intent intent = new Intent(getApplicationContext(), MoodHandler.class);
                startActivity(intent);
                finish();
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                    PERMISSION_REQUEST_ACTIVITY_RECOGNITION);
        } else {
            startStepCounterService();
        }

<<<<<<< HEAD
        todaysActivitiesLayout = findViewById(R.id.todays_activities_layout);
        upcomingGoalsLayout = findViewById(R.id.upcoming_goals_layout);

        if (todaysActivitiesLayout == null) {
            Log.e("MainActivity", "todaysActivitiesLayout is null! Check your XML layout.");
        } else {
            loadTodaysActivities();
            loadUpcomingActivities();

        }
        SharedPreferences preferences = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", 20);

        dateTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        stepCountTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);
    }

    private void loadLatestMood() {
        String userId = user.getUid();
        DatabaseReference moodsRef = firebaseDatabase.getReference().child("moods").child(userId);

        moodsRef.orderByKey().limitToLast(1).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    for (DataSnapshot daySnapshot : dataSnapshot.getChildren()) {
                        for (DataSnapshot moodSnapshot : daySnapshot.getChildren()) {
                            Integer moodValue = moodSnapshot.child("mood").getValue(Integer.class);
                            if (moodValue != null) {
                                currentMood.setText("Current Mood: " + getMoodString(moodValue));
                            }
                        }
                    }
                } else {
                    currentMood.setText("Current Mood: No data available");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("MainActivity", "Failed to load latest mood: " + databaseError.getMessage());
            }
        });
    }

    public String getMoodString(int value) {
        String mood;
        switch (value) {
            case 4:
                mood = "Happy";
                break;
            case 3:
                mood = "Energetic";
                break;
            case 2:
                mood = "Satisfied";
                break;
            case 1:
                mood = "Relaxed";
                break;
            case 0:
                mood = "Neutral";
                break;
            case -1:
                mood = "Worried";
                break;
            case -2:
                mood = "Frustrated";
                break;
            case -3:
                mood = "Tired";
                break;
            case -4:
                mood = "Sad";
                break;
            default:
                mood = "Unknown Mood";
                break;
        }
        return mood;
    }

    private void loadTodaysActivities() {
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
        String dueDateString = activity.getDate();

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
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.9f));
        activityTextView.setText(activity.getName());
        activityTextView.setTextColor(0xFF333333);
        activityTextView.setPadding(16, 30, 16, 16);

        SharedPreferences preferences = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", 20);
        activityTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        CheckBox checkBox = new CheckBox(this);
        checkBox.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        checkBox.setButtonDrawable(R.drawable.checkbox_selector);
        checkBox.setPadding(16, 16, 16, 16);

        if (activity.isDone()) {
            checkBox.setChecked(true);
        }

        taskLayout.setBackgroundResource(R.drawable.border_layout);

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
=======
        scheduleMorningReminder();
        scheduleEveningReminder();
>>>>>>> Kosta
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_ACTIVITY_RECOGNITION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startStepCounterService();
            } else {
                Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show();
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

    @SuppressLint("ScheduleExactAlarm")
    private void scheduleMorningReminder() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 10);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        //repeat för varje dag
        if(Calendar.getInstance().after(calendar)) {
            calendar.add(Calendar.DATE, 1);
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("reminder_type", "morning"); //skicakr typen morning till mottagaren

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    pendingIntent
            );
        }
    }

    private void scheduleEveningReminder() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 19);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        // Skjuter fram alarmet till nästa dag om nuvarande tid är efter 19:00
        if (Calendar.getInstance().after(calendar)) {
            calendar.add(Calendar.DATE, 1);
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("reminder_type", "evening"); // Skickar typen "evening" till mottagaren

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, 2, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setRepeating(
                    AlarmManager.RTC_WAKEUP,
                    calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY,
                    pendingIntent
            );
        }
    }

    //Metod för att markera att användaren har loggat, så att de inte dyker upp igen samma dag
    public void markLogged(String reminderType) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        //sparar loggningsstatus beroende på vilken typ det är (morgon eller kväll)
        if ("morning".equals(reminderType)) {
            editor.putBoolean(MORNING_LOGGED, true);
        } else if ("evening".equals(reminderType)) {
            editor.putBoolean(EVENING_LOGGED, true);
        }
        editor.apply();
    }
}
