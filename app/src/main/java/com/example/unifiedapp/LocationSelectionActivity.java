package com.example.unifiedapp;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import android.location.Location;
import java.util.ArrayList;
import java.util.List;

public class LocationSelectionActivity extends AppCompatActivity {

    private static final String TAG = "LocationSelect";

    private FirebaseFirestore db;
    private RecyclerView rvCinemaList;
    private CinemaAdapter adapter;
    private List<Cinema> cinemaList = new ArrayList<>();

    // Mock user location (latitude, longitude)
    private final double MOCK_USER_LAT = 3.1390;  // Example: Kuala Lumpur
    private final double MOCK_USER_LON = 101.6869;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cinema_selection);

        db = FirebaseFirestore.getInstance();
        rvCinemaList = findViewById(R.id.rvAllLocations);

        setupRecyclerView();
        fetchCinemas();
    }

    private void setupRecyclerView() {
        adapter = new CinemaAdapter(this, cinemaList);
        rvCinemaList.setLayoutManager(new LinearLayoutManager(this));
        rvCinemaList.setAdapter(adapter);
    }

    private void fetchCinemas() {
        db.collection("Cinemas")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Cinema> fetchedCinemas = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Cinema cinema = document.toObject(Cinema.class);

                            // Calculate distance from mock user location
                            double distanceInMeters = calculateDistance(
                                    MOCK_USER_LAT, MOCK_USER_LON,
                                    cinema.getLatitude(), cinema.getLongitude()
                            );
                            cinema.setDistance(distanceInMeters / 1000); // convert to km

                            fetchedCinemas.add(cinema);
                        }
                        adapter.updateList(fetchedCinemas);
                    } else {
                        Log.e(TAG, "Error fetching cinemas: ", task.getException());
                        Toast.makeText(this, "Failed to load cinema locations.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        float[] results = new float[1];
        Location.distanceBetween(lat1, lon1, lat2, lon2, results);
        return results[0];
    }
}
