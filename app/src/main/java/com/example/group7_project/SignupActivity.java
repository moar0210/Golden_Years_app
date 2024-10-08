package com.example.group7_project;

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
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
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
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignupActivity extends AppCompatActivity {

    TextInputEditText editTextEmail, editTextPassword, editTextName, editTextPhoneNum, editTextBirthDate, editTextCountry;
    String gender;
    RadioGroup radioGroupGender;
    //ImageView arrow_button;
    ImageView arrow_button;
    Button buttonSignup;
    FirebaseAuth mAuth;
    FirebaseUser currentUser;
    FirebaseDatabase database;
    DatabaseReference usersRef;
    Calendar calendar;

    @Override
    public void onStart() {
        super.onStart();
        currentUser = mAuth.getCurrentUser();
        database = FirebaseDatabase.getInstance("https://group7-project-dd214-default-rtdb.europe-west1.firebasedatabase.app");
        if(currentUser != null){
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextEmail       = findViewById(R.id.email);
        editTextPassword    = findViewById(R.id.password);
        editTextName        = findViewById(R.id.name);
        editTextPhoneNum    = findViewById(R.id.phone_num);
        buttonSignup        = findViewById(R.id.button_signup);
        radioGroupGender    = findViewById(R.id.radio_roup_gender);
        editTextBirthDate   = findViewById(R.id.birth_date);
        calendar            = Calendar.getInstance();
        AutoCompleteTextView editTextCountry = findViewById(R.id.country);

        String[] countries = {"Sweden", "Norway", "Denmark", "Finland", "Iceland", "Germany", "France", "Italy", "USA"};


        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, countries);
        editTextCountry.setAdapter(adapter);

        editTextCountry.setThreshold(0);

        if (editTextCountry.getText().toString().isEmpty()) {
            editTextCountry.setText("Sweden", false);  // Set Sweden as default without triggering the dropdown
        }

        editTextCountry.setOnClickListener(v -> editTextCountry.showDropDown());

        editTextCountry.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                editTextCountry.showDropDown();
            }
        });

        editTextBirthDate.setOnClickListener(v -> {
            new DatePickerDialog(
                    SignupActivity.this,
                    (view, year, monthOfYear, dayOfMonth) ->
                            editTextBirthDate.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year),1960,
                    calendar.get(Calendar.JANUARY),1
            ).show();
        });


        radioGroupGender.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radio_male) {
                    gender = "Male";
                } else if (checkedId == R.id.radio_female) {
                    gender = "Female";
                }
                else if (checkedId == R.id.radio_other) {
                    gender = "Other";
                }
            }
        });

        mAuth = FirebaseAuth.getInstance();
        arrow_button = findViewById(R.id.back_button);
        arrow_button.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });


        buttonSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String email, password, name, phoneNum, birthDate, country;
                email       = String.valueOf(editTextEmail.getText()).trim();
                password    = String.valueOf(editTextPassword.getText());
                name        = String.valueOf(editTextName.getText());
                if(!name.isEmpty()){
                    name        = name.substring(0,1).toUpperCase() + name.substring(1);
                }

                phoneNum    = String.valueOf(editTextPhoneNum.getText());
                birthDate   = String.valueOf(editTextBirthDate.getText());
                country     = String.valueOf(editTextCountry.getText());
                if (!country.isEmpty()) {
                    country = country.substring(0, 1).toUpperCase() + country.substring(1);
                }

                if(checkValid(name, phoneNum, birthDate, country, email, password)){
                    createUser(name, email, password, phoneNum, birthDate, gender, country);
                }
            }
        });
    }

    private void createUser(String name, String email, String password, String phoneNum, String birthDate, String gender, String country){
        Log.d("EmailValidation", "Email to be registered: " + email);
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    FirebaseUser currentUser = task.getResult().getUser();
                    if (currentUser != null) {
                        User user = new User(name, email, password, phoneNum, birthDate, gender, country);
                        writeUserToDatabase(currentUser, user);
                    }
                } else {
                    Exception exception = task.getException();
                    handleErrors(exception);
                }
            }
        });
    }

    private void writeUserToDatabase(FirebaseUser currentUser, User user) {
        usersRef = database.getReference("users");

        // Uppdatera användarprofilen i Authentication
        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                .setDisplayName(user.getName()) // Hämta namnet från User-objektet
                .build();

        currentUser.updateProfile(profileUpdates)
                .addOnCompleteListener(profileTask -> {
                    if (profileTask.isSuccessful()) {
                        Log.d("Firebase", "User profile updated.");

                        // Skriv användardata till databasen efter att profilen har uppdaterats
                        usersRef.child(currentUser.getUid()).setValue(user)
                                .addOnCompleteListener(task -> {
                                    if (task.isSuccessful()) {
                                        Log.d("Firebase", "User created and data was saved successfully.");
                                        Intent intent = new Intent(SignupActivity.this, MainActivity.class);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        Log.d("Firebase", "Error saving user data.", task.getException());
                                    }
                                });
                    } else {
                        Log.w("Firebase", "Failed to update user profile.", profileTask.getException());
                        // Hantera eventuellt felet här, t.ex. genom att visa ett felmeddelande
                    }
                });
    }

    private boolean checkValid(String name, String phoneNum, String birthDate, String country, String email, String password) {
        if (name.isEmpty()){
            Toast.makeText(SignupActivity.this, "Please enter a name", Toast.LENGTH_SHORT).show();
            return false;
        } else if(name.matches(".*\\d.*")){
            Toast.makeText(SignupActivity.this, "Numbers in 'Name' are not allowed ", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (phoneNum.isEmpty()) {
            Toast.makeText(SignupActivity.this, "Please enter a phone number", Toast.LENGTH_SHORT).show();
            return false;
        } else if (phoneNum.length() <= 9) {
            Toast.makeText(SignupActivity.this, "Phone number is too short", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (birthDate.isEmpty()){
            Toast.makeText(SignupActivity.this, "Please enter a Birth Date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (country.isEmpty()) {
            Toast.makeText(SignupActivity.this, "Please enter a country", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(TextUtils.isEmpty(gender)){
            Toast.makeText(SignupActivity.this, "Please select a gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            Toast.makeText(SignupActivity.this, "Please enter a valid email address", Toast.LENGTH_SHORT).show();
            return false;
        }
        if(TextUtils.isEmpty(password)){
            Toast.makeText(SignupActivity.this, "Please enter a password", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void handleErrors(Exception exception) {
        String errorMessage = exception != null ? exception.getMessage() : "Unknown error";
        Log.e("SignupError", "Failed to create user: " + errorMessage);

        if (exception instanceof FirebaseAuthWeakPasswordException) {
            Toast.makeText(SignupActivity.this, "Weak password. Minimum 6 characters.", Toast.LENGTH_LONG).show();
        } else if (exception instanceof FirebaseAuthInvalidCredentialsException) {
            Toast.makeText(SignupActivity.this, "Invalid email format.", Toast.LENGTH_LONG).show();
        } else if (exception instanceof FirebaseAuthUserCollisionException) {
            Toast.makeText(SignupActivity.this, "This email is already registered.", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(SignupActivity.this, "Failed to create user: " + errorMessage, Toast.LENGTH_LONG).show();
        }
    }
}
