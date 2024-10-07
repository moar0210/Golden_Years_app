package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class MoodHandler extends AppCompatActivity {

    private static final int HAPPY      = 4;
    private static final int ENERGETIC  = 3;
    private static final int SATISFIED  = 2;
    private static final int RELAXED    = 1;
    private static final int NEUTRAL    = 0;
    private static final int WORRIED    = -1;
    private static final int FRUSTRATED = -2;
    private static final int TIRED      = -3;
    private static final int SAD        = -4;

    long today = 0;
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
        today = System.currentTimeMillis();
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

        // BUTTON TO TEST READING MOOD FROM DATABASE
        read = findViewById(R.id.read_mood);
        read.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getMoodForDay(today, new IDataCallBack() {
                    @Override
                    public void onDataRetrieved(int mood) {
                        Toast.makeText(MoodHandler.this, "Retrieved mood: " + mood, Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onError(String errorMessage) {
                        Toast.makeText(MoodHandler.this, errorMessage, Toast.LENGTH_SHORT).show();
                    }
                    @Override
                    public void onDataExists(boolean exists){}
                });
            }
        });
    }

    public void getMoodForDay(long timestamp, IDataCallBack callBack){
        if(!userExists()){
            callBack.onError("User does not exist.");
            return;
        }

        String uID = currentUser.getUid();
        long startOfDay = getStartOfDay(timestamp);
        long endOfDay   = getEndOfDay(timestamp);
        databaseRef = database.getReference("moods/" + uID);
        databaseRef.orderByKey().startAt(String.valueOf(startOfDay)).endAt(String.valueOf(endOfDay))
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if(snapshot.exists()){
                            for(DataSnapshot s : snapshot.getChildren()){
                                Integer mood = s.child("mood").getValue(Integer.class);
                                if(mood != null)    callBack.onDataRetrieved(mood);
                                else                callBack.onError("Can't retrieve mood.");
                            }
                        } else {
                            callBack.onError("No mood registered today.");
                        }
                    }
                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        callBack.onError(error.getMessage());
                    }
                });
    }

    private void moodEnteredToday(IDataCallBack callback) {
        if (!userExists()) {
            callback.onDataExists(false);
            return;
        }

        String uID = currentUser.getUid();
        long startOfDay = getStartOfDay(today);
        long endOfDay = getEndOfDay(today);

        DatabaseReference databaseRef = database.getReference("moods/" + uID);
        databaseRef.orderByKey().startAt(String.valueOf(startOfDay)).endAt(String.valueOf(endOfDay))
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            callback.onDataExists(true);
                        } else {
                            callback.onDataExists(false);
                        }
                    }
                    @Override
                    public void onCancelled(DatabaseError databaseError) {
                        callback.onError(databaseError.getMessage());
                    }
                });
    }

    public long getTimestampForDate(int year, int month, int day, boolean endOfDay) {
        Calendar date = Calendar.getInstance();
        date.set(Calendar.YEAR, year);
        date.set(Calendar.MONTH, month - 1);
        date.set(Calendar.DAY_OF_MONTH, day);
        long time = date.getTimeInMillis();
        return endOfDay ? getEndOfDay(time) : getStartOfDay(time);
    }

    public String getDateFromTimestamp(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
        Date date = new Date(timestamp);
        return sdf.format(date);
    }

    private long getStartOfDay(long timestamp){
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(timestamp);
        day.set(Calendar.HOUR_OF_DAY, 0);
        day.set(Calendar.MINUTE, 0);
        day.set(Calendar.SECOND, 0);
        day.set(Calendar.MILLISECOND, 0);
        return day.getTimeInMillis();
    }

    private long getEndOfDay(long timestamp){
        Calendar day = Calendar.getInstance();
        day.setTimeInMillis(timestamp);
        day.set(Calendar.HOUR_OF_DAY, 23);
        day.set(Calendar.MINUTE, 59);
        day.set(Calendar.SECOND, 59);
        day.set(Calendar.MILLISECOND, 999);
        return day.getTimeInMillis();
    }

    private void writeMood(int mood) {
        if (userExists()) {
            moodEnteredToday(new IDataCallBack() {
                @Override
                public void onDataExists(boolean enteredToday) {
                    if (!enteredToday) {
                        String uID = currentUser.getUid();
                        long timestamp = System.currentTimeMillis();
                        DatabaseReference databaseRef = database.getReference("moods/" + uID + "/" + timestamp + "/mood");
                        databaseRef.setValue(mood).addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(MoodHandler.this, "Mood saved successfully", Toast.LENGTH_SHORT).show();
                            } else {
                                Toast.makeText(MoodHandler.this, "Failed to save mood", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else {
                        Toast.makeText(MoodHandler.this, "Mood already registered today", Toast.LENGTH_SHORT).show();
                    }
                }
                @Override
                public void onError(String errorMessage) {
                    Toast.makeText(MoodHandler.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
                @Override
                public void onDataRetrieved(int data){}
            });
        }
    }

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

    public boolean userExists(){
        return currentUser != null;
    }

    private void mainView(){
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }
}