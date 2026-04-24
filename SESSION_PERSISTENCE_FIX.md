# Session Persistence & Blood Group Save - Implementation Guide

## 🔧 Issues Fixed

### 1. ✅ User Gets Logged Out on App Restart
**Problem:** User had to login again every time the app was restarted.

**Solution:** Added session persistence check in `LoginActivity.onCreate()`

**How it works:**
- Firebase Auth automatically maintains user sessions
- On app start, we check if `FirebaseAuth.getCurrentUser()` is not null
- If user is logged in, skip login screen and go directly to `HomeActivity`

### 2. ✅ Blood Group Selection Not Saved
**Problem:** When user selected their blood group, it wasn't saved to their profile.

**Solution:** Added automatic profile update when blood group is selected.

**How it works:**
- When user taps a blood group in `HomeActivity`, it triggers the callback
- Callback calls `saveBloodGroupToProfile(bloodGroup)`
- Method updates Firestore document: `users/{userId}` with the selected blood group
- User sees confirmation toast message

---

## 📁 Files Modified

### 1. `LoginActivity.java`
```java
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    
    // ✅ NEW: Check if user is already logged in
    FirebaseAuth auth = FirebaseAuth.getInstance();
    if (auth.getCurrentUser() != null) {
        // User is already logged in, go directly to home
        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
        finish();
        return;
    }
    
    // Continue with normal login flow...
}
```

**What changed:**
- Added session check before inflating layout
- If user is logged in, redirect to `HomeActivity` immediately
- This prevents unnecessary login screen display

---

### 2. `HomeActivity.java`

#### **A. Updated Blood Group Selection Callback**
```java
private void setupBloodGroupsRecyclerView() {
    List<String> bloodGroups = Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    bloodGroupAdapter = new BloodGroupAdapter(bloodGroups, bloodGroup -> {
        // ✅ NEW: Save to profile
        saveBloodGroupToProfile(bloodGroup);
        Toast.makeText(this, "Blood Group Updated: " + bloodGroup, Toast.LENGTH_SHORT).show();
    });
    
    rvBloodGroups.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    rvBloodGroups.setAdapter(bloodGroupAdapter);
}
```

#### **B. Added Save Method**
```java
/**
 * Save selected blood group to user's Firestore profile
 */
private void saveBloodGroupToProfile(String bloodGroup) {
    String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    
    // Update blood group in Firestore
    Map<String, Object> updates = new HashMap<>();
    updates.put("bloodGroup", bloodGroup);
    
    FirebaseFirestore.getInstance()
            .collection("users")
            .document(userId)
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                // Successfully updated
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to update blood group: " + e.getMessage(), 
                        Toast.LENGTH_SHORT).show();
            });
}
```

#### **C. Fixed Logout Functionality**
```java
private void handleLogout() {
    // ✅ NEW: Sign out from Firebase Auth
    FirebaseAuth.getInstance().signOut();
    
    Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    
    // Go back to login screen
    Intent intent = new Intent(this, LoginActivity.class);
    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
    startActivity(intent);
    finish();
}
```

**What changed:**
- Added `FirebaseAuth.getInstance().signOut()` to properly sign out
- Clear activity stack to prevent back navigation after logout
- Show success message to user

#### **D. Added Imports**
```java
import com.example.bloodbank.models.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
```

---

## 🔥 How Firebase Session Works

### **Firebase Auth Auto-Persistence:**
Firebase Authentication SDK automatically persists user sessions:

1. **On Login:**
   - Firebase stores auth token locally (encrypted)
   - Token persists across app restarts
   - Token includes expiration (usually 1 hour, auto-refreshed)

2. **On App Start:**
   - Firebase SDK checks for valid token
   - If valid, `getCurrentUser()` returns user object
   - If expired, refreshes token automatically
   - If refresh fails, returns null (user needs to login)

3. **On Logout:**
   - Calling `signOut()` clears the token
   - `getCurrentUser()` returns null
   - User must login again

---

## 📊 User Flow Diagrams

### **Before Fix (Login Every Time):**
```
App Launch
    ↓
LoginActivity (Always)
    ↓
User enters credentials
    ↓
HomeActivity
```

### **After Fix (Session Persistence):**
```
App Launch
    ↓
LoginActivity.onCreate()
    ↓
Check: getCurrentUser() != null?
    ↓ YES                    ↓ NO
HomeActivity         Show Login Screen
(Skip login)              ↓
                    User logs in
                          ↓
                    HomeActivity
```

### **Blood Group Selection Flow:**
```
User taps blood group (e.g., "A+")
    ↓
BloodGroupAdapter callback triggered
    ↓
saveBloodGroupToProfile("A+") called
    ↓
Firestore.collection("users").document(userId).update({"bloodGroup": "A+"})
    ↓
Success → Toast: "Blood Group Updated: A+"
Failure → Toast: Error message
```

---

## 🧪 Testing Checklist

### **Session Persistence:**
- [ ] Login to the app
- [ ] Close the app completely (swipe away from recents)
- [ ] Open the app again
- [ ] ✅ Should go directly to HomeActivity (no login screen)

### **Blood Group Save:**
- [ ] Login to the app
- [ ] On Home screen, tap a blood group (e.g., "O+")
- [ ] See toast: "Blood Group Updated: O+"
- [ ] Open Firebase Console → Firestore Database
- [ ] Check your user document: `users/{yourUserId}`
- [ ] ✅ Should see: `bloodGroup: "O+"`

### **Logout:**
- [ ] Tap menu → Logout
- [ ] See toast: "Logged out successfully"
- [ ] ✅ Should be on LoginActivity
- [ ] Press back button
- [ ] ✅ Should NOT go back to HomeActivity (stack cleared)

### **Session After Logout:**
- [ ] Logout from the app
- [ ] Close the app
- [ ] Open the app again
- [ ] ✅ Should show LoginActivity (not HomeActivity)

---

## 🔍 Firestore Data Structure

After selecting blood group, your user document looks like:

```json
{
  "userId": "xyz123...",
  "name": "John Doe",
  "email": "john@example.com",
  "bloodGroup": "A+",     ← NEW: Saved automatically
  "phone": "+1234567890",
  "isDonor": false,
  "createdAt": "2025-11-10T...",
  "city": "Mumbai",
  "state": "Maharashtra"
}
```

---

## 🚀 Benefits

### **For Users:**
1. ✅ No need to login every time
2. ✅ Blood group saved automatically
3. ✅ Better user experience
4. ✅ Faster app access

### **For Development:**
1. ✅ Standard Firebase auth pattern
2. ✅ Automatic token refresh
3. ✅ Secure token storage
4. ✅ Real-time profile sync

---

## ⚠️ Important Notes

### **1. Initial User Document:**
When a user first registers, make sure to create their Firestore document:
```java
// In RegisterActivity or AuthViewModel after registration:
User newUser = new User();
newUser.setUserId(firebaseUser.getUid());
newUser.setEmail(email);
// ... other fields
userRepository.saveUserProfile(newUser, callback);
```

### **2. Handle Null User:**
Always check if user is logged in before accessing user data:
```java
if (FirebaseAuth.getInstance().getCurrentUser() != null) {
    String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
    // Safe to proceed
} else {
    // Redirect to login
}
```

### **3. Firestore Security Rules:**
Make sure your Firestore rules allow users to update their own profile:
```javascript
match /users/{userId} {
  allow read: if request.auth != null;
  allow update: if request.auth != null && request.auth.uid == userId;
}
```

---

## 🐛 Troubleshooting

### **Issue: Still shows login screen after app restart**
**Possible causes:**
1. User didn't successfully login (check Firebase console for user)
2. Firebase initialization issue (check `google-services.json`)
3. Network issues during token refresh

**Solution:**
- Check Logcat for Firebase errors
- Verify user exists in Firebase Console → Authentication
- Ensure device has internet connection

### **Issue: Blood group not saving**
**Possible causes:**
1. User document doesn't exist in Firestore
2. Firestore security rules denying update
3. Network issues

**Solution:**
- Check Logcat for Firestore errors
- Verify user document exists: Firestore Console → users/{userId}
- Check security rules in Firestore Console
- Check error toast message for details

### **Issue: User can go back after logout**
**Possible causes:**
- Not using proper intent flags
- Not calling `finish()` after startActivity

**Solution:**
- Already fixed in the code with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`

---

## 📝 Summary

✅ **Session Persistence Implemented:**
- User stays logged in across app restarts
- Firebase Auth handles token management automatically
- No code needed for token refresh

✅ **Blood Group Auto-Save Implemented:**
- Blood group saved to Firestore on selection
- Real-time update to user profile
- User feedback via toast messages

✅ **Logout Properly Implemented:**
- Firebase sign out called
- Activity stack cleared
- Clean transition to login screen

---

## 🎯 Next Steps

After Gradle sync and build:

1. **Test the app:**
   - Login and verify session persistence
   - Select blood group and check Firestore
   - Test logout functionality

2. **Optional Enhancements:**
   - Show loading indicator during blood group save
   - Highlight user's saved blood group on app launch
   - Add success animation on blood group selection

3. **Production Considerations:**
   - Add analytics for blood group selections
   - Monitor Firestore write operations
   - Implement offline persistence for blood group

---

**Your app now properly maintains user sessions and saves blood group selections!** 🎉🩸
