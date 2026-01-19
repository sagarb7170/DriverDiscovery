package com.example.driverdiscovery;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RequestsAdapter extends RecyclerView.Adapter<RequestsAdapter.RequestViewHolder> {
    private Context context;
    private List<BookingRequest> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onAcceptRequest(BookingRequest request);
        void onRejectRequest(BookingRequest request);
        double getDriverLatitude();
        double getDriverLongitude();
    }

    public RequestsAdapter(Context context, List<BookingRequest> requests, OnRequestActionListener listener) {
        this.context = context;
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        BookingRequest request = requests.get(position);

        // Basic user info
        holder.tvUserName.setText(request.getUserName());
        holder.tvUserPhone.setText(request.getUserPhone());

        // Pickup & Drop
        holder.tvPickupAddress.setText("Pickup: " + request.getPickupAddress());
        holder.tvDropAddress.setText("Drop: " + request.getDropAddress());

        // Request time
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        holder.tvRequestTime.setText("Requested: " + sdf.format(new Date(request.getRequestTime())));

        // Distance calculation
        double driverLat = listener.getDriverLatitude();
        double driverLng = listener.getDriverLongitude();
        double distance = LocationHelper.calculateDistance(
                driverLat, driverLng,
                request.getUserLatitude(), request.getUserLongitude()
        );
        holder.tvDistance.setText(String.format(Locale.getDefault(), "Distance: %.2f km", distance));

        // Live location link
        String mapsUrl = "https://www.google.com/maps?q=" + request.getUserLatitude() + "," + request.getUserLongitude();
        holder.tvLiveLocation.setText("View Live Location");
        holder.tvLiveLocation.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl));
            intent.setPackage("com.google.android.apps.maps");
            context.startActivity(intent);
        });

        // Button clicks
        holder.btnAccept.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAcceptRequest(request);
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRejectRequest(request);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserPhone, tvPickupAddress, tvDropAddress,
                tvRequestTime, tvDistance, tvLiveLocation;
        Button btnAccept, btnReject;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);

            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);
            tvPickupAddress = itemView.findViewById(R.id.tvPickupAddress);
            tvDropAddress = itemView.findViewById(R.id.tvDropAddress);
            tvRequestTime = itemView.findViewById(R.id.tvRequestTime);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvLiveLocation = itemView.findViewById(R.id.tvLiveLocation); // 🔹 New TextView
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
        }
    }
}
