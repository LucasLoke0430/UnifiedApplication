package com.example.unifiedapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SignUpActivity extends AppCompatActivity {
    private static final String TAG = "SignUpActivity";
    private FirebaseAuth mAuth;

    // UI Elements mapped from the provided XML IDs
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPass;
    private View btnSignUp;
    private TextView tvSignIn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup);

        // 1. Initialize Firebase Auth instance
        mAuth = FirebaseAuth.getInstance();

        // 2. Initialize UI elements by their obscure IDs
        etEmail = findViewById(R.id.rurtbbnow4);
        etPassword = findViewById(R.id.romsnk1r47pp);
        etConfirmPass = findViewById(R.id.confirmpass);
        btnSignUp = findViewById(R.id.btnSignUp);
        tvSignIn = findViewById(R.id.r80lzhst69d8);

        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        etConfirmPass.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);


        // 3. Set up the Sign Up Button Listener
        btnSignUp.setOnClickListener(v -> {
            createAccount();
        });

        // 4. Set up the Sign In Link Listener (to navigate to Login screen)
        tvSignIn.setOnClickListener(v -> {
            // Placeholder: Navigate to the Login Activity (assuming you have one called LoginActivity)
            startActivity(new Intent(SignUpActivity.this, SignInActivity.class));
            finish();
            Toast.makeText(SignUpActivity.this, "Navigating to Login...", Toast.LENGTH_SHORT).show();
        });
    }

    private void createAccount() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPass = etConfirmPass.getText().toString().trim();

        // --- Validation ---
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address.");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty() || password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters.");
            etPassword.requestFocus();
            return;
        }
        if (confirmPass.isEmpty()) {
            etConfirmPass.setError("Confirm your password.");
            etConfirmPass.requestFocus();
            return;
        }
        if (!password.equals(confirmPass)) {
            etConfirmPass.setError("Passwords do not match.");
            etConfirmPass.requestFocus();
            return;
        }
        // --- End Validation ---

        Toast.makeText(SignUpActivity.this, "Signing up...", Toast.LENGTH_SHORT).show();

        // 4. Call Firebase Registration Method
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Sign up success
                            Log.d(TAG, "createUserWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser();

                            Toast.makeText(SignUpActivity.this, "Registration successful!",
                                    Toast.LENGTH_SHORT).show();

                            // Successful registration usually leads to the Dashboard/Main App screen
                            startActivity(new Intent(SignUpActivity.this, SignInActivity.class));
                            finish();

                        } else {
                            // If sign up fails, display a message to the user.
                            Log.w(TAG, "createUserWithEmail:failure", task.getException());
                            String errorMessage = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Authentication failed. Check logs.";

                            Toast.makeText(SignUpActivity.this, "Error: " + errorMessage,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    @Override
    public void onStart() {
        super.onStart();
        // Check if user is signed in (non-null) and update UI accordingly.
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User already logged in, navigate away
            // startActivity(new Intent(SignUpActivity.this, AdminDashboardActivity.class));
            // finish();
        }
    }
}