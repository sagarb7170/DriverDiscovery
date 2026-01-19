package com.example.driverdiscovery;

import java.util.HashMap;
import java.util.Map;

public class Driver {
    private String driverId;
    private String name;
    private String email;
    private String phoneNumber;
    private String aadhaarUrl;
    private String licenseUrl;
    private boolean isOnline;
    private double latitude;
    private double longitude;
    private double hourlyRate;
    private long lastLocationUpdate;

    private boolean isVerified; // NEW - Admin verification status
    private String verificationStatus; // NEW - PENDING, APPROVED, REJECTED
    private long signupTime; // NEW - When driver signed up

    public Driver() {
        // Required empty constructor for Firestore
    }

    public Driver(String driverId, String name, String email, String phoneNumber,
                  String aadhaarUrl, String licenseUrl) {
        this.driverId = driverId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.aadhaarUrl = aadhaarUrl;
        this.licenseUrl = licenseUrl;
        this.isOnline = false;
        this.hourlyRate = 100.0; // Default rate
        this.lastLocationUpdate = System.currentTimeMillis();
        this.isVerified = false; // NEW - Default not verified
        this.verificationStatus = "PENDING"; // NEW - Default pending
        this.signupTime = System.currentTimeMillis(); // NEW
    }

    // ⚡ Boolean getters/setters (for Firestore mapping)
    public boolean getIsOnline() { return isOnline; }  // Firestore likes this
    public boolean isOnline() { return isOnline; }     // Keep this for your code
    public void setIsOnline(boolean isOnline) { this.isOnline = isOnline; }
    public void setOnline(boolean online) { this.isOnline = online; }

    // Other getters/setters
    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getAadhaarUrl() { return aadhaarUrl; }
    public void setAadhaarUrl(String aadhaarUrl) { this.aadhaarUrl = aadhaarUrl; }

    public String getLicenseUrl() { return licenseUrl; }
    public void setLicenseUrl(String licenseUrl) { this.licenseUrl = licenseUrl; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }

    public long getLastLocationUpdate() { return lastLocationUpdate; }
    public void setLastLocationUpdate(long lastLocationUpdate) { this.lastLocationUpdate = lastLocationUpdate; }

    // NEW verification methods
    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
        this.isVerified = "APPROVED".equals(verificationStatus);
    }

    public long getSignupTime() { return signupTime; }
    public void setSignupTime(long signupTime) { this.signupTime = signupTime; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("driverId", driverId);
        map.put("name", name);
        map.put("email", email);
        map.put("phoneNumber", phoneNumber);
        map.put("aadhaarUrl", aadhaarUrl);
        map.put("licenseUrl", licenseUrl);
        map.put("isOnline", isOnline);
        map.put("latitude", latitude);
        map.put("longitude", longitude);
        map.put("hourlyRate", hourlyRate);
        map.put("lastLocationUpdate", lastLocationUpdate);
        map.put("isVerified", isVerified);
        map.put("verificationStatus", verificationStatus);
        map.put("signupTime", signupTime);
        return map;
    }
}