package com.example.group7_project;


import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.provider.Settings;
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
import java.util.UUID;


public class ActivityPage extends BaseActivity {
    DatabaseReference activitiesRef;
    FirebaseDatabase database;
    FirebaseAuth mAuth;


    private List<UserActivity> activities;
    private Calendar calendar;
    private LocalDate selectedDate;
    int repetition = 0;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_adctivity);


        EditText datePickerEditText = findViewById(R.id.date_picker);
       /*RadioButton dailyRadio = findViewById(R.id.daily_radio);
       RadioButton weeklyRadio = findViewById(R.id.weekly_radio);
       RadioButton biweeklyRadio = findViewById(R.id.biweekly_radio);
       RadioButton monthlyRadio = findViewById(R.id.monthly_radio);*/
        RadioGroup repetitionRadioGroup = findViewById(R.id.repetition_radio_group);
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


       /*dailyRadio.setOnClickListener(v -> repetition = 7); // 7 == daily
       weeklyRadio.setOnClickListener(v -> repetition = 1); // 1 == weekly
       biweeklyRadio.setOnClickListener(v -> repetition = 2); // 2 == biweekly
       monthlyRadio.setOnClickListener(v -> repetition = 4); // 4 == monthly*/


        repetitionRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.daily_radio) {
                repetition = 7;
            } else if (checkedId == R.id.weekly_radio) {
                repetition = 1;
            } else if (checkedId == R.id.biweekly_radio) {
                repetition = 2;
            } else if (checkedId == R.id.monthly_radio) {
                repetition = 4;
            }
            else if (checkedId == R.id.once_radio) {
                repetition = 0;
            }
        });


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
        String commonId = UUID.randomUUID().toString();


        List<Map<String, Object>> activityDataList = new ArrayList<>();
        LocalDate currentDate = selectedDate;
        LocalDate endDate = selectedDate.plusMonths(3); //Final will have 12 months instead.


        if (repetition == 0) {
            endDate = selectedDate;
        }


        while (!currentDate.isAfter(endDate)) {
            Map<String, Object> activityData = new HashMap<>();
            activityData.put("name", activity.getName());
            activityData.put("points", activity.getPoints());
            activityData.put("category", activity.getCategory());
            activityData.put("repetition", repetition);
            activityData.put("done", false);
            activityData.put("date", currentDate.toString());
            activityData.put("timestamp", ServerValue.TIMESTAMP);
            activityData.put("commonId", commonId);


            activityDataList.add(activityData);


            switch (repetition) {
                case 7:
                    currentDate = currentDate.plusDays(1);
                    break;
                case 1:
                    currentDate = currentDate.plusWeeks(1);
                    break;
                case 2:
                    currentDate = currentDate.plusWeeks(2);
                    break;
                case 4:
                    currentDate = currentDate.plusMonths(1);
                    break;
                default:
                    currentDate = endDate.plusDays(1);
                    break;
            }
        }


        for (Map<String, Object> data : activityDataList) {
            activitiesRef.child(currentUser.getUid()).push().setValue(data)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Log.d("Firebase", "Activity saved successfully.");
                            Toast.makeText(ActivityPage.this, "Activity added!", Toast.LENGTH_SHORT).show();

                            scheduleActivityReminder(activity.getName(), selectedDate, 15, 0);

                            Intent intent = new Intent(ActivityPage.this, ListOfActivities.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Log.d("Firebase", "Error saving activity data.", task.getException());
                        }
                    });
        }
    }


    private void scheduleActivityReminder(String activityName, LocalDate activityDate, int hour, int minute){
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.YEAR, activityDate.getYear());
        calendar.set(Calendar.MONTH, activityDate.getMonthValue() - 1);
        calendar.set(Calendar.DAY_OF_MONTH, activityDate.getDayOfMonth());
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);


        if (Calendar.getInstance().after(calendar)) {
            calendar.add(Calendar.DATE, 1);
        }


        Intent intent = new Intent(this, ReminderReceiver.class);
        intent.putExtra("reminder_type", "recurring_activity");
        intent.putExtra("activity_name", activityName);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this, activityName.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager != null && alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        pendingIntent
                );
            } else {
                requestExactAlarmPermission();
            }
        } else {
            if (alarmManager != null) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        }
    }


    private void requestExactAlarmPermission(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            } catch (Exception e) {
                Log.e("AlarmPermission", "Error requesting exact alarm permission", e);
            }
        }
    }
}
