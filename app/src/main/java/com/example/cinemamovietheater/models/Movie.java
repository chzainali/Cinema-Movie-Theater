package com.example.cinemamovietheater.models;

import java.io.Serializable;
import java.util.List;

public class Movie implements Serializable {
    private String id;
    private String title;
    private String type;
    private String teaserLink;
    private String rating;
    private String imageUrl;
    private long timestamp;
    private List<CinemaSlot> cinemaSlots;

    public Movie() {
    }

    public Movie(String id, String title, String type, String teaserLink, String rating, String imageUrl, long timestamp, List<CinemaSlot> cinemaSlots) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.teaserLink = teaserLink;
        this.rating = rating;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
        this.cinemaSlots = cinemaSlots;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getTeaserLink() {
        return teaserLink;
    }

    public void setTeaserLink(String teaserLink) {
        this.teaserLink = teaserLink;
    }

    public String getRating() {
        return rating;
    }

    public void setRating(String rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public List<CinemaSlot> getCinemaSlots() {
        return cinemaSlots;
    }

    public void setCinemaSlots(List<CinemaSlot> cinemaSlots) {
        this.cinemaSlots = cinemaSlots;
    }
}