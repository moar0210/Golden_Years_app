package com.example.group7_project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ListOfActivities extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_of_activitys);

        ImageView backButton = findViewById(R.id.back_button_for_activity);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(getApplicationContext(), UserActivityHabbit.class);
            startActivity(intent);
            finish();
        });

        LinearLayout habitsContainer = findViewById(R.id.habits_container);
        habitsContainer.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                habitsContainer.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                findAllImageViewsAndAddClickListener(habitsContainer);
            }
        });
    }

    private void findAllImageViewsAndAddClickListener(ViewGroup viewGroup) {
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View child = viewGroup.getChildAt(i);
            if (child instanceof ImageView) {
                ImageView imageView = (ImageView) child;
                imageView.setOnClickListener(v -> {
                    TextView textView = (TextView) ((ViewGroup) imageView.getParent()).getChildAt(1); // Assuming TextView is the second child of the parent LinearLayout
                    String habitName = textView.getText().toString();


                    Intent intent = new Intent(ListOfActivities.this, ActivityPage.class);
                    intent.putExtra("habitName", habitName);
                    startActivity(intent);
                });
            } else if (child instanceof ViewGroup) {
                findAllImageViewsAndAddClickListener((ViewGroup) child);
            }
        }
    }
}