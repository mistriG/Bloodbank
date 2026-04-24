package com.example.bloodbank.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bloodbank.R;
import com.example.bloodbank.models.Donor;
import com.google.android.material.button.MaterialButton;
import java.util.List;

/**
 * Adapter for Donor list with modern UI and contact options
 */
public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.ViewHolder> {
    
    private Context context;
    private List<Donor> donors;
    
    public DonorAdapter(Context context, List<Donor> donors) {
        this.context = context;
        this.donors = donors;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_donor, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Donor donor = donors.get(position);
        
        holder.tvDonorName.setText(donor.getName());
        holder.tvBloodGroup.setText(donor.getBloodGroup());
        holder.tvLocation.setText(donor.getLocation());
        
        String lastDonation = donor.getLastDonation();
        if (lastDonation != null && !lastDonation.isEmpty()) {
            holder.tvLastDonation.setText("Last donated: " + lastDonation);
        } else {
            holder.tvLastDonation.setText("Last donation: Not recorded");
        }
        
        // Set blood group badge color
        holder.tvBloodGroup.setBackgroundColor(ContextCompat.getColor(context, R.color.blood_red));
        
        // Contact button
        holder.btnContact.setOnClickListener(v -> {
            Intent callIntent = new Intent(Intent.ACTION_DIAL);
            callIntent.setData(Uri.parse("tel:" + donor.getPhoneNumber()));
            context.startActivity(callIntent);
        });
        
        // WhatsApp button
        holder.btnWhatsApp.setOnClickListener(v -> {
            try {
                String message = "Hi " + donor.getName() + 
                    ", I found your contact through Blood Bank app. I need " + 
                    donor.getBloodGroup() + " blood. Can you help?";
                String phoneNumber = donor.getPhoneNumber().replaceAll("[^0-9]", "");
                
                Intent whatsappIntent = new Intent(Intent.ACTION_VIEW);
                whatsappIntent.setData(Uri.parse("https://wa.me/" + phoneNumber + "?text=" + 
                    Uri.encode(message)));
                context.startActivity(whatsappIntent);
            } catch (Exception e) {
                Intent smsIntent = new Intent(Intent.ACTION_VIEW);
                smsIntent.setData(Uri.parse("sms:" + donor.getPhoneNumber()));
                context.startActivity(smsIntent);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return donors.size();
    }
    
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDonorName, tvBloodGroup, tvLocation, tvLastDonation;
        MaterialButton btnContact, btnWhatsApp;
        
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDonorName = itemView.findViewById(R.id.tvDonorName);
            tvBloodGroup = itemView.findViewById(R.id.tvBloodGroup);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvLastDonation = itemView.findViewById(R.id.tvLastDonation);
            btnContact = itemView.findViewById(R.id.btnContact);
            btnWhatsApp = itemView.findViewById(R.id.btnWhatsApp);
        }
    }
}
