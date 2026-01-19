package com.example.driverdiscovery;

import java.util.HashMap;
import java.util.Map;

public class Notification {
    private String notificationId;
    private String userId;
    private String title;
    private String message;
    private String type; // BOOKING_ACCEPTED, BOOKING_REJECTED, DRIVER_ARRIVED, etc.
    private boolean isRead;
    private long timestamp;
    private String relatedId; // booking request ID or driver ID

    public Notification() {
        // Required empty constructor for Firestore
    }

    public Notification(String userId, String title, String message, String type, String relatedId) {
        this.notificationId = userId + "_" + System.currentTimeMillis();
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.relatedId = relatedId;
        this.isRead = false;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getNotificationId() { return notificationId; }
    public void setNotificationId(String notificationId) { this.notificationId = notificationId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getRelatedId() { return relatedId; }
    public void setRelatedId(String relatedId) { this.relatedId = relatedId; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("notificationId", notificationId);
        map.put("userId", userId);
        map.put("title", title);
        map.put("message", message);
        map.put("type", type);
        map.put("isRead", isRead);
        map.put("timestamp", timestamp);
        map.put("relatedId", relatedId);
        return map;
    }
}