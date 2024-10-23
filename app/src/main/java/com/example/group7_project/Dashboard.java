package com.example.group7_project;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;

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

public class Dashboard extends AppCompatActivity {

    private LineChart lineChart;
    private FirebaseAuth auth;
    private FirebaseDatabase database;
    private DatabaseReference moodDatabaseRef;
    private ImageView backButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        lineChart = findViewById(R.id.line_chart);
        lineChart.getAxisRight().setEnabled(false);
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");

        if (auth.getCurrentUser() != null) {
            String uID = auth.getCurrentUser().getUid();
            moodDatabaseRef = database.getReference("moods/" + uID);
            fetchMoodData();
        } else {
            Log.e("Dashboard", "User not logged in.");
        }

        backButton = findViewById(R.id.back_button_dash);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }
        });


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
                                long timestamp = Long.parseLong(daySnapshot.getKey());
                                int index = calculateIndex(timestamp);

                                if (index >= 0) {
                                    moodEntries.add(new Entry(index, moodValue));
                                } else {
                                    Log.w("Dashboard", "Negative index calculated: " + index + " for timestamp: " + timestamp);
                                }
                            }
                        }
                    }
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
        LineDataSet dataSet = new LineDataSet(moodEntries, "Average Mood");
        dataSet.setColor(Color.RED);
        dataSet.setCircleColor(Color.BLACK);
        dataSet.setCircleHoleColor(Color.BLACK);
        dataSet.setValueTextColor(Color.BLACK);
        dataSet.setValueTextColor(Color.WHITE);

        LineData lineData = new LineData(dataSet);
        lineChart.setData(lineData);
        lineChart.getDescription().setEnabled(false);

        XAxis xAxis = lineChart.getXAxis();
        YAxis yAxis = lineChart.getAxisLeft();
        xAxis.setValueFormatter(new ValueFormatter() {
            @Override
            public String getAxisLabel(float value, AxisBase axis) {
                long timestamp = System.currentTimeMillis() - ((long) value * 24 * 60 * 60 * 1000);
                Calendar calendar = Calendar.getInstance();
                calendar.setTimeInMillis(timestamp);
                SimpleDateFormat sdf = new SimpleDateFormat("E", Locale.getDefault());
                return sdf.format(calendar.getTime());
            }
        });

        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        yAxis.setAxisMinimum(-4f);
        yAxis.setAxisMaximum(4f);
        yAxis.setValueFormatter(new MoodValueFormatter());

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

    private int calculateIndex(long timestamp) {
        long difference = System.currentTimeMillis() - timestamp;
        if (difference < 0) {
            return 0;
        }
        return (int) (difference / (24 * 60 * 60 * 1000));
    }
}