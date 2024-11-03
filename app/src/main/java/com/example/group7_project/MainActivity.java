package com.example.group7_project;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.DialogInterface;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.provider.Settings;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AlertDialog;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class MainActivity extends BaseActivity {

    ImageView setting;
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView, currentMood;
    Button r_mood_button;
    LinearLayout mood_container;
    ImageView buttonActivity;
    ImageView board;
    Button spon_activity_btn;

    LinearLayout todaysActivitiesLayout, upcomingGoalsLayout;


    private FirebaseDatabase firebaseDatabase;
    private DatabaseReference activitiesRef;

    StepCounterService stepCounterService;
    boolean bound = false;
    TextView stepCountTextView;

    private static final int PERMISSION_REQUEST_ACTIVITY_RECOGNITION = 1;
    private static final String PREFS_NAME = "UserPrefs";
    private static final String MORNING_LOGGED = "morning_logged";
    private static final String EVENING_LOGGED = "evening_logged";
    private static final String NOTIFICATIONS_ALLOWED = "notifications_allowed";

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

        showNotificationPermissionOnce();
        checkExactAlarmPermission();

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        firebaseDatabase = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");

        if (user != null) {
            String userId = user.getUid();
            activitiesRef = firebaseDatabase.getReference().child("activities").child(userId);
        } else {
            loginView();
        }

        TextView helloText = findViewById(R.id.hello_text);


        String greeting = getGreetingMessage();
        helloText.setText(greeting);

        setting = findViewById(R.id.nav_settings);
        textView = findViewById(R.id.username_text);
        buttonActivity = findViewById(R.id.nav_goals);
        mood_container = findViewById(R.id.mood_container);
        board = findViewById(R.id.nav_insights);
        TextView dateTextView = findViewById(R.id.date_text);
        String currentDate = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date());
        dateTextView.setText(currentDate);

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

        stepCountTextView = findViewById(R.id.stepCountTextView);

        if (user != null) {
            textView.setText(user.getDisplayName());
        }
        board.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, Board.class);
            startActivity(intent);
            finish();
        });

        setting.setOnClickListener(view -> {
            Intent intent = new Intent(MainActivity.this, com.example.group7_project.Settings.class);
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

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACTIVITY_RECOGNITION},
                    PERMISSION_REQUEST_ACTIVITY_RECOGNITION);
        } else {
            startStepCounterService();
        }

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
    private String getGreetingMessage() {
        Calendar calendar = Calendar.getInstance();
        int hourOfDay = calendar.get(Calendar.HOUR_OF_DAY);

        if (hourOfDay >= 5 && hourOfDay < 12) {
            return "Good Morning,";
        } else if (hourOfDay >= 12 && hourOfDay < 17) {
            return "Good Afternoon,";
        } else {
            return "Good Evening,";
        }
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
            stepCountTextView.setText(String.format("Steps: %d Dist: %.2f KM", stepCount, (stepCount * 0.8) / 1000.0));
        }
    }

    private void loginView() {
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }


    private void loadUpcomingActivities() {
        upcomingGoalsLayout.removeAllViews();

        if (user == null) {
            Log.e("MainActivity", "User is not authenticated");
            return;
        }

        activitiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                for (int i = 1; i <= 7; i++) {
                    LocalDate date = LocalDate.now().plusDays(i);
                    LinearLayout dayLayout = new LinearLayout(MainActivity.this);
                    boolean hasActivityForDate = false;

                    for (DataSnapshot activitySnapshot : dataSnapshot.getChildren()) {
                        Activity activity = activitySnapshot.getValue(Activity.class);
                        if (activity != null && isActivityOnDate(activity, date)) {
                            if (!hasActivityForDate) {
                                String dayOfWeek = date.format(DateTimeFormatter.ofPattern("EEEE", Locale.getDefault()));
                                String dateString = dayOfWeek + ", " + date.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
                                dayLayout = createDayLayout(dateString);
                            }
                            hasActivityForDate = true;
                            addActivityToUpcoming(dayLayout, activity, activitySnapshot.getKey());
                        }
                    }

                    if (hasActivityForDate) {
                        upcomingGoalsLayout.addView(dayLayout);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("MainActivity", "Failed to load activities: " + databaseError.getMessage());
            }
        });
    }


    private boolean isActivityOnDate(Activity activity, LocalDate date) {
        try {
            LocalDate activityDate = LocalDate.parse(activity.getDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            return activityDate.isEqual(date);
        } catch (DateTimeParseException e) {
            Log.e("MainActivity", "Error parsing activity date: " + activity.getDate(), e);
            return false;
        }
    }

    private LinearLayout createDayLayout(String date) {
        LinearLayout dayLayout = new LinearLayout(this);
        dayLayout.setOrientation(LinearLayout.VERTICAL);
        dayLayout.setPadding(16, 16, 16, 16);

        TextView dateTextView = new TextView(this);
        dateTextView.setText(date);
        dateTextView.setTypeface(null, Typeface.BOLD);
        dateTextView.setTextColor(0xFF333333);

        SharedPreferences preferences = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", 18);
        dateTextView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        dayLayout.addView(dateTextView);

        return dayLayout;
    }

    private void addActivityToUpcoming(LinearLayout dayLayout, Activity activity, String activityKey) {
        LinearLayout taskLayout = new LinearLayout(this);
        taskLayout.setOrientation(LinearLayout.HORIZONTAL);
        taskLayout.setPadding(40, 20, 40, 20);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                870, 200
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

        dayLayout.addView(taskLayout);

        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                markAsDone(activityKey);
            } else {
                markAsUndone(activityKey);
            }
        });
    }

    private void scheduleMorningReminder() {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 10);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("reminderType", "morning");
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY, pendingIntent);
        }
    }

    private void scheduleEveningReminder() {

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 19);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("reminderType", "evening");
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 1, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(),
                    AlarmManager.INTERVAL_DAY, pendingIntent);
        }
    }

    private void showNotificationPermissionDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Tillåt notiser")
                .setMessage("Vill du tillåta notiser för att få påminnelser?")
                .setPositiveButton("Tillåt", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().putBoolean(NOTIFICATIONS_ALLOWED, true).apply();
                    enableNotifications();
                })
                .setNegativeButton("Nej tack", (dialog, which) -> {
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().putBoolean(NOTIFICATIONS_ALLOWED, false).apply();
                })
                .show();
    }

    private void enableNotifications(){
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isAllowed = prefs.getBoolean(NOTIFICATIONS_ALLOWED, false);

        if (isAllowed) {
            scheduleMorningReminder();
            scheduleEveningReminder();
        }
    }

    private void scheduleActivityReminder(String activityName, LocalDate scheduledDate,int hour, int minute){

        LocalDate today = LocalDate.now();

        if (!today.isEqual(scheduledDate)) {
            return;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        // Om tiden redan passerat för idag, skicka ingen påminnelse
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            return;
        }

        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("reminder_type", "recurring_activity");
        intent.putExtra("activity_name", activityName);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, activityName.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }
    }

    private void checkExactAlarmPermission() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean exactAlarmPromptShown = prefs.getBoolean("exact_alarm_prompt_shown", false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager= (AlarmManager) getSystemService(Context.ALARM_SERVICE);

            if (alarmManager != null && !alarmManager.canScheduleExactAlarms() && !exactAlarmPromptShown) {
                new AlertDialog.Builder(this)
                        .setTitle("Tillstånd för exakta larm")
                        .setMessage("Appen behöver tillstånd för att kunna schemalägga påminnelser på exakta tider. Vill du ge tillstånd?")
                        .setPositiveButton("Tillåt", (dialog, which) -> {
                            try {
                                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                                startActivity(intent);
                                prefs.edit().putBoolean("exact_alarm_prompt_shown", true).apply();
                            } catch (Exception e) {
                                Log.e("AlarmPermission", "Error requesting exact alarm permission", e);
                            }
                        })
                        .setNegativeButton("Nej tack", (dialog, which) -> {
                            Toast.makeText(this, "Exakta larm är inte aktiverade, vilket kan påverka påminnelser.", Toast.LENGTH_SHORT).show();
                            prefs.edit().putBoolean("exact_alarm_prompt_shown", true).apply();
                        })
                        .show();
            }
        }
    }

    private void showNotificationPermissionOnce() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isPromptShown = prefs.getBoolean("prompt_shown", false);

        if (!isPromptShown) {
            showNotificationPermissionDialog();
            prefs.edit().putBoolean("prompt_shown", true).apply();
        }
    }

}
