package com.example.bloodbank.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.bloodbank.R;
import com.example.bloodbank.adapters.BloodBankAdapter;
import com.example.bloodbank.models.BloodBank;
import com.example.bloodbank.utils.MapplsHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.mappls.sdk.maps.MapView;
import com.mappls.sdk.maps.MapplsMap;
import com.mappls.sdk.maps.OnMapReadyCallback;
import com.mappls.sdk.maps.camera.CameraPosition;
import com.mappls.sdk.maps.camera.CameraUpdateFactory;
import com.mappls.sdk.maps.geometry.LatLng;
import com.mappls.sdk.maps.annotations.MarkerOptions;
import java.util.ArrayList;
import java.util.List;

/**
 * FindBloodBanksActivity - Find nearby blood banks with map integration
 * Features:
 * - Search and filter blood banks
 * - Map view with location pins
 * - Distance calculation
 * - Quick directions and contact
 */
public class FindBloodBanksActivity extends AppCompatActivity implements OnMapReadyCallback {
    
    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    
    // UI Components
    private Toolbar toolbar;
    private EditText etSearch;
    private ImageButton btnFilter;
    private MaterialButton btnListView, btnMapView;
    private MaterialCardView cardMapContainer;
    private RecyclerView rvBloodBanks;
    private LinearLayout layoutEmptyState;
    private ProgressBar progressBar;
    private FloatingActionButton fabCurrentLocation;
    private MapView mapView;
    
    // Data
    private List<BloodBank> bloodBankList;
    private List<BloodBank> filteredList;
    private BloodBankAdapter adapter;
    private FirebaseFirestore firestore;
    private FusedLocationProviderClient fusedLocationClient;
    private Location currentLocation;
    private String selectedBloodGroup = "All";
    private MapplsMap mapplsMap;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize Mappls SDK
        MapplsHelper.initialize(this);
        
        setContentView(R.layout.activity_find_blood_banks);
        
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupSearch();
        setupViewToggle();
        setupLocationServices();
        setupMap(savedInstanceState);
        loadBloodBanks();
    }
    
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        etSearch = findViewById(R.id.etSearch);
        btnFilter = findViewById(R.id.btnFilter);
        btnListView = findViewById(R.id.btnListView);
        btnMapView = findViewById(R.id.btnMapView);
        cardMapContainer = findViewById(R.id.cardMapContainer);
        rvBloodBanks = findViewById(R.id.rvBloodBanks);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        progressBar = findViewById(R.id.progressBar);
        fabCurrentLocation = findViewById(R.id.fabCurrentLocation);
        mapView = findViewById(R.id.mapView);
        
        bloodBankList = new ArrayList<>();
        filteredList = new ArrayList<>();
        firestore = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupRecyclerView() {
        adapter = new BloodBankAdapter(this, filteredList, currentLocation);
        rvBloodBanks.setLayoutManager(new LinearLayoutManager(this));
        rvBloodBanks.setAdapter(adapter);
    }
    
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBloodBanks(s.toString());
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        btnFilter.setOnClickListener(v -> showFilterDialog());
    }
    
    private void setupViewToggle() {
        btnListView.setOnClickListener(v -> {
            btnListView.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.blood_red));
            btnListView.setTextColor(ContextCompat.getColor(this, R.color.white));
            btnMapView.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.transparent));
            btnMapView.setTextColor(ContextCompat.getColor(this, R.color.blood_red));
            cardMapContainer.setVisibility(View.GONE);
            rvBloodBanks.setVisibility(View.VISIBLE);
        });
        
        btnMapView.setOnClickListener(v -> {
            btnMapView.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.blood_red));
            btnMapView.setTextColor(ContextCompat.getColor(this, R.color.white));
            btnListView.setBackgroundTintList(ContextCompat.getColorStateList(this, android.R.color.transparent));
            btnListView.setTextColor(ContextCompat.getColor(this, R.color.blood_red));
            cardMapContainer.setVisibility(View.VISIBLE);
            rvBloodBanks.setVisibility(View.GONE);
            
            // Update map markers when switching to map view
            if (mapplsMap != null) {
                displayBloodBanksOnMap();
            }
        });
    }
    
    private void setupLocationServices() {
        fabCurrentLocation.setOnClickListener(v -> getCurrentLocation());
        getCurrentLocation();
    }
    
    private void getCurrentLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 
                LOCATION_PERMISSION_REQUEST);
            return;
        }
        
        fusedLocationClient.getLastLocation()
            .addOnSuccessListener(location -> {
                if (location != null) {
                    currentLocation = location;
                    adapter.updateLocation(location);
                    Toast.makeText(this, "Location updated", Toast.LENGTH_SHORT).show();
                }
            });
    }
    
    private void loadBloodBanks() {
        progressBar.setVisibility(View.VISIBLE);
        
        firestore.collection("bloodBanks")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                bloodBankList.clear();
                
                if (queryDocumentSnapshots.isEmpty()) {
                    // No data in Firebase, load sample data
                    progressBar.setVisibility(View.GONE);
                    loadSampleData();
                    return;
                }
                
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    BloodBank bloodBank = document.toObject(BloodBank.class);
                    bloodBank.setId(document.getId());
                    bloodBankList.add(bloodBank);
                }
                filterBloodBanks(etSearch.getText().toString());
                progressBar.setVisibility(View.GONE);
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                // Load sample data for demo when Firebase fails
                loadSampleData();
            });
    }
    
    private void loadSampleData() {
        // Sample data for demonstration
        bloodBankList.clear();
        bloodBankList.add(new BloodBank("Central Blood Bank", "123 Main St", "+1234567890", 
            new String[]{"A+", "B+", "O+", "AB+"}, "OPEN", 2.5));
        bloodBankList.add(new BloodBank("City Hospital Blood Center", "456 Oak Ave", "+1234567891", 
            new String[]{"A+", "A-", "O+", "O-"}, "OPEN", 3.8));
        bloodBankList.add(new BloodBank("Regional Blood Donation Center", "789 Park Rd", "+1234567892", 
            new String[]{"B+", "B-", "AB+", "AB-"}, "CLOSED", 5.2));
        filterBloodBanks("");
    }
    
    private void filterBloodBanks(String query) {
        filteredList.clear();
        for (BloodBank bank : bloodBankList) {
            boolean matchesSearch = query.isEmpty() || 
                bank.getName().toLowerCase().contains(query.toLowerCase()) ||
                bank.getAddress().toLowerCase().contains(query.toLowerCase());
            
            boolean matchesBloodGroup = selectedBloodGroup.equals("All") || 
                bank.hasBloodGroup(selectedBloodGroup);
            
            if (matchesSearch && matchesBloodGroup) {
                filteredList.add(bank);
            }
        }
        
        adapter.notifyDataSetChanged();
        layoutEmptyState.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        
        // Update map markers if map is visible
        if (cardMapContainer.getVisibility() == View.VISIBLE && mapplsMap != null) {
            displayBloodBanksOnMap();
        }
    }
    
    private void showFilterDialog() {
        String[] bloodGroups = {"All", "A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};
        int checkedItem = 0;
        for (int i = 0; i < bloodGroups.length; i++) {
            if (bloodGroups[i].equals(selectedBloodGroup)) {
                checkedItem = i;
                break;
            }
        }
        
        new MaterialAlertDialogBuilder(this)
            .setTitle("Filter by Blood Group")
            .setSingleChoiceItems(bloodGroups, checkedItem, (dialog, which) -> {
                selectedBloodGroup = bloodGroups[which];
                filterBloodBanks(etSearch.getText().toString());
                dialog.dismiss();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Location permission required for nearby results", 
                    Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void setupMap(Bundle savedInstanceState) {
        if (mapView != null) {
            mapView.onCreate(savedInstanceState);
            mapView.getMapAsync(this);
        }
    }
    
    @Override
    public void onMapReady(@NonNull MapplsMap mapplsMap) {
        this.mapplsMap = mapplsMap;
        
        // Set initial camera position to India center
        if (currentLocation != null) {
            mapplsMap.setCameraPosition(new CameraPosition.Builder()
                .target(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()))
                .zoom(12)
                .build());
        } else {
            mapplsMap.setCameraPosition(new CameraPosition.Builder()
                .target(new LatLng(20.5937, 78.9629))
                .zoom(5)
                .build());
        }
        
        // Add markers for blood banks
        displayBloodBanksOnMap();
    }
    
    @Override
    public void onMapError(int errorCode, String errorMessage) {
        Toast.makeText(this, "Map error: " + errorMessage, Toast.LENGTH_SHORT).show();
    }
    
    private void displayBloodBanksOnMap() {
        if (mapplsMap == null || filteredList.isEmpty()) return;
        
        // Clear existing markers
        mapplsMap.clear();
        
        // Add markers for each blood bank
        for (BloodBank bank : filteredList) {
            // For demo purposes, use sample coordinates around India
            // In real app, you'd get actual lat/lng from BloodBank model
            double lat = 20.5937 + (Math.random() - 0.5) * 20;
            double lng = 78.9629 + (Math.random() - 0.5) * 20;
            
            MarkerOptions markerOptions = new MarkerOptions()
                .position(new LatLng(lat, lng))
                .title(bank.getName())
                .snippet(bank.getAddress());
            
            mapplsMap.addMarker(markerOptions);
        }
    }
    
    // MapView lifecycle methods
    @Override
    protected void onStart() {
        super.onStart();
        if (mapView != null) mapView.onStart();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }
    
    @Override
    protected void onStop() {
        super.onStop();
        if (mapView != null) mapView.onStop();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mapView != null) mapView.onDestroy();
    }
    
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }
    
    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }
}
