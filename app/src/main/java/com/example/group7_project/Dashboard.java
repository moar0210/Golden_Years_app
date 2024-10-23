package com.example.group7_project;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;

import com.example.group7_project.R;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class Dashboard extends AppCompatActivity {

    private LineChart lineChart;
    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private DatabaseReference moodDatabaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        lineChart = findViewById(R.id.line_chart); // Ensure this ID matches your layout
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");

        // Initialize Firebase database reference for moods
        if (auth.getCurrentUser() != null) {
            String uID = auth.getCurrentUser().getUid();
            moodDatabaseRef = database.getReference("moods/" + uID);
            fetchMoodData();
        } else {
            Log.e("Dashboard", "User not logged in.");
        }
    }

    private void fetchMoodData() {
        moodDatabaseRef.orderByKey().limitToLast(7).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    List<Entry> moodEntries = new ArrayList<>();
                    for (DataSnapshot daySnapshot : snapshot.getChildren()) {
                        for (DataSnapshot moodSnapshot : daySnapshot.getChildren()) {
                            Integer moodValue = moodSnapshot.child("mood").getValue(Integer.class);
                            if (moodValue != null) {
                                // Assume daySnapshot's key is the timestamp for the mood
                                long timestamp = Long.parseLong(daySnapshot.getKey());
                                int index = calculateIndex(timestamp);

                                // Ensure index is non-negative
                                if (index >= 0) {
                                    moodEntries.add(new Entry(index, moodValue));
                                } else {
                                    Log.w("Dashboard", "Negative index calculated: " + index + " for timestamp: " + timestamp);
                                }
                            }
                        }
                    }
                    // Sort moodEntries by x-value (timestamp)
                    moodEntries.sort((entry1, entry2) -> Float.compare(entry1.getX(), entry2.getX()));
                    updateChart(moodEntries);
                } else {
                    Log.d("Dashboard", "No mood data available.");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Dashboard", "Error fetching mood data: " + error.getMessage());
            }
        });
    }

    private void updateChart(List<Entry> moodEntries) {
        LineDataSet dataSet = new LineDataSet(moodEntries, "Mood Data");
        dataSet.setColor(Color.RED);
        dataSet.setValueTextColor(Color.BLACK);
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.invalidate(); // Refresh the chart
    }

    private int calculateIndex(long timestamp) {
        long difference = System.currentTimeMillis() - timestamp;
        if (difference < 0) {
            return 0; // or any other default index that makes sense for your chart
        }
        return (int) (difference / (24 * 60 * 60 * 1000));
    }
}