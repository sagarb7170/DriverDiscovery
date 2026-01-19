package com.example.driverdiscovery;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TrackDriverActivity extends AppCompatActivity implements OnMapReadyCallback {

    // UI Components
    private ImageView ivBack, ivCallDriver, ivDriverAvatar;
    private TextView tvDriverName, tvDriverPhone, tvLastUpdate, tvDriverStatus;
    private ProgressBar progressBar;

    // Google Maps
    private GoogleMap mMap;
    private Marker driverMarker;
    private SupportMapFragment mapFragment;

    // Firebase
    private FirebaseFirestore db;
    private ListenerRegistration driverLocationListener;

    // Data
    private String driverId;
    private String driverPhone;

    // Constants
    private static final int CALL_PERMISSION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_driver);

        // Get driver ID from intent
        driverId = getIntent().getStringExtra("driverId");
        if (driverId == null) {
            Toast.makeText(this, "Driver ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        initFirebase();
        setupMap();
        setupClickListeners();
        startTrackingDriver();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        ivCallDriver = findViewById(R.id.ivCallDriver);
        ivDriverAvatar = findViewById(R.id.ivDriverAvatar);
        tvDriverName = findViewById(R.id.tvDriverName);
        tvDriverPhone = findViewById(R.id.tvDriverPhone);
        tvLastUpdate = findViewById(R.id.tvLastUpdate);
        tvDriverStatus = findViewById(R.id.tvDriverStatus);
        progressBar = findViewById(R.id.progressBar);
    }

    private void initFirebase() {
        db = FirebaseFirestore.getInstance();
    }

    private void setupMap() {
        mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    private void setupClickListeners() {
        ivBack.setOnClickListener(v -> finish());

        ivCallDriver.setOnClickListener(v -> {
            if (driverPhone != null && !driverPhone.isEmpty()) {
                callDriver();
            } else {
                Toast.makeText(this, "Driver phone number not available", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Enable location controls
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            mMap.setMyLocationEnabled(true);
        }

        // Set map type and UI settings
        mMap.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mMap.getUiSettings().setZoomControlsEnabled(true);
        mMap.getUiSettings().setCompassEnabled(true);

        // Set initial camera position (will be updated when driver location is loaded)
        LatLng defaultLocation = new LatLng(16.4344455, 74.5930918); // Your default location
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 15));
    }

    private void startTrackingDriver() {
        showLoading(true);

        // Listen to real-time driver location updates
        driverLocationListener = db.collection("drivers")
                .document(driverId)
                .addSnapshotListener((documentSnapshot, error) -> {
                    showLoading(false);

                    if (error != null) {
                        Toast.makeText(this, "Error tracking driver: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        updateDriverInfo(documentSnapshot);
                        updateDriverLocationOnMap(documentSnapshot);
                    } else {
                        Toast.makeText(this, "Driver not found", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
    }

    private void updateDriverInfo(DocumentSnapshot document) {
        // Update driver information
        String name = document.getString("name");
        String phone = document.getString("phoneNumber");
        Boolean isOnline = document.getBoolean("isOnline");
        Long lastLocationUpdate = document.getLong("lastLocationUpdate");

        if (name != null) {
            tvDriverName.setText(name);
        }

        if (phone != null) {
            driverPhone = phone;
            tvDriverPhone.setText(phone);
        }

        // Update online status
        if (isOnline != null && isOnline) {
            tvDriverStatus.setText("ONLINE");
            tvDriverStatus.setTextColor(getColor(android.R.color.holo_green_dark));
            tvDriverStatus.setBackgroundResource(R.drawable.status_online);
        } else {
            tvDriverStatus.setText("OFFLINE");
            tvDriverStatus.setTextColor(getColor(android.R.color.holo_red_dark));
            tvDriverStatus.setBackgroundResource(R.drawable.status_offline);
        }

        // Update last location update time
        if (lastLocationUpdate != null) {
            long timeDiff = System.currentTimeMillis() - lastLocationUpdate;
            String timeAgo = getTimeAgo(timeDiff);
            tvLastUpdate.setText("Last updated: " + timeAgo);
        }
    }

    private void updateDriverLocationOnMap(DocumentSnapshot document) {
        if (mMap == null) return;

        Double latitude = document.getDouble("latitude");
        Double longitude = document.getDouble("longitude");
        Boolean isOnline = document.getBoolean("isOnline");

        if (latitude != null && longitude != null) {
            LatLng driverLocation = new LatLng(latitude, longitude);

            // Remove existing marker
            if (driverMarker != null) {
                driverMarker.remove();
            }

            // Add new marker for driver location
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(driverLocation)
                    .title("Driver Location");

            // Set marker color based on online status
            if (isOnline != null && isOnline) {
                markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
                markerOptions.title("Driver - Online");
            } else {
                markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
                markerOptions.title("Driver - Offline");
            }

            driverMarker = mMap.addMarker(markerOptions);

            // Move camera to driver location
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(driverLocation, 16));
        }
    }

    private void callDriver() {
        // Check for call permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CALL_PHONE}, CALL_PERMISSION_REQUEST);
            return;
        }

        // Make the call
        Intent callIntent = new Intent(Intent.ACTION_CALL);
        callIntent.setData(Uri.parse("tel:" + driverPhone));
        startActivity(callIntent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CALL_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                callDriver();
            } else {
                Toast.makeText(this, "Call permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private String getTimeAgo(long timeDiff) {
        if (timeDiff < 60000) { // Less than 1 minute
            return "Just now";
        } else if (timeDiff < 3600000) { // Less than 1 hour
            long minutes = timeDiff / 60000;
            return minutes + " min ago";
        } else if (timeDiff < 86400000) { // Less than 1 day
            long hours = timeDiff / 3600000;
            return hours + " hour" + (hours > 1 ? "s" : "") + " ago";
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            return sdf.format(new Date(System.currentTimeMillis() - timeDiff));
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Remove location listener to prevent memory leaks
        if (driverLocationListener != null) {
            driverLocationListener.remove();
        }
    }
}