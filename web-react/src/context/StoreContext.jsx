import React, { createContext, useContext, useEffect, useMemo, useRef, useState, useCallback } from "react";
import DEFAULTS from "../data/defaults";
import {
  auth,
  db,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  sendPasswordResetEmail,
  signOut,
  updateProfile,
  collection,
  doc,
  setDoc,
  deleteDoc,
  query,
  where,
  onSnapshot,
  serverTimestamp,
} from "../lib/firebase";
import { expectedDeliveryString, sanitizeAudioUrl, sanitizeImageUrl, todayIsoDate } from "../lib/helpers";

const StoreContext = createContext(null);

const DEFAULT_TOGGLES = {
  pujaSamagriEnabled: true,
  spiritualProductsEnabled: true,
  spiritualGiftsEnabled: true,
  partyDecorationEnabled: true,
  partyDisposablesEnabled: true,
  panditBookingEnabled: true,
  pujaBookingEnabled: true,
  consultancyEnabled: true,
  searchEnabled: true,
  wishlistEnabled: true,
  cartEnabled: true,
};

function loadJson(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function saveJson(key, val) {
  try {
    localStorage.setItem(key, JSON.stringify(val));
  } catch {}
}

function mergeCatalog(liveList, defaultList, seeded) {
  if (!liveList || !liveList.length) return [...defaultList];
  if (seeded) return [...liveList];
  const liveMap = new Map(liveList.map((i) => [i.id, i]));
  const defIds = new Set(defaultList.map((d) => d.id));
  const added = liveList.filter((i) => !defIds.has(i.id));
  const overlaid = defaultList.map((def) => liveMap.get(def.id) || def);
  return [...added, ...overlaid];
}

function normalizeMantraDoc(d) {
  const data = d.data() || {};
  const fallback = DEFAULTS.mantras.find((m) => m.id === d.id);
  const audioUrl = sanitizeAudioUrl(
    data.audioUrl || data.mp3Url || data.mpegUrl || data.audio || data.bhajanUrl || data.audioFile || data.mp3 || ""
  );
  const recommendedCount = Math.max(1, Math.min(1008, Number(data.recommendedCount ?? fallback?.recommendedCount ?? 108)));
  const loopEnabled = Boolean(data.loopEnabled ?? data.allowLoop ?? fallback?.loopEnabled ?? false);
  const rawLoopCount = data.loopCount ?? data.repeatCount;
  const loopCount =
    rawLoopCount !== undefined && rawLoopCount !== null
      ? Math.max(0, Math.min(1008, Math.round(Number(rawLoopCount))))
      : loopEnabled
      ? recommendedCount
      : 1;
  return {
    id: d.id,
    title: String(data.title || fallback?.title || "Sacred Mantra").trim(),
    deity: String(data.deity || fallback?.deity || "Vedic Devotion").trim(),
    category: String(data.category || fallback?.category || "Daily Chants").trim(),
    sanskritText: String(data.sanskritText || fallback?.sanskritText || "").trim(),
    transliteration: String(data.transliteration || fallback?.transliteration || "").trim(),
    meaning: String(data.meaning || fallback?.meaning || "").trim(),
    benefits: String(data.benefits || fallback?.benefits || "").trim(),
    bestTime: String(data.bestTime || fallback?.bestTime || "Morning & Evening").trim(),
    recommendedCount,
    loopEnabled,
    loopCount,
    showText: data.showText !== undefined ? Boolean(data.showText) : fallback?.showText !== false,
    imageUrl: sanitizeImageUrl(data.imageUrl || (Array.isArray(data.imageUrls) ? data.imageUrls[0] : "") || ""),
    audioUrl,
    audioDuration: String(data.audioDuration || "").trim(),
    sortOrder: Number(data.sortOrder ?? fallback?.sortOrder ?? 99),
    featured: data.featured !== undefined ? Boolean(data.featured) : Boolean(fallback?.featured),
    active: data.active !== false,
  };
}

export function StoreProvider({ children }) {
  const [liveConnected, setLiveConnected] = useState(false);
  const [user, setUser] = useState(null);
  const [storeSettings, setStoreSettings] = useState({ ...DEFAULTS.storeSettings });
  const [featureToggles, setFeatureToggles] = useState({ ...DEFAULT_TOGGLES });
  const [coupons, setCoupons] = useState([]);

  const [rawLive, setRawLive] = useState({
    products: [],
    banners: [],
    categories: [],
    pandits: [],
    pujaServices: [],
    consultancyServices: [],
    mantras: [],
  });

  // User-specific live streams
  const [orders, setOrders] = useState([]);
  const [panditBookings, setPanditBookings] = useState([]);
  const [pujaBookings, setPujaBookings] = useState([]);
  const [consultancyBookings, setConsultancyBookings] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [myPanditApp, setMyPanditApp] = useState(null);
  const [panditIncomingBookings, setPanditIncomingBookings] = useState([]);

  // Cart & Wishlist persisted in localStorage + mirrored when signed in
  const [cart, setCart] = useState(() => loadJson("tss_react_cart_v1", []));
  const [wishlistIds, setWishlistIds] = useState(() => loadJson("tss_react_wish_v1", []));
  const [appliedCoupon, setAppliedCoupon] = useState(null);
  const [toasts, setToasts] = useState([]);
  const toastSeq = useRef(1);

  const showToast = useCallback((message, type = "info") => {
    const id = toastSeq.current++;
    setToasts((prev) => [...prev.slice(-3), { id, message, type }]);
    setTimeout(() => {
      setToasts((prev) => prev.filter((t) => t.id !== id));
    }, 3400);
  }, []);

  useEffect(() => saveJson("tss_react_cart_v1", cart), [cart]);
  useEffect(() => saveJson("tss_react_wish_v1", wishlistIds), [wishlistIds]);

  // Live Firestore public catalog listeners (instant sync with Android App & Admin Panel)
  useEffect(() => {
    const unsubs = [];
    const safeErr = (err) => console.warn("Firestore catalog sync:", err?.code || err?.message);

    const watch = (colName, transform) => {
      try {
        const unsub = onSnapshot(
          collection(db, colName),
          (snap) => {
            setLiveConnected(true);
            const docs = snap.docs.map((d) => (transform ? transform(d) : { id: d.id, ...d.data() }));
            setRawLive((prev) => ({ ...prev, [colName]: docs }));
          },
          safeErr
        );
        unsubs.push(unsub);
      } catch (e) {
        safeErr(e);
      }
    };

    watch("products");
    watch("banners");
    watch("categories");
    watch("pandits");
    watch("pujaServices");
    watch("consultancyServices");
    watch("mantras", normalizeMantraDoc);

    unsubs.push(
      onSnapshot(
        doc(db, "appConfig", "storeSettings"),
        (snap) => {
          setLiveConnected(true);
          if (snap.exists()) setStoreSettings({ ...DEFAULTS.storeSettings, ...snap.data() });
        },
        safeErr
      )
    );

    unsubs.push(
      onSnapshot(
        doc(db, "featureFlags", "global"),
        (snap) => {
          if (snap.exists()) setFeatureToggles((prev) => ({ ...prev, ...snap.data() }));
        },
        safeErr
      )
    );

    unsubs.push(
      onSnapshot(
        collection(db, "coupons"),
        (snap) => {
          setCoupons(snap.docs.map((d) => ({ id: d.id, ...d.data() })).filter((c) => c.active !== false));
        },
        safeErr
      )
    );

    return () => unsubs.forEach((u) => { try { u(); } catch {} });
  }, []);

  // Auth & user-scoped real-time listeners
  useEffect(() => {
    let userUnsubs = [];
    const clearUser = () => {
      userUnsubs.forEach((u) => { try { u(); } catch {} });
      userUnsubs = [];
      setOrders([]);
      setPanditBookings([]);
      setPujaBookings([]);
      setConsultancyBookings([]);
      setNotifications([]);
      setMyPanditApp(null);
      setPanditIncomingBookings([]);
    };

    const unsubAuth = onAuthStateChanged(auth, (fbUser) => {
      setUser(fbUser || null);
      clearUser();
      if (!fbUser) return;

      const uid = fbUser.uid;
      const safeErr = (err) => console.warn("User sync:", err?.code || err?.message);
      const bindSub = (subcol, setter) => {
        userUnsubs.push(
          onSnapshot(
            collection(db, "users", uid, subcol),
            (snap) => {
              const list = snap.docs
                .map((d) => ({ id: d.id, ...d.data() }))
                .sort((a, b) => {
                  const ta = a.createdAt?.seconds || Date.parse(a.createdAt || 0) / 1000 || 0;
                  const tb = b.createdAt?.seconds || Date.parse(b.createdAt || 0) / 1000 || 0;
                  return tb - ta;
                });
              setter(list);
            },
            safeErr
          )
        );
      };

      bindSub("orders", setOrders);
      bindSub("panditBookings", setPanditBookings);
      bindSub("pujaBookings", setPujaBookings);
      bindSub("consultancyBookings", setConsultancyBookings);
      bindSub("notifications", setNotifications);

      userUnsubs.push(
        onSnapshot(
          doc(db, "panditApplications", uid),
          (snap) => setMyPanditApp(snap.exists() ? { id: snap.id, ...snap.data() } : null),
          safeErr
        )
      );

      userUnsubs.push(
        onSnapshot(
          query(collection(db, "panditBookingRequests"), where("panditUserId", "==", uid)),
          (snap) => {
            const list = snap.docs
              .map((d) => ({ id: d.id, ...d.data() }))
              .sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
            setPanditIncomingBookings(list);
          },
          safeErr
        )
      );
    });

    return () => {
      clearUser();
      unsubAuth();
    };
  }, []);

  // Merged live + bundled catalog matching Android AppViewModel.recomputeCatalogState() & web-app/app.js
  const catalog = useMemo(() => {
    const seeded = Boolean(storeSettings.catalogSeeded);

    const defProdMap = new Map(DEFAULTS.products.map((p) => [p.id, p]));
    const normLiveProds = (rawLive.products || []).map((live) => {
      const def = defProdMap.get(live.id);
      const hasLiveImg = Array.isArray(live.imageUrls) && live.imageUrls.some((u) => sanitizeImageUrl(u));
      const closing = live.closingStock !== undefined && live.closingStock !== null ? Number(live.closingStock) : 50;
      const inStock = live.inStock !== false && closing > 0;
      return {
        ...(def || {}),
        ...live,
        inStock,
        imageUrls: hasLiveImg ? live.imageUrls : def?.imageUrls || live.imageUrls || [],
      };
    });
    let products = mergeCatalog(normLiveProds, DEFAULTS.products, seeded);
    if (seeded && normLiveProds.length) {
      const ids = new Set(products.map((p) => p.id));
      const newlyBundled = DEFAULTS.products.filter(
        (p) => (p.id.startsWith("prod_up_") || p.id.startsWith("prod_party_") || p.id.startsWith("prod_disp_")) && !ids.has(p.id)
      );
      products = [...newlyBundled, ...products];
    }
    products = products.filter((p) => p.active !== false);

    const defBanMap = new Map(DEFAULTS.banners.map((b) => [b.id, b]));
    const normLiveBans = (rawLive.banners || []).map((live) => {
      const def = defBanMap.get(live.id);
      const hasImg = Boolean(sanitizeImageUrl(live.imageUrl || ""));
      return {
        ...(def || {}),
        ...live,
        targetAction: live.targetAction || live.targetCategory || def?.targetAction || "PUJA_SAMAGRI",
        imageUrl: hasImg ? live.imageUrl : def?.imageUrl || "",
      };
    });
    let banners = mergeCatalog(normLiveBans, DEFAULTS.banners, seeded);
    if (seeded && normLiveBans.length) {
      const ids = new Set(banners.map((b) => b.id));
      banners = [
        ...banners,
        ...DEFAULTS.banners.filter((b) => (b.id === "banner_6" || b.id === "banner_7") && !ids.has(b.id)),
      ];
    }
    banners = banners.filter((b) => b.active !== false).sort((a, b) => (a.sortOrder || 99) - (b.sortOrder || 99));

    const defCatMap = new Map(DEFAULTS.categories.map((c) => [c.id, c]));
    const normLiveCats = (rawLive.categories || []).map((live) => {
      const def = defCatMap.get(live.id);
      const hasImg = Boolean(sanitizeImageUrl(live.imageUrl || ""));
      return {
        ...(def || {}),
        ...live,
        subtitle: live.subtitle || live.shortDesc || def?.subtitle || "",
        imageUrl: hasImg ? live.imageUrl : def?.imageUrl || "",
      };
    });
    let categories = mergeCatalog(normLiveCats, DEFAULTS.categories, seeded);
    if (seeded && normLiveCats.length) {
      const ids = new Set(categories.map((c) => c.id));
      categories = [
        ...categories,
        ...DEFAULTS.categories.filter((c) => (c.id === "PARTY_DECORATION" || c.id === "PARTY_DISPOSABLES") && !ids.has(c.id)),
      ];
    }
    categories = categories.filter((c) => c.active !== false).sort((a, b) => (a.sortOrder || 99) - (b.sortOrder || 99));

    const pandits = mergeCatalog(rawLive.pandits, DEFAULTS.pandits, seeded).filter(
      (p) => p.active !== false && (!p.verificationStatus || p.verificationStatus === "APPROVED")
    );
    const pujaServices = mergeCatalog(rawLive.pujaServices, DEFAULTS.pujaServices, seeded).filter((s) => s.active !== false);
    const consultancyServices = mergeCatalog(rawLive.consultancyServices, DEFAULTS.consultancyServices, seeded).filter(
      (c) => c.active !== false
    );
    const mantras = mergeCatalog(rawLive.mantras, DEFAULTS.mantras, seeded)
      .filter((m) => m.active !== false)
      .sort((a, b) => {
        if (Boolean(a.featured) !== Boolean(b.featured)) return a.featured ? -1 : 1;
        return (a.sortOrder || 99) - (b.sortOrder || 99);
      });

    return { products, banners, categories, pandits, pujaServices, consultancyServices, mantras };
  }, [rawLive, storeSettings.catalogSeeded]);

  // Cart actions
  const cartDetailed = useMemo(
    () =>
      cart
        .map((entry) => {
          const product = catalog.products.find((p) => p.id === entry.productId);
          return product ? { product, quantity: entry.quantity } : null;
        })
        .filter(Boolean),
    [cart, catalog.products]
  );

  const totalCartCount = useMemo(() => cart.reduce((s, i) => s + (i.quantity || 0), 0), [cart]);

  const addToCart = useCallback(
    (product, qty = 1) => {
      if (!product || product.inStock === false) {
        showToast("This item is currently out of stock.", "error");
        return;
      }
      setCart((prev) => {
        const idx = prev.findIndex((i) => i.productId === product.id);
        if (idx >= 0) {
          const copy = [...prev];
          copy[idx] = { ...copy[idx], quantity: Math.min(10, copy[idx].quantity + qty) };
          return copy;
        }
        return [...prev, { productId: product.id, quantity: Math.min(10, qty) }];
      });
      showToast(`Added "${product.name}" to cart`, "success");
    },
    [showToast]
  );

  const updateCartQty = useCallback((productId, delta) => {
    setCart((prev) =>
      prev
        .map((i) => (i.productId === productId ? { ...i, quantity: i.quantity + delta } : i))
        .filter((i) => i.quantity > 0)
    );
  }, []);

  const removeFromCart = useCallback((productId) => {
    setCart((prev) => prev.filter((i) => i.productId !== productId));
  }, []);

  const toggleWishlist = useCallback(
    (productId) => {
      setWishlistIds((prev) => {
        if (prev.includes(productId)) {
          showToast("Removed from wishlist");
          return prev.filter((id) => id !== productId);
        }
        showToast("Saved to wishlist", "success");
        return [...prev, productId];
      });
    },
    [showToast]
  );

  // Auth helpers
  const signIn = async (email, password) => {
    await signInWithEmailAndPassword(auth, email.trim(), password);
    showToast("Signed in successfully!", "success");
  };

  const signUp = async (fullName, mobile, email, password) => {
    const cred = await createUserWithEmailAndPassword(auth, email.trim(), password);
    const cleanName = fullName.trim() || email.split("@")[0];
    await updateProfile(cred.user, { displayName: cleanName });
    await setDoc(
      doc(db, "users", cred.user.uid),
      {
        userId: cred.user.uid,
        fullName: cleanName,
        email: email.trim(),
        mobile: mobile.trim(),
        avatarIndex: 0,
        wishlistIds,
        recentSearches: [],
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      },
      { merge: true }
    );
    showToast(`Welcome, ${cleanName}!`, "success");
  };

  const resetPassword = async (email) => {
    await sendPasswordResetEmail(auth, email.trim());
    showToast("Password reset email sent!", "success");
  };

  const logout = async () => {
    await signOut(auth);
    showToast("Signed out successfully");
  };

  // Firestore-rules-compliant Order Placement
  const placeOrder = async ({ customerName, mobile, address, pinCode, paymentMethod }) => {
    if (!user) throw new Error("Please sign in to place your order.");
    const cleanMobile = mobile.replace(/[^0-9]/g, "").slice(-15);
    const cleanPin = pinCode.replace(/[^0-9]/g, "").slice(0, 6);
    if (cleanMobile.length < 10) throw new Error("Please enter a valid 10-digit mobile number.");
    if (!customerName.trim() || address.trim().length < 5) {
      throw new Error("Please enter recipient name and complete address.");
    }

    const subtotal = cartDetailed.reduce((s, i) => s + i.product.price * i.quantity, 0);
    const freeAt = Number(storeSettings.freeDeliveryThreshold || 999);
    const deliveryCharge = subtotal === 0 || subtotal >= freeAt ? 0 : Number(storeSettings.deliveryCharge || 79);
    let discount = 0;
    if (appliedCoupon && subtotal >= Number(appliedCoupon.minOrderValue ?? appliedCoupon.minOrder ?? 0)) {
      const cType = String(appliedCoupon.discountType || appliedCoupon.type || "FIXED").toUpperCase();
      const val = Number(appliedCoupon.discountValue ?? appliedCoupon.value ?? 0);
      discount = cType.includes("PERCENT")
        ? Math.min(Number(appliedCoupon.maxDiscount || 99999), Math.round((subtotal * val) / 100))
        : val;
    }
    const totalAmount = Math.max(0, subtotal + deliveryCharge - discount);
    const orderId = `TSS-ORD-${Date.now().toString().slice(-6)}`;

    await setDoc(doc(db, "users", user.uid, "orders", orderId), {
      orderDate: todayIsoDate(),
      expectedDeliveryDate: expectedDeliveryString(),
      items: cartDetailed.map((i) => ({
        productId: i.product.id,
        name: i.product.name,
        price: Number(i.product.price),
        quantity: Number(i.quantity),
      })),
      addressSummary: `${address.trim()}${cleanPin ? ` - ${cleanPin}` : ""}`,
      addressName: customerName.trim(),
      addressMobile: cleanMobile,
      addressEmail: user.email || "",
      addressPinCode: cleanPin,
      couponCode: appliedCoupon?.code || "",
      subtotal,
      discount,
      deliveryCharge,
      totalAmount,
      paymentMethod: paymentMethod || "COD",
      currentStep: "PLACED",
      status: "ACTIVE",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });

    setCart([]);
    setAppliedCoupon(null);
    showToast(`Order ${orderId} placed! Live tracking synced.`, "success");
    return orderId;
  };

  // Bookings (Pandit Ji / Puja & Katha / Expert Consultancy)
  const submitBooking = async (kind, item, form) => {
    if (!user) throw new Error("Please sign in to confirm your booking.");
    const cleanPhone = String(form.mobile || "").replace(/[^0-9]/g, "").slice(-15);
    if (!form.name?.trim() || cleanPhone.length < 10) {
      throw new Error("Please enter your name and valid 10-digit mobile number.");
    }
    const pinRaw = String(form.pinCode || "").replace(/[^0-9]/g, "").slice(0, 6);
    const pinCode = /^[0-9]{6}$/.test(pinRaw) ? pinRaw : "110001";
    const prefix = kind === "pandit" ? "TSS-PND" : kind === "puja" ? "TSS-PUJ" : "TSS-CON";
    const bookingId = `${prefix}-${Date.now().toString().slice(-6)}`;
    const baseFee = Number(kind === "consultancy" ? item.fee || 999 : item.startingPrice || 2500);
    const samagriCharges =
      kind === "pandit"
        ? form.samagriOption === "PANDIT_PLUS_SAMAGRI"
          ? 1100
          : form.samagriOption === "COMPLETE_ARRANGEMENT"
          ? 2500
          : 0
        : 0;
    const totalAmount = baseFee + samagriCharges;

    if (kind === "pandit") {
      const payload = {
        panditId: item.id,
        panditUserId: item.panditUserId || "",
        panditName: item.name,
        customerName: form.name.trim(),
        mobile: cleanPhone,
        email: user.email || "devotee@spiritualshop.app",
        pujaType: form.pujaType?.trim() || "Vedic Puja",
        preferredDate: form.preferredDate || todayIsoDate(),
        preferredTime: String(form.preferredTime || "08:30 AM – 11:00 AM").slice(0, 40),
        city: form.city?.trim() || item.city || "India",
        state: form.state?.trim() || item.state || "India",
        pinCode,
        address: form.address?.trim() || "Home Address",
        participants: "Family",
        languagePreference: (item.languages || ["Hindi"])[0] || "Hindi",
        specialRequirements: form.notes?.trim() || "",
        locationPreference: "HOME",
        samagriOption: form.samagriOption || "PANDIT_ONLY",
        samagriDetails: form.samagriDetails?.trim() || "Standard arrangement",
        panditVerificationStatus: "PENDING",
        panditNote: "",
        panditCharges: baseFee,
        samagriCharges,
        serviceCharges: 0,
        totalAmount,
        bookingDate: todayIsoDate(),
        status: "UPCOMING",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      };
      await setDoc(doc(db, "users", user.uid, "panditBookings", bookingId), payload);
      await setDoc(doc(db, "panditBookingRequests", bookingId), {
        bookingId,
        customerId: user.uid,
        panditId: item.id,
        panditUserId: item.panditUserId || "",
        panditName: item.name,
        customerName: payload.customerName,
        mobile: payload.mobile,
        pujaType: payload.pujaType,
        samagriOption: payload.samagriOption,
        samagriDetails: payload.samagriDetails,
        preferredDate: payload.preferredDate,
        preferredTime: payload.preferredTime,
        city: payload.city,
        address: payload.address,
        totalAmount,
        status: "UPCOMING",
        panditVerificationStatus: "PENDING",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    } else if (kind === "puja") {
      await setDoc(doc(db, "users", user.uid, "pujaBookings", bookingId), {
        serviceId: item.id,
        serviceName: item.name,
        customerName: form.name.trim(),
        mobile: cleanPhone,
        email: user.email || "devotee@spiritualshop.app",
        preferredDate: form.preferredDate || todayIsoDate(),
        preferredTime: String(form.preferredTime || "08:30 AM – 11:00 AM").slice(0, 40),
        city: form.city?.trim() || "India",
        state: form.state?.trim() || "India",
        pinCode,
        address: form.address?.trim() || "Home Address",
        participants: "Family",
        specialInstructions: form.notes?.trim() || "",
        samagriOption: form.samagriOption || "PANDIT_PLUS_SAMAGRI",
        totalEstimatedAmount: baseFee,
        bookingDate: todayIsoDate(),
        status: "UPCOMING",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    } else {
      await setDoc(doc(db, "users", user.uid, "consultancyBookings", bookingId), {
        serviceId: item.id,
        serviceName: item.name,
        expertName: item.expertName || "Senior Acharya",
        fullName: form.name.trim(),
        mobile: cleanPhone,
        email: user.email || "devotee@spiritualshop.app",
        dateOfBirth: form.dateOfBirth || "",
        birthTime: form.birthTime || "",
        birthPlace: form.birthPlace || "",
        consultationMode: form.mode || "PHONE",
        preferredDate: form.preferredDate || todayIsoDate(),
        preferredTime: String(form.preferredTime || "08:30 AM – 11:00 AM").slice(0, 40),
        additionalInfo: form.notes?.trim() || "",
        fee: baseFee,
        bookingDate: todayIsoDate(),
        status: "UPCOMING",
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp(),
      });
    }
    showToast(`Booking ${bookingId} confirmed and synced live!`, "success");
    return bookingId;
  };

  const markNotificationRead = async (notifId) => {
    if (!user || !notifId) return;
    try {
      await setDoc(doc(db, "users", user.uid, "notifications", notifId), { readFlag: true, updatedAt: serverTimestamp() }, { merge: true });
    } catch {}
  };

  const deleteNotification = async (notifId) => {
    if (!user || !notifId) return;
    try {
      await deleteDoc(doc(db, "users", user.uid, "notifications", notifId));
    } catch {}
  };

  const unreadNotificationCount = useMemo(
    () => notifications.filter((n) => !n.readFlag).length,
    [notifications]
  );

  const value = {
    liveConnected,
    user,
    storeSettings,
    featureToggles,
    coupons,
    ...catalog,
    cart,
    cartDetailed,
    totalCartCount,
    wishlistIds,
    appliedCoupon,
    setAppliedCoupon,
    orders,
    panditBookings,
    pujaBookings,
    consultancyBookings,
    notifications,
    unreadNotificationCount,
    myPanditApp,
    panditIncomingBookings,
    toasts,
    showToast,
    addToCart,
    updateCartQty,
    removeFromCart,
    toggleWishlist,
    signIn,
    signUp,
    resetPassword,
    logout,
    placeOrder,
    submitBooking,
    markNotificationRead,
    deleteNotification,
  };

  return <StoreContext.Provider value={value}>{children}</StoreContext.Provider>;
}

export function useStore() {
  const ctx = useContext(StoreContext);
  if (!ctx) throw new Error("useStore must be used inside StoreProvider");
  return ctx;
}
