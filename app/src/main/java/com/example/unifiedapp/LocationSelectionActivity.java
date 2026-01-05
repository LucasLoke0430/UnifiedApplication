package com.example.unifiedapp;

import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class LocationSelectionActivity extends AppCompatActivity {

    private static final String TAG = "LocationSelect";

    private FirebaseFirestore db;
    private RecyclerView rvCinemaList;
    private CinemaAdapter adapter;
    private final List<Cinema> cinemaList = new ArrayList<>();

    // Mock user location (Kuala Lumpur)
    private static final double MOCK_USER_LAT = 3.1390;
    private static final double MOCK_USER_LON = 101.6869;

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
                .addOnSuccessListener(querySnapshot -> {
                    List<Cinema> fetchedList = new ArrayList<>();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        Cinema cinema = document.toObject(Cinema.class);

                        if (cinema.getLatitude() != null && cinema.getLongitude() != null) {
                            double distance = calculateDistance(
                                    MOCK_USER_LAT, MOCK_USER_LON,
                                    cinema.getLatitude(), cinema.getLongitude()
                            );
                            cinema.setDistance(distance / 1000); // km
                        } else {
                            cinema.setDistance(-1);
                        }

                        fetchedList.add(cinema);
                    }

                    adapter.updateList(fetchedList);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load cinemas", e);
                    Toast.makeText(this, "Failed to load cinema locations", Toast.LENGTH_LONG).show();
                });
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        float[] results = new float[1];
        Location.distanceBetween(lat1, lon1, lat2, lon2, results);
        return results[0];
    }
}
