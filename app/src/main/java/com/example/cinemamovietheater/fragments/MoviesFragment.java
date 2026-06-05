package com.example.cinemamovietheater.fragments;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.cinemamovietheater.R;
import com.example.cinemamovietheater.adapters.MovieFragmentAdapter;
import com.example.cinemamovietheater.databinding.FragmentMoviesBinding;
import com.example.cinemamovietheater.models.CinemaSlot;
import com.example.cinemamovietheater.models.Movie;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MoviesFragment extends Fragment {

    private FragmentMoviesBinding binding;
    private FirebaseFirestore db;
    private List<Movie> allMoviesList = new ArrayList<>();
    private List<Movie> filteredList = new ArrayList<>();
    private MovieFragmentAdapter adapter;
    private boolean isNowShowingSelected = true;
    private ProgressDialog progressDialog;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMoviesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();
        
        progressDialog = new ProgressDialog(getContext());
        progressDialog.setMessage("Loading movies...");
        progressDialog.setCancelable(false);
        
        adapter = new MovieFragmentAdapter(filteredList, movie -> {
            Intent intent = new Intent(getContext(), com.example.cinemamovietheater.activities.MovieDetailsActivity.class);
            intent.putExtra("movie", movie);
            startActivity(intent);
        });

        binding.rvMovies.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvMovies.setAdapter(adapter);

        setupTabs();
        setupSearch();
        fetchMovies();
    }

    private void setupTabs() {
        updateTabUI();

        binding.tvNowShowing.setOnClickListener(v -> {
            isNowShowingSelected = true;
            updateTabUI();
            applyFilters();
        });

        binding.tvAllMovies.setOnClickListener(v -> {
            isNowShowingSelected = false;
            updateTabUI();
            applyFilters();
        });
    }

    private void updateTabUI() {
        if (isNowShowingSelected) {
            binding.tvNowShowing.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            ((View)binding.tvNowShowing.getParent()).setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.nav_bg));
            
            binding.tvAllMovies.setTextColor(ContextCompat.getColor(requireContext(), R.color.nav_bg));
            ((View)binding.tvAllMovies.getParent()).setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white));
        } else {
            binding.tvNowShowing.setTextColor(ContextCompat.getColor(requireContext(), R.color.nav_bg));
            ((View)binding.tvNowShowing.getParent()).setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.white));
            
            binding.tvAllMovies.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            ((View)binding.tvAllMovies.getParent()).setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.nav_bg));
        }
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void fetchMovies() {
        if (progressDialog != null && !progressDialog.isShowing()) {
            progressDialog.show();
        }

        db.collection("Movies")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (isAdded() && progressDialog != null && progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }

                    if (task.isSuccessful()) {
                        allMoviesList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Movie movie = document.toObject(Movie.class);
                            allMoviesList.add(movie);
                        }
                        if (isAdded()) {
                            applyFilters();
                        }
                    } else {
                        if (isAdded()) {
                            Toast.makeText(getContext(), "Error fetching movies", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void applyFilters() {
        String query = binding.etSearch.getText().toString().toLowerCase().trim();
        String todayDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        
        filteredList.clear();

        for (Movie movie : allMoviesList) {
            boolean matchesTab = false;
            
            if (isNowShowingSelected) {
                // Now Showing: Movies that have at least one slot for today
                if (movie.getCinemaSlots() != null) {
                    for (CinemaSlot slot : movie.getCinemaSlots()) {
                        if (slot.getDate().equals(todayDate)) {
                            matchesTab = true;
                            break;
                        }
                    }
                }
            } else {
                // All Movies: Show all (today and future)
                // Assuming we only keep current/future movies in DB or filtering here
                matchesTab = true; 
            }

            if (matchesTab) {
                if (query.isEmpty() || movie.getTitle().toLowerCase().contains(query)) {
                    filteredList.add(movie);
                }
            }
        }
        
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
        super.onDestroyView();
        binding = null;
    }
}