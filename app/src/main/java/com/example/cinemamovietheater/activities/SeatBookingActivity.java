package com.example.cinemamovietheater.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.cinemamovietheater.adapters.SeatsAdapter;
import com.example.cinemamovietheater.databinding.ActivitySeatBookingBinding;
import com.example.cinemamovietheater.models.CinemaSlot;
import com.example.cinemamovietheater.models.Movie;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SeatBookingActivity extends AppCompatActivity {

    private ActivitySeatBookingBinding binding;
    private Movie movie;
    private String cinemaName;
    private String date;
    private String time;
    private double unitPrice = 0.0;

    private List<Integer> occupancyList = new ArrayList<>();
    private Set<Integer> selectedSeats = new HashSet<>();
    private SeatsAdapter adapter;
    private FirebaseFirestore db;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySeatBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Loading seats...");
        progressDialog.setCancelable(false);

        movie = (Movie) getIntent().getSerializableExtra("movie");
        cinemaName = getIntent().getStringExtra("cinema");
        date = getIntent().getStringExtra("date");
        time = getIntent().getStringExtra("time");

        if (movie == null || cinemaName == null) {
            finish();
            return;
        }

        // Find unit price
        for (CinemaSlot slot : movie.getCinemaSlots()) {
            if (slot.getCinemaName().equals(cinemaName) && slot.getDate().equals(date) && (slot.getStartTime() + " to " + slot.getEndTime()).equals(time)) {
                unitPrice = slot.getPrice();
                break;
            }
        }

        binding.ivBack.setOnClickListener(v -> finish());
        
        adapter = new SeatsAdapter(occupancyList, selectedSeats, seatNumber -> {
            if (selectedSeats.contains(seatNumber)) {
                selectedSeats.remove(seatNumber);
            } else {
                selectedSeats.add(seatNumber);
            }
            updateUI();
            adapter.notifyDataSetChanged();
        });

        binding.rvSeats.setLayoutManager(new GridLayoutManager(this, 10));
        binding.rvSeats.setAdapter(adapter);

        binding.btnPay.setOnClickListener(v -> {
            if (selectedSeats.isEmpty()) {
                Toast.makeText(this, "Please select at least one seat", Toast.LENGTH_SHORT).show();
                return;
            }
            proceedToPayment();
        });

        fetchOccupancy();
    }

    private void fetchOccupancy() {
        progressDialog.show();
        // Generate a unique ID for this specific screening slot
        String slotId = cinemaName + "_" + movie.getId() + "_" + date + "_" + time.replace(":", "-").replace(" ", "");
        
        db.collection("Occupancy").document(slotId).get().addOnCompleteListener(task -> {
            progressDialog.dismiss();
            if (task.isSuccessful()) {
                DocumentSnapshot doc = task.getResult();
                if (doc.exists()) {
                    List<Long> taken = (List<Long>) doc.get("takenSeats");
                    if (taken != null) {
                        occupancyList.clear();
                        for (Long l : taken) occupancyList.add(l.intValue());
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void updateUI() {
        binding.tvSelectedCount.setText(selectedSeats.size() + " Seats Selected");
        binding.tvTotalPrice.setText("Total: ₪" + (selectedSeats.size() * unitPrice));
    }

    private void proceedToPayment() {
        Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra("movie", movie);
        intent.putExtra("cinema", cinemaName);
        intent.putExtra("date", date);
        intent.putExtra("time", time);
        intent.putExtra("selectedSeats", new ArrayList<>(selectedSeats));
        intent.putExtra("totalPrice", selectedSeats.size() * unitPrice);
        startActivity(intent);
    }
}