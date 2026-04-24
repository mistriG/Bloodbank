package com.example.bloodbank.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.bloodbank.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * SettingsActivity - App settings and preferences
 * Manages notification preferences, privacy settings, and account options
 */
public class SettingsActivity extends AppCompatActivity {
    
    private SharedPreferences sharedPreferences;
    
    // Switches
    private SwitchMaterial switchRequestNotifications;
    private SwitchMaterial switchDonationReminders;
    private SwitchMaterial switchChatNotifications;
    private SwitchMaterial switchProfileVisible;
    private SwitchMaterial switchShareLocation;
    
    // TextViews
    private TextView tvChangePassword;
    private TextView tvUpdateEmail;
    private TextView tvDeleteAccount;
    private TextView tvPrivacyPolicy;
    private TextView tvTermsConditions;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("BloodBankPrefs", MODE_PRIVATE);
        
        // Setup toolbar
        setupToolbar();
        
        // Initialize views
        initializeViews();
        
        // Load saved preferences
        loadPreferences();
        
        // Setup listeners
        setupListeners();
    }
    
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
    
    private void initializeViews() {
        // Notification switches
        switchRequestNotifications = findViewById(R.id.switchRequestNotifications);
        switchDonationReminders = findViewById(R.id.switchDonationReminders);
        switchChatNotifications = findViewById(R.id.switchChatNotifications);
        
        // Privacy switches
        switchProfileVisible = findViewById(R.id.switchProfileVisible);
        switchShareLocation = findViewById(R.id.switchShareLocation);
        
        // Account options
        tvChangePassword = findViewById(R.id.tvChangePassword);
        tvUpdateEmail = findViewById(R.id.tvUpdateEmail);
        tvDeleteAccount = findViewById(R.id.tvDeleteAccount);
        
        // About options
        tvPrivacyPolicy = findViewById(R.id.tvPrivacyPolicy);
        tvTermsConditions = findViewById(R.id.tvTermsConditions);
    }
    
    private void loadPreferences() {
        // Load notification preferences
        switchRequestNotifications.setChecked(
                sharedPreferences.getBoolean("request_notifications", true));
        switchDonationReminders.setChecked(
                sharedPreferences.getBoolean("donation_reminders", true));
        switchChatNotifications.setChecked(
                sharedPreferences.getBoolean("chat_notifications", true));
        
        // Load privacy preferences
        switchProfileVisible.setChecked(
                sharedPreferences.getBoolean("profile_visible", true));
        switchShareLocation.setChecked(
                sharedPreferences.getBoolean("share_location", true));
    }
    
    private void setupListeners() {
        // Notification switches
        switchRequestNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePreference("request_notifications", isChecked);
            Toast.makeText(this, 
                    "Blood request notifications " + (isChecked ? "enabled" : "disabled"), 
                    Toast.LENGTH_SHORT).show();
        });
        
        switchDonationReminders.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePreference("donation_reminders", isChecked);
            Toast.makeText(this, 
                    "Donation reminders " + (isChecked ? "enabled" : "disabled"), 
                    Toast.LENGTH_SHORT).show();
        });
        
        switchChatNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePreference("chat_notifications", isChecked);
            Toast.makeText(this, 
                    "Message notifications " + (isChecked ? "enabled" : "disabled"), 
                    Toast.LENGTH_SHORT).show();
        });
        
        // Privacy switches
        switchProfileVisible.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePreference("profile_visible", isChecked);
            Toast.makeText(this, 
                    "Profile visibility " + (isChecked ? "enabled" : "disabled"), 
                    Toast.LENGTH_SHORT).show();
        });
        
        switchShareLocation.setOnCheckedChangeListener((buttonView, isChecked) -> {
            savePreference("share_location", isChecked);
            Toast.makeText(this, 
                    "Location sharing " + (isChecked ? "enabled" : "disabled"), 
                    Toast.LENGTH_SHORT).show();
        });
        
        // Account options
        tvChangePassword.setOnClickListener(v -> handleChangePassword());
        tvUpdateEmail.setOnClickListener(v -> handleUpdateEmail());
        tvDeleteAccount.setOnClickListener(v -> handleDeleteAccount());
        
        // About options
        tvPrivacyPolicy.setOnClickListener(v -> {
            Toast.makeText(this, "Opening Privacy Policy...", Toast.LENGTH_SHORT).show();
            // TODO: Open privacy policy URL or activity
        });
        
        tvTermsConditions.setOnClickListener(v -> {
            Toast.makeText(this, "Opening Terms & Conditions...", Toast.LENGTH_SHORT).show();
            // TODO: Open terms URL or activity
        });
    }
    
    private void savePreference(String key, boolean value) {
        sharedPreferences.edit().putBoolean(key, value).apply();
    }
    
    private void handleChangePassword() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null && user.getEmail() != null) {
            FirebaseAuth.getInstance().sendPasswordResetEmail(user.getEmail())
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, 
                                "Password reset email sent to " + user.getEmail(), 
                                Toast.LENGTH_LONG).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, 
                                "Failed to send reset email: " + e.getMessage(), 
                                Toast.LENGTH_SHORT).show();
                    });
        }
    }
    
    private void handleUpdateEmail() {
        Toast.makeText(this, "Email update feature - Coming soon", Toast.LENGTH_SHORT).show();
        // TODO: Implement email update with re-authentication
    }
    
    private void handleDeleteAccount() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Account")
                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    // Confirm again
                    new AlertDialog.Builder(this)
                            .setTitle("Final Confirmation")
                            .setMessage("This will permanently delete all your data including donation history. Continue?")
                            .setPositiveButton("Yes, Delete", (dialog2, which2) -> {
                                performAccountDeletion();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    
    private void performAccountDeletion() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            user.delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Account deleted successfully", Toast.LENGTH_SHORT).show();
                        // TODO: Also delete user data from Firestore
                        // Navigate to login screen
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, 
                                "Failed to delete account. Please re-login and try again.", 
                                Toast.LENGTH_LONG).show();
                    });
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
