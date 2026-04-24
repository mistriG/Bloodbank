# Blood Bank — Line-level Function Summary (Part 1)

Generated: April 24, 2026

This file provides concise, function-level summaries for core source files. Each entry lists the file, its main methods and a short description of purpose, inputs, outputs, and side-effects. Use this as a quick reference to understand what each method does and where to look in the code.

Files included in Part 1 (this document):
- fragments/BloodRequestsListFragment.java
- BloodBankApplication.java
- viewmodel/UserViewModel.java
- viewmodel/BloodRequestViewModel.java
- viewmodel/AuthViewModel.java
- utils/MapplsHelper.java
- utils/BadgeHelper.java
- models/User.java
- models/RequestResponse.java
- models/Donor.java
- models/DonationHistory.java
- models/BloodRequest.java

---

**fragments/BloodRequestsListFragment.java** ([app/src/main/java/com/example/bloodbank/fragments/BloodRequestsListFragment.java](app/src/main/java/com/example/bloodbank/fragments/BloodRequestsListFragment.java))

- `public static BloodRequestsListFragment newInstance(String requestType)`
  - Purpose: Factory method to create fragment with `requestType` argument (all or my_requests).
  - Inputs: `requestType` — filter mode.
  - Output: configured Fragment instance.
  - Side-effects: none.

- `public void onCreate(@Nullable Bundle savedInstanceState)`
  - Purpose: Fragment creation lifecycle hook; reads fragment arguments.
  - Inputs: saved instance bundle.
  - Side-effects: sets `requestType` field.

- `public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState)`
  - Purpose: Inflate fragment layout.
  - Output: root `View` for this fragment.
  - Side-effects: none besides inflation.

- `public void onViewCreated(View view, Bundle savedInstanceState)`
  - Purpose: Initialize UI components, ViewModel, adapter, observers and trigger initial data load.
  - Side-effects: registers observers on `BloodRequestViewModel`, sets RecyclerView adapter, starts `loadRequests()`.

- `private void observeViewModel()`
  - Purpose: Subscribe to ViewModel LiveData: `getBloodRequests()`, `getIsLoading()`, `getErrorMessage()`.
  - Side-effects: updates adapter, toggles SwipeRefresh, displays Toast on errors.

- `public void loadRequests()`
  - Purpose: Decide which request-loading method to call depending on `requestType` and filters.
  - Inputs: uses `filterBloodGroup`, `filterCity`, `requestType`.
  - Side-effects: calls `viewModel.searchBloodRequests(...)` or `viewModel.loadActiveBloodRequests()` or `viewModel.loadUserBloodRequests(userId)`.

- `public void applyFilters(String bloodGroup, String city)`
  - Purpose: Set filter fields and reload requests.
  - Side-effects: updates internal filter state and calls `loadRequests()`.

- `private void loadUserLocation()`
  - Purpose: Load current user's saved geolocation from `UserRepository` to compute distances in the adapter.
  - Side-effects: calls `userRepository.getUserProfile` and sets adapter user location when available.

- `private void onRequestClick(BloodRequest request)`
  - Purpose: Handle click on a request item; navigate to `BloodRequestDetailActivity` with `REQUEST_ID` extra.
  - Side-effects: starts an Activity.

---

**BloodBankApplication.java** ([app/src/main/java/com/example/bloodbank/BloodBankApplication.java](app/src/main/java/com/example/bloodbank/BloodBankApplication.java))

- `public void onCreate()`
  - Purpose: Application-level initialization.
  - Side-effects: Initializes Mappls SDK early by calling `Mappls.getInstance(getApplicationContext())` which reads keys from manifest meta-data.

---

**viewmodel/UserViewModel.java** ([app/src/main/java/com/example/bloodbank/viewmodel/UserViewModel.java](app/src/main/java/com/example/bloodbank/viewmodel/UserViewModel.java))

- Constructor `public UserViewModel()`
  - Purpose: Initialize `userRepository` instance.

- `public LiveData<User> getCurrentUserProfile()`
  - Purpose: Expose current user profile LiveData to UI.

- `public LiveData<List<User>> getDonorsList()`
  - Purpose: Expose donors list LiveData.

- `public LiveData<Boolean> getIsLoading()`
  - Purpose: Expose loading state LiveData.

- `public LiveData<String> getErrorMessage()`
  - Purpose: Expose error messages to UI.

- `public void loadUserProfile(String userId)`
  - Purpose: Retrieve user profile from `UserRepository.getUserProfile`.
  - Side-effects: sets `isLoading`, updates `currentUserProfile` or `errorMessage` via callbacks.

- `public void updateUserProfile(User user)`
  - Purpose: Save user profile via `userRepository.saveUserProfile`.
  - Side-effects: sets `isLoading`, updates LiveData on success/failure.

- `public void searchDonors(String bloodGroup, String city)`
  - Purpose: Ask `UserRepository` to find donors matching blood group and city.
  - Side-effects: updates `donorsList` or `errorMessage` via callbacks.

- `public void getAllDonors()`
  - Purpose: Load all donors using `userRepository.getAllDonors` and expose to UI.

---

**viewmodel/BloodRequestViewModel.java** ([app/src/main/java/com/example/bloodbank/viewmodel/BloodRequestViewModel.java](app/src/main/java/com/example/bloodbank/viewmodel/BloodRequestViewModel.java))

- Constructor `public BloodRequestViewModel()`
  - Purpose: Initialize `BloodRequestRepository` instance.

- `public LiveData<List<BloodRequest>> getBloodRequests()`
  - Purpose: Expose list of blood requests as LiveData.

- `public LiveData<Boolean> getIsLoading()`
  - Purpose: Expose loading flag.

- `public LiveData<String> getErrorMessage()`
  - Purpose: Expose error messages.

- `public LiveData<Boolean> getOperationSuccess()`
  - Purpose: Expose short-lived success marker for operations (create/update/delete).

- `public void createBloodRequest(BloodRequest request)`
  - Purpose: Create a new request via repository.
  - Side-effects: sets `isLoading`, on success sets `operationSuccess`.

- `public void loadActiveBloodRequests()`
  - Purpose: Load active requests using repository and publish them to `bloodRequests` LiveData.

- `public void searchBloodRequests(String bloodGroup, String city)`
  - Purpose: Search requests with filters and publish results.

- `public void loadUserBloodRequests(String userId)`
  - Purpose: Load requests created by a specific user.

- `public void updateRequestStatus(String requestId, String status)`
  - Purpose: Update a request's status (e.g., FULFILLED) via repository and publish success/failure.

---

**viewmodel/AuthViewModel.java** ([app/src/main/java/com/example/bloodbank/viewmodel/AuthViewModel.java](app/src/main/java/com/example/bloodbank/viewmodel/AuthViewModel.java))

- Constructor `public AuthViewModel()`
  - Purpose: Initialize `UserRepository` instance.

- `public LiveData<FirebaseUser> getCurrentUser()`
  - Purpose: Proxy to `UserRepository.getCurrentUser()` for UI to observe signed-in user.

- `public LiveData<Boolean> getIsLoading()`
  - Purpose: Expose loading flag for auth operations.

- `public LiveData<String> getErrorMessage()`
  - Purpose: Expose error messages to UI.

- `public LiveData<Boolean> getAuthSuccess()`
  - Purpose: Expose auth success marker.

- `public void registerUser(String email, String password, User userProfile)`
  - Purpose: Register via `UserRepository.registerUser`, then save profile; updates `isLoading` and `authSuccess`.
  - Side-effects: Creates FirebaseAuth user and writes `users/{uid}` document.

- `public void loginUser(String email, String password)`
  - Purpose: Sign in with email and password; on success sets `authSuccess`.

- `public void sendPasswordResetEmail(String email)`
  - Purpose: Trigger password reset email via repository.

- `public void logoutUser()`
  - Purpose: Delegates logout to `userRepository.logoutUser()`.

---

**utils/MapplsHelper.java** ([app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java](app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java))

- `public static void initialize(Context context)`
  - Purpose: Initialize Mappls SDK once (reads API keys from AndroidManifest meta-data).
  - Side-effects: Calls `Mappls.getInstance(applicationContext)`.

---

**utils/BadgeHelper.java** ([app/src/main/java/com/example/bloodbank/utils/BadgeHelper.java](app/src/main/java/com/example/bloodbank/utils/BadgeHelper.java))

- `public static class Badge` (inner class)
  - Purpose: Data holder for badge attributes: icon resource, title, description, color.

- `public static Badge getBadge(int donationCount)`
  - Purpose: Return appropriate `Badge` instance for donation counts aligned to thresholds.
  - Inputs: `donationCount` integer.
  - Side-effects: none.

- `public static String getProgressMessage(int donationCount)`
  - Purpose: Compute and return a short message indicating progress to next badge.

- `public static String getMotivationalMessage(int donationCount)`
  - Purpose: Return a motivational string based on donationCount thresholds.

- `public static int calculatePoints(int donationCount, int totalUnits)`
  - Purpose: Convenience method to compute gamification points from counts/units.

---

**models/User.java** ([app/src/main/java/com/example/bloodbank/models/User.java](app/src/main/java/com/example/bloodbank/models/User.java))

- Purpose: Plain Java model (POJO) mapping to Firestore `users` documents.
- Main methods: default constructor, parameterized constructor, standard getters and setters for fields like `userId`, `email`, `fullName`, `phoneNumber`, `bloodGroup`, `latitude`, `longitude`, `isDonor`, `isAvailable`, `lastDonationDate`, etc.
- Side-effects: none — model used by Firestore `.toObject(User.class)` and serialization.

---

**models/RequestResponse.java** ([app/src/main/java/com/example/bloodbank/models/RequestResponse.java](app/src/main/java/com/example/bloodbank/models/RequestResponse.java))

- Purpose: Model to represent donor responses to a request.
- Main methods: constructor(s) and getters/setters for `responseId`, `requestId`, `donorId`, `donorName`, `donorPhone`, `status`, `responseDate`, `message`.

---

**models/Donor.java** ([app/src/main/java/com/example/bloodbank/models/Donor.java](app/src/main/java/com/example/bloodbank/models/Donor.java))

- Purpose: Lightweight donor model (used by `donors` collection and sample data in `FindDonorsActivity`).
- Main methods: constructors and getters/setters for donor properties (name, bloodGroup, location, contact, availability, coordinates).

---

**models/DonationHistory.java** ([app/src/main/java/com/example/bloodbank/models/DonationHistory.java](app/src/main/java/com/example/bloodbank/models/DonationHistory.java))

- Purpose: Model to store donation events: `historyId`, `donorId`, `donorName`, `donationDate`, `bloodBankName`, `unitsdonated`, `certificateUrl`.
- Main methods: constructors and getters/setters.

---

**models/BloodRequest.java** ([app/src/main/java/com/example/bloodbank/models/BloodRequest.java](app/src/main/java/com/example/bloodbank/models/BloodRequest.java))

- Purpose: Core model for `bloodRequests` documents.
- Main methods: default and convenience constructors; getters/setters for all fields: `requestId`, `requestorId`, `patientName`, `bloodGroup`, `hospitalName`, `city`, `state`, `urgencyLevel`, `requestDate`, `requiredByDate`, `status`, `unitsRequired`, `latitude`, `longitude`.
- Extra convenience methods: `getContactNumber()` (returns `requestorPhone`), `setContactNumber(String)`, `setRequesterId(String)` (alternate setter naming).

---

End of Part 1.

---

Part 2 — Activities (function-level summaries)

The following are concise summaries of Activity classes: key methods, purpose, inputs, outputs and side-effects.

**activities/BloodRequestDetailActivity.java** ([app/src/main/java/com/example/bloodbank/activities/BloodRequestDetailActivity.java](app/src/main/java/com/example/bloodbank/activities/BloodRequestDetailActivity.java))

- `protected void onCreate(Bundle savedInstanceState)`
  - Purpose: Activity entry point. Inflates layout, initializes views, toolbar, repository, reads `REQUEST_ID` from Intent and triggers `loadRequestDetails()`.
  - Side-effects: may call `finish()` if no valid request id.

- `private void initializeViews()`
  - Purpose: Bind view references (`TextView`, `MaterialButton`, `ProgressBar`, etc.).

- `private void setupToolbar()`
  - Purpose: Configure `MaterialToolbar`, enable navigation/back action.

- `private void loadRequestDetails()`
  - Purpose: Fetch request document by `requestId` via `BloodRequestRepository.getBloodRequestById`.
  - Side-effects: toggles `progressBar` and `detailsLayout`, calls `displayRequestDetails()` on success or shows Toast on failure.

- `private void displayRequestDetails(BloodRequest request)`
  - Purpose: Populate UI with request fields, format dates, set urgency colors, wire contact and directions buttons.
  - Side-effects: launches `Intent.ACTION_DIAL` for contact and Google Maps `geo:` intents for directions.

**activities/BloodRequestMapActivity.java** ([app/src/main/java/com/example/bloodbank/activities/BloodRequestMapActivity.java](app/src/main/java/com/example/bloodbank/activities/BloodRequestMapActivity.java))

- `protected void onCreate(Bundle savedInstanceState)`
  - Purpose: Initialize Mappls SDK, Firebase, fused location client, views; start map lifecycle and request location.

- `private void initializeViews()`
  - Purpose: Bind MapView and UI components used by the map screen.

- `private void setupFabs()` / `private void setupToolbar()`
  - Purpose: Configure floating action buttons and toolbar navigation.

- `public void onMapReady(MapplsMap mapplsMap)`
  - Purpose: Callback when Mappls map is ready; set default camera and call `loadBloodRequests()` after style loaded.

- `private void loadBloodRequests()`
  - Purpose: Query Firestore for `bloodRequests` with `status == "ACTIVE"` and collect those with valid coordinates.
  - Side-effects: updates `bloodRequests` list and calls `displayMarkersOnMap()`.

- `private void displayMarkersOnMap()`
  - Purpose: Clear map and add markers for each `BloodRequest`, apply blood-group filter, and set marker click listener.
  - Side-effects: sets `OnMarkerClickListener` which calls `showRequestDetails()`.

- `private void showRequestDetails(BloodRequest request)`
  - Purpose: Populate bottom sheet with the selected request details and wire detail/directions actions.
  - Side-effects: may launch `BloodRequestDetailActivity` or Google Maps intent.

- `private void getCurrentLocation()`
  - Purpose: Check location permission and request last known location via `FusedLocationProviderClient`.
  - Side-effects: animate camera to user's location on success.

- `private double calculateDistance(double lat1, double lon1, double lat2, double lon2)`
  - Purpose: Compute great-circle distance (Haversine formula) between two coordinates in kilometers.

- MapView lifecycle methods: `onStart()`, `onResume()`, `onPause()`, `onStop()`, `onDestroy()`, `onSaveInstanceState(...)`, `onLowMemory()` — Purpose: forward lifecycle events to `mapView`.

**activities/FindBloodBanksActivity.java** ([app/src/main/java/com/example/bloodbank/activities/FindBloodBanksActivity.java](app/src/main/java/com/example/bloodbank/activities/FindBloodBanksActivity.java))

- `protected void onCreate(Bundle savedInstanceState)`
  - Purpose: Initialize Mappls SDK, UI, location services and load `bloodBanks` collection.

- `private void initializeViews()`
  - Purpose: Bind UI components and initialize lists and Firestore client.

- `private void setupRecyclerView()`
  - Purpose: Configure `BloodBankAdapter` and attach to `RecyclerView`.

- `private void setupSearch()`
  - Purpose: Attach `TextWatcher` to search field and filter on text change; provides filter button handler.

- `private void setupViewToggle()`
  - Purpose: Toggle between list and map views and refresh markers when map view becomes visible.

- `private void setupLocationServices()` / `private void getCurrentLocation()`
  - Purpose: Request location permission, use fused location to update `currentLocation` and adapter.

- `private void loadBloodBanks()`
  - Purpose: Query `bloodBanks` collection in Firestore, map documents to `BloodBank` model, fallback to `loadSampleData()` when empty or failed.

- `private void filterBloodBanks(String query)`
  - Purpose: Filter `bloodBankList` by name/address and blood group; update adapter and possibly map markers.

- `private void displayBloodBanksOnMap()`
  - Purpose: Add map markers for `filteredList` (demo uses random lat/lng when coordinates missing).

- Map lifecycle and permission handlers: same as other map activities.

**activities/EditProfileActivity.java** ([app/src/main/java/com/example/bloodbank/activities/EditProfileActivity.java](app/src/main/java/com/example/bloodbank/activities/EditProfileActivity.java))

- `protected void onCreate(Bundle savedInstanceState)`
  - Purpose: Set up UI for editing user profile; obtain `currentUserId` from FirebaseAuth and initialize `UserRepository`.

- `private void initializeViews()`
  - Purpose: Bind input fields, spinners, switches and buttons.

- `private void setupSpinners()`
  - Purpose: Populate `spinnerBloodGroup` and `spinnerGender` adapters for dropdowns.

- `private void setupClickListeners()`
  - Purpose: Wire `btnSave` to `saveProfile()` and donor switch to toggle availability.

- `private void loadUserData()`
  - Purpose: Retrieve user profile via `userRepository.getUserProfile` and call `displayUserData(User)`.

- `private void displayUserData(User user)`
  - Purpose: Populate fields with user values and set switch states.

- `private void saveProfile()`
  - Purpose: Validate inputs, construct `updates` map and call `userRepository.updateUser`.
  - Side-effects: updates Firestore document and closes activity on success.

- `private boolean validateInputs()`
  - Purpose: Perform basic UI validation for required fields (name, phone, blood group, gender, city/state).

- `public boolean onSupportNavigateUp()`
  - Purpose: Handle toolbar navigation by calling `onBackPressed()`.
-
---

Part 3 — Repositories (method-level summaries)

**repository/UserRepository.java** ([app/src/main/java/com/example/bloodbank/repository/UserRepository.java](app/src/main/java/com/example/bloodbank/repository/UserRepository.java))

- `public static synchronized UserRepository getInstance()`
  - Purpose: Singleton accessor for repository.

- `public LiveData<FirebaseUser> getCurrentUser()`
  - Purpose: Return `LiveData` wrapping current FirebaseAuth user, updated after login/register/logout.

- `public void registerUser(String email, String password, RegisterCallback callback)`
  - Purpose: Create FirebaseAuth user with email/password and update `currentUser` on success.

- `public void loginUser(String email, String password, LoginCallback callback)`
  - Purpose: Sign in existing user and update `currentUser` on success.

- `public void logoutUser()`
  - Purpose: Sign out and clear `currentUser` LiveData.

- `public void sendPasswordResetEmail(String email, PasswordResetCallback callback)`
  - Purpose: Trigger Firebase password reset email.

- `public void saveUserProfile(User user, SaveCallback callback)`
  - Purpose: Write the `User` object to `users/{userId}` document in Firestore.

- `public void getUserProfile(String userId, GetUserCallback callback)`
  - Purpose: Read user profile document and map to `User` model.

- `public void searchDonors(String bloodGroup, String city, SearchDonorsCallback callback)`
  - Purpose: Query Firestore for available donors filtered by blood group and city.

- `public void getAllDonors(SearchDonorsCallback callback)`
  - Purpose: Retrieve all users where `isDonor == true`.

- `public void updateUser(String userId, Map<String,Object> updates, UpdateCallback callback)`
  - Purpose: Atomic partial update of user document fields.

**repository/RequestResponseRepository.java** ([app/src/main/java/com/example/bloodbank/repository/RequestResponseRepository.java](app/src/main/java/com/example/bloodbank/repository/RequestResponseRepository.java))

- `public void addResponse(RequestResponse response, ResponseCallback callback)`
  - Purpose: Create a new `requestResponses` document with generated id and return that id via callback.

- `public void getRequestResponses(String requestId, GetResponsesCallback callback)`
  - Purpose: Query all responses for a given requestId and map to `RequestResponse` list.

- `public void getAcceptanceCountsForRequests(List<String> requestIds, CountsCallback callback)`
  - Purpose: Batch query (using `whereIn`) to count ACCEPTED responses per request (limits `whereIn` to 10 ids).

- `public void getAcceptanceCount(String requestId, CountCallback callback)`
  - Purpose: Count ACCEPTED responses for a single request.

- `public void hasDonorResponded(String requestId, String donorId, CheckCallback callback)`
  - Purpose: Check whether a donor already responded to a request to prevent duplicates.

**repository/DonationHistoryRepository.java** ([app/src/main/java/com/example/bloodbank/repository/DonationHistoryRepository.java](app/src/main/java/com/example/bloodbank/repository/DonationHistoryRepository.java))

- `public void getDonorHistory(String donorId, GetHistoryCallback callback)`
  - Purpose: Query `donationHistory` for a donor ordered by `donationDate` descending; fallback to in-memory sort when composite index missing.

- `public void getRecentDonations(String donorId, int limit, GetHistoryCallback callback)`
  - Purpose: Same as above but limited to `limit` results; includes fallback handling and in-memory slicing.

- `public void addDonationRecord(DonationHistory donation, AddHistoryCallback callback)`
  - Purpose: Insert new donation record with generated id.

- `public void getDonationCount(String donorId, CountCallback callback)`
  - Purpose: Return total number of donation records and sum of `unitsdonated` for the donor.

**repository/BloodRequestRepository.java** ([app/src/main/java/com/example/bloodbank/repository/BloodRequestRepository.java](app/src/main/java/com/example/bloodbank/repository/BloodRequestRepository.java))

- `public void createBloodRequest(BloodRequest request, CreateCallback callback)`
  - Purpose: Create new `bloodRequests` document with generated id.

- `public void getActiveBloodRequests(GetRequestsCallback callback)`
  - Purpose: Query active requests ordered by `requestDate` desc; fallback to non-ordered query when composite index missing.

- `public void searchBloodRequests(String bloodGroup, String city, GetRequestsCallback callback)`
  - Purpose: Filter active requests by optional bloodGroup and city and return ordered results; falls back if index unavailable.

- `public void getUserBloodRequests(String userId, GetRequestsCallback callback)`
  - Purpose: Fetch requests created by a particular user.

- `public void updateRequestStatus(String requestId, String status, UpdateCallback callback)`
  - Purpose: Change status field of a request (e.g., ACTIVE -> CLOSED).

- `public void deleteBloodRequest(String requestId, DeleteCallback callback)`
  - Purpose: Remove request document from Firestore.

- `public void getBloodRequestById(String requestId, GetRequestCallback callback)`
  - Purpose: Read a single request document and map to `BloodRequest`.

**repository/BloodBankRepository.java** ([app/src/main/java/com/example/bloodbank/repository/BloodBankRepository.java](app/src/main/java/com/example/bloodbank/repository/BloodBankRepository.java))

- `public void getAllBloodBanks(GetBloodBanksCallback callback)`
  - Purpose: Read all `bloodBanks` documents.

- `public void searchBloodBanksByCity(String city, GetBloodBanksCallback callback)`
  - Purpose: Filter blood banks by city.

- `public void getBloodBankById(String bankId, GetBloodBankCallback callback)`
  - Purpose: Retrieve a single blood bank document.

---

Part 4 — Services, Utilities, and Adapters

**services/BloodBankMessagingService.java** ([app/src/main/java/com/example/bloodbank/services/BloodBankMessagingService.java](app/src/main/java/com/example/bloodbank/services/BloodBankMessagingService.java))

- `public void onMessageReceived(RemoteMessage remoteMessage)`
  - Purpose: Handle incoming FCM messages, parse notification and data payload, call `sendNotification` or `handleDataPayload`.

- `public void onNewToken(String token)`
  - Purpose: Callback when FCM token is refreshed — intended to persist/send token to backend.

- `private void sendNotification(String title, String messageBody)`
  - Purpose: Build and show a `NotificationCompat` notification with `HomeActivity` deep-linking; creates notification channel for Android O+.

- `private void handleDataPayload(String type)`
  - Purpose: Placeholder for processing data-only messages (e.g., `new_request`, `donor_match`).

**utils/MapplsHelper.java** ([app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java](app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java))

- `public static void initialize(Context context)`
  - Purpose: One-line helper to initialize Mappls SDK instance using manifest meta-data keys.

**utils/BadgeHelper.java** ([app/src/main/java/com/example/bloodbank/utils/BadgeHelper.java](app/src/main/java/com/example/bloodbank/utils/BadgeHelper.java))

- `public static Badge getBadge(int donationCount)`
  - Purpose: Return correct badge (icon/title/description/color) according to tier thresholds.

- `public static String getProgressMessage(int donationCount)`
  - Purpose: Compute user-facing message about progress to next tier.

- `public static String getMotivationalMessage(int donationCount)`
  - Purpose: Short encouragement strings per tier.

- `public static int calculatePoints(int donationCount, int totalUnits)`
  - Purpose: Utility points function for gamification (simple linear formula).

**adapters/BloodRequestAdapter.java** ([app/src/main/java/com/example/bloodbank/adapters/BloodRequestAdapter.java](app/src/main/java/com/example/bloodbank/adapters/BloodRequestAdapter.java))

- `onCreateViewHolder/onBindViewHolder/getItemCount()`
  - Purpose: Standard RecyclerView adapter lifecycle methods mapping `BloodRequest` objects into `item_blood_request` layout.

- `public void setBloodRequests(List<BloodRequest> bloodRequests)`
  - Purpose: Update dataset and refresh UI.

- `public void setUserLocation(double latitude, double longitude)`
  - Purpose: Provide user coordinates to compute distance shown in each item.

- `private double calculateDistance(...)`
  - Purpose: Haversine formula used to display distance (km) in item subtitle.

**adapters/BloodBankAdapter.java** ([app/src/main/java/com/example/bloodbank/adapters/BloodBankAdapter.java](app/src/main/java/com/example/bloodbank/adapters/BloodBankAdapter.java))

- Purpose: Render `BloodBank` entries with chip list of available blood groups, call/directions actions, status coloring and optional distance.

**adapters/DonationHistoryAdapter.java**, **DonorAdapter.java**, **MyBloodRequestAdapter.java**, **BloodGroupAdapter.java**, **BloodRequestsPagerAdapter.java**

- Purpose: Lightweight adapters and a `FragmentStateAdapter` for viewpager. Each follows the same pattern: inflate item layouts, bind model fields to views, and expose click listeners for list interactions.

---

End of Part 4.

---

Next steps: Continue Part 5 (remaining Activities, Fragments, other helpers, and line-level file+line linkification). Request which files you'd like me to prioritize for expanded, line-by-line comments.
