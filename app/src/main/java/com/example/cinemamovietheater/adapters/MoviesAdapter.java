package com.example.cinemamovietheater.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.cinemamovietheater.R;
import com.example.cinemamovietheater.databinding.ItemMovieAdminBinding;
import com.example.cinemamovietheater.models.CinemaSlot;
import com.example.cinemamovietheater.models.Movie;

import java.util.List;

public class MoviesAdapter extends RecyclerView.Adapter<MoviesAdapter.MovieViewHolder> {

    private List<Movie> movieList;

    public MoviesAdapter(List<Movie> movieList) {
        this.movieList = movieList;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMovieAdminBinding binding = ItemMovieAdminBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new MovieViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        holder.binding.tvTitle.setText(movie.getTitle());
        holder.binding.tvType.setText(movie.getType());
        holder.binding.tvRating.setText("Rating: " + movie.getRating());

        // Display summary of first slot or total slots
        if (movie.getCinemaSlots() != null && !movie.getCinemaSlots().isEmpty()) {
            CinemaSlot firstSlot = movie.getCinemaSlots().get(0);
            String summary = firstSlot.getDate() + " (" + movie.getCinemaSlots().size() + " cinemas)";
            holder.binding.tvDateTime.setText(summary);
        } else {
            holder.binding.tvDateTime.setText("No schedule");
        }

        if (movie.getImageUrl() != null && !movie.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(movie.getImageUrl())
                    .placeholder(R.drawable.ic_no_image)
                    .into(holder.binding.ivMovie);
        } else {
            holder.binding.ivMovie.setImageResource(R.drawable.ic_no_image);
        }
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ItemMovieAdminBinding binding;

        public MovieViewHolder(@NonNull ItemMovieAdminBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}