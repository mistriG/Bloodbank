package com.example.bloodbank.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.example.bloodbank.R;
import com.example.bloodbank.adapters.DonationHistoryAdapter;
import com.example.bloodbank.models.DonationHistory;
import com.example.bloodbank.models.User;
import com.example.bloodbank.repository.DonationHistoryRepository;
import com.example.bloodbank.repository.UserRepository;
import com.example.bloodbank.utils.BadgeHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

/**
 * ProfileActivity - Display user profile with achievements and donation history
 */
public class ProfileActivity extends AppCompatActivity {
    
    // UI Components
    private ImageView ivProfileImage, ivBadge;
    private TextView tvUserName, tvEmail, tvBloodGroup, tvBloodGroupBadge, tvAge, tvGender, tvPhone, tvAddress;
    private TextView tvBadgeTitle, tvDonationCount, tvDonorStatus, tvLastDonation;
    private TextView tvViewAll, tvNoDonations;
    private TextView tvProfileCompletionPercent, tvProfileCompletionMessage;
    private ProgressBar progressBarProfileCompletion;
    private LinearLayout profileCompletionSection;
    private RecyclerView recyclerViewDonations;
    private MaterialButton btnEditProfile, btnShareProfile;
    private ProgressBar progressBar;
    private View scrollView;
    private MaterialCardView donorStatusCard;
    private LinearLayout badgeLayout;
    
    // Repositories
    private UserRepository userRepository;
    private DonationHistoryRepository donationHistoryRepository;
    
    // Adapter
    private DonationHistoryAdapter donationAdapter;
    
    // Data
    private String currentUserId;
    private User currentUser;
    private int totalDonations = 0;
    private int totalUnits = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize repositories
        userRepository = UserRepository.getInstance();
        donationHistoryRepository = DonationHistoryRepository.getInstance();
        
        // Get current user ID
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        } else {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        initializeViews();
        
        // Setup toolbar
        setupToolbar();
        
        // Setup RecyclerView
        setupRecyclerView();
        
        // Setup click listeners
    }

    private void initializeViews() {
        ivProfileImage = findViewById(R.id.ivProfileImage);
        ivBadge = findViewById(R.id.ivBadge);
        tvUserName = findViewById(R.id.tvUserName);
        tvEmail = findViewById(R.id.tvEmail);
        tvBloodGroup = findViewById(R.id.tvBloodGroup);
        tvBloodGroupBadge = findViewById(R.id.tvBloodGroupBadge);
        tvAge = findViewById(R.id.tvAge);
        tvGender = findViewById(R.id.tvGender);
        tvPhone = findViewById(R.id.tvPhone);
        tvAddress = findViewById(R.id.tvAddress);
        tvBadgeTitle = findViewById(R.id.tvBadgeTitle);
        tvDonationCount = findViewById(R.id.tvDonationCount);
        tvDonorStatus = findViewById(R.id.tvDonorStatus);
        tvLastDonation = findViewById(R.id.tvLastDonation);
        tvViewAll = findViewById(R.id.tvViewAll);
        tvNoDonations = findViewById(R.id.tvNoDonations);
        tvProfileCompletionPercent = findViewById(R.id.tvProfileCompletionPercent);
        tvProfileCompletionMessage = findViewById(R.id.tvProfileCompletionMessage);
        progressBarProfileCompletion = findViewById(R.id.progressBarProfileCompletion);
        profileCompletionSection = findViewById(R.id.profileCompletionSection);
        recyclerViewDonations = findViewById(R.id.recyclerViewDonations);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnShareProfile = findViewById(R.id.btnShareProfile);
        progressBar = findViewById(R.id.progressBar);
        scrollView = findViewById(R.id.scrollView);
        donorStatusCard = findViewById(R.id.donorStatusCard);
        badgeLayout = findViewById(R.id.badgeLayout);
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
        donationAdapter = new DonationHistoryAdapter(donation -> {
            // Handle donation item click if needed
            Toast.makeText(this, "Donation at " + donation.getBloodBankName(), 
                    Toast.LENGTH_SHORT).show();
        });
        recyclerViewDonations.setAdapter(donationAdapter);
    }

    private void setupClickListeners() {
        tvViewAll.setOnClickListener(v -> {
            // Navigate to full donation history
            Intent intent = new Intent(this, DonationHistoryActivity.class);
            startActivity(intent);
        });

        btnEditProfile.setOnClickListener(v -> {
            // Navigate to edit profile activity
            Intent intent = new Intent(this, EditProfileActivity.class);
            startActivity(intent);
        });

        btnShareProfile.setOnClickListener(v -> {
            // Share profile details
            shareProfile();
        });
    }

    private void loadUserProfile() {
        progressBar.setVisibility(View.VISIBLE);
        scrollView.setVisibility(View.GONE);
        
        userRepository.getUserProfile(currentUserId, new UserRepository.GetUserCallback() {
            @Override
            public void onSuccess(User user) {
                currentUser = user;
                displayUserProfile(user);
                loadDonationHistory();
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, 
                        "Failed to load profile: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayUserProfile(User user) {
        // Basic Information
        tvUserName.setText(user.getFullName() != null ? user.getFullName() : "User");
        tvEmail.setText(user.getEmail() != null ? user.getEmail() : "");
        
        // Blood Group - Display in badge and details
        String bloodGroup = user.getBloodGroup() != null ? user.getBloodGroup() : "N/A";
        tvBloodGroup.setText(bloodGroup);
        tvBloodGroupBadge.setText(bloodGroup);
        
        // Personal Details
        tvAge.setText(user.getAge() > 0 ? user.getAge() + " years" : "Not specified");
        tvGender.setText(user.getGender() != null ? user.getGender() : "Not specified");
        tvPhone.setText(user.getPhoneNumber() != null ? user.getPhoneNumber() : "Not specified");
        
        // Address
        String address = "";
        if (user.getCity() != null && user.getState() != null) {
            address = user.getCity() + ", " + user.getState();
        } else if (user.getAddress() != null) {
            address = user.getAddress();
        } else {
            address = "Not specified";
        }
        tvAddress.setText(address);
        
        // Calculate and display profile completion
        calculateProfileCompletion(user);
        
        // Donor Status
        if (user.isDonor()) {
            donorStatusCard.setVisibility(View.VISIBLE);
            tvDonorStatus.setText(user.isAvailable() ? "Active Donor" : "Inactive");
            tvDonorStatus.setTextColor(user.isAvailable() ? 
                    getColor(R.color.status_active) : getColor(R.color.status_pending));
            
            if (user.getLastDonationDate() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                tvLastDonation.setText(sdf.format(user.getLastDonationDate()));
            } else {
                tvLastDonation.setText("No donation yet");
            }
        } else {
            donorStatusCard.setVisibility(View.GONE);
        }
    }

    private void calculateProfileCompletion(User user) {
        int totalFields = 10; // Total profile fields
        int completedFields = 0;
        
        // Check each field
        if (user.getFullName() != null && !user.getFullName().isEmpty()) completedFields++;
        if (user.getEmail() != null && !user.getEmail().isEmpty()) completedFields++;
        if (user.getBloodGroup() != null && !user.getBloodGroup().isEmpty()) completedFields++;
        if (user.getAge() > 0) completedFields++;
        if (user.getGender() != null && !user.getGender().isEmpty()) completedFields++;
        if (user.getPhoneNumber() != null && !user.getPhoneNumber().isEmpty()) completedFields++;
        if (user.getCity() != null && !user.getCity().isEmpty()) completedFields++;
        if (user.getState() != null && !user.getState().isEmpty()) completedFields++;
        if (user.getLatitude() != 0 && user.getLongitude() != 0) completedFields++;
        if (user.isDonor()) completedFields++;
        
        // Calculate percentage
        int percentage = (completedFields * 100) / totalFields;
        
        // If 100% complete, hide the progress section permanently
        if (percentage == 100) {
            profileCompletionSection.setVisibility(View.GONE);
        } else {
            // Show the section if not complete
            profileCompletionSection.setVisibility(View.VISIBLE);
            
            // Update UI
            progressBarProfileCompletion.setProgress(percentage);
            tvProfileCompletionPercent.setText(percentage + "%");
            
            // Set message based on completion
            if (percentage >= 70) {
                tvProfileCompletionMessage.setText("Almost there! Tap to complete remaining fields");
                tvProfileCompletionMessage.setTextColor(getColor(R.color.status_pending));
            } else {
                tvProfileCompletionMessage.setText("Tap to complete your profile and increase visibility");
                tvProfileCompletionMessage.setTextColor(getColor(android.R.color.darker_gray));
            }
            
            // Add click listener to profile completion section
            profileCompletionSection.setOnClickListener(v -> {
                Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
                startActivityForResult(intent, 100);
            });
        }
    }

    private void shareProfile() {
        if (currentUser == null) return;
        
        String shareText = "🩸 Blood Donor Profile\n\n" +
                "Name: " + (currentUser.getFullName() != null ? currentUser.getFullName() : "N/A") + "\n" +
                "Blood Group: " + (currentUser.getBloodGroup() != null ? currentUser.getBloodGroup() : "N/A") + "\n" +
                "Location: " + (currentUser.getCity() != null ? currentUser.getCity() + ", " + currentUser.getState() : "N/A") + "\n" +
                "Contact: " + (currentUser.getPhoneNumber() != null ? currentUser.getPhoneNumber() : "N/A") + "\n\n" +
                "Download Blood Bank App to save lives!";
        
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Blood Donor Profile");
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
        startActivity(Intent.createChooser(shareIntent, "Share Profile via"));
    }

    private void loadDonationHistory() {
        // Load donation count first
        donationHistoryRepository.getDonationCount(currentUserId, 
                new DonationHistoryRepository.CountCallback() {
            @Override
            public void onSuccess(int donationCount, int units) {
                totalDonations = donationCount;
                totalUnits = units;
                updateBadge(donationCount);
                
                // Load recent donations
                loadRecentDonations();
            }

            @Override
            public void onFailure(Exception e) {
                updateBadge(0);
                loadRecentDonations();
            }
        });
    }

    private void loadRecentDonations() {
        donationHistoryRepository.getRecentDonations(currentUserId, 5, 
                new DonationHistoryRepository.GetHistoryCallback() {
            @Override
            public void onSuccess(List<DonationHistory> historyList) {
                progressBar.setVisibility(View.GONE);
                scrollView.setVisibility(View.VISIBLE);
                
                if (historyList != null && !historyList.isEmpty()) {
                    recyclerViewDonations.setVisibility(View.VISIBLE);
                    tvNoDonations.setVisibility(View.GONE);
                    donationAdapter.setDonationHistory(historyList);
                } else {
                    recyclerViewDonations.setVisibility(View.GONE);
                    tvNoDonations.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Exception e) {
                progressBar.setVisibility(View.GONE);
                scrollView.setVisibility(View.VISIBLE);
                recyclerViewDonations.setVisibility(View.GONE);
                tvNoDonations.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateBadge(int donationCount) {
        BadgeHelper.Badge badge = BadgeHelper.getBadge(donationCount);
        
        ivBadge.setImageResource(badge.iconResId);
        tvBadgeTitle.setText(badge.title);
        tvDonationCount.setText(donationCount + " Donation" + (donationCount != 1 ? "s" : ""));
        
        // Show motivational message
        if (donationCount > 0) {
            String message = BadgeHelper.getMotivationalMessage(donationCount);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload profile when returning from edit
        loadUserProfile();
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // Reload profile after editing (requestCode 100 is from EditProfileActivity)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            loadUserProfile();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
