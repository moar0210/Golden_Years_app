package com.example.group7_project;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.app.DatePickerDialog;
import java.util.Calendar;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class ActivityPage extends AppCompatActivity {
    DatabaseReference usersRef;
    FirebaseDatabase database;

    public void onComplete(@NonNull Task<AuthResult> task) {
        if (task.isSuccessful()) {
            FirebaseUser currentUser = task.getResult().getUser();
            if (currentUser != null) {
                //Activity activity = new Activity("Läsning",20);
                //writeUserToDatabase(currentUser, activity);
            }
        } else {
            Exception exception = task.getException();
            //handleErrors(exception);
        }
    }

    private void writeUserToDatabase(FirebaseUser currentUser, Activity activity){
        usersRef = database.getReference("users");
        usersRef.child(currentUser.getUid()).setValue(activity)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()){
                        Log.d("Firebase", "User created and data was saved successfully.");
                    } else {
                        Log.d("Firebase", "Error saving user data.", task.getException());
                    }
                });
    }
}
