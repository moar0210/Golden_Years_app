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

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.group7_project.leaderboard.ViewLeaderboardActivity;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class Board extends BaseActivity {

    private LineChart lineChart;
    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private DatabaseReference moodDatabaseRef;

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

        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");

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
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                int dayIndex = Math.round(value);
                Calendar calendar = Calendar.getInstance();
                calendar.add(Calendar.DAY_OF_YEAR, -(6 - dayIndex));

                SimpleDateFormat dateFormat = new SimpleDateFormat("EEE", Locale.getDefault());
                return dateFormat.format(calendar.getTime());
            }
        });

        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);

        yAxis.setAxisMinimum(-4f);
        yAxis.setAxisMaximum(4f);
        yAxis.setValueFormatter(new Board.MoodValueFormatter());

        lineChart.invalidate();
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

    private void mainViev(){
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
        finish();
    }
}
