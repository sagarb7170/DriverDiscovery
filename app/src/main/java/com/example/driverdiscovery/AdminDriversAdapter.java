package com.example.driverdiscovery;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.driverdiscovery.R;
import com.example.driverdiscovery.Driver;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminDriversAdapter extends RecyclerView.Adapter<AdminDriversAdapter.DriverViewHolder> {
    private Context context;
    private List<Driver> drivers;
    private OnDriverActionListener listener;

    public interface OnDriverActionListener {
        void onApproveDriver(Driver driver);
        void onRejectDriver(Driver driver);
        void onViewDriverDetails(Driver driver);
    }

    public AdminDriversAdapter(Context context, List<Driver> drivers, OnDriverActionListener listener) {
        this.context = context;
        this.drivers = drivers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DriverViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_driver, parent, false);
        return new DriverViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DriverViewHolder holder, int position) {
        Driver driver = drivers.get(position);

        holder.tvDriverName.setText(driver.getName());
        holder.tvDriverEmail.setText(driver.getEmail());
        holder.tvDriverPhone.setText(driver.getPhoneNumber());
        holder.tvHourlyRate.setText("₹" + driver.getHourlyRate() + "/hour");

        // Status
        String status = driver.getVerificationStatus();
        holder.tvStatus.setText(status);

        switch (status) {
            case "PENDING":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
                holder.btnApprove.setVisibility(View.VISIBLE);
                holder.btnReject.setVisibility(View.VISIBLE);
                break;
            case "APPROVED":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
                holder.btnApprove.setVisibility(View.GONE);
                holder.btnReject.setVisibility(View.GONE);
                break;
            case "REJECTED":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
                holder.btnApprove.setVisibility(View.VISIBLE);
                holder.btnReject.setVisibility(View.GONE);
                break;
            default:
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
                holder.btnApprove.setVisibility(View.VISIBLE);
                holder.btnReject.setVisibility(View.VISIBLE);
                break;
        }

        // Online status
        if (driver.isOnline()) {
            holder.tvOnlineStatus.setText("ONLINE");
            holder.tvOnlineStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.tvOnlineStatus.setText("OFFLINE");
            holder.tvOnlineStatus.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
        }

        // Signup time
        if (driver.getSignupTime() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            holder.tvSignupDate.setText("Joined: " + sdf.format(new Date(driver.getSignupTime())));
        } else {
            holder.tvSignupDate.setText("Joined: Recently");
        }

        // Click listeners
        holder.btnApprove.setOnClickListener(v -> {
            if (listener != null) {
                listener.onApproveDriver(driver);
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRejectDriver(driver);
            }
        });

        holder.btnViewDetails.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDriverDetails(driver);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDriverDetails(driver);
            }
        });
    }

    @Override
    public int getItemCount() {
        return drivers.size();
    }

    static class DriverViewHolder extends RecyclerView.ViewHolder {
        TextView tvDriverName, tvDriverEmail, tvDriverPhone, tvHourlyRate, tvStatus, tvOnlineStatus, tvSignupDate;
        Button btnApprove, btnReject, btnViewDetails;

        public DriverViewHolder(@NonNull View itemView) {
            super(itemView);

            tvDriverName = itemView.findViewById(R.id.tvDriverName);
            tvDriverEmail = itemView.findViewById(R.id.tvDriverEmail);
            tvDriverPhone = itemView.findViewById(R.id.tvDriverPhone);
            tvHourlyRate = itemView.findViewById(R.id.tvHourlyRate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvOnlineStatus = itemView.findViewById(R.id.tvOnlineStatus);
            tvSignupDate = itemView.findViewById(R.id.tvSignupDate);
            btnApprove = itemView.findViewById(R.id.btnApprove);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }
    }
}