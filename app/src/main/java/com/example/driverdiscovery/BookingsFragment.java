package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.ListenerRegistration;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.UserBookingsAdapter;
import com.example.driverdiscovery.BookingRequest;
import com.example.driverdiscovery.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class BookingsFragment extends Fragment {
    private RecyclerView rvBookings;
    private UserBookingsAdapter bookingsAdapter;
    private List<BookingRequest> bookingsList;
    private ListenerRegistration bookingsListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookings, container, false);

        initViews(view);
        setupRecyclerView();
        loadBookings();

        return view;
    }

    private void initViews(View view) {
        rvBookings = view.findViewById(R.id.rvBookings);
        bookingsList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        bookingsAdapter = new UserBookingsAdapter(getContext(), bookingsList,
                new UserBookingsAdapter.OnBookingActionListener() {
                    @Override
                    public void onRateDriver(BookingRequest request) {
                        showRatingDialog(request);
                    }

                    @Override
                    public void onViewBookingDetails(BookingRequest request) {
                        Toast.makeText(getContext(), "Booking ID: " + request.getRequestId(), Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onTrackDriver(BookingRequest request) {
                        // This opens TrackDriverActivity - already implemented correctly
                        if (getContext() != null) {
                            Intent intent = new Intent(getContext(), TrackDriverActivity.class);
                            intent.putExtra("driverId", request.getDriverId());
                            startActivity(intent);
                        }
                    }
                });

        rvBookings.setLayoutManager(new LinearLayoutManager(getContext()));
        rvBookings.setAdapter(bookingsAdapter);
    }


    private void loadBookings() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) return;

        bookingsListener = FirebaseHelper.listenToUserBookings(userId,
                new FirebaseHelper.OnListLoadListener<BookingRequest>() {
                    @Override
                    public void onSuccess(List<BookingRequest> bookings) {
                        bookingsList.clear();
                        bookingsList.addAll(bookings);
                        bookingsAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onError(String error) {
                        // Hide Firestore index errors (because index already created)
                        if (error != null && error.contains("FAILED_PRECONDITION")) {
                            return; // ignore silently
                        }

                        // Show other real errors
                        Toast.makeText(getContext(), "Error loading bookings: " + error, Toast.LENGTH_SHORT).show();
                    }

                });
    }

    private void showRatingDialog(BookingRequest request) {
        // Create a simple rating dialog
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_rating, null);

        android.widget.RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);
        android.widget.EditText etComment = dialogView.findViewById(R.id.etComment);

        builder.setView(dialogView)
                .setTitle("Rate Driver")
                .setPositiveButton("Submit", (dialog, which) -> {
                    float rating = ratingBar.getRating();
                    String comment = etComment.getText().toString().trim();

                    if (rating > 0) {
                        submitRating(request, rating, comment);
                    } else {
                        Toast.makeText(getContext(), "Please select a rating", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void submitRating(BookingRequest request, float rating, String comment) {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) return;

        com.example.driverdiscovery.Rating ratingObj =
                new com.example.driverdiscovery.Rating(
                        userId,
                        request.getDriverId(),
                        request.getRequestId(),
                        rating,
                        comment
                );

        FirebaseHelper.saveRating(ratingObj, new FirebaseHelper.OnDataLoadListener<Void>() {
            @Override
            public void onSuccess(Void data) {
                Toast.makeText(getContext(), "Rating submitted successfully", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String error) {
                Toast.makeText(getContext(), "Error submitting rating: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (bookingsListener != null) {
            bookingsListener.remove();
        }
    }
}
