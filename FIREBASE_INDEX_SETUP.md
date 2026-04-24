# Firebase Firestore Indexes Setup Guide

## What are Composite Indexes?

Firestore requires composite indexes when you perform queries that combine multiple fields, especially when using both `whereEqualTo()` and `orderBy()` on different fields.

## Why You Need Them

Your app uses queries like:
- `whereEqualTo("status", "ACTIVE")` + `orderBy("requestDate")`
- `whereEqualTo("requestorId", userId)` + `orderBy("requestDate")`

These require composite indexes to work efficiently.

## Current Solution

✅ **Already Fixed**: The app now has fallback queries that work without indexes by:
1. Fetching data without `orderBy`
2. Sorting results in memory
3. Automatically using fallback when index is missing

## Setting Up Indexes (Optional but Recommended)

For better performance, you can create the indexes:

### Method 1: Automatic (Recommended)
1. Run the app and trigger the error
2. Check Android Studio Logcat for an error message with a link
3. The error will contain a Firebase Console URL
4. Click the URL to automatically create the index

### Method 2: Manual Setup
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Select your project
3. Navigate to **Firestore Database** → **Indexes**
4. Click **Add Index**
5. Create these indexes:

#### Index 1: Active Blood Requests
- **Collection ID**: `bloodRequests`
- **Fields to index**:
  - `status` (Ascending)
  - `requestDate` (Descending)
- **Query scope**: Collection

#### Index 2: User Blood Requests  
- **Collection ID**: `bloodRequests`
- **Fields to index**:
  - `requestorId` (Ascending)
  - `requestDate` (Descending)
- **Query scope**: Collection

#### Index 3: Search Requests (Multiple variations needed)
- **Collection ID**: `bloodRequests`
- **Fields**: `status`, `bloodGroup`, `requestDate`
- **Fields**: `status`, `city`, `requestDate`
- **Fields**: `status`, `bloodGroup`, `city`, `requestDate`

## Index Build Time

After creating indexes:
- Small databases: 1-5 minutes
- Larger databases: Up to 30 minutes
- You'll receive email notification when complete

## Testing

1. After indexes are built, the app will use them automatically
2. The fallback queries will no longer be needed
3. Performance will be significantly better with large datasets

## Notes

- The app works without indexes (using fallback)
- Indexes are only needed for production/large datasets
- During development, fallback queries are sufficient
