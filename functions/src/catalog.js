"use strict";

const admin = require("firebase-admin");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { requireAdmin } = require("./auth");
const { writeAuditLog } = require("./audit");

const ALLOWED_SERVICE_COLLECTIONS = new Set(["pandits", "pujaServices", "consultancyServices", "services"]);
const ALLOWED_SERVICE_STATUSES = new Set([
  "ACTIVE",
  "INACTIVE",
  "TEMPORARILY_UNAVAILABLE",
  "COMING_SOON",
  "BOOKING_CLOSED",
]);

const updateProductStatus = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const db = admin.firestore();
  const { productId, active, inStock, isBestseller, isNewArrival } = request.data || {};
  if (!productId) {
    throw new HttpsError("invalid-argument", "productId is required.");
  }

  const ref = db.collection("products").doc(String(productId).trim());
  const snap = await ref.get();
  if (!snap.exists) {
    throw new HttpsError("not-found", "Product not found.");
  }
  const before = snap.data() || {};
  const updates = { updatedAt: admin.firestore.FieldValue.serverTimestamp() };
  if (typeof active === "boolean") updates.active = active;
  if (typeof inStock === "boolean") updates.inStock = inStock;
  if (typeof isBestseller === "boolean") updates.isBestseller = isBestseller;
  if (typeof isNewArrival === "boolean") updates.isNewArrival = isNewArrival;

  await ref.update(updates);
  await writeAuditLog({
    adminUid: auth.uid,
    action: "UPDATE_PRODUCT_STATUS",
    collection: "products",
    documentId: ref.id,
    beforeSummary: { active: before.active, inStock: before.inStock },
    afterSummary: updates,
  });
  return { success: true, productId: ref.id };
});

const updateServiceAvailability = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const db = admin.firestore();
  const { collectionName, serviceId, availabilityStatus, unavailableMessage } = request.data || {};
  if (!ALLOWED_SERVICE_COLLECTIONS.has(collectionName) || !serviceId || !ALLOWED_SERVICE_STATUSES.has(availabilityStatus)) {
    throw new HttpsError("invalid-argument", "Valid collectionName, serviceId, and availabilityStatus are required.");
  }

  const ref = db.collection(collectionName).doc(String(serviceId).trim());
  const snap = await ref.get();
  if (!snap.exists) {
    throw new HttpsError("not-found", "Service not found.");
  }
  const before = snap.data() || {};
  const isActive = availabilityStatus === "ACTIVE";
  const updates = {
    active: isActive,
    availabilityStatus,
    unavailableMessage: String(unavailableMessage || "").slice(0, 240),
    updatedAt: admin.firestore.FieldValue.serverTimestamp(),
  };

  await ref.update(updates);
  await writeAuditLog({
    adminUid: auth.uid,
    action: "UPDATE_SERVICE_AVAILABILITY",
    collection: collectionName,
    documentId: ref.id,
    beforeSummary: { active: before.active, availabilityStatus: before.availabilityStatus || "ACTIVE" },
    afterSummary: { active: isActive, availabilityStatus },
  });

  return { success: true, collectionName, serviceId: ref.id, active: isActive, availabilityStatus };
});

module.exports = {
  updateProductStatus,
  updateServiceAvailability,
};
