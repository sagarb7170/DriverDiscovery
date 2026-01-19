package com.example.driverdiscovery;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.User;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminUsersAdapter extends RecyclerView.Adapter<AdminUsersAdapter.UserViewHolder> {
    private Context context;
    private List<User> users;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onViewUserDetails(User user);
    }

    public AdminUsersAdapter(Context context, List<User> users, OnUserActionListener listener) {
        this.context = context;
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);

        holder.tvUserName.setText(user.getName() != null ? user.getName() : "Unknown User");
        holder.tvUserEmail.setText(user.getEmail() != null ? user.getEmail() : "No email");
        holder.tvUserPhone.setText(user.getPhoneNumber() != null ? user.getPhoneNumber() : "No phone");

        // Last location update
        if (user.getLastLocationUpdate() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());
            holder.tvLastSeen.setText("Last seen: " + sdf.format(new Date(user.getLastLocationUpdate())));
        } else {
            holder.tvLastSeen.setText("Last seen: Never");
        }

        // Location status
        if (user.getLatitude() != 0.0 && user.getLongitude() != 0.0) {
            holder.tvLocationStatus.setText("Location: Available");
            holder.tvLocationStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.tvLocationStatus.setText("Location: Not available");
            holder.tvLocationStatus.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
        }

        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewUserDetails(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserEmail, tvUserPhone, tvLastSeen, tvLocationStatus;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);

            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserEmail = itemView.findViewById(R.id.tvUserEmail);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);
            tvLastSeen = itemView.findViewById(R.id.tvLastSeen);
            tvLocationStatus = itemView.findViewById(R.id.tvLocationStatus);
        }
    }
}