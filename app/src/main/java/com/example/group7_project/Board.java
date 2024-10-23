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

public class Board extends BaseActivity {




    ImageView setting, buttonActivity, buttonHome;
    Button leaderboard;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.board);

        setting = findViewById(R.id.nav_settings);
        setting.setOnClickListener(view -> {
            Intent intent = new Intent(Board.this, Settings.class);
            startActivity(intent);
            finish();
        });

        leaderboard = findViewById(R.id.leaderboard_button);
        leaderboard.setOnClickListener(view -> {
            Intent intent = new Intent(Board.this, ViewLeaderboardActivity.class);
            startActivity(intent);
            finish();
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



    private void mainViev(){
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        startActivity(intent);
        finish();
    }
}
