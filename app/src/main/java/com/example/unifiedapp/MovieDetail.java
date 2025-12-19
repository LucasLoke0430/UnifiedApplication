package com.example.unifiedapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

/**
 * Displays detailed information about a single movie, fetched from Firestore.
 */
public class MovieDetail extends AppCompatActivity {
    private static final String TAG = "MovieDetailActivity";
    public static final String EXTRA_MOVIE_ID = "movie_id";

    private FirebaseFirestore db;
    private String movieId;

    // UI Components
    private TextView txtMovieTitle;
    private TextView txtGenre;
    private TextView txtRuntime;
    private TextView txtDescription;
    private ImageView imgPoster;
    private MaterialButton btnBookNow;
    private ImageButton btnBack;

    // Cast List components
    private RecyclerView rvCastList;
    private TextView tvCastTitle;
    private RecyclerView rvComments;
    private EditText etComment;
    private CheckBox cbSpoiler;
    private MaterialButton btnPostComment;

    private CommentAdapter commentAdapter;
    private final List<Comment> commentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.movie_des);

        db = FirebaseFirestore.getInstance();

        // 1. Get Movie ID from Intent
        movieId = getIntent().getStringExtra(EXTRA_MOVIE_ID);
        if (movieId == null) {
            Log.e(TAG, "Error: Movie ID not passed via Intent.");
            Toast.makeText(this, "Movie data is missing.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Log.d(TAG, "Received Movie ID: " + movieId);

        // 2. Initialize UI Components
        txtMovieTitle = findViewById(R.id.txtMovieTitle);
        txtGenre = findViewById(R.id.txtGenre);
        txtRuntime = findViewById(R.id.txtRuntime);
        txtDescription = findViewById(R.id.txtDescription);
        imgPoster = findViewById(R.id.imgPoster);
        btnBookNow = findViewById(R.id.btnBookNow);
        btnBack = findViewById(R.id.btnBack);
        rvComments = findViewById(R.id.rvComments);
        etComment = findViewById(R.id.etComment);
        cbSpoiler = findViewById(R.id.cbSpoiler);
        btnPostComment = findViewById(R.id.btnPostComment);

        // Initialize Cast List components
        rvCastList = findViewById(R.id.rvCastList); // Match the new XML ID
        tvCastTitle = findViewById(R.id.tvCastTitle);


        // 3. Setup Listeners
        btnBack.setOnClickListener(v -> finish());
        btnBookNow.setOnClickListener(this::handleBookNowClick);

        // 4. Fetch Data
        fetchMovieDetails(movieId);

        commentAdapter = new CommentAdapter(this, commentList);
        rvComments.setLayoutManager(new LinearLayoutManager(this));
        rvComments.setAdapter(commentAdapter);
        loadComments();
        btnPostComment.setOnClickListener(v -> postComment());
    }

    /**
     * Fetches the Movie document from Firestore using the docId.
     */
    private void fetchMovieDetails(String docId) {
        db.collection("Movies")
                .whereEqualTo("docId", docId)
                .limit(1)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    if (!querySnapshot.isEmpty()) {
                        QueryDocumentSnapshot document = (QueryDocumentSnapshot) querySnapshot.getDocuments().get(0);
                        Movie movie = document.toObject(Movie.class);
                        if (movie != null) {
                            displayMovieDetails(movie);
                            Log.i(TAG, "Successfully loaded details for movie: " + movie.getTitle());
                        } else {
                            Log.e(TAG, "Deserialization failed for movie document: " + document.getId());
                            Toast.makeText(this, "Failed to parse movie details.", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.w(TAG, "No movie found for docId: " + docId);
                        Toast.makeText(this, "Movie not found.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error fetching movie details from Firestore.", e);
                    Toast.makeText(this, "Connection error. Please try again.", Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Populates the UI with the fetched Movie object.
     */
    private void displayMovieDetails(Movie movie) {
        // 1. Poster
        if (movie.getPosterUrl() != null && !movie.getPosterUrl().isEmpty()) {
            Glide.with(this)
                    .load(movie.getPosterUrl())
                    .placeholder(R.drawable.g)
                    .error(R.drawable.g)
                    .into(imgPoster);
        } else {
            imgPoster.setImageResource(R.drawable.g);
        }

        // 2. Text Content
        txtMovieTitle.setText(movie.getTitle());
        txtGenre.setText(movie.getGenre());


        txtDescription.setText(movie.getSynopsis() != null ? movie.getSynopsis() : "No synopsis available.");

        // 3. Cast List (Using MovieDetailAdapter)
        // Ensure Movie.getCast() returns List<CastMember>
        List<CastMember> castList = movie.getCast() != null ? movie.getCast() : new ArrayList<>();

        if (!castList.isEmpty()) {
            tvCastTitle.setVisibility(View.VISIBLE);
            rvCastList.setVisibility(View.VISIBLE);
            displayCast(castList);
        } else {
            tvCastTitle.setVisibility(View.GONE);
            rvCastList.setVisibility(View.GONE);
        }
    }

    /**
     * Initializes the horizontal RecyclerView for the cast members.
     */
    private void displayCast(List<CastMember> castList) {
        // Use a horizontal layout manager
        rvCastList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        // Initialize the adapter with the fetched cast data
        MovieDetailAdapter adapter = new MovieDetailAdapter(this, castList);
        rvCastList.setAdapter(adapter);
    }


    private void handleBookNowClick(View view) {
        // 1. Check if movie details are loaded
        if (movieId == null || txtMovieTitle == null) {
            Toast.makeText(this, "Movie data is still loading. Please wait.", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Navigate to the Booking/Seat Selection screen
        Intent intent = new Intent(this, BookingActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, movieId);
        intent.putExtra("EXTRA_MOVIE_TITLE", txtMovieTitle.getText().toString());
        startActivity(intent);

        Toast.makeText(this, "Starting booking flow for: " + txtMovieTitle, Toast.LENGTH_SHORT).show();
    }

    private void loadComments() {
        db.collection("Movies")
                .document(movieId)
                .collection("comments")
                .orderBy("timestamp")
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    commentList.clear();
                    for (QueryDocumentSnapshot doc : value) {
                        commentList.add(doc.toObject(Comment.class));
                    }
                    commentAdapter.notifyDataSetChanged();
                });
    }

    private void postComment() {
        String text = etComment.getText().toString().trim();

        if (text.isEmpty()) {
            Toast.makeText(this, "Comment cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String userName = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        boolean spoiler = cbSpoiler.isChecked();

        Map<String, Object> comment = new HashMap<>();
        comment.put("userId", userId);
        comment.put("userName", userName);
        comment.put("comment", text);
        comment.put("spoiler", spoiler);
        comment.put("timestamp", Timestamp.now());

        db.collection("Movies")
                .document(movieId)
                .collection("comments")
                .add(comment)
                .addOnSuccessListener(doc -> {
                    etComment.setText("");
                    cbSpoiler.setChecked(false);
                    Toast.makeText(this, "Comment posted", Toast.LENGTH_SHORT).show();
                });
    }
}