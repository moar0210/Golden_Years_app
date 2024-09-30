package com.example.group7_project;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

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

        happy       = findViewById(R.id.button_happy);
        energetic   = findViewById(R.id.button_energetic);
        satisfied   = findViewById(R.id.button_satisfied);
        relaxed     = findViewById(R.id.button_relaxed);
        neutral     = findViewById(R.id.button_neutral);
        worried     = findViewById(R.id.button_worried);
        frustrated  = findViewById(R.id.button_frustrated);
        tired       = findViewById(R.id.button_tired);
        sad         = findViewById(R.id.button_sad);

        View.OnClickListener moodListener = new View.OnClickListener() {
            @Override
            public void onClick(View pressed) {
                switch (pressed.getId()){
                    case R.id.button_happy:
                        handleMood(HAPPY);
                        break;
                    case R.id.button_energetic:
                        handleMood(ENERGETIC);
                        break;
                    case R.id.button_satisfied:
                        handleMood(SATISFIED);
                        break;
                    case R.id.button_relaxed:
                        handleMood(RELAXED);
                        break;
                    case R.id.button_neutral:
                        handleMood(NEUTRAL);
                        break;
                    case R.id.button_worried:
                        handleMood(WORRIED);
                        break;
                    case R.id.button_frustrated:
                        handleMood(FRUSTRATED);
                        break;
                    case R.id.button_tired:
                        handleMood(TIRED);
                        break;
                    case R.id.button_sad:
                        handleMood(SAD);
                        break;
                }
            }
        };
    }

    private void handleMood(int mood){

    }
}
