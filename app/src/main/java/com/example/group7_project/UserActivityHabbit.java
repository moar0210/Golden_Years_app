package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class UserActivityHabbit extends AppCompatActivity {

    FirebaseAuth auth;
    FirebaseUser user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.users_activityorhabit);

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();

        Button getStartedButton = findViewById(R.id.get_started_button);
        ImageView nav_insights = findViewById(R.id.nav_home);
        ImageView buttonLogout = findViewById(R.id.nav_settings);

        // Check if the user is signed in (non-null)
        if (user == null) {
            loginView(); // Redirect to login screen if user is not authenticated
        }

        // Get Started button click handler
        getStartedButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start ListOfActivities when "GET STARTED" button is clicked
                Intent intent = new Intent(UserActivityHabbit.this, ListOfActivities.class);
                startActivity(intent);
                finish(); // Optional: Close the current activity
            }
        });

        // Navigation to home (MainActivity) when nav_home is clicked
        nav_insights.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Logout button click handler
        buttonLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                loginView(); // Call loginView to go to the login screen after logging out
            }
        });
    }

    // Define loginView method to redirect to the login screen
    private void loginView() {
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish(); // Optional: Close current activity
    }
}
