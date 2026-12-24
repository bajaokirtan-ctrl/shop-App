"use strict";

const admin = require("firebase-admin");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { requireAuth, requireAdmin, generateBookingId } = require("./auth");
const { writeAuditLog } = require("./audit");

const SAMAGRI_EXTRAS = {
  PANDIT_ONLY: 0,
  PANDIT_PLUS_SAMAGRI: 1499,
  COMPLETE_ARRANGEMENT: 3499,
};

function formatIndiaDate(d = new Date()) {
  return d.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}

async function assertFeatureEnabled(db, toggleKey, label) {
  const snap = await db.collection("appConfig").doc("featureToggles").get();
  if (snap.exists && snap.data()?.[toggleKey] === false) {
    throw new HttpsError("failed-precondition", `${label} is currently unavailable.`);
  }
}

const createPanditBooking = onCall({ region: "asia-south1" }, async (request) => {
  const auth = requireAuth(request);
  const db = admin.firestore();
  await assertFeatureEnabled(db, "panditBookingEnabled", "Pandit Ji Booking");

  const d = request.data || {};
  const panditId = String(d.panditId || "").trim();
  if (!panditId || !d.customerName || !d.mobile || !d.preferredDate || !d.pinCode) {
    throw new HttpsError("invalid-argument", "Required Pandit booking fields are missing.");
  }

  const pSnap = await db.collection("pandits").doc(panditId).get();
  if (!pSnap.exists) {
    throw new HttpsError("not-found", "Selected Pandit profile not found.");
  }
  const pandit = pSnap.data() || {};
  if (pandit.active === false || (pandit.availabilityStatus && pandit.availabilityStatus !== "ACTIVE")) {
    throw new HttpsError("failed-precondition", "This Pandit Ji is currently unavailable for new bookings.");
  }

  const samagriOption = SAMAGRI_EXTRAS[d.samagriOption] !== undefined ? d.samagriOption : "PANDIT_ONLY";
  const panditCharges = Math.max(0, Math.round(Number(pandit.startingPrice || 2500)));
  const samagriCharges = SAMAGRI_EXTRAS[samagriOption];
  const serviceCharges = 200;
  const totalAmount = panditCharges + samagriCharges + serviceCharges;
  const bookingId = generateBookingId("PND");
  const now = admin.firestore.FieldValue.serverTimestamp();

  const payload = {
    panditId,
    panditName: String(pandit.name || "Pandit Ji").slice(0, 120),
    customerName: String(d.customerName).slice(0, 100),
    mobile: String(d.mobile).slice(0, 15),
    email: String(d.email || auth.token?.email || "user@thespiritualshop.app").slice(0, 160),
    pujaType: String(d.pujaType || "Vedic Puja").slice(0, 120),
    preferredDate: String(d.preferredDate).slice(0, 40),
    preferredTime: String(d.preferredTime || "09:00 AM").slice(0, 40),
    city: String(d.city || "").slice(0, 80),
    state: String(d.state || "").slice(0, 80),
    pinCode: String(d.pinCode).slice(0, 6),
    address: String(d.address || "").slice(0, 300),
    participants: String(d.participants || "4").slice(0, 20),
    languagePreference: String(d.languagePreference || "Hindi & Sanskrit").slice(0, 60),
    specialRequirements: String(d.specialRequirements || "").slice(0, 500),
    locationPreference: ["HOME", "TEMPLE", "OTHER"].includes(d.locationPreference) ? d.locationPreference : "HOME",
    samagriOption,
    panditCharges,
    samagriCharges,
    serviceCharges,
    totalAmount,
    bookingDate: formatIndiaDate(),
    status: "UPCOMING",
    createdAt: now,
    updatedAt: now,
  };

  await Promise.all([
    db.collection("users").doc(auth.uid).collection("panditBookings").doc(bookingId).set(payload),
    db.collection("panditBookings").doc(bookingId).set({ userId: auth.uid, ...payload }),
  ]);

  return { success: true, bookingId, totalAmount };
});

const createPujaBooking = onCall({ region: "asia-south1" }, async (request) => {
  const auth = requireAuth(request);
  const db = admin.firestore();
  await assertFeatureEnabled(db, "pujaBookingEnabled", "Puja & Katha Booking");

  const d = request.data || {};
  const serviceId = String(d.serviceId || "").trim();
  if (!serviceId || !d.customerName || !d.mobile || !d.preferredDate || !d.pinCode) {
    throw new HttpsError("invalid-argument", "Required Puja booking fields are missing.");
  }

  const sSnap = await db.collection("pujaServices").doc(serviceId).get();
  if (!sSnap.exists) {
    throw new HttpsError("not-found", "Selected Puja/Katha service not found.");
  }
  const svc = sSnap.data() || {};
  if (svc.active === false || (svc.availabilityStatus && svc.availabilityStatus !== "ACTIVE")) {
    throw new HttpsError("failed-precondition", svc.unavailableMessage || "This Puja service is temporarily unavailable.");
  }

  const samagriOption = SAMAGRI_EXTRAS[d.samagriOption] !== undefined ? d.samagriOption : "PANDIT_ONLY";
  const totalEstimatedAmount = Math.max(0, Math.round(Number(svc.startingPrice || 3100))) + SAMAGRI_EXTRAS[samagriOption];
  const bookingId = generateBookingId("PUJ");
  const now = admin.firestore.FieldValue.serverTimestamp();

  const payload = {
    serviceId,
    serviceName: String(svc.name || "Vedic Puja").slice(0, 140),
    customerName: String(d.customerName).slice(0, 100),
    mobile: String(d.mobile).slice(0, 15),
    email: String(d.email || auth.token?.email || "user@thespiritualshop.app").slice(0, 160),
    preferredDate: String(d.preferredDate).slice(0, 40),
    preferredTime: String(d.preferredTime || "09:00 AM").slice(0, 40),
    city: String(d.city || "").slice(0, 80),
    state: String(d.state || "").slice(0, 80),
    pinCode: String(d.pinCode).slice(0, 6),
    address: String(d.address || "").slice(0, 300),
    participants: String(d.participants || "6").slice(0, 20),
    specialInstructions: String(d.specialInstructions || "").slice(0, 500),
    samagriOption,
    totalEstimatedAmount,
    bookingDate: formatIndiaDate(),
    status: "UPCOMING",
    createdAt: now,
    updatedAt: now,
  };

  await Promise.all([
    db.collection("users").doc(auth.uid).collection("pujaBookings").doc(bookingId).set(payload),
    db.collection("pujaBookings").doc(bookingId).set({ userId: auth.uid, ...payload }),
  ]);

  return { success: true, bookingId, totalEstimatedAmount };
});

const createConsultancyBooking = onCall({ region: "asia-south1" }, async (request) => {
  const auth = requireAuth(request);
  const db = admin.firestore();
  await assertFeatureEnabled(db, "consultancyEnabled", "Expert Consultancy");

  const d = request.data || {};
  const serviceId = String(d.serviceId || "").trim();
  if (!serviceId || !d.fullName || !d.mobile || !d.preferredDate) {
    throw new HttpsError("invalid-argument", "Required Consultancy booking fields are missing.");
  }

  const sSnap = await db.collection("consultancyServices").doc(serviceId).get();
  if (!sSnap.exists) {
    throw new HttpsError("not-found", "Selected consultancy service not found.");
  }
  const svc = sSnap.data() || {};
  if (svc.active === false || (svc.availabilityStatus && svc.availabilityStatus !== "ACTIVE")) {
    throw new HttpsError("failed-precondition", svc.unavailableMessage || "This consultancy service is temporarily unavailable.");
  }

  const fee = Math.max(0, Math.round(Number(svc.fee || 1100)));
  const bookingId = generateBookingId("CON");
  const now = admin.firestore.FieldValue.serverTimestamp();

  const payload = {
    serviceId,
    serviceName: String(svc.name || "Spiritual Consultancy").slice(0, 140),
    expertName: String(svc.expertName || "Senior Vedic Acharya").slice(0, 140),
    fullName: String(d.fullName).slice(0, 100),
    mobile: String(d.mobile).slice(0, 15),
    email: String(d.email || auth.token?.email || "user@thespiritualshop.app").slice(0, 160),
    dateOfBirth: String(d.dateOfBirth || "").slice(0, 30),
    birthTime: String(d.birthTime || "").slice(0, 30),
    birthPlace: String(d.birthPlace || "").slice(0, 120),
    consultationMode: ["PHONE", "VIDEO", "ONLINE"].includes(d.consultationMode) ? d.consultationMode : "VIDEO",
    preferredDate: String(d.preferredDate).slice(0, 40),
    preferredTime: String(d.preferredTime || "05:00 PM").slice(0, 40),
    additionalInfo: String(d.additionalInfo || "").slice(0, 600),
    fee,
    bookingDate: formatIndiaDate(),
    status: "UPCOMING",
    createdAt: now,
    updatedAt: now,
  };

  await Promise.all([
    db.collection("users").doc(auth.uid).collection("consultancyBookings").doc(bookingId).set(payload),
    db.collection("consultancyBookings").doc(bookingId).set({ userId: auth.uid, ...payload }),
  ]);

  return { success: true, bookingId, fee };
});

const updateBookingStatus = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const db = admin.firestore();
  const { bookingType, userId, bookingId, status, assignedProvider, preferredDate, preferredTime, adminNotes } = request.data || {};
  const allowedCols = {
    pandit: "panditBookings",
    puja: "pujaBookings",
    consultancy: "consultancyBookings",
  };
  const colName = allowedCols[String(bookingType || "").toLowerCase()];
  if (!colName || !userId || !bookingId || !status) {
    throw new HttpsError("invalid-argument", "bookingType, userId, bookingId, and status are required.");
  }

  const ref = db.collection("users").doc(userId).collection(colName).doc(bookingId);
  const snap = await ref.get();
  if (!snap.exists) {
    throw new HttpsError("not-found", "Booking record not found.");
  }
  const before = snap.data() || {};
  const now = admin.firestore.FieldValue.serverTimestamp();
  const updates = { status, updatedAt: now };
  if (assignedProvider) updates.assignedProvider = String(assignedProvider).slice(0, 120);
  if (preferredDate) updates.preferredDate = String(preferredDate).slice(0, 40);
  if (preferredTime) updates.preferredTime = String(preferredTime).slice(0, 40);
  if (adminNotes !== undefined) updates.adminNotes = String(adminNotes).slice(0, 500);

  await Promise.all([
    ref.update(updates),
    db.collection(colName).doc(bookingId).set({ userId, ...updates }, { merge: true }),
    db.collection("users").doc(userId).collection("notifications").doc(`notif_${Date.now()}`).set({
      title: `Booking #${bookingId} Updated`,
      message: `Your booking status is now ${status}.${assignedProvider ? ` Assigned: ${assignedProvider}` : ""}`,
      category: "Booking",
      readFlag: false,
      createdAt: now,
      updatedAt: now,
    }),
  ]);

  await writeAuditLog({
    adminUid: auth.uid,
    action: "UPDATE_BOOKING_STATUS",
    collection: colName,
    documentId: bookingId,
    beforeSummary: { status: before.status },
    afterSummary: { status, assignedProvider: assignedProvider || "" },
  });

  return { success: true, bookingId, status };
});

module.exports = {
  createPanditBooking,
  createPujaBooking,
  createConsultancyBooking,
  updateBookingStatus,
};
