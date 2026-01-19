package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DriverVerificationRejectedActivity extends AppCompatActivity {
    private TextView tvMessage, tvDriverName, tvRejectionReason;
    private Button btnReapply, btnLogout, btnContactSupport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_verification_rejected);

        initViews();
        loadDriverInfo();
        setupClickListeners();
    }

    private void initViews() {
        tvMessage = findViewById(R.id.tvMessage);
        tvDriverName = findViewById(R.id.tvDriverName);
        tvRejectionReason = findViewById(R.id.tvRejectionReason);
        btnReapply = findViewById(R.id.btnReapply);
        btnLogout = findViewById(R.id.btnLogout);
        btnContactSupport = findViewById(R.id.btnContactSupport);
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
        btnReapply.setOnClickListener(v -> {
            // Go back to signup to update information
            Intent intent = new Intent(this, DriverSignupActivity.class);
            intent.putExtra("isReapplication", true);
            startActivity(intent);
            finish();
        });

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
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Driver Verification Appeal");
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Hello, I would like to appeal my driver verification rejection.");

            try {
                startActivity(Intent.createChooser(emailIntent, "Send email..."));
            } catch (android.content.ActivityNotFoundException ex) {
                Toast.makeText(this, "Please contact support: support@driverdiscovery.com", Toast.LENGTH_LONG).show();
            }
        });
    }
}