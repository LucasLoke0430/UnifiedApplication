package com.example.unifiedapp;

public class Cinema {

    private String cinemaId;
    private String name;
    private String chainName;
    private String address;
    private Double latitude;
    private Double longitude;
    private double distance;

    public Cinema() {}

    public String getCinemaId() {
        return cinemaId;
    }

    public String getName() {
        return name;
    }

    public String getChainName() {
        return chainName;
    }

    public String getAddress() {
        return address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }
}
