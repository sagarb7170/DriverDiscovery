package com.example.driverdiscovery;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.ListenerRegistration;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.NotificationsAdapter;
import com.example.driverdiscovery.Notification;
import com.example.driverdiscovery.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class NotificationsFragment extends Fragment {
    private RecyclerView rvNotifications;
    private NotificationsAdapter notificationsAdapter;
    private List<Notification> notificationsList;
    private ListenerRegistration notificationsListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_notifications, container, false);

        initViews(view);
        setupRecyclerView();
        loadNotifications();

        return view;
    }

    private void initViews(View view) {
        rvNotifications = view.findViewById(R.id.rvNotifications);
        notificationsList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        notificationsAdapter = new NotificationsAdapter(getContext(), notificationsList,
                new NotificationsAdapter.OnNotificationActionListener() {
                    @Override
                    public void onNotificationClick(Notification notification) {
                        markAsRead(notification);
                    }
                });

        rvNotifications.setLayoutManager(new LinearLayoutManager(getContext()));
        rvNotifications.setAdapter(notificationsAdapter);
    }

    private void loadNotifications() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) return;

        notificationsListener = FirebaseHelper.listenToUserNotifications(userId,
                new FirebaseHelper.OnListLoadListener<Notification>() {
                    @Override
                    public void onSuccess(List<Notification> notifications) {
                        notificationsList.clear();
                        notificationsList.addAll(notifications);
                        notificationsAdapter.notifyDataSetChanged();
                    }

                    @Override
                    public void onError(String error) {

                        // 🔥 Hide Firestore index errors after index is created
                        if (error != null && error.contains("FAILED_PRECONDITION")) {
                            return; // ignore silently
                        }

                        // 🔥 Show other real errors only
                        Toast.makeText(getContext(), "Error loading notifications: " + error, Toast.LENGTH_SHORT).show();
                    }

                });
    }

    private void markAsRead(Notification notification) {
        if (!notification.isRead()) {
            FirebaseHelper.markNotificationAsRead(notification.getNotificationId(),
                    new FirebaseHelper.OnDataLoadListener<Void>() {
                        @Override
                        public void onSuccess(Void data) {
                            // Notification marked as read
                        }

                        @Override
                        public void onError(String error) {
                            // Handle error silently
                        }
                    });
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (notificationsListener != null) {
            notificationsListener.remove();
        }
    }
}
