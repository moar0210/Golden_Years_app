package com.example.group7_project;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;

public class UserActivityManager {

    private DatabaseReference activitiesRef;
    private FirebaseAuth auth;
    private Context context;

    public UserActivityManager(Context context) {
        this.auth = FirebaseAuth.getInstance();
        this.context = context;
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            activitiesRef = FirebaseDatabase.getInstance().getReference("activities").child(userId);
        }
    }

    // Metod för att hämta veckopoäng

    public void getWeeklyPoints() {
        if(activitiesRef != null) {
            activitiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    int totalPoints = 0;

                    for (DataSnapshot activitySnapshot : snapshot.getChildren()) {
                        UserActivity activity = activitySnapshot.getValue(UserActivity.class);

                        if (activity != null && isWithinCurrentWeek(activity.getTimestamp())) {
                            totalPoints += activity.getPoints();
                        }
                    }

                    // Visa totalpoäng för veckan
                    Toast.makeText(context, "Total points this week: " + totalPoints, Toast.LENGTH_LONG).show();
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {

                    Log.e("Firebase", "Error reading activities", error.toException());
                }
            });
        } else {
            Log.e("Firebase", "User is not logged in or reference is null.");
        }
    }

    //Kontrollera om aktiviteten är inom denna vecka
    private boolean isWithinCurrentWeek(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY); //Sätt början på veckan till måndag
        long startOfWeek = calendar.getTimeInMillis();

        return timestamp >= startOfWeek; // Kontrollera om timestamp är inom nuvarande vecka
    }
}
