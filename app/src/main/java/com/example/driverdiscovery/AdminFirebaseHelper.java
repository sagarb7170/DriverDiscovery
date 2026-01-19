package com.example.driverdiscovery;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.example.driverdiscovery.Admin;
import com.example.driverdiscovery.Driver;
import com.example.driverdiscovery.User;
import com.example.driverdiscovery.Notification;
import java.util.List;
import java.util.ArrayList;

public class AdminFirebaseHelper {
    private static FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static FirebaseAuth auth = FirebaseAuth.getInstance();

    public interface OnDataLoadListener<T> {
        void onSuccess(T data);
        void onError(String error);
    }

    public interface OnListLoadListener<T> {
        void onSuccess(List<T> data);
        void onError(String error);
    }

    // Admin Authentication
    public static void createAdminAccount(String email, String password, OnDataLoadListener<String> listener) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && auth.getCurrentUser() != null) {
                        String adminId = auth.getCurrentUser().getUid();
                        listener.onSuccess(adminId);
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Admin registration failed";
                        listener.onError(error);
                    }
                });
    }

    public static void signInAdmin(String email, String password, OnDataLoadListener<String> listener) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && auth.getCurrentUser() != null) {
                        String adminId = auth.getCurrentUser().getUid();
                        listener.onSuccess(adminId);
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Admin login failed";
                        listener.onError(error);
                    }
                });
    }

    public static String getCurrentAdminId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public static void signOut() {
        auth.signOut();
    }

    // Admin Operations
    public static void saveAdmin(Admin admin, OnDataLoadListener<Void> listener) {
        if (admin.getAdminId() == null || admin.getAdminId().isEmpty()) {
            listener.onError("Admin ID is required");
            return;
        }

        db.collection("admins")
                .document(admin.getAdminId())
                .set(admin.toMap())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static void getAdmin(String adminId, OnDataLoadListener<Admin> listener) {
        if (adminId == null || adminId.isEmpty()) {
            listener.onError("Admin ID is required");
            return;
        }

        db.collection("admins")
                .document(adminId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Admin admin = documentSnapshot.toObject(Admin.class);
                        if (admin != null) {
                            listener.onSuccess(admin);
                        } else {
                            listener.onError("Failed to parse admin data");
                        }
                    } else {
                        listener.onError("Admin not found");
                    }
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // Driver Verification Operations
    public static ListenerRegistration getPendingDrivers(OnListLoadListener<Driver> listener) {
        return db.collection("drivers")
                .whereEqualTo("verificationStatus", "PENDING")
                .orderBy("signupTime", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError("Error loading pending drivers: " + error.getMessage());
                        return;
                    }

                    List<Driver> drivers = new ArrayList<>();
                    if (value != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                            try {
                                Driver driver = doc.toObject(Driver.class);
                                if (driver != null) {
                                    drivers.add(driver);
                                }
                            } catch (Exception e) {
                                // Skip invalid driver data
                            }
                        }
                    }
                    listener.onSuccess(drivers);
                });
    }

    public static ListenerRegistration getAllDrivers(OnListLoadListener<Driver> listener) {
        return db.collection("drivers")
                .orderBy("signupTime", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError("Error loading drivers: " + error.getMessage());
                        return;
                    }

                    List<Driver> drivers = new ArrayList<>();
                    if (value != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                            try {
                                Driver driver = doc.toObject(Driver.class);
                                if (driver != null) {
                                    drivers.add(driver);
                                }
                            } catch (Exception e) {
                                // Skip invalid driver data
                            }
                        }
                    }
                    listener.onSuccess(drivers);
                });
    }

    public static void updateDriverVerification(String driverId, String status, OnDataLoadListener<Void> listener) {
        if (driverId == null || driverId.isEmpty()) {
            listener.onError("Driver ID is required");
            return;
        }

        boolean isVerified = "APPROVED".equals(status);

        db.collection("drivers")
                .document(driverId)
                .update("verificationStatus", status, "isVerified", isVerified)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // User Operations
    public static ListenerRegistration getAllUsers(OnListLoadListener<User> listener) {
        return db.collection("users")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError("Error loading users: " + error.getMessage());
                        return;
                    }

                    List<User> users = new ArrayList<>();
                    if (value != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                            try {
                                User user = doc.toObject(User.class);
                                if (user != null) {
                                    users.add(user);
                                }
                            } catch (Exception e) {
                                // Skip invalid user data
                            }
                        }
                    }
                    listener.onSuccess(users);
                });
    }

    // Notification Operations
    public static void sendNotificationToAllUsers(String title, String message, OnDataLoadListener<Void> listener) {
        // First get all users
        db.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalUsers = queryDocumentSnapshots.size();
                    if (totalUsers == 0) {
                        listener.onError("No users found to send notification");
                        return;
                    }

                    final int[] completedCount = {0};
                    final boolean[] hasError = {false};

                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        try {
                            User user = doc.toObject(User.class);
                            if (user != null) {
                                Notification notification = new Notification(user.getUserId(), title, message, "ADMIN_BROADCAST", "admin");

                                db.collection("notifications")
                                        .document(notification.getNotificationId())
                                        .set(notification.toMap())
                                        .addOnCompleteListener(task -> {
                                            completedCount[0]++;
                                            if (task.isSuccessful()) {
                                                // Success for this notification
                                            } else {
                                                hasError[0] = true;
                                            }

                                            // Check if all notifications are processed
                                            if (completedCount[0] == totalUsers) {
                                                if (hasError[0]) {
                                                    listener.onError("Some notifications failed to send");
                                                } else {
                                                    listener.onSuccess(null);
                                                }
                                            }
                                        });
                            } else {
                                completedCount[0]++;
                                if (completedCount[0] == totalUsers) {
                                    listener.onSuccess(null);
                                }
                            }
                        } catch (Exception e) {
                            completedCount[0]++;
                            hasError[0] = true;
                            if (completedCount[0] == totalUsers) {
                                listener.onError("Error processing notifications: " + e.getMessage());
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> listener.onError("Error getting users: " + e.getMessage()));
    }

    public static void sendNotificationToAllDrivers(String title, String message, OnDataLoadListener<Void> listener) {
        // First get all drivers
        db.collection("drivers")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalDrivers = queryDocumentSnapshots.size();
                    if (totalDrivers == 0) {
                        listener.onError("No drivers found to send notification");
                        return;
                    }

                    final int[] completedCount = {0};
                    final boolean[] hasError = {false};

                    for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                        try {
                            Driver driver = doc.toObject(Driver.class);
                            if (driver != null) {
                                // Create notification for driver (we'll use user notification structure)
                                com.google.firebase.firestore.DocumentReference notificationRef =
                                        db.collection("notifications").document(driver.getDriverId() + "_" + System.currentTimeMillis());

                                java.util.Map<String, Object> notification = new java.util.HashMap<>();
                                notification.put("notificationId", notificationRef.getId());
                                notification.put("userId", driver.getDriverId());
                                notification.put("title", title);
                                notification.put("message", message);
                                notification.put("type", "ADMIN_BROADCAST");
                                notification.put("relatedId", "admin");
                                notification.put("isRead", false);
                                notification.put("timestamp", System.currentTimeMillis());

                                notificationRef.set(notification)
                                        .addOnCompleteListener(task -> {
                                            completedCount[0]++;
                                            if (!task.isSuccessful()) {
                                                hasError[0] = true;
                                            }

                                            // Check if all notifications are processed
                                            if (completedCount[0] == totalDrivers) {
                                                if (hasError[0]) {
                                                    listener.onError("Some notifications failed to send");
                                                } else {
                                                    listener.onSuccess(null);
                                                }
                                            }
                                        });
                            } else {
                                completedCount[0]++;
                                if (completedCount[0] == totalDrivers) {
                                    listener.onSuccess(null);
                                }
                            }
                        } catch (Exception e) {
                            completedCount[0]++;
                            hasError[0] = true;
                            if (completedCount[0] == totalDrivers) {
                                listener.onError("Error processing notifications: " + e.getMessage());
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> listener.onError("Error getting drivers: " + e.getMessage()));
    }
}
