# 🚀 Quick Start Guide - Blood Bank App

## ✅ What's Already Done

1. ✅ `google-services.json` added to `app/` folder
2. ✅ Firebase project connected: **college-project-79433**
3. ✅ Build.gradle files configured with Google Services plugin
4. ✅ All code files created and ready

## ⚠️ What You Need to Do NOW

### Step 1: Get SHA-1 Fingerprint (2 minutes)

Open PowerShell and run:
```powershell
keytool -list -v -keystore "C:\Users\anand\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
```

**Copy the SHA-1 fingerprint** (looks like: `AB:CD:EF:12:34:56...`)

### Step 2: Add SHA-1 to Firebase (3 minutes)

1. Go to https://console.firebase.google.com/
2. Open project: **college-project-79433**
3. Click ⚙️ **Project Settings**
4. Scroll to "Your apps" → Find `com.example.bloodbank`
5. Click **"Add fingerprint"**
6. Paste SHA-1 and Save

### Step 3: Enable Authentication (2 minutes)

Still in Firebase Console:

**A. Enable Email/Password:**
1. Go to **Build** → **Authentication** → **Sign-in method**
2. Click **Email/Password**
3. Toggle **Enable** → Save

**B. Enable Google Sign-In:**
1. Click **Google** provider
2. Toggle **Enable**
3. Select **Project support email** from dropdown
4. Click **Save**

### Step 4: Download Updated google-services.json (1 minute)

1. After enabling Google Sign-In, go back to **Project Settings**
2. Scroll to your app section
3. Click **Download google-services.json** again
4. **Replace** the current file at: `app/google-services.json`

The new file will have `oauth_client` with your Web Client ID.

### Step 5: Update strings.xml (1 minute)

After downloading the updated `google-services.json`:

1. Open the new file and find the **Web Client ID**:
   ```json
   "oauth_client": [
     {
       "client_id": "123456789-abcdefg.apps.googleusercontent.com",  // ← Copy this
       "client_type": 3
     }
   ]
   ```

2. Open `app/src/main/res/values/strings.xml`
3. Replace `YOUR_WEB_CLIENT_ID_HERE.apps.googleusercontent.com` with your actual client ID

### Step 6: Create Firestore Database (3 minutes)

1. In Firebase Console, go to **Build** → **Firestore Database**
2. Click **Create database**
3. Choose **Test mode** (for development)
4. Select location: **asia-south1** (Mumbai) or nearest
5. Click **Enable**

### Step 7: Sync and Build (2 minutes)

In Android Studio:
1. Click **File** → **Sync Project with Gradle Files**
2. Wait for sync to complete
3. If errors appear, click "Try Again"
4. Once successful, click **Build** → **Rebuild Project**

### Step 8: Run the App! (1 minute)

1. Connect your Android device or start emulator
2. Click the **Run ▶️** button
3. App should launch with the Login screen

---

## 🎯 Expected Result

You should see:
- **Login Screen** with:
  - Email/Password fields
  - "Sign in with Google" button
  - Register link
  - Forgot Password link

You can now:
- ✅ Register a new account
- ✅ Login with email/password
- ✅ Use Google Sign-In (after completing OAuth setup)
- ✅ Navigate to Home screen

---

## 🐛 Troubleshooting

### Build fails with "google-services.json not found"
- Verify file is in `app/` folder (not `app/src/`)
- Sync Gradle again

### Google Sign-In doesn't work
- Make sure you added SHA-1 to Firebase
- Verify `oauth_client` array has values in google-services.json
- Check Web Client ID is correct in strings.xml

### Firebase Authentication fails
- Verify Email/Password is enabled in Firebase Console
- Check internet connection
- Look at Logcat for error messages

### App crashes on startup
- Check Logcat for error details
- Verify all dependencies synced properly
- Clean and rebuild project

---

## 📱 What Works Right Now

After setup:
- ✅ User registration with email/password
- ✅ Login with email/password  
- ✅ Google Sign-In (after OAuth setup)
- ✅ Password reset via email
- ✅ Home dashboard navigation
- ✅ Firebase Firestore connection

## 🚧 What Needs Implementation

- Profile screen UI
- Find Donors with map
- Find Blood Banks with map
- Post blood request form
- All other stub activities

---

## 📞 Need Help?

1. Check Logcat for errors: **View** → **Tool Windows** → **Logcat**
2. Review `FIREBASE_SETUP.md` for detailed instructions
3. Check Firebase Console for configuration issues
4. Verify all steps above are completed

---

## ✅ Checklist

Complete these in order:

- [ ] Get SHA-1 fingerprint
- [ ] Add SHA-1 to Firebase Console
- [ ] Enable Email/Password authentication
- [ ] Enable Google Sign-In authentication
- [ ] Download updated google-services.json
- [ ] Update Web Client ID in strings.xml
- [ ] Create Firestore database
- [ ] Sync Gradle
- [ ] Build project
- [ ] Run app on device/emulator
- [ ] Test registration
- [ ] Test login
- [ ] Test Google Sign-In

**Estimated Time: 15-20 minutes total**

---

**Your app is ready to launch! Complete the checklist and you'll be testing in minutes.** 🎉
