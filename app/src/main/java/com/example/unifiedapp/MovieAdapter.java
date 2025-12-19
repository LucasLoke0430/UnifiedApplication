package com.example.unifiedapp;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for the vertical RecyclerView (rvMovieList) displaying movies and their showtime count.
 * Implements click handling using the OnMovieClickListener interface.
 */
public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private List<ShowtimeMovie> movieList;
    private final Context context;
    private final OnMovieClickListener listener; // Click listener instance
    private static final String TAG = "MovieListAdapter";

    /**
     * Interface definition for a callback to be invoked when a movie item is clicked.
     */
    public interface OnMovieClickListener {
        void onMovieClick(String movieId);
    }

    /**
     * Constructor now accepts the Context and the required click Listener.
     */
    public MovieAdapter(Context context, OnMovieClickListener listener) {
        this.context = context;
        this.movieList = new ArrayList<>();
        this.listener = listener;
    }

    /**
     * Updates the adapter's data set and notifies the RecyclerView to redraw.
     */
    public void updateData(List<ShowtimeMovie> newMovieList) {
        this.movieList.clear();
        this.movieList.addAll(newMovieList);
        notifyDataSetChanged();
        Log.d(TAG, "Adapter updated with " + newMovieList.size() + " items.");
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflating the custom layout file 'movies.xml' (R.layout.movies)
        View view = LayoutInflater.from(context).inflate(R.layout.movies, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        ShowtimeMovie item = movieList.get(position);
        Movie movie = item.getMovie();

        if (movie == null) {
            Log.e(TAG, "Movie object is null at position: " + position);
            return;
        }

        // --- 1. Load Movie Poster ---
        String posterUrl = movie.getPosterUrl();
        if (posterUrl != null && !posterUrl.isEmpty()) {

            Glide.with(context)
                    .load(posterUrl)
                    .placeholder(R.drawable.g)
                    .error(R.drawable.g)
                    .into(holder.ivMoviePoster);

        } else {
            // Set a generic placeholder if the URL is missing
            holder.ivMoviePoster.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        // --- 2. Bind Text ---
        holder.tvMovieTitle.setText(movie.getTitle());

        // Ensure showtimes list is not null before checking size
        int showtimeCount = item.getShowtimes() != null ? item.getShowtimes().size() : 0;
        // Use String.format and Locale for better consistency
        String showtimeCountText = String.format(Locale.getDefault(), "%d showtime%s available",
                showtimeCount, showtimeCount == 1 ? "" : "s");
        holder.tvShowtimeCount.setText(showtimeCountText);

        // --- 3. Handle Click Event ---
        holder.itemView.setOnClickListener(v -> {
            if (listener != null && movie.getDocId() != null) {
                // movie.getDocId() is the movieId we use for navigation
                listener.onMovieClick(movie.getDocId());
            } else {
                Log.e(TAG, "Click listener is null or movie ID is missing.");
            }
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    /**
     * ViewHolder holds the view for a single movie listing.
     */
    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView ivMoviePoster;
        TextView tvMovieTitle;
        TextView tvShowtimeCount;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);

            ivMoviePoster = itemView.findViewById(R.id.ivMoviePoster);
            tvMovieTitle = itemView.findViewById(R.id.tvMovieTitle);
            tvShowtimeCount = itemView.findViewById(R.id.tvShowtimeCount);

            if (ivMoviePoster == null || tvMovieTitle == null || tvShowtimeCount == null) {
                Log.e(TAG, "CRITICAL: One or more views are null. Check your R.layout.movies file for IDs: ivMoviePoster, tvMovieTitle, tvShowtimeCount.");
            }
        }
    }
}