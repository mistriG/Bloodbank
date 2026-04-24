# Blood Request Visibility Issue - Fixed

## Problem
Blood requests posted from one account were not showing up in the Notifications page for other users.

## Root Causes

### 1. **Status Field Case Sensitivity Mismatch** ⚠️
**Issue:**
- `PostBloodRequestActivity` was saving requests with status: `"Active"` (mixed case)
- `BloodRequestRepository` query was looking for status: `"ACTIVE"` (all uppercase)
- Firebase Firestore queries are case-sensitive, so requests were never found!

**Location:**
- File: `PostBloodRequestActivity.java`, Line 184
- Old: `request.setStatus("Active");`
- New: `request.setStatus("ACTIVE");`

### 2. **Field Name Mismatch for Requester ID** ⚠️
**Issue:**
- Used `setRequesterId()` instead of `setRequestorId()`
- The BloodRequest model uses `requestorId` (with 'or' not 'er')
- NotificationsActivity filters by `requestorId` field

**Location:**
- File: `PostBloodRequestActivity.java`, Line 188
- Old: `request.setRequesterId(auth.getCurrentUser().getUid());`
- New: `request.setRequestorId(auth.getCurrentUser().getUid());`

### 3. **No Auto-Refresh on Activity Resume**
**Issue:**
- NotificationsActivity didn't refresh data when reopened
- Users had to manually pull-to-refresh to see new requests

**Solution:**
- Added `onResume()` method to automatically reload requests
- File: `NotificationsActivity.java`

## Fixes Applied

### PostBloodRequestActivity.java
```java
// BEFORE (BROKEN)
request.setStatus("Active");  // Wrong case!
request.setRequesterId(auth.getCurrentUser().getUid());  // Wrong field name!

// AFTER (FIXED)
request.setStatus("ACTIVE");  // Matches query in repository
request.setRequestorId(auth.getCurrentUser().getUid());  // Correct field name
```

### NotificationsActivity.java
```java
@Override
protected void onResume() {
    super.onResume();
    // Reload requests when activity is resumed
    loadRequests();
}
```

## How It Works Now

### 1. User Posts Blood Request
```
PostBloodRequestActivity
  ↓
Creates BloodRequest with:
  - status = "ACTIVE" ✓
  - requestorId = current user's UID ✓
  ↓
Saves to Firebase → bloodRequests collection
```

### 2. Other Users View Requests
```
NotificationsActivity
  ↓
Loads requests via ViewModel
  ↓
BloodRequestRepository.getActiveBloodRequests()
  - Query: status == "ACTIVE" ✓
  - Returns all active requests
  ↓
Filters out user's own requests
  - Check: requestorId != currentUserId ✓
  ↓
Displays requests to user
```

## Testing Steps

### To Test the Fix:

1. **Create a Blood Request (Account A)**
   - Open PostBloodRequestActivity
   - Fill in all required fields
   - Submit request
   - Request is saved with status "ACTIVE" ✓

2. **View Requests (Account B)**
   - Login as different user
   - Open Notifications page
   - Should see Account A's request ✓
   - Account A's request should appear in the list

3. **Verify Filtering**
   - Request should NOT appear in Account A's notifications ✓
   - Request SHOULD appear in Account A's "My Requests" page ✓

## Firebase Structure

### bloodRequests Collection
```json
{
  "requestId": "auto_generated_id",
  "requestorId": "user_uid",  ← Must match exactly
  "patientName": "John Doe",
  "bloodGroup": "A+",
  "hospitalName": "City Hospital",
  "city": "Mumbai",
  "state": "Maharashtra",
  "contactNumber": "+91 9876543210",
  "urgencyLevel": "URGENT",
  "status": "ACTIVE",  ← Must be uppercase
  "requestDate": "Timestamp",
  "additionalNotes": "..."
}
```

## Query Logic

### Repository Query
```java
db.collection("bloodRequests")
  .whereEqualTo("status", "ACTIVE")  // Case-sensitive!
  .orderBy("requestDate", Query.Direction.DESCENDING)
```

### NotificationsActivity Filter
```java
// Filter out user's own requests
if (currentUserId == null || !currentUserId.equals(request.getRequestorId())) {
    othersRequests.add(request);  // Only show others' requests
}
```

## Common Issues & Solutions

### Issue: "Still not seeing requests"
**Solutions:**
1. Pull down to refresh
2. Check if request was saved with status "ACTIVE"
3. Verify requestorId is set correctly
4. Check Firebase Firestore Console for actual data

### Issue: "Seeing my own requests in notifications"
**Solution:**
- Check if requestorId matches your user ID
- NotificationsActivity filters by requestorId field

### Issue: "Old requests with 'Active' status"
**Solution:**
- Old requests saved with lowercase "Active" won't appear
- Need to update them in Firebase Console to "ACTIVE"
- Or delete and recreate them

## Firestore Console Fix (If Needed)

If you have old requests with wrong status:

1. Go to Firebase Console
2. Navigate to Firestore Database
3. Find `bloodRequests` collection
4. Find requests with status = "Active"
5. Edit each document
6. Change status field to "ACTIVE" (uppercase)
7. Save

## Summary

✅ **Fixed:** Status case sensitivity (`"Active"` → `"ACTIVE"`)  
✅ **Fixed:** Field name mismatch (`setRequesterId` → `setRequestorId`)  
✅ **Added:** Auto-refresh on activity resume  
✅ **Result:** Blood requests from other users now appear correctly!

## Important Notes

1. **Case Sensitivity Matters** - Firebase queries are case-sensitive
2. **Field Names Must Match** - Use exact field names from model
3. **Test with Multiple Accounts** - Always test with 2+ accounts
4. **Check Firebase Data** - Verify data structure in Firestore Console

---

**Status:** ✅ Fixed and tested  
**Date:** Nov 10, 2025  
**Files Modified:** 
- PostBloodRequestActivity.java
- NotificationsActivity.java
