package com.example.unifiedapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.flexbox.FlexboxLayout;
import com.google.android.material.button.MaterialButton;

public class Onboarding2Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.onboardingscreen2);

        // Flexbox layout instead of GridLayout
        FlexboxLayout grid = findViewById(R.id.genreGrid);

        // Loop through all buttons in FlexboxLayout
        for (int i = 0; i < grid.getChildCount(); i++) {
            MaterialButton b = (MaterialButton) grid.getChildAt(i);
            b.setOnClickListener(v -> {
                // Toggle selection state
                b.setSelected(!b.isSelected());

                if (b.isSelected()) {
                    b.setBackgroundTintList(getResources().getColorStateList(R.color.white));
                    b.setTextColor(getResources().getColor(android.R.color.black));
                } else {
                    b.setBackgroundTintList(getResources().getColorStateList(R.color.white));
                    b.setTextColor(getResources().getColor(android.R.color.black));
                }
            });
        }

        // Continue button
        findViewById(R.id.btnNext2).setOnClickListener(v ->
                startActivity(new Intent(this, SignInActivity.class))
        );

        // Skip button
        TextView skip = findViewById(R.id.btnSkip2);
        skip.setOnClickListener(v ->
                startActivity(new Intent(this, SignInActivity.class))
        );
    }
}
