package com.example.bloodbank.adapters;

import android.content.Context;
import android.content.Intent;
import android.location.Location;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bloodbank.R;
import com.example.bloodbank.models.BloodBank;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for Blood Bank list with modern UI
 */
public class BloodBankAdapter extends RecyclerView.Adapter<BloodBankAdapter.ViewHolder> {
    
    private Context context;
    private List<BloodBank> bloodBanks;
    private Location userLocation;
    
    public BloodBankAdapter(Context context, List<BloodBank> bloodBanks, Location userLocation) {
        this.context = context;
        this.bloodBanks = bloodBanks;
        this.userLocation = userLocation;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_blood_bank, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BloodBank bank = bloodBanks.get(position);
        
        holder.tvBankName.setText(bank.getName());
        holder.tvAddress.setText(bank.getAddress());
        holder.tvPhone.setText(bank.getPhoneNumber());
        
        // Distance
        if (bank.getDistance() > 0) {
            holder.tvDistance.setText(String.format(Locale.getDefault(), "%.1f km away", bank.getDistance()));
        } else {
            holder.tvDistance.setText("Distance unknown");
        }
        
        // Status
        String status = bank.getStatus() != null ? bank.getStatus() : "OPEN";
        holder.tvStatus.setText(status);
        if ("OPEN".equals(status)) {
            holder.tvStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.success_green));
        } else {
            holder.tvStatus.setBackgroundColor(ContextCompat.getColor(context, R.color.text_secondary));
        }
        
        // Blood groups
        holder.chipGroupBloodTypes.removeAllViews();
        if (bank.getAvailableBloodGroups() != null) {
            for (String bloodGroup : bank.getAvailableBloodGroups()) {
                Chip chip = new Chip(context);
                chip.setText(bloodGroup);
                chip.setTextColor(ContextCompat.getColor(context, R.color.white));
                chip.setChipBackgroundColorResource(R.color.blood_red);
                chip.setClickable(false);
                holder.chipGroupBloodTypes.addView(chip);
            }
        }
        
        // Call button
        holder.btnCall.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + bank.getPhoneNumber()));
            context.startActivity(callIntent);
        });
        
        // Directions button
        holder.btnDirections.setOnClickListener(v -> {
            String uri = "geo:0,0?q=" + Uri.encode(bank.getAddress());
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            mapIntent.setPackage("com.google.android.apps.maps");
            context.startActivity(mapIntent);
        });
    }
    
    @Override
    public int getItemCount() {
        return bloodBanks.size();
    }
    
    public void updateLocation(Location location) {
        this.userLocation = location;
        notifyDataSetChanged();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBankName, tvDistance, tvAddress, tvPhone, tvStatus;
        ChipGroup chipGroupBloodTypes;
        MaterialButton btnCall, btnDirections;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBankName = itemView.findViewById(R.id.tvBankName);
            tvDistance = itemView.findViewById(R.id.tvDistance);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            chipGroupBloodTypes = itemView.findViewById(R.id.chipGroupBloodTypes);
            btnCall = itemView.findViewById(R.id.btnCall);
            btnDirections = itemView.findViewById(R.id.btnDirections);
        }
    }
}
