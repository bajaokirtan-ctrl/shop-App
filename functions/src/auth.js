"use strict";

const crypto = require("crypto");
const admin = require("firebase-admin");
const { onCall, HttpsError } = require("firebase-functions/v2/https");

const STORE_OWNER_EMAIL = "bajaokirtan@gmail.com";

function requireAuth(request) {
  if (!request.auth || !request.auth.uid) {
    throw new HttpsError("unauthenticated", "Authentication is required to perform this action.");
  }
  return request.auth;
}

async function isAdminUid(auth) {
  if (!auth || !auth.uid) return false;
  if (auth.token && auth.token.admin === true) return true;
  if (
    auth.token &&
    auth.token.email_verified === true &&
    typeof auth.token.email === "string" &&
    auth.token.email.toLowerCase() === STORE_OWNER_EMAIL
  ) {
    return true;
  }
  const db = admin.firestore();
  const [adminSnap, adminUserSnap] = await Promise.all([
    db.collection("admins").doc(auth.uid).get(),
    db.collection("adminUsers").doc(auth.uid).get(),
  ]);
  return adminSnap.exists || adminUserSnap.exists;
}

async function requireAdmin(request) {
  const auth = requireAuth(request);
  const ok = await isAdminUid(auth);
  if (!ok) {
    throw new HttpsError("permission-denied", "Store Owner administrator authorization is required.");
  }
  return auth;
}

function generateOrderId() {
  const randomPart = crypto.randomInt(100000, 999999);
  return `TSS-ORD-${randomPart}`;
}

function generateBookingId(prefix = "BKG") {
  const safePrefix = String(prefix || "BKG").replace(/[^A-Z]/g, "").slice(0, 4) || "BKG";
  const randomPart = crypto.randomInt(10000, 99999);
  return `TSS-${safePrefix}-${randomPart}`;
}

/**
 * Grants the verified `admin: true` custom claim strictly to the authenticated store owner.
 * Never accepts caller-provided role flags.
 */
const grantOwnerAdminClaim = onCall({ region: "asia-south1" }, async (request) => {
  const auth = requireAuth(request);
  const email = (auth.token && typeof auth.token.email === "string") ? auth.token.email.toLowerCase() : "";
  const isVerifiedOwnerEmail = email === STORE_OWNER_EMAIL && auth.token.email_verified === true;
  const db = admin.firestore();
  const existingRecord = await db.collection("admins").doc(auth.uid).get();

  if (!isVerifiedOwnerEmail && !existingRecord.exists) {
    throw new HttpsError("permission-denied", "Only the authorized store owner can claim admin privileges.");
  }

  await admin.auth().setCustomUserClaims(auth.uid, { admin: true, role: "owner_admin" });
  const now = admin.firestore.FieldValue.serverTimestamp();
  await Promise.all([
    db.collection("admins").doc(auth.uid).set({
      uid: auth.uid,
      email,
      role: "owner_admin",
      updatedAt: now,
    }, { merge: true }),
    db.collection("adminUsers").doc(auth.uid).set({
      uid: auth.uid,
      email,
      role: "owner_admin",
      updatedAt: now,
    }, { merge: true }),
  ]);

  return { success: true, uid: auth.uid, admin: true };
});

const generateOrderIdCallable = onCall({ region: "asia-south1" }, async (request) => {
  requireAuth(request);
  return { orderId: generateOrderId() };
});

const generateBookingIdCallable = onCall({ region: "asia-south1" }, async (request) => {
  requireAuth(request);
  const type = String(request.data?.type || "BKG").toUpperCase();
  const prefixMap = { PANDIT: "PND", PUJA: "PUJ", KATHA: "KTH", CONSULTANCY: "CON" };
  return { bookingId: generateBookingId(prefixMap[type] || "BKG") };
});

module.exports = {
  STORE_OWNER_EMAIL,
  requireAuth,
  requireAdmin,
  isAdminUid,
  generateOrderId,
  generateBookingId,
  grantOwnerAdminClaim,
  generateOrderIdCallable,
  generateBookingIdCallable,
};
