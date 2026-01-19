package com.example.driverdiscovery;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.Driver;
import com.example.driverdiscovery.FirebaseHelper;

public class DriverProfileActivity extends AppCompatActivity {
    private ImageView ivAadhaar, ivLicense;
    private EditText etName, etPhone, etHourlyRate;
    private TextView tvEmail;
    private Button btnSave, btnBack;
    private ProgressBar progressBar;

    private Driver currentDriver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_profile);

        initViews();
        setupClickListeners();
        loadDriverProfile();
    }

    private void initViews() {
        ivAadhaar = findViewById(R.id.ivAadhaar);
        ivLicense = findViewById(R.id.ivLicense);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etHourlyRate = findViewById(R.id.etHourlyRate);
        tvEmail = findViewById(R.id.tvEmail);
        btnSave = findViewById(R.id.btnSave);
        btnBack = findViewById(R.id.btnBack);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveProfile());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadDriverProfile() {
        String driverId = FirebaseHelper.getCurrentUserId();
        if (driverId == null) {
            finish();
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);

        FirebaseHelper.getDriver(driverId, new FirebaseHelper.OnDataLoadListener<Driver>() {
            @Override
            public void onSuccess(Driver driver) {
                currentDriver = driver;
                progressBar.setVisibility(ProgressBar.GONE);
                populateFields(driver);
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(DriverProfileActivity.this, "Error loading profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateFields(Driver driver) {
        etName.setText(driver.getName());
        etPhone.setText(driver.getPhoneNumber());
        tvEmail.setText(driver.getEmail());
        etHourlyRate.setText(String.valueOf(driver.getHourlyRate()));

        // Load images using Glide
        if (!TextUtils.isEmpty(driver.getAadhaarUrl())) {
            Glide.with(this)
                    .load(driver.getAadhaarUrl())
                    .placeholder(R.drawable.ic_placeholder)
                    .into(ivAadhaar);
        }

        if (!TextUtils.isEmpty(driver.getLicenseUrl())) {
            Glide.with(this)
                    .load(driver.getLicenseUrl())
                    .placeholder(R.drawable.ic_placeholder)
                    .into(ivLicense);
        }
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String hourlyRateStr = etHourlyRate.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(phone) || phone.length() != 10) {
            etPhone.setError("Valid 10-digit phone number is required");
            return;
        }

        if (TextUtils.isEmpty(hourlyRateStr)) {
            etHourlyRate.setError("Hourly rate is required");
            return;
        }

        double hourlyRate;
        try {
            hourlyRate = Double.parseDouble(hourlyRateStr);
            if (hourlyRate <= 0) {
                etHourlyRate.setError("Hourly rate must be greater than 0");
                return;
            }
        } catch (NumberFormatException e) {
            etHourlyRate.setError("Invalid hourly rate");
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnSave.setEnabled(false);

        FirebaseHelper.updateDriverProfile(currentDriver.getDriverId(), name, phone, hourlyRate,
                new FirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnSave.setEnabled(true);
                        Toast.makeText(DriverProfileActivity.this, "Profile updated successfully", Toast.LENGTH_SHORT).show();

                        // Update local driver object
                        currentDriver.setName(name);
                        currentDriver.setPhoneNumber(phone);
                        currentDriver.setHourlyRate(hourlyRate);
                    }

                    @Override
                    public void onError(String error) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnSave.setEnabled(true);
                        Toast.makeText(DriverProfileActivity.this, "Error updating profile: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
