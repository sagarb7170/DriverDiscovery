package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.User;
import com.example.driverdiscovery.FirebaseHelper;

public class UserSignupActivity extends AppCompatActivity {
    private EditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button btnSignup;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_signup);

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnSignup = findViewById(R.id.btnSignup);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnSignup.setOnClickListener(v -> validateAndSignup());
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

        createUserAccount(name, email, phone, password);
    }

    private void createUserAccount(String name, String email, String phone, String password) {
        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnSignup.setEnabled(false);

        FirebaseHelper.createUserAccount(email, password, new FirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String userId) {
                User user = new User(userId, name, email, phone);

                FirebaseHelper.saveUser(user, new FirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        Toast.makeText(UserSignupActivity.this, "User registered successfully", Toast.LENGTH_SHORT).show();

                        Intent intent = new Intent(UserSignupActivity.this, UserDashboardActivity.class);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(String error) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnSignup.setEnabled(true);
                        Toast.makeText(UserSignupActivity.this, "Error saving user data: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                btnSignup.setEnabled(true);
                Toast.makeText(UserSignupActivity.this, "Registration failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }
}