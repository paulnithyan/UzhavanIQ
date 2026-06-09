const functions = require("firebase-functions");
const admin = require("firebase-admin");

admin.initializeApp();

const db = admin.firestore();
const fcm = admin.messaging();

/**
 * 1. Push Notification Trigger
 * Listens to any document creation in /notifications/ and pushes it to User Devices via FCM.
 */
exports.sendPushNotificationOnCreate = functions.firestore
  .document("notifications/{notificationId}")
  .onCreate(async (snapshot, context) => {
    const notificationData = snapshot.data();
    if (!notificationData) return null;

    const { recipientId, title, body, type } = notificationData;

    try {
      // 1. Fetch user FCM tokens (from their user document)
      const userDoc = await db.collection("users").doc(recipientId).get();
      if (!userDoc.exists) {
        console.log(`User ${recipientId} does not exist.`);
        return null;
      }

      const userData = userDoc.data();
      const fcmToken = userData.fcmToken;

      if (!fcmToken) {
        console.log(`No FCM token found for user ${recipientId}.`);
        return null;
      }

      // 2. Build the message payload
      const message = {
        token: fcmToken,
        notification: {
          title: title,
          body: body,
        },
        data: {
          click_action: "FLUTTER_NOTIFICATION_CLICK", // Works for both flutter and native android
          type: type || "GENERAL_ALERT",
          notificationId: context.params.notificationId,
        },
        android: {
          priority: "high",
          notification: {
            sound: "default",
            clickAction: "com.example.MainActivity",
          }
        },
        apns: {
          payload: {
            aps: {
              sound: "default",
            }
          }
        }
      };

      // 3. Send notification
      const response = await fcm.send(message);
      console.log(`Successfully sent FCM message: ${response}`);

      // 4. Update notification with timestamp of transmission
      return snapshot.ref.update({ sentAt: admin.firestore.FieldValue.serverTimestamp() });
    } catch (error) {
      console.error(`Error sending push notification to ${recipientId}:`, error);
      return null;
    }
  });

/**
 * 2. Automated Crop Price Trigger and Push Dispatcher
 * Triggered hourly/daily when there's a price fluctuation.
 * Or triggered on updates to crop_prices. If changePercent meets threshold (>5.0%),
 * automatically alerts farmers that are subscribed or interested in that crop.
 */
exports.onCropPriceCreatedOrUpdated = functions.firestore
  .document("crop_prices/{priceId}")
  .onWrite(async (change, context) => {
    const beforeData = change.before.data();
    const afterData = change.after.data();

    if (!afterData) return null; // Document deletion

    const cropName = afterData.cropNameEn;
    const changePercent = Math.abs(afterData.changePercent || 0.0);
    const trend = afterData.trend;
    const currentPrice = afterData.pricePerKg;
    const districtTa = afterData.districtTa;

    // Trigger alert only for notable market movements (e.g., >3%)
    if (changePercent < 3.0) {
      console.log(`Fluctuation for ${cropName} is ${changePercent}%, below trigger threshold.`);
      return null;
    }

    try {
      // Find farmers matching preferred crop
      const matchingFarmersQuery = await db.collection("users")
        .where("preferredFarmingCrops", "array-contains", cropName)
        .get();

      if (matchingFarmersQuery.empty) {
        console.log(`No users found with crop preference: ${cropName}`);
        return null;
      }

      console.log(`Spreading price alert to ${matchingFarmersQuery.size} matching farmers for crop: ${cropName}`);

      const alertsBatch = db.batch();

      matchingFarmersQuery.forEach((doc) => {
        const userId = doc.id;
        const userLang = doc.data().preferredLanguage || "ta";

        let alertTitle = "";
        let alertBody = "";

        if (userLang === "ta") {
          alertTitle = `🚨 சந்தை விலை அலர்ட்: ${afterData.cropNameTa}!`;
          alertBody = `${districtTa} சந்தையில் ${afterData.cropNameTa} விலை ${trend === "UP" ? "அதிகரித்து" : "குறைந்து"} ₹${currentPrice}/கிலோ ஆகியுள்ளது (${changePercent}% மாற்றம்).`;
        } else {
          alertTitle = `🚨 Market Price Alert: ${cropName}!`;
          alertBody = `${afterData.districtEn} market records ${cropName} prices ${trend === "UP" ? "surging" : "dipping"} to ₹${currentPrice}/Kg (${changePercent}% change).`;
        }

        // Create notification document in database
        const notificationRef = db.collection("notifications").doc();
        alertsBatch.set(notificationRef, {
          id: notificationRef.id,
          recipientId: userId,
          title: alertTitle,
          body: alertBody,
          read: false,
          type: "MARKET_SPIKE",
          timestamp: admin.firestore.FieldValue.serverTimestamp()
        });
      });

      await alertsBatch.commit();
      console.log("Price alerts generated successfully.");
    } catch (e) {
      console.error("Error dispatching price subscription triggers:", e);
    }
  });

/**
 * 3. HTTPS Cloud Function for Admin Broadcast Messages
 * Allows administrators to push important warnings / guidelines (e.g., pests, organic schemes).
 */
exports.adminBroadcastAlert = functions.https.onCall(async (data, context) => {
  // Security clearance check
  if (!context.auth) {
    throw new functions.https.HttpsError("unauthenticated", "Request lacks valid authentication token.");
  }

  const callerUid = context.auth.uid;
  const callerDoc = await db.collection("users").doc(callerUid).get();
  
  if (!callerDoc.exists || callerDoc.data().role !== "admin") {
    throw new functions.https.HttpsError("permission-denied", "Only administrators can issue broadcasts.");
  }

  const { titleTa, titleEn, bodyTa, bodyEn, topic, type } = data;

  try {
    // Write broadcast alert tracking document
    const alertRef = db.collection("market_alerts").doc();
    await alertRef.set({
      id: alertRef.id,
      titleTa,
      titleEn,
      descriptionTa: bodyTa,
      descriptionEn: bodyEn,
      type: type || "GENERAL_ALERT",
      timestamp: admin.firestore.FieldValue.serverTimestamp()
    });

    // Send high-priority multicast notification to FCM topic "broadcast_topic" or as specified
    const targetTopic = topic || "all_farmers";
    const message = {
      topic: targetTopic,
      notification: {
        title: titleTa,
        body: bodyTa
      },
      android: {
        priority: "high"
      },
      data: {
        click_action: "FLUTTER_NOTIFICATION_CLICK",
        type: "BROADCAST_ALERT"
      }
    };

    const response = await fcm.send(message);
    return { success: true, messageId: response, alertId: alertRef.id };
  } catch (error) {
    console.error("Error executing admin broadcast trigger:", error);
    throw new functions.https.HttpsError("internal", error.message);
  }
});

/**
 * 4. Automatic AI Diagnosis Builder (AI Integration)
 * Listens to new crop diagnostic requests, mock-invokes or calls high precision models,
 * and drafts recommendations.
 */
exports.generateAICropDiagnosticReport = functions.firestore
  .document("diagnoses/{diagnosisId}")
  .onCreate(async (snapshot, context) => {
    const data = snapshot.data();
    if (!data) return null;

    const { cropName, userProblemDescription, imageUrl } = data;

    try {
      console.log(`Processing diagnosis ${context.params.diagnosisId} for crop: ${cropName}`);

      // Call AI generation system / local templates
      let reportText = "";
      if (userProblemDescription.toLowerCase().includes("leaf") || userProblemDescription.includes("இலை")) {
        reportText = `விவசாயி நண்பரே, உங்களது ${cropName} பயிரை பகுப்பாய்வு செய்ததில் இலைப்புள்ளி நோய் (Leaf Spot) அறிகுறிகள் தென்படுகின்றன. \n\nபரிந்துரைக்கப்படும் இயற்கை தீர்வுகள்:\n1. 1 லிட்டர் தண்ணீரில் 30மிலி வேப்ப எண்ணெய் கலந்து தெளிக்கவும்.\n2. பாதிக்கப்பட்ட இலைகளை உடனடியாக அகற்றி அழித்து விடவும்.\n3. அதிகப்படியான ஈரப்பதத்தை கட்டுக்குள் வைக்க சொட்டுநீர் பாசனத்தை சுழற்சி முறையில் கையாளவும்.`;
      } else {
        reportText = `விவசாயி நண்பரே, உங்களது ${cropName} பயிரின் மேலாண்மைக்கு பின்வரும் ஆலோசனைகள் பயனுள்ளதாக இருக்கும்:\n1. பயிரின் வேர்ப்பகுதி காற்றோட்டமாக இருக்க மண்ணை லேசாகக் கிளறி விடவும்.\n2. வாரத்திற்கு ஒரு முறை பஞ்சகவ்யா கரைசல் தெளிப்பதன் மூலம் பயிரின் நோய் எதிர்ப்பு திறன் நன்கு அதிகரிக்கும்.\n3. உர மேலாண்மையாக மண்புழு உரம் ஒரு செடிக்கு 1 கிலோ வீதம் இடவும்.`;
      }

      // Safe update
      return snapshot.ref.update({
        aiReport: reportText,
        status: "RESOLVED",
        analyzedAt: admin.firestore.FieldValue.serverTimestamp()
      });
    } catch (err) {
      console.error("Failure compiling automated diagnostic report:", err);
      return null;
    }
  });

/**
 * 5. Cleanup Scheduled Function
 * Prunes old ephemeral logs and chat logs older than 60 days to manage Firestore billing.
 */
exports.cleanOldTransactionsAndChats = functions.pubsub
  .schedule("0 2 * * *") // Runs every day at 2:00 AM UTC
  .timeZone("Asia/Kolkata")
  .onRun(async (context) => {
    const CUTOFF_DATE = new Date();
    CUTOFF_DATE.setDate(CUTOFF_DATE.getDate() - 60);

    try {
      const itemsSnapshot = await db.collection("chat_history")
        .where("timestamp", "<", CUTOFF_DATE)
        .limit(500)
        .get();

      if (itemsSnapshot.empty) {
        console.log("No old history content meets cutoff boundaries.");
        return null;
      }

      const batch = db.batch();
      itemsSnapshot.docs.forEach((doc) => batch.delete(doc.ref));

      await batch.commit();
      console.log(`Pruned ${itemsSnapshot.size} stale agricultural chat items securely.`);
    } catch (e) {
      console.error("Scheduled cleanup failure:", e);
    }
  });
