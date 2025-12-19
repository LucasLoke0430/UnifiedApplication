package com.example.unifiedapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TicketDetailsActivity extends AppCompatActivity {

    private static final String TAG = "TicketDetailsActivity";

    public static final String EXTRA_ORDER_ID = "EXTRA_ORDER_ID";
    public static final String EXTRA_MOVIE_TITLE = "EXTRA_MOVIE_TITLE";
    public static final String EXTRA_CINEMA_NAME = "EXTRA_CINEMA_NAME";
    public static final String EXTRA_TOTAL_PRICE = "EXTRA_TOTAL_PRICE";
    public static final String EXTRA_HALL_NAME = "EXTRA_HALL_NAME";
    public static final String EXTRA_SHOWTIME_MILLIS = "EXTRA_SHOWTIME_MILLIS";
    public static final String EXTRA_SEATS = "EXTRA_SEATS";
    public static final String EXTRA_MOVIE_POSTER_URL = "EXTRA_MOVIE_POSTER_URL";

    // Views
    private ImageButton btnBack;
    private ImageView imgTicketPoster;
    private TextView tvTicketMovieTitle, tvTicketCinema, tvTicketDate, tvTicketTime;
    private TextView tvTicketHall, tvTicketSeats, tvTicketCost, tvTicketOrderId;

    private FirebaseFirestore db;

    private String orderId;
    private String posterUrl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ticket);

        if (getSupportActionBar() != null) getSupportActionBar().hide();

        db = FirebaseFirestore.getInstance();

        initViews();
        getIntentData();

        btnBack.setOnClickListener(v -> finish());
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvTicketMovieTitle = findViewById(R.id.tvTicketMovieTitle);
        tvTicketCinema = findViewById(R.id.tvTicketCinema);
        tvTicketDate = findViewById(R.id.tvTicketDate);
        tvTicketTime = findViewById(R.id.tvTicketTime);
        tvTicketHall = findViewById(R.id.tvTicketHall);
        tvTicketSeats = findViewById(R.id.tvTicketSeats);
        tvTicketCost = findViewById(R.id.tvTicketCost);
        tvTicketOrderId = findViewById(R.id.tvTicketOrderId);
    }

    private void getIntentData() {
        Intent intent = getIntent();

        orderId = intent.getStringExtra(EXTRA_ORDER_ID);
        posterUrl = intent.getStringExtra(EXTRA_MOVIE_POSTER_URL);

        if (orderId == null) {
            Toast.makeText(this, "Order ID missing.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        loadOrderData();
    }

    private void loadOrderData() {
        db.collection("users")
                .document(FirebaseAuth.getInstance().getUid())
                .collection("orders")
                .document(orderId)
                .get()
                .addOnSuccessListener(orderSnap -> {

                    if (!orderSnap.exists()) {
                        Toast.makeText(this, "Order data not found.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Read all data from order
                    String movie = orderSnap.getString("movie");
                    ArrayList<String> seats = (ArrayList<String>) orderSnap.get("seats");
                    String cinema = orderSnap.getString("cinemaLocation");
                    String hallName = orderSnap.getString("hallName");
                    Double total = orderSnap.getDouble("total");
                    Timestamp showDateTime = orderSnap.getTimestamp("timestamp");

                    tvTicketMovieTitle.setText(movie != null ? movie : "N/A");
                    tvTicketCinema.setText(cinema != null ? cinema : "N/A");
                    tvTicketHall.setText(hallName != null ? hallName : "N/A");
                    tvTicketCost.setText(String.format("RM %.2f", total != null ? total : 0));
                    tvTicketOrderId.setText(orderId);
                    tvTicketSeats.setText(seats != null && !seats.isEmpty() ? String.join(", ", seats) : "No Seats");

                    if (showDateTime != null) {
                        Date date = showDateTime.toDate();
                        SimpleDateFormat df = new SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault());
                        SimpleDateFormat tf = new SimpleDateFormat("hh:mm a", Locale.getDefault());

                        tvTicketDate.setText(df.format(date));
                        tvTicketTime.setText(tf.format(date));
                    } else {
                        tvTicketDate.setText("N/A");
                        tvTicketTime.setText("N/A");
                    }

                    if (posterUrl != null && !posterUrl.isEmpty()) {
                        Glide.with(this).load(posterUrl).into(imgTicketPoster);
                    }

                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load order", e);
                    Toast.makeText(this, "Failed to load ticket", Toast.LENGTH_SHORT).show();
                });
    }
}
