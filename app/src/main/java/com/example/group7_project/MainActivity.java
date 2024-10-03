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
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    Button buttonLogout;
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView;
    TextView pointsView;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        //Används för att hantera systemets insättningar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        buttonLogout = findViewById(R.id.logout);
        textView = findViewById(R.id.user);
        pointsView = findViewById(R.id.daily_points);
        Button buttonActivity = findViewById(R.id.activitys);

        if(user == null){
            loginView();
        }
        else{
            textView.setText(user.getEmail());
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
        //Hämta och visa dagens poäng
        getDailyPoints();
    }

    private void loginView(){
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }

    // Metod för att hämta dagens poäng
    private void getDailyPoints(){
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if(currentUser != null) {
            Log.d("Firebase", "getDailyPoints method started"); // check log
            String userId = currentUser.getUid();
            DatabaseReference activitiesRef = FirebaseDatabase.getInstance().getReference("activities").child(userId);

            activitiesRef.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    int totalPoints = 0;

                    // loopar igenom aktiviteter och filtrerar aktiviteter för idag
                    for (DataSnapshot activitySnapshot : snapshot.getChildren()) {
                        Map<String, Object> activityData = (Map<String, Object>) activitySnapshot.getValue();

                        if(activityData != null) {
                            Long timestamp = (Long) activityData.get("timestamp"); //hämta server timestamp
                            Log.d("TimestampCheck", "Fetched activity with timestamp: " + timestamp);

                            String readableDate = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date(timestamp));
                            Log.d("TimestampCheck", "Converted timestamp: " + readableDate);

                            if(isToday(timestamp)) {
                                int points = ((Long) activityData.get("points")).intValue(); //hämta poäng
                                totalPoints += points;
                                Log.d("PointsCheck", "Activity points: " + points);
                            }
                        }
                    }

                    // Visa totalpoäng för dagen
                    Log.d("TotalpointsCheck", "Total points today: " + totalPoints);
                    pointsView.setText("Total points today: " + totalPoints);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    // hantera fel
                    Log.e("Firebase", "Error reading activities", error.toException());
                }
            });
        } else {
            Log.d("Firebase", "No current user logged in");
        }
    }

    // MEtod kontroll om aktivitet va idag
    private boolean isToday(long timestamp) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timestamp);

        Calendar today = Calendar.getInstance();

        Log.d("DateCheck", "Activity date: " + calendar.get(Calendar.YEAR) + "-" + calendar.get(Calendar.DAY_OF_YEAR));
        Log.d("DateCheck", "Today: " + today.get(Calendar.YEAR) + "-" + today.get(Calendar.DAY_OF_YEAR));

        return (calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR));
    }
}
