package com.example.cinemamovietheater.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinemamovietheater.databinding.ItemSeatBinding;

import java.util.List;
import java.util.Set;

public class SeatsAdapter extends RecyclerView.Adapter<SeatsAdapter.SeatViewHolder> {

    private List<Integer> occupancy; // List of booked seat numbers
    private Set<Integer> selectedSeats; // Currently selected by user
    private OnSeatClickListener listener;

    public interface OnSeatClickListener {
        void onSeatClick(int seatNumber);
    }

    public SeatsAdapter(List<Integer> occupancy, Set<Integer> selectedSeats, OnSeatClickListener listener) {
        this.occupancy = occupancy;
        this.selectedSeats = selectedSeats;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemSeatBinding binding = ItemSeatBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new SeatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        int seatNumber = position + 1;
        holder.binding.tvSeatNumber.setText(String.valueOf(seatNumber));

        if (occupancy.contains(seatNumber)) {
            // Booked
            holder.binding.cvSeat.setCardBackgroundColor(Color.parseColor("#c10f27")); // Red (nav_bg)
            holder.binding.cvSeat.setEnabled(false);
        } else if (selectedSeats.contains(seatNumber)) {
            // Selected
            holder.binding.cvSeat.setCardBackgroundColor(Color.parseColor("#4CAF50")); // Green
            holder.binding.cvSeat.setEnabled(true);
        } else {
            // Available
            holder.binding.cvSeat.setCardBackgroundColor(Color.parseColor("#A8A8A8")); // Grey
            holder.binding.cvSeat.setEnabled(true);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSeatClick(seatNumber);
            }
        });
    }

    @Override
    public int getItemCount() {
        return 100;
    }

    public static class SeatViewHolder extends RecyclerView.ViewHolder {
        ItemSeatBinding binding;

        public SeatViewHolder(@NonNull ItemSeatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}