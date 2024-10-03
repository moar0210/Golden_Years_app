package com.example.group7_project;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;

public class UserActivityManager {

    private DatabaseReference activitiesRef;
    private FirebaseAuth auth;
    private Context context;

    public UserActivityManager(Context context) {
        this.auth = FirebaseAuth.getInstance();
        this.context = context;
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser != null) {
            String userId = currentUser.getUid();
            activitiesRef = FirebaseDatabase.getInstance().getReference("activities").child(userId);
        }
    }
}
