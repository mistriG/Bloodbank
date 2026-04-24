package com.example.bloodbank.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bloodbank.R;
import com.example.bloodbank.adapters.DonorAdapter;
import com.example.bloodbank.models.Donor;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.List;

/**
 * FindDonorsActivity - Search and find blood donors
 * Features:
 * - Search by name/location
 * - Filter by blood group
 * - List/Map view toggle
 * - Contact donors via phone/WhatsApp
 */
public class FindDonorsActivity extends AppCompatActivity {
    
    // UI Components
    private Toolbar toolbar;
    private EditText etSearch;
    private ChipGroup chipGroupBloodFilter;
    private MaterialButton btnListView, btnMapView;
    private TextView tvResultsCount;
    private RecyclerView rvDonors;
    private LinearLayout layoutEmptyState;
    private ProgressBar progressBar;
    
    // Data
    private List<Donor> donorList;
    private List<Donor> filteredList;
    private DonorAdapter adapter;
    private FirebaseFirestore firestore;
    private String selectedBloodGroup = "All";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_find_donors);
        
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupSearch();
        setupBloodGroupFilter();
        setupViewToggle();
        loadDonors();
    }
    
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.etSearch);
        chipGroupBloodFilter = findViewById(R.id.chipGroupBloodFilter);
        btnListView = findViewById(R.id.btnListView);
        btnMapView = findViewById(R.id.btnMapView);
        tvResultsCount = findViewById(R.id.tvResultsCount);
        rvDonors = findViewById(R.id.rvDonors);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        progressBar = findViewById(R.id.progressBar);
        
        donorList = new ArrayList<>();
        filteredList = new ArrayList<>();
        firestore = FirebaseFirestore.getInstance();
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupRecyclerView() {
        adapter = new DonorAdapter(this, filteredList);
        rvDonors.setLayoutManager(new LinearLayoutManager(this));
        rvDonors.setAdapter(adapter);
    }
    
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDonors(s.toString());
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupBloodGroupFilter() {
        chipGroupBloodFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                Chip selectedChip = findViewById(checkedId);
                if (selectedChip != null) {
                    selectedBloodGroup = selectedChip.getText().toString();
                    filterDonors(etSearch.getText().toString());
                }
            }
        });
    }
    
    private void setupViewToggle() {
        btnListView.setOnClickListener(v -> {
            btnListView.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.blood_red));
            btnListView.setTextColor(ContextCompat.getColor(this, R.color.white));
            btnMapView.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.transparent));
            btnMapView.setTextColor(ContextCompat.getColor(this, R.color.blood_red));
            rvDonors.setVisibility(View.VISIBLE);
        });
        
        btnMapView.setOnClickListener(v -> {
            btnMapView.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.blood_red));
            btnMapView.setTextColor(ContextCompat.getColor(this, R.color.white));
            btnListView.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.transparent));
            btnListView.setTextColor(ContextCompat.getColor(this, R.color.blood_red));
            Toast.makeText(this, "Map view with donor locations", Toast.LENGTH_SHORT).show();
        });
    }
    
    private void loadDonors() {
        progressBar.setVisibility(View.VISIBLE);
        
        firestore.collection("donors")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                donorList.clear();
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    Donor donor = document.toObject(Donor.class);
                    donor.setDonorId(document.getId());
                    donorList.add(donor);
                }
                filterDonors(etSearch.getText().toString());
                progressBar.setVisibility(View.GONE);
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Failed to load donors: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show();
                loadSampleData(); // Load sample data for demo
            });
    }
    
    private void loadSampleData() {
        donorList.clear();
        donorList.add(new Donor("John Doe", "A+", "Mumbai, Maharashtra", "+1234567890", "3 months ago"));
        donorList.add(new Donor("Jane Smith", "O+", "Delhi, Delhi", "+1234567891", "2 months ago"));
        donorList.add(new Donor("Mike Johnson", "B+", "Bangalore, Karnataka", "+1234567892", "1 month ago"));
        donorList.add(new Donor("Sarah Williams", "AB+", "Chennai, Tamil Nadu", "+1234567893", "4 months ago"));
        donorList.add(new Donor("David Brown", "A-", "Kolkata, West Bengal", "+1234567894", "5 months ago"));
        filterDonors("");
    }
    
    private void filterDonors(String query) {
        filteredList.clear();
        for (Donor donor : donorList) {
            boolean matchesSearch = query.isEmpty() || 
                donor.getName().toLowerCase().contains(query.toLowerCase()) ||
                donor.getLocation().toLowerCase().contains(query.toLowerCase());
            
            boolean matchesBloodGroup = selectedBloodGroup.equals("All") || 
                donor.getBloodGroup().equals(selectedBloodGroup);
            
            if (matchesSearch && matchesBloodGroup) {
                filteredList.add(donor);
            }
        }
        
        adapter.notifyDataSetChanged();
        updateResultsCount();
        layoutEmptyState.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
    }
    
    private void updateResultsCount() {
        String text = "Found " + filteredList.size() + " donor" + 
            (filteredList.size() != 1 ? "s" : "") + " nearby";
        tvResultsCount.setText(text);
    }
}
