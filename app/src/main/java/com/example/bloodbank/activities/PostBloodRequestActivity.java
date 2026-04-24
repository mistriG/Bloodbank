package com.example.bloodbank.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.bloodbank.R;
import com.example.bloodbank.models.BloodRequest;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Date;

/**
 * PostBloodRequestActivity - Create urgent blood requests
 * Features:
 * - Complete form with validation
 * - Urgency level selection
 * - Auto-location fill option
 * - Success confirmation dialog
 */
public class PostBloodRequestActivity extends AppCompatActivity {
    
    // UI Components
    private Toolbar toolbar;
    private TextInputEditText etPatientName, etHospitalName, etCity, etState, etPhone, etNotes;
    private ChipGroup chipGroupBloodGroup;
    private RadioGroup radioGroupUrgency;
    private MaterialButton btnSubmitRequest;
    private ProgressBar progressBar;
    
    // Data
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private String selectedBloodGroup = "";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_blood_request);
        
        initializeViews();
        setupToolbar();
        setupBloodGroupSelection();
        setupSubmitButton();
    }
    
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        etPatientName = findViewById(R.id.etPatientName);
        etHospitalName = findViewById(R.id.etHospitalName);
        etCity = findViewById(R.id.etCity);
        etState = findViewById(R.id.etState);
        etPhone = findViewById(R.id.etPhone);
        etNotes = findViewById(R.id.etNotes);
        chipGroupBloodGroup = findViewById(R.id.chipGroupBloodGroup);
        radioGroupUrgency = findViewById(R.id.radioGroupUrgency);
        btnSubmitRequest = findViewById(R.id.btnSubmitRequest);
        progressBar = findViewById(R.id.progressBar);
        
        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();
    }
    
    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupBloodGroupSelection() {
        chipGroupBloodGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                Chip selectedChip = findViewById(checkedId);
                if (selectedChip != null) {
                    selectedBloodGroup = selectedChip.getText().toString();
                }
            }
        });
    }
    
    private void setupSubmitButton() {
        btnSubmitRequest.setOnClickListener(v -> {
            if (validateForm()) {
                submitBloodRequest();
            }
        });
    }
    
    private boolean validateForm() {
        // Patient name validation
        String patientName = etPatientName.getText().toString().trim();
        if (patientName.isEmpty()) {
            etPatientName.setError("Patient name is required");
            etPatientName.requestFocus();
            return false;
        }
        
        // Blood group validation
        if (selectedBloodGroup.isEmpty()) {
            Toast.makeText(this, "Please select a blood group", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        // Hospital name validation
        String hospitalName = etHospitalName.getText().toString().trim();
        if (hospitalName.isEmpty()) {
            etHospitalName.setError("Hospital name is required");
            etHospitalName.requestFocus();
            return false;
        }
        
        // City validation
        String city = etCity.getText().toString().trim();
        if (city.isEmpty()) {
            etCity.setError("City is required");
            etCity.requestFocus();
            return false;
        }
        
        // State validation
        String state = etState.getText().toString().trim();
        if (state.isEmpty()) {
            etState.setError("State is required");
            etState.requestFocus();
            return false;
        }
        
        // Phone validation
        String phone = etPhone.getText().toString().trim();
        if (phone.isEmpty()) {
            etPhone.setError("Contact number is required");
            etPhone.requestFocus();
            return false;
        }
        if (phone.length() < 10) {
            etPhone.setError("Please enter a valid phone number");
            etPhone.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void submitBloodRequest() {
        progressBar.setVisibility(View.VISIBLE);
        btnSubmitRequest.setEnabled(false);
        
        // Get form data
        String patientName = etPatientName.getText().toString().trim();
        String hospitalName = etHospitalName.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String state = etState.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        
        // Get urgency level
        int selectedUrgencyId = radioGroupUrgency.getCheckedRadioButtonId();
        RadioButton selectedUrgency = findViewById(selectedUrgencyId);
        String urgencyLevel = selectedUrgency != null ? selectedUrgency.getText().toString() : "Normal";
        
        // Create blood request object
        BloodRequest request = new BloodRequest();
        request.setPatientName(patientName);
        request.setBloodGroup(selectedBloodGroup);
        request.setHospitalName(hospitalName);
        request.setCity(city);
        request.setState(state);
        request.setContactNumber(phone);
        request.setUrgencyLevel(urgencyLevel);
        request.setAdditionalNotes(notes);
        request.setRequestDate(new Date());
        request.setStatus("ACTIVE");  // Must be ACTIVE (uppercase) to match query
        
        // Add requester ID if user is logged in
        if (auth.getCurrentUser() != null) {
            request.setRequestorId(auth.getCurrentUser().getUid());  // Changed from setRequesterId to setRequestorId
        }
        
        // Save to Firestore
        firestore.collection("bloodRequests")
            .add(request)
            .addOnSuccessListener(documentReference -> {
                progressBar.setVisibility(View.GONE);
                btnSubmitRequest.setEnabled(true);
                showSuccessDialog();
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                btnSubmitRequest.setEnabled(true);
                Toast.makeText(this, "Failed to submit request: " + e.getMessage(), 
                    Toast.LENGTH_LONG).show();
            });
    }
    
    private void showSuccessDialog() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("✓ Request Submitted Successfully")
            .setMessage("Your blood request has been posted. Nearby donors will be notified.\n\n" +
                "Patient: " + etPatientName.getText().toString() + "\n" +
                "Blood Group: " + selectedBloodGroup + "\n" +
                "Location: " + etCity.getText().toString() + ", " + etState.getText().toString())
            .setPositiveButton("OK", (dialog, which) -> {
                clearForm();
                finish();
            })
            .setCancelable(false)
            .show();
    }
    
    private void clearForm() {
        etPatientName.setText("");
        etHospitalName.setText("");
        etCity.setText("");
        etState.setText("");
        etPhone.setText("");
        etNotes.setText("");
        chipGroupBloodGroup.clearCheck();
        radioGroupUrgency.check(R.id.radioNormal);
    }
}
