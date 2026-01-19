package com.example.driverdiscovery;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.driverdiscovery.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class UserBookingsAdapter extends RecyclerView.Adapter<UserBookingsAdapter.BookingViewHolder> {

    private Context context;
    private List<BookingRequest> bookings;
    private OnBookingActionListener listener;

    public interface OnBookingActionListener {
        void onRateDriver(BookingRequest request);
        void onViewBookingDetails(BookingRequest request);
        void onTrackDriver(BookingRequest request);
    }

    public UserBookingsAdapter(Context context, List<BookingRequest> bookings, OnBookingActionListener listener) {
        this.context = context;
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user_booking, parent, false);
        return new BookingViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        BookingRequest booking = bookings.get(position);

        holder.tvBookingId.setText("Booking #" + booking.getRequestId().substring(0, 8) + "...");
        holder.tvPickupAddress.setText("Pickup: " + booking.getPickupAddress());
        holder.tvDropAddress.setText("Drop: " + booking.getDropAddress());

        // Format booking time
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        holder.tvBookingTime.setText("Booked: " + sdf.format(new Date(booking.getRequestTime())));

        // Status with color and button visibility
        String status = booking.getStatus();
        holder.tvStatus.setText(status);

        switch (status) {
            case "PENDING":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
                holder.btnRate.setVisibility(View.GONE);
                holder.btnTrackDriver.setVisibility(View.GONE);
                break;
            case "ACCEPTED":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
                holder.btnRate.setVisibility(View.VISIBLE);
                holder.btnTrackDriver.setVisibility(View.VISIBLE); // Show Track Driver
                break;
            case "REJECTED":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
                holder.btnRate.setVisibility(View.GONE);
                holder.btnTrackDriver.setVisibility(View.GONE);
                break;
            case "COMPLETED":
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_blue_dark));
                holder.btnRate.setVisibility(View.VISIBLE);
                holder.btnTrackDriver.setVisibility(View.GONE); // Completed, hide tracking
                break;
            default:
                holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
                holder.btnRate.setVisibility(View.GONE);
                holder.btnTrackDriver.setVisibility(View.GONE);
                break;
        }

        // tracking in user side
        if ("ACCEPTED".equals(booking.getStatus()) || "PICKED_UP".equals(booking.getStatus())) {
            holder.btnTrackDriver.setVisibility(View.VISIBLE);
        } else {
            holder.btnTrackDriver.setVisibility(View.GONE);
        }


        // Distance
        if (booking.getEstimatedDistance() > 0) {
            holder.tvDistance.setText(String.format(Locale.getDefault(),
                    "Distance: %.2f km", booking.getEstimatedDistance()));
        } else {
            holder.tvDistance.setText("Distance: N/A");
        }

        // Click listeners
        holder.btnRate.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRateDriver(booking);
            }
        });

        holder.btnTrackDriver.setOnClickListener(v -> {
            if (listener != null) {
                listener.onTrackDriver(booking);
            }
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewBookingDetails(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookingId, tvPickupAddress, tvDropAddress, tvBookingTime, tvStatus, tvDistance;
        Button btnRate, btnTrackDriver;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);

            tvBookingId = itemView.findViewById(R.id.tvBookingId);
            tvPickupAddress = itemView.findViewById(R.id.tvPickupAddress);
            tvDropAddress = itemView.findViewById(R.id.tvDropAddress);
            tvBookingTime = itemView.findViewById(R.id.tvBookingTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            btnRate = itemView.findViewById(R.id.btnRate);
            btnTrackDriver = itemView.findViewById(R.id.btnTrackDriver); // New Track button
            btnTrackDriver.setVisibility(View.GONE); // Hidden by default
        }
    }
}
