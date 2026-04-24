package com.example.bloodbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.bloodbank.R;
import com.example.bloodbank.adapters.BloodGroupAdapter;
import com.example.bloodbank.adapters.BloodRequestAdapter;
import com.example.bloodbank.models.User;
import com.example.bloodbank.viewmodel.BloodRequestViewModel;
import com.example.bloodbank.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HomeActivity - Main screen of the app
 * Displays dashboard with quick actions and active blood requests
 */
public class HomeActivity extends AppCompatActivity {
    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigation;
    private NavigationView navigationView;
    private RecyclerView rvBloodGroups, rvBloodRequests;
    private MaterialCardView cardFindDonors, cardFindBloodBanks, cardBecomeDonor, cardPostRequest;
    
    private UserViewModel userViewModel;
    private BloodRequestViewModel bloodRequestViewModel;
    private BloodGroupAdapter bloodGroupAdapter;
    private BloodRequestAdapter bloodRequestAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initViews();
        setupViewModels();
        setupToolbar();
        setupBloodGroupsRecyclerView();
        setupBloodRequestsRecyclerView();
        setupClickListeners();
        setupNavigationDrawer();
        setupBottomNavigation();
        loadData();
    }

    private void initViews() {
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        navigationView = findViewById(R.id.navigationView);
        rvBloodGroups = findViewById(R.id.rvBloodGroups);
        rvBloodRequests = findViewById(R.id.rvBloodRequests);
        cardFindDonors = findViewById(R.id.cardFindDonors);
        cardFindBloodBanks = findViewById(R.id.cardFindBloodBanks);
        cardBecomeDonor = findViewById(R.id.cardBecomeDonor);
        cardPostRequest = findViewById(R.id.cardPostRequest);
    }

    private void setupViewModels() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        bloodRequestViewModel = new ViewModelProvider(this).get(BloodRequestViewModel.class);

        // Observe blood requests
        bloodRequestViewModel.getBloodRequests().observe(this, requests -> {
            if (requests != null && !requests.isEmpty()) {
                bloodRequestAdapter.setBloodRequests(requests);
            }
        });

        // Observe errors
        bloodRequestViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_menu);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.open());
    }

    private void setupBloodGroupsRecyclerView() {
        List<String> bloodGroups = Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
        bloodGroupAdapter = new BloodGroupAdapter(bloodGroups, bloodGroup -> {
            // Handle blood group selection and save to user profile
            saveBloodGroupToProfile(bloodGroup);
            Toast.makeText(this, "Blood Group Updated: " + bloodGroup, Toast.LENGTH_SHORT).show();
            // You can filter donors or requests by blood group here
        });
        
        rvBloodGroups.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvBloodGroups.setAdapter(bloodGroupAdapter);
    }

    private void setupBloodRequestsRecyclerView() {
        bloodRequestAdapter = new BloodRequestAdapter(request -> {
            // Navigate to request detail activity
            Intent intent = new Intent(this, BloodRequestDetailActivity.class);
            intent.putExtra("REQUEST_ID", request.getRequestId());
            startActivity(intent);
        });
        
        rvBloodRequests.setLayoutManager(new LinearLayoutManager(this));
        rvBloodRequests.setAdapter(bloodRequestAdapter);
    }

    private void setupClickListeners() {
        // Find Donors
        cardFindDonors.setOnClickListener(v -> {
            startActivity(new Intent(this, FindDonorsActivity.class));
        });

        // Find Blood Banks
        cardFindBloodBanks.setOnClickListener(v -> {
            startActivity(new Intent(this, FindBloodBanksActivity.class));
        });

        // Become Donor
        cardBecomeDonor.setOnClickListener(v -> {
            startActivity(new Intent(this, DonorRegistrationActivity.class));
        });

        // Post Blood Request
        cardPostRequest.setOnClickListener(v -> {
            startActivity(new Intent(this, PostBloodRequestActivity.class));
        });
    }

    private void setupNavigationDrawer() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            
            if (id == R.id.nav_home) {
                // Already on home
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (id == R.id.nav_donor_registration) {
                startActivity(new Intent(this, DonorRegistrationActivity.class));
            } else if (id == R.id.nav_my_requests) {
                startActivity(new Intent(this, MyRequestsActivity.class));
            } else if (id == R.id.nav_donation_history) {
                startActivity(new Intent(this, DonationHistoryActivity.class));
            } else if (id == R.id.nav_help) {
                startActivity(new Intent(this, HelpActivity.class));
            } else if (id == R.id.nav_settings) {
                startActivity(new Intent(this, SettingsActivity.class));
            } else if (id == R.id.nav_logout) {
                handleLogout();
            }
            
            drawerLayout.close();
            return true;
        });
    }

    private void setupBottomNavigation() {
        bottomNavigation.setSelectedItemId(R.id.nav_home);
        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            
            if (id == R.id.nav_home) {
                // Already on home
                return true;
            } else if (id == R.id.nav_requests) {
                startActivity(new Intent(this, BloodRequestsActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                return true;
            } else if (id == R.id.nav_notifications) {
                startActivity(new Intent(this, NotificationsActivity.class));
                return true;
            }
            
            return false;
        });
    }

    private void loadData() {
        // Load active blood requests
        bloodRequestViewModel.loadActiveBloodRequests();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.action_map_view) {
            // Navigate to map view
            startActivity(new Intent(this, BloodRequestMapActivity.class));
            return true;
        } else if (id == R.id.action_notifications) {
            startActivity(new Intent(this, NotificationsActivity.class));
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void handleLogout() {
        // Sign out from Firebase Auth
        FirebaseAuth.getInstance().signOut();
        
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        
        // Go back to login screen
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    
    /**
     * Save selected blood group to user's Firestore profile
     */
    private void saveBloodGroupToProfile(String bloodGroup) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        // Update blood group in Firestore
        Map<String, Object> updates = new HashMap<>();
        updates.put("bloodGroup", bloodGroup);
        
        FirebaseFirestore.getInstance()
                .collection("users")
                .document(userId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    // Successfully updated
                    // You can also update the local user object if needed
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update blood group: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                });
    }
}
