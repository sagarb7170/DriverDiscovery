package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class DriverMainActivity extends AppCompatActivity {
    private EditText etEmail, etPassword;
    private Button btnLogin, btnSignup;
    private ProgressBar progressBar;
    private TextView tvTitle, tvForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // If user already logged in, check verification
        if (FirebaseHelper.getCurrentUserId() != null) {
            checkDriverVerificationStatus();
            return;
        }

        setContentView(R.layout.driver_activity_main);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnSignup = findViewById(R.id.btnSignup);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        progressBar = findViewById(R.id.progressBar);
        tvTitle = findViewById(R.id.tvTitle);

        tvTitle.setText("Driver Discovery");
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> loginDriver());

        btnSignup.setOnClickListener(v -> {
            Intent intent = new Intent(this, DriverSignupActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void loginDriver() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Valid email is required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password is required");
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnLogin.setEnabled(false);

        FirebaseHelper.signInDriver(email, password, new FirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String driverId) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(DriverMainActivity.this, "Login successful", Toast.LENGTH_SHORT).show();

                checkDriverVerificationStatus();
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                btnLogin.setEnabled(true);
                Toast.makeText(DriverMainActivity.this, "Login failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showForgotPasswordDialog() {
        EditText resetEmail = new EditText(this);
        resetEmail.setHint("Enter your registered email");
        resetEmail.setPadding(50, 20, 50, 20);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage("A password reset link will be sent to your email.")
                .setView(resetEmail)
                .setPositiveButton("Send", (dialog, which) -> {
                    String email = resetEmail.getText().toString().trim();

                    if (TextUtils.isEmpty(email)) {
                        Toast.makeText(this, "Enter email", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    FirebaseHelper.sendPasswordReset(email, new FirebaseHelper.OnDataLoadListener<String>() {
                        @Override
                        public void onSuccess(String msg) {
                            Toast.makeText(DriverMainActivity.this, "Reset link sent to your email", Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(DriverMainActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkDriverVerificationStatus() {
        String driverId = FirebaseHelper.getCurrentUserId();
        if (driverId == null) return;

        if (progressBar != null) progressBar.setVisibility(ProgressBar.VISIBLE);

        FirebaseHelper.getDriverVerificationStatus(driverId, new FirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String status) {
                if (progressBar != null) progressBar.setVisibility(ProgressBar.GONE);

                switch (status) {
                    case "APPROVED":
                        startActivity(new Intent(DriverMainActivity.this, DriverDashboardActivity.class));
                        finish();
                        break;

                    case "PENDING":
                        startActivity(new Intent(DriverMainActivity.this, DriverVerificationPendingActivity.class));
                        finish();
                        break;

                    case "REJECTED":
                        startActivity(new Intent(DriverMainActivity.this, DriverVerificationRejectedActivity.class));
                        finish();
                        break;

                    default:
                        FirebaseHelper.signOut();
                        Toast.makeText(DriverMainActivity.this,
                                "Account verification status unknown. Contact support.",
                                Toast.LENGTH_LONG).show();
                        break;
                }
            }

            @Override
            public void onError(String error) {
                if (progressBar != null) progressBar.setVisibility(ProgressBar.GONE);
                FirebaseHelper.signOut();
                Toast.makeText(DriverMainActivity.this, "Error checking status: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
