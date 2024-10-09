package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class MainActivity extends AppCompatActivity {

    static final int MOOD_TIMER = 17;

    ImageView setting;
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView, todayspoints;
    Button r_mood_button;
    LinearLayout mood_container;
    ImageView buttonActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home1);

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        setting = findViewById(R.id.nav_settings);
        textView = findViewById(R.id.username_text);
        buttonActivity = findViewById(R.id.nav_goals);
        mood_container = findViewById(R.id.mood_container);
        TextView dateTextView = findViewById(R.id.date_text);
        String currentDate = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date());
        dateTextView.setText(currentDate);
        todayspoints  = findViewById(R.id.todays_points);

        if(user == null){
            loginView();
        }
        else{
            textView.setText(user.getDisplayName());
        }
        getDailyPoints();

        setting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                Intent intent = new Intent(MainActivity.this, Setting.class);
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
                Intent intent = new Intent(getApplicationContext(), MoodHandler.class);

                startActivity(intent);
                finish();
            }
        });
    }

    private void loginView(){
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }

    private void getDailyPoints() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Log.d("Firebase", "No current user logged in");
            return;
        }

        Log.d("Firebase", "getDailyPoints method started");
        String userId = currentUser.getUid();
        DatabaseReference activitiesRef = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app")
                .getReference("activities").child(userId);

        activitiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists()) {
                    Log.d("Firebase", "No activities found for user");
                    todayspoints.setText("Total points today: 0");
                    return;
                }

                int totalPoints = 0;
                for (DataSnapshot activitySnapshot : snapshot.getChildren()) {
                    Log.d("Firebase", "Activity snapshot: " + activitySnapshot.getKey());

                    UserActivity activity = activitySnapshot.getValue(UserActivity.class);
                    if (activity == null) {
                        Log.w("Firebase", "Failed to parse activity data");
                        continue;
                    }

                    Log.d("Firebase", "Activity data: " + activity);

                    long timestamp = activity.getTimestamp();
                    if (isToday(timestamp)) {
                        totalPoints += activity.getPoints();
                    }
                }

                Log.d("Firebase", "Total points today: " + totalPoints);
                todayspoints.setText("Total points today: " + totalPoints);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error reading activities", error.toException());
                todayspoints.setText("Error loading points");
            }
        });
    }

    private boolean isToday(long timestamp) {
        TimeZone timeZone = TimeZone.getDefault();

        Calendar utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        Calendar localCalendar = Calendar.getInstance(timeZone);

        utcCalendar.set(Calendar.HOUR_OF_DAY, 0);
        utcCalendar.set(Calendar.MINUTE, 0);
        utcCalendar.set(Calendar.SECOND, 0);
        utcCalendar.set(Calendar.MILLISECOND, 0);

        long startOfDay = utcCalendar.getTimeInMillis() + timeZone.getOffset(utcCalendar.getTimeInMillis());
        long endOfDay = startOfDay + (24 * 60 * 60 * 1000) - 1;

        return timestamp >= startOfDay && timestamp <= endOfDay;
    }
}
