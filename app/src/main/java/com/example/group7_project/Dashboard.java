package com.example.group7_project;

import android.content.Intent;
import android.graphics.Color;
import android.media.Image;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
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

    private ImageView back;
    private LineChart lineChart;
    private List<Entry> moodEntries = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        mAuth = FirebaseAuth.getInstance();
        currentUser = mAuth.getCurrentUser();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
        lineChart = findViewById(R.id.line_chart);

        if (currentUser == null) {
            Toast.makeText(Dashboard.this, "Please log in first.", Toast.LENGTH_SHORT).show();
            Log.d("Dashboard", "FirebaseAuth currentUser is null");
            return;
        } else {
            Log.d("Dashboard", "FirebaseAuth currentUser: " + currentUser.getEmail());
        }

        long today = System.currentTimeMillis();
        displayChart(today);

        back = findViewById(R.id.back_button_mood);
        back.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    public void getAvgMoodDay(long day, IDataCallBack callBack) {
        final List<Integer> moodValues = new ArrayList<>();

        getMoodForDay(day, new IDataCallBack() {
            @Override
            public void onDataRetrieved(int mood) {
                moodValues.add(mood);
                Log.d("Dashboard", "Mood retrieved: " + mood);
            }

            @Override
            public void onDataExists(boolean dataExists) {}

            @Override
            public void onError(String errorMessage) {
                Log.e("Dashboard", "Error in getAvgMoodDay: " + errorMessage);
                callBack.onError(errorMessage);
            }

            @Override
            public void onComplete() {
                Log.d("Dashboard", "Mood retrieval completed. Total moods: " + moodValues.size());
                if (moodValues.size() > 0) {
                    int sum = 0;
                    for (int mood : moodValues) {
                        sum += mood;
                    }
                    float avg = (float) sum / moodValues.size();
                    callBack.onDataRetrieved(Math.round(avg));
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

        databaseRef = database.getReference("moods/" + uID + "/" + startOfDay);
        Log.d("Dashboard", "Fetching moods from " + startOfDay + " to " + endOfDay);

        databaseRef.orderByKey().startAt(String.valueOf(startOfDay)).endAt(String.valueOf(endOfDay))
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            Log.d("Dashboard", "Data exists for mood retrieval.");
                            for (DataSnapshot s : snapshot.getChildren()) {
                                Integer mood = s.child("mood").getValue(Integer.class);
                                if (mood != null) {
                                    callBack.onDataRetrieved(mood);
                                } else {
                                    callBack.onError("Unable to retrieve mood.");
                                }
                            }
                            callBack.onComplete();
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

    private void displayChart(long today) {
        // Fetch mood for today
        getAvgMood(today, 0);

        // Fetch moods for the last 7 days (including today)
        for (int i = 1; i <= 6; i++) {  // 6 days before today (7 days total)
            long previousDay = today - (i * 24 * 60 * 60 * 1000); // Go back 'i' days
            getAvgMood(previousDay, i);  // Fetch and display mood for each previous day
        }

        // Set up x-axis labels
        setupXAxis();
    }

    private void setupXAxis() {
        // Create a ValueFormatter to format the x-axis labels as days of the week
        lineChart.getXAxis().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                // 'value' corresponds to the index of the x-axis, e.g., 0 for today, 1 for yesterday, etc.
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.DAY_OF_YEAR, -(int) value); // Go back 'value' days
                int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

                // Return the name of the day (e.g., "Mon", "Tue")
                switch (dayOfWeek) {
                    case Calendar.MONDAY: return "Mon";
                    case Calendar.TUESDAY: return "Tue";
                    case Calendar.WEDNESDAY: return "Wed";
                    case Calendar.THURSDAY: return "Thu";
                    case Calendar.FRIDAY: return "Fri";
                    case Calendar.SATURDAY: return "Sat";
                    case Calendar.SUNDAY: return "Sun";
                    default: return "";
                }
            }
        });

        // Set the number of labels to 7 (one for each day)
        lineChart.getXAxis().setLabelCount(7, true);

        // Position the labels at the bottom
        lineChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);

        // Enable grid lines if needed
        lineChart.getXAxis().setDrawGridLines(true);
    }

    private void updateChart(float moodValue, int index) {
        // Add the new mood entry with index as the X-axis value (day index)
        moodEntries.add(new Entry(index, moodValue));

        // Create the dataset from the updated entries
        LineDataSet dataSet = new LineDataSet(moodEntries, "Average Mood Over Last 14 Days");
        dataSet.setColor(Color.RED);
        dataSet.setValueTextColor(Color.BLACK);

        // Style the line chart
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setDrawValues(true);

        // Set the updated dataset to the chart
        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);

        // Configure the Y-axis to show values from -4 to 4
        lineChart.getAxisLeft().setAxisMinimum(-4f);
        lineChart.getAxisLeft().setAxisMaximum(4f);

        // Optionally, disable the right Y-axis
        lineChart.getAxisRight().setEnabled(false);

        // Refresh the chart
        lineChart.invalidate();
    }

    private void getAvgMood(long day, int index) {
        getAvgMoodDay(day, new IDataCallBack() {
            @Override
            public void onDataRetrieved(int avgMood) {
                Log.d("Dashboard", "Average Mood Retrieved for day " + index + ": " + avgMood);
                Toast.makeText(Dashboard.this, "Average Mood: " + avgMood, Toast.LENGTH_SHORT).show();
                updateChart(avgMood, index);  // Add the mood data point to the chart
            }

            @Override
            public void onDataExists(boolean dataExists) {}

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
}