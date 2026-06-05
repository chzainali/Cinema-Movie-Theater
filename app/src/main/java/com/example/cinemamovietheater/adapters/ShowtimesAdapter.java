package com.example.cinemamovietheater.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.cinemamovietheater.databinding.ItemShowtimeBinding;
import com.example.cinemamovietheater.models.CinemaSlot;
import java.util.List;

public class ShowtimesAdapter extends RecyclerView.Adapter<ShowtimesAdapter.ShowtimeViewHolder> {

    private List<CinemaSlot> slots;

    public ShowtimesAdapter(List<CinemaSlot> slots) {
        this.slots = slots;
    }

    @NonNull
    @Override
    public ShowtimeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemShowtimeBinding binding = ItemShowtimeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ShowtimeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ShowtimeViewHolder holder, int position) {
        CinemaSlot slot = slots.get(position);
        holder.binding.tvCinemaName.setText(slot.getCinemaName());
        holder.binding.tvDate.setText(slot.getDate());
        holder.binding.tvTime.setText(slot.getStartTime() + " to " + slot.getEndTime());
        holder.binding.tvPrice.setText("Price: ₪" + slot.getPrice());
    }

    @Override
    public int getItemCount() {
        return slots.size();
    }

    public static class ShowtimeViewHolder extends RecyclerView.ViewHolder {
        ItemShowtimeBinding binding;

        public ShowtimeViewHolder(@NonNull ItemShowtimeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}