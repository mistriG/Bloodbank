package com.example.bloodbank.repository;

import com.example.bloodbank.models.BloodRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for BloodRequest-related Firebase operations
 */
public class BloodRequestRepository {
    private static BloodRequestRepository instance;
    private final FirebaseFirestore db;

    private BloodRequestRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized BloodRequestRepository getInstance() {
        if (instance == null) {
            instance = new BloodRequestRepository();
        }
        return instance;
    }

    // Create a new blood request
    public void createBloodRequest(BloodRequest request, CreateCallback callback) {
        String requestId = db.collection("bloodRequests").document().getId();
        request.setRequestId(requestId);
        
        db.collection("bloodRequests")
                .document(requestId)
                .set(request)
                .addOnSuccessListener(aVoid -> callback.onSuccess(requestId))
                .addOnFailureListener(callback::onFailure);
    }

    // Get all active blood requests
    public void getActiveBloodRequests(GetRequestsCallback callback) {
        db.collection("bloodRequests")
                .whereEqualTo("status", "ACTIVE")
                .orderBy("requestDate", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodRequest request = document.toObject(BloodRequest.class);
                        requests.add(request);
                    }
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(e -> {
                    // If composite index missing, try simpler query without orderBy
                    if (e.getMessage() != null && e.getMessage().contains("FAILED_PRECONDITION")) {
                        getActiveBloodRequestsFallback(callback);
                    } else {
                        callback.onFailure(e);
                    }
                });
    }
    
    // Fallback query without orderBy (doesn't require composite index)
    private void getActiveBloodRequestsFallback(GetRequestsCallback callback) {
        db.collection("bloodRequests")
                .whereEqualTo("status", "ACTIVE")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodRequest request = document.toObject(BloodRequest.class);
                        requests.add(request);
                    }
                    // Sort in memory if needed
                    requests.sort((r1, r2) -> {
                        if (r1.getRequestDate() == null || r2.getRequestDate() == null) return 0;
                        return r2.getRequestDate().compareTo(r1.getRequestDate());
                    });
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Search blood requests by blood group and city
    public void searchBloodRequests(String bloodGroup, String city, GetRequestsCallback callback) {
        Query query = db.collection("bloodRequests")
                .whereEqualTo("status", "ACTIVE");
        
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            query = query.whereEqualTo("bloodGroup", bloodGroup);
        }
        if (city != null && !city.isEmpty()) {
            query = query.whereEqualTo("city", city);
        }
        
        query.orderBy("requestDate", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodRequest request = document.toObject(BloodRequest.class);
                        requests.add(request);
                    }
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(e -> {
                    // If composite index missing, try without orderBy
                    if (e.getMessage() != null && e.getMessage().contains("FAILED_PRECONDITION")) {
                        searchBloodRequestsFallback(bloodGroup, city, callback);
                    } else {
                        callback.onFailure(e);
                    }
                });
    }
    
    // Fallback search without orderBy
    private void searchBloodRequestsFallback(String bloodGroup, String city, GetRequestsCallback callback) {
        Query query = db.collection("bloodRequests")
                .whereEqualTo("status", "ACTIVE");
        
        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            query = query.whereEqualTo("bloodGroup", bloodGroup);
        }
        if (city != null && !city.isEmpty()) {
            query = query.whereEqualTo("city", city);
        }
        
        query.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodRequest request = document.toObject(BloodRequest.class);
                        requests.add(request);
                    }
                    // Sort in memory
                    requests.sort((r1, r2) -> {
                        if (r1.getRequestDate() == null || r2.getRequestDate() == null) return 0;
                        return r2.getRequestDate().compareTo(r1.getRequestDate());
                    });
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Get blood requests by user
    public void getUserBloodRequests(String userId, GetRequestsCallback callback) {
        db.collection("bloodRequests")
                .whereEqualTo("requestorId", userId)
                .orderBy("requestDate", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodRequest request = document.toObject(BloodRequest.class);
                        requests.add(request);
                    }
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(e -> {
                    // If composite index missing, try without orderBy
                    if (e.getMessage() != null && e.getMessage().contains("FAILED_PRECONDITION")) {
                        getUserBloodRequestsFallback(userId, callback);
                    } else {
                        callback.onFailure(e);
                    }
                });
    }
    
    // Fallback query without orderBy
    private void getUserBloodRequestsFallback(String userId, GetRequestsCallback callback) {
        db.collection("bloodRequests")
                .whereEqualTo("requestorId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodRequest> requests = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodRequest request = document.toObject(BloodRequest.class);
                        requests.add(request);
                    }
                    // Sort in memory
                    requests.sort((r1, r2) -> {
                        if (r1.getRequestDate() == null || r2.getRequestDate() == null) return 0;
                        return r2.getRequestDate().compareTo(r1.getRequestDate());
                    });
                    callback.onSuccess(requests);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Update blood request status
    public void updateRequestStatus(String requestId, String status, UpdateCallback callback) {
        db.collection("bloodRequests")
                .document(requestId)
                .update("status", status)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onFailure);
    }

    // Delete blood request
    public void deleteBloodRequest(String requestId, DeleteCallback callback) {
        db.collection("bloodRequests")
                .document(requestId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onFailure);
    }
    
    // Get a single blood request by ID
    public void getBloodRequestById(String requestId, GetRequestCallback callback) {
        db.collection("bloodRequests")
                .document(requestId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        BloodRequest request = documentSnapshot.toObject(BloodRequest.class);
                        callback.onSuccess(request);
                    } else {
                        callback.onFailure(new Exception("Request not found"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Callbacks
    public interface CreateCallback {
        void onSuccess(String requestId);
        void onFailure(Exception e);
    }

    public interface GetRequestsCallback {
        void onSuccess(List<BloodRequest> requests);
        void onFailure(Exception e);
    }

    public interface UpdateCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public interface DeleteCallback {
        void onSuccess();
        void onFailure(Exception e);
    }
    
    public interface GetRequestCallback {
        void onSuccess(BloodRequest request);
        void onFailure(Exception e);
    }
}
