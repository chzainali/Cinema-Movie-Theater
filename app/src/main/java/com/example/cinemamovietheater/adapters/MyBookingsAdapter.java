package com.example.cinemamovietheater.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinemamovietheater.R;
import com.example.cinemamovietheater.databinding.ItemBookingBinding;
import com.example.cinemamovietheater.models.Booking;
import java.util.List;

public class MyBookingsAdapter extends RecyclerView.Adapter<MyBookingsAdapter.BookingViewHolder> {

    private List<Booking> bookingList;

    public MyBookingsAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookingBinding binding = ItemBookingBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new BookingViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        holder.binding.tvMovieTitle.setText(booking.getMovieTitle());
        holder.binding.tvCinemaInfo.setText(booking.getCinemaName());
        holder.binding.tvDateTime.setText(booking.getDate() + " | " + booking.getTime());
        holder.binding.tvSeats.setText("Seats: " + booking.getSeats().toString().replace("[", "").replace("]", "") + " | Total: ₪" + booking.getTotalPrice());

        if (booking.getMovieImageUrl() != null && !booking.getMovieImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(booking.getMovieImageUrl())
                    .placeholder(R.drawable.ic_no_image)
                    .into(holder.binding.ivMovie);
        } else {
            holder.binding.ivMovie.setImageResource(R.drawable.ic_no_image);
        }
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {
        ItemBookingBinding binding;

        public BookingViewHolder(@NonNull ItemBookingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}