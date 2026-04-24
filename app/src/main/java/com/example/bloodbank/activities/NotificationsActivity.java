package com.example.bloodbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.bloodbank.R;
import com.example.bloodbank.adapters.BloodRequestAdapter;
import com.example.bloodbank.models.BloodRequest;
import com.example.bloodbank.models.User;
import com.example.bloodbank.repository.UserRepository;
import com.example.bloodbank.viewmodel.BloodRequestViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import java.util.ArrayList;
import java.util.List;

/**
 * NotificationsActivity - View all nearby blood requests
 * Shows all active blood requests from needers with filtering capability
 */
public class NotificationsActivity extends AppCompatActivity {
    
    private RecyclerView recyclerViewRequests;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private View emptyStateLayout;
    private Spinner spinnerBloodGroup;
    private TextInputEditText etCity;
    private MaterialButton btnFilter;
    private com.google.android.material.floatingactionbutton.FloatingActionButton fabCreateRequest;
    
    private BloodRequestAdapter adapter;
    private BloodRequestViewModel viewModel;
    private UserRepository userRepository;
    private String currentUserId;
    
    private String filterBloodGroup = null;
    private String filterCity = null;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);
        
        // Get current user ID
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }
        
        // Initialize repositories and ViewModel
        userRepository = UserRepository.getInstance();
        viewModel = new ViewModelProvider(this).get(BloodRequestViewModel.class);
        
        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Setup blood group spinner
        setupBloodGroupSpinner();
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup SwipeRefresh
        setupSwipeRefresh();
        
        // Setup filter button
        setupFilterButton();
        
        // Observe ViewModel
        observeViewModel();
        
        // Load user location for distance calculation
        loadUserLocation();
        
        // Load requests
        loadRequests();
    }
    
    private void initializeViews() {
        recyclerViewRequests = findViewById(R.id.recyclerViewRequests);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        spinnerBloodGroup = findViewById(R.id.spinnerBloodGroup);
        etCity = findViewById(R.id.etCity);
        btnFilter = findViewById(R.id.btnFilter);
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
    
    private void setupBloodGroupSpinner() {
        String[] bloodGroups = {"All Blood Groups", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                bloodGroups
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBloodGroup.setAdapter(adapter);
    }
    
    private void setupRecyclerView() {
        adapter = new BloodRequestAdapter(this::onRequestClick);
        recyclerViewRequests.setAdapter(adapter);
    }
    
    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadRequests);
    }
    
    private void setupFilterButton() {
        btnFilter.setOnClickListener(v -> applyFilters());
        
        // FAB to create new request
        fabCreateRequest.setOnClickListener(v -> {
            Intent intent = new Intent(this, PostBloodRequestActivity.class);
            startActivity(intent);
        });
    }
    
    private void observeViewModel() {
        viewModel.getBloodRequests().observe(this, requests -> {
            if (requests != null) {
                // Filter out user's own requests - show only requests from others
                List<BloodRequest> othersRequests = new ArrayList<>();
                for (BloodRequest request : requests) {
                    // Exclude requests posted by current user
                    if (currentUserId == null || !currentUserId.equals(request.getRequestorId())) {
                        othersRequests.add(request);
                    }
                }
                
                adapter.setBloodRequests(othersRequests);
                
                progressBar.setVisibility(View.GONE);
                swipeRefreshLayout.setRefreshing(false);
                
                if (othersRequests.isEmpty()) {
                    emptyStateLayout.setVisibility(View.VISIBLE);
                    recyclerViewRequests.setVisibility(View.GONE);
                } else {
                    emptyStateLayout.setVisibility(View.GONE);
                    recyclerViewRequests.setVisibility(View.VISIBLE);
                }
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
    
    private void loadUserLocation() {
        if (currentUserId != null) {
            userRepository.getUserProfile(currentUserId, new UserRepository.GetUserCallback() {
                @Override
                public void onSuccess(User user) {
                    if (user != null && user.getLatitude() != 0 && user.getLongitude() != 0) {
                        adapter.setUserLocation(user.getLatitude(), user.getLongitude());
                    }
                }

                @Override
                public void onFailure(Exception e) {
                    // Silently fail - distance feature will just not be available
                }
            });
        }
    }
    
    private void loadRequests() {
        if (filterBloodGroup != null || filterCity != null) {
            viewModel.searchBloodRequests(filterBloodGroup, filterCity);
        } else {
            viewModel.loadActiveBloodRequests();
        }
    }
    
    private void applyFilters() {
        filterBloodGroup = null;
        filterCity = null;

        // Get selected blood group
        int selectedPosition = spinnerBloodGroup.getSelectedItemPosition();
        if (selectedPosition > 0) { // 0 is "All Blood Groups"
            filterBloodGroup = spinnerBloodGroup.getSelectedItem().toString();
        }

        // Get city filter
        if (etCity.getText() != null && !etCity.getText().toString().trim().isEmpty()) {
            filterCity = etCity.getText().toString().trim();
        }

        loadRequests();
    }
    
    private void onRequestClick(BloodRequest request) {
        // Navigate to request detail
        Intent intent = new Intent(this, BloodRequestDetailActivity.class);
        intent.putExtra("REQUEST_ID", request.getRequestId());
        startActivity(intent);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Reload requests when activity is resumed
        loadRequests();
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
