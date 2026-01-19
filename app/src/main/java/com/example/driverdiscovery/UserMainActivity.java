package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class UserMainActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnSignup;
    private ProgressBar progressBar;
    private TextView tvTitle, tvForgotPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Auto login if already logged in
        if (FirebaseHelper.getCurrentUserId() != null) {
            startActivity(new Intent(this, UserDashboardActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_user_main);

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

        tvTitle.setText("Driver Discovery - User");
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> loginUser());

        btnSignup.setOnClickListener(v -> {
            Intent intent = new Intent(this, UserSignupActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v -> showForgotPasswordDialog());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Valid email required");
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password required");
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnLogin.setEnabled(false);

        FirebaseHelper.signInUser(email, password, new FirebaseHelper.OnDataLoadListener<String>() {
            @Override
            public void onSuccess(String userId) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(UserMainActivity.this, "Login successful", Toast.LENGTH_SHORT).show();

                startActivity(new Intent(UserMainActivity.this, UserDashboardActivity.class));
                finish();
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                btnLogin.setEnabled(true);
                Toast.makeText(UserMainActivity.this, "Login failed: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showForgotPasswordDialog() {
        EditText resetEmail = new EditText(this);
        resetEmail.setHint("Enter your registered email");
        resetEmail.setPadding(50, 20, 50, 20);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Reset Password")
                .setMessage("Password reset link will be sent to your email.")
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
                            Toast.makeText(UserMainActivity.this, "Reset link sent to email", Toast.LENGTH_LONG).show();
                        }

                        @Override
                        public void onError(String error) {
                            Toast.makeText(UserMainActivity.this, "Error: " + error, Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
