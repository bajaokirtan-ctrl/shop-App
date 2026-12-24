import { initializeApp } from "https://www.gstatic.com/firebasejs/10.12.2/firebase-app.js";
import {
  getAuth,
  onAuthStateChanged,
  signInWithEmailAndPassword,
  createUserWithEmailAndPassword,
  updateProfile,
  sendPasswordResetEmail,
  signOut
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-auth.js";
import {
  getFirestore,
  doc,
  collection,
  query,
  where,
  setDoc,
  updateDoc,
  onSnapshot,
  serverTimestamp
} from "https://www.gstatic.com/firebasejs/10.12.2/firebase-firestore.js";

const firebaseConfig = window.__TSS_FIREBASE_CONFIG__;
const fbApp = initializeApp(firebaseConfig);
const auth = getAuth(fbApp);
const db = getFirestore(fbApp);

const LOGO_URL = "../app/src/main/res/drawable/img_brand_logo.png";

const state = {
  user: null,
  panditApp: null,
  bookings: [],
  activeTab: "home", // home | history | profile
  authMode: "login", // login | register
  isHindi: false,
  busy: false,
  message: "",
  error: "",
  modal: null,
  unsubApp: null,
  unsubBookings: null
};

function esc(val) {
  return String(val ?? "").replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function detachListeners() {
  if (state.unsubApp) { state.unsubApp(); state.unsubApp = null; }
  if (state.unsubBookings) { state.unsubBookings(); state.unsubBookings = null; }
}

function attachUserListeners(uid) {
  detachListeners();
  state.unsubApp = onSnapshot(doc(db, "panditApplications", uid), (snap) => {
    state.panditApp = snap.exists() ? { id: snap.id, ...snap.data() } : null;
    render();
  });
  const q = query(collection(db, "panditBookingRequests"), where("panditUserId", "==", uid));
  state.unsubBookings = onSnapshot(q, (snap) => {
    state.bookings = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
    render();
  });
}

onAuthStateChanged(auth, (user) => {
  state.user = user;
  state.error = "";
  if (user) {
    attachUserListeners(user.uid);
  } else {
    detachListeners();
    state.panditApp = null;
    state.bookings = [];
    state.activeTab = "home";
    render();
  }
});

async function handleLogin(email, password) {
  state.busy = true;
  state.error = "";
  state.message = "";
  render();
  try {
    await signInWithEmailAndPassword(auth, email.trim(), password);
  } catch (err) {
    state.error = err.message || "Sign in failed.";
  } finally {
    state.busy = false;
    render();
  }
}

async function handleRegistration(form) {
  state.busy = true;
  state.error = "";
  state.message = "";
  render();
  try {
    let uid = auth.currentUser?.uid;
    if (!uid) {
      if (!form.password || form.password.length < 6) {
        throw new Error("Password must be at least 6 characters.");
      }
      try {
        const cred = await createUserWithEmailAndPassword(auth, form.email.trim(), form.password);
        uid = cred.user.uid;
        await updateProfile(cred.user, { displayName: `${form.firstName} ${form.lastName}`.trim() });
      } catch (authErr) {
        if (authErr.code === "auth/email-already-in-use") {
          const cred = await signInWithEmailAndPassword(auth, form.email.trim(), form.password);
          uid = cred.user.uid;
        } else {
          throw authErr;
        }
      }
      await setDoc(doc(db, "users", uid), {
        userId: uid,
        fullName: `${form.firstName} ${form.lastName}`.trim().slice(0, 100),
        mobile: form.mobile,
        email: form.email.trim(),
        avatarIndex: 0,
        wishlistIds: [],
        recentSearches: [],
        createdAt: serverTimestamp(),
        updatedAt: serverTimestamp()
      }, { merge: true });
    }

    const cleanCity = form.city.trim() || "India";
    const cleanState = form.state.trim();
    const resolvedLoc = form.currentLocation.trim().length >= 2
      ? form.currentLocation.trim()
      : [cleanCity, cleanState].filter(Boolean).join(", ");
    const cleanSkills = form.skills.split(",").map((s) => s.trim()).filter(Boolean);
    const cleanLangs = form.languages.split(",").map((s) => s.trim()).filter(Boolean);
    const timeFrame = `${form.availableFrom || "06:00 AM"} to ${form.availableTo || "09:00 PM"}`;
    const displayName = `Pt. ${form.firstName.trim()} ${form.lastName.trim()}`.trim();

    await setDoc(doc(db, "panditApplications", uid), {
      userId: uid,
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      fullName: `${form.firstName.trim()} ${form.lastName.trim()}`.trim(),
      dateOfBirth: form.dob.trim() || "01/01/1990",
      gender: form.gender || "Male",
      mobile: form.mobile,
      whatsappNumber: form.whatsapp || form.mobile,
      email: form.email.trim(),
      qualification: form.qualification.trim() || "Vedic Acharya",
      experienceYears: Number(form.experienceYears) || 5,
      skills: cleanSkills.length ? cleanSkills : ["Griha Pravesh", "Satyanarayan Katha"],
      languages: cleanLangs.length ? cleanLangs : ["Hindi", "Sanskrit"],
      currentLocation: resolvedLoc,
      city: cleanCity,
      state: cleanState,
      address: form.address.trim() || resolvedLoc,
      availableFromTime: form.availableFrom || "06:00 AM",
      availableToTime: form.availableTo || "09:00 PM",
      availabilityTimeFrame: timeFrame,
      bio: form.bio.trim(),
      profileImageUrl: "",
      startingPrice: 2100,
      bankAccountHolderName: form.bankHolder.trim(),
      bankName: form.bankName.trim(),
      bankAccountNumber: form.bankAccount.trim(),
      bankIfscCode: form.bankIfsc.trim().toUpperCase(),
      upiId: form.upiId.trim(),
      bankVerified: false,
      verificationStatus: "PENDING",
      isLiveOnline: false,
      livePanditId: `pandit_${uid}`,
      acceptChats: true,
      acceptCalls: false,
      acceptVideoCalls: false,
      chatRate: 25,
      callRate: 0,
      videoCallRate: 15,
      chatDiscountPercent: 0,
      callDiscountPercent: 0,
      sourcePlatform: "PANDIT_COMPANION_WEB",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    }, { merge: true });

    await setDoc(doc(db, "pandits", `pandit_${uid}`), {
      panditUserId: uid,
      name: displayName,
      firstName: form.firstName.trim(),
      lastName: form.lastName.trim(),
      qualification: form.qualification.trim() || "Vedic Acharya",
      qualifications: [form.qualification.trim() || "Vedic Acharya"],
      gender: form.gender || "Male",
      experienceYears: Number(form.experienceYears) || 5,
      city: cleanCity,
      state: cleanState,
      currentLocation: resolvedLoc,
      availableTimeFrame: timeFrame,
      availabilityText: "Pending Admin Verification",
      languages: cleanLangs.length ? cleanLangs : ["Hindi", "Sanskrit"],
      specializations: cleanSkills.length ? cleanSkills : ["Griha Pravesh", "Satyanarayan Katha"],
      biography: form.bio.trim(),
      startingPrice: 2100,
      active: false,
      isLiveOnline: false,
      isVerified: false,
      verificationStatus: "PENDING",
      acceptChats: true,
      acceptCalls: false,
      acceptVideoCalls: false,
      chatRate: 25,
      callRate: 0,
      videoCallRate: 15,
      chatDiscountPercent: 0,
      callDiscountPercent: 0,
      sourcePlatform: "PANDIT_COMPANION_WEB",
      createdAt: serverTimestamp(),
      updatedAt: serverTimestamp()
    }, { merge: true });

    state.message = "Registration Complete! Sent to Backend Admin Panel for verification.";
    state.activeTab = "home";
  } catch (err) {
    state.error = err.message || "Registration failed.";
  } finally {
    state.busy = false;
    render();
  }
}

async function syncApprovedUpdate(fields, successText) {
  const app = state.panditApp;
  if (!state.user || !app) return;
  if (app.verificationStatus !== "APPROVED") {
    state.error = "Backend Admin approval is required before switching Online or changing live availability.";
    render();
    return;
  }
  state.busy = true;
  state.error = "";
  try {
    const payload = { ...fields, updatedAt: serverTimestamp() };
    await updateDoc(doc(db, "panditApplications", state.user.uid), payload);
    const publicPayload = { ...payload };
    delete publicPayload.availableFromTime;
    delete publicPayload.availableToTime;
    if (typeof fields.isLiveOnline === "boolean") {
      publicPayload.availabilityText = fields.isLiveOnline
        ? `LIVE Now • ${fields.availabilityTimeFrame || app.availabilityTimeFrame || "All Days"}`
        : `Currently Offline • ${fields.availabilityTimeFrame || app.availabilityTimeFrame || "All Days"}`;
    }
    if (fields.availabilityTimeFrame) {
      publicPayload.availableTimeFrame = fields.availabilityTimeFrame;
      delete publicPayload.availabilityTimeFrame;
    }
    await updateDoc(doc(db, "pandits", app.livePanditId || `pandit_${state.user.uid}`), publicPayload);
    state.message = successText;
  } catch (err) {
    state.error = err.message || "Live update failed.";
  } finally {
    state.busy = false;
    render();
  }
}

async function respondBooking(booking, nextStatus) {
  state.busy = true;
  state.error = "";
  try {
    const verStatus = nextStatus === "CONFIRMED" ? "CONFIRMED" : "DECLINED";
    await updateDoc(doc(db, "panditBookingRequests", booking.bookingId || booking.id), {
      panditVerificationStatus: verStatus,
      status: nextStatus,
      samagriVerified: true,
      updatedAt: serverTimestamp()
    });
    if (booking.customerId) {
      await updateDoc(doc(db, "users", booking.customerId, "panditBookings", booking.bookingId || booking.id), {
        status: nextStatus,
        panditVerificationStatus: verStatus,
        updatedAt: serverTimestamp()
      });
    }
    state.message = `Booking ${verStatus} live!`;
  } catch (err) {
    state.error = err.message || "Could not update booking.";
  } finally {
    state.busy = false;
    render();
  }
}

function walletBalance() {
  return state.bookings
    .filter((b) => b.panditVerificationStatus === "CONFIRMED" || b.status === "CONFIRMED" || b.status === "COMPLETED")
    .reduce((sum, b) => sum + (Number(b.panditCharges) || Number(b.totalAmount) || 0), 0);
}

function renderAuthScreen() {
  const hi = state.isHindi;
  return `
    <header class="top-bar">
      <img src="${LOGO_URL}" alt="The Spiritual Shop, Pandit Ji" class="brand-logo" />
      <div class="top-title">The Spiritual Shop, Pandit Ji</div>
      <button class="icon-btn" id="btn-lang" title="English / Hindi">🌐</button>
    </header>
    <main class="main-scroll">
      <div class="card" style="text-align:center;">
        <img src="${LOGO_URL}" alt="Logo" style="height:72px;object-fit:contain;margin-bottom:8px;" />
        <h2 style="font-size:19px;margin-bottom:4px;">The Spiritual Shop, Pandit Ji</h2>
        <p style="font-size:12px;color:var(--muted);">
          ${hi ? "केवल पंडित जी के लिए समर्पित ऐप — यूजर और बैकएंड एडमिन से लाइव जुड़ा हुआ।" : "Dedicated Partner App for Pandit Ji — Live synced with Devotee Users & Backend Admin."}
        </p>
      </div>
      ${state.message ? `<div class="banner-ok">${esc(state.message)}</div>` : ""}
      ${state.error ? `<div class="banner-err">${esc(state.error)}</div>` : ""}
      ${!state.user ? `
        <div class="tab-row">
          <button class="${state.authMode === "login" ? "btn-primary" : "btn-outline"}" id="tab-login">${hi ? "लॉगिन" : "Login / Sign In"}</button>
          <button class="${state.authMode === "register" ? "btn-primary" : "btn-outline"}" id="tab-register">${hi ? "रजिस्ट्रेशन" : "Sign Up / Register"}</button>
        </div>
      ` : `
        <div class="banner-warn" style="display:flex;justify-content:space-between;align-items:center;gap:8px;">
          <span>Signed in as <b>${esc(state.user.email)}</b>. Complete Pandit Registration below.</span>
          <button id="btn-signout-inline" style="background:none;border:none;color:var(--danger);font-weight:700;cursor:pointer;">Sign Out</button>
        </div>
      `}
      ${(!state.user && state.authMode === "login") ? `
        <form id="login-form" class="card">
          <h3 style="margin-bottom:12px;">${hi ? "पंडित जी लॉगिन" : "Pandit Ji Login"}</h3>
          <div class="field"><label>Email ID</label><input type="email" name="email" required placeholder="pandit@example.com" /></div>
          <div class="field"><label>Password</label><input type="password" name="password" required minlength="6" placeholder="••••••" /></div>
          <button type="submit" class="btn-primary" ${state.busy ? "disabled" : ""}>${state.busy ? "Signing In..." : (hi ? "साइन इन करें" : "Sign In as Pandit Ji")}</button>
        </form>
      ` : `
        <form id="reg-form" class="card">
          <h3 style="margin-bottom:12px;">${hi ? "नया पंडित जी रजिस्ट्रेशन फॉर्म" : "New Pandit Ji Registration"}</h3>
          <div class="grid-2">
            <div class="field"><label>First Name *</label><input name="firstName" required /></div>
            <div class="field"><label>Last Name *</label><input name="lastName" required /></div>
          </div>
          <div class="grid-2">
            <div class="field"><label>Mobile (10 digits) *</label><input name="mobile" required minlength="10" maxlength="10" /></div>
            <div class="field"><label>Date of Birth (DD/MM/YYYY) *</label><input name="dob" required placeholder="15/08/1988" /></div>
          </div>
          <div class="grid-2">
            <div class="field"><label>Gender</label><select name="gender"><option>Male</option><option>Female</option><option>Other</option></select></div>
            <div class="field"><label>Experience (Years)</label><input type="number" name="experienceYears" value="7" min="0" max="80" /></div>
          </div>
          <div class="field"><label>Email ID *</label><input type="email" name="email" required value="${esc(state.user?.email || "")}" /></div>
          ${!state.user ? `<div class="field"><label>Create Login Password *</label><input type="password" name="password" required minlength="6" /></div>` : ""}
          <div class="grid-2">
            <div class="field"><label>City *</label><input name="city" required placeholder="Varanasi" /></div>
            <div class="field"><label>State *</label><input name="state" required placeholder="Uttar Pradesh" /></div>
          </div>
          <div class="field"><label>Live Location / Area *</label><input name="currentLocation" required placeholder="Lanka, Varanasi" /></div>
          <div class="field"><label>Full Address</label><input name="address" placeholder="House / Street / Landmark" /></div>
          <div class="field"><label>Qualification *</label><input name="qualification" required placeholder="Acharya in Shukla Yajurveda" /></div>
          <div class="field"><label>Pujas & Katha Skills (comma separated) *</label><input name="skills" required value="Griha Pravesh, Satyanarayan Katha, Rudrabhishek" /></div>
          <div class="field"><label>Languages (comma separated)</label><input name="languages" value="Hindi, Sanskrit" /></div>
          <div class="grid-2">
            <div class="field"><label>Available From</label><input name="availableFrom" value="06:00 AM" /></div>
            <div class="field"><label>Available Till</label><input name="availableTo" value="09:00 PM" /></div>
          </div>
          <div class="field"><label>Bio (Optional)</label><textarea name="bio" rows="2"></textarea></div>
          <h4 style="margin:12px 0 8px;color:var(--orange);">Private Bank / UPI Details (Admin Verification Only)</h4>
          <div class="field"><label>Account Holder Name *</label><input name="bankHolder" required /></div>
          <div class="grid-2">
            <div class="field"><label>Bank Name *</label><input name="bankName" required /></div>
            <div class="field"><label>IFSC Code *</label><input name="bankIfsc" required placeholder="SBIN0001234" /></div>
          </div>
          <div class="grid-2">
            <div class="field"><label>Account Number *</label><input name="bankAccount" required /></div>
            <div class="field"><label>UPI ID</label><input name="upiId" placeholder="name@upi" /></div>
          </div>
          <button type="submit" class="btn-primary" ${state.busy ? "disabled" : ""}>${state.busy ? "Submitting..." : "Submit Registration for Admin Verification"}</button>
        </form>
      `}
    </main>
  `;
}

function renderDashboard() {
  const app = state.panditApp;
  const hi = state.isHindi;
  const approved = app.verificationStatus === "APPROVED";
  const online = approved && !!app.isLiveOnline;
  const statusBadge = online
    ? `<span class="status-pill status-online">● ${hi ? "ऑनलाइन" : "ONLINE"}</span>`
    : approved
      ? `<span class="status-pill status-offline">○ ${hi ? "ऑफलाइन" : "OFFLINE"}</span>`
      : `<span class="status-pill status-pending">⏳ ${hi ? "एडमिन जाँच जारी" : "Pending Admin"}</span>`;

  let bodyHtml = "";
  if (state.activeTab === "home") {
    bodyHtml = `
      ${state.message ? `<div class="banner-ok">${esc(state.message)}</div>` : ""}
      ${state.error ? `<div class="banner-err">${esc(state.error)}</div>` : ""}
      <div class="card">
        <div class="profile-row">
          <div class="avatar-box">
            ${app.profileImageUrl ? `<img src="${esc(app.profileImageUrl)}" alt="Pandit" />` : `<span style="font-size:44px;">👤</span>`}
          </div>
          <div style="flex:1;min-width:0;">
            <div style="font-size:18px;font-weight:800;">${esc(app.fullName || app.firstName || "Pandit Ji")} ${statusBadge}</div>
            <div style="font-size:14px;margin-top:2px;">+91-${esc(app.mobile || "")}</div>
            <div style="font-size:14px;color:var(--muted);">${hi ? `अनुभव ${app.experienceYears || 0} वर्ष` : `Experience ${app.experienceYears || 0} years`}</div>
            <button class="availability-link" id="btn-availability">${hi ? "उपलब्धता (Availability)" : "Availability"}</button>
            <div style="font-size:13px;color:var(--muted);margin-top:2px;">Version: 1.0.19 • ${esc(app.city || "Live")}</div>
          </div>
        </div>
      </div>

      ${!approved ? `<div class="banner-warn">${hi ? "बैकएंड एडमिन द्वारा वेरिफिकेशन पूरा होने पर आप Online / Chat / Call / Go Live चालू कर सकेंगे।" : "Awaiting Backend Admin approval. Online, Chat/Call toggles & Go Live activate immediately once approved."}</div>` : ""}

      <div>
        <div class="section-title">${hi ? "उपलब्धता स्थिति अपडेट करें" : "Update Availability Status"}</div>
        <div class="card toggle-list">
          <div class="toggle-row">
            <span>${hi ? "चैट स्वीकार करें" : "Accept Chats"} (₹${Number(app.chatRate ?? 25)})</span>
            <button class="warm-switch ${app.acceptChats && online ? "on" : ""}" id="sw-chat" aria-label="Accept Chats"></button>
          </div>
          <div class="toggle-row">
            <span>${hi ? "कॉल स्वीकार करें" : "Accept Calls"} (₹${Number(app.callRate ?? 0)})</span>
            <button class="warm-switch ${app.acceptCalls && online ? "on" : ""}" id="sw-call" aria-label="Accept Calls"></button>
          </div>
          <div class="toggle-row">
            <span>${hi ? "वीडियो कॉल स्वीकार करें" : "Accept Video Calls"} (₹${Number(app.videoCallRate ?? 15)})</span>
            <button class="warm-switch ${app.acceptVideoCalls && online ? "on" : ""}" id="sw-video" aria-label="Accept Video Calls"></button>
          </div>
        </div>
      </div>

      <div>
        <div class="section-title">${hi ? "लाइव जाएं (ऑनलाइन / ऑफलाइन)" : "Go Live"}</div>
        <div class="card go-live-card" id="btn-go-live" style="border-color:${online ? "var(--emerald)" : "var(--card-border)"};">
          <div class="go-live-icon">📹</div>
          <div style="flex:1;">
            <div style="font-size:17px;font-weight:700;">${online ? (hi ? "LIVE ऑनलाइन • ऑफलाइन करें" : "LIVE Online • Tap to Go Offline") : "Go Live"}</div>
            <div style="font-size:12px;color:${online ? "var(--emerald)" : "var(--muted)"};">${esc(app.currentLocation || app.city || "Switch Online / Offline live")}</div>
          </div>
          <div style="font-size:22px;font-weight:700;">›</div>
        </div>
      </div>

      <div>
        <div class="section-title">${hi ? "चैट और कॉल डिस्काउंट अपडेट करें" : "Update Chat & Call Discounts"}</div>
        <div class="discount-grid">
          <button class="discount-btn" id="btn-chat-disc">
            ${hi ? "चैट डिस्काउंट जोड़ें" : "Add Chat Discounts"}
            ${app.chatDiscountPercent ? `<div style="font-size:11px;color:var(--orange);margin-top:3px;">${app.chatDiscountPercent}% OFF Active</div>` : ""}
          </button>
          <button class="discount-btn" id="btn-call-disc">
            ${hi ? "कॉल डिस्काउंट जोड़ें" : "Add Call Discounts"}
            ${app.callDiscountPercent ? `<div style="font-size:11px;color:var(--orange);margin-top:3px;">${app.callDiscountPercent}% OFF Active</div>` : ""}
          </button>
        </div>
      </div>
    `;
  } else if (state.activeTab === "history") {
    bodyHtml = `
      <div class="section-title">${hi ? "बुकिंग इतिहास" : "Booking History & Live Requests"}</div>
      ${state.bookings.length === 0 ? `
        <div class="card" style="text-align:center;color:var(--muted);padding:28px;">
          ${hi ? "अभी कोई बुकिंग अनुरोध नहीं है।" : "No devotee booking requests yet."}
        </div>
      ` : state.bookings.map((b) => `
        <div class="card">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <b>${esc(b.pujaType || "Puja Booking")}</b>
            <span class="status-pill ${b.panditVerificationStatus === "CONFIRMED" ? "status-online" : "status-pending"}">${esc(b.panditVerificationStatus || "PENDING")}</span>
          </div>
          <div style="font-size:13px;margin-top:6px;">${esc(b.customerName)} • +91-${esc(b.mobile)}</div>
          <div style="font-size:12px;color:var(--muted);">${esc(b.preferredDate)} at ${esc(b.preferredTime)} • ${esc(b.city)}</div>
          <div style="font-size:13px;color:var(--orange);font-weight:700;margin-top:4px;">₹${Number(b.totalAmount || 0)} • ${esc(b.samagriOption || "")}</div>
          ${b.panditVerificationStatus === "PENDING" ? `
            <div class="grid-2" style="margin-top:10px;">
              <button class="btn-primary" data-confirm="${esc(b.id)}" style="background:var(--emerald);">Confirm</button>
              <button class="btn-outline" data-decline="${esc(b.id)}" style="color:var(--danger);border-color:var(--danger);">Decline</button>
            </div>
          ` : ""}
        </div>
      `).join("")}
    `;
  } else {
    bodyHtml = `
      <div class="card">
        <div style="display:flex;align-items:center;gap:12px;margin-bottom:12px;">
          <img src="${LOGO_URL}" alt="Logo" style="height:44px;object-fit:contain;" />
          <div>
            <div style="font-weight:800;">The Spiritual Shop, Pandit Ji</div>
            <div style="font-size:12px;color:var(--muted);">${esc(app.email || state.user?.email || "")}</div>
          </div>
        </div>
        <div style="font-size:13px;line-height:1.9;">
          <div><b>Verification:</b> ${esc(app.verificationStatus || "PENDING")}</div>
          <div><b>Bank / IFSC:</b> ${app.bankVerified ? "Verified ✓" : "Pending Admin Match"}</div>
          <div><b>Qualification:</b> ${esc(app.qualification || "Vedic Acharya")}</div>
          <div><b>Skills:</b> ${esc((app.skills || []).join(", "))}</div>
          <div><b>Availability:</b> ${esc(app.availabilityTimeFrame || "")}</div>
          <div><b>Location:</b> ${esc(app.currentLocation || app.city || "")}</div>
        </div>
      </div>
      <button class="btn-danger" id="btn-signout">${hi ? "साइन आउट करें (Sign Out)" : "Sign Out"}</button>
    `;
  }

  return `
    <header class="top-bar">
      <img src="${LOGO_URL}" alt="The Spiritual Shop, Pandit Ji" class="brand-logo" />
      <div class="top-title">The Spiritual Shop, Pandit Ji</div>
      <button class="icon-btn" id="btn-lang" title="Switch Language">🌐</button>
      <button class="icon-btn" id="btn-notif" title="Notifications">🔔</button>
      <button class="wallet-pill" id="btn-wallet">💼 ₹ ${walletBalance()}</button>
      <button class="icon-btn" id="btn-settings" title="Settings">⚙️</button>
    </header>
    <main class="main-scroll">${bodyHtml}</main>
    ${state.activeTab === "home" ? `<button class="fab-btn" id="btn-fab" title="Quick Controls">✨</button>` : ""}
    <nav class="bottom-nav">
      <button class="nav-btn ${state.activeTab === "home" ? "active" : ""}" data-tab="home"><span class="nav-pill">🏠</span><span>${hi ? "होम" : "Home"}</span></button>
      <button class="nav-btn ${state.activeTab === "history" ? "active" : ""}" data-tab="history"><span class="nav-pill">📋</span><span>${hi ? "इतिहास" : "History"}</span></button>
      <button class="nav-btn ${state.activeTab === "profile" ? "active" : ""}" data-tab="profile"><span class="nav-pill">👤</span><span>${hi ? "प्रोफाइल" : "Profile"}</span></button>
    </nav>
  `;
}

function renderModal() {
  const modalRoot = document.getElementById("modal-root");
  if (!state.modal || !state.panditApp) { modalRoot.innerHTML = ""; return; }
  const app = state.panditApp;

  if (state.modal === "goLive") {
    const approved = app.verificationStatus === "APPROVED";
    modalRoot.innerHTML = `
      <div class="modal-backdrop" id="modal-bg">
        <div class="modal-box">
          <h3 style="margin-bottom:10px;">📹 Go Live • Online / Offline</h3>
          ${!approved ? `<p style="font-size:13px;color:var(--orange);margin-bottom:12px;">Awaiting Backend Admin approval before you can go LIVE.</p>` : `
            <div class="field"><label>Live City</label><input id="m-city" value="${esc(app.city || "")}" /></div>
            <div class="field"><label>Current Location</label><input id="m-loc" value="${esc(app.currentLocation || "")}" /></div>
            <div class="field"><label>Availability Hours</label><input id="m-time" value="${esc(app.availabilityTimeFrame || "")}" /></div>
            <button class="btn-primary" id="m-toggle-live" style="background:${app.isLiveOnline ? "var(--muted)" : "var(--emerald)"};margin-bottom:8px;">
              ${app.isLiveOnline ? "Go Offline" : "Go LIVE Online"}
            </button>
          `}
          <button class="btn-outline" id="m-close">Close</button>
        </div>
      </div>
    `;
    document.getElementById("m-toggle-live")?.addEventListener("click", async () => {
      const city = document.getElementById("m-city").value.trim() || app.city;
      const loc = document.getElementById("m-loc").value.trim() || city;
      const tf = document.getElementById("m-time").value.trim() || app.availabilityTimeFrame;
      state.modal = null;
      await syncApprovedUpdate({ isLiveOnline: !app.isLiveOnline, city, currentLocation: loc, availabilityTimeFrame: tf }, !app.isLiveOnline ? "You are now LIVE Online!" : "You are now Offline.");
    });
  } else if (state.modal === "chatDiscount" || state.modal === "callDiscount") {
    const isChat = state.modal === "chatDiscount";
    modalRoot.innerHTML = `
      <div class="modal-backdrop" id="modal-bg">
        <div class="modal-box">
          <h3 style="margin-bottom:10px;">${isChat ? "Chat Rate & Discount" : "Call / Video Rate & Discount"}</h3>
          <div class="field"><label>${isChat ? "Chat Rate (₹/min)" : "Call Rate (₹/min)"}</label><input type="number" id="m-rate" value="${isChat ? (app.chatRate ?? 25) : (app.callRate ?? 0)}" /></div>
          ${!isChat ? `<div class="field"><label>Video Call Rate (₹/min)</label><input type="number" id="m-vrate" value="${app.videoCallRate ?? 15}" /></div>` : ""}
          <div class="field"><label>Discount (% 0–80)</label><input type="number" id="m-disc" min="0" max="80" value="${isChat ? (app.chatDiscountPercent ?? 0) : (app.callDiscountPercent ?? 0)}" /></div>
          <button class="btn-primary" id="m-save-disc" style="margin-bottom:8px;">Save Live</button>
          <button class="btn-outline" id="m-close">Cancel</button>
        </div>
      </div>
    `;
    document.getElementById("m-save-disc")?.addEventListener("click", async () => {
      const rate = Math.max(0, Number(document.getElementById("m-rate").value) || 0);
      const disc = Math.min(80, Math.max(0, Number(document.getElementById("m-disc").value) || 0));
      const fields = isChat
        ? { chatRate: rate, chatDiscountPercent: disc }
        : { callRate: rate, videoCallRate: Math.max(0, Number(document.getElementById("m-vrate").value) || 0), callDiscountPercent: disc };
      state.modal = null;
      await syncApprovedUpdate(fields, "Rates & discounts synced live!");
    });
  }
  document.getElementById("m-close")?.addEventListener("click", () => { state.modal = null; renderModal(); });
  document.getElementById("modal-bg")?.addEventListener("click", (e) => { if (e.target.id === "modal-bg") { state.modal = null; renderModal(); } });
}

function render() {
  const root = document.getElementById("app-root");
  if (state.user && !state.panditApp && state.authMode !== "register") {
    state.panditApp = {
      firstName: (state.user.displayName || "Pandit Ji").split(" ")[0],
      fullName: state.user.displayName || "Pandit Ji",
      email: state.user.email || "",
      mobile: "",
      experienceYears: 7,
      acceptChats: true,
      acceptCalls: false,
      acceptVideoCalls: false,
      chatRate: 25,
      callRate: 0,
      videoCallRate: 15,
      verificationStatus: "PENDING",
      isLiveOnline: false,
      _isFallbackProfile: true
    };
  }
  root.innerHTML = (state.user && state.panditApp && state.authMode !== "register") ? renderDashboard() : renderAuthScreen();
  renderModal();

  document.getElementById("btn-lang")?.addEventListener("click", () => { state.isHindi = !state.isHindi; render(); });
  document.getElementById("tab-login")?.addEventListener("click", () => { state.authMode = "login"; render(); });
  document.getElementById("tab-register")?.addEventListener("click", () => { state.authMode = "register"; render(); });
  document.getElementById("btn-signout")?.addEventListener("click", () => signOut(auth));
  document.getElementById("btn-signout-inline")?.addEventListener("click", () => signOut(auth));
  document.getElementById("btn-settings")?.addEventListener("click", () => { state.activeTab = "profile"; render(); });
  document.getElementById("btn-wallet")?.addEventListener("click", () => { state.activeTab = "history"; render(); });
  document.getElementById("btn-notif")?.addEventListener("click", () => { state.activeTab = "history"; render(); });

  document.getElementById("login-form")?.addEventListener("submit", (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    handleLogin(fd.get("email"), fd.get("password"));
  });
  document.getElementById("reg-form")?.addEventListener("submit", (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    handleRegistration(Object.fromEntries(fd.entries()));
  });

  document.querySelectorAll("[data-tab]").forEach((btn) => {
    btn.addEventListener("click", () => { state.activeTab = btn.dataset.tab; render(); });
  });

  document.getElementById("btn-go-live")?.addEventListener("click", () => { state.modal = "goLive"; renderModal(); });
  document.getElementById("btn-availability")?.addEventListener("click", () => { state.modal = "goLive"; renderModal(); });
  document.getElementById("btn-fab")?.addEventListener("click", () => { state.modal = "goLive"; renderModal(); });
  document.getElementById("btn-chat-disc")?.addEventListener("click", () => { state.modal = "chatDiscount"; renderModal(); });
  document.getElementById("btn-call-disc")?.addEventListener("click", () => { state.modal = "callDiscount"; renderModal(); });

  document.getElementById("sw-chat")?.addEventListener("click", () => syncApprovedUpdate({ acceptChats: !state.panditApp.acceptChats }, "Chat availability updated live!"));
  document.getElementById("sw-call")?.addEventListener("click", () => syncApprovedUpdate({ acceptCalls: !state.panditApp.acceptCalls }, "Call availability updated live!"));
  document.getElementById("sw-video")?.addEventListener("click", () => syncApprovedUpdate({ acceptVideoCalls: !state.panditApp.acceptVideoCalls }, "Video call availability updated live!"));

  document.querySelectorAll("[data-confirm]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const booking = state.bookings.find((b) => b.id === btn.dataset.confirm);
      if (booking) respondBooking(booking, "CONFIRMED");
    });
  });
  document.querySelectorAll("[data-decline]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const booking = state.bookings.find((b) => b.id === btn.dataset.decline);
      if (booking) respondBooking(booking, "CANCELLED");
    });
  });
}

render();
