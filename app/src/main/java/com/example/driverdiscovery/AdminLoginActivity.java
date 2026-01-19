package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.Admin;
import com.example.driverdiscovery.AdminFirebaseHelper;

public class AdminLoginActivity extends AppCompatActivity {
    private EditText etAdminEmail, etAdminPassword;
    private Button btnAdminLogin;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check if admin is already logged in
        if (AdminFirebaseHelper.getCurrentAdminId() != null) {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_admin_login);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etAdminEmail = findViewById(R.id.etAdminEmail);
        etAdminPassword = findViewById(R.id.etAdminPassword);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnAdminLogin.setOnClickListener(v -> loginAdmin());
    }

    private void loginAdmin() {
        String email = etAdminEmail.getText().toString().trim();
        String password = etAdminPassword.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etAdminEmail.setError("Valid email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etAdminPassword.setError("Password is required");
            return;
        }

        // Simple admin check - you can modify this
        if (!email.contains("admin") || password.length() < 6) {
            Toast.makeText(this, "Invalid admin credentials", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnAdminLogin.setEnabled(false);

        AdminFirebaseHelper.signInAdmin(email, password, new AdminFirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String adminId) {
                // Save admin info
                Admin admin = new Admin(adminId, email, "Admin");
                AdminFirebaseHelper.saveAdmin(admin, new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        Toast.makeText(AdminLoginActivity.this, "Admin login successful", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnAdminLogin.setEnabled(true);
                        Toast.makeText(AdminLoginActivity.this, "Error saving admin data: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                btnAdminLogin.setEnabled(true);

                // If admin account doesn't exist, create it
                if (error.contains("no user record") || error.contains("user-not-found")) {
                    createAdminAccount(email, password);
                } else {
                    Toast.makeText(AdminLoginActivity.this, "Admin login failed: " + error, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void createAdminAccount(String email, String password) {
        AdminFirebaseHelper.createAdminAccount(email, password, new AdminFirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String adminId) {
                Admin admin = new Admin(adminId, email, "Admin");
                AdminFirebaseHelper.saveAdmin(admin, new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        Toast.makeText(AdminLoginActivity.this, "Admin account created and logged in", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(AdminLoginActivity.this, AdminDashboardActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnAdminLogin.setEnabled(true);
                        Toast.makeText(AdminLoginActivity.this, "Error creating admin: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                btnAdminLogin.setEnabled(true);
                Toast.makeText(AdminLoginActivity.this, "Failed to create admin account: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}