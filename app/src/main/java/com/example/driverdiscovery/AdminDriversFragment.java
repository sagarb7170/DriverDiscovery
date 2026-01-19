package com.example.driverdiscovery;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.ListenerRegistration;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.AdminDriversAdapter;
import com.example.driverdiscovery.Driver;
import com.example.driverdiscovery.AdminFirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class AdminDriversFragment extends Fragment {
    private RecyclerView rvDrivers;
    private TextView tvNoDrivers;
    private AdminDriversAdapter driversAdapter;
    private List<Driver> driversList;
    private ListenerRegistration driversListener;
    private boolean showPendingOnly = true; // Default to show pending drivers

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_drivers, container, false);

        initViews(view);
        setupRecyclerView();
        loadDrivers();

        return view;
    }

    private void initViews(View view) {
        rvDrivers = view.findViewById(R.id.rvDrivers);
        tvNoDrivers = view.findViewById(R.id.tvNoDrivers);
        driversList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        driversAdapter = new AdminDriversAdapter(getContext(), driversList,
                new AdminDriversAdapter.OnDriverActionListener() {
                    @Override
                    public void onApproveDriver(Driver driver) {
                        approveDriver(driver);
                    }

                    @Override
                    public void onRejectDriver(Driver driver) {
                        rejectDriver(driver);
                    }

                    @Override
                    public void onViewDriverDetails(Driver driver) {
                        showDriverDetailsDialog(driver);
                    }
                });

        rvDrivers.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDrivers.setAdapter(driversAdapter);
    }

    private void loadDrivers() {
        tvNoDrivers.setText("Loading drivers...");

        if (showPendingOnly) {
            // Load only pending drivers for verification
            driversListener = AdminFirebaseHelper.getPendingDrivers(new AdminFirebaseHelper.OnListLoadListener<Driver>() {
                @Override
                public void onSuccess(List<Driver> drivers) {
                    updateDriversList(drivers, "No pending drivers for verification");
                }

                @Override
                public void onError(String error) {
                    tvNoDrivers.setText("Error loading drivers: " + error);
                    Toast.makeText(getContext(), "Error loading drivers: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // Load all drivers
            driversListener = AdminFirebaseHelper.getAllDrivers(new AdminFirebaseHelper.OnListLoadListener<Driver>() {
                @Override
                public void onSuccess(List<Driver> drivers) {
                    updateDriversList(drivers, "No drivers found");
                }

                @Override
                public void onError(String error) {
                    tvNoDrivers.setText("Error loading drivers: " + error);
                    Toast.makeText(getContext(), "Error loading drivers: " + error, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void updateDriversList(List<Driver> drivers, String emptyMessage) {
        driversList.clear();
        driversList.addAll(drivers);
        driversAdapter.notifyDataSetChanged();

        if (drivers.isEmpty()) {
            rvDrivers.setVisibility(View.GONE);
            tvNoDrivers.setVisibility(View.VISIBLE);
            tvNoDrivers.setText(emptyMessage);
        } else {
            rvDrivers.setVisibility(View.VISIBLE);
            tvNoDrivers.setVisibility(View.GONE);
        }
    }

    private void approveDriver(Driver driver) {
        AdminFirebaseHelper.updateDriverVerification(driver.getDriverId(), "APPROVED",
                new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        Toast.makeText(getContext(), "Driver " + driver.getName() + " approved!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(getContext(), "Error approving driver: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void rejectDriver(Driver driver) {
        AdminFirebaseHelper.updateDriverVerification(driver.getDriverId(), "REJECTED",
                new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        Toast.makeText(getContext(), "Driver " + driver.getName() + " rejected!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(getContext(), "Error rejecting driver: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showDriverDetailsDialog(Driver driver) {
        // Create driver details dialog
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(getContext());
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_driver_details, null);

        TextView tvDriverName = dialogView.findViewById(R.id.tvDriverName);
        TextView tvDriverEmail = dialogView.findViewById(R.id.tvDriverEmail);
        TextView tvDriverPhone = dialogView.findViewById(R.id.tvDriverPhone);
        TextView tvDriverRate = dialogView.findViewById(R.id.tvDriverRate);
        TextView tvVerificationStatus = dialogView.findViewById(R.id.tvVerificationStatus);
        android.widget.ImageView ivAadhaar = dialogView.findViewById(R.id.ivAadhaar);
        android.widget.ImageView ivLicense = dialogView.findViewById(R.id.ivLicense);

        tvDriverName.setText("Name: " + driver.getName());
        tvDriverEmail.setText("Email: " + driver.getEmail());
        tvDriverPhone.setText("Phone: " + driver.getPhoneNumber());
        tvDriverRate.setText("Hourly Rate: ₹" + driver.getHourlyRate());
        tvVerificationStatus.setText("Status: " + driver.getVerificationStatus());

        // Load images using Glide (you need to add Glide dependency)
        if (driver.getAadhaarUrl() != null && !driver.getAadhaarUrl().isEmpty()) {
            com.bumptech.glide.Glide.with(getContext())
                    .load(driver.getAadhaarUrl())
                    .placeholder(R.drawable.ic_placeholder)
                    .into(ivAadhaar);
        }

        if (driver.getLicenseUrl() != null && !driver.getLicenseUrl().isEmpty()) {
            com.bumptech.glide.Glide.with(getContext())
                    .load(driver.getLicenseUrl())
                    .placeholder(R.drawable.ic_placeholder)
                    .into(ivLicense);
        }

        builder.setView(dialogView)
                .setTitle("Driver Details")
                .setPositiveButton("Close", null);

        if ("PENDING".equals(driver.getVerificationStatus())) {
            builder.setNegativeButton("Approve", (dialog, which) -> approveDriver(driver))
                    .setNeutralButton("Reject", (dialog, which) -> rejectDriver(driver));
        }

        builder.show();
    }

    public void toggleShowAll() {
        showPendingOnly = !showPendingOnly;
        if (driversListener != null) {
            driversListener.remove();
        }
        loadDrivers();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (driversListener != null) {
            driversListener.remove();
        }
    }
}