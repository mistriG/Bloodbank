package com.example.bloodbank.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbank.R;
import com.example.bloodbank.models.DonationHistory;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for displaying donation history records
 */
public class DonationHistoryAdapter extends RecyclerView.Adapter<DonationHistoryAdapter.ViewHolder> {
    private List<DonationHistory> donationHistoryList = new ArrayList<>();
    private OnDonationClickListener listener;

    public interface OnDonationClickListener {
        void onDonationClick(DonationHistory donation);
    }

    public DonationHistoryAdapter(OnDonationClickListener listener) {
        this.listener = listener;
    }

    public void setDonationHistory(List<DonationHistory> donationHistoryList) {
        this.donationHistoryList = donationHistoryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donation_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DonationHistory donation = donationHistoryList.get(position);

        holder.tvBloodBankName.setText(donation.getBloodBankName() != null ? 
                donation.getBloodBankName() : "Blood Bank");
        holder.tvLocation.setText(donation.getLocation() != null ? 
                donation.getLocation() : "Location not specified");
        
        // Format date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        if (donation.getDonationDate() != null) {
            holder.tvDonationDate.setText(sdf.format(donation.getDonationDate()));
        } else {
            holder.tvDonationDate.setText("Date not specified");
        }
        
        holder.tvUnits.setText(String.valueOf(donation.getUnitsdonated()));

        // Item click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDonationClick(donation);
            }
        });
    }

    @Override
    public int getItemCount() {
        return donationHistoryList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBloodBankName, tvLocation, tvDonationDate, tvUnits;

        ViewHolder(View itemView) {
            super(itemView);
            tvBloodBankName = itemView.findViewById(R.id.tvBloodBankName);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvDonationDate = itemView.findViewById(R.id.tvDonationDate);
            tvUnits = itemView.findViewById(R.id.tvUnits);
        }
    }
}
