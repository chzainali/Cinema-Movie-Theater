package com.example.cinemamovietheater.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cinemamovietheater.databinding.ActivityPaymentBinding;
import com.example.cinemamovietheater.models.Booking;
import com.example.cinemamovietheater.models.Movie;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentActivity extends AppCompatActivity {

    private ActivityPaymentBinding binding;
    private Movie movie;
    private String cinemaName;
    private String date;
    private String time;
    private List<Integer> selectedSeats;
    private double totalPrice;

    private FirebaseFirestore db;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        movie = (Movie) getIntent().getSerializableExtra("movie");
        cinemaName = getIntent().getStringExtra("cinema");
        date = getIntent().getStringExtra("date");
        time = getIntent().getStringExtra("time");
        selectedSeats = (List<Integer>) getIntent().getSerializableExtra("selectedSeats");
        totalPrice = getIntent().getDoubleExtra("totalPrice", 0.0);

        if (movie == null || selectedSeats == null) {
            finish();
            return;
        }

        displaySummary();
        setupFormatters();
        binding.ivBack.setOnClickListener(v -> finish());
        binding.btnConfirm.setOnClickListener(v -> validateAndConfirm());
    }

    private void setupFormatters() {
        // Expiry Formatter (MM/YY)
        binding.etExpiry.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String input = s.toString();
                if (count == 1 && input.length() == 2) {
                    binding.etExpiry.setText(input + "/");
                    binding.etExpiry.setSelection(input.length() + 1);
                } else if (before == 1 && input.length() == 2 && input.endsWith("/")) {
                    binding.etExpiry.setText(input.substring(0, 1));
                    binding.etExpiry.setSelection(1);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Card Number Formatter (XXXX XXXX XXXX XXXX)
        binding.etCardNumber.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdating) return;

                String original = s.toString();
                String clean = original.replace(" ", "");
                
                StringBuilder formatted = new StringBuilder();
                for (int i = 0; i < clean.length(); i++) {
                    if (i > 0 && i % 4 == 0) {
                        formatted.append(" ");
                    }
                    formatted.append(clean.charAt(i));
                }

                String result = formatted.toString();
                if (!result.equals(original)) {
                    isUpdating = true;
                    binding.etCardNumber.setText(result);
                    binding.etCardNumber.setSelection(result.length());
                    isUpdating = false;
                }
            }
        });
    }

    private void displaySummary() {
        binding.tvMovieTitle.setText(movie.getTitle());
        binding.tvCinemaInfo.setText(cinemaName + " | " + date + " | " + time);
        binding.tvSeats.setText("Seats: " + selectedSeats.toString().replace("[", "").replace("]", ""));
        binding.tvTotalAmount.setText("Total Amount: ₪" + totalPrice);
    }

    private void validateAndConfirm() {
        String name = binding.etCardName.getText().toString().trim();
        String number = binding.etCardNumber.getText().toString().trim();
        String expiry = binding.etExpiry.getText().toString().trim();
        String cvv = binding.etCVV.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            binding.etCardName.setError("Name required");
            return;
        }
        if (number.length() < 16) {
            binding.etCardNumber.setError("Invalid card number");
            return;
        }
        if (expiry.length() < 5 || !expiry.contains("/")) {
            binding.etExpiry.setError("Invalid expiry (MM/YY)");
            return;
        }
        if (cvv.length() < 3) {
            binding.etCVV.setError("Invalid CVV");
            return;
        }

        saveBooking();
    }

    private void saveBooking() {
        progressDialog.setMessage("Finalizing booking...");
        progressDialog.show();

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String bookingId = db.collection("Bookings").document().getId();

        Booking booking = new Booking(
                bookingId, userId, movie.getId(), movie.getTitle(), movie.getImageUrl(),
                cinemaName, date, time, selectedSeats, totalPrice, System.currentTimeMillis()
        );

        // 1. Save Booking
        db.collection("Bookings").document(bookingId).set(booking)
                .addOnSuccessListener(aVoid -> {
                    // 2. Update Occupancy
                    updateOccupancy();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Booking failed", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateOccupancy() {
        String slotId = cinemaName + "_" + movie.getId() + "_" + date + "_" + time.replace(":", "-").replace(" ", "");
        
        Map<String, Object> updates = new HashMap<>();
        updates.put("takenSeats", FieldValue.arrayUnion(selectedSeats.toArray()));

        db.collection("Occupancy").document(slotId).set(updates, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Ticket Booked Successfully!", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Failed to update occupancy", Toast.LENGTH_SHORT).show();
                });
    }
}