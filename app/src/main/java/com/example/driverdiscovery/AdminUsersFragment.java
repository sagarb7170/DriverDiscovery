package com.example.driverdiscovery;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.firestore.ListenerRegistration;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.AdminUsersAdapter;
import com.example.driverdiscovery.User;
import com.example.driverdiscovery.AdminFirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class AdminUsersFragment extends Fragment {
    private RecyclerView rvUsers;
    private TextView tvNoUsers;
    private AdminUsersAdapter usersAdapter;
    private List<User> usersList;
    private ListenerRegistration usersListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_users, container, false);

        initViews(view);
        setupRecyclerView();
        loadUsers();

        return view;
    }

    private void initViews(View view) {
        rvUsers = view.findViewById(R.id.rvUsers);
        tvNoUsers = view.findViewById(R.id.tvNoUsers);
        usersList = new ArrayList<>();
    }

    private void setupRecyclerView() {
        usersAdapter = new AdminUsersAdapter(getContext(), usersList,
                new AdminUsersAdapter.OnUserActionListener() {
                    @Override
                    public void onViewUserDetails(User user) {
                        showUserDetailsDialog(user);
                    }
                });

        rvUsers.setLayoutManager(new LinearLayoutManager(getContext()));
        rvUsers.setAdapter(usersAdapter);
    }

    private void loadUsers() {
        tvNoUsers.setText("Loading users...");

        usersListener = AdminFirebaseHelper.getAllUsers(new AdminFirebaseHelper.OnListLoadListener<User>() {
            @Override
            public void onSuccess(List<User> users) {
                usersList.clear();
                usersList.addAll(users);
                usersAdapter.notifyDataSetChanged();

                if (users.isEmpty()) {
                    rvUsers.setVisibility(View.GONE);
                    tvNoUsers.setVisibility(View.VISIBLE);
                    tvNoUsers.setText("No users found");
                } else {
                    rvUsers.setVisibility(View.VISIBLE);
                    tvNoUsers.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                tvNoUsers.setText("Error loading users: " + error);
                Toast.makeText(getContext(), "Error loading users: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showUserDetailsDialog(User user) {
        androidx.appcompat.app.AlertDialog.Builder builder =
                new androidx.appcompat.app.AlertDialog.Builder(getContext());

        String details = "Name: " + (user.getName() != null ? user.getName() : "Not provided") + "\\n" +
                "Email: " + (user.getEmail() != null ? user.getEmail() : "Not provided") + "\\n" +
                "Phone: " + (user.getPhoneNumber() != null ? user.getPhoneNumber() : "Not provided") + "\\n" +
                "Last Location Update: " +
                (user.getLastLocationUpdate() > 0 ?
                        new java.text.SimpleDateFormat("MMM dd, yyyy HH:mm", java.util.Locale.getDefault())
                                .format(new java.util.Date(user.getLastLocationUpdate())) : "Never");

        builder.setTitle("User Details")
                .setMessage(details)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (usersListener != null) {
            usersListener.remove();
        }
    }
}