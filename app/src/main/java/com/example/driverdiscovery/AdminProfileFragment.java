package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.AdminLoginActivity;
import com.example.driverdiscovery.Admin;
import com.example.driverdiscovery.AdminFirebaseHelper;

public class AdminProfileFragment extends Fragment {
    private TextView tvAdminEmail, tvLastLogin, tvTotalUsers, tvTotalDrivers;
    private Button btnLogout, btnRefreshStats;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_profile, container, false);

        initViews(view);
        setupClickListeners();
        loadAdminProfile();
        loadStats();

        return view;
    }

    private void initViews(View view) {
        tvAdminEmail = view.findViewById(R.id.tvAdminEmail);
        tvLastLogin = view.findViewById(R.id.tvLastLogin);
        tvTotalUsers = view.findViewById(R.id.tvTotalUsers);
        tvTotalDrivers = view.findViewById(R.id.tvTotalDrivers);
        btnLogout = view.findViewById(R.id.btnLogout);
        btnRefreshStats = view.findViewById(R.id.btnRefreshStats);
        progressBar = view.findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnLogout.setOnClickListener(v -> logout());
        btnRefreshStats.setOnClickListener(v -> loadStats());
    }

    private void loadAdminProfile() {
        String adminId = AdminFirebaseHelper.getCurrentAdminId();
        if (adminId == null) return;

        AdminFirebaseHelper.getAdmin(adminId, new AdminFirebaseHelper.OnDataLoadListener<Admin>() {
            @Override
            public void onSuccess(Admin admin) {
                tvAdminEmail.setText("Email: " + admin.getEmail());

                if (admin.getLastLoginTime() > 0) {
                    java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault());
                    tvLastLogin.setText("Last Login: " + sdf.format(new java.util.Date(admin.getLastLoginTime())));
                } else {
                    tvLastLogin.setText("Last Login: Just now");
                }
            }

            @Override
            public void onError(String error) {
                // If admin profile not found, create basic info
                String email = AdminFirebaseHelper.getCurrentAdminId() != null ? "admin@example.com" : "Unknown";
                tvAdminEmail.setText("Email: " + email);
                tvLastLogin.setText("Last Login: Just now");
            }
        });
    }

    private void loadStats() {
        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnRefreshStats.setEnabled(false);

        // Load user count
        AdminFirebaseHelper.getAllUsers(new AdminFirebaseHelper.OnListLoadListener<com.example.driverdiscovery.User>() {
            @Override
            public void onSuccess(java.util.List<com.example.driverdiscovery.User> users) {
                tvTotalUsers.setText("Total Users: " + users.size());

                // Load driver count
                AdminFirebaseHelper.getAllDrivers(new AdminFirebaseHelper.OnListLoadListener<com.example.driverdiscovery.Driver>() {
                    @Override
                    public void onSuccess(java.util.List<com.example.driverdiscovery.Driver> drivers) {
                        tvTotalDrivers.setText("Total Drivers: " + drivers.size());
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnRefreshStats.setEnabled(true);
                    }

                    @Override
                    public void onError(String error) {
                        tvTotalDrivers.setText("Total Drivers: Error loading");
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnRefreshStats.setEnabled(true);
                    }
                });
            }

            @Override
            public void onError(String error) {
                tvTotalUsers.setText("Total Users: Error loading");
                progressBar.setVisibility(ProgressBar.GONE);
                btnRefreshStats.setEnabled(true);
            }
        });
    }

    private void logout() {
        new androidx.appcompat.app.AlertDialog.Builder(getContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    AdminFirebaseHelper.signOut();

                    Intent intent = new Intent(getContext(), MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    getActivity().finish();
                })
                .setNegativeButton("No", null)
                .show();
    }
}