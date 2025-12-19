package com.example.unifiedapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private TextView tvGreeting;
    private TextInputEditText etUsername, etEmail;
    private Button btnSave, btnLogout;
    private ImageView btnBack;
    private View cardMyTickets;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.profile);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Bind Views
        tvGreeting = findViewById(R.id.tvGreeting);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        btnLogout = findViewById(R.id.btnLogout);
        btnBack = findViewById(R.id.btnBack);
        cardMyTickets = findViewById(R.id.myTicket);
        btnSave = findViewById(R.id.btnSave);

        // Make email read-only
        etEmail.setEnabled(false);

        // Load user data
        loadUserProfile();

        // Set listeners
        btnBack.setOnClickListener(v -> finish());
        btnLogout.setOnClickListener(v -> logout());
        cardMyTickets.setOnClickListener(v -> startActivity(new Intent(this, MyTicketsActivity.class)));
        btnSave.setOnClickListener(v -> saveUsername());
    }

    private void loadUserProfile() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String email = user.getEmail();
            String uid = user.getUid();
            String displayName = user.getDisplayName();

            tvGreeting.setText("Hey, " + (displayName != null ? displayName : uid));
            etEmail.setText(email);
            etUsername.setText(displayName != null ? displayName : uid);
        }
    }

    private void saveUsername() {
        String newUsername = etUsername.getText().toString().trim();
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) return;

        if (newUsername.isEmpty()) {
            Toast.makeText(this, "Username cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> update = new HashMap<>();
        update.put("displayName", newUsername);

        db.collection("Users")
                .document(user.getUid())
                .set(update, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    // Update FirebaseUser displayName
                    user.updateProfile(new com.google.firebase.auth.UserProfileChangeRequest.Builder()
                            .setDisplayName(newUsername)
                            .build());

                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    tvGreeting.setText("Hey, " + newUsername);

                    // Return to Home with refresh
                    Intent resultIntent = new Intent();
                    setResult(RESULT_OK, resultIntent);
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to save username", Toast.LENGTH_SHORT).show());
    }

    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(this, SignInActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
