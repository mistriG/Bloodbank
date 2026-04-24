package com.example.bloodbank.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.bloodbank.models.User;
import com.example.bloodbank.repository.UserRepository;

import java.util.List;

/**
 * ViewModel for user-related operations
 * Manages user profile and donor search
 */
public class UserViewModel extends ViewModel {
    private final UserRepository userRepository;
    private final MutableLiveData<User> currentUserProfile = new MutableLiveData<>();
    private final MutableLiveData<List<User>> donorsList = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    public UserViewModel() {
        userRepository = UserRepository.getInstance();
    }

    public LiveData<User> getCurrentUserProfile() {
        return currentUserProfile;
    }

    public LiveData<List<User>> getDonorsList() {
        return donorsList;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    // Load user profile
    public void loadUserProfile(String userId) {
        isLoading.setValue(true);
        userRepository.getUserProfile(userId, new UserRepository.GetUserCallback() {
            @Override
            public void onSuccess(User user) {
                isLoading.setValue(false);
                currentUserProfile.setValue(user);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to load profile: " + e.getMessage());
            }
        });
    }

    // Update user profile
    public void updateUserProfile(User user) {
        isLoading.setValue(true);
        userRepository.saveUserProfile(user, new UserRepository.SaveCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                currentUserProfile.setValue(user);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to update profile: " + e.getMessage());
            }
        });
    }

    // Search donors
    public void searchDonors(String bloodGroup, String city) {
        isLoading.setValue(true);
        userRepository.searchDonors(bloodGroup, city, new UserRepository.SearchDonorsCallback() {
            @Override
            public void onSuccess(List<User> donors) {
                isLoading.setValue(false);
                donorsList.setValue(donors);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to search donors: " + e.getMessage());
            }
        });
    }

    // Get all donors
    public void getAllDonors() {
        isLoading.setValue(true);
        userRepository.getAllDonors(new UserRepository.SearchDonorsCallback() {
            @Override
            public void onSuccess(List<User> donors) {
                isLoading.setValue(false);
                donorsList.setValue(donors);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to load donors: " + e.getMessage());
            }
        });
    }
}
