package com.example.cinemamovietheater.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinemamovietheater.databinding.ActivityTicketBookingBinding;
import com.example.cinemamovietheater.models.CinemaSlot;
import com.example.cinemamovietheater.models.Movie;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class TicketBookingActivity extends AppCompatActivity {

    private ActivityTicketBookingBinding binding;
    private FirebaseFirestore db;
    private List<Movie> allMovies = new ArrayList<>();
    private ProgressDialog progressDialog;

    private String selectedCinema = "";
    private Movie selectedMovie = null;
    private String selectedDate = "";
    private String selectedTime = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTicketBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading movies...");
        progressDialog.setCancelable(false);

        binding.ivBack.setOnClickListener(v -> finish());
        binding.btnProceed.setOnClickListener(v -> proceedToSeatBooking());

        setupClickableRows();
        fetchMovies();
    }

    private void setupClickableRows() {
        binding.cvCinema.setOnClickListener(v -> binding.spinnerCinema.performClick());
        binding.cvMovie.setOnClickListener(v -> binding.spinnerMovie.performClick());
        binding.cvDate.setOnClickListener(v -> binding.spinnerDate.performClick());
        binding.cvTime.setOnClickListener(v -> binding.spinnerTime.performClick());
    }

    private void fetchMovies() {
        progressDialog.show();
        db.collection("Movies").get().addOnCompleteListener(task -> {
            progressDialog.dismiss();
            if (task.isSuccessful()) {
                allMovies.clear();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    allMovies.add(doc.toObject(Movie.class));
                }
                setupCinemaSpinner();
            } else {
                Toast.makeText(this, "Failed to load movies", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupCinemaSpinner() {
        String[] cinemaNames = {
                "Select Cinema",
                "Cinema City Kfar Saba Complex",
                "Cinema City Netanya Complex",
                "Cinema City Hadera Complex",
                "Cinema City Be’er Sheva Complex",
                "Cinema City Ashdod Complex",
                "Cinema City Glilot Complex",
                "Cinema City Rishon LeZion Complex",
                "Cinema City Jerusalem Complex"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cinemaNames);
        binding.spinnerCinema.setAdapter(adapter);

        binding.spinnerCinema.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedCinema = cinemaNames[position];
                    updateMovieSpinner();
                } else {
                    selectedCinema = "";
                    resetSpinners(1);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateMovieSpinner() {
        List<String> movieTitles = new ArrayList<>();
        movieTitles.add("Select Movie");
        List<Movie> availableMovies = new ArrayList<>();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        long now = System.currentTimeMillis();

        for (Movie m : allMovies) {
            if (m.getCinemaSlots() == null) continue;
            boolean hasValidSlot = false;
            for (CinemaSlot slot : m.getCinemaSlots()) {
                if (slot.getCinemaName().equals(selectedCinema)) {
                    try {
                        Date endD = sdf.parse(slot.getDate() + " " + slot.getEndTime());
                        if (endD != null && endD.getTime() > now) {
                            hasValidSlot = true;
                            break;
                        }
                    } catch (ParseException ignored) {}
                }
            }
            if (hasValidSlot) {
                availableMovies.add(m);
                movieTitles.add(m.getTitle());
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, movieTitles);
        binding.spinnerMovie.setAdapter(adapter);

        binding.spinnerMovie.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedMovie = availableMovies.get(position - 1);
                    updateDateSpinner();
                } else {
                    selectedMovie = null;
                    resetSpinners(2);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateDateSpinner() {
        Set<String> dates = new HashSet<>();
        dates.add("Select Date");
        
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        long now = System.currentTimeMillis();

        for (CinemaSlot slot : selectedMovie.getCinemaSlots()) {
            if (slot.getCinemaName().equals(selectedCinema)) {
                try {
                    Date endD = sdf.parse(slot.getDate() + " " + slot.getEndTime());
                    if (endD != null && endD.getTime() > now) {
                        dates.add(slot.getDate());
                    }
                } catch (ParseException ignored) {}
            }
        }

        List<String> dateList = new ArrayList<>(dates);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dateList);
        binding.spinnerDate.setAdapter(adapter);

        binding.spinnerDate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0 && !dateList.get(position).equals("Select Date")) {
                    selectedDate = dateList.get(position);
                    updateTimeSpinner();
                } else {
                    selectedDate = "";
                    resetSpinners(3);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateTimeSpinner() {
        List<String> times = new ArrayList<>();
        times.add("Select Time");

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        long now = System.currentTimeMillis();

        for (CinemaSlot slot : selectedMovie.getCinemaSlots()) {
            if (slot.getCinemaName().equals(selectedCinema) && slot.getDate().equals(selectedDate)) {
                try {
                    Date endD = sdf.parse(slot.getDate() + " " + slot.getEndTime());
                    if (endD != null && endD.getTime() > now) {
                        times.add(slot.getStartTime() + " to " + slot.getEndTime());
                    }
                } catch (ParseException ignored) {}
            }
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, times);
        binding.spinnerTime.setAdapter(adapter);

        binding.spinnerTime.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    selectedTime = times.get(position);
                } else {
                    selectedTime = "";
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void resetSpinners(int level) {
        if (level <= 1) binding.spinnerMovie.setAdapter(null);
        if (level <= 2) binding.spinnerDate.setAdapter(null);
        if (level <= 3) binding.spinnerTime.setAdapter(null);
    }

    private void proceedToSeatBooking() {
        if (selectedCinema.isEmpty() || selectedMovie == null || selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "Please select all options", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, SeatBookingActivity.class);
        intent.putExtra("movie", selectedMovie);
        intent.putExtra("cinema", selectedCinema);
        intent.putExtra("date", selectedDate);
        intent.putExtra("time", selectedTime);
        startActivity(intent);
    }
}