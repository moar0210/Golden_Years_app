package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class MoodHandler extends AppCompatActivity {

    private static final int WEEK       = 7;
    private static final int HAPPY      = 4;
    private static final int ENERGETIC  = 3;
    private static final int SATISFIED  = 2;
    private static final int RELAXED    = 1;
    private static final int NEUTRAL    = 0;
    private static final int WORRIED    = -1;
    private static final int FRUSTRATED = -2;
    private static final int TIRED      = -3;
    private static final int SAD        = -4;

    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    FirebaseDatabase database;
    DatabaseReference databaseRef;
    Button happy, energetic, satisfied, relaxed, neutral, worried, frustrated, tired, sad;
    Button back, read;

    @Override
    public void onStart(){
        super.onStart();
        currentUser = mAuth.getCurrentUser();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.window_mood);
        mAuth = FirebaseAuth.getInstance();

        happy       = findViewById(R.id.button_happy);
        energetic   = findViewById(R.id.button_energetic);
        satisfied   = findViewById(R.id.button_satisfied);
        relaxed     = findViewById(R.id.button_relaxed);
        neutral     = findViewById(R.id.button_neutral);
        worried     = findViewById(R.id.button_worried);
        frustrated  = findViewById(R.id.button_frustrated);
        tired       = findViewById(R.id.button_tired);
        sad         = findViewById(R.id.button_sad);
        createListeners(happy, energetic, satisfied, relaxed, neutral, worried, frustrated, tired, sad);

        back = findViewById(R.id.back_button);
        back.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                mainView();
            }
        });

        // BUTTON TO TEST READING
        read = findViewById(R.id.read_mood);
        read.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                getMood(getDate());
            }
        });
    }

    public String getDate(){
        Date date = Calendar.getInstance().getTime();
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yy");
        String formattedDate = formatter.format(date);
        return formattedDate;
    }

    public void getMood(String date) {
        if (currentUser == null) {
            Toast.makeText(MoodHandler.this, "User not authenticated.", Toast.LENGTH_SHORT).show();
            return;
        }

        String uID = currentUser.getUid();
        databaseRef = database.getReference("moods/" + uID + "/" + date + "/mood");

        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    Integer mood = dataSnapshot.getValue(Integer.class);
                    if (mood != null) {
                        Toast.makeText(MoodHandler.this, "Retrieved mood: " + mood, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MoodHandler.this, "Mood not found.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MoodHandler.this, "No mood entry for this date.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                Toast.makeText(MoodHandler.this, "Database error: " + databaseError.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    /*public void getWeekAvgMood(String monday){
        int days = 0;
        int moods[];
        String date = getDate();
        for (int i = 0; i < WEEK; i++){
            moods[i] = getMood(date);
        }
    }*/

    private void handleMood(int mood){
        String msg = "";
        switch(mood) {
            case HAPPY:     msg = "Happy";      break;
            case ENERGETIC: msg = "Energetic";  break;
            case SATISFIED: msg = "Satisfied";  break;
            case RELAXED:   msg = "Relaxed";    break;
            case NEUTRAL:   msg = "Neutral";    break;
            case WORRIED:   msg = "Worried";    break;
            case FRUSTRATED:msg = "Frustrated"; break;
            case TIRED:     msg = "Tired";      break;
            case SAD:       msg = "Sad";        break;
        }
        Toast.makeText(MoodHandler.this, "Entered mood: " + msg, Toast.LENGTH_SHORT).show();
        writeMood(mood);
    }

    private void writeMood(int mood){
        if(currentUser != null){
            String uID = currentUser.getUid();
            String date = getDate();
            databaseRef = database.getReference("moods/" + uID + "/" + date + "/mood");
            databaseRef.setValue(mood).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(MoodHandler.this, "Mood saved successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MoodHandler.this, "Failed to save mood", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void createListeners(Button happy, Button energetic, Button satisfied, Button relaxed, Button neutral, Button worried, Button frustrated, Button tired, Button sad){
        happy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(HAPPY);
            }
        });
        energetic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(ENERGETIC);
            }
        });
        satisfied.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(SATISFIED);
            }
        });
        relaxed.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(RELAXED);
            }
        });
        neutral.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(NEUTRAL);
            }
        });
        worried.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(WORRIED);
            }
        });
        frustrated.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(FRUSTRATED);
            }
        });
        tired.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(TIRED);
            }
        });
        sad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleMood(SAD);
            }
        });
    }

    private void mainView(){
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }
}