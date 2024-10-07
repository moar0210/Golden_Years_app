package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class UserActivityHabbit extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.users_activityorhabit); // Use your actual layout file

        Button getStartedButton = findViewById(R.id.get_started_button);
        getStartedButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Start ListOfActivities when "GET STARTED" button is clicked
                Intent intent = new Intent(UserActivityHabbit.this, ListOfActivities.class);
                startActivity(intent);
                finish(); // Optional: Close the current activity
            }
        });
    }
}
