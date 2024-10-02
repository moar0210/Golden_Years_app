package com.example.group7_project;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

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

    Button happy, energetic, satisfied, relaxed, neutral, worried, frustrated, tired, sad;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.window_mood);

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
}
