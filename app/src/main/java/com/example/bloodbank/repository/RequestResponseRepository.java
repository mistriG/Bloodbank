package com.example.bloodbank.repository;

import com.example.bloodbank.models.RequestResponse;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository for managing donor responses to blood requests
 */
public class RequestResponseRepository {
    private static RequestResponseRepository instance;
    private final FirebaseFirestore db;

    private RequestResponseRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized RequestResponseRepository getInstance() {
        if (instance == null) {
            instance = new RequestResponseRepository();
        }
        return instance;
    }

    // Add donor response to a blood request
    public void addResponse(RequestResponse response, ResponseCallback callback) {
        String responseId = db.collection("requestResponses").document().getId();
        response.setResponseId(responseId);
        
        db.collection("requestResponses")
                .document(responseId)
                .set(response)
                .addOnSuccessListener(aVoid -> callback.onSuccess(responseId))
                .addOnFailureListener(callback::onFailure);
    }

    // Get all responses for a specific blood request
    public void getRequestResponses(String requestId, GetResponsesCallback callback) {
        db.collection("requestResponses")
                .whereEqualTo("requestId", requestId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<RequestResponse> responses = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        RequestResponse response = document.toObject(RequestResponse.class);
                        responses.add(response);
                    }
                    callback.onSuccess(responses);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Get acceptance count for multiple requests (batch query)
    public void getAcceptanceCountsForRequests(List<String> requestIds, CountsCallback callback) {
        if (requestIds == null || requestIds.isEmpty()) {
            callback.onSuccess(new HashMap<>());
            return;
        }

        db.collection("requestResponses")
                .whereIn("requestId", requestIds.size() > 10 ? requestIds.subList(0, 10) : requestIds)
                .whereEqualTo("status", "ACCEPTED")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Map<String, Integer> counts = new HashMap<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        RequestResponse response = document.toObject(RequestResponse.class);
                        String reqId = response.getRequestId();
                        counts.put(reqId, counts.getOrDefault(reqId, 0) + 1);
                    }
                    callback.onSuccess(counts);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Get count of acceptances for a single request
    public void getAcceptanceCount(String requestId, CountCallback callback) {
        db.collection("requestResponses")
                .whereEqualTo("requestId", requestId)
                .whereEqualTo("status", "ACCEPTED")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int count = queryDocumentSnapshots.size();
                    callback.onSuccess(count);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Check if a donor has already responded to a request
    public void hasDonorResponded(String requestId, String donorId, CheckCallback callback) {
        db.collection("requestResponses")
                .whereEqualTo("requestId", requestId)
                .whereEqualTo("donorId", donorId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    boolean hasResponded = !queryDocumentSnapshots.isEmpty();
                    callback.onCheck(hasResponded);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Callbacks
    public interface ResponseCallback {
        void onSuccess(String responseId);
        void onFailure(Exception e);
    }

    public interface GetResponsesCallback {
        void onSuccess(List<RequestResponse> responses);
        void onFailure(Exception e);
    }

    public interface CountCallback {
        void onSuccess(int count);
        void onFailure(Exception e);
    }
    
    public interface CountsCallback {
        void onSuccess(Map<String, Integer> counts);
        void onFailure(Exception e);
    }

    public interface CheckCallback {
        void onCheck(boolean hasResponded);
        void onFailure(Exception e);
    }
}
