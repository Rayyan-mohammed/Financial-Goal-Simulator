package com.example.financialgoalsimulator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import com.example.financialgoalsimulator.repository.FirebaseRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;

public class SignupActivity extends AppCompatActivity {

    EditText etEmail, etPassword, etDisplayName;
    Button btnSignup;
    ProgressBar progressBar;
    FirebaseAuth auth;
    FirebaseRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        repository = new FirebaseRepository();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etDisplayName = findViewById(R.id.etDisplayName);
        btnSignup = findViewById(R.id.btnSignup);
        progressBar = findViewById(R.id.progressBar);

        btnSignup.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String displayName = etDisplayName.getText().toString().trim();
            
            if (email.isEmpty() || password.isEmpty()) {
                Utils.showToast(this, "Enter email and password");
                return;
            }

            if (password.length() < 6) {
                Utils.showToast(this, "Password must be at least 6 characters");
                return;
            }

            createUser(email, password, displayName);
        });
    }

    private void createUser(String email, String password, String displayName) {
        showProgressBar(true);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // User created successfully
                        FirebaseUser firebaseUser = auth.getCurrentUser();
                        if (firebaseUser != null) {
                            // Update display name
                            UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                    .setDisplayName(displayName.isEmpty() ? 
                                        email.substring(0, email.indexOf("@")) : displayName)
                                    .build();

                            firebaseUser.updateProfile(profileUpdates)
                                    .addOnCompleteListener(profileTask -> {
                                        // Create user document in Firestore
                                        User user = new User(email, displayName);
                                        repository.saveUser(user).thenAccept(success -> {
                                            showProgressBar(false);
                                            if (success) {
                                                Utils.showToast(this, "Account created successfully!");
                                                startActivity(new Intent(this, MainActivity.class));
                                                finish();
                                            } else {
                                                Utils.showToast(this, "Failed to save user profile");
                                            }
                                        });
                                    });
                        }
                    } else {
                        showProgressBar(false);
                        String errorMessage = task.getException() != null ? 
                            task.getException().getMessage() : "Signup failed";
                        Utils.showToast(this, errorMessage);
                    }
                });
    }

    private void showProgressBar(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSignup.setEnabled(!show);
    }
}
