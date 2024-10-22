package com.example.group7_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.group7_project.leaderboard.ViewLeaderboardActivity;
import com.google.firebase.auth.FirebaseAuth;

public class Settings extends BaseActivity {

    static final int DEFAULT_SIZE = 20;
    static final int LARGE_SIZE = 25;

    RadioGroup radioTextSize;
    TextView textView;
    Button buttonLogout;
    ImageView buttonBack, buttonActivity, buttonHome;
    Button buttonLeaderboard;
    int newSize;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.settings);

        buttonBack = findViewById(R.id.back_button_settings);
        buttonBack.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                mainViev();
            }
        });

        radioTextSize = findViewById(R.id.radio_group_text_size);
        textView = findViewById(R.id.text_view);
        buttonLogout = findViewById(R.id.btn_logout);
        buttonLeaderboard = findViewById(R.id.button_leaderboard); // Initialisera leaderboard-knappen

        SharedPreferences preferences = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", DEFAULT_SIZE);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        updateRadioButtonState(savedTextSize);

        radioTextSize.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radio_medium_text) {
                    newSize = DEFAULT_SIZE;
                } else if (checkedId == R.id.radio_bigger_text) {
                    newSize = LARGE_SIZE;
                }

                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, newSize);
                SharedPreferences.Editor editor = preferences.edit();
                editor.putInt("textSize", newSize);
                editor.apply();
            }
        });

        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        buttonLeaderboard.setOnClickListener(new View.OnClickListener() { // OnClickListener för leaderboard-knappen
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), ViewLeaderboardActivity.class);
                startActivity(intent);
            }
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
    }

    private void updateRadioButtonState(int savedTextSize) {
        if (savedTextSize == DEFAULT_SIZE) {
            radioTextSize.check(R.id.radio_medium_text);
        } else if (savedTextSize == LARGE_SIZE) {
            radioTextSize.check(R.id.radio_bigger_text);
        }
    }

    private void mainViev(){
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
        finish();
    }
}
