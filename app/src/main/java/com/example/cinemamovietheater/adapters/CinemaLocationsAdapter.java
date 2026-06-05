package com.example.cinemamovietheater.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinemamovietheater.databinding.ItemCinemaLocationBinding;
import com.example.cinemamovietheater.models.CinemaLocation;

import java.util.List;

public class CinemaLocationsAdapter extends RecyclerView.Adapter<CinemaLocationsAdapter.CinemaViewHolder> {

    private List<CinemaLocation> locations;
    private OnCinemaClickListener listener;

    public interface OnCinemaClickListener {
        void onCinemaClick(CinemaLocation location);
    }

    public CinemaLocationsAdapter(List<CinemaLocation> locations, OnCinemaClickListener listener) {
        this.locations = locations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CinemaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCinemaLocationBinding binding = ItemCinemaLocationBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new CinemaViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CinemaViewHolder holder, int position) {
        CinemaLocation location = locations.get(position);
        holder.binding.ivCinema.setImageResource(location.getImageResId());
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCinemaClick(location);
            }
        });
    }

    @Override
    public int getItemCount() {
        return locations.size();
    }

    public static class CinemaViewHolder extends RecyclerView.ViewHolder {
        ItemCinemaLocationBinding binding;

        public CinemaViewHolder(@NonNull ItemCinemaLocationBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}