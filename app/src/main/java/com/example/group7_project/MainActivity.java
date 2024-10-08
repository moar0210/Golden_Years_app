package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    static final int MOOD_TIMER = 17;

    ImageView buttonLogout;
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView;
    Button r_mood_button;
    LinearLayout mood_container;
    ImageView buttonActivity;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home1);

        // Initialize Firebase and UI elements
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        buttonLogout = findViewById(R.id.nav_settings);
        textView = findViewById(R.id.username_text);
        buttonActivity = findViewById(R.id.nav_goals);
        mood_container = findViewById(R.id.mood_container);
        TextView dateTextView = findViewById(R.id.date_text); // Find date_text TextView by ID
        String currentDate = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(new Date()); // Format the current date
        dateTextView.setText(currentDate); // Set the formatted date in date_text TextView

        if(user == null){
            loginView();
        }
        else{
            textView.setText(user.getDisplayName());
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
                Intent intent = new Intent(getApplicationContext(), UserActivityHabbit.class);
                startActivity(intent);
                finish();
            }
        });



        r_mood_button = findViewById(R.id.register_mood_button);
        Calendar calendar = Calendar.getInstance();
        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);

        if (currentHour >= MOOD_TIMER) {
            mood_container.setVisibility(View.VISIBLE);
        } else {
            mood_container.setVisibility(View.GONE);
        }


        r_mood_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MoodHandler.class);

                startActivity(intent);
                finish();
            }
        });
    }

    private void loginView(){
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
