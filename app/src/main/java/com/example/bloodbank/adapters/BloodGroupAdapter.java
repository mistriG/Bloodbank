package com.example.bloodbank.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbank.R;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

/**
 * Adapter for displaying blood group options
 */
public class BloodGroupAdapter extends RecyclerView.Adapter<BloodGroupAdapter.ViewHolder> {
    private List<String> bloodGroups;
    private OnBloodGroupClickListener listener;
    private int selectedPosition = -1;

    public interface OnBloodGroupClickListener {
        void onBloodGroupClick(String bloodGroup);
    }

    public BloodGroupAdapter(List<String> bloodGroups, OnBloodGroupClickListener listener) {
        this.bloodGroups = bloodGroups;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_blood_group, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String bloodGroup = bloodGroups.get(position);
        holder.tvBloodGroup.setText(bloodGroup);

        // Highlight selected blood group
        if (position == selectedPosition) {
            holder.cardBloodGroup.setCardBackgroundColor(
                    holder.itemView.getContext().getColor(R.color.blood_group_selected));
            holder.tvBloodGroup.setTextColor(
                    holder.itemView.getContext().getColor(R.color.white));
        } else {
            holder.cardBloodGroup.setCardBackgroundColor(
                    holder.itemView.getContext().getColor(R.color.blood_group_unselected));
            holder.tvBloodGroup.setTextColor(
                    holder.itemView.getContext().getColor(R.color.blood_red));
        }

        holder.cardBloodGroup.setOnClickListener(v -> {
            int previousPosition = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            
            notifyItemChanged(previousPosition);
            notifyItemChanged(selectedPosition);
            
            if (listener != null) {
                listener.onBloodGroupClick(bloodGroup);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bloodGroups.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardBloodGroup;
        TextView tvBloodGroup;

        ViewHolder(View itemView) {
            super(itemView);
            cardBloodGroup = itemView.findViewById(R.id.cardBloodGroup);
            tvBloodGroup = itemView.findViewById(R.id.tvBloodGroup);
        }
    }
}
