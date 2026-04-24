package com.example.bloodbank.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bloodbank.R;
import com.example.bloodbank.models.BloodRequest;
import com.example.bloodbank.repository.BloodRequestRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Locale;

/**
 * Activity to display detailed information about a blood request
 */
public class BloodRequestDetailActivity extends AppCompatActivity {
    
    private TextView tvBloodGroup, tvPatientName, tvHospitalName, tvHospitalAddress;
    private TextView tvLocation, tvUrgency, tvUnitsRequired, tvContactNumber;
    private TextView tvRequiredByDate, tvAdditionalNotes, tvStatus;
    private MaterialButton btnContact, btnGetDirections;
    private ProgressBar progressBar;
    private View detailsLayout;
    
    private String requestId;
    private BloodRequest currentRequest;
    private BloodRequestRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_request_detail);

        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Initialize repository
        repository = BloodRequestRepository.getInstance();
        
        // Get request ID from intent
        requestId = getIntent().getStringExtra("REQUEST_ID");
        
        if (requestId != null) {
            loadRequestDetails();
        } else {
            Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initializeViews() {
        tvBloodGroup = findViewById(R.id.tvBloodGroup);
        tvPatientName = findViewById(R.id.tvPatientName);
        tvHospitalName = findViewById(R.id.tvHospitalName);
        tvHospitalAddress = findViewById(R.id.tvHospitalAddress);
        tvLocation = findViewById(R.id.tvLocation);
        tvUrgency = findViewById(R.id.tvUrgency);
        tvUnitsRequired = findViewById(R.id.tvUnitsRequired);
        tvContactNumber = findViewById(R.id.tvContactNumber);
        tvRequiredByDate = findViewById(R.id.tvRequiredByDate);
        tvAdditionalNotes = findViewById(R.id.tvAdditionalNotes);
        tvStatus = findViewById(R.id.tvStatus);
        btnContact = findViewById(R.id.btnContact);
        btnGetDirections = findViewById(R.id.btnGetDirections);
        progressBar = findViewById(R.id.progressBar);
        detailsLayout = findViewById(R.id.detailsLayout);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadRequestDetails() {
        progressBar.setVisibility(View.VISIBLE);
        detailsLayout.setVisibility(View.GONE);
        
        repository.getBloodRequestById(requestId, new BloodRequestRepository.GetRequestCallback() {
            @Override
            public void onSuccess(BloodRequest request) {
                currentRequest = request;
                displayRequestDetails(request);
                progressBar.setVisibility(View.GONE);
                detailsLayout.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(BloodRequestDetailActivity.this, 
                        "Failed to load request: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayRequestDetails(BloodRequest request) {
        tvBloodGroup.setText(request.getBloodGroup());
        tvPatientName.setText(request.getPatientName());
        tvHospitalName.setText(request.getHospitalName());
        tvHospitalAddress.setText(request.getHospitalAddress() != null ? 
                request.getHospitalAddress() : "Not specified");
        tvLocation.setText(request.getCity() + ", " + request.getState());
        tvUrgency.setText(request.getUrgencyLevel());
        
        // Set urgency color
        int urgencyColor;
        switch (request.getUrgencyLevel() != null ? request.getUrgencyLevel() : "NORMAL") {
            case "CRITICAL":
                urgencyColor = getColor(R.color.status_urgent);
                break;
            case "URGENT":
                urgencyColor = getColor(R.color.status_pending);
                break;
            default:
                urgencyColor = getColor(R.color.status_active);
                break;
        }
        tvUrgency.setBackgroundColor(urgencyColor);
        
        tvUnitsRequired.setText(String.valueOf(request.getUnitsRequired()) + " units");
        tvContactNumber.setText(request.getRequestorPhone() != null ? 
                request.getRequestorPhone() : "Not available");
        
        // Format dates
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        if (request.getRequiredByDate() != null) {
            tvRequiredByDate.setText(sdf.format(request.getRequiredByDate()));
        } else {
            tvRequiredByDate.setText("Not specified");
        }
        
        tvAdditionalNotes.setText(request.getAdditionalNotes() != null && 
                !request.getAdditionalNotes().isEmpty() ? 
                request.getAdditionalNotes() : "No additional notes");
        
        tvStatus.setText(request.getStatus());
        
        // Setup contact button
        btnContact.setOnClickListener(v -> {
            if (request.getRequestorPhone() != null && !request.getRequestorPhone().isEmpty()) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + request.getRequestorPhone()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Contact number not available", Toast.LENGTH_SHORT).show();
            }
        });
        
        // Setup directions button
        btnGetDirections.setOnClickListener(v -> {
            if (request.getLatitude() != 0 && request.getLongitude() != 0) {
                Uri gmmIntentUri = Uri.parse("geo:" + request.getLatitude() + "," + 
                        request.getLongitude() + "?q=" + request.getHospitalName());
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                if (mapIntent.resolveActivity(getPackageManager()) != null) {
                    startActivity(mapIntent);
                } else {
                    Toast.makeText(this, "Google Maps not installed", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
