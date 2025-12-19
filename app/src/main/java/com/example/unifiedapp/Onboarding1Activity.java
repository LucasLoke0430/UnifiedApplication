package com.example.unifiedapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

public class Onboarding1Activity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.onboardingscreen1);

        // Posters list (List<Integer>)
        List<Integer> posters = Arrays.asList(
                R.drawable.poster_spiderman,
                R.drawable.poster_johnwick,
                R.drawable.poster_joker,
                R.drawable.poster_kong,
                R.drawable.poster_fallendestiny
        );

        // RecyclerView setup
        RecyclerView recyclerView = findViewById(R.id.posterRecyclerView);
        recyclerView.setLayoutManager(
                new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        );

        // Use the dedicated OnboardingPosterAdapter which correctly accepts a List<Integer>
        recyclerView.setAdapter(new OnboardingPosterAdapter(posters));

        // NEXT button
        Button btnNext = findViewById(R.id.btnNext);
        btnNext.setOnClickListener(v ->
                startActivity(new Intent(this, Onboarding2Activity.class))
        );

        // SKIP button
        TextView btnSkip = findViewById(R.id.btnSkip);
        btnSkip.setOnClickListener(v ->
                startActivity(new Intent(this, SignInActivity.class))
        );
    }
}