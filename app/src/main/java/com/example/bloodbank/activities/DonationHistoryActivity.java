package com.example.bloodbank.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.bloodbank.R;
import com.example.bloodbank.adapters.DonationHistoryAdapter;
import com.example.bloodbank.models.DonationHistory;
import com.example.bloodbank.repository.DonationHistoryRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

/**
 * DonationHistoryActivity - View complete donation history
 */
public class DonationHistoryActivity extends AppCompatActivity {
    
    private RecyclerView recyclerViewHistory;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private View emptyStateLayout;
    
    private DonationHistoryAdapter adapter;
    private DonationHistoryRepository repository;
    private String currentUserId;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation_history);
        
        // Initialize repository
        repository = DonationHistoryRepository.getInstance();
        
        // Get current user ID
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup SwipeRefresh
        setupSwipeRefresh();
        
        // Load donation history
        loadDonationHistory();
    }
    
    private void initializeViews() {
        recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
    }
    
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
    
    private void setupRecyclerView() {
        adapter = new DonationHistoryAdapter(donation -> {
            // Handle donation item click
            Toast.makeText(this, 
                    "Donated at " + donation.getBloodBankName(), 
                    Toast.LENGTH_SHORT).show();
        });
        recyclerViewHistory.setAdapter(adapter);
    }
    
    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadDonationHistory);
    }
    
    private void loadDonationHistory() {
        progressBar.setVisibility(View.VISIBLE);
        emptyStateLayout.setVisibility(View.GONE);
        
        repository.getDonorHistory(currentUserId, new DonationHistoryRepository.GetHistoryCallback() {
            @Override
            public void onSuccess(List<DonationHistory> historyList) {
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                
                if (historyList != null && !historyList.isEmpty()) {
                    recyclerViewHistory.setVisibility(View.VISIBLE);
                    emptyStateLayout.setVisibility(View.GONE);
                    adapter.setDonationHistory(historyList);
                } else {
                    recyclerViewHistory.setVisibility(View.GONE);
                    emptyStateLayout.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                recyclerViewHistory.setVisibility(View.GONE);
                emptyStateLayout.setVisibility(View.VISIBLE);
                Toast.makeText(DonationHistoryActivity.this, 
                        "Failed to load history: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
