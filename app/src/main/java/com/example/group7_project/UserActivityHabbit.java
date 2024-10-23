package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class UserActivityHabbit extends BaseActivity {

    FirebaseAuth auth;
    FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.users_activityorhabit);


        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        Button getStartedButton = findViewById(R.id.get_started_button);
        ImageView nav_insights = findViewById(R.id.nav_home);
        ImageView buttonSettings = findViewById(R.id.nav_settings);
        ImageView board = findViewById(R.id.nav_insights_activty);;


        if (user == null) {
            loginView();
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ScheduleFragment())
                    .commit();
        }

        board.setOnClickListener(view -> {
            Intent intent = new Intent(UserActivityHabbit.this, Board.class);
            startActivity(intent);
            finish();
        });

        getStartedButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent intent = new Intent(UserActivityHabbit.this, ListOfActivities.class);
                startActivity(intent);
                finish();
            }
        });

        nav_insights.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }
        });


        buttonSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), Settings.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loginView() {
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        auth.signOut();
        startActivity(intent);
        finish();
    }
}
