"use strict";

const admin = require("firebase-admin");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { requireAdmin } = require("./auth");
const { writeAuditLog } = require("./audit");

async function adjustStockAtomic(db, { productId, delta, reason, actorUid, referenceId }) {
  const cleanId = String(productId || "").trim();
  const qtyDelta = Math.trunc(Number(delta));
  if (!cleanId || !Number.isFinite(qtyDelta) || qtyDelta === 0) {
    throw new HttpsError("invalid-argument", "Valid productId and non-zero delta are required.");
  }

  const prodRef = db.collection("products").doc(cleanId);
  const movementRef = db.collection("inventoryMovements").doc(`mov_${Date.now()}_${Math.floor(Math.random() * 10000)}`);

  const result = await db.runTransaction(async (tx) => {
    const snap = await tx.get(prodRef);
    if (!snap.exists) {
      throw new HttpsError("not-found", `Product '${cleanId}' does not exist.`);
    }
    const data = snap.data() || {};
    const prevStock = Number.isFinite(Number(data.closingStock)) ? Math.max(0, Math.trunc(Number(data.closingStock))) : 0;
    const nextStock = prevStock + qtyDelta;
    if (nextStock < 0) {
      throw new HttpsError("failed-precondition", `Insufficient stock for ${data.name || cleanId}. Available: ${prevStock}.`);
    }
    const now = admin.firestore.FieldValue.serverTimestamp();
    tx.update(prodRef, {
      closingStock: nextStock,
      inStock: nextStock > 0,
      updatedAt: now,
    });
    tx.set(movementRef, {
      productId: cleanId,
      productName: String(data.name || cleanId).slice(0, 160),
      previousStock: prevStock,
      delta: qtyDelta,
      newStock: nextStock,
      reason: String(reason || "ADJUSTMENT").slice(0, 100),
      referenceId: String(referenceId || "").slice(0, 120),
      actorUid: String(actorUid || "system").slice(0, 128),
      createdAt: now,
    });
    return { productId: cleanId, previousStock: prevStock, newStock: nextStock };
  });

  return result;
}

const reserveInventory = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const { productId, quantity, orderId } = request.data || {};
  const qty = Math.trunc(Number(quantity));
  if (!Number.isFinite(qty) || qty <= 0 || qty > 1000) {
    throw new HttpsError("invalid-argument", "Quantity must be between 1 and 1000.");
  }
  const res = await adjustStockAtomic(admin.firestore(), {
    productId,
    delta: -qty,
    reason: "ORDER_RESERVATION",
    actorUid: auth.uid,
    referenceId: orderId || "",
  });
  await writeAuditLog({
    adminUid: auth.uid,
    action: "RESERVE_INVENTORY",
    collection: "products",
    documentId: res.productId,
    beforeSummary: { closingStock: res.previousStock },
    afterSummary: { closingStock: res.newStock },
  });
  return { success: true, ...res };
});

const releaseInventory = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const { productId, quantity, orderId } = request.data || {};
  const qty = Math.trunc(Number(quantity));
  if (!Number.isFinite(qty) || qty <= 0 || qty > 1000) {
    throw new HttpsError("invalid-argument", "Quantity must be between 1 and 1000.");
  }
  const res = await adjustStockAtomic(admin.firestore(), {
    productId,
    delta: qty,
    reason: "ORDER_RELEASE",
    actorUid: auth.uid,
    referenceId: orderId || "",
  });
  await writeAuditLog({
    adminUid: auth.uid,
    action: "RELEASE_INVENTORY",
    collection: "products",
    documentId: res.productId,
    beforeSummary: { closingStock: res.previousStock },
    afterSummary: { closingStock: res.newStock },
  });
  return { success: true, ...res };
});

const adjustInventory = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const { productId, delta, reason } = request.data || {};
  const res = await adjustStockAtomic(admin.firestore(), {
    productId,
    delta,
    reason: reason || "MANUAL_ADMIN_ADJUSTMENT",
    actorUid: auth.uid,
    referenceId: "",
  });
  await writeAuditLog({
    adminUid: auth.uid,
    action: "ADJUST_INVENTORY",
    collection: "products",
    documentId: res.productId,
    beforeSummary: { closingStock: res.previousStock },
    afterSummary: { closingStock: res.newStock },
  });
  return { success: true, ...res };
});

module.exports = {
  adjustStockAtomic,
  reserveInventory,
  releaseInventory,
  adjustInventory,
};
