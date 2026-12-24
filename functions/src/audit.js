"use strict";

const admin = require("firebase-admin");
const { onCall, HttpsError } = require("firebase-functions/v2/https");
const { requireAdmin } = require("./auth");

const REDACTED_KEYS = new Set(["password", "token", "secret", "apiKey", "accessToken", "idToken"]);

function sanitizeSummary(obj) {
  if (!obj || typeof obj !== "object") return {};
  const out = {};
  for (const [key, val] of Object.entries(obj)) {
    if (REDACTED_KEYS.has(key)) continue;
    if (typeof val === "string") {
      out[key] = val.slice(0, 300);
    } else if (typeof val === "number" || typeof val === "boolean" || val === null) {
      out[key] = val;
    } else if (Array.isArray(val)) {
      out[key] = val.slice(0, 10);
    }
  }
  return out;
}

async function writeAuditLog({ adminUid, action, collection, documentId, beforeSummary, afterSummary }) {
  const db = admin.firestore();
  const logId = `audit_${Date.now()}_${Math.floor(Math.random() * 10000)}`;
  const payload = {
    adminUid: String(adminUid || "system").slice(0, 128),
    action: String(action || "UPDATE").slice(0, 80),
    collection: String(collection || "unknown").slice(0, 80),
    documentId: String(documentId || "").slice(0, 128),
    beforeSummary: sanitizeSummary(beforeSummary),
    afterSummary: sanitizeSummary(afterSummary),
    createdAt: admin.firestore.FieldValue.serverTimestamp(),
  };
  await db.collection("auditLogs").doc(logId).set(payload);
  return logId;
}

const createAuditLog = onCall({ region: "asia-south1" }, async (request) => {
  const auth = await requireAdmin(request);
  const { action, collection, documentId, beforeSummary, afterSummary } = request.data || {};
  if (!action || !collection || !documentId) {
    throw new HttpsError("invalid-argument", "action, collection, and documentId are required.");
  }
  const logId = await writeAuditLog({
    adminUid: auth.uid,
    action,
    collection,
    documentId,
    beforeSummary,
    afterSummary,
  });
  return { success: true, logId };
});

module.exports = {
  writeAuditLog,
  createAuditLog,
};
