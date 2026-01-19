package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DriverVerificationPendingActivity extends AppCompatActivity {
    private TextView tvMessage, tvDriverName;
    private Button btnRefresh, btnLogout, btnContactSupport;
    private Handler refreshHandler;
    private Runnable refreshRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_verification_pending);

        initViews();
        loadDriverInfo();
        setupClickListeners();
        startAutoRefresh();
    }

    private void initViews() {
        tvMessage = findViewById(R.id.tvMessage);
        tvDriverName = findViewById(R.id.tvDriverName);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnLogout = findViewById(R.id.btnLogout);
        btnContactSupport = findViewById(R.id.btnContactSupport);

        refreshHandler = new Handler();
    }

    private void loadDriverInfo() {
        String driverId = FirebaseHelper.getCurrentUserId();
        if (driverId == null) return;

        FirebaseHelper.getDriverInfo(driverId, new FirebaseHelper.OnDataLoadListener<Driver>() {
            @Override
            public void onSuccess(Driver driver) {
                if (driver != null && driver.getName() != null) {
                    tvDriverName.setText("Hello, " + driver.getName());
                }
            }

            @Override
            public void onError(String error) {
                // Handle error silently
            }
        });
    }

    private void setupClickListeners() {
        btnRefresh.setOnClickListener(v -> checkVerificationStatus());

        btnLogout.setOnClickListener(v -> {
            FirebaseHelper.signOut();
            Intent intent = new Intent(this, DriverMainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        btnContactSupport.setOnClickListener(v -> {
            // Open email app or show support contact info
            Intent emailIntent = new Intent(Intent.ACTION_SEND);
            emailIntent.setType("text/plain");
            emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"support@driverdiscovery.com"});
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Driver Verification Support");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Hello, I need help with my driver verification process.");

            try {
                startActivity(Intent.createChooser(emailIntent, "Send email..."));
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(this, "Please contact support: support@driverdiscovery.com", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void checkVerificationStatus() {
        String driverId = FirebaseHelper.getCurrentUserId();
        if (driverId == null) return;

        btnRefresh.setEnabled(false);
        btnRefresh.setText("Checking...");

        FirebaseHelper.getDriverVerificationStatus(driverId, new FirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String verificationStatus) {
                btnRefresh.setEnabled(true);
                btnRefresh.setText("Refresh Status");

                switch (verificationStatus) {
                    case "APPROVED":
                        Toast.makeText(DriverVerificationPendingActivity.this,
                                "Congratulations! You have been approved!", Toast.LENGTH_LONG).show();

                        Intent dashboardIntent = new Intent(DriverVerificationPendingActivity.this, DriverDashboardActivity.class);
                        dashboardIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(dashboardIntent);
                        finish();
                        break;

                    case "REJECTED":
                        Toast.makeText(DriverVerificationPendingActivity.this,
                                "Your application was not approved. Please contact support.", Toast.LENGTH_LONG).show();

                        Intent rejectedIntent = new Intent(DriverVerificationPendingActivity.this, DriverVerificationRejectedActivity.class);
                        rejectedIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(rejectedIntent);
                        finish();
                        break;

                    case "PENDING":
                        Toast.makeText(DriverVerificationPendingActivity.this,
                                "Still pending verification", Toast.LENGTH_SHORT).show();
                        break;

                    default:
                        Toast.makeText(DriverVerificationPendingActivity.this,
                                "Unknown status. Please contact support.", Toast.LENGTH_SHORT).show();
                        break;
                }
            }

            @Override
            public void onError(String error) {
                btnRefresh.setEnabled(true);
                btnRefresh.setText("Refresh Status");
                Toast.makeText(DriverVerificationPendingActivity.this,
                        "Error checking status: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startAutoRefresh() {
        refreshRunnable = new Runnable() {
            @Override
            public void run() {
                checkVerificationStatus();
                // Check again in 30 seconds
                refreshHandler.postDelayed(this, 30000);
            }
        };

        // Start auto-refresh after 30 seconds
        refreshHandler.postDelayed(refreshRunnable, 30000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (refreshHandler != null && refreshRunnable != null) {
            refreshHandler.removeCallbacks(refreshRunnable);
        }
    }
}