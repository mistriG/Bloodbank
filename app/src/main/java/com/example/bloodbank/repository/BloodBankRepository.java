package com.example.bloodbank.repository;

import com.example.bloodbank.models.BloodBank;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for BloodBank-related Firebase operations
 */
public class BloodBankRepository {
    private static BloodBankRepository instance;
    private final FirebaseFirestore db;

    private BloodBankRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized BloodBankRepository getInstance() {
        if (instance == null) {
            instance = new BloodBankRepository();
        }
        return instance;
    }

    // Get all blood banks
    public void getAllBloodBanks(GetBloodBanksCallback callback) {
        db.collection("bloodBanks")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodBank> bloodBanks = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodBank bloodBank = document.toObject(BloodBank.class);
                        bloodBanks.add(bloodBank);
                    }
                    callback.onSuccess(bloodBanks);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Search blood banks by city
    public void searchBloodBanksByCity(String city, GetBloodBanksCallback callback) {
        db.collection("bloodBanks")
                .whereEqualTo("city", city)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<BloodBank> bloodBanks = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        BloodBank bloodBank = document.toObject(BloodBank.class);
                        bloodBanks.add(bloodBank);
                    }
                    callback.onSuccess(bloodBanks);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Get blood bank by ID
    public void getBloodBankById(String bankId, GetBloodBankCallback callback) {
        db.collection("bloodBanks")
                .document(bankId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        BloodBank bloodBank = documentSnapshot.toObject(BloodBank.class);
                        callback.onSuccess(bloodBank);
                    } else {
                        callback.onFailure(new Exception("Blood Bank not found"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Callbacks
    public interface GetBloodBanksCallback {
        void onSuccess(List<BloodBank> bloodBanks);
        void onFailure(Exception e);
    }

    public interface GetBloodBankCallback {
        void onSuccess(BloodBank bloodBank);
        void onFailure(Exception e);
    }
}
