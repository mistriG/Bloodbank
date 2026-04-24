# Firebase Setup Guide for Blood Bank App

## Step 1: Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or "Create a project"
3. Enter project name: `BloodBank` (or your preferred name)
4. Accept terms and click Continue
5. Disable Google Analytics (optional) or configure it
6. Click "Create project"

## Step 2: Add Android App to Firebase

1. In Firebase Console, click Android icon or "Add app"
2. Enter Android package name: `com.example.bloodbank`
3. Enter app nickname: `Blood Bank Android`
4. Get your SHA-1 fingerprint:
   ```bash
   # For debug keystore
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   
   # For Windows
   keytool -list -v -keystore "C:\Users\YOUR_USERNAME\.android\debug.keystore" -alias androiddebugkey -storepass android -keypass android
   ```
5. Copy SHA-1 fingerprint and paste in Firebase Console
6. Click "Register app"

## Step 3: Download Configuration File

1. Download `google-services.json` file
2. Place it in your project: `app/google-services.json`
3. **Important**: Verify the file is in the correct location
4. Click "Next" in Firebase Console

## Step 4: Enable Firebase Authentication

### Email/Password Authentication
1. In Firebase Console, go to "Build" > "Authentication"
2. Click "Get Started"
3. Click on "Email/Password" provider
4. Toggle "Enable" switch
5. Click "Save"

### Google Sign-In Authentication
1. Still in Authentication > Sign-in method
2. Click on "Google" provider
3. Toggle "Enable" switch
4. Enter "Project support email"
5. Click "Save"
6. Note down the "Web client ID" (you'll need this)

## Step 5: Set Up Firestore Database

1. Go to "Build" > "Firestore Database"
2. Click "Create database"
3. Choose "Start in test mode" for development
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /{document=**} {
         allow read, write: if request.time < timestamp.date(2025, 12, 31);
       }
     }
   }
   ```
4. Select Cloud Firestore location (e.g., `us-central`)
5. Click "Enable"

### Create Collections (Optional - will be auto-created)
The app will automatically create these collections, but you can pre-create them:

1. **users** collection
   - Fields: userId, fullName, email, phoneNumber, bloodGroup, isDonor, etc.

2. **bloodRequests** collection
   - Fields: requestId, patientName, bloodGroup, hospitalName, city, urgencyLevel, etc.

3. **bloodBanks** collection
   - Fields: bankId, name, address, phoneNumber, bloodInventory, etc.

4. **donationHistory** collection
   - Fields: historyId, donorId, donationDate, bloodBankName, etc.

## Step 6: Enable Cloud Messaging (FCM)

1. Go to "Build" > "Cloud Messaging"
2. No additional setup required - it's enabled by default
3. You can test notifications from the Firebase Console

## Step 7: Update Android Project

### Add Web Client ID
1. In Firebase Console, go to Project Settings
2. Scroll to "Web Client ID" under your Android app
3. Copy the Web Client ID
4. Create or update `app/src/main/res/values/strings.xml`:
   ```xml
   <resources>
       <string name="app_name">Blood Bank</string>
       <string name="default_web_client_id">YOUR_WEB_CLIENT_ID_HERE</string>
   </resources>
   ```

### Verify google-services.json
Ensure `app/google-services.json` contains:
```json
{
  "project_info": {
    "project_number": "YOUR_PROJECT_NUMBER",
    "project_id": "your-project-id",
    ...
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "...",
        "android_client_info": {
          "package_name": "com.example.bloodbank"
        }
      },
      ...
    }
  ]
}
```

## Step 8: Production Security Rules

When ready for production, update Firestore rules:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper functions
    function isSignedIn() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Users collection
    match /users/{userId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn();
      allow update, delete: if isSignedIn() && isOwner(userId);
    }
    
    // Blood Requests
    match /bloodRequests/{requestId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn();
      allow update: if isSignedIn() && 
        (isOwner(resource.data.requestorId) || 
         request.resource.data.diff(resource.data).affectedKeys().hasOnly(['status']));
      allow delete: if isSignedIn() && isOwner(resource.data.requestorId);
    }
    
    // Blood Banks (Read-only for users, write through admin)
    match /bloodBanks/{bankId} {
      allow read: if isSignedIn();
      allow write: if false; // Admin only via Admin SDK
    }
    
    // Donation History
    match /donationHistory/{historyId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn();
      allow update, delete: if isSignedIn() && isOwner(resource.data.donorId);
    }
  }
}
```

## Step 9: Test Firebase Connection

1. Build and run the app
2. Try to register a new user
3. Check Firebase Console > Authentication > Users to see if user was created
4. Check Firestore Database to see if user document was created

## Step 10: Google Maps API Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Select your Firebase project
3. Enable "Maps SDK for Android"
4. Go to "Credentials"
5. Create or use existing API key
6. Restrict API key to Android apps
7. Add your package name and SHA-1 fingerprint
8. Copy the API Key
9. Add to `AndroidManifest.xml`:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_GOOGLE_MAPS_API_KEY" />
   ```

## Troubleshooting

### Common Issues

**1. google-services.json not found**
- Ensure file is in `app/` directory, not `app/src/` or root
- File name must be exactly `google-services.json`
- Sync Gradle after adding the file

**2. SHA-1 fingerprint mismatch**
- Run the keytool command again
- Make sure you're using the correct keystore
- For debug builds, use debug.keystore
- For release builds, use your signing keystore

**3. Google Sign-In fails**
- Verify SHA-1 is added in Firebase Console
- Check Web Client ID is correct in strings.xml
- Ensure Google Sign-In is enabled in Firebase Auth

**4. Firestore permission denied**
- Check security rules allow your operation
- Verify user is authenticated
- Check if rules are in test mode for development

**5. FCM notifications not received**
- Ensure app is not in battery optimization
- Check notification permissions are granted
- Verify FCM token is being generated

## Additional Resources

- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
- [Firebase Authentication](https://firebase.google.com/docs/auth/android/start)
- [Cloud Firestore](https://firebase.google.com/docs/firestore/quickstart)
- [Firebase Cloud Messaging](https://firebase.google.com/docs/cloud-messaging/android/client)
- [Google Maps Android](https://developers.google.com/maps/documentation/android-sdk/start)

## Support

If you encounter issues:
1. Check [Firebase Status Dashboard](https://status.firebase.google.com/)
2. Review [StackOverflow Firebase tag](https://stackoverflow.com/questions/tagged/firebase)
3. Visit [Firebase Community](https://firebase.google.com/community)
