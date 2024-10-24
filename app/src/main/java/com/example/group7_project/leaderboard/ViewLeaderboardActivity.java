package com.example.group7_project.leaderboard;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.group7_project.Board;
import com.example.group7_project.R;
import com.example.group7_project.UserActivityHabbit;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ViewLeaderboardActivity extends AppCompatActivity {

    private RecyclerView leaderboardRecyclerView;
    private LeaderboardAdapter leaderboardAdapter;
    private DatabaseReference databaseReference;

    private RecyclerView activity1Leaderboard, activity2Leaderboard, activity3Leaderboard;
    private TextView activity1Name, activity2Name, activity3Name;
    private LeaderboardAdapter activity1Adapter, activity2Adapter, activity3Adapter;
    ImageView backbutton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_leaderboard);
        backbutton = findViewById(R.id.back_button_for_leaderboard);

        // Leaderboard over all users for all activities combined. (TOP 10)
        leaderboardRecyclerView = findViewById(R.id.leaderboard_recycler_view);
        leaderboardRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        leaderboardAdapter = new LeaderboardAdapter();
        leaderboardRecyclerView.setAdapter(leaderboardAdapter);

        // Leaderboard for the top 3 most popular activities. (TOP 5)
        activity1Leaderboard = findViewById(R.id.activity1_leaderboard);
        activity2Leaderboard = findViewById(R.id.activity2_leaderboard);
        activity3Leaderboard = findViewById(R.id.activity3_leaderboard);

        activity1Name = findViewById(R.id.activity1_name);
        activity2Name = findViewById(R.id.activity2_name);
        activity3Name = findViewById(R.id.activity3_name);
        activity1Adapter = new LeaderboardAdapter();
        activity2Adapter = new LeaderboardAdapter();
        activity3Adapter = new LeaderboardAdapter();
        activity1Leaderboard.setLayoutManager(new LinearLayoutManager(this));
        activity2Leaderboard.setLayoutManager(new LinearLayoutManager(this));
        activity3Leaderboard.setLayoutManager(new LinearLayoutManager(this));
        activity1Leaderboard.setAdapter(activity1Adapter);
        activity2Leaderboard.setAdapter(activity2Adapter);
        activity3Leaderboard.setAdapter(activity3Adapter);

        backbutton.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), Board.class);
            startActivity(intent);
            finish();
        });

        databaseReference = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app").getReference("activities");
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                List<UserScoreActivity> userScores = new ArrayList<>();
                Map<String, Integer> userTotalScores = new HashMap<>();

                long oneMonthAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000); // Timestamp for a mounth back.

                // Get the total points for each user.
                for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                    String userId = userSnapshot.getKey();
                    int totalScore = 0;

                    for (DataSnapshot activitySnapshot : userSnapshot.getChildren()) {
                        if (activitySnapshot.child("done").getValue(Boolean.class)) {
                            long activityTimestamp = activitySnapshot.child("timestamp").getValue(Long.class);
                            if (activityTimestamp >= oneMonthAgo) {
                                int activityScore = activitySnapshot.child("points").getValue(Integer.class);
                                totalScore += activityScore;
                            }
                        }
                    }
                    userTotalScores.put(userId, totalScore);
                }

                // Get user names from USERS in the databases.
                DatabaseReference usersReference = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app").getReference("users");

                usersReference.addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot usersSnapshot) {
                        // Leaderboard over all users for all activities combined. (TOP 10)
                        for (Map.Entry<String, Integer> entry : userTotalScores.entrySet()) {
                            String userId = entry.getKey();
                            int score = entry.getValue();

                            String userName = userId; // If the activity is missing name. (user has been deleted)
                            if (usersSnapshot.hasChild(userId) && usersSnapshot.child(userId).hasChild("name")) {
                                userName = usersSnapshot.child(userId).child("name").getValue(String.class);
                            }
                            userScores.add(new UserScoreActivity(userName, score));
                        }

                        Collections.sort(userScores, (a, b) -> b.getScore() - a.getScore());
                        leaderboardAdapter.setUserScores(userScores.subList(0, Math.min(userScores.size(), 10)));

                        // Get the top 3 most popular activities and show the top 5 users in each activity.
                        Map<String, Integer> activityPopularity = new HashMap<>();
                        for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                            for (DataSnapshot activitySnapshot : userSnapshot.getChildren()) {
                                if (activitySnapshot.child("done").getValue(Boolean.class)) {
                                    long activityTimestamp = activitySnapshot.child("timestamp").getValue(Long.class); // Anta att du har en "timestamp" fält
                                    if (activityTimestamp >= oneMonthAgo) { // Kontrollera om aktiviteten är inom en månad
                                        String activityName = activitySnapshot.child("name").getValue(String.class);
                                        activityPopularity.put(activityName, activityPopularity.getOrDefault(activityName, 0) + 1);
                                    }
                                }
                            }
                        }

                        // Sorting activities by popularity to get the top 3.
                        LinkedHashMap<String, Integer> sortedActivities = activityPopularity.entrySet().stream()
                                .sorted(Collections.reverseOrder(Map.Entry.comparingByValue()))
                                .limit(3)
                                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (e1, e2) -> e1, LinkedHashMap::new));

                        int i = 0;
                        for (Map.Entry<String, Integer> entry : sortedActivities.entrySet()) {
                            String activityName = entry.getKey();
                            // Get toplist for each activity that is in top 3.
                            List<UserScoreActivity> activityLeaderboard = new ArrayList<>();
                            for (DataSnapshot userSnapshot : dataSnapshot.getChildren()) {
                                String userId = userSnapshot.getKey();
                                int activityScore = 0;

                                for (DataSnapshot activitySnapshot : userSnapshot.getChildren()) {
                                    if (activitySnapshot.child("done").getValue(Boolean.class) &&
                                            activitySnapshot.child("name").getValue(String.class).equals(activityName)) {
                                        long activityTimestamp = activitySnapshot.child("timestamp").getValue(Long.class); // Anta att du har en "timestamp" fält
                                        if (activityTimestamp >= oneMonthAgo) { // Kontrollera om aktiviteten är inom en månad
                                            activityScore += activitySnapshot.child("points").getValue(Integer.class);
                                        }
                                    }
                                }

                                if (activityScore > 0) {
                                    // Get the username to display.
                                    String userName = userId; // If username is missing then use USERID.
                                    if (usersSnapshot.hasChild(userId) && usersSnapshot.child(userId).hasChild("name")) {
                                        userName = usersSnapshot.child(userId).child("name").getValue(String.class);
                                    }
                                    activityLeaderboard.add(new UserScoreActivity(userName, activityScore));
                                }
                            }

                            Collections.sort(activityLeaderboard, (a, b) -> b.getScore() - a.getScore());

                            if (i == 0) {
                                activity1Name.setText(activityName);
                                activity1Adapter.setUserScores(activityLeaderboard.subList(0, Math.min(activityLeaderboard.size(), 5)));
                            } else if (i == 1) {
                                activity2Name.setText(activityName);
                                activity2Adapter.setUserScores(activityLeaderboard.subList(0, Math.min(activityLeaderboard.size(), 5)));
                            } else if (i == 2) {
                                activity3Name.setText(activityName);
                                activity3Adapter.setUserScores(activityLeaderboard.subList(0, Math.min(activityLeaderboard.size(), 5)));
                            }
                            i++;
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                        Log.e("ViewLeaderboardActivity", "Database Error: " + databaseError.getMessage());
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e("ViewLeaderboardActivity", "Database Error: " + databaseError.getMessage());
            }
        });
    }
}