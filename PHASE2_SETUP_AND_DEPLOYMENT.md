# The Spiritual Shop — Phase 2 Backend, Admin Control Center & Live App Sync

## 1. Architecture Summary
- **Brand**: `The Spiritual Shop` (`पूजन सामग्री, Spiritual Gifts & Expert Consultancy`)
- **Android Application**: Native Kotlin + Jetpack Compose (`com.thespiritualshop.app`, Phase 1 preserved 100% and upgraded with real-time Firebase sync for catalog, pricing, images, banners, categories, feature toggles, coupons, and service availability).
- **Firebase Project**: `the-spiritual-shop-6a89e`
- **Owner Account**: `bajaokirtan@gmail.com`

## 2. Deployed / Workspace Components

| Component | Path | Purpose |
| :--- | :--- | :--- |
| Firestore Rules | `firestore.rules` | Zero-trust default-deny rules supporting custom admin claim (`admin == true`), `/admins/{uid}`, `/adminUsers/{uid}`, and verified owner email (`bajaokirtan@gmail.com`), plus all Phase 2 collections. |
| Storage Rules | `storage.rules` | Public read for storefront catalog assets, admin-only image uploads (`<10 MB`), user-isolated `/users/{uid}` uploads (`<5 MB`). |
| Composite Indexes | `firestore.indexes.json` | Collection-group indexes for orders/bookings plus catalog, reviews, auditLogs, and inventoryMovements. |
| Firebase Config | `firebase.json` | Connects Firestore rules/indexes, Storage rules, Cloud Functions v2 (`functions/`), Hosting (`admin-panel/`), and Emulators. |
| Cloud Functions v2 | `functions/` | 18+ callable & trigger functions: atomic stock deduction (`createCustomerOrder`), coupon/checkout validation (`validateCoupon`, `validateCheckout`), stock ledger (`reserveInventory`, `releaseInventory`, `adjustInventory`), bookings (`createPanditBooking`, `createPujaBooking`, `createConsultancyBooking`, `updateBookingStatus`), status/notifications (`updateOrderStatus`, `sendOrderNotification`, `sendBookingNotification`, `sendAdminBroadcast`), catalog controls (`updateProductStatus`, `updateServiceAvailability`), audit logging (`createAuditLog`), and owner admin claim bootstrap (`grantOwnerAdminClaim`). |
| Web Admin Panel | `admin-panel/index.html` | Direct-entry Single-Seller Control Center with passwordless Owner Verification (1-Click Google Sign-In or Firebase Phone OTP — no email/password login wall), live `onSnapshot` sync, Products, Inventory, Categories, Banners, Homepage CMS, Coupons, Reviews Moderation, Pandit/Puja/Consultancy, Orders & COD, Customers, App Feature Controls (17 live ON/OFF switches), Broadcasts, Audit Logs, and Security Rules. |
| Android Live Sync | `app/src/main/java/com/example/` | Real-time Firestore listeners (`observeCatalogProducts`, `observeBanners`, `observeCategories`, `observePandits`, `observePujaServices`, `observeConsultancyServices`, `observeStoreSettings`, `observeFeatureToggles`, `observeActiveCoupons`) plus built-in Owner Seller Admin Panel inside Account. |

## 3. Firebase Deployment Steps

```bash
# 1. Install Cloud Functions dependencies
cd functions && npm install && cd ..

# 2. Authenticate Firebase CLI and select project
firebase login
firebase use the-spiritual-shop-6a89e

# 3. Deploy Rules, Indexes, Cloud Functions, and Admin Hosting
firebase deploy --only firestore:rules,firestore:indexes,storage,functions,hosting
```

After deploying Hosting, open your hosted Admin Control Center URL (`https://the-spiritual-shop-6a89e.web.app`) — `/__/firebase/init.json` auto-loads your project config automatically with zero manual setup. Sign in once with **1-Click Google Owner Verify** (`bajaokirtan@gmail.com`) or **Phone OTP** to keep live Firebase sync active across browser reloads.

## 4. Security Verification
- Run Firestore rules tests against the local emulator:
  ```bash
  firebase emulators:exec --only firestore "node --test firestore.test.js"
  ```
- Every security-critical mutation (order placement stock decrement, order/booking status updates, broadcasts, feature toggles, and catalog changes) is protected by server-side rules and Cloud Functions validation.
