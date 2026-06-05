package com.example.cinemamovietheater.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.cinemamovietheater.activities.LoginActivity;
import com.example.cinemamovietheater.activities.MyBookingsActivity;
import com.example.cinemamovietheater.activities.TicketBookingActivity;
import com.example.cinemamovietheater.databinding.FragmentHomeBinding;
import com.google.firebase.auth.FirebaseAuth;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        SharedPreferences prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        String name = prefs.getString("name", "User");
        binding.tvUser.setText(name + "!");

        binding.cvTicketBooking.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), TicketBookingActivity.class));
        });

        binding.cvMyBookings.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), MyBookingsActivity.class));
        });

        binding.ivLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();
            startActivity(new Intent(getContext(), LoginActivity.class));
            requireActivity().finish();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}