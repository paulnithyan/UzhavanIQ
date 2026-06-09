# Uzhavan IQ (உழவன் IQ) - Complete Firebase Backend Architecture

This directory houses the production-ready serverless backend setup for **Uzhavan IQ**, configured specifically to support both custom Android (Kotlin/Compose) and Flutter (Dart/Flutter context) client integration.

---

## 📂 Architecture Directory Index

*   **`firestore.rules`**: Production-grade database permissions enforcing strict rule profiles based on authentication roles (Farmer vs Trader vs Admin vs Staff).
*   **`firestore.indexes.json`**: Performance optimization structures establishing multi-field compound indexes to prevent runtime database exceptions.
*   **`storage.rules`**: Cloud Storage limits restricting file size limits (5MB-15MB) and restricting content types to verified images or PDFs.
*   **`firestore_schema.json`**: Technical documentation mapping all collection schemas (Users, Crop Prices, Buyers Directory, Chat History, Notifications, Crop Diagnoses) detailing constraints, indexes, and purposes.
*   **`functions/index.js`**: Serverless core running Node.js 18. Consists of 5 automated triggers:
    1.  `sendPushNotificationOnCreate`: Deploys immediate FCM pushes when a database notification is drafted.
    2.  `onCropPriceCreatedOrUpdated`: Scans price fluctuations (>3%), finds matching farmers subscribed to that crop, and creates targeted notification documents.
    3.  `adminBroadcastAlert`: Secured HTTPS call providing instant broadcast channels for administrators/staff.
    4.  `generateAICropDiagnosticReport`: Automatic AI agent trigger that drafts customized crop protection suggestions for pest photos.
    5.  `cleanOldTransactionsAndChats`: Automated Cron routine clearing stale chats older than 60 days to minimize database billing.
*   **`functions/package.json`**: Service runner dependency config.

---

## 🚀 Easy 3-Step Deployment Guide

To deploy this backend setup onto your live Google Cloud Firebase environment, follow these steps:

### 1. Install Firebase CLI & Login
```bash
# Install the Firebase tools globally
npm install -g firebase-tools

# Login to your Google Cloud Account
firebase login
```

### 2. Initialize and Match Your Project
```bash
# Link this directory structure to your existing Firebase console project
firebase use --add YOUR_FIREBASE_PROJECT_ID
```

### 3. Deploy Assets and Serverless Cloud Functions
```bash
# Deploy firestore rules and compound indexes
firebase deploy --only firestore

# Deploy storage security rules
firebase deploy --only storage

# Navigate to functions folder, install node dependencies, and deploy to Cloud Functions
cd functions
npm install
cd ..
firebase deploy --only functions
```

---

## 📱 Multi-Platform Integration Code SDK Snippets

### A. Flutter / Dart Client Code Integration Reference

To use this backend setup inside your Flutter codebase, initialize your Firebase plugins and construct the listeners.

#### 1. Setup Your `pubspec.yaml` Dependencies
```yaml
dependencies:
  flutter:
    sdk: flutter
  firebase_core: ^3.0.0
  firebase_auth: ^5.0.0
  cloud_firestore: ^5.0.0
  firebase_storage: ^3.0.0
  firebase_messaging: ^15.0.0
```

#### 2. Querying Live Localized Market Prices
```dart
import 'package:cloud_firestore/cloud_firestore.dart';

class MarketPriceService {
  final FirebaseFirestore _firestore = FirebaseFirestore.instance;

  // Stream daily market prices ordered by newest first
  Stream<QuerySnapshot> streamCropPrices(String cropName) {
    return _firestore
        .collection('crop_prices')
        .where('cropNameEn', isEqualTo: cropName)
        .orderBy('date', descending: true)
        .snapshots();
  }
}
```

#### 3. Uploading Crop Diagnosis Requests
```dart
import 'dart:io';
import 'package:firebase_storage/firebase_storage.dart';
import 'package:cloud_firestore/cloud_firestore.dart';

class DiagnosisService {
  final FirebaseStorage _storage = FirebaseStorage.instance;
  final FirebaseFirestore _firestore = FirebaseFirestore.instance;

  Future<void> submitDiagnosis({
    required String userId,
    required String cropName,
    required String problemDescription,
    required File imageFile,
  }) async {
    // 1. Upload file to Firebase Cloud Storage path matching security rules
    final String imageId = DateTime.now().millisecondsSinceEpoch.toString();
    final Reference storageRef = _storage.ref().child('crop_diagnoses/$userId/$imageId.jpg');
    
    final UploadTask uploadTask = storageRef.putFile(imageFile);
    final TaskSnapshot snapshot = await uploadTask;
    final String imageUrl = await snapshot.ref.getDownloadURL();

    // 2. Write metadata document to Firestore. 
    // This immediately triggers the serverless "generateAICropDiagnosticReport" custom function!
    await _firestore.collection('diagnoses').add({
      'userId': userId,
      'cropName': cropName,
      'userProblemDescription': problemDescription,
      'imageUrl': imageUrl,
      'status': 'PENDING',
      'createdAt': FieldValue.serverTimestamp(),
    });
  }
}
```

---

### B. Android / Kotlin Client Code Integration Reference

For native Android layouts, the platform utilizes your newly compiled `UzhavanFirebaseService` module:

```kotlin
// Inject or call the Service from your Composable or ViewModel
val firebaseService: UzhavanFirebaseService = UzhavanFirebaseServiceImpl(context)

// Example: Registring Push Notification ID on screen launch or login
scope.launch {
    val success = firebaseService.registerDeviceFcmToken(
        userId = currentUser.id,
        token = "fcm_device_registration_token_192837"
    )
    if (success) {
        Log.i("UzhavanAuth", "Push Channel active.")
    }
}
```
