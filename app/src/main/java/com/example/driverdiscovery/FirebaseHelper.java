package com.example.driverdiscovery;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.example.driverdiscovery.Driver;
import com.example.driverdiscovery.BookingRequest;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

public class FirebaseHelper {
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

    // Driver Operations
    public static void saveDriver(Driver driver, OnDataLoadListener<Void> listener) {
        db.collection("drivers")
                .document(driver.getDriverId())
                .set(driver.toMap())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static void getDriver(String driverId, OnDataLoadListener<Driver> listener) {
        db.collection("drivers")
                .document(driverId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Driver driver = documentSnapshot.toObject(Driver.class);
                        listener.onSuccess(driver);
                    } else {
                        listener.onError("Driver not found");
                    }
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static void updateDriverStatus(String driverId, boolean isOnline,
                                          double latitude, double longitude,
                                          OnDataLoadListener<Void> listener) {
        db.collection("drivers")
                .document(driverId)
                .update("isOnline", isOnline,
                        "latitude", latitude,
                        "longitude", longitude,
                        "lastLocationUpdate", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static void updateDriverProfile(String driverId, String name, String phoneNumber,
                                           double hourlyRate, OnDataLoadListener<Void> listener) {
        db.collection("drivers")
                .document(driverId)
                .update("name", name,
                        "phoneNumber", phoneNumber,
                        "hourlyRate", hourlyRate)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // Request Operations
    public static ListenerRegistration listenToPendingRequests(
            String driverId,
            OnListLoadListener<BookingRequest> listener) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        // ✅ Filter only this driver's bookings
        return db.collection("bookings")
                .whereEqualTo("driverId", driverId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError(error.getMessage());
                        return;
                    }

                    List<BookingRequest> requests = new ArrayList<>();
                    if (value != null) {
                        for (DocumentSnapshot doc : value.getDocuments()) {
                            BookingRequest request = doc.toObject(BookingRequest.class);
                            if (request != null && "PENDING".equalsIgnoreCase(request.getStatus())) {
                                requests.add(request);
                            }
                        }

                        // ✅ Sort manually by requestTime (DESC)
                        requests.sort((a, b) -> Long.compare(b.getRequestTime(), a.getRequestTime()));
                    }

                    listener.onSuccess(requests);
                });
    }
    

    public static void updateRequestStatus(String requestId, String status, String driverId,
                                           OnDataLoadListener<Void> listener) {
        db.collection("bookings")
                .document(requestId)
                .update("status", status, "driverId", driverId)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // Authentication
    public static void createDriverAccount(String email, String password,
                                           OnDataLoadListener<String> listener) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = auth.getCurrentUser().getUid();
                        listener.onSuccess(userId);
                    } else {
                        listener.onError(task.getException().getMessage());
                    }
                });
    }

    public static void sendPasswordReset(String email, OnDataLoadListener<String> listener) {
        FirebaseAuth.getInstance()
                .sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> listener.onSuccess("Email Sent"))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }


    public static void signInDriver(String email, String password,
                                    OnDataLoadListener<String> listener) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String userId = auth.getCurrentUser().getUid();
                        listener.onSuccess(userId);
                    } else {
                        listener.onError(task.getException().getMessage());
                    }
                });
    }



    // Authentication
    public static void createUserAccount(String email, String password, OnDataLoadListener<String> listener) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && auth.getCurrentUser() != null) {
                        String userId = auth.getCurrentUser().getUid();
                        listener.onSuccess(userId);
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                        listener.onError(error);
                    }
                });
    }

    public static void signInUser(String email, String password, OnDataLoadListener<String> listener) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && auth.getCurrentUser() != null) {
                        String userId = auth.getCurrentUser().getUid();
                        listener.onSuccess(userId);
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Login failed";
                        listener.onError(error);
                    }
                });
    }

    public static String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public static void signOut() {
        auth.signOut();
    }

    // User Operations
    public static void saveUser(User user, OnDataLoadListener<Void> listener) {
        if (user.getUserId() == null || user.getUserId().isEmpty()) {
            listener.onError("User ID is required");
            return;
        }

        db.collection("users")
                .document(user.getUserId())
                .set(user.toMap())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static void getUser(String userId, OnDataLoadListener<User> listener) {
        if (userId == null || userId.isEmpty()) {
            listener.onError("User ID is required");
            return;
        }

        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null) {
                            listener.onSuccess(user);
                        } else {
                            listener.onError("Failed to parse user data");
                        }
                    } else {
                        listener.onError("User not found");
                    }
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static void updateUserLocation(String userId, double latitude, double longitude, OnDataLoadListener<Void> listener) {
        if (userId == null || userId.isEmpty()) {
            listener.onError("User ID is required");
            return;
        }

        db.collection("users")
                .document(userId)
                .update("latitude", latitude,
                        "longitude", longitude,
                        "lastLocationUpdate", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static void updateUserProfile(String userId, String name, String phoneNumber, OnDataLoadListener<Void> listener) {
        if (userId == null || userId.isEmpty()) {
            listener.onError("User ID is required");
            return;
        }

        db.collection("users")
                .document(userId)
                .update("name", name, "phoneNumber", phoneNumber)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // Driver Operations - FIXED to show only online drivers
    public static ListenerRegistration getOnlineDrivers(OnListLoadListener<Driver> listener) {
        return db.collection("drivers")
                .whereEqualTo("isOnline", true)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError("Error loading drivers: " + error.getMessage());
                        return;
                    }

                    List<Driver> drivers = new ArrayList<>();
                    if (value != null && !value.isEmpty()) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                            try {
                                Driver driver = doc.toObject(Driver.class);
                                if (driver != null && driver.isOnline()) {
                                    // Ensure driver has valid location
                                    if (driver.getLatitude() != 0.0 && driver.getLongitude() != 0.0) {
                                        drivers.add(driver);
                                    }
                                }
                            } catch (Exception e) {
                                // Skip invalid driver data
                            }
                        }
                    }
                    listener.onSuccess(drivers);
                });
    }

    // Booking Operations
    public static void createBookingRequest(BookingRequest request, OnDataLoadListener<Void> listener) {
        if (request.getRequestId() == null || request.getRequestId().isEmpty()) {
            listener.onError("Request ID is required");
            return;
        }

        db.collection("bookings")
                .document(request.getRequestId())
                .set(request.toMap())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static ListenerRegistration listenToUserBookings(String userId, OnListLoadListener<BookingRequest> listener) {
        if (userId == null || userId.isEmpty()) {
            listener.onError("User ID is required");
            return null;
        }

        return db.collection("bookings")
                .whereEqualTo("userId", userId)
                .orderBy("requestTime", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        listener.onError(e.getMessage());
                        return;
                    }

                    List<BookingRequest> bookings = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            BookingRequest booking = doc.toObject(BookingRequest.class);
                            if (booking != null) {
                                bookings.add(booking);
                            }
                        }
                    }
                    listener.onSuccess(bookings);
                });
    }

    // Rating Operations
    public static void saveRating(Rating rating, OnDataLoadListener<Void> listener) {
        if (rating.getRatingId() == null || rating.getRatingId().isEmpty()) {
            listener.onError("Rating ID is required");
            return;
        }

        db.collection("ratings")
                .document(rating.getRatingId())
                .set(rating.toMap())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // Notification Operations
    public static void saveNotification(Notification notification, OnDataLoadListener<Void> listener) {
        if (notification.getNotificationId() == null || notification.getNotificationId().isEmpty()) {
            listener.onError("Notification ID is required");
            return;
        }

        db.collection("notifications")
                .document(notification.getNotificationId())
                .set(notification.toMap())
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    public static ListenerRegistration listenToUserNotifications(String userId, OnListLoadListener<Notification> listener) {
        if (userId == null || userId.isEmpty()) {
            listener.onError("User ID is required");
            return null;
        }

        return db.collection("notifications")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        listener.onError("Error loading notifications: " + error.getMessage());
                        return;
                    }

                    List<Notification> notifications = new ArrayList<>();
                    if (value != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : value.getDocuments()) {
                            try {
                                Notification notification = doc.toObject(Notification.class);
                                if (notification != null) {
                                    notifications.add(notification);
                                }
                            } catch (Exception e) {
                                // Skip invalid notification data
                            }
                        }
                    }
                    listener.onSuccess(notifications);
                });
    }

    public static void markNotificationAsRead(String notificationId, OnDataLoadListener<Void> listener) {
        if (notificationId == null || notificationId.isEmpty()) {
            listener.onError("Notification ID is required");
            return;
        }

        db.collection("notifications")
                .document(notificationId)
                .update("isRead", true)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }



    /**
     * Get driver verification status
     */
    public static void getDriverVerificationStatus(String driverId, OnDataLoadListener<String> listener) {
        db.collection("drivers").document(driverId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String status = documentSnapshot.getString("verificationStatus");
                        if (status == null) {
                            status = "PENDING"; // Default status
                        }
                        listener.onSuccess(status);
                    } else {
                        listener.onError("Driver not found");
                    }
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    /**
     * Get driver information
     */
    public static void getDriverInfo(String driverId, OnDataLoadListener<Driver> listener) {
        db.collection("drivers").document(driverId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Driver driver = documentSnapshot.toObject(Driver.class);
                        if (driver != null) {
                            driver.setDriverId(documentSnapshot.getId());
                            listener.onSuccess(driver);
                        } else {
                            listener.onError("Failed to parse driver data");
                        }
                    } else {
                        listener.onError("Driver not found");
                    }
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    /**
     * Update driver verification status (Admin use)
     */
    public static void updateDriverVerificationStatus(String driverId, String status, OnDataLoadListener<Void> listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("verificationStatus", status);
        updates.put("verificationDate", System.currentTimeMillis());

        db.collection("drivers").document(driverId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onSuccess(null))
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    /**
     * Get all drivers for admin (with real-time updates)
     */
    public static ListenerRegistration listenToAllDrivers(OnListLoadListener<Driver> listener) {
        return db.collection("drivers")
                .orderBy("signupTime", Query.Direction.DESCENDING)
                .addSnapshotListener((queryDocumentSnapshots, e) -> {
                    if (e != null) {
                        listener.onError(e.getMessage());
                        return;
                    }

                    List<Driver> drivers = new ArrayList<>();
                    if (queryDocumentSnapshots != null) {
                        for (DocumentSnapshot document : queryDocumentSnapshots.getDocuments()) {
                            Driver driver = document.toObject(Driver.class);
                            if (driver != null) {
                                driver.setDriverId(document.getId());
                                drivers.add(driver);
                            }
                        }
                    }
                    listener.onSuccess(drivers);
                });
    }
}