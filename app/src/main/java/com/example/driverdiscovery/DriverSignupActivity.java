package com.example.driverdiscovery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.Driver;
import com.example.driverdiscovery.CloudinaryHelper;
import com.example.driverdiscovery.FirebaseHelper;

public class DriverSignupActivity extends AppCompatActivity {
    private static final int AADHAAR_IMAGE_REQUEST = 1;
    private static final int LICENSE_IMAGE_REQUEST = 2;
    private static final int STORAGE_PERMISSION_CODE = 100;

    private EditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button btnSelectAadhaar, btnSelectLicense, btnSignup;
    private ImageView ivAadhaar, ivLicense;
    private ProgressBar progressBar;

    private Uri aadhaarImageUri, licenseImageUri;
    private String aadhaarUrl, licenseUrl;
    private boolean isAadhaarUploaded = false, isLicenseUploaded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_signup);

        initViews();
        setupClickListeners();
        checkStoragePermission();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSelectAadhaar = findViewById(R.id.btnSelectAadhaar);
        btnSelectLicense = findViewById(R.id.btnSelectLicense);
        btnSignup = findViewById(R.id.btnSignup);
        ivAadhaar = findViewById(R.id.ivAadhaar);
        ivLicense = findViewById(R.id.ivLicense);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnSelectAadhaar.setOnClickListener(v -> selectImage(AADHAAR_IMAGE_REQUEST));
        btnSelectLicense.setOnClickListener(v -> selectImage(LICENSE_IMAGE_REQUEST));
        btnSignup.setOnClickListener(v -> validateAndSignup());
    }

    private void checkStoragePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    STORAGE_PERMISSION_CODE);
        }
    }

    private void selectImage(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri selectedImage = data.getData();

            if (requestCode == AADHAAR_IMAGE_REQUEST) {
                aadhaarImageUri = selectedImage;
                ivAadhaar.setImageURI(selectedImage);
                ivAadhaar.setVisibility(ImageView.VISIBLE);
                uploadAadhaarImage();
            } else if (requestCode == LICENSE_IMAGE_REQUEST) {
                licenseImageUri = selectedImage;
                ivLicense.setImageURI(selectedImage);
                ivLicense.setVisibility(ImageView.VISIBLE);
                uploadLicenseImage();
            }
        }
    }

    private void uploadAadhaarImage() {
        if (aadhaarImageUri == null) return;

        progressBar.setVisibility(ProgressBar.VISIBLE);
        String publicId = "aadhaar_" + System.currentTimeMillis();

        CloudinaryHelper.uploadImage(this, aadhaarImageUri, publicId, new CloudinaryHelper.OnImageUploadListener() {
            @Override
            public void onSuccess(String imageUrl) {
                aadhaarUrl = imageUrl;
                isAadhaarUploaded = true;
                runOnUiThread(() -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    Toast.makeText(DriverSignupActivity.this, "Aadhaar uploaded successfully", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    Toast.makeText(DriverSignupActivity.this, "Aadhaar upload failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void uploadLicenseImage() {
        if (licenseImageUri == null) return;

        progressBar.setVisibility(ProgressBar.VISIBLE);
        String publicId = "license_" + System.currentTimeMillis();

        CloudinaryHelper.uploadImage(this, licenseImageUri, publicId, new CloudinaryHelper.OnImageUploadListener() {
            @Override
            public void onSuccess(String imageUrl) {
                licenseUrl = imageUrl;
                isLicenseUploaded = true;
                runOnUiThread(() -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    Toast.makeText(DriverSignupActivity.this, "License uploaded successfully", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    progressBar.setVisibility(ProgressBar.GONE);
                    Toast.makeText(DriverSignupActivity.this, "License upload failed: " + error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void validateAndSignup() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Valid email is required");
            return;
        }

        if (TextUtils.isEmpty(phone) || phone.length() != 10) {
            etPhone.setError("Valid 10-digit phone number is required");
            return;
        }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (!isAadhaarUploaded) {
            Toast.makeText(this, "Please upload Aadhaar card", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isLicenseUploaded) {
            Toast.makeText(this, "Please upload driving license", Toast.LENGTH_SHORT).show();
            return;
        }

        createDriverAccount(name, email, phone, password);
    }

    private void createDriverAccount(String name, String email, String phone, String password) {
        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnSignup.setEnabled(false);

        FirebaseHelper.createDriverAccount(email, password, new FirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String driverId) {
                Driver driver = new Driver(driverId, name, email, phone, aadhaarUrl, licenseUrl);

                FirebaseHelper.saveDriver(driver, new FirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        Toast.makeText(DriverSignupActivity.this, "Driver registered successfully", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(DriverSignupActivity.this, DriverMainActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnSignup.setEnabled(true);
                        Toast.makeText(DriverSignupActivity.this, "Error saving driver data: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                btnSignup.setEnabled(true);
                Toast.makeText(DriverSignupActivity.this, "Registration failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Storage permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Storage permission required to upload images", Toast.LENGTH_SHORT).show();
            }
        }
    }
}