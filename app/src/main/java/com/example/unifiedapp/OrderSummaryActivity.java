package com.example.unifiedapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderSummaryActivity extends AppCompatActivity {

    private static final String TAG = "OrderSummaryActivity";

    public static final String EXTRA_ORDER_ID = "EXTRA_ORDER_ID";
    public static final String EXTRA_SERVICE_FEE = "EXTRA_SERVICE_FEE";
    public static final String EXTRA_SHOWTIME_DATETIME = "EXTRA_SHOWTIME_DATETIME";
    public static final String EXTRA_SHOWTIME_DOC_ID = "EXTRA_SHOWTIME_DOC_ID";
    public static final String EXTRA_CINEMA_NAME = "EXTRA_CINEMA_NAME";
    public static final String EXTRA_MOVIE_POSTER_URL = "EXTRA_MOVIE_POSTER_URL";

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String userId;

    private String movieTitle;
    private long dateTimeMillis;
    private List<String> selectedSeats;
    private double ticketPrice;
    private double totalPrice;
    private double serviceFee;
    private String orderId;
    private String showtimeDocId;
    private String cinemaName;
    private String moviePosterUrl;

    private TextView paymentTimer;
    private Button buyTicketBtn;
    private CountDownTimer countDownTimer;

    private TextView movieTitleSummary, movieDateTime, tvOrderNumber, tvSeats, tvTotalPrice;
    private TextView tvTicketCount, tvSeatPriceBreakdown, tvServiceFee;
    private TextView cinemaLocation;
    private ImageView backButton;
    private LinearLayout optionCard, optionTNG, optionOnline;

    private String selectedPaymentMethod = "CARD";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.order_summary);
        if (getSupportActionBar() != null) getSupportActionBar().hide();

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        findViews();
        loadIntentData();
        setupUI();
        setupPaymentOptions();
        setupBuyButton();
        startPaymentTimer();
        listenAuth();
    }

    private void findViews() {

        paymentTimer = findViewById(R.id.paymentTimer);
        buyTicketBtn = findViewById(R.id.buyTicketBtn);
        buyTicketBtn.setEnabled(false);

        optionCard = findViewById(R.id.mastercardPaymentLayout);
        optionTNG = findViewById(R.id.tngPaymentLayout);
        optionOnline = findViewById(R.id.onlineBankingPaymentLayout);

        movieTitleSummary = findViewById(R.id.movieTitleSummary);
        movieDateTime = findViewById(R.id.movieDateTime);
        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvSeats = findViewById(R.id.tvSeats);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        backButton = findViewById(R.id.backButton);

        tvTicketCount = findViewById(R.id.tvTicketCount);
        tvSeatPriceBreakdown = findViewById(R.id.tvSeatPriceBreakdown);
        tvServiceFee = findViewById(R.id.tvServiceFee);

        cinemaLocation = findViewById(R.id.cinemaLocation);
    }

    private void loadIntentData() {
        Intent intent = getIntent();

        movieTitle = intent.getStringExtra(BookingActivity.EXTRA_MOVIE_TITLE);
        dateTimeMillis = intent.getLongExtra(EXTRA_SHOWTIME_DATETIME, 0);
        selectedSeats = intent.getStringArrayListExtra(BookingActivity.EXTRA_SELECTED_SEATS);

        ticketPrice = intent.getDoubleExtra(BookingActivity.EXTRA_TICKET_PRICE, 0.0);
        totalPrice = intent.getDoubleExtra(BookingActivity.EXTRA_TOTAL_PRICE, 0.0);
        serviceFee = intent.getDoubleExtra(EXTRA_SERVICE_FEE, 0.0);

        orderId = intent.getStringExtra(EXTRA_ORDER_ID);
        showtimeDocId = intent.getStringExtra(EXTRA_SHOWTIME_DOC_ID);
        cinemaName = intent.getStringExtra(EXTRA_CINEMA_NAME);
        moviePosterUrl = intent.getStringExtra(EXTRA_MOVIE_POSTER_URL);

        if (movieTitle == null || selectedSeats == null || showtimeDocId == null) {
            Toast.makeText(this, "Missing booking data.", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupUI() {

        movieTitleSummary.setText(movieTitle);
        tvOrderNumber.setText(orderId);
        tvSeats.setText(String.join(", ", selectedSeats));
        tvTotalPrice.setText(String.format(Locale.getDefault(), "RM %.2f", totalPrice));
        buyTicketBtn.setText(String.format(Locale.getDefault(), "Pay RM %.2f", totalPrice));

        cinemaLocation.setText(cinemaName != null ? cinemaName : "N/A");

        Date showtimeDate = new Date(dateTimeMillis);
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM yyyy hh:mm a", Locale.getDefault());
        movieDateTime.setText(dateFormat.format(showtimeDate));

        int seatCount = selectedSeats.size();
        tvTicketCount.setText(seatCount + " TICKETS");
        tvSeatPriceBreakdown.setText(String.format(Locale.getDefault(), "RM %.2f x %d", ticketPrice, seatCount));
        tvServiceFee.setText(String.format(Locale.getDefault(), "RM %.2f", serviceFee));

        backButton.setOnClickListener(v -> onBackPressed());
    }

    private void listenAuth() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            userId = user.getUid();
            buyTicketBtn.setEnabled(true);
        }
    }

    private void setupPaymentOptions() {

        resetPaymentSelection();
        optionCard.setBackgroundResource(R.drawable.payment_selected);

        View.OnClickListener listener = v -> {
            resetPaymentSelection();
            v.setBackgroundResource(R.drawable.payment_selected);

            if (v.getId() == R.id.mastercardPaymentLayout) selectedPaymentMethod = "CARD";
            else if (v.getId() == R.id.tngPaymentLayout) selectedPaymentMethod = "TNG";
            else if (v.getId() == R.id.onlineBankingPaymentLayout) selectedPaymentMethod = "ONLINE_BANKING";
        };

        optionCard.setOnClickListener(listener);
        optionTNG.setOnClickListener(listener);
        optionOnline.setOnClickListener(listener);
    }

    private void resetPaymentSelection() {
        optionCard.setBackgroundResource(R.drawable.payment_unselected);
        optionTNG.setBackgroundResource(R.drawable.payment_unselected);
        optionOnline.setBackgroundResource(R.drawable.payment_unselected);
    }

    private void setupBuyButton() {

        buyTicketBtn.setOnClickListener(v -> {

            if (userId == null) {
                Toast.makeText(this, "User not authenticated.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedPaymentMethod == null) {
                Toast.makeText(this, "Please select a payment method.", Toast.LENGTH_SHORT).show();
                return;
            }

            performBookingTransaction();
        });
    }

    private void startPaymentTimer() {
        countDownTimer = new CountDownTimer(5 * 60 * 1000, 1000) {
            public void onTick(long millis) {
                long min = millis / 60000;
                long sec = (millis / 1000) % 60;
                paymentTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", min, sec));
            }

            public void onFinish() {
                buyTicketBtn.setEnabled(false);
                buyTicketBtn.setText("Expired");
            }
        }.start();
    }

    private void performBookingTransaction() {

        buyTicketBtn.setEnabled(false);
        Toast.makeText(this, "Processing payment...", Toast.LENGTH_SHORT).show();

        DocumentReference showtimeRef = db.collection("Showtimes").document(showtimeDocId);
        DocumentReference orderRef = db.collection("users")
                .document(userId)
                .collection("orders")
                .document(orderId);

        db.runTransaction(transaction -> {

            DocumentSnapshot snapshot = transaction.get(showtimeRef);

            List<String> booked = (List<String>) snapshot.get("bookedSeats");
            if (booked == null) booked = new ArrayList<>();

            for (String s : selectedSeats) {
                if (booked.contains(s)) {
                    throw new FirebaseFirestoreException(
                            "Seat already taken: " + s,
                            FirebaseFirestoreException.Code.ABORTED
                    );
                }
            }

            booked.addAll(selectedSeats);
            transaction.update(showtimeRef, "bookedSeats", booked);

            Timestamp showDateTime = snapshot.getTimestamp("showDateTime");
            if (showDateTime == null) {
                throw new FirebaseFirestoreException(
                        "Missing showDateTime in Firestore.",
                        FirebaseFirestoreException.Code.ABORTED
                );
            }

            // 🔥 GET hallName FROM FIRESTORE
            String hallName = snapshot.getString("hallName");
            if (hallName == null) hallName = "Hall 1";

            Map<String, Object> order = new HashMap<>();
            order.put("orderId", orderId);
            order.put("movie", movieTitle);
            order.put("seats", selectedSeats);
            order.put("total", totalPrice);
            order.put("paymentMethod", selectedPaymentMethod);
            order.put("timestamp", showDateTime);
            order.put("cinemaLocation", cinemaName);
            order.put("hallName", hallName);

            transaction.set(orderRef, order);

            return null;
        }).addOnSuccessListener(aVoid -> {

            Toast.makeText(this, "Payment Successful!", Toast.LENGTH_LONG).show();
            if (countDownTimer != null) countDownTimer.cancel();

            Intent i = new Intent(this, Home.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
            finish();

        }).addOnFailureListener(e -> {
            buyTicketBtn.setEnabled(true);

            if (e instanceof FirebaseFirestoreException &&
                    ((FirebaseFirestoreException) e).getCode() == FirebaseFirestoreException.Code.ABORTED) {

                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            } else {
                Log.e(TAG, "Transaction failed", e);
                Toast.makeText(this, "Payment failed. Try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
