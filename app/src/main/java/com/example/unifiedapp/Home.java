package com.example.unifiedapp;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class Home extends AppCompatActivity implements MovieAdapter.OnMovieClickListener {

    private static final String PREFS_NAME = "CinemaPrefs";
    private static final String KEY_SELECTED_CINEMA_ID = "selected_cinema_id";

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private TextView tvGreeting, tvProfile, tvCinemaTitle;
    private ImageView ivSearch, ivProfile;
    private RecyclerView rvMovieList, trendingRecycler;

    private ImageView featuredPoster;
    private Button btnWatchTrailer, btnBook;
    private TextView featuredTitle, featuredLang, featuredGenre;

    private MovieAdapter movieListAdapter, trendingAdapter;
    private String selectedCinemaId;
    private ShowtimeMovie featuredMovie;
    private List<ShowtimeMovie> fullMovieList = new ArrayList<>();

    // -------------------------------------------------
    // Cinema selection launcher
    private final ActivityResultLauncher<Intent> cinemaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK) {
                            Intent data = result.getData();
                            if (data != null) {
                                selectedCinemaId = getSelectedCinemaId();
                                String cinemaName = data.getStringExtra("selectedCinema");
                                tvCinemaTitle.setText(cinemaName);

                                // Clear old movies
                                fullMovieList.clear();
                                movieListAdapter.updateData(new ArrayList<>());
                                trendingAdapter.updateData(new ArrayList<>());

                                // Fetch new movies
                                fetchMoviesAndShowtimesForCinema(selectedCinemaId, new Date());
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.home);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        bindViews();
        setupClickListeners();
        updateHeaderUI();

        selectedCinemaId = getSelectedCinemaId();
        if (selectedCinemaId == null) {
            // Launch cinema selection if none selected
            cinemaLauncher.launch(new Intent(this, LocationSelectionActivity.class));
            return;
        }

        displayCinemaName(selectedCinemaId);

        rvMovieList.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));
        trendingRecycler.setLayoutManager(new LinearLayoutManager(this, RecyclerView.HORIZONTAL, false));

        movieListAdapter = new MovieAdapter(this, this);
        trendingAdapter = new MovieAdapter(this, this);

        rvMovieList.setAdapter(movieListAdapter);
        trendingRecycler.setAdapter(trendingAdapter);

        fetchMoviesAndShowtimesForCinema(selectedCinemaId, new Date());
    }

    private void bindViews() {
        tvGreeting = findViewById(R.id.tvGreeting);
        tvProfile = findViewById(R.id.tvProfile);
        ivSearch = findViewById(R.id.ivSearch);
        ivProfile = findViewById(R.id.ivProfile);
        tvCinemaTitle = findViewById(R.id.tvCinemaTitle);

        rvMovieList = findViewById(R.id.rvMovieList);
        trendingRecycler = findViewById(R.id.trendingRecycler);

        featuredPoster = findViewById(R.id.featuredPoster);
        btnWatchTrailer = findViewById(R.id.btnWatchTrailer);
        btnBook = findViewById(R.id.btnBook);
        featuredTitle = findViewById(R.id.featuredTitle);
        featuredLang = findViewById(R.id.featuredLang);
        featuredGenre = findViewById(R.id.featuredGenre);
    }

    private void setupClickListeners() {

        // ---------------- Profile ----------------
        View.OnClickListener profileClick = v -> startActivity(new Intent(this, ProfileActivity.class));
        tvProfile.setOnClickListener(profileClick);
        ivProfile.setOnClickListener(profileClick);

        // ---------------- Search ----------------
        ivSearch.setOnClickListener(v -> {
            if (fullMovieList.isEmpty()) {
                Toast.makeText(this, "Movies not loaded yet", Toast.LENGTH_SHORT).show();
                return;
            }
            showSearchDialog();
        });

        // ---------------- Cinema selection ----------------
        tvCinemaTitle.setOnClickListener(v ->
                cinemaLauncher.launch(new Intent(this, LocationSelectionActivity.class))
        );

        // ---------------- Featured trailer ----------------
        btnWatchTrailer.setOnClickListener(v -> {
            if (featuredMovie != null && featuredMovie.getMovie() != null &&
                    featuredMovie.getMovie().getTrailerUrl() != null) {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(featuredMovie.getMovie().getTrailerUrl())));
            }
        });

        featuredPoster.setOnClickListener(v -> {
            if (featuredMovie != null && featuredMovie.getMovie() != null) {
                onMovieClick(featuredMovie.getMovie().getDocId());
            }
        });
    }
    protected void onResume() {
        super.onResume();
        // Refresh username from FirebaseUser
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            String name = user.getDisplayName();
            tvGreeting.setText("Hey, " + (name != null ? name : user.getEmail().split("@")[0]));
        } else {
            tvGreeting.setText("Welcome Guest!");
        }
    }

    private void updateHeaderUI() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            db.collection("users").document(user.getUid())
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists() && doc.getString("displayName") != null) {
                            tvGreeting.setText("Hey, " + doc.getString("displayName"));
                        } else {
                            tvGreeting.setText("Hey, " + user.getEmail().split("@")[0]);
                        }
                    })
                    .addOnFailureListener(e -> tvGreeting.setText("Hey, " + user.getEmail().split("@")[0]));
        } else {
            tvGreeting.setText("Welcome Guest!");
        }
    }


    private String getSelectedCinemaId() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getString(KEY_SELECTED_CINEMA_ID, null);
    }

    private void displayCinemaName(String cinemaId) {
        db.collection("Cinemas")
                .whereEqualTo("cinemaId", cinemaId)
                .limit(1)
                .get()
                .addOnSuccessListener(qs -> {
                    if (!qs.isEmpty()) {
                        Cinema cinema = qs.getDocuments().get(0).toObject(Cinema.class);
                        tvCinemaTitle.setText(cinema != null ? cinema.getName() : cinemaId);
                    }
                });
    }

    private void fetchMoviesAndShowtimesForCinema(String cinemaId, Date date) {
        Map<String, List<Showtime>> showtimesByMovie = new HashMap<>();

        db.collection("Showtimes")
                .whereEqualTo("cinemaId", cinemaId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    Set<String> movieIds = snapshot.getDocuments().stream()
                            .map(d -> {
                                Showtime st = d.toObject(Showtime.class);
                                if (st != null) {
                                    showtimesByMovie.computeIfAbsent(st.getMovieId(), k -> new ArrayList<>()).add(st);
                                    return st.getMovieId();
                                }
                                return null;
                            }).filter(id -> id != null)
                            .collect(Collectors.toSet());

                    if (movieIds.isEmpty()) return;

                    db.collection("Movies")
                            .whereIn("docId", new ArrayList<>(movieIds).subList(0,
                                    Math.min(10, movieIds.size())))
                            .get()
                            .addOnSuccessListener(movieSnap -> {

                                List<ShowtimeMovie> result = new ArrayList<>();
                                for (QueryDocumentSnapshot doc : movieSnap) {
                                    Movie movie = doc.toObject(Movie.class);
                                    if (movie != null) {
                                        result.add(new ShowtimeMovie(movie, showtimesByMovie.get(movie.getDocId())));
                                    }
                                }

                                fullMovieList.clear();
                                fullMovieList.addAll(result);

                                movieListAdapter.updateData(result);
                                trendingAdapter.updateData(
                                        result.stream().filter(sm -> sm.getMovie().isTrending()).collect(Collectors.toList())
                                );

                                updateFeaturedMovie(result);
                            });
                });
    }

    private void updateFeaturedMovie(List<ShowtimeMovie> movies) {
        if (movies.isEmpty()) return;

        featuredMovie = movies.stream().filter(sm -> sm.getMovie().isTrending()).findFirst().orElse(movies.get(0));
        Movie m = featuredMovie.getMovie();

        featuredTitle.setText(m.getTitle().toUpperCase(Locale.getDefault()));
        featuredLang.setText(m.getRating() + " · " + m.getLanguage());
        featuredGenre.setText(m.getGenre());

        if (m.getPosterUrl() != null) {
            Picasso.get().load(m.getPosterUrl()).placeholder(R.drawable.g).into(featuredPoster);
        }
    }

    private void showSearchDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_search, null);
        builder.setView(view);

        TextView etSearch = view.findViewById(R.id.etSearch);
        RecyclerView rvSearch = view.findViewById(R.id.searchRecycler);

        rvSearch.setLayoutManager(new LinearLayoutManager(this));
        MovieAdapter adapter = new MovieAdapter(this, this);
        rvSearch.setAdapter(adapter);
        adapter.updateData(fullMovieList);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String q = s.toString().toLowerCase();
                List<ShowtimeMovie> filtered = new ArrayList<>();
                for (ShowtimeMovie sm : fullMovieList) {
                    if (sm.getMovie().getTitle().toLowerCase().contains(q)) {
                        filtered.add(sm);
                    }
                }
                adapter.updateData(filtered);
            }
        });

        builder.setNegativeButton("Close", (d, w) -> d.dismiss());
        builder.show();
    }

    @Override
    public void onMovieClick(String movieId) {
        startActivity(new Intent(this, MovieDetail.class).putExtra("movie_id", movieId));
    }
}
