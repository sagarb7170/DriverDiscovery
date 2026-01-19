package com.example.driverdiscovery;

import java.util.HashMap;
import java.util.Map;

public class Rating {
    private String ratingId;
    private String userId;
    private String driverId;
    private String requestId;
    private float rating;
    private String comment;
    private long ratingTime;

    public Rating() {
        // Required empty constructor for Firestore
    }

    public Rating(String userId, String driverId, String requestId, float rating, String comment) {
        this.ratingId = userId + "_" + driverId + "_" + System.currentTimeMillis();
        this.userId = userId;
        this.driverId = driverId;
        this.requestId = requestId;
        this.rating = rating;
        this.comment = comment;
        this.ratingTime = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getRatingId() { return ratingId; }
    public void setRatingId(String ratingId) { this.ratingId = ratingId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDriverId() { return driverId; }
    public void setDriverId(String driverId) { this.driverId = driverId; }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public long getRatingTime() { return ratingTime; }
    public void setRatingTime(long ratingTime) { this.ratingTime = ratingTime; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("ratingId", ratingId);
        map.put("userId", userId);
        map.put("driverId", driverId);
        map.put("requestId", requestId);
        map.put("rating", rating);
        map.put("comment", comment);
        map.put("ratingTime", ratingTime);
        return map;
    }
}