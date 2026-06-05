package com.example.cinemamovietheater.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.cinemamovietheater.R;
import com.example.cinemamovietheater.adapters.ShowtimesAdapter;
import com.example.cinemamovietheater.databinding.ActivityMovieDetailsBinding;
import com.example.cinemamovietheater.models.Movie;

public class MovieDetailsActivity extends AppCompatActivity {

    private ActivityMovieDetailsBinding binding;
    private Movie movie;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMovieDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        movie = (Movie) getIntent().getSerializableExtra("movie");
        if (movie == null) {
            finish();
            return;
        }

        displayDetails();
        setupActions();
    }

    private void displayDetails() {
        binding.tvTitle.setText(movie.getTitle());
        binding.tvRating.setText(movie.getRating());
        binding.tvType.setText(movie.getType());

        if (movie.getImageUrl() != null && !movie.getImageUrl().isEmpty()) {
            Glide.with(this).load(movie.getImageUrl()).placeholder(R.drawable.ic_movie).into(binding.ivPoster);
        }

        if (movie.getCinemaSlots() != null) {
            binding.rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
            binding.rvShowtimes.setAdapter(new ShowtimesAdapter(movie.getCinemaSlots()));
        }
    }

    private void setupActions() {
        binding.ivBack.setOnClickListener(v -> finish());

        binding.btnWatchTrailer.setOnClickListener(v -> {
            if (movie.getTeaserLink() != null && !movie.getTeaserLink().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(movie.getTeaserLink()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "No trailer link available", Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnBookTicket.setOnClickListener(v -> {
            Intent intent = new Intent(this, TicketBookingActivity.class);
            intent.putExtra("selectedMovieId", movie.getId());
            startActivity(intent);
        });
    }
}