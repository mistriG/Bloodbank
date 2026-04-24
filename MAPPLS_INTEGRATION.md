# Mappls Maps API Integration

This document describes the integration of Mappls (formerly MapmyIndia) Maps API into the BloodBank Android application.

## Overview

Mappls Maps API provides mapping, geocoding, and routing services specifically for India. The integration allows users to:
- View blood requests on an interactive map
- Filter requests by blood group
- Get directions to request locations
- Track current location
- View distance to each request

## API Credentials

The following credentials are configured in the app:

- **REST API Key**: `05fa1ca01139b5bad934fd1bf3f42850`
- **Client ID**: `96dHZVzsAuue3hU9LGwuTQZxrAydyfiJBWIR5UTFaY_0XIdG3CCRm0Jwwr1sHngQ_Bjmm7pyUm-WgqMH3QleIQ==`
- **Client Secret**: `lrFxI-iSEg_nJYvSKtiY4jws0ePSHZhJdYtOkUzVgKucU0yw7JEQ1S_bfWSApv2lmMAI3KcBUHkNIp32EicrKgfYXkjHJPrf`

### Security Note
⚠️ **IMPORTANT**: These credentials are currently hardcoded for development purposes. For production:
1. Store them in `local.properties` (gitignored)
2. Add the following to `local.properties`:
   ```properties
   MAPPLS_REST_API_KEY=your_key_here
   MAPPLS_CLIENT_ID=your_client_id_here
   MAPPLS_CLIENT_SECRET=your_client_secret_here
   ```
3. The build system is already configured to read from `gradle.properties` or use defaults

## Files Created/Modified

### New Files

1. **`app/src/main/java/com/example/bloodbank/utils/MapplsHelper.java`**
   - Utility class for Mappls SDK initialization
   - Handles API credential configuration

2. **`app/src/main/java/com/example/bloodbank/activities/BloodRequestMapActivity.java`**
   - Main activity for displaying blood requests on map
   - Features: markers, bottom sheet details, filtering, directions

3. **`app/src/main/res/layout/activity_blood_request_map.xml`**
   - Layout for the map activity
   - Includes MapView, toolbar, bottom sheet, FABs

4. **`app/src/main/res/menu/menu_home.xml`**
   - Toolbar menu for HomeActivity
   - Adds map view navigation option

### Modified Files

1. **`app/build.gradle.kts`**
   - Added Mappls SDK dependencies
   - Added BuildConfig fields for API credentials
   - Enabled buildConfig feature

2. **`settings.gradle.kts`**
   - Added Mappls maven repository

3. **`app/src/main/AndroidManifest.xml`**
   - Added Mappls API key meta-data
   - Added BloodRequestMapActivity declaration
   - Configured location permissions (already present)

4. **`app/src/main/java/com/example/bloodbank/activities/HomeActivity.java`**
   - Added toolbar menu support
   - Added navigation to map view

## Usage

### Launching the Map View

From the HomeActivity, users can:
1. Tap the map icon in the toolbar
2. View all active blood requests as markers on the map

### Map Features

1. **Markers**: Each blood request is shown as a marker
2. **Filter**: Tap the filter FAB to filter by blood group
3. **Location**: Tap the location FAB to center on current location
4. **Details**: Tap a marker to see request details in bottom sheet
5. **Directions**: Tap "Directions" to open navigation app
6. **View Details**: Tap "View Details" to see full request information

## Initialization

Mappls SDK is initialized in `BloodRequestMapActivity` onCreate:
```java
MapplsHelper.initialize(this);
```

This must be called before any Mappls map operations.

## Permissions

The app requires these permissions for map functionality:
- `ACCESS_FINE_LOCATION`: For current location tracking
- `ACCESS_COARSE_LOCATION`: For approximate location
- `INTERNET`: For loading map tiles

These are already declared in AndroidManifest.xml.

## Dependencies

Added Mappls SDK dependencies:
```kotlin
implementation("com.mappls.sdk:mappls-android-sdk:8.3.0")
implementation("com.mappls.sdk:place-widget:2.2.0")
implementation("com.mappls.sdk:direction-ui:1.1.0")
implementation("com.mappls.sdk:nearby-ui:1.0.7")
```

## Testing

After syncing Gradle:
1. Run the app
2. Navigate to HomeActivity
3. Tap the map icon in toolbar
4. Verify map loads with blood request markers
5. Test filtering, location tracking, and directions

## Troubleshooting

### Map not loading
- Verify API credentials are correct
- Check internet connection
- Ensure location permissions are granted
- Check Logcat for SDK initialization errors

### No markers visible
- Verify blood requests in Firestore have latitude/longitude values
- Check filter settings
- Zoom out to see all markers

### Build errors
- Run `./gradlew clean build` (or `gradlew.bat clean build` on Windows)
- Sync Gradle files in Android Studio
- Verify Mappls maven repository is accessible

## Resources

- [Mappls Developer Console](https://apis.mappls.com/console/)
- [Mappls Android SDK Documentation](https://github.com/mappls-api/mappls-android-sdk)
- [API Documentation](https://apis.mappls.com/advancedmaps/doc/v1.0/android/Introduction.html)

## Next Steps

Potential enhancements:
1. Add clustering for many markers
2. Implement route drawing between user and request location
3. Add search/autocomplete for locations
4. Show traffic information
5. Add custom marker icons based on urgency level
6. Cache map tiles for offline use
