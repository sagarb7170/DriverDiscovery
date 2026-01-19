package com.example.driverdiscovery;

import android.app.AlertDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class DriversAdapter extends RecyclerView.Adapter<DriversAdapter.DriverViewHolder> {
    private Context context;
    private List<Driver> drivers;
    private OnDriverActionListener listener;

    public interface OnDriverActionListener {
        double getUserLatitude();
        double getUserLongitude();
        String getUserName();
        String getUserPhone();
    }

    public DriversAdapter(Context context, List<Driver> drivers, OnDriverActionListener listener) {
        this.context = context;
        this.drivers = drivers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DriverViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_driver, parent, false);
        return new DriverViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DriverViewHolder holder, int position) {
        Driver driver = drivers.get(position);

        holder.tvDriverName.setText(driver.getName());
        holder.tvDriverPhone.setText(driver.getPhoneNumber());
        holder.tvHourlyRate.setText("₹" + driver.getHourlyRate() + "/hour");

        // Calculate distance from user
        double userLat = listener.getUserLatitude();
        double userLng = listener.getUserLongitude();
        double distance = LocationHelper.calculateDistance(
                userLat, userLng,
                driver.getLatitude(), driver.getLongitude()
        );

        holder.tvDistance.setText(String.format(Locale.getDefault(), "%.2f km away", distance));

        // Online status
        if (driver.isOnline()) {
            holder.tvStatus.setText("Online");
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else {
            holder.tvStatus.setText("Offline");
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }

        // Book button → open booking dialog
        holder.btnBook.setOnClickListener(v -> showBookingDialog(driver));

        // Clicking item → show details
        holder.itemView.setOnClickListener(v -> showDriverDetailsDialog(driver));
    }

    @Override
    public int getItemCount() {
        return drivers.size();
    }

    static class DriverViewHolder extends RecyclerView.ViewHolder {
        TextView tvDriverName, tvDriverPhone, tvHourlyRate, tvDistance, tvStatus;
        Button btnBook;

        public DriverViewHolder(@NonNull View itemView) {
            super(itemView);

            tvDriverName = itemView.findViewById(R.id.tvDriverName);
            tvDriverPhone = itemView.findViewById(R.id.tvDriverPhone);
            tvHourlyRate = itemView.findViewById(R.id.tvHourlyRate);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnBook = itemView.findViewById(R.id.btnBook);
        }
    }

    // Show booking dialog
    private void showBookingDialog(Driver driver) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_booking, null);
        EditText etPickup = dialogView.findViewById(R.id.etPickup);
        EditText etDrop = dialogView.findViewById(R.id.etDrop);

        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle("Book Driver")
                .setView(dialogView)
                .setPositiveButton("Confirm", null)
                .setNegativeButton("Cancel", (d, w) -> d.dismiss())
                .create();

        dialog.setOnShowListener(dlg -> {
            Button btnConfirm = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnConfirm.setOnClickListener(v -> {
                String pickup = etPickup.getText().toString().trim();
                String drop = etDrop.getText().toString().trim();

                if (TextUtils.isEmpty(pickup) || TextUtils.isEmpty(drop)) {
                    Toast.makeText(context, "Enter pickup & destination", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Create BookingRequest object
                String requestId = UUID.randomUUID().toString();
                String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
                BookingRequest booking = new BookingRequest(
                        requestId,
                        userId,
                        listener.getUserName(),
                        listener.getUserPhone(),
                        listener.getUserLatitude(),
                        listener.getUserLongitude(),
                        pickup,
                        drop,
                        driver.getLatitude(),
                        driver.getLongitude()
                );
                booking.setDriverId(driver.getDriverId());

                // Save to Firestore
                FirebaseFirestore.getInstance()
                        .collection("bookings")
                        .document(requestId)
                        .set(booking.toMap())
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Booking sent to driver", Toast.LENGTH_SHORT).show();
                            dialog.dismiss();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(context, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            });
        });

        dialog.show();
    }

    // Show driver details dialog
    private void showDriverDetailsDialog(Driver driver) {
        String details = "Name: " + driver.getName() +
                "\nPhone: " + driver.getPhoneNumber() +
                "\nRate: ₹" + driver.getHourlyRate() + "/hour";

        new AlertDialog.Builder(context)
                .setTitle("Driver Details")
                .setMessage(details)
                .setPositiveButton("OK", null)
                .show();
    }
}
