# Blood Bank — Complete Project Report

Generated: April 24, 2026

This document is a comprehensive, developer-focused report of the Blood Bank Android application found in this workspace. It documents project purpose, architecture, every implemented feature, the programming details (files, classes, data flows), external services and libraries used, build & setup steps, Firestore collections and security notes, and useful next steps.

---

**Table of Contents**

- Project Overview
- Quick Setup & Run
- Architecture & Code Organization
- Dependencies & Third-party Services
- Data Model & Firestore Collections
- Feature-by-feature Implementation (detailed)
  - Authentication (Email + Google)
  - Home Dashboard
  - Post Blood Request (create)
  - Browse & Manage Blood Requests
  - Map View (Mappls + Google Maps fallback)
  - Find Donors & Donor Registration
  - Donation History
  - Notifications (FCM)
  - Profile & Settings
- Build System & Configuration
- Firestore Security & Rules
- Notable Implementation Details & Patterns
- Known TODOs, Caveats & Recommended Improvements
- Key source files & where to look

---

**Project Overview**

- Name: Blood Bank (Android mobile app)
- Platform: Android
- Primary language: Java
- Build system: Gradle (Kotlin DSL)
- Architecture: MVVM (Models, Repositories, ViewModels), View Binding
- Purpose: Connect people who need blood with donors and blood banks; supports posting requests, searching donors, maps, notifications and donor registration.

---

**Quick Setup & Run**

1. Prerequisites:
   - Android Studio (recommended recent version)
   - JDK 11+
   - An Android device/emulator
   - A Firebase project (Auth, Firestore, FCM)
   - Google Maps API key
   - (Optional) Mappls account/API keys

2. Steps to run:

- Clone repository and open in Android Studio.
- Place `google-services.json` inside `app/` (Firebase configuration).
- Set `default_web_client_id` in `app/src/main/res/values/strings.xml` with your Firebase Web Client ID for Google Sign-In.
- Put your Google Maps API key into `app/src/main/AndroidManifest.xml` (replace placeholder).
- (Optional) Configure Mappls keys via `gradle.properties` or in `AndroidManifest.xml` meta-data.
- Sync Gradle, build and run.

See full setup details in [README.md](README.md).

---

**Architecture & Code Organization**

The app follows MVVM with repositories as the data layer, viewmodels bridging UI and data, and Activities/Fragments as the view layer.

Key folders:
- [app/src/main/java/com/example/bloodbank/activities](app/src/main/java/com/example/bloodbank/activities) — Activities (UI screens)
- [app/src/main/java/com/example/bloodbank/fragments](app/src/main/java/com/example/bloodbank/fragments) — Fragments
- [app/src/main/java/com/example/bloodbank/viewmodel](app/src/main/java/com/example/bloodbank/viewmodel) — ViewModels
- [app/src/main/java/com/example/bloodbank/repository](app/src/main/java/com/example/bloodbank/repository) — Repositories (Firestore, Firebase)
- [app/src/main/java/com/example/bloodbank/models](app/src/main/java/com/example/bloodbank/models) — Data models
- [app/src/main/java/com/example/bloodbank/services](app/src/main/java/com/example/bloodbank/services) — Background services (FCM)
- [app/src/main/res] — Layouts, drawables, strings and colors

Primary pattern:
- UI triggers ViewModel methods.
- ViewModel calls Repository methods.
- Repository uses Firebase SDK (Firestore/Auth/Storage/FCM) to persist or read.
- LiveData is used to observe results and update UI.

---

**Dependencies & Third-party Services (summary with versions where present)**

Project-level and module-level dependency notes are in [app/build.gradle.kts](app/build.gradle.kts) and `gradle/libs.versions.toml`.

Major libraries & services used:

- Android language & tools
  - Java (app source)
  - Android Gradle Plugin (AGP) [agp = 8.13.0 in gradle/libs.versions.toml]
  - Gradle Kotlin DSL (build.gradle.kts files)

- AndroidX / UI
  - androidx.appcompat: appcompat (alias) — appcompat 1.7.1
  - com.google.android.material:material (various versions present; explicit entry in build file)
  - androidx.constraintlayout:constraintlayout (2.2.1)
  - RecyclerView, CardView, ViewPager2, SwipeRefreshLayout
  - AndroidX Lifecycle components (lifecycle-viewmodel, livedata, runtime 2.6.2)
  - Navigation Component (navigation-fragment/ui 2.7.5)

- Firebase (via BoM)
  - com.google.firebase:firebase-bom:34.5.0
  - com.google.firebase:firebase-auth
  - com.google.firebase:firebase-firestore
  - com.google.firebase:firebase-messaging
  - com.google.firebase:firebase-storage
  - com.google.firebase:firebase-analytics

- Google Play services
  - com.google.android.gms:play-services-auth:20.7.0 (Google Sign-In)
  - com.google.android.gms:play-services-maps:18.2.0 (Maps SDK)
  - com.google.android.gms:play-services-location:21.0.1 (Fused Location)

- Map SDK
  - Mappls SDK: com.mappls.sdk:mappls-android-sdk:8.3.0 (used in map activities)

- Image loading
  - com.github.bumptech.glide:glide:4.16.0

- Testing
  - junit, androidx.test.ext:junit, espresso-core

- Build tools: plugin `com.google.gms.google-services` is applied in `app/build.gradle.kts`.

Note: Versions are taken from `app/build.gradle.kts` and `gradle/libs.versions.toml` where available.

---

**Data Model & Firestore Collections**

Main models exist in `app/src/main/java/com/example/bloodbank/models`:
- [User.java](app/src/main/java/com/example/bloodbank/models/User.java) — user profile, donor flags, geolocation fields
- [BloodRequest.java](app/src/main/java/com/example/bloodbank/models/BloodRequest.java) — request fields (bloodGroup, hospital, urgency, status, lat/long)
- [Donor.java](app/src/main/java/com/example/bloodbank/models/Donor.java)
- [DonationHistory.java](app/src/main/java/com/example/bloodbank/models/DonationHistory.java)
- [BloodBank.java](app/src/main/java/com/example/bloodbank/models/BloodBank.java)

Firestore collections used (code references):
- `users` — user profiles
- `bloodRequests` — posted blood needs
- `donors` — donor registrations (some code uses `donors` collection directly)
- `donationHistory` — donation records
- `bloodBanks` — external list of banks (data model & repository exist)

Rules and security: see [FIRESTORE_RULES_GUIDE.md](FIRESTORE_RULES_GUIDE.md) and the `firestore.rules` file. The repo currently documents that the project used test-mode rules during development — update before production.

---

Feature-by-feature Implementation (detailed)

Each feature below lists: what it does, relevant code flow, and the files to inspect.

1) Authentication (Email/Password + Google Sign-In)
- What: User registration and login using Firebase Auth; password reset; Google Sign-In via Play Services.
- Flow & key code:
  - UI: [app/src/main/java/com/example/bloodbank/activities/LoginActivity.java](app/src/main/java/com/example/bloodbank/activities/LoginActivity.java)
  - Register: [app/src/main/java/com/example/bloodbank/activities/RegisterActivity.java](app/src/main/java/com/example/bloodbank/activities/RegisterActivity.java)
  - ViewModel: [app/src/main/java/com/example/bloodbank/viewmodel/AuthViewModel.java](app/src/main/java/com/example/bloodbank/viewmodel/AuthViewModel.java)
  - Data layer: [app/src/main/java/com/example/bloodbank/repository/UserRepository.java](app/src/main/java/com/example/bloodbank/repository/UserRepository.java)
  - Google Sign-In: configured in `LoginActivity` using `GoogleSignInOptions` and `play-services-auth` with `default_web_client_id` in `strings.xml`.
- Implementation notes:
  - `AuthViewModel` delegates create/login/reset requests to `UserRepository`.
  - `UserRepository` uses `FirebaseAuth` methods `.createUserWithEmailAndPassword`, `.signInWithEmailAndPassword`, `.sendPasswordResetEmail` and exposes LiveData for the current user.
  - After successful registration via Firebase Auth, user profile object is saved to `users/{uid}` in Firestore.

2) Home Dashboard
- What: Main entry screen with quick actions, blood group selector, active requests list.
- Files:
  - [app/src/main/java/com/example/bloodbank/activities/HomeActivity.java](app/src/main/java/com/example/bloodbank/activities/HomeActivity.java)
  - Adapters: [app/src/main/java/com/example/bloodbank/adapters/BloodGroupAdapter.java](app/src/main/java/com/example/bloodbank/adapters/BloodGroupAdapter.java), [app/src/main/java/com/example/bloodbank/adapters/BloodRequestAdapter.java](app/src/main/java/com/example/bloodbank/adapters/BloodRequestAdapter.java)
- Implementation notes:
  - Uses `BloodRequestViewModel` to load active requests and bind to RecyclerView.
  - Quick-action cards navigate to `FindDonorsActivity`, `PostBloodRequestActivity`, `DonorRegistrationActivity`, and `FindBloodBanksActivity`.

3) Post Blood Request (Create)
- What: Form UI to create urgent blood requests; validated form; saved to Firestore as `bloodRequests/{id}`.
- Files:
  - [app/src/main/java/com/example/bloodbank/activities/PostBloodRequestActivity.java](app/src/main/java/com/example/bloodbank/activities/PostBloodRequestActivity.java)
  - Model: [app/src/main/java/com/example/bloodbank/models/BloodRequest.java](app/src/main/java/com/example/bloodbank/models/BloodRequest.java)
  - Repository integration pattern also available in [BloodRequestRepository.java](app/src/main/java/com/example/bloodbank/repository/BloodRequestRepository.java) (used by ViewModel flows)
- Implementation details:
  - UI fields for patient, hospital, city, phone, blood group, urgency.
  - Validations perform basic checks (non-empty, phone length, age ranges, etc.).
  - On submit: a `BloodRequest` object is created and `.add()`ed to Firestore. Success shows confirmation dialog.

4) Browse & Manage Blood Requests
- What: List of active requests, personal requests, search & filter, request details and action buttons (contact, directions).
- Files:
  - Listing fragment: [app/src/main/java/com/example/bloodbank/fragments/BloodRequestsListFragment.java](app/src/main/java/com/example/bloodbank/fragments/BloodRequestsListFragment.java)
  - Detail: [app/src/main/java/com/example/bloodbank/activities/BloodRequestDetailActivity.java](app/src/main/java/com/example/bloodbank/activities/BloodRequestDetailActivity.java)
  - ViewModel: [app/src/main/java/com/example/bloodbank/viewmodel/BloodRequestViewModel.java](app/src/main/java/com/example/bloodbank/viewmodel/BloodRequestViewModel.java)
  - Repository: [app/src/main/java/com/example/bloodbank/repository/BloodRequestRepository.java](app/src/main/java/com/example/bloodbank/repository/BloodRequestRepository.java)
- Implementation notes:
  - `BloodRequestRepository` supports queries for `status == "ACTIVE"`, searching by bloodGroup and city.
  - The repo handles Firestore `FAILED_PRECONDITION` indexing errors by falling back to a simpler query and sorting in-memory.
  - Detail activity allows calling the requestor via `Intent.ACTION_DIAL` and launching Google Maps for directions.

5) Map View (Mappls + Google Maps directions)
- What: Visualize blood requests on a map; marker clicks show request details; current location tracking and filters.
- Files:
  - Map Activity: [app/src/main/java/com/example/bloodbank/activities/BloodRequestMapActivity.java](app/src/main/java/com/example/bloodbank/activities/BloodRequestMapActivity.java)
  - Map helper: [app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java](app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java)
  - Manifest meta-data: [app/src/main/AndroidManifest.xml](app/src/main/AndroidManifest.xml)
- Implementation notes:
  - Mappls SDK is initialized via `MapplsHelper.initialize(context)` which reads keys from manifest meta-data.
  - Mappls `MapView` is used; the app adds markers using coordinates from `bloodRequests` documents.
  - Marker click shows bottom sheet with details and actions (View Details, Get Directions).
  - Directions button opens Google Maps intent as fallback (so user sees turn-by-turn navigation in Google Maps).

6) Find Donors & Donor Registration
- What: Search donors, filter by blood group, toggle list/map, register as donor via form wizard.
- Files:
  - [app/src/main/java/com/example/bloodbank/activities/FindDonorsActivity.java](app/src/main/java/com/example/bloodbank/activities/FindDonorsActivity.java)
  - [app/src/main/java/com/example/bloodbank/activities/DonorRegistrationActivity.java](app/src/main/java/com/example/bloodbank/activities/DonorRegistrationActivity.java)
  - Donor model: [app/src/main/java/com/example/bloodbank/models/Donor.java](app/src/main/java/com/example/bloodbank/models/Donor.java)
- Implementation notes:
  - `FindDonorsActivity` loads `donors` collection from Firestore and offers search & filtering in-memory; it also provides sample fallback data if fetching fails.
  - `DonorRegistrationActivity` implements a multi-step wizard (3 steps) with validation and saves donor to `donors` collection in Firestore.

7) Donation History
- What: Donors can view past donations; history is read from `donationHistory` collection.
- Files:
  - [app/src/main/java/com/example/bloodbank/activities/DonationHistoryActivity.java](app/src/main/java/com/example/bloodbank/activities/DonationHistoryActivity.java)
  - Repository: [app/src/main/java/com/example/bloodbank/repository/DonationHistoryRepository.java](app/src/main/java/com/example/bloodbank/repository/DonationHistoryRepository.java)
- Implementation notes:
  - `DonationHistoryRepository` offers fallback queries and sorting similar to `BloodRequestRepository`.

8) Notifications (FCM)
- What: Push notifications for new requests, matches, and updates are handled via Firebase Cloud Messaging.
- Files:
  - [app/src/main/java/com/example/bloodbank/services/BloodBankMessagingService.java](app/src/main/java/com/example/bloodbank/services/BloodBankMessagingService.java)
- Implementation notes:
  - The `FirebaseMessagingService` subclass processes message payloads and notification payloads.
  - `onMessageReceived` shows native notifications with a channel `blood_bank_notifications` and uses `HomeActivity` as pending intent target.
  - `onNewToken` is stubbed to allow uploading tokens to server if required.

9) Profile & Settings
- What: Edit and view user profile, set donor availability, choose blood group.
- Files: look at `ProfileActivity`, `EditProfileActivity`, `UserViewModel` and `UserRepository`.
- Implementation notes:
  - Profile data is stored in `users/{userId}` and updated via `UserRepository.updateUser`.

---

**Build System & Configuration Files**

- Project build file: [build.gradle.kts](build.gradle.kts)
- App module build: [app/build.gradle.kts](app/build.gradle.kts)
- Version catalog: [gradle/libs.versions.toml](gradle/libs.versions.toml)
- AndroidManifest: [app/src/main/AndroidManifest.xml](app/src/main/AndroidManifest.xml)

Important build settings (from `app/build.gradle.kts`):
- `compileSdk = 36`, `minSdk = 23`, `targetSdk = 34`
- `buildFeatures.viewBinding = true` and `buildConfig = true`
- Mappls keys are injected via `buildConfigField` (or present in manifest meta-data)

Environment variables / secrets:
- `google-services.json` is required for Firebase and contains project-specific IDs.
- Google Sign-In `default_web_client_id` must be set in `strings.xml` (or retrieved from `google-services.json`).
- Mappls keys: present as defaults in `AndroidManifest.xml` and also read from `gradle.properties` if configured.

---

**Firestore Security & Rules**

- The repository contains `FIRESTORE_RULES_GUIDE.md` documenting that the Firestore was used in test mode during development and gives clear instructions to move to production rules.
- Consult `firestore.rules` at project root to view the exact rule set used for deployment.
- Recommended: enforce ownership checks (request.auth.uid), field-level validation, and limit writes for admin-only collections (bloodBanks).

Reference: [FIRESTORE_RULES_GUIDE.md](FIRESTORE_RULES_GUIDE.md)

---

**Notable Implementation Details & Patterns**

- MVVM with Repositories: Repositories encapsulate Firestore queries and provide callback interfaces. ViewModels orchestrate calls and expose LiveData to the UI.
- Firestore query fallbacks: For queries that include orderBy that may require composite indexes, repository code handles FAILED_PRECONDITION and retries a simpler query, sorting results in-memory.
- Map integration: Mappls SDK is used for map UI (MapView), but `Get Directions` often falls back to opening Google Maps via geo intents for navigation.
- Notifications: FCM is used; the project implements a `FirebaseMessagingService` to display notifications and handle data payloads.
- UI: View Binding is used to safely access layout views; Material 3 components used throughout.

---

**Known TODOs, Caveats & Recommended Improvements**

- Firestore in test mode: migrate to production rules before real user data (see [FIRESTORE_RULES_GUIDE.md](FIRESTORE_RULES_GUIDE.md)).
- Duplicate/Conflicting dependency versions: `material` appears both in version catalog and explicit entries — ensure single source of truth.
- Add unit & instrumentation tests to cover core flows (Auth, posting request, repo queries).
- Add proper error logging and remote crash reporting (Firebase Crashlytics).
- Harden the FCM handling: send only minimal sensitive data in notifications; use data-only messages when appropriate.
- Consider offline caching for Firestore queries for better resilience.
- Validate and sanitize user data on server-side (Cloud Functions) before sending notifications or marking matches.

---

**Where to look in code (quick reference links)**

- Authentication & profile:
  - [LoginActivity.java](app/src/main/java/com/example/bloodbank/activities/LoginActivity.java)
  - [RegisterActivity.java](app/src/main/java/com/example/bloodbank/activities/RegisterActivity.java)
  - [AuthViewModel.java](app/src/main/java/com/example/bloodbank/viewmodel/AuthViewModel.java)
  - [UserRepository.java](app/src/main/java/com/example/bloodbank/repository/UserRepository.java)
  - [User model](app/src/main/java/com/example/bloodbank/models/User.java)

- Blood requests:
  - [PostBloodRequestActivity.java](app/src/main/java/com/example/bloodbank/activities/PostBloodRequestActivity.java)
  - [BloodRequestViewModel.java](app/src/main/java/com/example/bloodbank/viewmodel/BloodRequestViewModel.java)
  - [BloodRequestRepository.java](app/src/main/java/com/example/bloodbank/repository/BloodRequestRepository.java)
  - [BloodRequest model](app/src/main/java/com/example/bloodbank/models/BloodRequest.java)
  - [BloodRequestsListFragment.java](app/src/main/java/com/example/bloodbank/fragments/BloodRequestsListFragment.java)
  - [BloodRequestDetailActivity.java](app/src/main/java/com/example/bloodbank/activities/BloodRequestDetailActivity.java)

- Maps & location:
  - [BloodRequestMapActivity.java](app/src/main/java/com/example/bloodbank/activities/BloodRequestMapActivity.java)
  - [MapplsHelper.java](app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java)
  - [AndroidManifest.xml (map & meta-data)](app/src/main/AndroidManifest.xml)

- Donors & donation history:
  - [FindDonorsActivity.java](app/src/main/java/com/example/bloodbank/activities/FindDonorsActivity.java)
  - [DonorRegistrationActivity.java](app/src/main/java/com/example/bloodbank/activities/DonorRegistrationActivity.java)
  - [DonationHistoryActivity.java](app/src/main/java/com/example/bloodbank/activities/DonationHistoryActivity.java)
  - [DonationHistoryRepository.java](app/src/main/java/com/example/bloodbank/repository/DonationHistoryRepository.java)

- Notifications & background services:
  - [BloodBankMessagingService.java](app/src/main/java/com/example/bloodbank/services/BloodBankMessagingService.java)

- Build & config:
  - [app/build.gradle.kts](app/build.gradle.kts)
  - [gradle/libs.versions.toml](gradle/libs.versions.toml)
  - [README.md](README.md)
  - [FIRESTORE_RULES_GUIDE.md](FIRESTORE_RULES_GUIDE.md)

---

**Delivery Notes**

- This report was produced by scanning the repository code and documentation in this workspace (files referenced above) on April 24, 2026.
- If you want a narrower report (for example, only security, or only mapping, or only a developer onboarding guide), tell me which section to expand and I will produce a focused document.

---

End of report.
