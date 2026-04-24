# Firestore Security Rules Guide

## 🔓 Current Setup: Test Mode (Until Dec 10, 2025)

Your Firestore is currently in **test mode** with these rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.time < timestamp.date(2025, 12, 10);
    }
  }
}
```

**What this means:**
- ✅ Anyone can read/write to your database (good for testing)
- ⚠️ No security until December 10, 2025
- ⚠️ Don't put sensitive data yet
- ✅ Perfect for development and testing

---

## 🛡️ When to Update to Production Rules

**Update to production rules when:**
1. ✅ Authentication is working (can login/register)
2. ✅ Basic CRUD operations tested
3. ✅ Ready for real user data
4. ✅ Before December 10, 2025 deadline

**Recommended timeline:**
- **Week 1-2**: Keep test mode while developing
- **Week 3**: Test with production rules
- **Week 4**: Fully switch to production rules

---

## 🚀 How to Deploy Production Rules

### Method 1: Firebase Console (Easiest)

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select project: **college-project-79433**
3. Click **Firestore Database** → **Rules** tab
4. Open the `firestore.rules` file in your project
5. Copy all the rules
6. Paste into Firebase Console
7. Click **Publish**

### Method 2: Firebase CLI (Advanced)

```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login
firebase login

# Initialize Firebase in your project
firebase init firestore

# Deploy rules
firebase deploy --only firestore:rules
```

---

## 📋 What the Production Rules Do

### **1. Users Collection** (`/users/{userId}`)
```
✅ Read: Anyone authenticated
✅ Create: Only own profile
✅ Update: Only own profile
✅ Delete: Only own profile
```

**Example:**
- ✅ User A can read User B's profile (to see donors)
- ✅ User A can update their own profile
- ❌ User A cannot update User B's profile

### **2. Blood Requests** (`/bloodRequests/{requestId}`)
```
✅ Read: Anyone authenticated
✅ Create: Any authenticated user
✅ Update: Request owner OR status field only
✅ Delete: Request owner only
```

**Example:**
- ✅ Anyone can see blood requests
- ✅ Anyone can create a request
- ✅ Donors can mark request as "fulfilled" (status update)
- ❌ Cannot change other request details

### **3. Blood Banks** (`/bloodBanks/{bankId}`)
```
✅ Read: Anyone authenticated
❌ Write: Admin only (via Admin SDK)
```

**Example:**
- ✅ Anyone can view blood bank list
- ❌ Users cannot add/modify blood banks
- ✅ Admins use Firebase Admin SDK to manage

### **4. Donation History** (`/donationHistory/{historyId}`)
```
✅ Read: Anyone authenticated
✅ Create: Only own history
✅ Update: Only own history
✅ Delete: Only own history
```

---

## 🧪 Testing Your Rules

### In Firebase Console:

1. Go to **Firestore Database** → **Rules** → **Playground**
2. Test scenarios:

**Test 1: Authenticated User Reading**
```
Location: /users/user123
Read: ✅ (if authenticated)
```

**Test 2: User Updating Own Profile**
```
Location: /users/{currentUserId}
Write: ✅ (if userId matches auth.uid)
```

**Test 3: User Updating Other Profile**
```
Location: /users/otherUserId
Write: ❌ (should fail)
```

**Test 4: Unauthenticated Access**
```
Location: /bloodRequests/request123
Read: ❌ (should fail - no auth)
```

---

## ⚠️ Common Issues & Solutions

### Issue 1: "Missing or insufficient permissions"
**Cause:** User not authenticated or trying to access unauthorized data  
**Solution:** 
- Ensure user is logged in
- Check `request.auth != null` in your code
- Verify user is accessing their own data

### Issue 2: Rules don't update immediately
**Cause:** Rules take a few seconds to propagate  
**Solution:** Wait 10-30 seconds after publishing

### Issue 3: Can't write to blood banks
**Cause:** Blood banks require admin access  
**Solution:** 
- For development: Temporarily allow writes in rules
- For production: Use Firebase Admin SDK or Cloud Functions

---

## 🔐 Security Best Practices

### ✅ DO:
- Keep test mode rules only during development
- Update to production rules before launch
- Test rules in Firebase Console playground
- Use authentication for all operations
- Implement user ownership checks
- Log and monitor rule violations

### ❌ DON'T:
- Leave test mode in production
- Store sensitive data during test mode
- Allow unauthenticated write access
- Trust client-side validation only
- Expose admin operations to users

---

## 📅 Action Items

### Before December 10, 2025:

- [ ] Complete authentication flow
- [ ] Test basic CRUD operations in test mode
- [ ] Review production rules in `firestore.rules`
- [ ] Test production rules in Firebase Console
- [ ] Deploy production rules
- [ ] Verify app still works with new rules
- [ ] Monitor for rule violations

### Optional Enhancements:

- [ ] Add field-level validation
- [ ] Implement rate limiting
- [ ] Add data validation (e.g., blood group format)
- [ ] Create custom claims for admin users
- [ ] Set up Cloud Functions for complex logic

---

## 📞 Need Help?

### Firebase Security Rules Documentation:
- [Official Guide](https://firebase.google.com/docs/firestore/security/get-started)
- [Rules Reference](https://firebase.google.com/docs/firestore/security/rules-structure)
- [Testing Rules](https://firebase.google.com/docs/rules/unit-tests)

### Check Your Current Rules:
```
Firebase Console → Firestore Database → Rules tab
```

### Common Questions:

**Q: Can I use both test mode and production rules?**  
A: No, only one set of rules is active at a time.

**Q: Will my app break when I switch to production rules?**  
A: Only if you have unauthenticated requests. Ensure all users are logged in.

**Q: How do I allow admins to manage blood banks?**  
A: Use Firebase Admin SDK in a secure backend or Cloud Functions.

---

## ✅ Summary

**Current Status:**
- 🔓 Test mode active until Dec 10, 2025
- ✅ Good for development
- ⚠️ Update before deadline

**Production Rules:**
- 🛡️ Created in `firestore.rules` file
- ✅ Ready to deploy when needed
- ✅ Properly secures your data

**Next Steps:**
1. Keep developing in test mode
2. Test authentication flow
3. Deploy production rules before deadline
4. Monitor and adjust as needed

---

**Your Firestore database is now set up! Continue developing, and remember to deploy production rules before December 10, 2025.** 🔥🎯
