package com.example.bloodbank.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.bloodbank.R;
import com.example.bloodbank.models.BloodRequest;
import com.example.bloodbank.utils.MapplsHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.mappls.sdk.maps.MapplsMap;
import com.mappls.sdk.maps.MapView;
import com.mappls.sdk.maps.OnMapReadyCallback;
import com.mappls.sdk.maps.Style;
import com.mappls.sdk.maps.camera.CameraPosition;
import com.mappls.sdk.maps.camera.CameraUpdateFactory;
import com.mappls.sdk.maps.geometry.LatLng;
import com.mappls.sdk.maps.annotations.MarkerOptions;
import com.mappls.sdk.maps.annotations.Marker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * BloodRequestMapActivity - Display blood requests on Mappls Map
 * Features:
 * - Show all blood requests as markers
 * - Filter by blood group
 * - Show request details on marker click
 * - Navigate to request location
 * - Current location tracking
 */
public class BloodRequestMapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private static final int LOCATION_PERMISSION_REQUEST = 1001;
    
    // UI Components
    private MapView mapView;
    private MaterialToolbar toolbar;
    private FloatingActionButton fabCurrentLocation, fabFilter;
    private View bottomSheet;
    private TextView tvBloodGroup, tvPatientName, tvHospitalName, tvLocation, tvDistance;
    private MaterialButton btnViewDetails, btnGetDirections;
    private ProgressBar progressBar;
    
    // Data
    private MapplsMap mapplsMap;
    private FirebaseFirestore firestore;
    private FusedLocationProviderClient fusedLocationClient;
    private List<BloodRequest> bloodRequests;
    private BloodRequest selectedRequest;
    private Location currentLocation;
    private String selectedBloodGroup = "All";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize Mappls SDK
        MapplsHelper.initialize(this);
        
        setContentView(R.layout.activity_blood_request_map);
        
        // Initialize Firebase and location services
        firestore = FirebaseFirestore.getInstance();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        bloodRequests = new ArrayList<>();
        
        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Setup map
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);
        
        // Setup FABs
        setupFabs();
        
        // Get current location
        getCurrentLocation();
    }
    
    private void initializeViews() {
        mapView = findViewById(R.id.mapView);
        toolbar = findViewById(R.id.toolbar);
        fabCurrentLocation = findViewById(R.id.fabCurrentLocation);
        fabFilter = findViewById(R.id.fabFilter);
        bottomSheet = findViewById(R.id.bottomSheet);
        tvBloodGroup = findViewById(R.id.tvBloodGroup);
        tvPatientName = findViewById(R.id.tvPatientName);
        tvHospitalName = findViewById(R.id.tvHospitalName);
        tvLocation = findViewById(R.id.tvLocation);
        tvDistance = findViewById(R.id.tvDistance);
        btnViewDetails = findViewById(R.id.btnViewDetails);
        btnGetDirections = findViewById(R.id.btnGetDirections);
        progressBar = findViewById(R.id.progressBar);
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupFabs() {
        fabCurrentLocation.setOnClickListener(v -> {
            if (currentLocation != null && mapplsMap != null) {
                mapplsMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()), 12));
            } else {
                getCurrentLocation();
            }
        });
        
        fabFilter.setOnClickListener(v -> showFilterDialog());
    }
    
    @Override
    public void onMapReady(@NonNull MapplsMap mapplsMap) {
        this.mapplsMap = mapplsMap;
        
        // Set map style and load data
        mapplsMap.getStyle(style -> {
            // Map is ready, load blood requests
            loadBloodRequests();
        });
        
        // Set initial camera position (India default)
        if (currentLocation != null) {
            mapplsMap.setCameraPosition(new CameraPosition.Builder()
                .target(new LatLng(currentLocation.getLatitude(), currentLocation.getLongitude()))
                .zoom(12)
                .build());
        } else {
            // Default to India center
            mapplsMap.setCameraPosition(new CameraPosition.Builder()
                .target(new LatLng(20.5937, 78.9629))
                .zoom(5)
                .build());
        }
    }
    
    @Override
    public void onMapError(int errorCode, String errorMessage) {
        Toast.makeText(this, "Map error: " + errorMessage, Toast.LENGTH_SHORT).show();
    }
    
    private void loadBloodRequests() {
        progressBar.setVisibility(View.VISIBLE);
        
        firestore.collection("bloodRequests")
            .whereEqualTo("status", "ACTIVE")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                bloodRequests.clear();
                
                for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                    BloodRequest request = document.toObject(BloodRequest.class);
                    request.setRequestId(document.getId());
                    
                    // Only add requests with valid coordinates
                    if (request.getLatitude() != 0 && request.getLongitude() != 0) {
                        bloodRequests.add(request);
                    }
                }
                
                progressBar.setVisibility(View.GONE);
                displayMarkersOnMap();
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Failed to load requests: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show();
            });
    }
    
    private void displayMarkersOnMap() {
        if (mapplsMap == null) return;
        
        // Clear existing markers
        mapplsMap.clear();
        
        // Add markers for each blood request
        for (BloodRequest request : bloodRequests) {
            // Apply blood group filter
            if (!selectedBloodGroup.equals("All") && 
                !request.getBloodGroup().equals(selectedBloodGroup)) {
                continue;
            }
            
            LatLng position = new LatLng(request.getLatitude(), request.getLongitude());
            
            // Create marker
            MarkerOptions markerOptions = new MarkerOptions()
                .position(position)
                .title(request.getBloodGroup() + " - " + request.getPatientName())
                .snippet(request.getHospitalName());
            
            mapplsMap.addMarker(markerOptions);
        }
        
        // Set marker click listener
        mapplsMap.setOnMarkerClickListener(marker -> {
            // Find the request for this marker
            for (BloodRequest request : bloodRequests) {
                LatLng markerPos = marker.getPosition();
                if (Math.abs(markerPos.getLatitude() - request.getLatitude()) < 0.0001 &&
                    Math.abs(markerPos.getLongitude() - request.getLongitude()) < 0.0001) {
                    showRequestDetails(request);
                    break;
                }
            }
            return true;
        });
    }
    
    private void showRequestDetails(BloodRequest request) {
        selectedRequest = request;
        
        // Populate bottom sheet
        tvBloodGroup.setText(request.getBloodGroup());
        tvPatientName.setText(request.getPatientName());
        tvHospitalName.setText(request.getHospitalName());
        tvLocation.setText(request.getCity() + ", " + request.getState());
        
        // Calculate distance if current location is available
        if (currentLocation != null) {
            double distance = calculateDistance(
                currentLocation.getLatitude(), currentLocation.getLongitude(),
                request.getLatitude(), request.getLongitude());
            tvDistance.setText(String.format(Locale.getDefault(), "%.1f km away", distance));
        } else {
            tvDistance.setVisibility(View.GONE);
        }
        
        // Setup buttons
        btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(this, BloodRequestDetailActivity.class);
            intent.putExtra("REQUEST_ID", request.getRequestId());
            startActivity(intent);
        });
        
        btnGetDirections.setOnClickListener(v -> {
            // Open Google Maps for directions
            String uri = String.format(Locale.getDefault(),
                "geo:%f,%f?q=%f,%f(%s)",
                request.getLatitude(), request.getLongitude(),
                request.getLatitude(), request.getLongitude(),
                request.getHospitalName());
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            intent.setPackage("com.google.android.apps.maps");
            
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                // Fallback to browser
                intent.setPackage(null);
                startActivity(intent);
            }
        });
        
        // Show bottom sheet
        bottomSheet.setVisibility(View.VISIBLE);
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
                    if (mapplsMap != null) {
                        mapplsMap.animateCamera(CameraUpdateFactory.newLatLngZoom(
                            new LatLng(location.getLatitude(), location.getLongitude()), 12));
                    }
                }
            });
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
                displayMarkersOnMap();
                dialog.dismiss();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Radius of the earth in km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                          @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            }
        }
    }
    
    // MapView lifecycle methods
    @Override
    protected void onStart() {
        super.onStart();
        mapView.onStart();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }
    
    @Override
    protected void onStop() {
        super.onStop();
        mapView.onStop();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }
    
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
    
    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }
}
