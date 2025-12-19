package com.example.unifiedapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class BookingActivity extends AppCompatActivity {
    private static final String TAG = "BookingActivity";

    // Intent Extras for Order Summary Activity (match OrderSummaryActivity constants)
    public static final String EXTRA_MOVIE_TITLE = "EXTRA_MOVIE_TITLE";
    public static final String EXTRA_SELECTED_SEATS = "EXTRA_SELECTED_SEATS";
    public static final String EXTRA_TICKET_PRICE = "EXTRA_TICKET_PRICE";
    public static final String EXTRA_TOTAL_PRICE = "EXTRA_TOTAL_PRICE";
    public static final String EXTRA_CINEMA_NAME = "EXTRA_CINEMA_NAME";
    public static final String EXTRA_SHOWTIME_DOC_ID = "EXTRA_SHOWTIME_DOC_ID";

    // Define Hex Colors for the button states
    private static final int COLOR_RED_PRIMARY = Color.parseColor("#E50914");
    private static final int COLOR_GRAY_DISABLED = Color.parseColor("#AAAAAA");

    private FirebaseFirestore db;
    private String movieId;
    private String movieTitle;
    private String moviePosterUrl = "https://placehold.co/50x50/333/fff?text=Poster"; // Field to hold fetched URL

    // UI Components
    private ImageView btnBack;
    private TextView tvMovieTitle;
    private RecyclerView rvDateList;
    private RecyclerView rvShowtimeList;
    private RecyclerView rvSeatMap;
    private TextView tvCinemaName;
    private LinearLayout llSeatMapSection;
    private Button btnConfirmShowtime;
    private Button btnBuy;
    private TextView tvPrice;

    // State Variables
    private List<Showtime> allShowtimes = new ArrayList<>();
    private List<Showtime> filteredShowtimes = new ArrayList<>();
    private Date selectedDate = null;
    private Showtime selectedShowtime = null;
    private List<String> selectedSeats = new ArrayList<>();

    // Dynamic price based on selected showtime.
    private double currentTicketPrice = 0.0;
    private final double DEFAULT_SEAT_PRICE = 15.00;
    private final double SERVICE_FEE = 1.00;

    // Adapters
    private DateAdapter dateAdapter;
    private ShowtimeAdapter showtimeAdapter;
    private SeatAdapter seatAdapter;

    private static final int TOTAL_SEATS = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.select_seats);

        // --- MANDATORY FIREBASE INITIALIZATION ---
        try {
            FirebaseApp.initializeApp(this);
            db = FirebaseFirestore.getInstance();
        } catch (Exception e) {
            Log.e(TAG, "Firebase Initialization Failed: ", e);
            return;
        }

        // 1. Get Movie ID and Title
        try {
            movieId = getIntent().getStringExtra(MovieDetail.EXTRA_MOVIE_ID);
        } catch (NoClassDefFoundError e) {
            movieId = getIntent().getStringExtra("EXTRA_MOVIE_ID");
        }
        movieTitle = getIntent().getStringExtra(BookingActivity.EXTRA_MOVIE_TITLE);

        if (movieId == null || movieTitle == null) {
            movieId = "example_movie_id";
            movieTitle = "Movie (Debug Mode)";
        }

        // 2. Initialize UI Components
        btnBack = findViewById(R.id.btnBack);
        tvMovieTitle = findViewById(R.id.tvMovieTitle);
        rvDateList = findViewById(R.id.rvDateList);
        rvShowtimeList = findViewById(R.id.rvShowtimeList);
        rvSeatMap = findViewById(R.id.rvSeatMap);
        tvCinemaName = findViewById(R.id.tvCinemaName);
        llSeatMapSection = findViewById(R.id.llSeatMapSection);
        btnConfirmShowtime = findViewById(R.id.btnConfirmShowtime);
        btnBuy = findViewById(R.id.btnBuy);
        tvPrice = findViewById(R.id.tvPrice);

        tvMovieTitle.setText(movieTitle);

        // Set initial state
        llSeatMapSection.setVisibility(View.GONE);
        updateConfirmButtonState();
        btnBuy.setEnabled(false);
        tvPrice.setText("RM 0.00");

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // 3. Setup Adapters
        setupAdapters();

        // 4. Setup Listeners
        btnBack.setOnClickListener(v -> onBackPressed());

        btnConfirmShowtime.setOnClickListener(v -> {
            if (selectedShowtime != null) {
                loadSeatMap(selectedShowtime);
            } else {
                Toast.makeText(this, "Please select a showtime first.", Toast.LENGTH_SHORT).show();
            }
        });
        btnBuy.setOnClickListener(v -> handleBookingConfirmation());

        // 5. Start fetching Movie Poster first, then Showtimes
        fetchMoviePoster(movieId);
    }

    /**
     * Fetches the poster URL for the movie using its docId.
     */
    private void fetchMoviePoster(String id) {
        db.collection("Showtimes")
                .document(id) // Assuming the docId is the movie ID (e.g., 'Spiderman: No Way Home' as per your data)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String url = documentSnapshot.getString("posterUrl");
                        if (url != null) {
                            moviePosterUrl = url;
                            Log.d(TAG, "Fetched poster URL: " + moviePosterUrl);
                        }
                    } else {
                        Log.w(TAG, "Movie document not found for ID: " + id);
                    }

                    // CRITICAL: Now start the main showtime fetching process
                    fetchShowtimes(id);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching poster URL.", e);
                    // CRITICAL: Continue to fetch showtimes even if poster fetch fails
                    fetchShowtimes(id);
                });
    }


    private void setupAdapters() {
        rvDateList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        dateAdapter = new DateAdapter(new ArrayList<>(), this::onDateSelected);
        rvDateList.setAdapter(dateAdapter);

        rvShowtimeList.setLayoutManager(new GridLayoutManager(this, 3));
        showtimeAdapter = new ShowtimeAdapter(this, filteredShowtimes, this::onShowtimeSelected);
        rvShowtimeList.setAdapter(showtimeAdapter);

        seatAdapter = new SeatAdapter(new ArrayList<>(), this::onSeatClicked);
        rvSeatMap.setLayoutManager(new GridLayoutManager(this, 10));
        rvSeatMap.setAdapter(seatAdapter);
    }

    /**
     * Fetches all available showtimes for the given movie ID and initiates cinema name lookup.
     */
    private void fetchShowtimes(String id) {
        db.collection("Showtimes")
                .whereEqualTo("movieId", id)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    Set<String> uniqueCinemaIds = new HashSet<>();
                    allShowtimes.clear();

                    for (QueryDocumentSnapshot document : querySnapshot) {
                        Showtime showtime = document.toObject(Showtime.class);
                        showtime.setDocId(document.getId());

                        String cinemaId = document.getString("cinemaId");
                        showtime.setCinemaId(cinemaId);

                        if (showtime.getBookedSeats() == null) {
                            showtime.setBookedSeats(new ArrayList<>());
                        }

                        allShowtimes.add(showtime);

                        if (cinemaId != null && !cinemaId.isEmpty()) {
                            uniqueCinemaIds.add(cinemaId);
                        }
                    }

                    if (!uniqueCinemaIds.isEmpty()) {
                        fetchCinemaNames(uniqueCinemaIds);
                    } else {
                        processAndDisplayDates(allShowtimes);
                    }
                });
    }

    /**
     * Fetches human-readable cinema names based on collected IDs and injects them into Showtime objects.
     */
    private void fetchCinemaNames(Set<String> cinemaIds) {
        db.collection("Cinemas")
                .whereIn("cinemaId", new ArrayList<>(cinemaIds))
                .get()
                .addOnSuccessListener(cinemaQuerySnapshot -> {
                    Map<String, String> cinemaIdToName = new HashMap<>();

                    for (QueryDocumentSnapshot document : cinemaQuerySnapshot) {
                        String cinemaId = document.getString("cinemaId");
                        String cinemaName = document.getString("name");
                        if (cinemaId != null && cinemaName != null) {
                            cinemaIdToName.put(cinemaId, cinemaName);
                        }
                    }

                    for (Showtime showtime : allShowtimes) {
                        String name = cinemaIdToName.getOrDefault(showtime.getCinemaId(), "Unknown Cinema");
                        showtime.setCinemaName(name);
                    }

                    processAndDisplayDates(allShowtimes);

                    if (!allShowtimes.isEmpty()) {
                        String initialCinemaName = allShowtimes.get(0).getCinemaName();
                        if (initialCinemaName != null) {
                            tvCinemaName.setText(initialCinemaName);
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching cinema names: ", e);
                    for (Showtime showtime : allShowtimes) {
                        showtime.setCinemaName("Unknown Cinema (Fetch Failed)");
                    }
                    processAndDisplayDates(allShowtimes);
                });
    }

    private void processAndDisplayDates(List<Showtime> allShowtimes) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Set<String> uniqueDateStrings = new HashSet<>();
        for (Showtime showtime : allShowtimes) {
            if (showtime.getShowDateTime() != null) {
                uniqueDateStrings.add(dateFormat.format(showtime.getShowDateTime()));
            }
        }
        List<Date> uniqueDates = new ArrayList<>();
        for (String dateStr : uniqueDateStrings) {
            try {
                uniqueDates.add(dateFormat.parse(dateStr));
            } catch (Exception e) { Log.e(TAG, "Date error", e); }
        }
        Collections.sort(uniqueDates, Date::compareTo);

        if (!uniqueDates.isEmpty()) {
            selectedDate = uniqueDates.get(0);
            dateAdapter.updateDates(uniqueDates);
            dateAdapter.setSelectedDate(selectedDate);
            filterShowtimesByDate(selectedDate);
        } else {
            dateAdapter.updateDates(new ArrayList<>());
            filterShowtimesByDate(null);
        }
    }

    private void filterShowtimesByDate(Date date) {
        filteredShowtimes.clear();
        selectedShowtime = null;
        currentTicketPrice = 0.0;
        showtimeAdapter.setSelectedShowtime(null);
        resetSeatSelection();

        if (date == null) {
            showtimeAdapter.notifyDataSetChanged();
            return;
        }
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String selectedDateString = dateFormat.format(date);
        for (Showtime showtime : allShowtimes) {
            if (showtime.getShowDateTime() != null) {
                if (dateFormat.format(showtime.getShowDateTime()).equals(selectedDateString)) {
                    filteredShowtimes.add(showtime);
                }
            }
        }
        Collections.sort(filteredShowtimes, Comparator.comparing(Showtime::getShowDateTime));
        showtimeAdapter.notifyDataSetChanged();
    }

    private void onDateSelected(Date date) {
        this.selectedDate = date;
        dateAdapter.setSelectedDate(date);
        filterShowtimesByDate(date);
    }

    private void onShowtimeSelected(Showtime showtime) {
        this.selectedShowtime = showtime;
        if (showtime != null) {
            this.currentTicketPrice = showtime.getTicketPrice() > 0 ? showtime.getTicketPrice() : DEFAULT_SEAT_PRICE;

            if (showtime.getCinemaName() != null) {
                tvCinemaName.setText(showtime.getCinemaName());
            } else {
                tvCinemaName.setText("Unknown Cinema");
            }

        } else {
            this.currentTicketPrice = 0.0;
        }
        showtimeAdapter.setSelectedShowtime(showtime);
        resetSeatSelection();
        updateConfirmButtonState();
    }

    private void resetSeatSelection() {
        llSeatMapSection.setVisibility(View.GONE);
        selectedSeats.clear();
        updatePriceSummary();
    }

    private void updateConfirmButtonState() {
        boolean isSelected = (selectedShowtime != null);
        btnConfirmShowtime.setEnabled(isSelected);
        int color = isSelected ? COLOR_RED_PRIMARY : COLOR_GRAY_DISABLED;
        btnConfirmShowtime.setBackgroundColor(color);
    }

    private void loadSeatMap(Showtime showtime) {
        if (showtime == null || showtime.getDocId() == null) return;

        llSeatMapSection.setVisibility(View.VISIBLE);

        db.collection("Showtimes").document(showtime.getDocId())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> bookedSeats = (List<String>) documentSnapshot.get("bookedSeats");
                        if (bookedSeats == null) bookedSeats = new ArrayList<>();
                        showtime.setBookedSeats(bookedSeats);
                        renderSeatMap(bookedSeats);
                    } else {
                        renderSeatMap(new ArrayList<>());
                    }
                });
    }

    private void renderSeatMap(List<String> reservedSeats) {
        List<Seat> allSeats = generateAllSeats(reservedSeats, selectedSeats);
        rvSeatMap.setLayoutManager(new GridLayoutManager(this, 10));
        seatAdapter.updateSeats(allSeats);
    }

    private void onSeatClicked(Seat seat) {
        if (seat.getStatus() == Seat.Status.RESERVED) {
            Toast.makeText(this, "Seat " + seat.getName() + " is already reserved.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedSeats.contains(seat.getName())) {
            selectedSeats.remove(seat.getName());
            seat.setStatus(Seat.Status.AVAILABLE);
        } else {
            selectedSeats.add(seat.getName());
            seat.setStatus(Seat.Status.SELECTED);
        }

        seatAdapter.notifyDataSetChanged();
        updatePriceSummary();
    }

    private void updatePriceSummary() {
        double pricePerSeat = currentTicketPrice > 0 ? currentTicketPrice : DEFAULT_SEAT_PRICE;
        double total = (selectedSeats.size() * pricePerSeat) + (selectedSeats.size() > 0 ? SERVICE_FEE : 0.0);

        tvPrice.setText(String.format("RM %.2f", total));
        btnBuy.setText(String.format("Buy Ticket (RM %.2f)", total));
        btnBuy.setEnabled(selectedSeats.size() > 0);
    }

    private List<Seat> generateAllSeats(List<String> reservedSeats, List<String> currentSelectedSeats) {
        List<Seat> seats = new ArrayList<>();
        char[] rows = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J'};
        int columns = 10;

        for (char row : rows) {
            for (int col = 1; col <= columns; col++) {
                String seatName = String.valueOf(row) + col;
                Seat seat = new Seat(seatName, Seat.Status.AVAILABLE);
                if (reservedSeats.contains(seatName)) {
                    seat.setStatus(Seat.Status.RESERVED);
                } else if (currentSelectedSeats.contains(seatName)) {
                    seat.setStatus(Seat.Status.SELECTED);
                }
                seats.add(seat);
            }
        }
        return seats;
    }

    /**
     * prepares data including cinema name and navigates to OrderSummaryActivity.
     */
    private void handleBookingConfirmation() {
        if (selectedShowtime == null || selectedSeats.isEmpty() || selectedShowtime.getDocId() == null) {
            Toast.makeText(this, "Please select a valid showtime and at least one seat.", Toast.LENGTH_LONG).show();
            return;
        }

        // Prepare data for the next activity
        final String showtimeDocId = selectedShowtime.getDocId();
        final ArrayList<String> seatsToBook = new ArrayList<>(selectedSeats);
        final String movieTitleFinal = movieTitle;
        final Date showDateTimeFinal = selectedShowtime.getShowDateTime();
        final double ticketPriceFinal = currentTicketPrice > 0 ? currentTicketPrice : DEFAULT_SEAT_PRICE;
        final double totalPriceFinal = (seatsToBook.size() * ticketPriceFinal) + SERVICE_FEE;
        final String orderId = generateOrderId();

        final String cinemaNameFinal = selectedShowtime.getCinemaName();

        // Navigate to Order Summary Activity
        Intent intent = new Intent(BookingActivity.this, OrderSummaryActivity.class);
        intent.putExtra(EXTRA_MOVIE_TITLE, movieTitleFinal);
        intent.putExtra(OrderSummaryActivity.EXTRA_SHOWTIME_DATETIME, showDateTimeFinal.getTime());
        intent.putStringArrayListExtra(EXTRA_SELECTED_SEATS, seatsToBook);
        intent.putExtra(EXTRA_TICKET_PRICE, ticketPriceFinal);
        intent.putExtra(EXTRA_TOTAL_PRICE, totalPriceFinal);
        intent.putExtra(OrderSummaryActivity.EXTRA_SERVICE_FEE, SERVICE_FEE);
        intent.putExtra(OrderSummaryActivity.EXTRA_ORDER_ID, orderId);

        intent.putExtra(EXTRA_SHOWTIME_DOC_ID, showtimeDocId);
        intent.putExtra(EXTRA_CINEMA_NAME, cinemaNameFinal);

        // CRITICAL: Pass the poster URL so OrderSummaryActivity can display it
        intent.putExtra(OrderSummaryActivity.EXTRA_MOVIE_POSTER_URL, moviePosterUrl);

        startActivity(intent);
    }

    private String generateOrderId() {
        String uuid = UUID.randomUUID().toString().replaceAll("-", "");
        return uuid.substring(0, 9).toUpperCase(Locale.getDefault());
    }

    // --- Data Models (Updated to include Cinema Name and cinemaId) ---
    public static class Seat {
        public enum Status { AVAILABLE, SELECTED, RESERVED }
        private String name;
        private Status status;
        public Seat() {}
        public Seat(String name, Status status) {
            this.name = name;
            this.status = status;
        }
        public String getName() { return name; }
        public Status getStatus() { return status; }
        public void setStatus(Status status) { this.status = status; }
    }

    public static class Showtime {
        private String docId;
        private String movieId;
        private Date showDateTime;
        private List<String> bookedSeats;
        private String screenType;
        private double ticketPrice;
        private String cinemaName; // NEW FIELD
        private String cinemaId;   // NEW FIELD: Used for lookup

        public Showtime() {}

        public String getCinemaName() { return cinemaName; }
        public void setCinemaName(String cinemaName) { this.cinemaName = cinemaName; }
        public String getCinemaId() { return cinemaId; }
        public void setCinemaId(String cinemaId) { this.cinemaId = cinemaId; }


        public String getTimeString() {
            if (showDateTime == null) return "TBD";
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            return timeFormat.format(showDateTime);
        }

        public int getAvailableSeats() {
            int bookedCount = bookedSeats != null ? bookedSeats.size() : 0;
            return TOTAL_SEATS - bookedCount;
        }
        public String getDocId() { return docId; }
        public void setDocId(String docId) { this.docId = docId; }
        public Date getShowDateTime() { return showDateTime; }
        public void setShowDateTime(Date showDateTime) { this.showDateTime = showDateTime; }
        public List<String> getBookedSeats() { return bookedSeats; }
        public void setBookedSeats(List<String> bookedSeats) { this.bookedSeats = bookedSeats; }
        public String getMovieId() { return movieId; }
        public String getScreenType() { return screenType; }
        public void setScreenType(String screenType) { this.screenType = screenType; }
        public double getTicketPrice() { return ticketPrice; }
        public void setTicketPrice(double ticketPrice) { this.ticketPrice = ticketPrice; }
    }
}