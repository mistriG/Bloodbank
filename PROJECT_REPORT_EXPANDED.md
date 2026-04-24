# Blood Bank — Comprehensive Developer Report (Expanded)

Generated: April 24, 2026

This expanded document is a deep, developer-focused technical report for the Blood Bank Android application in this workspace. It expands each topic from the original report into detailed explanations of design intent, implementation choices, file- and function-level descriptions, Firestore schema samples, operational guidance, testing/CI suggestions, security concerns, and recommended next steps. The goal is to provide everything a developer, maintainer, or technical reviewer would need to understand, run, extend, and harden the app.

Table of Contents
- Executive summary
- Goals, personas, and constraints
- High-level architecture and rationale
- Detailed module breakdown (by feature)
  - Authentication
  - User profile & data model
  - Blood requests (create, browse, manage)
  - Donor discovery and registration
  - Map and location features (Mappls + Google Maps)
  - Donation history
  - Notifications (FCM)
  - UI patterns and components
- Data model & Firestore schemas (detailed sample documents)
- Firestore indexes & query considerations
- Firestore security rules (recommended production rules)
- Build, configuration, keys, and environment variables
- CI/CD / testing strategy
- Debugging, logging, and observability
- Performance, scalability and cost considerations
- Privacy, compliance, and data retention
- File-by-file appendix (summary and key methods)
- Troubleshooting & FAQ
- Next steps and roadmap

---

EXECUTIVE SUMMARY

Blood Bank is a mobile-first Android application, written in Java, built with AndroidX and Material components. It connects people who need blood with registered donors and blood banks. The app implements core features such as user authentication (email/password and Google Sign-In), posting urgent blood requests, browsing and searching active requests, visualizing requests on a map, finding donors, donor registration, donation history and push notifications via Firebase Cloud Messaging (FCM). Data is persisted in Firebase Firestore and user identity is managed by Firebase Authentication.

This expanded report multiplies the original content to give line-by-line reasoning, example documents, detailed sequence flows, and operational instructions to onboard an engineer quickly and to enable confident modification, testing, and deployment.

GOALS, PERSONAS, AND CONSTRAINTS

Primary goals
- Enable fast posting and discovery of urgent blood requests.
- Help donors register and get notified about nearby requests matching their blood type.
- Provide a low-friction onboarding flow for users (simple auth flows).
- Keep the architecture simple and maintainable — MVVM with repositories.

Primary personas
- App Maintainer / Developer: needs clear code maps, reproducible builds, and tests.
- Product Owner / NGO Lead: wants assurance that requests are delivered and donors can be contacted.
- Donor / Requestor (end user): expects quick, reliable discovery and contact methods.

Constraints and assumptions
- App targets Android API levels minSdk 23, compileSdk 36, targetSdk 34.
- Real-time urgency requires notifications; FCM used for push delivery.
- Firestore is used as the primary persistent store; some client-side query patterns may require composite indexes.
- Map UI uses Mappls SDK; directions fall back to Google Maps intents for navigation.

HIGH-LEVEL ARCHITECTURE AND RATIONALE

Architecture pattern: MVVM + Repository
- Models: Represent domain data structures persisted in Firestore — `User`, `BloodRequest`, `Donor`, `DonationHistory`, `BloodBank`.
- Repositories: Encapsulate Firestore access and domain-specific queries, handle offline fallbacks, and centralize Firebase logic. (Examples: `UserRepository`, `BloodRequestRepository`, `DonationHistoryRepository`.)
- ViewModels: Expose LiveData for UI to observe; coordinate repository calls and handle UI-level state such as `isLoading`, `errorMessage`, `operationSuccess`.
- Activities/Fragments: Minimal logic; observe ViewModel LiveData and bind to UI; perform navigation and simple validation.

Why this design?
- MVVM keeps UI decoupled from data retrieval and allows the use of LiveData/observables for lifecycle-aware updates.
- Repositories centralize Firebase-specific code, making it easier to mock or replace for tests.
- Java + AndroidX is chosen for compatibility and broad Android device support.

Component diagram (verbal)
1. UI (Activities/Fragments) triggers an action (e.g., post a request).
2. UI calls ViewModel method (e.g., `BloodRequestViewModel.createBloodRequest`).
3. ViewModel calls Repository method (e.g., `BloodRequestRepository.createBloodRequest`).
4. Repository uses Firebase SDK to write/read documents and invokes callbacks.
5. Repository callbacks update ViewModel LiveData.
6. UI observes LiveData and reacts (show success dialog, update RecyclerView).

Detailed module-level breakdown follows.

DETAILED MODULE BREAKDOWN

1) Authentication (Email/Password + Google Sign-In)
Files: `LoginActivity.java`, `RegisterActivity.java`, `AuthViewModel.java`, `UserRepository.java`

What it does
- Register a user with email/password, save a `User` profile in Firestore.
- Login with email/password.
- Google Sign-In via `com.google.android.gms:play-services-auth` + Firebase credential exchange.
- Password reset by email.

Flow for email registration (step-by-step):
1. UI: `RegisterActivity` performs local validation (non-empty, password rules).
2. `AuthViewModel.registerUser(email,password,userProfile)` called.
3. `AuthViewModel` sets `isLoading` = true and delegates to `UserRepository.registerUser`.
4. `UserRepository.registerUser` calls `FirebaseAuth.createUserWithEmailAndPassword(email,password)`.
5. On success, Firebase returns a `FirebaseUser` containing `uid`. `UserRepository` sets `currentUser` LiveData and calls `RegisterCallback.onSuccess(firebaseUser)`.
6. The ViewModel receives success, sets `userProfile.userId = firebaseUser.getUid()` and calls `UserRepository.saveUserProfile(userProfile)` which writes `users/{uid}` using Firestore `.set(user)`.
7. On write success, ViewModel emits `authSuccess` -> UI navigates to `HomeActivity`.

Key implementation points
- `UserRepository` maintains a `MutableLiveData<FirebaseUser> currentUser` so UI can react to login state across activities.
- Error handling: repository propagates exceptions via callbacks; ViewModel maps them to human-readable messages in `errorMessage`.
- Google Sign-In setup: `LoginActivity` creates `GoogleSignInOptions` with `.requestIdToken(getString(R.string.default_web_client_id))` then uses `GoogleAuthProvider.getCredential(idToken, null)` to sign in with Firebase.

Potential improvements
- Add email verification step or disable certain features until verified.
- Add account deletion and GDPR compliance flows.

2) User profile & data model
Files: `User.java`, `UserRepository.java`, `UserViewModel.java`, `EditProfileActivity.java`

What it does
- Persist and serve `User` data (name, phone, bloodGroup, geolocation, donor flags, availability, profile image URL).
- Offer editing capabilities and update Firestore.

Important fields in `User` model (with types)
- `userId` (String)
- `email` (String)
- `fullName` (String)
- `phoneNumber` (String)
- `bloodGroup` (String)
- `isDonor` (boolean)
- `isAvailable` (boolean)
- `latitude`, `longitude` (double)
- `profileImageUrl` (String)

Design notes
- `latitude` and `longitude` are optional but enable distance calculations for donor matching and mapping.
- `isDonor` + `isAvailable` enables donor discovery and quick filtering.

3) Blood requests (create, browse, manage)
Files: `PostBloodRequestActivity.java`, `BloodRequest.java`, `BloodRequestRepository.java`, `BloodRequestViewModel.java`, `BloodRequestsListFragment.java`, `BloodRequestDetailActivity.java`

What it does
- `PostBloodRequestActivity` collects patient info, hospital, contact, urgency, blood group and optional coordinates and writes a `BloodRequest` document to `bloodRequests` collection.
- `BloodRequestRepository` manages reads and updates, supports search queries and fallback logic if Firestore composite index errors occur.
- Listing and detail screens present requests and allow contacting the requester.

Primary fields in `BloodRequest` model
- `requestId` (String)
- `requestorId` (String)
- `patientName` (String)
- `bloodGroup` (String)
- `hospitalName` (String)
- `city`, `state` (String)
- `urgencyLevel` (String) // CRITICAL/URGENT/NORMAL
- `status` (String) // ACTIVE, FULFILLED, CANCELLED
- `unitsRequired` (int)
- `requestDate`, `requiredByDate` (Date)
- `latitude`, `longitude` (double)

Create flow (example)
- `PostBloodRequestActivity.submitBloodRequest` performs validation -> constructs `BloodRequest` -> sets `status = "ACTIVE"` -> writes to Firestore `firestore.collection("bloodRequests").add(request)` -> on success show confirmation.

Repository search and fallback logic
- `getActiveBloodRequests()` executes `.whereEqualTo("status","ACTIVE").orderBy("requestDate", DESC)`.
- Firestore may return `FAILED_PRECONDITION` (missing composite index). In this case, repository retries without `orderBy` and sorts results locally. This is pragmatic for development but not ideal for scale; recommended to create the expected composite index in production for efficient server-side ordering.

Edge cases and suggestions
- Use server-side timestamps (`FieldValue.serverTimestamp()`) to ensure consistent `requestDate` across clients.
- Validate critical fields server-side using Firestore Rules or Cloud Functions to avoid malformed documents.

4) Donor discovery and registration
Files: `FindDonorsActivity.java`, `DonorRegistrationActivity.java`, `Donor.java` (model), `UserRepository` (some donor discovery also uses `users` collection)

What it does
- `FindDonorsActivity` loads donors from `donors` collection or `users` where `isDonor == true` (some code uses a dedicated `donors` collection for simplicity).
- Offers search by name/location, filter by blood group, list/map toggle, and contact actions (phone, WhatsApp via `tel:` or `https://wa.me/` URIs).
- `DonorRegistrationActivity` implements a 3-step wizard to collect personal, blood & contact, and location info; it writes to `donors` collection and optionally updates user's `users/{uid}` document.

Key UX points
- Provide graceful fallback if location permission denied — allow manual city/state entry.
- For privacy, only share contact info when donor consents; consider an opt-in for being contacted by requesters.

5) Map and location features (Mappls + Google Maps)
Files: `BloodRequestMapActivity.java`, `MapplsHelper.java`, `AndroidManifest.xml` (meta-data)

What it does
- Displays `bloodRequests` with valid `latitude`/`longitude` on a Mappls `MapView`.
- Provides marker click to open bottom sheet with request details and actions (View Details, Get Directions).
- Current location tracked via Google Play Services `FusedLocationProviderClient`.
- `MapplsHelper.initialize` initializes Mappls SDK using meta-data keys in `AndroidManifest.xml`.

Important lifecycle handling
- `MapView` requires calls to `mapView.onCreate()`, `onStart()`, `onResume()`, `onPause()`, `onStop()`, `onDestroy()`, and `onSaveInstanceState()` to maintain map state.

Permission handling
- `ACCESS_FINE_LOCATION` is requested at runtime. The app checks and requests if needed.

Directions
- The app constructs `geo:` URIs and falls back to launching an intent without a package if Google Maps is not installed.

6) Donation history
Files: `DonationHistoryActivity.java`, `DonationHistoryRepository.java`, `DonationHistory.java`

What it does
- Shows historical donation records for a donor by querying `donationHistory` collection with `donorId` and ordering by `donationDate`.
- Provides totals and recent donations endpoints.

7) Notifications (FCM)
Files: `BloodBankMessagingService.java`, Firebase Cloud Messaging configuration in Firebase Console

What it does
- Receives push notifications for new requests, donor matches, request updates.
- Builds and displays native Android notifications in `onMessageReceived()` and creates a `NotificationChannel` for Android O+.
- `onNewToken()` can be used to register the device token with your backend to target device-specific messages.

Message types
- Notification payload (displayed by system when app is backgrounded).
- Data payload (delivered to `onMessageReceived()` even when app is in foreground, and used for custom processing).

Recommended server-side flow
1. When a new `bloodRequest` is created, a Cloud Function can run to find matching donors (by blood group and approximate location) and send FCM data messages to those donor tokens.
2. The Cloud Function or server should enforce rate limits, opt-in preferences, and filter by `isAvailable`.

8) UI patterns and components
- View Binding is enabled in `app/build.gradle.kts`: `buildFeatures.viewBinding = true`.
- Material components and Card-based UI are used across activities and lists.
- RecyclerView + custom Adapters handle lists; adapters take click handlers that navigate to detail activities.

DATA MODEL & FIRESTORE SCHEMAS (DETAILED SAMPLES)

Below are precise sample documents to use as references when seeding data or adding tests.

users/{userId}
```json
{
  "userId": "uid_ABC123",
  "email": "alice@example.com",
  "fullName": "Alice Donor",
  "phoneNumber": "+919876543210",
  "bloodGroup": "A+",
  "gender": "Female",
  "age": 30,
  "address": "Street 12, Neighborhood",
  "city": "Mumbai",
  "state": "Maharashtra",
  "pincode": "400001",
  "isDonor": true,
  "isAvailable": true,
  "lastDonationDate": {"_seconds": 1609459200},
  "registrationDate": {"_seconds": 1601510400},
  "profileImageUrl": "https://...",
  "latitude": 19.0760,
  "longitude": 72.8777
}
```

bloodRequests/{requestId}
```json
{
  "requestId": "req_12345",
  "requestorId": "uid_XYZ",
  "requestorName": "Bob Requestor",
  "requestorPhone": "+911234567890",
  "patientName": "Patient P",
  "bloodGroup": "O-",
  "hospitalName": "City Hospital",
  "hospitalAddress": "123 Hospital Rd",
  "city": "Delhi",
  "state": "Delhi",
  "urgencyLevel": "CRITICAL",
  "additionalNotes": "Requires within 6 hours",
  "requestDate": {"_seconds": 1710000000},
  "requiredByDate": {"_seconds": 1710020000},
  "status": "ACTIVE",
  "unitsRequired": 2,
  "latitude": 28.7041,
  "longitude": 77.1025
}
```

donors/{donorId}
```json
{
  "donorId": "uid_ABC123",
  "name": "Alice Donor",
  "bloodGroup": "A+",
  "location": "Mumbai, Maharashtra",
  "phone": "+919876543210",
  "lastDonation": "3 months ago",
  "available": true,
  "latitude": 19.0760,
  "longitude": 72.8777
}
```

donationHistory/{historyId}
```json
{
  "historyId":"h_9876",
  "donorId":"uid_ABC123",
  "donationDate": {"_seconds": 1700000000},
  "bloodBankName": "City Blood Bank",
  "unitsdonated": 1
}
```

FIRESTORE INDEXES & QUERY CONSIDERATIONS

Common queries in app
- `bloodRequests` where `status == "ACTIVE"` ordered by `requestDate` DESC.
- `bloodRequests` filtered by `bloodGroup` and `city` and ordered by `requestDate`.
- `donationHistory` where `donorId == X` ordered by `donationDate`.

Recommended composite indexes
- For `bloodRequests` search by bloodGroup + city + requestDate:
  - fields: `status (asc)`, `bloodGroup (asc)`, `city (asc)`, `requestDate (desc)`
- For user's own requests sorted by date:
  - fields: `requestorId (asc)`, `requestDate (desc)`
- For `donationHistory`:
  - fields: `donorId (asc)`, `donationDate (desc)`

Why indexes matter
- Firestore requires indexes when queries have multiple where/orderBy clauses on different fields. The repository currently falls back to a client-side sort if the required index is missing, but server-side indexes are far more efficient at scale.

FIRESTORE SECURITY RULES (RECOMMENDED PRODUCTION RULES)

The repository contains `FIRESTORE_RULES_GUIDE.md`. Below are stricter production rules with comments.

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    // Users: authenticated reads allowed, writes only to own profile
    match /users/{userId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null && request.auth.uid == userId;
      allow update: if request.auth != null && request.auth.uid == userId;
      allow delete: if false; // prefer account deletion via backend
    }

    // Blood requests: anyone authenticated can read & create;
    // update/delete only by request owner (or admins via custom claim)
    match /bloodRequests/{requestId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update: if request.auth != null && (resource.data.requestorId == request.auth.uid || request.auth.token.admin == true);
      allow delete: if request.auth != null && (resource.data.requestorId == request.auth.uid || request.auth.token.admin == true);
    }

    // Donors: read to authenticated users; create/update only by donor or admin
    match /donors/{donorId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null && request.auth.uid == donorId;
      allow update: if request.auth != null && request.auth.uid == donorId;
      allow delete: if false;
    }

    // Donation history: allow create by authenticated user, read by authenticated users
    match /donationHistory/{historyId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update, delete: if request.auth != null && resource.data.donorId == request.auth.uid;
    }

    // Default deny
    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

Notes on admin actions
- Use Firebase custom claims (set via Admin SDK) to mark trusted administrators for blood bank management and to allow certain write operations.
- Avoid embedding admin credentials on the client — use Cloud Functions or a secure backend for privileged operations.

BUILD, KEYS, AND CONFIGURATION

Files and build settings
- `app/build.gradle.kts` contains the module-level configuration: compileSdk=36, minSdk=23, targetSdk=34, `viewBinding = true`, and `buildConfigField` entries for Mappls keys.
- `gradle/libs.versions.toml` centralizes versions used by the dependency catalog.

Secrets & API keys
- `google-services.json` (Firebase config) must be placed in `app/`.
- `default_web_client_id` in `app/src/main/res/values/strings.xml` should be replaced with the actual OAuth client id.
- Mappls keys can be set in `gradle.properties` with keys: `MAPPLS_REST_API_KEY`, `MAPPLS_CLIENT_ID`, `MAPPLS_CLIENT_SECRET` or kept in `AndroidManifest.xml` meta-data for development (not recommended for production).

Recommended secure workflow
1. Keep keys out of source control — use environment variables or secrets in CI/CD (GitHub Actions secrets, GitLab CI variables, etc.).
2. During CI builds, dynamically inject keys into `gradle.properties` or use `--no-daemon -P` flags for Gradle.

CLI build commands

Build debug APK
```bash
cd BloodBank
./gradlew :app:assembleDebug
```

Install on connected device
```bash
./gradlew :app:installDebug
```

Build release APK (requires signing configs)
```bash
./gradlew :app:assembleRelease
```

CI/CD suggestions
- Use GitHub Actions with a workflow that runs `./gradlew lint assembleDebug test` on pull requests.
- For release pipelines, store signing keystore and passwords in secrets and run `./gradlew assembleRelease` and upload artifacts to Play Console via `google-play-android-publisher` actions.

TESTING STRATEGY (UNIT, INSTRUMENTATION, INTEGRATION)

Unit tests
- Logic in `ViewModel` and `Repository` can be unit-tested by mocking `FirebaseAuth` and `FirebaseFirestore` using wrappers or test doubles. Consider extracting an interface around Firestore calls to allow mocking.
- Use `junit` for plain unit tests.

Instrumentation tests
- Use Android instrumentation tests for UI flows (login, posting a request). Use `espresso` and `androidx.test` components.

Integration tests and emulators
- For Firestore integration, use the Firebase Emulator Suite in CI to run integration tests against a local Firestore emulator.
- Example flow: run `firebase emulators:start --only firestore,auth,functions` as part of test setup, then point app's Firebase config at emulator host using `FirebaseOptions` override in tests.

Debugging and logging
- Use `adb logcat` and tag messages using `Log.i(TAG, ...)` in the app. Add structured logs to key flows (auth, posting requests, FCM token generation).
- Integrate Firebase Crashlytics for crash reporting and stack traces.

OBSERVABILITY

- Crash reporting: integrate Firebase Crashlytics.
- Analytics: Firebase Analytics to track major events (request_posted, donor_registered, notification_received, map_used).
- Monitoring: set up alerts for Cloud Functions failure rates and FCM send errors.

PERFORMANCE, SCALABILITY, AND COST

Firestore reads & writes
- Each document read counts as a billable read. Bulk-listing many documents (e.g., all donors) can be costly; use pagination and limit queries.
- Consider using Cloud Functions to precompute donor matches and reduce client queries.

Offline behavior
- Firestore offline persistence can be enabled if desired to allow basic offline reads and writes.

Map rendering
- Marker rendering for many requests may be slow — cluster markers or limit number of markers displayed at a time.

PRIVACY, DATA RETENTION, AND COMPLIANCE

- PII handled: phone numbers, names, addresses. Ensure explicit consent and least-privilege sharing of contact info (opt-in). Mask phone numbers when appropriate.
- Data retention: define policy for archiving or deleting `bloodRequests` after fulfillment or a time window.
- Consider adding a `consent` flag in the `User`/`Donor` model for contact permissions.

FILE-BY-FILE APPENDIX (HIGHLIGHTS AND KEY METHODS)

Note: replace `app/src/main/java/com/example/bloodbank/...` with concrete file names when browsing code.

- `MainActivity.java`
  - Enables Edge-to-Edge layout handling and sets `activity_main` layout.

- `LoginActivity.java`
  - Handles email/password login and Google Sign-In.
  - Key method: `firebaseAuthWithGoogle(String idToken)` uses `GoogleAuthProvider.getCredential` and `FirebaseAuth.signInWithCredential`.

- `RegisterActivity.java` (exists in repo)
  - Collects user profile information and calls `AuthViewModel.registerUser`.

- `AuthViewModel.java`
  - Methods: `registerUser()`, `loginUser()`, `sendPasswordResetEmail()`, `logoutUser()`.
  - LiveData outputs: `getIsLoading()`, `getErrorMessage()`, `getAuthSuccess()`.

- `UserRepository.java`
  - Methods detail: `registerUser`, `loginUser`, `logoutUser`, `sendPasswordResetEmail`, `saveUserProfile`, `getUserProfile`, `searchDonors`, `updateUser`.
  - `getUserProfile` uses `db.collection("users").document(userId).get()` and maps to `User.class`.

- `BloodRequestRepository.java`
  - Methods: `createBloodRequest`, `getActiveBloodRequests`, `searchBloodRequests`, `getUserBloodRequests`, `updateRequestStatus`, `deleteBloodRequest`, `getBloodRequestById`.
  - Important fallback methods: `getActiveBloodRequestsFallback`, `searchBloodRequestsFallback`, `getUserBloodRequestsFallback` — they implement simpler queries and sort results client-side when composite index is missing.

- `BloodRequestViewModel.java`
  - Coordinates UI state with repository calls for blood request operations and exposes `LiveData<List<BloodRequest>> bloodRequests` and `LiveData<Boolean> isLoading`.

- `BloodRequestMapActivity.java`
  - Implements `OnMapReadyCallback`, reads `bloodRequests`, adds `MarkerOptions` to Mappls map, handles marker click mapping to request model, and bottom sheet display.

- `DonationHistoryRepository.java` & `DonationHistoryActivity.java`
  - `getDonorHistory` and `getRecentDonations` implement ordering and fallback logic.

- `BloodBankMessagingService.java`
  - `onMessageReceived` builds a notification and `onNewToken` can send token to backend.

TROUBLESHOOTING & FAQ

Q: Map markers not visible or map blank?
- Verify Mappls SDK is initialized and meta-data keys are set in `AndroidManifest.xml`.
- Check runtime permissions for location.
- Inspect Logcat for Mappls-specific errors.

Q: Firestore queries failing with `FAILED_PRECONDITION`?
- This indicates a missing composite index for the query. Follow the Firestore console link in the exception to create the required index, or update code to use simpler queries and client-side sorting as a temporary workaround.

Q: Google Sign-In returns `ApiException`?
- Ensure `default_web_client_id` matches the Web OAuth client ID from Firebase Project Settings.
- Add SHA-1 of signing key to Firebase console for Google Sign-In to work on Android.

Q: Notifications (FCM) not arriving?
- Verify the device registration token is obtained and that the server is sending messages to the correct tokens.
- For testing, use Firebase Console messaging test to a specific token.

NEXT STEPS AND ROADMAP

Short-term (weeks)
- Create production Firestore indexes for all query patterns.
- Harden security rules and remove test-mode rules.
- Add Crashlytics and Analytics integration.
- Add unit and instrumentation tests with Firebase Emulator Suite in CI.

Medium-term (1-3 months)
- Implement backend Cloud Functions to compute donor matches and send targeted FCM messages.
- Add admin dashboard for blood banks management (via Admin SDK).
- Add offline persistence and caching strategies.

Long-term
- Introduce rate-limiting, abuse prevention, and a verification flow to validate donors (optional partnership with local blood banks).
- Add multilingual support and accessibility improvements.

DELIVERABLES IN THIS WORKSPACE
- This expanded report saved as `PROJECT_REPORT_EXPANDED.md` (this file).
- The original summary `PROJECT_REPORT.md` remains in the repo for quick reference.

If you want, I can now:
- Add line-level links to the most important code locations inside this expanded report.
- Produce a PDF export of this report.
- Create a shorter `DEVELOPER_ONBOARDING.md` checklist with only the commands and minimal setup steps.

---

End of expanded report.
