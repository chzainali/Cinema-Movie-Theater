package com.example.cinemamovietheater.models;

import java.io.Serializable;
import java.util.List;

public class Booking implements Serializable {
    private String bookingId;
    private String userId;
    private String movieId;
    private String movieTitle;
    private String movieImageUrl;
    private String cinemaName;
    private String date;
    private String time;
    private List<Integer> seats;
    private double totalPrice;
    private long timestamp;

    public Booking() {
    }

    public Booking(String bookingId, String userId, String movieId, String movieTitle, String movieImageUrl, String cinemaName, String date, String time, List<Integer> seats, double totalPrice, long timestamp) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.movieId = movieId;
        this.movieTitle = movieTitle;
        this.movieImageUrl = movieImageUrl;
        this.cinemaName = cinemaName;
        this.date = date;
        this.time = time;
        this.seats = seats;
        this.totalPrice = totalPrice;
        this.timestamp = timestamp;
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getMovieId() {
        return movieId;
    }

    public void setMovieId(String movieId) {
        this.movieId = movieId;
    }

    public String getMovieTitle() {
        return movieTitle;
    }

    public void setMovieTitle(String movieTitle) {
        this.movieTitle = movieTitle;
    }

    public String getMovieImageUrl() {
        return movieImageUrl;
    }

    public void setMovieImageUrl(String movieImageUrl) {
        this.movieImageUrl = movieImageUrl;
    }

    public String getCinemaName() {
        return cinemaName;
    }

    public void setCinemaName(String cinemaName) {
        this.cinemaName = cinemaName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public List<Integer> getSeats() {
        return seats;
    }

    public void setSeats(List<Integer> seats) {
        this.seats = seats;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}