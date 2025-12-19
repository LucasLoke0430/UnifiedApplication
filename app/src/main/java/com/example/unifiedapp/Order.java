package com.example.unifiedapp;

import com.google.firebase.Timestamp;

import java.util.List;

public class Order {
    private String orderId;
    private String movie;
    private String cinemaLocation;
    private String hallName;
    private double total;
    private List<String> seats;
    private Timestamp timestamp;
    private String showtimeDocId;

    public Order() {}

    // Constructor
    public Order(String orderId, String movie, String cinemaLocation, String hallName,
                 double total, List<String> seats, Timestamp timestamp, String showtimeDocId) {
        this.orderId = orderId;
        this.movie = movie;
        this.cinemaLocation = cinemaLocation;
        this.hallName = hallName;
        this.total = total;
        this.seats = seats;
        this.timestamp = timestamp;
        this.showtimeDocId = showtimeDocId;
    }

    // Getters
    public String getOrderId() { return orderId; }
    public String getMovie() { return movie; }
    public String getCinemaLocation() { return cinemaLocation; }
    public String getHallName() { return hallName; }
    public double getTotal() { return total; }
    public List<String> getSeats() { return seats; }
    public Timestamp getTimestamp() { return timestamp; }
    public String getShowtimeDocId() { return showtimeDocId; }
}
