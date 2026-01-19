package com.example.driverdiscovery;

import java.util.HashMap;
import java.util.Map;

public class BookingRequest {

    private String requestId;
    private String userId;
    private String userName;
    private String userPhone;

    private double userLatitude;
    private double userLongitude;

    private String pickupAddress;
    private String dropAddress;

    private double dropLatitude;
    private double dropLongitude;

    private String status; // PENDING, ACCEPTED, REJECTED, COMPLETED
    private String driverId;

    private long requestTime;         // Firestore will fill this
    private double estimatedDistance;

    // 🔥 REQUIRED empty constructor for Firestore (DO NOT REMOVE)
    public BookingRequest() {
    }

    // 🔥 Constructor used only when user CREATES a new booking
    public BookingRequest(String requestId, String userId, String userName, String userPhone,
                          double userLatitude, double userLongitude,
                          String pickupAddress, String dropAddress,
                          double dropLatitude, double dropLongitude) {

        this.requestId = requestId;
        this.userId = userId;
        this.userName = userName;
        this.userPhone = userPhone;

        this.userLatitude = userLatitude;
        this.userLongitude = userLongitude;

        this.pickupAddress = pickupAddress;
        this.dropAddress = dropAddress;

        this.dropLatitude = dropLatitude;
        this.dropLongitude = dropLongitude;

        // ❗ Status MUST COME FROM FIRESTORE when reading
        this.status = "PENDING";

        // ❗ Set booking time once at creation (NOT on Firestore read)
        this.requestTime = System.currentTimeMillis();
    }

    // Getters & Setters
    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public String getUserPhone() { return userPhone; }
    public void setUserPhone(String userPhone) { this.userPhone = userPhone; }

    public double getUserLatitude() { return userLatitude; }
    public void setUserLatitude(double userLatitude) { this.userLatitude = userLatitude; }

    public double getUserLongitude() { return userLongitude; }
    public void setUserLongitude(double userLongitude) { this.userLongitude = userLongitude; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getDropAddress() { return dropAddress; }
    public void setDropAddress(String dropAddress) { this.dropAddress = dropAddress; }

    public double getDropLatitude() { return dropLatitude; }
    public void setDropLatitude(double dropLatitude) { this.dropLatitude = dropLatitude; }

    public double getDropLongitude() { return dropLongitude; }
    public void setDropLongitude(double dropLongitude) { this.dropLongitude = dropLongitude; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public long getRequestTime() { return requestTime; }
    public void setRequestTime(long requestTime) { this.requestTime = requestTime; }

    public double getEstimatedDistance() { return estimatedDistance; }
    public void setEstimatedDistance(double estimatedDistance) { this.estimatedDistance = estimatedDistance; }

    // Convert to Firestore
    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();

        map.put("requestId", requestId);
        map.put("userId", userId);
        map.put("userName", userName);
        map.put("userPhone", userPhone);

        map.put("userLatitude", userLatitude);
        map.put("userLongitude", userLongitude);

        map.put("pickupAddress", pickupAddress);
        map.put("dropAddress", dropAddress);

        map.put("dropLatitude", dropLatitude);
        map.put("dropLongitude", dropLongitude);

        map.put("status", status);
        map.put("driverId", driverId);

        map.put("requestTime", requestTime);
        map.put("estimatedDistance", estimatedDistance);

        return map;
    }
}
