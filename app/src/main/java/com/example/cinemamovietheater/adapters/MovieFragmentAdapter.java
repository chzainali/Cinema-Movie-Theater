package com.example.cinemamovietheater.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinemamovietheater.R;
import com.example.cinemamovietheater.databinding.ItemMovieFragmentBinding;
import com.example.cinemamovietheater.models.Movie;
import java.util.List;

public class MovieFragmentAdapter extends RecyclerView.Adapter<MovieFragmentAdapter.MovieViewHolder> {

    private List<Movie> movieList;
    private OnMovieClickListener listener;

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    public MovieFragmentAdapter(List<Movie> movieList, OnMovieClickListener listener) {
        this.movieList = movieList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMovieFragmentBinding binding = ItemMovieFragmentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new MovieViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        holder.binding.tvTitle.setText(movie.getTitle());

        if (movie.getImageUrl() != null && !movie.getImageUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(movie.getImageUrl())
                    .placeholder(R.drawable.ic_no_image)
                    .into(holder.binding.ivMovie);
        } else {
            holder.binding.ivMovie.setImageResource(R.drawable.ic_no_image);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMovieClick(movie);
            }
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ItemMovieFragmentBinding binding;

        public MovieViewHolder(@NonNull ItemMovieFragmentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}