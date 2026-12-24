"use strict";

const admin = require("firebase-admin");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { requireAdmin } = require("./auth");
const { writeAuditLog } = require("./audit");

async function deliverNotificationToUser(db, { userId, title, message, category, deepLink }) {
  const now = admin.firestore.FieldValue.serverTimestamp();
  const notifId = `notif_${Date.now()}_${Math.floor(Math.random() * 1000)}`;
  await db.collection("users").doc(userId).collection("notifications").doc(notifId).set({
    title: String(title).slice(0, 140),
    message: String(message).slice(0, 500),
    category: String(category || "Announcement").slice(0, 40),
    readFlag: false,
    createdAt: now,
    updatedAt: now,
  });

  const userSnap = await db.collection("users").doc(userId).get();
  const fcmToken = userSnap.exists ? userSnap.data()?.fcmToken : null;
  if (fcmToken && typeof fcmToken === "string") {
    try {
      await admin.messaging().send({
        token: fcmToken,
        notification: { title: String(title).slice(0, 140), body: String(message).slice(0, 300) },
        data: { category: String(category || "Announcement"), deepLink: String(deepLink || "home") },
      });
    } catch (_) {
      // Stale FCM token ignored; in-app Firestore notification already saved
    }
  }
  return notifId;
}

const sendOrderNotification = onCall({ region: "asia-south1" }, async (request) => {
  await requireAdmin(request);
  const { userId, orderId, title, message } = request.data || {};
  if (!userId || !title || !message) {
    throw new HttpsError("invalid-argument", "userId, title, and message are required.");
  }
  const notifId = await deliverNotificationToUser(admin.firestore(), {
    userId,
    title,
    message,
    category: "Order",
    deepLink: orderId ? `order_tracking/${orderId}` : "orders_bookings/0",
  });
  return { success: true, notifId };
});

const sendBookingNotification = onCall({ region: "asia-south1" }, async (request) => {
  await requireAdmin(request);
  const { userId, title, message, category } = request.data || {};
  if (!userId || !title || !message) {
    throw new HttpsError("invalid-argument", "userId, title, and message are required.");
  }
  const notifId = await deliverNotificationToUser(admin.firestore(), {
    userId,
    title,
    message,
    category: category || "Booking",
    deepLink: "orders_bookings/1",
  });
  return { success: true, notifId };
});

const sendAdminBroadcast = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const db = admin.firestore();
  const { title, message, category, targetAudience, targetUserId, deepLink } = request.data || {};
  if (!title || !message) {
    throw new HttpsError("invalid-argument", "title and message are required.");
  }

  let deliveredCount = 0;
  if (targetAudience === "SINGLE_CUSTOMER" && targetUserId) {
    await deliverNotificationToUser(db, { userId: targetUserId, title, message, category, deepLink });
    deliveredCount = 1;
  } else {
    const usersSnap = await db.collection("users").limit(500).get();
    const now = admin.firestore.FieldValue.serverTimestamp();
    const chunks = [];
    let batch = db.batch();
    let countInBatch = 0;
    for (const userDoc of usersSnap.docs) {
      const ref = userDoc.ref.collection("notifications").doc(`bc_${Date.now()}_${deliveredCount}`);
      batch.set(ref, {
        title: String(title).slice(0, 140),
        message: String(message).slice(0, 500),
        category: String(category || "Announcement").slice(0, 40),
        readFlag: false,
        createdAt: now,
        updatedAt: now,
      });
      deliveredCount++;
      countInBatch++;
      if (countInBatch >= 400) {
        chunks.push(batch.commit());
        batch = db.batch();
        countInBatch = 0;
      }
    }
    if (countInBatch > 0) chunks.push(batch.commit());
    await Promise.all(chunks);
  }

  const broadcastId = `broadcast_${Date.now()}`;
  await db.collection("broadcasts").doc(broadcastId).set({
    title: String(title).slice(0, 140),
    message: String(message).slice(0, 500),
    category: String(category || "Announcement").slice(0, 40),
    targetAudience: String(targetAudience || "ALL_CUSTOMERS"),
    deepLink: String(deepLink || "home"),
    deliveredCount,
    sentBy: auth.uid,
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  await writeAuditLog({
    adminUid: auth.uid,
    action: "SEND_BROADCAST",
    collection: "broadcasts",
    documentId: broadcastId,
    afterSummary: { title, deliveredCount, targetAudience: targetAudience || "ALL_CUSTOMERS" },
  });

  return { success: true, broadcastId, deliveredCount };
});

module.exports = {
  sendOrderNotification,
  sendBookingNotification,
  sendAdminBroadcast,
};
