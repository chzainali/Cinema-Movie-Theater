package com.example.cinemamovietheater.activities.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cinemamovietheater.activities.LoginActivity;
import com.example.cinemamovietheater.adapters.MoviesAdapter;
import com.example.cinemamovietheater.databinding.ActivityAdminDashboardBinding;
import com.example.cinemamovietheater.models.Movie;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;
    private MoviesAdapter adapter;
    private List<Movie> movieList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        movieList = new ArrayList<>();
        adapter = new MoviesAdapter(movieList);

        binding.rvMovies.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMovies.setAdapter(adapter);

        binding.btnLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(AdminDashboardActivity.this, LoginActivity.class));
            finish();
        });

        binding.fabAddMovie.setOnClickListener(v -> {
            startActivity(new Intent(AdminDashboardActivity.this, AddMovieActivity.class));
        });

        fetchMovies();
    }

    @Override
    protected void onResume() {
        super.onResume();
        fetchMovies();
    }

    private void fetchMovies() {
        db.collection("Movies")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        movieList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Movie movie = document.toObject(Movie.class);
                            movieList.add(movie);
                        }
                        adapter.notifyDataSetChanged();
                        
                        if (movieList.isEmpty()) {
                            Toast.makeText(AdminDashboardActivity.this, "No movies found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(AdminDashboardActivity.this, "Error fetching movies: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}