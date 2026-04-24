package com.example.bloodbank.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.bloodbank.models.BloodRequest;
import com.example.bloodbank.repository.BloodRequestRepository;

import java.util.List;

/**
 * ViewModel for blood request operations
 * Manages creating, viewing, and updating blood requests
 */
public class BloodRequestViewModel extends ViewModel {
    private final BloodRequestRepository repository;
    private final MutableLiveData<List<BloodRequest>> bloodRequests = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> operationSuccess = new MutableLiveData<>();

    public BloodRequestViewModel() {
        repository = BloodRequestRepository.getInstance();
    }

    public LiveData<List<BloodRequest>> getBloodRequests() {
        return bloodRequests;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getOperationSuccess() {
        return operationSuccess;
    }

    // Create new blood request
    public void createBloodRequest(BloodRequest request) {
        isLoading.setValue(true);
        repository.createBloodRequest(request, new BloodRequestRepository.CreateCallback() {
            @Override
            public void onSuccess(String requestId) {
                isLoading.setValue(false);
                operationSuccess.setValue(true);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to create request: " + e.getMessage());
            }
        });
    }

    // Load all active blood requests
    public void loadActiveBloodRequests() {
        isLoading.setValue(true);
        repository.getActiveBloodRequests(new BloodRequestRepository.GetRequestsCallback() {
            @Override
            public void onSuccess(List<BloodRequest> requests) {
                isLoading.setValue(false);
                bloodRequests.setValue(requests);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to load requests: " + e.getMessage());
            }
        });
    }

    // Search blood requests
    public void searchBloodRequests(String bloodGroup, String city) {
        isLoading.setValue(true);
        repository.searchBloodRequests(bloodGroup, city, new BloodRequestRepository.GetRequestsCallback() {
            @Override
            public void onSuccess(List<BloodRequest> requests) {
                isLoading.setValue(false);
                bloodRequests.setValue(requests);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to search requests: " + e.getMessage());
            }
        });
    }

    // Load user's blood requests
    public void loadUserBloodRequests(String userId) {
        isLoading.setValue(true);
        repository.getUserBloodRequests(userId, new BloodRequestRepository.GetRequestsCallback() {
            @Override
            public void onSuccess(List<BloodRequest> requests) {
                isLoading.setValue(false);
                bloodRequests.setValue(requests);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to load your requests: " + e.getMessage());
            }
        });
    }

    // Update request status
    public void updateRequestStatus(String requestId, String status) {
        isLoading.setValue(true);
        repository.updateRequestStatus(requestId, status, new BloodRequestRepository.UpdateCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                operationSuccess.setValue(true);
            }

            @Override
            public void onFailure(Exception e) {
                isLoading.setValue(false);
                errorMessage.setValue("Failed to update status: " + e.getMessage());
            }
        });
    }
}
