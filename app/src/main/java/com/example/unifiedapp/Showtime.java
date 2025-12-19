package com.example.unifiedapp;

import com.google.firebase.firestore.DocumentId;
import com.google.firebase.firestore.ServerTimestamp;
import java.util.Date;

/**
 * Represents a specific screening time for a movie at a single cinema location.
 * This class contains the foreign keys that link the Movie and Cinema models.
 */
public class Showtime {

    // The unique ID of this specific showtime document in the /Showtimes collection
    @DocumentId
    private String showtimeId;

    // --- Foreign Keys (The core of the linking logic) ---

    // Links to the Movie document ID in the /Movies collection
    private String movieId;

    // Links to the Cinema document ID in the /Cinemas collection
    private String cinemaId;

    // --- Showtime Details ---

    private Date showDateTime;

    private double ticketPrice;
    private String screenType;  // e.g., "Standard 2D", "IMAX 3D", "Dolby Atmos"
    private int availableSeats;

    public Showtime() {}

    // --- Getters and Setters ---

    public String getShowtimeId() { return showtimeId; }
    public void setShowtimeId(String showtimeId) { this.showtimeId = showtimeId; }

    public String getMovieId() { return movieId; }
    public void setMovieId(String movieId) { this.movieId = movieId; }

    public String getCinemaId() { return cinemaId; }
    public void setCinemaId(String cinemaId) { this.cinemaId = cinemaId; }

    public Date getShowDateTime() { return showDateTime; }
    public void setShowDateTime(Date showDateTime) { this.showDateTime = showDateTime; }

    public double getTicketPrice() { return ticketPrice; }
    public void setTicketPrice(double ticketPrice) { this.ticketPrice = ticketPrice; }

    public String getScreenType() { return screenType; }
    public void setScreenType(String screenType) { this.screenType = screenType; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }
}