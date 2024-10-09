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

import com.google.firebase.auth.FirebaseAuth;

public class Settings extends BaseActivity {

    //test
    static final int DEFAULT_SIZE = 20;
    static final int LARGE_SIZE = 25;

    RadioGroup radioTextSize;
    TextView textView;
    Button buttonLogout;
    ImageView buttonBack;
    int newSize;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        buttonBack = findViewById(R.id.back_button_settings);
        buttonBack.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        radioTextSize = findViewById(R.id.radio_textsize);
        textView = findViewById(R.id.text_view);
        buttonLogout = findViewById(R.id.button_logout);

        SharedPreferences preferences = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", DEFAULT_SIZE);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, savedTextSize);

        updateRadioButtonState(savedTextSize);

        radioTextSize.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radio_standard) {
                    newSize = DEFAULT_SIZE;
                } else if (checkedId == R.id.radio_large) {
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
    }

    private void updateRadioButtonState(int savedTextSize) {
        if (savedTextSize == DEFAULT_SIZE) {
            radioTextSize.check(R.id.radio_standard);
        } else if (savedTextSize == LARGE_SIZE) {
            radioTextSize.check(R.id.radio_large);
        }
    }
}
