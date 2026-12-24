"use strict";

const admin = require("firebase-admin");

if (!admin.apps.length) {
  admin.initializeApp();
}

const authModule = require("./src/auth");
const auditModule = require("./src/audit");
const ordersModule = require("./src/orders");
const bookingsModule = require("./src/bookings");
const inventoryModule = require("./src/inventory");
const notificationsModule = require("./src/notifications");
const catalogModule = require("./src/catalog");

module.exports = {
  // Admin Custom Claims & ID Generators
  grantOwnerAdminClaim: authModule.grantOwnerAdminClaim,
  generateOrderId: authModule.generateOrderIdCallable,
  generateBookingId: authModule.generateBookingIdCallable,

  // Checkout, Coupons & Orders
  validateCoupon: ordersModule.validateCoupon,
  validateCheckout: ordersModule.validateCheckout,
  createCustomerOrder: ordersModule.createCustomerOrder,
  updateOrderStatus: ordersModule.updateOrderStatus,

  // Inventory (Atomic Transactions + Movement Trail)
  reserveInventory: inventoryModule.reserveInventory,
  releaseInventory: inventoryModule.releaseInventory,
  adjustInventory: inventoryModule.adjustInventory,

  // Spiritual Services Bookings
  createPanditBooking: bookingsModule.createPanditBooking,
  createPujaBooking: bookingsModule.createPujaBooking,
  createConsultancyBooking: bookingsModule.createConsultancyBooking,
  updateBookingStatus: bookingsModule.updateBookingStatus,

  // Catalog & Service Availability Master Controls
  updateProductStatus: catalogModule.updateProductStatus,
  updateServiceAvailability: catalogModule.updateServiceAvailability,

  // Notifications & FCM Broadcasts
  sendOrderNotification: notificationsModule.sendOrderNotification,
  sendBookingNotification: notificationsModule.sendBookingNotification,
  sendAdminBroadcast: notificationsModule.sendAdminBroadcast,

  // Audit Logging
  createAuditLog: auditModule.createAuditLog,
};
