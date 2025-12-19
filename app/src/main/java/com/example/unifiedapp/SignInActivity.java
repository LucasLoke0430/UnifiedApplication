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
import com.google.firebase.FirebaseApp;

public class SignInActivity extends AppCompatActivity {
    private static final String TAG = "SignInActivity";
    private FirebaseAuth mAuth;

    // UI Elements mapped from the provided XML IDs in res/layout/signin.xml
    private EditText etEmail;
    private EditText etPassword;
    private View btnSignIn;
    private TextView tvSignUp;
    private TextView tvForgotPassword;
    private View ivPasswordToggle;

    // State for password visibility toggle
    private boolean isPasswordVisible = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signin); // Load the Layout first

        // --- Firebase Initialization Section ---
        try {
            FirebaseApp.initializeApp(this);
            mAuth = FirebaseAuth.getInstance();
            Log.d(TAG, "Firebase initialized successfully.");

        } catch (Exception e) {
            // Catches the IllegalStateException (or others) if config is missing/wrong.
            Log.e(TAG, "CRITICAL ERROR: Firebase Initialization Failed. Check if google-services.json is configured correctly in your project.", e);
            mAuth = null; // Explicitly ensure mAuth is null if initialization fails
            Toast.makeText(this, "Configuration Error: Firebase setup failed. Check Logcat for details!", Toast.LENGTH_LONG).show();
        }
        // --- End Firebase Initialization Section ---

        // --- UI Initialization and Listeners Section ---
        try {
            // Initialize UI elements by their obscure IDs (These rely on setContentView)
            etEmail = findViewById(R.id.ryrztmhyunm);
            etPassword = findViewById(R.id.rqq6jqmfa6v);
            btnSignIn = findViewById(R.id.ri3yyltr28u);
            tvSignUp = findViewById(R.id.rnr48wx4payi);
            tvForgotPassword = findViewById(R.id.ryt34jdnl4sr);
            ivPasswordToggle = findViewById(R.id.rf39goqfrlb7);

            // Set default input type to hide password text
            if (etPassword != null) {
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            }

            // Set up the Sign In Button Listener
            if (btnSignIn != null) {
                btnSignIn.setOnClickListener(v -> {
                    // This function handles the null check for mAuth internally
                    loginUser();
                });
            }

            // Password visibility toggle logic
            if (ivPasswordToggle != null && etPassword != null) {
                ivPasswordToggle.setOnClickListener(v -> {
                    isPasswordVisible = !isPasswordVisible;
                    if (isPasswordVisible) {
                        // Show Password
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                    } else {
                        // Hide Password
                        etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                    }
                    // Move cursor to the end to prevent issues after toggling input type
                    etPassword.setSelection(etPassword.getText().length());
                });
            }


            // Set up the Sign Up Link Listener (to navigate to SignUp screen)
            if (tvSignUp != null) {
                tvSignUp.setOnClickListener(v -> {
                    Toast.makeText(SignInActivity.this, "Navigating to Sign Up...", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(SignInActivity.this, SignUpActivity.class));
                });
            }

            // Set up Forgot Password Link Listener
            if (tvForgotPassword != null) {
                tvForgotPassword.setOnClickListener(v -> {
                    Toast.makeText(SignInActivity.this, "Forgot Password functionality goes here.", Toast.LENGTH_SHORT).show();
                });
            }

        } catch (Exception e) {
            // Catch any non-Firebase UI initialization errors
            Log.e(TAG, "CRITICAL ERROR: Failed to initialize Activity resources or UI elements.", e);
            Toast.makeText(this, "Application Error: Failed to load screen. Check Logcat for UI issues!", Toast.LENGTH_LONG).show();
        }
    }

    private void loginUser() {
        // prevent crash if mAuth failed to initialize in onCreate
        if (mAuth == null) {
            Toast.makeText(SignInActivity.this, "Cannot log in: Firebase is not running. Check configuration.", Toast.LENGTH_LONG).show();
            return;
        }

        if (etEmail == null || etPassword == null) {
            Toast.makeText(SignInActivity.this, "UI elements not initialized correctly.", Toast.LENGTH_SHORT).show();
            return;
        }

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // --- Validation ---
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email address.");
            etEmail.requestFocus();
            return;
        }
        if (password.isEmpty()) {
            etPassword.setError("Password is required.");
            etPassword.requestFocus();
            return;
        }
        // --- End Validation ---

        Toast.makeText(SignInActivity.this, "Attempting login...", Toast.LENGTH_SHORT).show();

        // Call Firebase Sign In Method
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Login success
                            Log.d(TAG, "signInWithEmail:success");
                            FirebaseUser user = mAuth.getCurrentUser(); // Optionally retrieve user info

                            Toast.makeText(SignInActivity.this, "Login successful!",
                                    Toast.LENGTH_SHORT).show();

                            // Navigation to next screen (uncomment when ready)
                            startActivity(new Intent(SignInActivity.this, LocationSelectionActivity.class));
                            finish();

                        } else {
                            // Login failure
                            Log.w(TAG, "signInWithEmail:failure", task.getException());
                            String errorMessage = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Authentication failed. Check your credentials.";

                            Toast.makeText(SignInActivity.this, "Error: " + errorMessage,
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    // Check if user is already signed in when activity starts
    @Override
    public void onStart() {
        super.onStart();
        // prevent the NullPointerException if mAuth failed to initialize in onCreate
        if (mAuth != null) {
            FirebaseUser currentUser = mAuth.getCurrentUser();
            if (currentUser != null) {
                Log.d(TAG, "User already logged in: " + currentUser.getUid());
                // User already logged in, navigate away
                startActivity(new Intent(SignInActivity.this, Home.class));
                finish();
            }
        }
    }
}