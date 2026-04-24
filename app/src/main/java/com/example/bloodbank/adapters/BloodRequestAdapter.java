package com.example.bloodbank.adapters;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbank.R;
import com.example.bloodbank.models.BloodRequest;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying blood requests
 */
public class BloodRequestAdapter extends RecyclerView.Adapter<BloodRequestAdapter.ViewHolder> {
    private List<BloodRequest> bloodRequests = new ArrayList<>();
    private OnRequestClickListener listener;
    private double userLatitude = 0;
    private double userLongitude = 0;

    public interface OnRequestClickListener {
        void onRequestClick(BloodRequest request);
    }

    public BloodRequestAdapter(OnRequestClickListener listener) {
        this.listener = listener;
    }

    public void setBloodRequests(List<BloodRequest> bloodRequests) {
        this.bloodRequests = bloodRequests;
        notifyDataSetChanged();
    }
    
    public void setUserLocation(double latitude, double longitude) {
        this.userLatitude = latitude;
        this.userLongitude = longitude;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blood_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BloodRequest request = bloodRequests.get(position);

        holder.tvBloodGroup.setText(request.getBloodGroup());
        holder.tvPatientName.setText(request.getPatientName());
        holder.tvHospitalName.setText(request.getHospitalName());
        holder.tvLocation.setText(request.getCity() + ", " + request.getState());
        holder.tvUrgency.setText(request.getUrgencyLevel());

        // Set urgency color
        int urgencyColor;
        switch (request.getUrgencyLevel()) {
            case "CRITICAL":
                urgencyColor = R.color.status_urgent;
                break;
            case "URGENT":
                urgencyColor = R.color.status_pending;
                break;
            default:
                urgencyColor = R.color.status_active;
                break;
        }
        holder.tvUrgency.setBackgroundColor(
                holder.itemView.getContext().getColor(urgencyColor));

        // Format date and distance
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateStr = sdf.format(request.getRequestDate() != null ? 
                request.getRequestDate() : new Date());
        
        // Calculate and show distance if user location is available
        if (userLatitude != 0 && userLongitude != 0 && 
            request.getLatitude() != 0 && request.getLongitude() != 0) {
            double distance = calculateDistance(userLatitude, userLongitude, 
                    request.getLatitude(), request.getLongitude());
            holder.tvDate.setText(String.format(Locale.getDefault(), 
                    "%.1f km away • Posted on %s", distance, dateStr));
        } else {
            holder.tvDate.setText("Posted on " + dateStr);
        }

        // Contact button
        holder.btnContact.setOnClickListener(v -> {
            if (request.getRequestorPhone() != null && !request.getRequestorPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + request.getRequestorPhone()));
                holder.itemView.getContext().startActivity(intent);
            }
        });

        // Item click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRequestClick(request);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bloodRequests.size();
    }
    
    /**
     * Calculate distance between two points using Haversine formula
     * @return distance in kilometers
     */
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the earth in km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBloodGroup, tvPatientName, tvHospitalName, tvLocation, tvUrgency, tvDate;
        MaterialButton btnContact;

        ViewHolder(View itemView) {
            super(itemView);
            tvBloodGroup = itemView.findViewById(R.id.tvBloodGroup);
            tvPatientName = itemView.findViewById(R.id.tvPatientName);
            tvHospitalName = itemView.findViewById(R.id.tvHospitalName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvUrgency = itemView.findViewById(R.id.tvUrgency);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnContact = itemView.findViewById(R.id.btnContact);
        }
    }
}
