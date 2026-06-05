package com.example.cinemamovietheater.models;

public class CinemaLocation {
    private String name;
    private int imageResId;

    public CinemaLocation(String name, int imageResId) {
        this.name = name;
        this.imageResId = imageResId;
    }

    public String getName() {
        return name;
    }

    public int getImageResId() {
        return imageResId;
    }
}