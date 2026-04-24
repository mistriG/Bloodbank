package com.example.bloodbank.repository;

import com.example.bloodbank.models.DonationHistory;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for DonationHistory-related Firebase operations
 */
public class DonationHistoryRepository {
    private static DonationHistoryRepository instance;
    private final FirebaseFirestore db;

    private DonationHistoryRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized DonationHistoryRepository getInstance() {
        if (instance == null) {
            instance = new DonationHistoryRepository();
        }
        return instance;
    }

    // Get donation history for a specific donor
    public void getDonorHistory(String donorId, GetHistoryCallback callback) {
        db.collection("donationHistory")
                .whereEqualTo("donorId", donorId)
                .orderBy("donationDate", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<DonationHistory> historyList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        DonationHistory history = document.toObject(DonationHistory.class);
                        historyList.add(history);
                    }
                    callback.onSuccess(historyList);
                })
                .addOnFailureListener(e -> {
                    // If composite index missing, try without orderBy
                    if (e.getMessage() != null && e.getMessage().contains("FAILED_PRECONDITION")) {
                        getDonorHistoryFallback(donorId, callback);
                    } else {
                        callback.onFailure(e);
                    }
                });
    }
    
    // Fallback query without orderBy
    private void getDonorHistoryFallback(String donorId, GetHistoryCallback callback) {
        db.collection("donationHistory")
                .whereEqualTo("donorId", donorId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<DonationHistory> historyList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        DonationHistory history = document.toObject(DonationHistory.class);
                        historyList.add(history);
                    }
                    // Sort in memory
                    historyList.sort((h1, h2) -> {
                        if (h1.getDonationDate() == null || h2.getDonationDate() == null) return 0;
                        return h2.getDonationDate().compareTo(h1.getDonationDate());
                    });
                    callback.onSuccess(historyList);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Get recent donation history (limit to last N donations)
    public void getRecentDonations(String donorId, int limit, GetHistoryCallback callback) {
        db.collection("donationHistory")
                .whereEqualTo("donorId", donorId)
                .orderBy("donationDate", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<DonationHistory> historyList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        DonationHistory history = document.toObject(DonationHistory.class);
                        historyList.add(history);
                    }
                    callback.onSuccess(historyList);
                })
                .addOnFailureListener(e -> {
                    // If composite index missing, try without orderBy
                    if (e.getMessage() != null && e.getMessage().contains("FAILED_PRECONDITION")) {
                        getRecentDonationsFallback(donorId, limit, callback);
                    } else {
                        callback.onFailure(e);
                    }
                });
    }
    
    // Fallback for recent donations
    private void getRecentDonationsFallback(String donorId, int limit, GetHistoryCallback callback) {
        db.collection("donationHistory")
                .whereEqualTo("donorId", donorId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<DonationHistory> historyList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        DonationHistory history = document.toObject(DonationHistory.class);
                        historyList.add(history);
                    }
                    // Sort in memory
                    historyList.sort((h1, h2) -> {
                        if (h1.getDonationDate() == null || h2.getDonationDate() == null) return 0;
                        return h2.getDonationDate().compareTo(h1.getDonationDate());
                    });
                    // Limit results
                    if (historyList.size() > limit) {
                        historyList = historyList.subList(0, limit);
                    }
                    callback.onSuccess(historyList);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Add new donation record
    public void addDonationRecord(DonationHistory donation, AddHistoryCallback callback) {
        String historyId = db.collection("donationHistory").document().getId();
        donation.setHistoryId(historyId);
        
        db.collection("donationHistory")
                .document(historyId)
                .set(donation)
                .addOnSuccessListener(aVoid -> callback.onSuccess(historyId))
                .addOnFailureListener(callback::onFailure);
    }

    // Get total donation count for a donor
    public void getDonationCount(String donorId, CountCallback callback) {
        db.collection("donationHistory")
                .whereEqualTo("donorId", donorId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int count = queryDocumentSnapshots.size();
                    int totalUnits = 0;
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        DonationHistory history = document.toObject(DonationHistory.class);
                        totalUnits += history.getUnitsdonated();
                    }
                    callback.onSuccess(count, totalUnits);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Callbacks
    public interface GetHistoryCallback {
        void onSuccess(List<DonationHistory> historyList);
        void onFailure(Exception e);
    }

    public interface AddHistoryCallback {
        void onSuccess(String historyId);
        void onFailure(Exception e);
    }
    
    public interface CountCallback {
        void onSuccess(int donationCount, int totalUnits);
        void onFailure(Exception e);
    }
}
