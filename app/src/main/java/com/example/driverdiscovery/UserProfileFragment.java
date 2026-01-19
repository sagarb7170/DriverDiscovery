package com.example.driverdiscovery;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.UserMainActivity;
import com.example.driverdiscovery.User;
import com.example.driverdiscovery.FirebaseHelper;

public class UserProfileFragment extends Fragment {
    private EditText etName, etPhone;
    private TextView tvEmail;
    private Button btnSave, btnLogout;
    private ProgressBar progressBar;

    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_profile, container, false);

        initViews(view);
        setupClickListeners();
        loadUserProfile();

        return view;
    }

    private void initViews(View view) {
        etName = view.findViewById(R.id.etName);
        etPhone = view.findViewById(R.id.etPhone);
        tvEmail = view.findViewById(R.id.tvEmail);
        btnSave = view.findViewById(R.id.btnSave);
        btnLogout = view.findViewById(R.id.btnLogout);
        progressBar = view.findViewById(R.id.progressBar);
    }

    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveProfile());
        btnLogout.setOnClickListener(v -> logout());
    }

    private void loadUserProfile() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) return;

        progressBar.setVisibility(ProgressBar.VISIBLE);

        FirebaseHelper.getUser(userId, new FirebaseHelper.OnDataLoadListener<User>() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                progressBar.setVisibility(ProgressBar.GONE);
                populateFields(user);
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(getContext(), "Error loading profile: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateFields(User user) {
        etName.setText(user.getName());
        etPhone.setText(user.getPhoneNumber());
        tvEmail.setText(user.getEmail());
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name)) {
            etName.setError("Name is required");
            return;
        }

        if (TextUtils.isEmpty(phone) || phone.length() != 10) {
            etPhone.setError("Valid 10-digit phone number is required");
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnSave.setEnabled(false);

        FirebaseHelper.updateUserProfile(currentUser.getUserId(), name, phone,
                new FirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnSave.setEnabled(true);
                        Toast.makeText(getContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show();

                        // Update local user object
                        currentUser.setName(name);
                        currentUser.setPhoneNumber(phone);
                    }

                    @Override
                    public void onError(String error) {
                        progressBar.setVisibility(ProgressBar.GONE);
                        btnSave.setEnabled(true);
                        Toast.makeText(getContext(), "Error updating profile: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void logout() {
        FirebaseHelper.signOut();

        Intent intent = new Intent(getContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        getActivity().finish();
    }
}