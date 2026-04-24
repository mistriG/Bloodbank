package com.example.bloodbank.activities;

import android.animation.ObjectAnimator;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import com.example.bloodbank.R;
import com.example.bloodbank.models.Donor;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * DonorRegistrationActivity - Step-by-step donor registration wizard
 * Features:
 * - Multi-step registration form with progress indicator
 * - Form validation at each step
 * - Motivational badges and gamification
 * - Success celebration screen
 */
public class DonorRegistrationActivity extends AppCompatActivity {
    
    // Current step
    private int currentStep = 1;
    
    // UI Components
    private Toolbar toolbar;
    private TextView tvStepIndicator;
    private ProgressBar progressIndicator;
    private CardView cardStep1, cardStep2, cardStep3;
    private ProgressBar progressBar;
    
    // Step 1 - Personal Info
    private TextInputEditText etFullName, etAge;
    private RadioGroup radioGroupGender;
    private MaterialButton btnNext1;
    
    // Step 2 - Blood & Contact Info
    private ChipGroup chipGroupBloodGroup;
    private TextInputEditText etPhone, etEmail;
    private MaterialButton btnBack1, btnNext2;
    
    // Step 3 - Location Info
    private TextInputEditText etCity, etState, etLastDonation;
    private MaterialButton btnBack2, btnSubmit;
    
    // Data
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private String selectedBloodGroup = "";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_registration);
        
        initializeViews();
        setupToolbar();
        setupStepNavigation();
        setupBloodGroupSelection();
    }
    
    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvStepIndicator = findViewById(R.id.tvStepIndicator);
        progressIndicator = findViewById(R.id.progressIndicator);
        progressBar = findViewById(R.id.progressBar);
        
        // Step cards
        cardStep1 = findViewById(R.id.cardStep1);
        cardStep2 = findViewById(R.id.cardStep2);
        cardStep3 = findViewById(R.id.cardStep3);
        
        // Step 1
        etFullName = findViewById(R.id.etFullName);
        etAge = findViewById(R.id.etAge);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        btnNext1 = findViewById(R.id.btnNext1);
        
        // Step 2
        chipGroupBloodGroup = findViewById(R.id.chipGroupBloodGroup);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        btnBack1 = findViewById(R.id.btnBack1);
        btnNext2 = findViewById(R.id.btnNext2);
        
        // Step 3
        etCity = findViewById(R.id.etCity);
        etState = findViewById(R.id.etState);
        etLastDonation = findViewById(R.id.etLastDonation);
        btnBack2 = findViewById(R.id.btnBack2);
        btnSubmit = findViewById(R.id.btnSubmit);
        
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
    
    private void setupStepNavigation() {
        btnNext1.setOnClickListener(v -> {
            if (validateStep1()) {
                goToStep(2);
            }
        });
        
        btnBack1.setOnClickListener(v -> goToStep(1));
        
        btnNext2.setOnClickListener(v -> {
            if (validateStep2()) {
                goToStep(3);
            }
        });
        
        btnBack2.setOnClickListener(v -> goToStep(2));
        
        btnSubmit.setOnClickListener(v -> {
            if (validateStep3()) {
                submitDonorRegistration();
            }
        });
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
    
    private void goToStep(int step) {
        currentStep = step;
        
        // Hide all cards
        cardStep1.setVisibility(View.GONE);
        cardStep2.setVisibility(View.GONE);
        cardStep3.setVisibility(View.GONE);
        
        // Show current card with animation
        CardView currentCard = null;
        int progress = 0;
        String stepText = "";
        
        switch (step) {
            case 1:
                currentCard = cardStep1;
                progress = 33;
                stepText = "Step 1 of 3: Personal Information";
                break;
            case 2:
                currentCard = cardStep2;
                progress = 66;
                stepText = "Step 2 of 3: Blood & Contact Details";
                break;
            case 3:
                currentCard = cardStep3;
                progress = 100;
                stepText = "Step 3 of 3: Location Details";
                break;
        }
        
        if (currentCard != null) {
            currentCard.setVisibility(View.VISIBLE);
            currentCard.setAlpha(0f);
            currentCard.animate().alpha(1f).setDuration(300).start();
        }
        
        // Update progress
        tvStepIndicator.setText(stepText);
        ObjectAnimator.ofInt(progressIndicator, "progress", progress)
            .setDuration(300)
            .start();
    }
    
    private boolean validateStep1() {
        String fullName = etFullName.getText().toString().trim();
        if (fullName.isEmpty()) {
            etFullName.setError("Name is required");
            etFullName.requestFocus();
            return false;
        }
        
        String ageStr = etAge.getText().toString().trim();
        if (ageStr.isEmpty()) {
            etAge.setError("Age is required");
            etAge.requestFocus();
            return false;
        }
        
        int age = Integer.parseInt(ageStr);
        if (age < 18 || age > 65) {
            etAge.setError("Age must be between 18 and 65");
            etAge.requestFocus();
            return false;
        }
        
        if (radioGroupGender.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Please select gender", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    private boolean validateStep2() {
        if (selectedBloodGroup.isEmpty()) {
            Toast.makeText(this, "Please select blood group", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        String phone = etPhone.getText().toString().trim();
        if (phone.isEmpty()) {
            etPhone.setError("Phone number is required");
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
    
    private boolean validateStep3() {
        String city = etCity.getText().toString().trim();
        if (city.isEmpty()) {
            etCity.setError("City is required");
            etCity.requestFocus();
            return false;
        }
        
        String state = etState.getText().toString().trim();
        if (state.isEmpty()) {
            etState.setError("State is required");
            etState.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void submitDonorRegistration() {
        progressBar.setVisibility(View.VISIBLE);
        btnSubmit.setEnabled(false);
        
        // Collect all form data
        String fullName = etFullName.getText().toString().trim();
        int age = Integer.parseInt(etAge.getText().toString().trim());
        
        int selectedGenderId = radioGroupGender.getCheckedRadioButtonId();
        RadioButton selectedGenderBtn = findViewById(selectedGenderId);
        String gender = selectedGenderBtn.getText().toString();
        
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String state = etState.getText().toString().trim();
        String lastDonation = etLastDonation.getText().toString().trim();
        
        // Create donor object
        Donor donor = new Donor();
        donor.setName(fullName);
        donor.setAge(age);
        donor.setGender(gender);
        donor.setBloodGroup(selectedBloodGroup);
        donor.setPhoneNumber(phone);
        donor.setEmail(email);
        donor.setCity(city);
        donor.setState(state);
        donor.setLocation(city + ", " + state);
        donor.setLastDonation(lastDonation.isEmpty() ? "Not recorded" : lastDonation);
        donor.setAvailable(true);
        
        // Add user ID if logged in
        if (auth.getCurrentUser() != null) {
            donor.setDonorId(auth.getCurrentUser().getUid());
        }
        
        // Save to Firestore
        firestore.collection("donors")
            .add(donor)
            .addOnSuccessListener(documentReference -> {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                showSuccessDialog();
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                btnSubmit.setEnabled(true);
                Toast.makeText(this, "Registration failed: " + e.getMessage(), 
                    Toast.LENGTH_LONG).show();
            });
    }
    
    private void showSuccessDialog() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("🎉 Welcome, Life Saver!")
            .setMessage("Thank you for registering as a blood donor!\n\n" +
                "You've taken the first step in saving lives. " +
                "When someone nearby needs " + selectedBloodGroup + " blood, we'll notify you.\n\n" +
                "Remember: One donation can save up to 3 lives!")
            .setPositiveButton("Share with Friends", (dialog, which) -> {
                Toast.makeText(this, "Share feature coming soon!", Toast.LENGTH_SHORT).show();
                finish();
            })
            .setNegativeButton("Done", (dialog, which) -> finish())
            .setCancelable(false)
            .show();
    }
}
