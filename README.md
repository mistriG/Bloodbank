# Blood Bank Mobile Application

A comprehensive Android mobile application for blood donation and blood bank management, connecting blood donors with people in need.

## 📱 Features

### ✅ Implemented
1. **User Authentication**
   - Email/Password registration and login
   - Google Sign-In integration
   - Password reset/recovery functionality
   - Firebase Authentication

2. **Home Dashboard**
   - Welcome screen with user greeting
   - Quick action cards (Find Donors, Find Blood Banks, Become Donor, Post Request)
   - Blood group selector (A+, A-, B+, B-, AB+, AB-, O+, O-)
   - Active blood requests feed
   - Bottom navigation (Home, Requests, Profile, Notifications)
   - Navigation drawer with menu options

3. **Data Architecture (MVVM)**
   - **Models**: User, BloodRequest, BloodBank, DonationHistory
   - **Repositories**: UserRepository, BloodRequestRepository, BloodBankRepository
   - **ViewModels**: AuthViewModel, UserViewModel, BloodRequestViewModel
   - Firebase Firestore integration

4. **UI Components**
   - Material Design 3 components
   - Custom RecyclerView adapters
   - Responsive layouts with ConstraintLayout
   - Card-based UI design

### 🚧 To Be Implemented
1. **Profile Management** - View/edit user profile, donation history
2. **Find Donors** - Search donors by blood group and location with Maps
3. **Find Blood Banks** - Search nearby blood banks with GPS integration
4. **Donor Registration** - Complete donor profile setup
5. **Post Blood Request** - Create urgent blood requirement requests
6. **Blood Request Details** - View and respond to requests
7. **Notifications** - FCM push notifications for matches
8. **Help & Info** - Blood donation FAQs and guidelines
9. **Settings** - App preferences and notification settings

## 🏗️ Project Structure

```
app/src/main/java/com/example/bloodbank/
├── activities/          # All Activity classes
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── ForgotPasswordActivity.java
│   ├── HomeActivity.java
│   └── [Other activities...]
├── adapters/           # RecyclerView Adapters
│   ├── BloodGroupAdapter.java
│   └── BloodRequestAdapter.java
├── models/             # Data Models
│   ├── User.java
│   ├── BloodRequest.java
│   ├── BloodBank.java
│   └── DonationHistory.java
├── repository/         # Data Repositories
│   ├── UserRepository.java
│   ├── BloodRequestRepository.java
│   └── BloodBankRepository.java
├── viewmodel/          # MVVM ViewModels
│   ├── AuthViewModel.java
│   ├── UserViewModel.java
│   └── BloodRequestViewModel.java
└── services/          # Background Services
    └── BloodBankMessagingService.java
```

## 🛠️ Technical Stack

- **Language**: Java
- **Min SDK**: 23 (Android 6.0)
- **Target SDK**: 34
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Firebase Firestore
- **Authentication**: Firebase Auth
- **Push Notifications**: Firebase Cloud Messaging (FCM)
- **Maps**: Google Maps API
- **Location**: Google Play Services Location
- **UI**: Material Design 3, View Binding
- **Libraries**:
  - AndroidX Lifecycle Components
  - Navigation Component
  - RecyclerView & CardView
  - Glide for image loading
  - Firebase BOM 32.5.0

## 📋 Prerequisites

1. **Android Studio** (Arctic Fox or later)
2. **JDK 11** or higher
3. **Firebase Project** with:
   - Authentication enabled (Email/Password & Google Sign-In)
   - Firestore Database created
   - Cloud Messaging enabled
4. **Google Maps API Key**
5. **Google Sign-In Client ID**

## 🚀 Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd BloodBank
```

### 2. Firebase Configuration

#### A. Download google-services.json
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project or create a new one
3. Add an Android app with package name: `com.example.bloodbank`
4. Download `google-services.json`
5. Place it in `app/` directory

#### B. Enable Firebase Services
1. **Authentication**:
   - Enable Email/Password provider
   - Enable Google Sign-In provider
   - Add your SHA-1 fingerprint

2. **Firestore Database**:
   - Create database in test mode (or production with rules)
   - Collection structure:
     ```
     users/
       {userId}/
         - fullName, email, phoneNumber, bloodGroup, etc.
     
     bloodRequests/
       {requestId}/
         - patientName, bloodGroup, hospitalName, etc.
     
     bloodBanks/
       {bankId}/
         - name, address, phoneNumber, inventory, etc.
     
     donationHistory/
       {historyId}/
         - donorId, donationDate, bloodBankName, etc.
     ```

3. **Cloud Messaging**:
   - No additional setup needed (auto-configured)

### 3. Google Maps API Key

1. Get API Key from [Google Cloud Console](https://console.cloud.google.com/)
2. Enable Maps SDK for Android
3. Open `app/src/main/AndroidManifest.xml`
4. Replace `YOUR_GOOGLE_MAPS_API_KEY_HERE` with your actual key:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_ACTUAL_API_KEY" />
   ```

### 4. Google Sign-In Configuration

1. In Firebase Console, get your Web Client ID
2. Add to `app/src/main/res/values/strings.xml`:
   ```xml
   <string name="default_web_client_id">YOUR_WEB_CLIENT_ID</string>
   ```

### 5. Build and Run

1. Open project in Android Studio
2. Sync Gradle files
3. Connect Android device or start emulator
4. Click Run (▶️) button

## 📊 Firestore Security Rules

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Users collection
    match /users/{userId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Blood Requests collection
    match /bloodRequests/{requestId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update, delete: if request.auth != null && 
        resource.data.requestorId == request.auth.uid;
    }
    
    // Blood Banks collection
    match /bloodBanks/{bankId} {
      allow read: if request.auth != null;
      allow write: if false; // Admin only (implement admin check)
    }
    
    // Donation History collection
    match /donationHistory/{historyId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update, delete: if request.auth != null && 
        resource.data.donorId == request.auth.uid;
    }
  }
}
```

## 🎨 Design System

### Color Palette (Figma Design Reference)
- **Primary Red**: `#B71C1C` - Main brand color for blood/donation theme
- **Secondary Pink**: `#E91E63` - Accent color
- **Success Green**: `#4CAF50` - Positive actions
- **Warning Orange**: `#FF9800` - Urgent requests
- **Error Red**: `#F44336` - Critical alerts
- **Background**: `#FFFFFF` - White background
- **Text Primary**: `#000000` - Black text
- **Text Secondary**: `#666666` - Gray text

### Typography
- **Primary Font**: Inter/Roboto
- **Headings**: Bold, 20-28sp
- **Body**: Regular, 14-16sp
- **Captions**: 12sp

## 📱 Screens Overview

### Authentication Flow
1. **Login Screen** - Email/password & Google Sign-In
2. **Register Screen** - New user registration
3. **Forgot Password** - Password recovery

### Main Flow
4. **Home Screen** - Dashboard with quick actions
5. **Find Donors** - Search and filter donors
6. **Find Blood Banks** - Map view with nearby banks
7. **Donor Registration** - Become a donor
8. **Post Blood Request** - Create urgent request
9. **Blood Requests List** - Browse active requests
10. **Profile Screen** - User profile and settings
11. **Donation History** - Past donations record
12. **Notifications** - Alerts and updates
13. **Help & Info** - FAQs and guidelines
14. **Settings** - App preferences

## 🔐 Permissions Required

- `INTERNET` - Network operations
- `ACCESS_FINE_LOCATION` - GPS location
- `ACCESS_COARSE_LOCATION` - Approximate location
- `POST_NOTIFICATIONS` - Push notifications (Android 13+)
- `CALL_PHONE` - Direct phone calls to donors/banks

## 📝 Key Features Implementation

### Search & Filter
- Search donors by blood group
- Filter by location/distance
- Availability status check

### Notifications
- New blood request alerts
- Donor match notifications
- Request fulfillment updates

### Maps Integration
- Show nearby donors on map
- Blood bank locations with directions
- Current user location

## 🐛 Troubleshooting

### Build Issues
- **ViewBinding not working**: Ensure `buildFeatures { viewBinding = true }` in build.gradle
- **Firebase not initialized**: Check google-services.json placement
- **Maps not showing**: Verify API key and billing enabled

### Runtime Issues
- **Login fails**: Check Firebase Auth is enabled
- **No data loading**: Verify Firestore rules and internet permission
- **Crashes on startup**: Check all dependencies are synced

## 📚 Additional Resources

- [Firebase Documentation](https://firebase.google.com/docs)
- [Material Design Guidelines](https://material.io/design)
- [Google Maps Android API](https://developers.google.com/maps/documentation/android-sdk)
- [Android Architecture Components](https://developer.android.com/topic/architecture)

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is open source and available under the MIT License.

## 👥 Team

Developed as a community blood bank management solution.

## 📞 Support

For issues and questions, please open an issue on GitHub.

---

**Note**: This is a community project aimed at facilitating blood donation. Always ensure user data privacy and comply with local healthcare regulations when deploying to production.
