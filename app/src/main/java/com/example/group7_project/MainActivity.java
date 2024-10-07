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
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    Button buttonLogout;
    FirebaseAuth auth;
    FirebaseUser user;
    TextView textView;
    Button viewScheduleButton;
    boolean isScheduleFragmentVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        buttonLogout = findViewById(R.id.logout);
        textView = findViewById(R.id.user);
        Button buttonActivity = findViewById(R.id.activitys);
        viewScheduleButton = findViewById(R.id.btn_view_schedule);

        if (user == null) {
            loginView();
        } else {
            textView.setText(user.getEmail());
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
                Intent intent = new Intent(getApplicationContext(), ActivityPage.class);
                startActivity(intent);
                finish();
            }
        });

        viewScheduleButton.setOnClickListener(v -> {
            if (isScheduleFragmentVisible) {
                getSupportFragmentManager().popBackStack();
                viewScheduleButton.setText("View Schedule");
            } else {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, new ScheduleFragment())
                        .addToBackStack(null)
                        .commit();
                viewScheduleButton.setText("Hide Schedule");
            }
            isScheduleFragmentVisible = !isScheduleFragmentVisible;
        });
    }

    private void loginView() {
        Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
        startActivity(intent);
        finish();
    }
}
