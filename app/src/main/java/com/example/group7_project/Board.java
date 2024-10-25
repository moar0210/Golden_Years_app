package com.example.group7_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.group7_project.leaderboard.ViewLeaderboardActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.*;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class Board extends BaseActivity {

    private LineChart lineChart;
    private BarChart activityBarChart;
    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private DatabaseReference moodDatabaseRef;
    private DatabaseReference activitiesRef; // Reference to activities

    ImageView setting, buttonActivity, buttonHome;
    Button leaderboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.board);

        setting = findViewById(R.id.nav_settings);
        setting.setOnClickListener(view -> {
            Intent intent = new Intent(Board.this, Settings.class);
            startActivity(intent);
            finish();
        });

        leaderboard = findViewById(R.id.leaderboard_button);
        leaderboard.setOnClickListener(view -> {
            Intent intent = new Intent(Board.this, ViewLeaderboardActivity.class);
            startActivity(intent);
            finish();
        });

        buttonActivity = findViewById(R.id.nav_goals);
        buttonActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), UserActivityHabbit.class);
                startActivity(intent);
                finish();
            }
        });

        buttonHome = findViewById(R.id.nav_home);
        buttonHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                mainViev();
            }
        });

        lineChart = findViewById(R.id.line_chart);
        activityBarChart = findViewById(R.id.activity_bar_chart); // New chart for activities

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");

        if (auth.getCurrentUser() != null) {
            String uID = auth.getCurrentUser().getUid();
            moodDatabaseRef = database.getReference("moods/" + uID);
            activitiesRef = database.getReference("activities/" + uID); // Fetching user activities
            fetchMoodData();
            fetchActivityData();
        } else {
            Log.e("Dashboard", "User not logged in.");
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchMoodData() {
        moodDatabaseRef.orderByKey().limitToLast(7).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    List<Entry> moodEntries = new ArrayList<>();
                    int index = 0;
                    for (DataSnapshot daySnapshot : snapshot.getChildren()) {
                        for (DataSnapshot moodSnapshot : daySnapshot.getChildren()) {
                            Integer moodValue = moodSnapshot.child("mood").getValue(Integer.class);
                            if (moodValue != null) {
                                moodEntries.add(new Entry(index, moodValue));
                            }
                        }
                        index++;
                    }
                    updateMoodChart(moodEntries);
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

    private void updateMoodChart(List<Entry> moodEntries) {
        if (moodEntries.isEmpty()) {
            Log.d("Dashboard", "No mood entries to display.");
            return;
        }

        moodEntries.sort((entry1, entry2) -> Float.compare(entry1.getX(), entry2.getX()));

        LineDataSet dataSet = new LineDataSet(moodEntries, "Average Mood");
        dataSet.setColor(Color.RED);
        dataSet.setCircleColor(Color.BLACK);
        dataSet.setCircleHoleColor(Color.BLACK);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextColor(Color.WHITE);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);
        lineChart.getAxisLeft().setEnabled(false);

        XAxis xAxis = lineChart.getXAxis();
        YAxis yAxis = lineChart.getAxisRight();

        xAxis.setAxisMinimum(moodEntries.get(0).getX());
        xAxis.setAxisMaximum(moodEntries.get(moodEntries.size() - 1).getX());
        xAxis.setValueFormatter(new MoodXAxisValueFormatter());

        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);

        yAxis.setAxisMinimum(-4f);
        yAxis.setAxisMaximum(4f);
        yAxis.setValueFormatter(new Board.MoodValueFormatter());

        lineChart.invalidate();
    }

    class MoodXAxisValueFormatter extends ValueFormatter {
        @Override
        public String getAxisLabel(float value, AxisBase axis) {
            int dayIndex = Math.round(value);
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_YEAR, -(6 - dayIndex));

            SimpleDateFormat dateFormat = new SimpleDateFormat("EEE", Locale.getDefault());
            return dateFormat.format(calendar.getTime());
        }
    }

    class MoodValueFormatter extends ValueFormatter {
        private final String[] moods = {
                "Sad",          // -4
                "Tired",        // -3
                "Frustrated",   // -2
                "Worried",      // -1
                "Neutral",      // 0
                "Relaxed",      // 1
                "Satisfied",    // 2
                "Energetic",    // 3
                "Happy"         // 4
        };

        @Override
        public String getAxisLabel(float value, AxisBase axis) {
            int index = Math.round(value);
            if (index >= -4 && index <= 4) {
                return moods[index + 4];
            }
            return "";
        }
    }

    private void fetchActivityData() {
        activitiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Map<String, Integer> totalActivities = new HashMap<>();
                Map<String, Integer> completedActivities = new HashMap<>();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                Calendar cal = Calendar.getInstance();
                cal.add(Calendar.DAY_OF_YEAR, -7);
                Date sevenDaysAgoDate = cal.getTime();

                for (DataSnapshot activitySnapshot : snapshot.getChildren()) {
                    String dateStr = activitySnapshot.child("date").getValue(String.class);
                    try {
                        Date activityDate = sdf.parse(dateStr);
                        if (activityDate != null && !activityDate.before(sevenDaysAgoDate)) {
                            String activityName = activitySnapshot.child("name").getValue(String.class);
                            Boolean isDone = activitySnapshot.child("done").getValue(Boolean.class);
                            if (activityName != null) {
                                totalActivities.put(activityName, totalActivities.getOrDefault(activityName, 0) + 1);
                                if (isDone != null && isDone) {
                                    completedActivities.put(activityName, completedActivities.getOrDefault(activityName, 0) + 1);
                                }
                            }
                        }
                    } catch (Exception e) {}
                }

                updateActivityChart(totalActivities, completedActivities);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Dashboard", "Error fetching activity data: " + error.getMessage());
            }
        });
    }



    private void updateActivityChart(Map<String, Integer> totalActivities, Map<String, Integer> completedActivities) {
        if (totalActivities.isEmpty()) {
            Log.d("Dashboard", "No activity data to display.");
            return;
        }

        List<BarEntry> entries = new ArrayList<>();
        final List<String> labels = new ArrayList<>();

        List<String> sortedActivities = new ArrayList<>(totalActivities.keySet());
        sortedActivities.sort((a, b) -> completedActivities.getOrDefault(b, 0) - completedActivities.getOrDefault(a, 0));

        int maxCompletedCount = 0;

        for (int i = 0; i < sortedActivities.size(); i++) {
            String activityName = sortedActivities.get(i);
            int totalCount = totalActivities.getOrDefault(activityName, 0);
            int completedCount = completedActivities.getOrDefault(activityName, 0);
            float consistency = totalCount > 0 ? ((float) completedCount / totalCount) * 100 : 0;

            BarEntry entry = new BarEntry(i, completedCount);
            entry.setData(consistency);
            entries.add(entry);

            labels.add(activityName);

            if (completedCount > maxCompletedCount) {
                maxCompletedCount = completedCount;
            }
        }

        BarDataSet dataSet = new BarDataSet(entries, "Activity Frequency");
        dataSet.setColor(Color.parseColor("#42A5F5")); // Blue
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextSize(12f);

        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getBarLabel(BarEntry barEntry) {
                float consistency = (float) barEntry.getData();
                return String.format("%.0f%%", consistency);
            }
        });

        BarData barData = new BarData(dataSet);
        int numberOfActivities = sortedActivities.size();
        float barWidth = numberOfActivities > 0 ? (float) 0.9 / numberOfActivities : 0.9f;
        barData.setBarWidth(barWidth);

        activityBarChart.setData(barData);
        activityBarChart.setFitBars(true);
        activityBarChart.getDescription().setEnabled(false);

        XAxis xAxis = activityBarChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setLabelRotationAngle(-45);

        YAxis leftAxis = activityBarChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setGranularity(1f);
        leftAxis.setGranularityEnabled(true);

        int maxFrequency = getMaxFrequency(completedActivities);
        leftAxis.setAxisMaximum(maxFrequency + 1.5f);

        activityBarChart.getAxisRight().setEnabled(false);

        activityBarChart.setExtraBottomOffset(10f);

        activityBarChart.invalidate();
    }


    private int getMaxFrequency(Map<String, Integer> completedActivities) {
        int max = 0;
        for (int freq : completedActivities.values()) {
            if (freq > max) {
                max = freq;
            }
        }
        return max;
    }

    private void mainViev() {
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
        finish();
    }
}
