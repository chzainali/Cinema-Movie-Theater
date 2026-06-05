package com.example.cinemamovietheater.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cinemamovietheater.adapters.MyBookingsAdapter;
import com.example.cinemamovietheater.databinding.ActivityMyBookingsBinding;
import com.example.cinemamovietheater.models.Booking;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MyBookingsActivity extends AppCompatActivity {
    private ActivityMyBookingsBinding binding;
    private List<Booking> bookingList = new ArrayList<>();
    private MyBookingsAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyBookingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        adapter = new MyBookingsAdapter(bookingList);

        binding.rvBookings.setLayoutManager(new LinearLayoutManager(this));
        binding.rvBookings.setAdapter(adapter);

        binding.ivBack.setOnClickListener(v -> finish());

        fetchBookings();
    }

    private void fetchBookings() {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        db.collection("Bookings")
                .whereEqualTo("userId", userId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        bookingList.clear();
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            bookingList.add(doc.toObject(Booking.class));
                        }

                        bookingList.sort((b1, b2) -> Long.compare(b2.getTimestamp(), b1.getTimestamp()));

                        adapter.notifyDataSetChanged();

                        if (bookingList.isEmpty()) {
                            binding.tvEmpty.setVisibility(View.VISIBLE);
                        } else {
                            binding.tvEmpty.setVisibility(View.GONE);
                        }
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Unknown error";
                        Toast.makeText(this, "Error: " + error, Toast.LENGTH_LONG).show();
                    }
                });
    }
}