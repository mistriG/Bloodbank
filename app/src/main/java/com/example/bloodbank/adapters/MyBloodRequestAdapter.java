package com.example.bloodbank.adapters;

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
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Adapter for displaying user's own blood requests with acceptance counts
 */
public class MyBloodRequestAdapter extends RecyclerView.Adapter<MyBloodRequestAdapter.ViewHolder> {
    private List<BloodRequest> bloodRequests = new ArrayList<>();
    private Map<String, Integer> acceptanceCounts = new HashMap<>();
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onRequestClick(BloodRequest request);
        void onViewDonorsClick(BloodRequest request);
    }

    public MyBloodRequestAdapter(OnRequestActionListener listener) {
        this.listener = listener;
    }

    public void setBloodRequests(List<BloodRequest> bloodRequests) {
        this.bloodRequests = bloodRequests;
        notifyDataSetChanged();
    }

    public void setAcceptanceCounts(Map<String, Integer> counts) {
        this.acceptanceCounts = counts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_blood_request, parent, false);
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
        switch (request.getUrgencyLevel() != null ? request.getUrgencyLevel() : "NORMAL") {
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

        // Set status
        holder.tvStatus.setText(request.getStatus());
        int statusColor;
        switch (request.getStatus() != null ? request.getStatus() : "ACTIVE") {
            case "ACTIVE":
                statusColor = holder.itemView.getContext().getColor(R.color.status_active);
                break;
            case "FULFILLED":
                statusColor = holder.itemView.getContext().getColor(R.color.status_pending);
                break;
            default:
                statusColor = holder.itemView.getContext().getColor(android.R.color.darker_gray);
                break;
        }
        holder.tvStatus.setBackgroundColor(statusColor);

        // Format date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        String dateStr = sdf.format(request.getRequestDate() != null ? 
                request.getRequestDate() : new Date());
        holder.tvDate.setText("Posted on " + dateStr);

        // Set acceptance count
        int count = acceptanceCounts.getOrDefault(request.getRequestId(), 0);
        if (count > 0) {
            holder.tvAcceptanceCount.setText(count + " donor" + (count > 1 ? "s" : "") + " accepted");
            holder.acceptanceLayout.setVisibility(View.VISIBLE);
        } else {
            holder.tvAcceptanceCount.setText("No donors yet");
            holder.acceptanceLayout.setVisibility(View.VISIBLE);
        }

        // View donors button
        holder.btnViewDonors.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewDonorsClick(request);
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

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBloodGroup, tvPatientName, tvHospitalName, tvLocation, tvUrgency;
        TextView tvStatus, tvDate, tvAcceptanceCount;
        MaterialButton btnViewDonors;
        View acceptanceLayout;

        ViewHolder(View itemView) {
            super(itemView);
            tvBloodGroup = itemView.findViewById(R.id.tvBloodGroup);
            tvPatientName = itemView.findViewById(R.id.tvPatientName);
            tvHospitalName = itemView.findViewById(R.id.tvHospitalName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvUrgency = itemView.findViewById(R.id.tvUrgency);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvAcceptanceCount = itemView.findViewById(R.id.tvAcceptanceCount);
            btnViewDonors = itemView.findViewById(R.id.btnViewDonors);
            acceptanceLayout = itemView.findViewById(R.id.acceptanceLayout);
        }
    }
}
