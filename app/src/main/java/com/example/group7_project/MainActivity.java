package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
<<<<<<< Updated upstream
=======
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
>>>>>>> Stashed changes

public class MainActivity extends AppCompatActivity {

    Button buttonLogout;
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        buttonLogout = findViewById(R.id.logout);
        textView = findViewById(R.id.user);
        Button buttonActivity = findViewById(R.id.activitys);

        if(user == null){
            loginView();
        }
        else{
            textView.setText("Welcome "+user.getDisplayName()+"!");
        }


        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                loginView();
            }
        });

        buttonActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), ActivityPage.class);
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
<<<<<<< Updated upstream
=======


    // Metod för att hämta dagens poäng
    private void getDailyPoints() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Log.d("Firebase", "No current user logged in");
            return; // Avsluta metoden om ingen användare är inloggad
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
                    pointsView.setText("Total points today: 0"); // Visa 0 poäng om inga aktiviteter hittas
                    return; // Avsluta metoden om inga aktiviteter hittas
                }

                int totalPoints = 0;
                for (DataSnapshot activitySnapshot : snapshot.getChildren()) {
                    Log.d("Firebase", "Activity snapshot: " + activitySnapshot.getKey()); // Logga varje aktivitetsnyckel

                    UserActivity activity = activitySnapshot.getValue(UserActivity.class);
                    if (activity == null) {
                        Log.w("Firebase", "Failed to parse activity data");
                        continue; // Hoppa över aktiviteten om den inte kan parsas
                    }

                    Log.d("Firebase", "Activity data: " + activity); // Logga aktivitetsdata

                    long timestamp = activity.getTimestamp();
                    if (isToday(timestamp)) {
                        totalPoints += activity.getPoints();
                    }
                }

                Log.d("Firebase", "Total points today: " + totalPoints);
                pointsView.setText("Total points today: " + totalPoints);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("Firebase", "Error reading activities", error.toException());
                pointsView.setText("Error loading points"); // Visa ett felmeddelande om det uppstår ett fel
            }
        });
    }
    /*private char getUserName() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            return;
        }
        else {
            return user;
        }
    }*/

    // MEtod kontroll om aktivitet va idag
    private boolean isToday(long timestamp) {
        // Hämta aktuell tidszon
        TimeZone timeZone = TimeZone.getDefault();

        // Skapa kalenderinstanser för UTC och aktuell tidszon
        Calendar utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        Calendar localCalendar = Calendar.getInstance(timeZone);

        // Ställ in tiden till 00:00:00 i UTC
        utcCalendar.set(Calendar.HOUR_OF_DAY, 0);
        utcCalendar.set(Calendar.MINUTE, 0);
        utcCalendar.set(Calendar.SECOND, 0);
        utcCalendar.set(Calendar.MILLISECOND, 0);

        // Konvertera UTC-tiden till lokal tid
        long startOfDay = utcCalendar.getTimeInMillis() + timeZone.getOffset(utcCalendar.getTimeInMillis());
        long endOfDay = startOfDay + (24 * 60 * 60 * 1000) - 1;

        return timestamp >= startOfDay && timestamp <= endOfDay;
    }
>>>>>>> Stashed changes
}
