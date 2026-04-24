package com.example.bloodbank.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbank.R;
import com.example.bloodbank.models.RequestResponse;
import com.example.bloodbank.repository.RequestResponseRepository;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.List;

/**
 * Activity to show list of donors who accepted a blood request
 */
public class RequestDonorsActivity extends AppCompatActivity {
    
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private View emptyStateLayout;
    private TextView tvRequestTitle;
    
    private String requestId;
    private RequestResponseRepository repository;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_donors);
        
        // Get request details from intent
        requestId = getIntent().getStringExtra("REQUEST_ID");
        String requestTitle = getIntent().getStringExtra("REQUEST_TITLE");
        
        if (requestId == null) {
            Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        
        // Initialize repository
        repository = RequestResponseRepository.getInstance();
        
        // Initialize views
        recyclerView = findViewById(R.id.recyclerViewDonors);
        progressBar = findViewById(R.id.progressBar);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        tvRequestTitle = findViewById(R.id.tvRequestTitle);
        
        // Setup toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
        
        // Set request title
        if (requestTitle != null) {
            tvRequestTitle.setText("Donors for " + requestTitle);
        }
        
        // Load donors
        loadDonors();
    }
    
    private void loadDonors() {
        progressBar.setVisibility(View.VISIBLE);
        
        repository.getRequestResponses(requestId, new RequestResponseRepository.GetResponsesCallback() {
            @Override
            public void onSuccess(List<RequestResponse> responses) {
                progressBar.setVisibility(View.GONE);
                
                if (responses != null && !responses.isEmpty()) {
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyStateLayout.setVisibility(View.GONE);
                    // Setup adapter here with responses
                    // For simplicity, showing toast
                    Toast.makeText(RequestDonorsActivity.this, 
                            responses.size() + " donors accepted", 
                            Toast.LENGTH_SHORT).show();
                } else {
                    recyclerView.setVisibility(View.GONE);
                    emptyStateLayout.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                recyclerView.setVisibility(View.GONE);
                emptyStateLayout.setVisibility(View.VISIBLE);
                Toast.makeText(RequestDonorsActivity.this, 
                        "Failed to load donors: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
