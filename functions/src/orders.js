"use strict";

const admin = require("firebase-admin");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { requireAuth, requireAdmin, generateOrderId } = require("./auth");
const { writeAuditLog } = require("./audit");

function formatIndiaDate(d = new Date()) {
  return d.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}

async function computeCouponDiscount(db, rawCode, sellingSubtotal) {
  const code = String(rawCode || "").trim().toUpperCase();
  if (!code) return { valid: false, discount: 0, couponRef: null, couponCode: "" };

  const snap = await db.collection("coupons").where("code", "==", code).limit(1).get();
  if (snap.empty) {
    throw new HttpsError("not-found", `Coupon '${code}' was not found.`);
  }
  const doc = snap.docs[0];
  const c = doc.data() || {};
  if (c.active === false) {
    throw new HttpsError("failed-precondition", `Coupon '${code}' is currently inactive.`);
  }
  const nowMs = Date.now();
  if (c.startDate && new Date(c.startDate).getTime() > nowMs) {
    throw new HttpsError("failed-precondition", `Coupon '${code}' is not active yet.`);
  }
  if (c.expiryDate && new Date(c.expiryDate).getTime() < nowMs) {
    throw new HttpsError("failed-precondition", `Coupon '${code}' has expired.`);
  }
  const minOrder = Number(c.minOrderValue || 0);
  if (sellingSubtotal < minOrder) {
    throw new HttpsError("failed-precondition", `Minimum order value of ₹${minOrder} is required for coupon '${code}'.`);
  }
  const usageLimit = Number(c.usageLimit || 0);
  const usedCount = Number(c.usedCount || 0);
  if (usageLimit > 0 && usedCount >= usageLimit) {
    throw new HttpsError("failed-precondition", `Coupon '${code}' usage limit has been reached.`);
  }

  let discount = 0;
  if (c.discountType === "PERCENTAGE") {
    discount = Math.round((sellingSubtotal * Number(c.discountValue || 0)) / 100);
    const maxDisc = Number(c.maxDiscount || 0);
    if (maxDisc > 0) discount = Math.min(discount, maxDisc);
  } else {
    discount = Math.round(Number(c.discountValue || 0));
  }
  discount = Math.max(0, Math.min(discount, sellingSubtotal));
  return { valid: true, discount, couponRef: doc.ref, couponCode: code };
}

const validateCoupon = onCall({ region: "asia-south1" }, async (request) => {
  requireAuth(request);
  const { code, orderSubtotal } = request.data || {};
  const subtotal = Math.max(0, Math.round(Number(orderSubtotal || 0)));
  const res = await computeCouponDiscount(admin.firestore(), code, subtotal);
  return { valid: res.valid, couponCode: res.couponCode, discountAmount: res.discount };
});

const validateCheckout = onCall({ region: "asia-south1" }, async (request) => {
  requireAuth(request);
  const db = admin.firestore();
  const { items, couponCode } = request.data || {};
  if (!Array.isArray(items) || items.length === 0 || items.length > 30) {
    throw new HttpsError("invalid-argument", "Cart must contain between 1 and 30 items.");
  }

  const [settingsSnap, featuresSnap] = await Promise.all([
    db.collection("appConfig").doc("storeSettings").get(),
    db.collection("appConfig").doc("featureToggles").get(),
  ]);
  const features = featuresSnap.exists ? featuresSnap.data() : {};
  if (features.productShoppingEnabled === false) {
    throw new HttpsError("failed-precondition", "Product shopping is temporarily disabled by the store.");
  }
  const settings = settingsSnap.exists ? settingsSnap.data() : {};
  const freeThreshold = Number(settings.freeDeliveryThreshold ?? 999);
  const baseDelivery = Number(settings.deliveryCharge ?? 79);

  let mrpTotal = 0;
  let sellingTotal = 0;
  const verifiedItems = [];

  for (const item of items) {
    const productId = String(item?.productId || "").trim();
    const qty = Math.trunc(Number(item?.quantity || 0));
    if (!productId || qty < 1 || qty > 10) {
      throw new HttpsError("invalid-argument", "Invalid product ID or quantity.");
    }
    const pSnap = await db.collection("products").doc(productId).get();
    if (!pSnap.exists) {
      throw new HttpsError("not-found", `Product '${productId}' is no longer available.`);
    }
    const p = pSnap.data() || {};
    if (p.active === false || p.inStock === false || Number(p.closingStock ?? 0) < qty) {
      throw new HttpsError("failed-precondition", `${p.name || productId} does not have enough stock.`);
    }
    const price = Math.max(0, Math.round(Number(p.price || 0)));
    const mrp = Math.max(price, Math.round(Number(p.mrp || price)));
    mrpTotal += mrp * qty;
    sellingTotal += price * qty;
    verifiedItems.push({ productId, productName: p.name || productId, price, mrp, quantity: qty });
  }

  let couponDiscount = 0;
  let appliedCoupon = "";
  if (couponCode) {
    const cRes = await computeCouponDiscount(db, couponCode, sellingTotal);
    couponDiscount = cRes.discount;
    appliedCoupon = cRes.couponCode;
  }

  const netSelling = Math.max(0, sellingTotal - couponDiscount);
  const deliveryCharge = netSelling >= freeThreshold ? 0 : baseDelivery;
  const totalAmount = netSelling + deliveryCharge;

  return {
    verifiedItems,
    subtotal: mrpTotal,
    mrpDiscount: Math.max(0, mrpTotal - sellingTotal),
    couponCode: appliedCoupon,
    couponDiscount,
    discount: Math.max(0, mrpTotal - sellingTotal) + couponDiscount,
    deliveryCharge,
    totalAmount,
    paymentMethod: "Cash on Delivery (COD)",
  };
});

/**
 * Atomic, idempotent server-side COD order creation.
 * Computes all prices, discounts, shipping, and stock decrements strictly from Firestore.
 */
const createCustomerOrder = onCall({ region: "asia-south1" }, async (request) => {
  const auth = requireAuth(request);
  const db = admin.firestore();
  const { items, address, couponCode, idempotencyKey } = request.data || {};

  if (!Array.isArray(items) || items.length === 0 || items.length > 30) {
    throw new HttpsError("invalid-argument", "Order must contain between 1 and 30 items.");
  }
  if (!address || !address.fullName || !address.mobile || !address.pinCode) {
    throw new HttpsError("invalid-argument", "Valid delivery address is required.");
  }

  const cleanIdem = idempotencyKey ? String(idempotencyKey).replace(/[^a-zA-Z0-9_\-]/g, "").slice(0, 80) : "";
  const orderId = cleanIdem ? `TSS-ORD-${cleanIdem}` : generateOrderId();
  const userOrderRef = db.collection("users").doc(auth.uid).collection("orders").doc(orderId);
  const mirrorOrderRef = db.collection("orders").doc(orderId);

  const [settingsSnap, featuresSnap] = await Promise.all([
    db.collection("appConfig").doc("storeSettings").get(),
    db.collection("appConfig").doc("featureToggles").get(),
  ]);
  const features = featuresSnap.exists ? featuresSnap.data() : {};
  if (features.productShoppingEnabled === false) {
    throw new HttpsError("failed-precondition", "Product shopping is currently unavailable.");
  }
  const settings = settingsSnap.exists ? settingsSnap.data() : {};
  if (settings.codEnabled === false) {
    throw new HttpsError("failed-precondition", "Cash on Delivery is currently disabled.");
  }
  const freeThreshold = Number(settings.freeDeliveryThreshold ?? 999);
  const baseDelivery = Number(settings.deliveryCharge ?? 79);

  const createdOrder = await db.runTransaction(async (tx) => {
    const existingSnap = await tx.get(userOrderRef);
    if (existingSnap.exists) {
      return { orderId, alreadyExisted: true, ...existingSnap.data() };
    }

    let mrpTotal = 0;
    let sellingTotal = 0;
    const snapshots = [];

    for (const item of items) {
      const productId = String(item?.productId || "").trim();
      const qty = Math.trunc(Number(item?.quantity || 0));
      if (!productId || qty < 1 || qty > 10) {
        throw new HttpsError("invalid-argument", "Invalid item in order.");
      }
      const prodRef = db.collection("products").doc(productId);
      const prodSnap = await tx.get(prodRef);
      if (!prodSnap.exists) {
        throw new HttpsError("not-found", `Product '${productId}' not found.`);
      }
      const p = prodSnap.data() || {};
      const currentStock = Math.max(0, Math.trunc(Number(p.closingStock ?? 0)));
      if (p.active === false || p.inStock === false || currentStock < qty) {
        throw new HttpsError("failed-precondition", `Insufficient stock for ${p.name || productId}.`);
      }
      const price = Math.max(0, Math.round(Number(p.price || 0)));
      const mrp = Math.max(price, Math.round(Number(p.mrp || price)));
      mrpTotal += mrp * qty;
      sellingTotal += price * qty;
      snapshots.push({ prodRef, productId, name: p.name || productId, price, mrp, qty, prevStock: currentStock });
    }

    let couponDiscount = 0;
    let appliedCoupon = "";
    let couponRef = null;
    if (couponCode) {
      const cRes = await computeCouponDiscount(db, couponCode, sellingTotal);
      couponDiscount = cRes.discount;
      appliedCoupon = cRes.couponCode;
      couponRef = cRes.couponRef;
    }

    const netSelling = Math.max(0, sellingTotal - couponDiscount);
    const deliveryCharge = netSelling >= freeThreshold ? 0 : baseDelivery;
    const totalAmount = netSelling + deliveryCharge;
    const totalDiscount = Math.max(0, mrpTotal - sellingTotal) + couponDiscount;
    const now = admin.firestore.FieldValue.serverTimestamp();

    for (const entry of snapshots) {
      const nextStock = entry.prevStock - entry.qty;
      tx.update(entry.prodRef, {
        closingStock: nextStock,
        inStock: nextStock > 0,
        updatedAt: now,
      });
      const movRef = db.collection("inventoryMovements").doc(`mov_${orderId}_${entry.productId}`);
      tx.set(movRef, {
        productId: entry.productId,
        productName: entry.name,
        previousStock: entry.prevStock,
        delta: -entry.qty,
        newStock: nextStock,
        reason: "CUSTOMER_ORDER",
        referenceId: orderId,
        actorUid: auth.uid,
        createdAt: now,
      });
    }

    if (couponRef) {
      tx.update(couponRef, {
        usedCount: admin.firestore.FieldValue.increment(1),
        updatedAt: now,
      });
    }

    const orderPayload = {
      userId: auth.uid,
      orderDate: formatIndiaDate(),
      expectedDeliveryDate: "Within 4–6 Days (Pan India)",
      items: snapshots.map((s) => ({
        productId: s.productId,
        productName: s.name,
        price: s.price,
        mrp: s.mrp,
        quantity: s.qty,
      })),
      addressSummary: String(address.addressSummary || `${address.houseFlat || ""}, ${address.city || ""}, ${address.state || ""} - ${address.pinCode}`).slice(0, 400),
      addressName: String(address.fullName).slice(0, 100),
      addressMobile: String(address.mobile).slice(0, 15),
      addressEmail: String(address.email || auth.token?.email || "").slice(0, 160),
      addressPinCode: String(address.pinCode).slice(0, 10),
      couponCode: appliedCoupon,
      subtotal: mrpTotal,
      discount: totalDiscount,
      deliveryCharge,
      totalAmount,
      paymentMethod: "Cash on Delivery (COD)",
      codPaymentStatus: "PENDING",
      currentStep: "PLACED",
      status: "ACTIVE",
      createdAt: now,
      updatedAt: now,
    };

    const userOrderDoc = { ...orderPayload };
    delete userOrderDoc.userId;
    delete userOrderDoc.codPaymentStatus;

    tx.set(userOrderRef, userOrderDoc);
    tx.set(mirrorOrderRef, orderPayload);
    return { orderId, alreadyExisted: false, totalAmount, deliveryCharge, discount: totalDiscount };
  });

  if (!createdOrder.alreadyExisted) {
    const now = admin.firestore.FieldValue.serverTimestamp();
    await db.collection("users").doc(auth.uid).collection("notifications").doc(`notif_${orderId}`).set({
      title: "Your order has been placed",
      message: `Order #${orderId} of ₹${createdOrder.totalAmount} (COD) confirmed.`,
      category: "Order",
      readFlag: false,
      createdAt: now,
      updatedAt: now,
    });
  }

  return { success: true, ...createdOrder };
});

const updateOrderStatus = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const db = admin.firestore();
  const { userId, orderId, currentStep, status, trackingNumber, courierName, codPaymentStatus, adminNotes } = request.data || {};
  if (!userId || !orderId || !currentStep || !status) {
    throw new HttpsError("invalid-argument", "userId, orderId, currentStep, and status are required.");
  }

  const orderRef = db.collection("users").doc(userId).collection("orders").doc(orderId);
  const snap = await orderRef.get();
  if (!snap.exists) {
    throw new HttpsError("not-found", "Order not found.");
  }
  const before = snap.data() || {};
  const now = admin.firestore.FieldValue.serverTimestamp();
  const updates = {
    currentStep,
    status,
    updatedAt: now,
  };
  if (trackingNumber !== undefined) updates.trackingNumber = String(trackingNumber).slice(0, 80);
  if (courierName !== undefined) updates.courierName = String(courierName).slice(0, 80);
  if (codPaymentStatus !== undefined) updates.codPaymentStatus = String(codPaymentStatus).slice(0, 30);
  if (adminNotes !== undefined) updates.adminNotes = String(adminNotes).slice(0, 500);

  await Promise.all([
    orderRef.update(updates),
    db.collection("orders").doc(orderId).set({ userId, ...updates }, { merge: true }),
    db.collection("users").doc(userId).collection("notifications").doc(`notif_${Date.now()}`).set({
      title: `Order #${orderId}: ${currentStep}`,
      message: `Your order status is now ${currentStep} (${status}).${trackingNumber ? ` Tracking: ${trackingNumber}` : ""}`,
      category: "Order",
      readFlag: false,
      createdAt: now,
      updatedAt: now,
    }),
  ]);

  await writeAuditLog({
    adminUid: auth.uid,
    action: "UPDATE_ORDER_STATUS",
    collection: "orders",
    documentId: orderId,
    beforeSummary: { currentStep: before.currentStep, status: before.status },
    afterSummary: { currentStep, status, trackingNumber: trackingNumber || "" },
  });

  return { success: true, orderId, currentStep, status };
});

module.exports = {
  validateCoupon,
  validateCheckout,
  createCustomerOrder,
  updateOrderStatus,
};
