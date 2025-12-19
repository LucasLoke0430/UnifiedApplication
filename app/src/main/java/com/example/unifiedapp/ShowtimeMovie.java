package com.example.unifiedapp;

import java.util.List;

/**
 * A wrapper class to combine a Movie object with a list of its available Showtimes.
 * Used for displaying movie listings in the Home screen RecyclerViews.
 */
public class ShowtimeMovie {
    private Movie movie;
    private List<Showtime> showtimes;

    public ShowtimeMovie() {
        // Required for potential future Firebase use, though usually managed locally
    }

    public ShowtimeMovie(Movie movie, List<Showtime> showtimes) {
        this.movie = movie;
        this.showtimes = showtimes;
    }

    public Movie getMovie() {
        return movie;
    }

    public void setMovie(Movie movie) {
        this.movie = movie;
    }

    public List<Showtime> getShowtimes() {
        return showtimes;
    }

    public void setShowtimes(List<Showtime> showtimes) {
        this.showtimes = showtimes;
    }
}