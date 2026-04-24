package com.example.bloodbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.bloodbank.R;
import com.example.bloodbank.adapters.MyBloodRequestAdapter;
import com.example.bloodbank.models.BloodRequest;
import com.example.bloodbank.repository.RequestResponseRepository;
import com.example.bloodbank.viewmodel.BloodRequestViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * BloodRequestsActivity - View user's own blood requests with interested donor counts
 * Shows only requests posted by the current user
 */
public class BloodRequestsActivity extends AppCompatActivity {
    
    private RecyclerView recyclerViewRequests;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private View emptyStateLayout;
    private MaterialButton btnCreateRequest;
    private FloatingActionButton fabCreateRequest;
    
    private MyBloodRequestAdapter adapter;
    private BloodRequestViewModel viewModel;
    private RequestResponseRepository responseRepository;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_requests);

        // Get current user ID
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "Please login to view your requests", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize repositories and ViewModel
        responseRepository = RequestResponseRepository.getInstance();
        viewModel = new ViewModelProvider(this).get(BloodRequestViewModel.class);
        
        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup SwipeRefresh
        setupSwipeRefresh();
        
        // Setup buttons
        setupButtons();
        
        // Observe ViewModel
        observeViewModel();
        
        // Load user's requests
        loadUserRequests();
    }

    private void initializeViews() {
        recyclerViewRequests = findViewById(R.id.recyclerViewRequests);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        btnCreateRequest = findViewById(R.id.btnCreateRequest);
        fabCreateRequest = findViewById(R.id.fabCreateRequest);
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
        adapter = new MyBloodRequestAdapter(new MyBloodRequestAdapter.OnRequestActionListener() {
            @Override
            public void onRequestClick(BloodRequest request) {
                // Navigate to request detail
                Intent intent = new Intent(BloodRequestsActivity.this, BloodRequestDetailActivity.class);
                intent.putExtra("REQUEST_ID", request.getRequestId());
                startActivity(intent);
            }

            @Override
            public void onViewDonorsClick(BloodRequest request) {
                // Navigate to donors list
                Intent intent = new Intent(BloodRequestsActivity.this, RequestDonorsActivity.class);
                intent.putExtra("REQUEST_ID", request.getRequestId());
                intent.putExtra("REQUEST_TITLE", request.getPatientName());
                startActivity(intent);
            }
        });
        recyclerViewRequests.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadUserRequests);
    }

    private void setupButtons() {
        // Empty state button
        btnCreateRequest.setOnClickListener(v -> openCreateRequest());
        
        // Floating action button
        fabCreateRequest.setOnClickListener(v -> openCreateRequest());
    }

    private void openCreateRequest() {
        Intent intent = new Intent(this, PostBloodRequestActivity.class);
        startActivity(intent);
    }

    private void observeViewModel() {
        viewModel.getBloodRequests().observe(this, requests -> {
            if (requests != null && !requests.isEmpty()) {
                adapter.setBloodRequests(requests);
                loadAcceptanceCounts(requests);
            } else {
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                recyclerViewRequests.setVisibility(View.GONE);
                emptyStateLayout.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null) {
                if (!swipeRefreshLayout.isRefreshing()) {
                    progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                }
            }
        });

        viewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadUserRequests() {
        viewModel.loadUserBloodRequests(currentUserId);
    }

    private void loadAcceptanceCounts(List<BloodRequest> requests) {
        List<String> requestIds = new ArrayList<>();
        for (BloodRequest request : requests) {
            requestIds.add(request.getRequestId());
        }

        if (!requestIds.isEmpty()) {
            responseRepository.getAcceptanceCountsForRequests(requestIds,
                    new RequestResponseRepository.CountsCallback() {
                        @Override
                        public void onSuccess(Map<String, Integer> counts) {
                            progressBar.setVisibility(View.GONE);
                            swipeRefreshLayout.setRefreshing(false);
                            adapter.setAcceptanceCounts(counts);

                            // Show/hide empty state
                            recyclerViewRequests.setVisibility(View.VISIBLE);
                            emptyStateLayout.setVisibility(View.GONE);
                        }

                        @Override
                        public void onFailure(Exception e) {
                            progressBar.setVisibility(View.GONE);
                            swipeRefreshLayout.setRefreshing(false);
                            Toast.makeText(BloodRequestsActivity.this,
                                    "Failed to load donor counts",
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload requests when returning to this activity
        loadUserRequests();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
