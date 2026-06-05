package com.example.cinemamovietheater.models;

import java.io.Serializable;

public class CinemaSlot implements Serializable {
    private String cinemaName;
    private String date;
    private String startTime;
    private String endTime;
    private double price;

    public CinemaSlot() {
    }

    public CinemaSlot(String cinemaName, String date, String startTime, String endTime, double price) {
        this.cinemaName = cinemaName;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.price = price;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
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

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
}