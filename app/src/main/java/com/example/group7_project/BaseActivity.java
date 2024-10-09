package com.example.group7_project;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences preferences = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int savedTextSize = preferences.getInt("textSize", 20);
        applyTextSizeToAllViews(getWindow().getDecorView(), savedTextSize);
    }

    public void applyTextSizeToAllViews(View view, int textSize) {
        if (view instanceof TextView) {
            ((TextView) view).setTextSize(TypedValue.COMPLEX_UNIT_SP, textSize);
        } else if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                applyTextSizeToAllViews(viewGroup.getChildAt(i), textSize);
            }
        }
    }
}
