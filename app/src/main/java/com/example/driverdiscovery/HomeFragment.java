package com.example.driverdiscovery;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private static final int LOCATION_PERMISSION_CODE = 300;

    private RecyclerView rvDrivers;
    private TextView tvNoDrivers;
    private DriversAdapter driversAdapter;
    private List<Driver> driversList;
    private ListenerRegistration driversListener;

    private LocationHelper locationHelper;
    private User currentUser;
    private boolean isLocationPermissionGranted = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initViews(view);
        setupRecyclerView();

        // Request location permission first
        requestLocationPermission();

        return view;
    }

    private void initViews(View view) {
        rvDrivers = view.findViewById(R.id.rvDrivers);
        tvNoDrivers = view.findViewById(R.id.tvNoDrivers);
        driversList = new ArrayList<>();
        locationHelper = new LocationHelper(getContext());

        // Initially hide RecyclerView and show "no drivers" message
        rvDrivers.setVisibility(View.GONE);
        tvNoDrivers.setVisibility(View.VISIBLE);
        tvNoDrivers.setText("Getting your location...");
    }

    private void setupRecyclerView() {
        driversAdapter = new DriversAdapter(getContext(), driversList, new DriversAdapter.OnDriverActionListener() {
            @Override
            public double getUserLatitude() {
                return currentUser != null ? currentUser.getLatitude() : 0.0;
            }

            @Override
            public double getUserLongitude() {
                return currentUser != null ? currentUser.getLongitude() : 0.0;
            }

            @Override
            public String getUserName() {
                return currentUser != null ? currentUser.getName() : "User";
            }

            @Override
            public String getUserPhone() {
                return currentUser != null ? currentUser.getPhoneNumber() : "Not Provided";
            }
        });

        rvDrivers.setLayoutManager(new LinearLayoutManager(getContext()));
        rvDrivers.setAdapter(driversAdapter);
    }

    private void requestLocationPermission() {
        if (ActivityCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_CODE);
        } else {
            isLocationPermissionGranted = true;
            startLocationAndLoadData();
        }
    }

    private void startLocationAndLoadData() {
        tvNoDrivers.setText("Getting your location...");

        // First load user data
        loadUserData();
    }

    private void loadUserData() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) {
            tvNoDrivers.setText("Please login again");
            return;
        }

        FirebaseHelper.getUser(userId, new FirebaseHelper.OnDataLoadListener<User>() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                // Now get current location and update it
                getCurrentLocationAndUpdate();
            }

            @Override
            public void onError(String error) {
                // If user doesn't exist in Firestore, create basic user
                currentUser = new User(userId, "User", "", "");
                getCurrentLocationAndUpdate();
            }
        });
    }

    private void getCurrentLocationAndUpdate() {
        if (!isLocationPermissionGranted) return;

        locationHelper.getCurrentLocation(getContext(), new LocationHelper.LocationUpdateListener() {
            @Override
            public void onLocationUpdate(double latitude, double longitude) {
                // Update user location
                currentUser.setLatitude(latitude);
                currentUser.setLongitude(longitude);

                // Save location to Firebase
                FirebaseHelper.updateUserLocation(currentUser.getUserId(), latitude, longitude,
                        new FirebaseHelper.OnDataLoadListener<Void>() {
                            @Override
                            public void onSuccess(Void data) {
                                tvNoDrivers.setText("Finding nearby drivers...");
                                // Now start continuous location updates
                                startContinuousLocationUpdates();
                                // Load online drivers
                                loadOnlineDrivers();
                            }

                            @Override
                            public void onError(String error) {
                                tvNoDrivers.setText("Location update failed. Please try again.");
                                Toast.makeText(getContext(), "Error updating location: " + error, Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            @Override
            public void onLocationError(String error) {
                tvNoDrivers.setText("Unable to get location. Please check GPS settings.");
                Toast.makeText(getContext(), "Location error: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startContinuousLocationUpdates() {
        locationHelper.startLocationUpdates(getContext(), new LocationHelper.LocationUpdateListener() {
            @Override
            public void onLocationUpdate(double latitude, double longitude) {
                if (currentUser != null) {
                    currentUser.setLatitude(latitude);
                    currentUser.setLongitude(longitude);

                    // Update location in Firebase every 30 seconds
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - currentUser.getLastLocationUpdate() > 30000) {
                        FirebaseHelper.updateUserLocation(currentUser.getUserId(), latitude, longitude,
                                new FirebaseHelper.OnDataLoadListener<Void>() {
                                    @Override
                                    public void onSuccess(Void data) {
                                        currentUser.setLastLocationUpdate(System.currentTimeMillis());
                                    }

                                    @Override
                                    public void onError(String error) {
                                        // Handle silently
                                    }
                                });
                    }
                }
            }

            @Override
            public void onLocationError(String error) {
                // Handle silently
            }
        });
    }

    private void loadOnlineDrivers() {
        driversListener = FirebaseHelper.getOnlineDrivers(new FirebaseHelper.OnListLoadListener<Driver>() {
            @Override
            public void onSuccess(List<Driver> drivers) {
                driversList.clear();
                driversList.addAll(drivers);
                driversAdapter.notifyDataSetChanged();

                if (drivers.isEmpty()) {
                    rvDrivers.setVisibility(View.GONE);
                    tvNoDrivers.setVisibility(View.VISIBLE);
                    tvNoDrivers.setText("No drivers available nearby\nPull down to refresh");
                } else {
                    rvDrivers.setVisibility(View.VISIBLE);
                    tvNoDrivers.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                tvNoDrivers.setText("Error loading drivers: " + error);
                Toast.makeText(getContext(), "Error loading drivers: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                isLocationPermissionGranted = true;
                Toast.makeText(getContext(), "Location permission granted", Toast.LENGTH_SHORT).show();
                startLocationAndLoadData();
            } else {
                tvNoDrivers.setText("Location permission required to find drivers\nPlease grant permission in settings");
                Toast.makeText(getContext(), "Location permission is required to find nearby drivers", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh location and drivers when fragment becomes visible
        if (isLocationPermissionGranted && currentUser != null) {
            getCurrentLocationAndUpdate();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (driversListener != null) {
            driversListener.remove();
        }
        if (locationHelper != null) {
            locationHelper.stopLocationUpdates();
        }
    }
}
