package com.example.driverdiscovery;

import java.util.HashMap;
import java.util.Map;

public class Admin {
    private String adminId;
    private String email;
    private String name;
    private long lastLoginTime;

    public Admin() {
        // Required empty constructor for Firestore
    }

    public Admin(String adminId, String email, String name) {
        this.adminId = adminId;
        this.email = email;
        this.name = name;
        this.lastLoginTime = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getLastLoginTime() { return lastLoginTime; }
    public void setLastLoginTime(long lastLoginTime) { this.lastLoginTime = lastLoginTime; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new HashMap<>();
        map.put("adminId", adminId);
        map.put("email", email);
        map.put("name", name);
        map.put("lastLoginTime", lastLoginTime);
        return map;
    }
}
