package com.example.group7_project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

public class Settings extends AppCompatActivity {

    RadioGroup radioTextSize;
    TextView textView;
    Button buttonLogout;
    int newSize;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        radioTextSize = findViewById(R.id.radio_textsize);
        textView = findViewById(R.id.text_view);
        buttonLogout = findViewById(R.id.button_logout);

        SharedPreferences preferences = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", 20);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        updateRadioButtonState(savedTextSize);

        radioTextSize.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radio_standard) {
                    newSize = 20;
                } else if (checkedId == R.id.radio_large) {
                    newSize = 30;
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
    }

    private void updateRadioButtonState(int savedTextSize) {
        if (savedTextSize == 20) {
            radioTextSize.check(R.id.radio_standard);
        } else if (savedTextSize == 30) {
            radioTextSize.check(R.id.radio_large);
        }
    }
}
