package com.example.group7_project;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class Dashboard extends BaseActivity {

    private FirebaseAuth mAuth;
    private FirebaseUser currentUser;
    private FirebaseDatabase database;
    private DatabaseReference databaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize FirebaseAuth and Database
        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");

        // Check if user is signed in
        if (currentUser == null) {
            Toast.makeText(Dashboard.this, "Please log in first.", Toast.LENGTH_SHORT).show();
            Log.d("Dashboard", "FirebaseAuth currentUser is null");
            return;  // Stop execution if no user is signed in
        } else {
            Log.d("Dashboard", "FirebaseAuth currentUser: " + currentUser.getEmail());
        }

        // Find the button by its ID
        // Inside your onCreate method
        Button avgMoodButton = findViewById(R.id.avg_mood_day);
        avgMoodButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                long today = System.currentTimeMillis(); // Get current time
                Log.d("Dashboard", "Button clicked, fetching average mood for today: " + today);

                getAvgMoodDay(today, new IDataCallBack() {
                    @Override
                    public void onDataRetrieved(int avgMood) {
                        Log.d("Dashboard", "Average Mood Retrieved: " + avgMood);
                        Toast.makeText(Dashboard.this, "Average Mood: " + avgMood, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onDataExists(boolean dataExists) {
                        // This method may not be necessary, but you can log if needed
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Log.e("Dashboard", "Error retrieving mood: " + errorMessage);
                        Toast.makeText(Dashboard.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onComplete() {
                        Log.d("Dashboard", "Mood retrieval completed.");
                    }
                });
            }
        });
    }

    public void getAvgMoodDay(long day, IDataCallBack callBack) {
        final List<Integer> moodValues = new ArrayList<>();  // List to hold all mood values

        getMoodForDay(day, new IDataCallBack() {
            @Override
            public void onDataRetrieved(int mood) {
                moodValues.add(mood);  // Add retrieved mood to the list
                Log.d("Dashboard", "Mood retrieved: " + mood);
            }

            @Override
            public void onDataExists(boolean dataExists) {
                // This method may not be necessary, but you can log if needed
            }

            @Override
            public void onError(String errorMessage) {
                Log.e("Dashboard", "Error in getAvgMoodDay: " + errorMessage);
                callBack.onError(errorMessage);  // Pass the error back to the caller
            }

            @Override
            public void onComplete() {
                Log.d("Dashboard", "Mood retrieval completed. Total moods: " + moodValues.size());
                // Calculate the average once all data is retrieved
                if (moodValues.size() > 0) {
                    int sum = 0;
                    for (int mood : moodValues) {
                        sum += mood;
                    }
                    float avg = (float) sum / moodValues.size();
                    callBack.onDataRetrieved(Math.round(avg));  // Send back the rounded average mood
                } else {
                    callBack.onError("No moods found for the day.");
                }
            }
        });
    }

    public void getMoodForDay(long timestamp, IDataCallBack callBack) {
        if (currentUser == null) {
            callBack.onError("User does not exist.");
            return;
        }

        String uID = currentUser.getUid();
        long startOfDay = getStartOfDay(timestamp);
        long endOfDay = getEndOfDay(timestamp);

        // Adjust the database reference to get all moods for the day
        databaseRef = database.getReference("moods/" + uID + "/" + startOfDay);
        Log.d("Dashboard", "Fetching moods from " + startOfDay + " to " + endOfDay);

        databaseRef.orderByKey().startAt(String.valueOf(startOfDay)).endAt(String.valueOf(endOfDay))
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            Log.d("Dashboard", "Data exists for mood retrieval.");
                            for (DataSnapshot s : snapshot.getChildren()) {
                                // Assuming "mood" is stored directly under each timestamp
                                Integer mood = s.child("mood").getValue(Integer.class);
                                if (mood != null) {
                                    callBack.onDataRetrieved(mood);
                                } else {
                                    callBack.onError("Unable to retrieve mood.");
                                }
                            }
                            callBack.onComplete();  // Notify completion of retrieval
                        } else {
                            Log.d("Dashboard", "No mood registered for the day.");
                            callBack.onError("No mood registered for the day.");
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callBack.onError(error.getMessage());
                    }
                });
    }

    public long getStartOfDay(long timestamp) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(timestamp);
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day.getTimeInMillis();
    }

    private long getEndOfDay(long timestamp) {
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(timestamp);
        day.set(Calendar.HOUR_OF_DAY, 23);
        day.set(Calendar.MINUTE, 59);
        day.set(Calendar.SECOND, 59);
        day.set(Calendar.MILLISECOND, 999);
        return day.getTimeInMillis();
    }
}