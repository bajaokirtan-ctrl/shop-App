const { test, describe, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require("@firebase/rules-unit-testing");

const PROJECT_ID = "the-spiritual-shop-6a89e";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

let testEnv;

function pastTimestamp(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

function futureTimestamp(msAhead = 60000) {
  return new Date(Date.now() + msAhead);
}

function validUserProfile(uid = ALICE_UID) {
  const now = pastTimestamp();
  return {
    userId: uid,
    fullName: "Aarav Sharma",
    mobile: "9876543210",
    email: "aarav@thespiritualshop.app",
    avatarIndex: 0,
    wishlistIds: ["prod_01"],
    recentSearches: ["Puja Thali"],
    createdAt: now,
    updatedAt: now,
  };
}

function validCartItem(productId = "prod_01") {
  const now = pastTimestamp();
  return {
    productId,
    quantity: 2,
    createdAt: now,
    updatedAt: now,
  };
}

function validAddress() {
  const now = pastTimestamp();
  return {
    fullName: "Aarav Sharma",
    mobile: "9876543210",
    alternateMobile: "",
    email: "aarav@thespiritualshop.app",
    houseFlat: "Flat 402, Shanti Enclave",
    streetArea: "Sector 18, Rohini",
    landmark: "Near Hanuman Mandir",
    city: "New Delhi",
    state: "Delhi",
    pinCode: "110089",
    type: "HOME",
    defaultAddress: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validOrder() {
  const now = pastTimestamp();
  return {
    orderDate: "26 Nov 2026",
    expectedDeliveryDate: "Within 4–6 Days (Pan India)",
    items: [
      {
        productId: "prod_01",
        productName: "Pure Brass Puja Thali Set",
        price: 1299,
        mrp: 1799,
        quantity: 1,
      },
    ],
    addressSummary: "Flat 402, Shanti Enclave, Sector 18, New Delhi, Delhi - 110089",
    addressName: "Aarav Sharma",
    addressMobile: "9876543210",
    addressEmail: "aarav@thespiritualshop.app",
    addressPinCode: "110089",
    subtotal: 1799,
    discount: 500,
    deliveryCharge: 0,
    totalAmount: 1299,
    paymentMethod: "Cash on Delivery (COD)",
    currentStep: "PLACED",
    status: "ACTIVE",
    createdAt: now,
    updatedAt: now,
  };
}

function validPanditBooking() {
  const now = pastTimestamp();
  return {
    panditId: "pandit_01",
    panditName: "Pandit Raghavendra Shastri",
    customerName: "Aarav Sharma",
    mobile: "9876543210",
    email: "aarav@thespiritualshop.app",
    pujaType: "Griha Pravesh Puja",
    preferredDate: "15 Dec 2026",
    preferredTime: "09:00 AM",
    city: "Varanasi",
    state: "Uttar Pradesh",
    pinCode: "221001",
    address: "B-14 Lanka Road, Varanasi",
    participants: "8",
    languagePreference: "Hindi & Sanskrit",
    specialRequirements: "Please bring havan samagri",
    locationPreference: "HOME",
    samagriOption: "PANDIT_PLUS_SAMAGRI",
    panditCharges: 3500,
    samagriCharges: 1499,
    serviceCharges: 200,
    totalAmount: 5199,
    bookingDate: "26 Nov 2026",
    status: "UPCOMING",
    createdAt: now,
    updatedAt: now,
  };
}

function validPujaBooking() {
  const now = pastTimestamp();
  return {
    serviceId: "puja_01",
    serviceName: "Satyanarayan Puja",
    customerName: "Aarav Sharma",
    mobile: "9876543210",
    email: "aarav@thespiritualshop.app",
    preferredDate: "20 Dec 2026",
    preferredTime: "10:30 AM",
    city: "Jaipur",
    state: "Rajasthan",
    pinCode: "302001",
    address: "12 Malviya Nagar, Jaipur",
    participants: "12",
    specialInstructions: "Morning muhurat preferred",
    samagriOption: "COMPLETE_ARRANGEMENT",
    totalEstimatedAmount: 6599,
    bookingDate: "26 Nov 2026",
    status: "UPCOMING",
    createdAt: now,
    updatedAt: now,
  };
}

function validConsultancyBooking() {
  const now = pastTimestamp();
  return {
    serviceId: "consult_01",
    serviceName: "Vedic Astrology Consultation",
    expertName: "Acharya Devendra Mishra",
    fullName: "Aarav Sharma",
    mobile: "9876543210",
    email: "aarav@thespiritualshop.app",
    dateOfBirth: "14 May 1995",
    birthTime: "06:45 AM",
    birthPlace: "Lucknow, UP",
    consultationMode: "VIDEO",
    preferredDate: "22 Dec 2026",
    preferredTime: "05:00 PM",
    additionalInfo: "Career and family guidance",
    fee: 1100,
    bookingDate: "26 Nov 2026",
    status: "UPCOMING",
    createdAt: now,
    updatedAt: now,
  };
}

function validNotification() {
  const now = pastTimestamp();
  return {
    title: "Your order has been placed",
    message: "Order #TSS-ORD-102938 received.",
    category: "Order",
    readFlag: false,
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync("firestore.rules", "utf8"),
      host: "127.0.0.1",
      port: 8085,
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  await testEnv.cleanup();
});

describe("Global Default-Deny & Unauthenticated Protection", () => {
  test("Unauthenticated users cannot read or write any user path or unknown collection", async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore();
    await assertFails(anonDb.collection("users").doc(ALICE_UID).get());
    await assertFails(anonDb.collection("users").doc(ALICE_UID).set(validUserProfile()));
    await assertFails(anonDb.collection("users").doc(ALICE_UID).collection("cart").get());
    await assertFails(anonDb.collection("users").doc(ALICE_UID).collection("orders").get());
    await assertFails(anonDb.collection("unknown_collection").doc("x").get());
  });
});

describe("Users Root Document (/users/{userId})", () => {
  test("Owner can create, read, update profile/wishlist/recentSearches, and cannot list all users", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const docRef = aliceDb.collection("users").doc(ALICE_UID);

    await assertSucceeds(docRef.set(validUserProfile(ALICE_UID)));
    await assertSucceeds(docRef.get());
    await assertFails(aliceDb.collection("users").get());

    // Partial update mirrors Kotlin updateWishlist & updateUserProfile
    await assertSucceeds(
      docRef.update({
        wishlistIds: ["prod_01", "prod_02"],
        updatedAt: pastTimestamp(500),
      })
    );
    await assertSucceeds(
      docRef.update({
        fullName: "Aarav K. Sharma",
        mobile: "9988776655",
        email: "aarav@thespiritualshop.app",
        avatarIndex: 2,
        updatedAt: pastTimestamp(300),
      })
    );

    // Reject immutable userId / createdAt tampering and ghost fields
    await assertFails(
      docRef.update({
        userId: BOB_UID,
        updatedAt: pastTimestamp(200),
      })
    );
    await assertFails(
      docRef.update({
        createdAt: pastTimestamp(100),
        updatedAt: pastTimestamp(100),
      })
    );
    await assertFails(
      docRef.update({
        isAdmin: true,
        updatedAt: pastTimestamp(100),
      })
    );
  });

  test("Cross-user access to /users/{userId} is strictly denied", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
    await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
    await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
    await assertFails(
      bobDb.collection("users").doc(ALICE_UID).update({ fullName: "Hacked", updatedAt: pastTimestamp(100) })
    );
    await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  });
});

describe("Shopping Cart (/users/{userId}/cart/{productId})", () => {
  test("Owner can CRUD cart items; rejects future timestamps, invalid qty, and cross-user access", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
    const itemRef = aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("prod_01");

    await assertSucceeds(itemRef.set(validCartItem("prod_01")));
    await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("cart").orderBy("createdAt", "asc").get());
    await assertSucceeds(itemRef.update({ quantity: 5, updatedAt: pastTimestamp(200) }));

    // Negative validations
    await assertFails(itemRef.update({ quantity: 99, updatedAt: pastTimestamp(100) }));
    await assertFails(itemRef.update({ quantity: 2, updatedAt: futureTimestamp() }));
    await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").doc("prod_01").get());
    await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cart").doc("prod_01").delete());

    await assertSucceeds(itemRef.delete());
  });
});

describe("Addresses (/users/{userId}/addresses/{addressId})", () => {
  test("Owner can CRUD addresses; validates PIN code and blocks cross-user access", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
    const col = aliceDb.collection("users").doc(ALICE_UID).collection("addresses");

    await assertSucceeds(col.doc("addr_01").set(validAddress()));
    await assertSucceeds(col.orderBy("createdAt", "desc").get());
    await assertSucceeds(col.doc("addr_01").update({ defaultAddress: false, updatedAt: pastTimestamp(200) }));

    // Invalid PIN code rejected
    await assertFails(col.doc("addr_bad").set({ ...validAddress(), pinCode: "1234" }));
    // Cross-user denied
    await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("addresses").get());

    await assertSucceeds(col.doc("addr_01").delete());
  });
});

describe("Orders (/users/{userId}/orders/{orderId})", () => {
  test("Owner can create ACTIVE order and read; Admin advances fulfillment live; customer tamper & delete denied", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const col = aliceDb.collection("users").doc(ALICE_UID).collection("orders");

    // Cannot create already-delivered or tampered order
    await assertFails(col.doc("TSS-ORD-999999").set({ ...validOrder(), status: "DELIVERED" }));

    await assertSucceeds(col.doc("TSS-ORD-102938").set(validOrder()));
    await assertSucceeds(col.orderBy("createdAt", "desc").get());
    // Customer cannot self-mutate totalAmount or fulfillment step
    await assertFails(
      col.doc("TSS-ORD-102938").update({
        totalAmount: 1,
        updatedAt: pastTimestamp(400),
      })
    );
    await assertFails(
      col.doc("TSS-ORD-102938").update({
        currentStep: "SHIPPED",
        status: "ACTIVE",
        updatedAt: pastTimestamp(300),
      })
    );
    // Admin advances order fulfillment live
    await assertSucceeds(
      ownerDb.collection("users").doc(ALICE_UID).collection("orders").doc("TSS-ORD-102938").update({
        currentStep: "CONFIRMED",
        status: "ACTIVE",
        updatedAt: pastTimestamp(200),
      })
    );
    // Delete is forbidden for audit integrity
    await assertFails(col.doc("TSS-ORD-102938").delete());
    // Cross-user denied
    await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").doc("TSS-ORD-102938").get());
  });
});

describe("Bookings (Pandit, Puja & Katha, Consultancy)", () => {
  test("Pandit booking create, list, Admin update, customer tamper denial, and cross-user isolation", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const col = aliceDb.collection("users").doc(ALICE_UID).collection("panditBookings");

    await assertSucceeds(col.doc("TSS-PND-1234").set(validPanditBooking()));
    await assertSucceeds(col.orderBy("createdAt", "desc").get());
    await assertFails(col.doc("TSS-PND-1234").update({ totalAmount: 0, updatedAt: pastTimestamp(200) }));
    await assertSucceeds(
      ownerDb.collection("users").doc(ALICE_UID).collection("panditBookings").doc("TSS-PND-1234").update({
        status: "CONFIRMED",
        updatedAt: pastTimestamp(100),
      })
    );
    await assertFails(col.doc("TSS-PND-1234").delete());
    await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("panditBookings").get());
  });

  test("Puja & Katha booking create, list, Admin live confirmation, and tamper lock", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const col = aliceDb.collection("users").doc(ALICE_UID).collection("pujaBookings");

    await assertSucceeds(col.doc("TSS-PUJ-5678").set(validPujaBooking()));
    await assertSucceeds(col.orderBy("createdAt", "desc").get());
    await assertFails(col.doc("TSS-PUJ-5678").update({ status: "COMPLETED", updatedAt: pastTimestamp(200) }));
    await assertSucceeds(
      ownerDb.collection("users").doc(ALICE_UID).collection("pujaBookings").doc("TSS-PUJ-5678").update({
        status: "CONFIRMED",
        updatedAt: pastTimestamp(100),
      })
    );
    await assertFails(col.doc("TSS-PUJ-5678").delete());
  });

  test("Consultancy booking create, list, Admin live confirmation, and tamper lock", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const col = aliceDb.collection("users").doc(ALICE_UID).collection("consultancyBookings");

    await assertSucceeds(col.doc("TSS-CON-9012").set(validConsultancyBooking()));
    await assertSucceeds(col.orderBy("createdAt", "desc").get());
    await assertFails(col.doc("TSS-CON-9012").update({ fee: 0, updatedAt: pastTimestamp(200) }));
    await assertSucceeds(
      ownerDb.collection("users").doc(ALICE_UID).collection("consultancyBookings").doc("TSS-CON-9012").update({
        status: "CONFIRMED",
        updatedAt: pastTimestamp(100),
      })
    );
    await assertFails(col.doc("TSS-CON-9012").delete());
  });
});

describe("Notifications (/users/{userId}/notifications/{notificationId})", () => {
  test("Admin creates notification; Owner reads, marks readFlag=true, and deletes; cannot spoof or cross-read", async () => {
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const col = aliceDb.collection("users").doc(ALICE_UID).collection("notifications");

    // Arbitrary unlinked client creation denied; Admin creation succeeds
    await assertFails(col.doc("notif_spoof").set(validNotification()));
    await assertSucceeds(
      ownerDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1700000001").set(validNotification())
    );
    await assertSucceeds(col.orderBy("createdAt", "desc").get());
    await assertSucceeds(col.doc("notif_1700000001").update({ readFlag: true, updatedAt: pastTimestamp(200) }));
    await assertFails(col.doc("notif_1700000001").update({ title: "Spoofed", updatedAt: pastTimestamp(100) }));
    await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());
    await assertSucceeds(col.doc("notif_1700000001").delete());
  });
});

describe("Public Storefront Catalog & Admin Role Protection", () => {
  const ADMIN_UID = "owner_admin_uid";

  function validCatalogProduct() {
    return {
      name: "Handcrafted Brass Thali",
      category: "PUJA_SAMAGRI",
      subcategory: "Puja Thali",
      brand: "Kashi Crafts",
      price: 1499,
      mrp: 2199,
      openingStock: 50,
      closingStock: 42,
      lowStockThreshold: 5,
      inStock: true,
      imageUrls: ["https://example.com/thali.jpg"],
    };
  }

  test("Anyone can read storefront catalog; non-admins cannot write or self-promote to /admins", async () => {
    const anonDb = testEnv.unauthenticatedContext().firestore();
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

    await assertSucceeds(anonDb.collection("products").get());
    await assertSucceeds(anonDb.collection("banners").get());
    await assertSucceeds(anonDb.collection("categories").get());
    await assertSucceeds(anonDb.collection("pandits").get());
    await assertSucceeds(anonDb.collection("pujaServices").get());
    await assertSucceeds(anonDb.collection("consultancyServices").get());
    await assertSucceeds(anonDb.collection("appConfig").doc("storeSettings").get());

    // Non-admin writes denied
    await assertFails(aliceDb.collection("products").doc("prod_99").set(validCatalogProduct()));
    await assertFails(aliceDb.collection("banners").doc("banner_1").set({ title: "Hack" }));
    await assertFails(aliceDb.collection("appConfig").doc("storeSettings").set({ storeName: "Hack" }));
    // Self-promotion strictly blocked
    await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ role: "owner" }));
    // Unverified owner email is NOT treated as admin
    const unverifiedOwnerDb = testEnv
      .authenticatedContext("unverified_owner", { email: "bajaokirtan@gmail.com", email_verified: false })
      .firestore();
    await assertFails(unverifiedOwnerDb.collection("products").doc("prod_99").set(validCatalogProduct()));
  });

  test("Verified owner email OR /admins/{uid} admin can manage catalog, list users, update orders & notify customers", async () => {
    // Seed /admins/{ADMIN_UID} via admin bypass (simulating Firebase Console)
    await testEnv.withSecurityRulesDisabled(async (ctx) => {
      await ctx.firestore().collection("admins").doc(ADMIN_UID).set({ role: "owner" });
    });

    const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
    const verifiedOwnerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

    // Admin CRUD on catalog collections
    await assertSucceeds(adminDb.collection("products").doc("prod_01").set(validCatalogProduct()));
    await assertSucceeds(
      adminDb.collection("products").doc("prod_01").update({ price: 1399, closingStock: 38 })
    );
    await assertSucceeds(verifiedOwnerDb.collection("banners").doc("banner_1").set({ title: "Diwali Sale", active: true }));
    await assertSucceeds(verifiedOwnerDb.collection("appConfig").doc("storeSettings").set({ storeName: "The Spiritual Shop" }));
    // Negative price rejected even for admin
    await assertFails(adminDb.collection("products").doc("prod_bad").set({ ...validCatalogProduct(), price: -50 }));

    // Customer creates profile, order, and booking
    await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
    await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("TSS-ORD-555").set(validOrder()));
    await assertSucceeds(
      aliceDb.collection("users").doc(ALICE_UID).collection("panditBookings").doc("TSS-PND-555").set(validPanditBooking())
    );

    // Admin can list all users, read & update customer order/booking, and push notification
    await assertSucceeds(adminDb.collection("users").get());
    await assertSucceeds(
      adminDb.collection("users").doc(ALICE_UID).collection("orders").doc("TSS-ORD-555").update({
        currentStep: "SHIPPED",
        status: "ACTIVE",
        updatedAt: pastTimestamp(100),
      })
    );
    await assertSucceeds(
      verifiedOwnerDb.collection("users").doc(ALICE_UID).collection("panditBookings").doc("TSS-PND-555").update({
        status: "COMPLETED",
        updatedAt: pastTimestamp(100),
      })
    );
    await assertSucceeds(
      adminDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_adm_1001").set(validNotification())
    );

    // Even admin cannot delete customer order history
    await assertFails(adminDb.collection("users").doc(ALICE_UID).collection("orders").doc("TSS-ORD-555").delete());
  });

  test("Phase 2: Custom admin claim, coupons, featureToggles, homeSections, reviews & immutable audit logs", async () => {
    const claimAdminDb = testEnv
      .authenticatedContext("claim_admin_uid", { admin: true })
      .firestore();
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const anonDb = testEnv.unauthenticatedContext().firestore();

    // Admin with custom claim can manage coupons, featureToggles, homeSections, and append auditLogs/inventoryMovements
    await assertSucceeds(
      claimAdminDb.collection("coupons").doc("DIWALI10").set({
        code: "DIWALI10",
        discountType: "PERCENTAGE",
        discountValue: 10,
        minOrderValue: 499,
        maxDiscount: 500,
        active: true,
      })
    );
    await assertSucceeds(
      claimAdminDb.collection("appConfig").doc("featureToggles").set({
        panditBookingEnabled: true,
        couponsEnabled: true,
        unavailableMessage: "Temporarily paused.",
      })
    );
    await assertSucceeds(
      claimAdminDb.collection("homeSections").doc("bestsellers").set({
        title: "Sacred Bestsellers",
        enabled: true,
        sortOrder: 3,
      })
    );
    await assertSucceeds(
      claimAdminDb.collection("auditLogs").doc("audit_1").set({
        action: "CREATE_COUPON",
        targetCollection: "coupons",
        targetId: "DIWALI10",
      })
    );
    await assertSucceeds(
      claimAdminDb.collection("inventoryMovements").doc("inv_1").set({
        productId: "prod_01",
        delta: 10,
        reason: "RESTOCK",
      })
    );

    // Public/customers can read coupons, featureToggles, homeSections, but cannot write them or read auditLogs
    await assertSucceeds(anonDb.collection("coupons").doc("DIWALI10").get());
    await assertSucceeds(anonDb.collection("appConfig").doc("featureToggles").get());
    await assertSucceeds(anonDb.collection("homeSections").doc("bestsellers").get());
    await assertFails(aliceDb.collection("coupons").doc("HACK99").set({ code: "HACK99", discountType: "FIXED", discountValue: 9999 }));
    await assertFails(aliceDb.collection("auditLogs").doc("audit_1").get());
    await assertFails(aliceDb.collection("inventoryMovements").doc("inv_1").get());

    // Audit logs & inventory movements are immutable (even admin cannot update or delete)
    await assertFails(claimAdminDb.collection("auditLogs").doc("audit_1").update({ action: "TAMPERED" }));
    await assertFails(claimAdminDb.collection("auditLogs").doc("audit_1").delete());
    await assertFails(claimAdminDb.collection("inventoryMovements").doc("inv_1").delete());
  });

  test("Owner can authorize company team admins via /adminInvites; customers cannot self-invite", async () => {
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const aliceDb = testEnv
      .authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true })
      .firestore();
    const managerDb = testEnv
      .authenticatedContext("manager_uid", { email: "manager@spiritualshop.in", email_verified: true })
      .firestore();

    // Non-owner cannot self-invite
    await assertFails(aliceDb.collection("adminInvites").doc("alice@example.com").set({ role: "admin" }));
    await assertFails(managerDb.collection("products").doc("prod_m1").set(validCatalogProduct()));

    // Owner authorizes manager@spiritualshop.in
    await assertSucceeds(ownerDb.collection("adminInvites").doc("manager@spiritualshop.in").set({ role: "admin", addedBy: "bajaokirtan@gmail.com" }));

    // Authorized verified manager can now manage catalog live
    await assertSucceeds(managerDb.collection("products").doc("prod_m1").set(validCatalogProduct()));
    // But invited manager cannot escalate by adding other admins without primary owner status
    await assertFails(managerDb.collection("adminInvites").doc("other@example.com").set({ role: "admin" }));
  });

  test("Mantras collection: public read allowed, customer write denied, admin create/update/delete allowed", async () => {
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const anonDb = testEnv.unauthenticatedContext().firestore();

    const mantraPayload = {
      title: "Gayatri Mantra",
      deity: "Maa Gayatri",
      category: "Morning",
      sanskritText: "ॐ भूर्भुवः स्वः तत्सवितुर्वरेण्यं",
      transliteration: "Om Bhur Bhuvah Svah",
      meaning: "We meditate on the divine radiance.",
      benefits: "Brings wisdom and peace.",
      bestTime: "Sunrise",
      recommendedCount: 108,
      sortOrder: 1,
      featured: true,
      active: true,
    };

    // Customers & unauthenticated users cannot write mantras
    await assertFails(anonDb.collection("mantras").doc("mnt_gayatri").set(mantraPayload));
    await assertFails(aliceDb.collection("mantras").doc("mnt_gayatri").set(mantraPayload));

    // Admin can create, update, and delete mantras
    await assertSucceeds(ownerDb.collection("mantras").doc("mnt_gayatri").set(mantraPayload));
    await assertSucceeds(ownerDb.collection("mantras").doc("mnt_gayatri").update({ recommendedCount: 21 }));

    // Public and customers can read mantras live
    await assertSucceeds(anonDb.collection("mantras").doc("mnt_gayatri").get());
    await assertSucceeds(aliceDb.collection("mantras").doc("mnt_gayatri").get());

    // Customer cannot delete; admin can delete
    await assertFails(aliceDb.collection("mantras").doc("mnt_gayatri").delete());
    await assertSucceeds(ownerDb.collection("mantras").doc("mnt_gayatri").delete());
  });

  test("Live Backend Permissions & Feature Flags: Admin grants instantly, users read live & cannot escalate", async () => {
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const anonDb = testEnv.unauthenticatedContext().firestore();

    // Admin sets live backend permissions & feature flags
    await assertSucceeds(
      ownerDb.collection("appPermissions").doc("global").set({
        allowPanditRegistration: true,
        allowInstantUserSignup: true,
        allowCodCheckout: true,
      })
    );
    await assertSucceeds(
      ownerDb.collection("featureFlags").doc("live").set({
        mantraAudioEnabled: true,
        panditLiveSwitchEnabled: true,
      })
    );

    // Public/apps read permissions live immediately
    await assertSucceeds(anonDb.collection("appPermissions").doc("global").get());
    await assertSucceeds(aliceDb.collection("featureFlags").doc("live").get());

    // Customers cannot write backend permissions or feature flags
    await assertFails(aliceDb.collection("appPermissions").doc("global").set({ allowCodCheckout: false }));
    await assertFails(aliceDb.collection("featureFlags").doc("live").update({ mantraAudioEnabled: false }));

    // Customer creates profile; Admin grants live per-user permission fields
    await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
    await assertSucceeds(
      ownerDb.collection("users").doc(ALICE_UID).update({
        accountStatus: "ACTIVE",
        role: "DEVOTEE",
        canGoLive: false,
        updatedAt: pastTimestamp(100),
      })
    );
    // Customer cannot self-escalate permissions
    await assertFails(
      aliceDb.collection("users").doc(ALICE_UID).update({
        role: "ADMIN",
        isApprovedPandit: true,
        updatedAt: pastTimestamp(50),
      })
    );
  });

  test("Pandit Ji Registration -> Admin Verification & Live Publishing -> Live ON/OFF & Booking Notifications", async () => {
    const PANDIT_UID = "pandit_uid_777";
    const LIVE_PANDIT_ID = "pandit_pandit_uid_777";
    const BOOKING_ID = "TSS-PND-LIVE-001";

    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const panditDb = testEnv.authenticatedContext(PANDIT_UID).firestore();
    const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
    const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

    const validPanditApp = {
      userId: PANDIT_UID,
      firstName: "Ramesh",
      lastName: "Shastri",
      mobile: "9876500111",
      whatsappNumber: "9876500111",
      email: "ramesh.shastri@example.com",
      dateOfBirth: "15/08/1985",
      gender: "Male",
      qualification: "Acharya in Shukla Yajurveda",
      experienceYears: 14,
      skills: ["Griha Pravesh", "Satyanarayan Katha", "Rudrabhishek"],
      languages: ["Hindi", "Sanskrit"],
      currentLocation: "Lanka, Varanasi",
      city: "Varanasi",
      state: "Uttar Pradesh",
      address: "B-12 Lanka, Varanasi",
      availableFromTime: "06:00 AM",
      availableToTime: "09:00 PM",
      availabilityTimeFrame: "06:00 AM to 09:00 PM",
      bio: "Experienced Vedic Pandit for traditional rituals.",
      profileImageUrl: "",
      bankAccountHolderName: "Ramesh Shastri",
      bankName: "SBI",
      bankAccountNumber: "123456789012",
      bankIfscCode: "SBIN0001234",
      upiId: "ramesh@upi",
      verificationStatus: "PENDING",
      bankVerified: false,
      isLiveOnline: false,
    };

    // 1. Pandit cannot self-approve or mark own bank verified
    await assertFails(
      panditDb.collection("panditApplications").doc(PANDIT_UID).set({
        ...validPanditApp,
        verificationStatus: "APPROVED",
      })
    );
    await assertFails(
      panditDb.collection("panditApplications").doc(PANDIT_UID).set({
        ...validPanditApp,
        bankVerified: true,
      })
    );

    // 2. Valid PENDING Pandit registration succeeds & is private (other users cannot read/list Bank/UPI)
    await assertSucceeds(panditDb.collection("panditApplications").doc(PANDIT_UID).set(validPanditApp));
    await assertSucceeds(panditDb.collection("panditApplications").doc(PANDIT_UID).get());
    await assertFails(aliceDb.collection("panditApplications").doc(PANDIT_UID).get());
    await assertFails(aliceDb.collection("panditApplications").get());

    // 2b. Pandit cannot self-publish active=true or live=true into unified /pandits collection
    await assertFails(
      panditDb.collection("pandits").doc(LIVE_PANDIT_ID).set({
        panditUserId: PANDIT_UID,
        name: "Pt. Ramesh Shastri",
        active: true,
        isLiveOnline: true,
        isVerified: true,
        verificationStatus: "APPROVED",
      })
    );
    // 2c. Valid locked PENDING record in unified /pandits collection (zero bank fields) succeeds
    await assertSucceeds(
      panditDb.collection("pandits").doc(LIVE_PANDIT_ID).set({
        panditUserId: PANDIT_UID,
        name: "Pt. Ramesh Shastri",
        city: "Varanasi",
        state: "Uttar Pradesh",
        currentLocation: "Lanka, Varanasi",
        availableTimeFrame: "06:00 AM to 09:00 PM",
        availabilityText: "Pending Admin Verification",
        active: false,
        isLiveOnline: false,
        isVerified: false,
        verificationStatus: "PENDING",
      })
    );
    // 2d. Registration Complete notification to own Pandit account succeeds (arbitrary spoof still denied)
    await assertSucceeds(
      panditDb.collection("users").doc(PANDIT_UID).collection("notifications").doc(`pandit_reg_${PANDIT_UID}`).set({
        ...validNotification(),
        title: "Pandit Ji Registration Complete!",
        category: "Pandit Portal",
      })
    );
    await assertFails(
      panditDb.collection("users").doc(PANDIT_UID).collection("notifications").doc("fake_order_notif").set({
        ...validNotification(),
        category: "Order",
      })
    );

    // 3. Admin verifies Bank/UPI & approves Pandit Ji live
    await assertSucceeds(ownerDb.collection("panditApplications").get());
    await assertSucceeds(
      ownerDb.collection("panditApplications").doc(PANDIT_UID).update({
        bankVerified: true,
        verificationStatus: "APPROVED",
        livePanditId: LIVE_PANDIT_ID,
        isLiveOnline: true,
      })
    );

    // 4. Anti-Bank-Leak Guard: Even Admin cannot accidentally publish private Bank/UPI fields to public /pandits
    await assertFails(
      ownerDb.collection("pandits").doc(LIVE_PANDIT_ID).set({
        panditUserId: PANDIT_UID,
        name: "Pt. Ramesh Shastri",
        active: true,
        isLiveOnline: true,
        bankAccountNumber: "123456789012",
      })
    );

    // 5. Sanitized public profile publishes LIVE & devotees read immediately
    await assertSucceeds(
      ownerDb.collection("pandits").doc(LIVE_PANDIT_ID).set({
        panditUserId: PANDIT_UID,
        name: "Pt. Ramesh Shastri",
        city: "Varanasi",
        state: "Uttar Pradesh",
        currentLocation: "Lanka, Varanasi",
        availableTimeFrame: "06:00 AM to 09:00 PM",
        availabilityText: "LIVE Now • 06:00 AM to 09:00 PM",
        active: true,
        isVerified: true,
        verificationStatus: "APPROVED",
        isLiveOnline: true,
      })
    );
    await assertSucceeds(aliceDb.collection("pandits").doc(LIVE_PANDIT_ID).get());

    // 6. Approved Pandit toggles LIVE ON/OFF live on both own application & public listing
    await assertSucceeds(
      panditDb.collection("panditApplications").doc(PANDIT_UID).update({
        isLiveOnline: false,
        currentLocation: "Assi Ghat, Varanasi",
        updatedAt: pastTimestamp(200),
      })
    );
    await assertSucceeds(
      panditDb.collection("pandits").doc(LIVE_PANDIT_ID).update({
        isLiveOnline: false,
        availabilityText: "Currently Offline • 06:00 AM to 09:00 PM",
        currentLocation: "Assi Ghat, Varanasi",
        updatedAt: pastTimestamp(200),
      })
    );
    // Pandit cannot tamper with unauthorized fields like rating or active on /pandits
    await assertFails(panditDb.collection("pandits").doc(LIVE_PANDIT_ID).update({ rating: 5.0 }));

    // 7. Client books Pandit Ji -> Dispatch Queue + Live Notification to Pandit Ji -> Pandit Confirms + Notifies Client
    const bookingPayload = {
      ...validPanditBooking(),
      panditId: LIVE_PANDIT_ID,
      panditUserId: PANDIT_UID,
      panditName: "Pt. Ramesh Shastri",
      panditVerificationStatus: "PENDING",
      panditNote: "",
    };
    await assertSucceeds(
      aliceDb.collection("users").doc(ALICE_UID).collection("panditBookings").doc(BOOKING_ID).set(bookingPayload)
    );
    await assertSucceeds(
      aliceDb.collection("panditBookingRequests").doc(BOOKING_ID).set({
        bookingId: BOOKING_ID,
        customerId: ALICE_UID,
        panditId: LIVE_PANDIT_ID,
        panditUserId: PANDIT_UID,
        panditName: "Pt. Ramesh Shastri",
        customerName: "Aarav Sharma",
        mobile: "9876543210",
        pujaType: "Griha Pravesh Puja",
        samagriOption: "PANDIT_PLUS_SAMAGRI",
        samagriDetails: "Complete Puja Samagri Kit",
        preferredDate: "15 Dec 2026",
        preferredTime: "09:00 AM",
        city: "Varanasi",
        address: "B-14 Lanka Road, Varanasi",
        totalAmount: 5199,
        status: "UPCOMING",
        panditVerificationStatus: "PENDING",
      })
    );

    // Client pushes instant live notification to assigned Pandit Ji (using $(database) lookup!)
    await assertSucceeds(
      aliceDb.collection("users").doc(PANDIT_UID).collection("notifications").doc("pnd_req_live_1").set({
        ...validNotification(),
        title: "New Puja Request: Griha Pravesh",
        category: "Pandit Booking",
        bookingId: BOOKING_ID,
      })
    );
    // Unrelated user Bob cannot spoof notifications to Pandit Ji
    await assertFails(
      bobDb.collection("users").doc(PANDIT_UID).collection("notifications").doc("spoof_1").set({
        ...validNotification(),
        bookingId: BOOKING_ID,
      })
    );

    // Assigned Pandit Ji confirms booking live & pushes confirmation notification back to Client
    await assertSucceeds(
      panditDb.collection("panditBookingRequests").doc(BOOKING_ID).update({
        panditVerificationStatus: "CONFIRMED",
        status: "CONFIRMED",
        samagriVerified: true,
        panditNote: "Shubh Muhurat confirmed!",
        updatedAt: pastTimestamp(100),
      })
    );
    await assertSucceeds(
      panditDb.collection("users").doc(ALICE_UID).collection("panditBookings").doc(BOOKING_ID).update({
        status: "CONFIRMED",
        panditVerificationStatus: "CONFIRMED",
        panditNote: "Shubh Muhurat confirmed!",
        updatedAt: pastTimestamp(100),
      })
    );
    await assertSucceeds(
      panditDb.collection("users").doc(ALICE_UID).collection("notifications").doc("pnd_conf_live_1").set({
        ...validNotification(),
        title: "Booking Confirmed by Pt. Ramesh Shastri!",
        category: "Pandit Booking",
        bookingId: BOOKING_ID,
      })
    );
  });

  test("Exact Android Mobile Pandit Ji Registration Payload -> Live Admin Panel Sync & Approval", async () => {
    const MOBILE_PANDIT_UID = "mobile_pandit_uid_901";
    const LIVE_PANDIT_ID = `pandit_${MOBILE_PANDIT_UID}`;
    const now = pastTimestamp(1000);

    const mobilePanditDb = testEnv
      .authenticatedContext(MOBILE_PANDIT_UID, { email: "pt.mohan@example.com", email_verified: false })
      .firestore();
    const ownerDb = testEnv
      .authenticatedContext("verified_owner_uid", { email: "bajaokirtan@gmail.com", email_verified: true })
      .firestore();
    const anonDb = testEnv.unauthenticatedContext().firestore();

    // 1. Exact ensureUserProfileExists payload written during mobile email sign-up
    await assertSucceeds(
      mobilePanditDb.collection("users").doc(MOBILE_PANDIT_UID).set({
        userId: MOBILE_PANDIT_UID,
        fullName: "Mohan Tiwari",
        mobile: "9811223344",
        email: "pt.mohan@example.com",
        avatarIndex: 0,
        wishlistIds: [],
        recentSearches: [],
        createdAt: now,
        updatedAt: now,
      })
    );

    // 2. Exact submitPanditApplication payload written from Android mobile app
    const mobileAppPayload = {
      userId: MOBILE_PANDIT_UID,
      firstName: "Mohan",
      lastName: "Tiwari",
      fullName: "Mohan Tiwari",
      dateOfBirth: "12/05/1988",
      dobDay: "12",
      dobMonth: "05",
      dobYear: "1988",
      gender: "Male",
      mobile: "9811223344",
      whatsappNumber: "9811223344",
      email: "pt.mohan@example.com",
      qualification: "Shastri in Karmakand",
      experienceYears: 11,
      skills: ["Griha Pravesh", "Satyanarayan Katha", "Vastu Shanti"],
      languages: ["Hindi", "Sanskrit"],
      currentLocation: "Varanasi, Uttar Pradesh",
      city: "Varanasi",
      state: "Uttar Pradesh",
      address: "Dashashwamedh Road, Varanasi",
      availableFromTime: "06:00 AM",
      availableToTime: "09:00 PM",
      availabilityTimeFrame: "06:00 AM to 09:00 PM",
      bio: "Traditional Vedic Pandit with 11 years experience.",
      profileImageUrl: "",
      startingPrice: 2100,
      bankAccountHolderName: "Mohan Tiwari",
      bankName: "State Bank of India",
      bankAccountNumber: "334455667788",
      bankIfscCode: "SBIN0004321",
      upiId: "mohan.pandit@sbi",
      bankVerified: false,
      nameMatched: false,
      accountVerified: false,
      ifscVerified: false,
      upiVerified: false,
      verificationStatus: "PENDING",
      isLiveOnline: false,
      livePanditId: LIVE_PANDIT_ID,
      adminNotes: "",
      sourcePlatform: "ANDROID_MOBILE",
      createdAt: now,
      updatedAt: now,
    };
    await assertSucceeds(
      mobilePanditDb.collection("panditApplications").doc(MOBILE_PANDIT_UID).set(mobileAppPayload, { merge: true })
    );

    // 3. Exact unifiedPanditDoc written from Android mobile app (locked PENDING, zero bank fields)
    const unifiedPanditDoc = {
      panditUserId: MOBILE_PANDIT_UID,
      name: "Pt. Mohan Tiwari",
      firstName: "Mohan",
      lastName: "Tiwari",
      title: "Shastri in Karmakand",
      qualification: "Shastri in Karmakand",
      qualifications: ["Shastri in Karmakand"],
      gender: "Male",
      experienceYears: 11,
      city: "Varanasi",
      state: "Uttar Pradesh",
      currentLocation: "Varanasi, Uttar Pradesh",
      availableFromTime: "06:00 AM",
      availableToTime: "09:00 PM",
      availableTimeFrame: "06:00 AM to 09:00 PM",
      availabilityText: "Pending Admin Verification",
      availabilityStatus: "PENDING_VERIFICATION",
      languages: ["Hindi", "Sanskrit"],
      specializations: ["Griha Pravesh", "Satyanarayan Katha", "Vastu Shanti"],
      biography: "Traditional Vedic Pandit with 11 years experience.",
      imageUrl: "",
      serviceLocations: ["Varanasi", "Uttar Pradesh", "Online Video Puja"],
      availableDates: ["Tomorrow", "This Weekend", "Next Week"],
      startingPrice: 2100,
      rating: 4.9,
      reviewCount: 0,
      active: false,
      isLiveOnline: false,
      isVerified: false,
      verificationStatus: "PENDING",
      sourcePlatform: "ANDROID_MOBILE",
      createdAt: now,
      updatedAt: now,
    };
    await assertSucceeds(
      mobilePanditDb.collection("pandits").doc(LIVE_PANDIT_ID).set(unifiedPanditDoc, { merge: true })
    );

    // 4. Exact Hindi Registration Complete notification written to Pandit's inbox
    await assertSucceeds(
      mobilePanditDb
        .collection("users")
        .doc(MOBILE_PANDIT_UID)
        .collection("notifications")
        .doc(`pandit_reg_${MOBILE_PANDIT_UID}_1733200000000`)
        .set({
          title: "Pandit Ji Registration Complete!",
          message:
            "Namaste Pt. Mohan Tiwari! आपका रजिस्ट्रेशन सफलतापूर्वक पूर्ण हो गया है। आपका सेपरेट अकाउंट बन गया है और बैकएंड एडमिन वेरिफिकेशन के लिए भेज दिया गया है। एडमिन अप्रूवल व वेरिफिकेशन के बाद आपकी प्रोफाइल लाइव होगी।",
          category: "Pandit Portal",
          readFlag: false,
          createdAt: now,
          updatedAt: now,
        })
    );

    // 5. Resubmitting while still PENDING (merge update) succeeds on both collections
    await assertSucceeds(
      mobilePanditDb
        .collection("panditApplications")
        .doc(MOBILE_PANDIT_UID)
        .set({ ...mobileAppPayload, experienceYears: 12, updatedAt: pastTimestamp(500) }, { merge: true })
    );
    await assertSucceeds(
      mobilePanditDb
        .collection("pandits")
        .doc(LIVE_PANDIT_ID)
        .set({ ...unifiedPanditDoc, experienceYears: 12, updatedAt: pastTimestamp(500) }, { merge: true })
    );

    // 6. Verify Admin Panel (bajaokirtan@gmail.com) reads BOTH collections live and approves Pandit LIVE
    const adminAppsSnap = await assertSucceeds(ownerDb.collection("panditApplications").get());
    const adminPanditsSnap = await assertSucceeds(ownerDb.collection("pandits").get());
    if (!adminAppsSnap.docs.some((d) => d.id === MOBILE_PANDIT_UID)) {
      throw new Error("Admin Panel failed to see mobile Pandit registration in /panditApplications");
    }
    if (!adminPanditsSnap.docs.some((d) => d.id === LIVE_PANDIT_ID)) {
      throw new Error("Admin Panel failed to see unified Pandit profile in /pandits");
    }

    // Public users cannot list private /panditApplications
    await assertFails(anonDb.collection("panditApplications").get());

    // Admin verifies Bank/IFSC/Name & approves LIVE
    await assertSucceeds(
      ownerDb.collection("panditApplications").doc(MOBILE_PANDIT_UID).update({
        bankVerified: true,
        nameMatched: true,
        accountVerified: true,
        ifscVerified: true,
        verificationStatus: "APPROVED",
        isLiveOnline: true,
        livePanditId: LIVE_PANDIT_ID,
        updatedAt: pastTimestamp(200),
      })
    );
    await assertSucceeds(
      ownerDb.collection("pandits").doc(LIVE_PANDIT_ID).update({
        active: true,
        isVerified: true,
        isLiveOnline: true,
        verificationStatus: "APPROVED",
        availabilityText: "LIVE Now • 06:00 AM to 09:00 PM",
        updatedAt: pastTimestamp(200),
      })
    );

    // 7. Approved Pandit Ji live-toggles Accept Chats/Calls/Video Calls & Discounts from "The Spiritual Shop, Pandit Ji" app
    await assertSucceeds(
      mobilePanditDb.collection("panditApplications").doc(MOBILE_PANDIT_UID).update({
        acceptChats: true,
        acceptCalls: true,
        acceptVideoCalls: true,
        chatRate: 25,
        callRate: 15,
        videoCallRate: 20,
        chatDiscountPercent: 10,
        callDiscountPercent: 15,
        updatedAt: pastTimestamp(100),
      })
    );
    await assertSucceeds(
      mobilePanditDb.collection("pandits").doc(LIVE_PANDIT_ID).update({
        acceptChats: true,
        acceptCalls: true,
        acceptVideoCalls: true,
        chatRate: 25,
        callRate: 15,
        videoCallRate: 20,
        chatDiscountPercent: 10,
        callDiscountPercent: 15,
        updatedAt: pastTimestamp(100),
      })
    );
  });
});




