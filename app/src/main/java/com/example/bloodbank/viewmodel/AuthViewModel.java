package com.example.bloodbank.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.bloodbank.models.User;
import com.example.bloodbank.repository.UserRepository;
import com.google.firebase.auth.FirebaseUser;

/**
 * ViewModel for authentication-related operations
 * Manages login, registration, and password reset
 */
public class AuthViewModel extends ViewModel {
    private final UserRepository userRepository;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> authSuccess = new MutableLiveData<>();

    public AuthViewModel() {
        userRepository = UserRepository.getInstance();
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        return userRepository.getCurrentUser();
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getAuthSuccess() {
        return authSuccess;
    }

    // Register new user
    public void registerUser(String email, String password, User userProfile) {
        isLoading.setValue(true);
        userRepository.registerUser(email, password, new UserRepository.RegisterCallback() {
            @Override
            public void onSuccess(FirebaseUser firebaseUser) {
                // Save user profile to Firestore
                userProfile.setUserId(firebaseUser.getUid());
                userRepository.saveUserProfile(userProfile, new UserRepository.SaveCallback() {
                    @Override
                    public void onSuccess() {
                        isLoading.setValue(false);
                        authSuccess.setValue(true);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        isLoading.setValue(false);
                        errorMessage.setValue("Failed to save profile: " + e.getMessage());
                    }
                });
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Registration failed: " + e.getMessage());
            }
        });
    }

    // Login user
    public void loginUser(String email, String password) {
        isLoading.setValue(true);
        userRepository.loginUser(email, password, new UserRepository.LoginCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                isLoading.setValue(false);
                authSuccess.setValue(true);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Login failed: " + e.getMessage());
            }
        });
    }

    // Send password reset email
    public void sendPasswordResetEmail(String email) {
        isLoading.setValue(true);
        userRepository.sendPasswordResetEmail(email, new UserRepository.PasswordResetCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                authSuccess.setValue(true);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to send reset email: " + e.getMessage());
            }
        });
    }

    // Logout user
    public void logoutUser() {
        userRepository.logoutUser();
    }
}
