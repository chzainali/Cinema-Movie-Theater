package com.example.cinemamovietheater.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cinemamovietheater.R;
import com.example.cinemamovietheater.adapters.CinemaLocationsAdapter;
import com.example.cinemamovietheater.databinding.FragmentLocationBinding;
import com.example.cinemamovietheater.models.CinemaLocation;

import java.util.ArrayList;
import java.util.List;

public class LocationFragment extends Fragment {

    private FragmentLocationBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLocationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        List<CinemaLocation> locationList = new ArrayList<>();
        locationList.add(new CinemaLocation("Cinema City Kfar Saba Complex", R.drawable.kfar));
        locationList.add(new CinemaLocation("Cinema City Netanya Complex", R.drawable.netanya));
        locationList.add(new CinemaLocation("Cinema City Hadera Complex", R.drawable.hadera));
        locationList.add(new CinemaLocation("Cinema City Be’er Sheva Complex", R.drawable.beer));
        locationList.add(new CinemaLocation("Cinema City Ashdod Complex", R.drawable.ashdod));
        locationList.add(new CinemaLocation("Cinema City Glilot Complex", R.drawable.glilot));
        locationList.add(new CinemaLocation("Cinema City Rishon LeZion Complex", R.drawable.rishon));
        locationList.add(new CinemaLocation("Cinema City Jerusalem Complex", R.drawable.jerusalem));

        CinemaLocationsAdapter adapter = new CinemaLocationsAdapter(locationList, new CinemaLocationsAdapter.OnCinemaClickListener() {
            @Override
            public void onCinemaClick(CinemaLocation location) {
                openMap(location.getName());
            }
        });

        binding.rvCinemas.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvCinemas.setAdapter(adapter);
    }

    private void openMap(String cinemaName) {
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(cinemaName));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getActivity().getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            // Fallback if Google Maps is not installed
            startActivity(new Intent(Intent.ACTION_VIEW, gmmIntentUri));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}