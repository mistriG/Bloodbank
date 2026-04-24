package com.example.bloodbank.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.bloodbank.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for User-related Firebase operations
 * Handles user authentication and Firestore database operations
 */
public class UserRepository {
    private static UserRepository instance;
    private final FirebaseAuth firebaseAuth;
    private final FirebaseFirestore db;
    private final MutableLiveData<FirebaseUser> currentUser;

    private UserRepository() {
        firebaseAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = new MutableLiveData<>();
        currentUser.setValue(firebaseAuth.getCurrentUser());
    }

    public static synchronized UserRepository getInstance() {
        if (instance == null) {
            instance = new UserRepository();
        }
        return instance;
    }

    // Get current logged-in user
    public LiveData<FirebaseUser> getCurrentUser() {
        return currentUser;
    }

    // Register new user with email and password
    public void registerUser(String email, String password, RegisterCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        currentUser.setValue(user);
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // Login user with email and password
    public void loginUser(String email, String password, LoginCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        currentUser.setValue(user);
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // Logout user
    public void logoutUser() {
        firebaseAuth.signOut();
        currentUser.setValue(null);
    }

    // Send password reset email
    public void sendPasswordResetEmail(String email, PasswordResetCallback callback) {
        firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException());
                    }
                });
    }

    // Save user profile to Firestore
    public void saveUserProfile(User user, SaveCallback callback) {
        db.collection("users")
                .document(user.getUserId())
                .set(user)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onFailure);
    }

    // Get user profile from Firestore
    public void getUserProfile(String userId, GetUserCallback callback) {
        db.collection("users")
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        callback.onSuccess(user);
                    } else {
                        callback.onFailure(new Exception("User not found"));
                    }
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Search donors by blood group and location
    public void searchDonors(String bloodGroup, String city, SearchDonorsCallback callback) {
        db.collection("users")
                .whereEqualTo("isDonor", true)
                .whereEqualTo("isAvailable", true)
                .whereEqualTo("bloodGroup", bloodGroup)
                .whereEqualTo("city", city)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> donors = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        User donor = document.toObject(User.class);
                        donors.add(donor);
                    }
                    callback.onSuccess(donors);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Get all donors
    public void getAllDonors(SearchDonorsCallback callback) {
        db.collection("users")
                .whereEqualTo("isDonor", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<User> donors = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        User donor = document.toObject(User.class);
                        donors.add(donor);
                    }
                    callback.onSuccess(donors);
                })
                .addOnFailureListener(callback::onFailure);
    }

    // Update user profile in Firestore
    public void updateUser(String userId, java.util.Map<String, Object> updates, UpdateCallback callback) {
        db.collection("users")
                .document(userId)
                .update(updates)
                .addOnSuccessListener(aVoid -> callback.onSuccess())
                .addOnFailureListener(callback::onFailure);
    }

    // Callbacks
    public interface RegisterCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(Exception e);
    }

    public interface LoginCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(Exception e);
    }

    public interface PasswordResetCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public interface SaveCallback {
        void onSuccess();
        void onFailure(Exception e);
    }

    public interface GetUserCallback {
        void onSuccess(User user);
        void onFailure(Exception e);
    }

    public interface SearchDonorsCallback {
        void onSuccess(List<User> donors);
        void onFailure(Exception e);
    }

    public interface UpdateCallback {
        void onSuccess();
        void onFailure(Exception e);
    }
}
