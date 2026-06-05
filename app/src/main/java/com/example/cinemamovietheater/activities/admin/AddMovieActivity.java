package com.example.cinemamovietheater.activities.admin;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cinemamovietheater.databinding.ActivityAddMovieBinding;
import com.example.cinemamovietheater.databinding.ItemCinemaSlotInputBinding;
import com.example.cinemamovietheater.models.CinemaSlot;
import com.example.cinemamovietheater.models.Movie;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddMovieActivity extends AppCompatActivity {

    private ActivityAddMovieBinding binding;
    private Uri imageUri;
    private ProgressDialog progressDialog;
    private FirebaseFirestore db;
    private FirebaseStorage storage;

    private static final int PICK_IMAGE_REQUEST = 1;
    private List<CinemaSlotInputHolder> slotHolders = new ArrayList<>();
    
    private String[] cinemaNames = {
            "Cinema City Kfar Saba Complex",
            "Cinema City Netanya Complex",
            "Cinema City Hadera Complex",
            "Cinema City Be’er Sheva Complex",
            "Cinema City Ashdod Complex",
            "Cinema City Glilot Complex",
            "Cinema City Rishon LeZion Complex",
            "Cinema City Jerusalem Complex"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddMovieBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);

        binding.ivBack.setOnClickListener(v -> finish());
        binding.cvSelectImage.setOnClickListener(v -> openGallery());
        binding.btnAddMovie.setOnClickListener(v -> validateAndAddMovie());

        setupCinemaSlots();
    }

    private void setupCinemaSlots() {
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String name : cinemaNames) {
            ItemCinemaSlotInputBinding slotBinding = ItemCinemaSlotInputBinding.inflate(inflater, binding.containerCinemaSlots, true);
            CinemaSlotInputHolder holder = new CinemaSlotInputHolder(slotBinding, name);
            slotHolders.add(holder);
        }
    }

    private class CinemaSlotInputHolder {
        ItemCinemaSlotInputBinding b;
        String name;
        String selectedDate = "";
        String startTime = "";
        String endTime = "";

        CinemaSlotInputHolder(ItemCinemaSlotInputBinding b, String name) {
            this.b = b;
            this.name = name;
            b.tvCinemaName.setText(name);

            b.btnPickDate.setOnClickListener(v -> showDatePicker(b.tvDate, date -> selectedDate = date));
            b.btnPickStart.setOnClickListener(v -> showTimePicker(b.tvTimeRange, true));
            b.btnPickEnd.setOnClickListener(v -> showTimePicker(b.tvTimeRange, false));
        }

        private void showDatePicker(TextView tv, DateCallback callback) {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(AddMovieActivity.this, (view, year, month, dayOfMonth) -> {
                String date = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, (month + 1), year);
                tv.setText(date);
                callback.onDatePicked(date);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
            dialog.show();
        }

        private void showTimePicker(TextView tv, boolean isStart) {
            Calendar calendar = Calendar.getInstance();
            TimePickerDialog dialog = new TimePickerDialog(AddMovieActivity.this, (view, hourOfDay, minute) -> {
                String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                if (isStart) {
                    startTime = time;
                } else {
                    endTime = time;
                }
                updateTimeRangeDisplay(tv);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false);
            dialog.show();
        }

        private void updateTimeRangeDisplay(TextView tv) {
            String display = (startTime.isEmpty() ? "Start" : startTime) + " to " + (endTime.isEmpty() ? "End" : endTime);
            tv.setText(display);
        }

        boolean hasAnyData() {
            return !selectedDate.isEmpty() || !startTime.isEmpty() || !endTime.isEmpty() || !b.etPrice.getText().toString().isEmpty();
        }

        boolean isComplete() {
            return !selectedDate.isEmpty() && !startTime.isEmpty() && !endTime.isEmpty() && !b.etPrice.getText().toString().isEmpty();
        }

        CinemaSlot getSlot() {
            double price = Double.parseDouble(b.etPrice.getText().toString());
            return new CinemaSlot(name, selectedDate, startTime, endTime, price);
        }
    }

    interface DateCallback {
        void onDatePicked(String date);
    }

    private void openGallery() {
        Intent intent = new Intent();
        intent.setType("image/*");
        intent.setAction(Intent.ACTION_GET_CONTENT);
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            binding.ivMovie.setImageURI(imageUri);
        }
    }

    private void validateAndAddMovie() {
        String title = binding.etTitle.getText().toString().trim();
        String type = binding.etType.getText().toString().trim();
        String teaserLink = binding.etTeaserLink.getText().toString().trim();
        String rating = binding.etRating.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            binding.etTitle.setError("Title required");
            return;
        }
        if (TextUtils.isEmpty(type)) {
            binding.etType.setError("Type required");
            return;
        }
        if (TextUtils.isEmpty(teaserLink)) {
            binding.etTeaserLink.setError("Teaser link required");
            return;
        }
        if (TextUtils.isEmpty(rating)) {
            binding.etRating.setError("Rating required");
            return;
        }

        List<CinemaSlot> selectedSlots = new ArrayList<>();
        for (CinemaSlotInputHolder holder : slotHolders) {
            if (holder.hasAnyData()) {
                if (!holder.isComplete()) {
                    Toast.makeText(this, "Please complete the schedule for " + holder.name, Toast.LENGTH_SHORT).show();
                    return;
                }
                
                if (!isTimeOrderValid(holder.startTime, holder.endTime)) {
                    Toast.makeText(this, "End time must be after start time for " + holder.name, Toast.LENGTH_SHORT).show();
                    return;
                }
                
                selectedSlots.add(holder.getSlot());
            }
        }

        if (selectedSlots.isEmpty()) {
            Toast.makeText(this, "Please select at least one cinema slot", Toast.LENGTH_SHORT).show();
            return;
        }

        checkConflictsAndSave(title, type, teaserLink, rating, selectedSlots);
    }

    private boolean isTimeOrderValid(String start, String end) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        try {
            Date startTime = sdf.parse(start);
            Date endTime = sdf.parse(end);
            return endTime.after(startTime);
        } catch (ParseException e) {
            return false;
        }
    }

    private void checkConflictsAndSave(String title, String type, String teaserLink, String rating, List<CinemaSlot> slots) {
        progressDialog.setMessage("Checking for conflicts...");
        progressDialog.show();

        db.collection("Movies").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                List<Movie> existingMovies = new ArrayList<>();
                for (QueryDocumentSnapshot doc : task.getResult()) {
                    existingMovies.add(doc.toObject(Movie.class));
                }

                String conflictMessage = findConflict(slots, existingMovies);
                if (conflictMessage != null) {
                    progressDialog.dismiss();
                    Toast.makeText(this, conflictMessage, Toast.LENGTH_LONG).show();
                } else {
                    if (imageUri != null) {
                        uploadImage(title, type, teaserLink, rating, slots);
                    } else {
                        saveMovieData(title, type, teaserLink, rating, "", slots);
                    }
                }
            } else {
                progressDialog.dismiss();
                Toast.makeText(this, "Error checking conflicts", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String findConflict(List<CinemaSlot> proposedSlots, List<Movie> existingMovies) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        
        for (CinemaSlot proposed : proposedSlots) {
            try {
                long pStart = sdf.parse(proposed.getStartTime()).getTime();
                long pEnd = sdf.parse(proposed.getEndTime()).getTime();

                for (Movie existing : existingMovies) {
                    if (existing.getCinemaSlots() == null) continue;
                    
                    for (CinemaSlot exSlot : existing.getCinemaSlots()) {
                        if (exSlot.getCinemaName().equals(proposed.getCinemaName()) && 
                            exSlot.getDate().equals(proposed.getDate())) {
                            
                            long exStart = sdf.parse(exSlot.getStartTime()).getTime();
                            long exEnd = sdf.parse(exSlot.getEndTime()).getTime();

                            if (pStart < exEnd && pEnd > exStart) {
                                return "Conflict in " + proposed.getCinemaName() + " on " + proposed.getDate() + 
                                       ". Another movie is scheduled from " + exSlot.getStartTime() + " to " + exSlot.getEndTime();
                            }
                        }
                    }
                }
            } catch (ParseException ignored) {}
        }
        return null;
    }

    private void uploadImage(String title, String type, String teaserLink, String rating, List<CinemaSlot> slots) {
        progressDialog.setMessage("Uploading image...");
        StorageReference ref = storage.getReference().child("MovieImages/" + System.currentTimeMillis() + ".jpg");
        ref.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl().addOnSuccessListener(uri -> {
                    saveMovieData(title, type, teaserLink, rating, uri.toString(), slots);
                }))
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Image upload failed", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveMovieData(String title, String type, String teaserLink, String rating, String imageUrl, List<CinemaSlot> slots) {
        progressDialog.setMessage("Saving movie data...");
        String id = db.collection("Movies").document().getId();

        Movie movie = new Movie(id, title, type, teaserLink, rating, imageUrl, System.currentTimeMillis(), slots);

        db.collection("Movies").document(id).set(movie)
                .addOnSuccessListener(aVoid -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Movie added successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressDialog.dismiss();
                    Toast.makeText(this, "Failed to save movie", Toast.LENGTH_SHORT).show();
                });
    }
}