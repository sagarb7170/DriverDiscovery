package com.example.driverdiscovery;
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
import com.example.driverdiscovery.AdminFirebaseHelper;

public class AdminNotificationsFragment extends Fragment {
    private EditText etNotificationTitle, etNotificationMessage;
    private Spinner spRecipientType;
    private Button btnSendNotification;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_notifications, container, false);

        initViews(view);
        setupSpinner();
        setupClickListeners();

        return view;
    }

    private void initViews(View view) {
        etNotificationTitle = view.findViewById(R.id.etNotificationTitle);
        etNotificationMessage = view.findViewById(R.id.etNotificationMessage);
        spRecipientType = view.findViewById(R.id.spRecipientType);
        btnSendNotification = view.findViewById(R.id.btnSendNotification);
        progressBar = view.findViewById(R.id.progressBar);
    }

    private void setupSpinner() {
        String[] recipientTypes = {"All Users", "All Drivers", "Both Users and Drivers"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(),
                android.R.layout.simple_spinner_item, recipientTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRecipientType.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnSendNotification.setOnClickListener(v -> sendNotification());
    }

    private void sendNotification() {
        String title = etNotificationTitle.getText().toString().trim();
        String message = etNotificationMessage.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(title)) {
            etNotificationTitle.setError("Title is required");
            return;
        }

        if (TextUtils.isEmpty(message)) {
            etNotificationMessage.setError("Message is required");
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnSendNotification.setEnabled(false);

        String recipientType = spRecipientType.getSelectedItem().toString();

        switch (recipientType) {
            case "All Users":
                sendToUsers(title, message);
                break;
            case "All Drivers":
                sendToDrivers(title, message);
                break;
            case "Both Users and Drivers":
                sendToBoth(title, message);
                break;
        }
    }

    private void sendToUsers(String title, String message) {
        AdminFirebaseHelper.sendNotificationToAllUsers(title, message,
                new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        onNotificationSent("Notification sent to all users successfully!");
                    }

                    @Override
                    public void onError(String error) {
                        onNotificationError("Error sending to users: " + error);
                    }
                });
    }

    private void sendToDrivers(String title, String message) {
        AdminFirebaseHelper.sendNotificationToAllDrivers(title, message,
                new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        onNotificationSent("Notification sent to all drivers successfully!");
                    }

                    @Override
                    public void onError(String error) {
                        onNotificationError("Error sending to drivers: " + error);
                    }
                });
    }

    private void sendToBoth(String title, String message) {
        // Send to users first
        AdminFirebaseHelper.sendNotificationToAllUsers(title, message,
                new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        // Then send to drivers
                        AdminFirebaseHelper.sendNotificationToAllDrivers(title, message,
                                new AdminFirebaseHelper.OnDataLoadListener<Void>() {
                                    @Override
                                    public void onSuccess(Void data2) {
                                        onNotificationSent("Notification sent to all users and drivers successfully!");
                                    }

                                    @Override
                                    public void onError(String error) {
                                        onNotificationError("Sent to users but failed to send to drivers: " + error);
                                    }
                                });
                    }

                    @Override
                    public void onError(String error) {
                        onNotificationError("Error sending to users: " + error);
                    }
                });
    }

    private void onNotificationSent(String message) {
        progressBar.setVisibility(ProgressBar.GONE);
        btnSendNotification.setEnabled(true);
        Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();

        // Clear form
        etNotificationTitle.setText("");
        etNotificationMessage.setText("");
        spRecipientType.setSelection(0);
    }

    private void onNotificationError(String error) {
        progressBar.setVisibility(ProgressBar.GONE);
        btnSendNotification.setEnabled(true);
        Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
    }
}