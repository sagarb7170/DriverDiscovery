package com.example.driverdiscovery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class DriverDashboardActivity extends AppCompatActivity {
    private static final int LOCATION_PERMISSION_CODE = 200;

    private Switch swOnlineStatus;
    private TextView tvStatusText, tvRequestsCount;
    private RecyclerView rvRequests;
    private Button btnProfile, btnLogout;
    private ProgressBar progressBar;

    private RequestsAdapter requestsAdapter;
    private List<BookingRequest> requestsList;
    private ListenerRegistration requestsListener;

    private LocationHelper locationHelper;
    private Driver currentDriver;
    private boolean isOnline = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_dashboard);

        initViews();
        setupRecyclerView();
        setupClickListeners();
        checkLocationPermission();
        loadDriverData();
    }

    private void initViews() {
        swOnlineStatus = findViewById(R.id.swOnlineStatus);
        tvStatusText = findViewById(R.id.tvStatusText);
        tvRequestsCount = findViewById(R.id.tvRequestsCount);
        rvRequests = findViewById(R.id.rvRequests);
        btnProfile = findViewById(R.id.btnProfile);
        btnLogout = findViewById(R.id.btnLogout);
        progressBar = findViewById(R.id.progressBar);

        locationHelper = new LocationHelper(this);
        requestsList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        requestsAdapter = new RequestsAdapter(this, requestsList, new RequestsAdapter.OnRequestActionListener() {
            @Override
            public void onAcceptRequest(BookingRequest request) {
                acceptRequest(request);
            }

            @Override
            public void onRejectRequest(BookingRequest request) {
                rejectRequest(request);
            }

            @Override
            public double getDriverLatitude() {
                return currentDriver != null ? currentDriver.getLatitude() : 0.0;
            }

            @Override
            public double getDriverLongitude() {
                return currentDriver != null ? currentDriver.getLongitude() : 0.0;
            }
        });

        rvRequests.setLayoutManager(new LinearLayoutManager(this));
        rvRequests.setAdapter(requestsAdapter);
    }

    private void setupClickListeners() {
        swOnlineStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked && !checkLocationPermission()) {
                buttonView.setChecked(false);
                return;
            }
            updateOnlineStatus(isChecked);
        });

        btnProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, DriverProfileActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private boolean checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_CODE);
            return false;
        }
        return true;
    }

    private void loadDriverData() {
        String driverId = FirebaseHelper.getCurrentUserId();
        if (driverId == null) {
            logout();
            return;
        }

        progressBar.setVisibility(ProgressBar.VISIBLE);

        FirebaseHelper.getDriver(driverId, new FirebaseHelper.OnDataLoadListener<Driver>() {
            @Override
            public void onSuccess(Driver driver) {
                currentDriver = driver;
                progressBar.setVisibility(ProgressBar.GONE);

                isOnline = driver.isOnline();
                swOnlineStatus.setChecked(isOnline);
                updateStatusText();

                if (isOnline) {
                    startLocationUpdates();
                    listenToRequests();
                }
            }

            @Override
            public void onError(String error) {
                progressBar.setVisibility(ProgressBar.GONE);
                Toast.makeText(DriverDashboardActivity.this, "Error loading driver data: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateOnlineStatus(boolean online) {
        if (currentDriver == null) return;

        isOnline = online;

        if (online) {
            // Get current location and update status
            locationHelper.getCurrentLocation(this, new LocationHelper.LocationUpdateListener() {
                @Override
                public void onLocationUpdate(double latitude, double longitude) {
                    currentDriver.setLatitude(latitude);
                    currentDriver.setLongitude(longitude);
                    updateDriverStatus(online, latitude, longitude);

                    if (online) {
                        startLocationUpdates();
                        listenToRequests();
                    }
                }

                @Override
                public void onLocationError(String error) {
                    Toast.makeText(DriverDashboardActivity.this, "Location error: " + error, Toast.LENGTH_SHORT).show();
                    swOnlineStatus.setChecked(false);
                }
            });
        } else {
            stopLocationUpdates();
            stopListeningToRequests();
            updateDriverStatus(false, 0, 0);
        }
    }

    private void updateDriverStatus(boolean online, double latitude, double longitude) {
        FirebaseHelper.updateDriverStatus(currentDriver.getDriverId(), online, latitude, longitude,
                new FirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        currentDriver.setOnline(online);
                        updateStatusText();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(DriverDashboardActivity.this, "Error updating status: " + error, Toast.LENGTH_SHORT).show();
                        swOnlineStatus.setChecked(!online);
                    }
                });
    }

    private void startLocationUpdates() {
        locationHelper.startLocationUpdates(this, new LocationHelper.LocationUpdateListener() {
            @Override
            public void onLocationUpdate(double latitude, double longitude) {
                if (currentDriver != null && isOnline) {
                    currentDriver.setLatitude(latitude);
                    currentDriver.setLongitude(longitude);

                    // Update location in Firebase every 5 seconds
                    FirebaseHelper.updateDriverStatus(currentDriver.getDriverId(), true, latitude, longitude,
                            new FirebaseHelper.OnDataLoadListener<Void>() {
                                @Override
                                public void onSuccess(Void data) {
                                    currentDriver.setLastLocationUpdate(System.currentTimeMillis());
                                }

                                @Override
                                public void onError(String error) {
                                    // Handle error silently or log
                                }
                            });
                }
            }

            @Override
            public void onLocationError(String error) {
                // Handle error silently or log
            }
        });
    }

    private void stopLocationUpdates() {
        locationHelper.stopLocationUpdates();
    }

    private void listenToRequests() {
        if (currentDriver == null) return;

        requestsListener = FirebaseHelper.listenToPendingRequests(
                currentDriver.getDriverId(),
                new FirebaseHelper.OnListLoadListener<BookingRequest>() {
                    @Override
                    public void onSuccess(List<BookingRequest> requests) {
                        requestsList.clear();
                        requestsList.addAll(requests);
                        requestsAdapter.notifyDataSetChanged();
                        tvRequestsCount.setText("New Requests: " + requests.size());
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(DriverDashboardActivity.this, "Error loading requests: " + error, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }


    private void stopListeningToRequests() {
        if (requestsListener != null) {
            requestsListener.remove();
            requestsList.clear();
            requestsAdapter.notifyDataSetChanged();
            tvRequestsCount.setText("New Requests: 0");
        }
    }

    private void acceptRequest(BookingRequest request) {
        FirebaseHelper.updateRequestStatus(request.getRequestId(), "ACCEPTED", currentDriver.getDriverId(),
                new FirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        Toast.makeText(DriverDashboardActivity.this, "Request accepted", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(DriverDashboardActivity.this, "Error accepting request: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void rejectRequest(BookingRequest request) {
        FirebaseHelper.updateRequestStatus(request.getRequestId(), "REJECTED", null,
                new FirebaseHelper.OnDataLoadListener<Void>() {
                    @Override
                    public void onSuccess(Void data) {
                        Toast.makeText(DriverDashboardActivity.this, "Request rejected", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String error) {
                        Toast.makeText(DriverDashboardActivity.this, "Error rejecting request: " + error, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateStatusText() {
        if (isOnline) {
            tvStatusText.setText("You are ONLINE");
            tvStatusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            tvStatusText.setText("You are OFFLINE");
            tvStatusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }
    }

    private void logout() {
        if (isOnline) {
            updateOnlineStatus(false);
        }

        FirebaseHelper.signOut();
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Location permission is required for online status", Toast.LENGTH_SHORT).show();
                swOnlineStatus.setChecked(false);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
        stopListeningToRequests();
    }
}