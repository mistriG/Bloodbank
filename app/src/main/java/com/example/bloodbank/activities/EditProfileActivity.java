package com.example.bloodbank.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bloodbank.R;
import com.example.bloodbank.models.User;
import com.example.bloodbank.repository.UserRepository;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;
import java.util.Map;

/**
 * EditProfileActivity - Edit user profile information
 */
public class EditProfileActivity extends AppCompatActivity {
    
    // UI Components
    private TextInputEditText etFullName, etAge, etPhone, etEmail, etCity, etState;
    private AutoCompleteTextView spinnerBloodGroup, spinnerGender;
    private SwitchMaterial switchDonor, switchAvailable;
    private MaterialButton btnSave;
    private ProgressBar progressBar;
    private View scrollView;
    
    // Data
    private UserRepository userRepository;
    private String currentUserId;
    private User currentUser;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        
        // Initialize
        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        userRepository = UserRepository.getInstance();
        
        initializeViews();
        setupToolbar();
        setupSpinners();
        setupClickListeners();
        loadUserData();
    }
    
    private void initializeViews() {
        etFullName = findViewById(R.id.etFullName);
        etAge = findViewById(R.id.etAge);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etCity = findViewById(R.id.etCity);
        etState = findViewById(R.id.etState);
        spinnerBloodGroup = findViewById(R.id.spinnerBloodGroup);
        spinnerGender = findViewById(R.id.spinnerGender);
        switchDonor = findViewById(R.id.switchDonor);
        switchAvailable = findViewById(R.id.switchAvailable);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);
        scrollView = findViewById(R.id.scrollView);
    }
    
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
    
    private void setupSpinners() {
        // Blood Group Spinner
        String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        ArrayAdapter<String> bloodGroupAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, bloodGroups);
        spinnerBloodGroup.setAdapter(bloodGroupAdapter);
        
        // Gender Spinner
        String[] genders = {"Male", "Female", "Other"};
        ArrayAdapter<String> genderAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, genders);
        spinnerGender.setAdapter(genderAdapter);
    }
    
    private void setupClickListeners() {
        btnSave.setOnClickListener(v -> saveProfile());
        
        // Disable available switch if not a donor
        switchDonor.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!isChecked) {
                switchAvailable.setChecked(false);
            }
        });
    }
    
    private void loadUserData() {
        progressBar.setVisibility(View.VISIBLE);
        scrollView.setVisibility(View.GONE);
        
        userRepository.getUserProfile(currentUserId, new UserRepository.GetUserCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                displayUserData(user);
                progressBar.setVisibility(View.GONE);
                scrollView.setVisibility(View.VISIBLE);
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(EditProfileActivity.this, 
                        "Failed to load profile: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
    
    private void displayUserData(User user) {
        etFullName.setText(user.getFullName());
        etEmail.setText(user.getEmail());
        etPhone.setText(user.getPhoneNumber());
        etAge.setText(user.getAge() > 0 ? String.valueOf(user.getAge()) : "");
        etCity.setText(user.getCity());
        etState.setText(user.getState());
        
        if (user.getBloodGroup() != null) {
            spinnerBloodGroup.setText(user.getBloodGroup(), false);
        }
        
        if (user.getGender() != null) {
            spinnerGender.setText(user.getGender(), false);
        }
        
        switchDonor.setChecked(user.isDonor());
        switchAvailable.setChecked(user.isAvailable());
    }
    
    private void saveProfile() {
        if (!validateInputs()) {
            return;
        }
        
        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);
        
        // Prepare update data
        Map<String, Object> updates = new HashMap<>();
        updates.put("fullName", etFullName.getText().toString().trim());
        updates.put("phoneNumber", etPhone.getText().toString().trim());
        updates.put("bloodGroup", spinnerBloodGroup.getText().toString());
        updates.put("gender", spinnerGender.getText().toString());
        updates.put("city", etCity.getText().toString().trim());
        updates.put("state", etState.getText().toString().trim());
        updates.put("donor", switchDonor.isChecked());
        updates.put("available", switchAvailable.isChecked());
        
        String ageStr = etAge.getText().toString().trim();
        if (!ageStr.isEmpty()) {
            updates.put("age", Integer.parseInt(ageStr));
        }
        
        userRepository.updateUser(currentUserId, updates, new UserRepository.UpdateCallback() {
            @Override
            public void onSuccess() {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(EditProfileActivity.this, 
                        "Profile updated successfully!", 
                        Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(EditProfileActivity.this, 
                        "Failed to update profile: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private boolean validateInputs() {
        // Full Name
        String fullName = etFullName.getText().toString().trim();
        if (fullName.isEmpty()) {
            etFullName.setError("Name is required");
            etFullName.requestFocus();
            return false;
        }
        
        // Phone Number
        String phone = etPhone.getText().toString().trim();
        if (phone.isEmpty()) {
            etPhone.setError("Phone number is required");
            etPhone.requestFocus();
            return false;
        }
        if (phone.length() < 10) {
            etPhone.setError("Enter a valid phone number");
            etPhone.requestFocus();
            return false;
        }
        
        // Blood Group
        if (spinnerBloodGroup.getText().toString().isEmpty()) {
            spinnerBloodGroup.setError("Blood group is required");
            spinnerBloodGroup.requestFocus();
            return false;
        }
        
        // Gender
        if (spinnerGender.getText().toString().isEmpty()) {
            spinnerGender.setError("Gender is required");
            spinnerGender.requestFocus();
            return false;
        }
        
        // City
        String city = etCity.getText().toString().trim();
        if (city.isEmpty()) {
            etCity.setError("City is required");
            etCity.requestFocus();
            return false;
        }
        
        // State
        String state = etState.getText().toString().trim();
        if (state.isEmpty()) {
            etState.setError("State is required");
            etState.requestFocus();
            return false;
        }
        
        return true;
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
