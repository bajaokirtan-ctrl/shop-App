import React, { useState } from "react";
import { Bell, CheckCircle2, Heart, Minus, Plus, ShoppingCart, Trash2, X } from "lucide-react";
import { useStore } from "../context/StoreContext";
import {
  TIME_SLOTS,
  discountPercent,
  formatInr,
  getProductImage,
  todayIsoDate,
} from "../lib/helpers";
import { RatingPill } from "./Cards";

/* ==================== PRODUCT DETAIL MODAL ==================== */
export function ProductDetailModal({ product, onClose }) {
  const { wishlistIds, toggleWishlist, addToCart } = useStore();
  if (!product) return null;
  const isWish = wishlistIds.includes(product.id);
  const disc = discountPercent(product.price, product.mrp);
  const outOfStock = product.inStock === false;

  return (
    <div className="overlay-backdrop" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div className="modal-card">
        <div className="modal-head">
          <h3>Product Details</h3>
          <button type="button" className="icon-action-btn" onClick={onClose} aria-label="Close">
            <X size={20} />
          </button>
        </div>
        <div className="modal-body">
          <div className="pd-grid">
            <img src={getProductImage(product)} alt={product.name} className="pd-img" />
            <div style={{ display: "flex", flexDirection: "column", gap: 10 }}>
              <div style={{ display: "flex", gap: 8, alignItems: "center", flexWrap: "wrap" }}>
                <span className="status-pill">{product.brand || "The Spiritual Shop"}</span>
                <span className={`status-pill ${outOfStock ? "red" : "green"}`}>
                  {outOfStock ? "Out of Stock" : "In Stock"}
                </span>
              </div>
              <h2 className="font-display" style={{ margin: 0, fontSize: 19, color: "var(--dark)" }}>
                {product.name}
              </h2>
              <RatingPill rating={product.rating || 4.8} reviewCount={product.reviewCount} />
              <div className="price-row" style={{ marginTop: 4 }}>
                <span className="price-now" style={{ fontSize: 24 }}>{formatInr(product.price)}</span>
                {Number(product.mrp) > Number(product.price) && (
                  <>
                    <span className="price-mrp" style={{ fontSize: 15 }}>{formatInr(product.mrp)}</span>
                    <span style={{ color: "var(--green)", fontWeight: 700, fontSize: 13 }}>{disc}% OFF</span>
                  </>
                )}
              </div>
              {product.shortDescription && (
                <p style={{ margin: 0, fontSize: 13.5, lineHeight: 1.55, color: "var(--muted)" }}>
                  {product.shortDescription}
                </p>
              )}
              {Array.isArray(product.benefits) && product.benefits.length > 0 && (
                <ul style={{ margin: "4px 0", paddingLeft: 18, fontSize: 13, color: "var(--dark)", lineHeight: 1.5 }}>
                  {product.benefits.map((b, idx) => (
                    <li key={idx}>{b}</li>
                  ))}
                </ul>
              )}
              <div style={{ display: "flex", gap: 10, marginTop: "auto", paddingTop: 8 }}>
                <button
                  type="button"
                  className="btn btn-primary"
                  style={{ flex: 1 }}
                  disabled={outOfStock}
                  onClick={() => {
                    addToCart(product);
                    onClose();
                  }}
                >
                  <ShoppingCart size={16} />
                  <span>{outOfStock ? "Out of Stock" : "Add to Cart"}</span>
                </button>
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => toggleWishlist(product.id)}
                  aria-label="Toggle wishlist"
                >
                  <Heart size={18} color={isWish ? "var(--red)" : "var(--maroon)"} fill={isWish ? "var(--red)" : "none"} />
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

/* ==================== AUTH MODAL ==================== */
export function AuthModal({ initialMode = "signin", onClose }) {
  const { signIn, signUp, resetPassword } = useStore();
  const [mode, setMode] = useState(initialMode);
  const [fullName, setFullName] = useState("");
  const [mobile, setMobile] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      if (mode === "forgot") {
        await resetPassword(email);
        setMode("signin");
      } else if (mode === "signup") {
        await signUp(fullName, mobile, email, password);
        onClose();
      } else {
        await signIn(email, password);
        onClose();
      }
    } catch (err) {
      setError(err?.message || "Authentication failed.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="overlay-backdrop" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div className="modal-card" style={{ maxWidth: 460 }}>
        <div className="modal-head">
          <h3>{mode === "signup" ? "Create Account" : mode === "forgot" ? "Reset Password" : "Sign In"}</h3>
          <button type="button" className="icon-action-btn" onClick={onClose} aria-label="Close">
            <X size={20} />
          </button>
        </div>
        <div className="modal-body">
          <div className="chip-row" style={{ marginBottom: 14 }}>
            <button type="button" className={`filter-chip ${mode === "signin" ? "active" : ""}`} onClick={() => setMode("signin")}>Sign In</button>
            <button type="button" className={`filter-chip ${mode === "signup" ? "active" : ""}`} onClick={() => setMode("signup")}>Sign Up</button>
            <button type="button" className={`filter-chip ${mode === "forgot" ? "active" : ""}`} onClick={() => setMode("forgot")}>Forgot Password</button>
          </div>
          <form onSubmit={handleSubmit} style={{ display: "flex", flexDirection: "column", gap: 12 }}>
            {mode === "signup" && (
              <>
                <div className="field-group">
                  <label className="field-label">Full Name *</label>
                  <input className="field-input" value={fullName} onChange={(e) => setFullName(e.target.value)} required placeholder="Your full name" />
                </div>
                <div className="field-group">
                  <label className="field-label">Mobile Number</label>
                  <input className="field-input" value={mobile} onChange={(e) => setMobile(e.target.value)} placeholder="+91 98XXXXXXXX" />
                </div>
              </>
            )}
            <div className="field-group">
              <label className="field-label">Email Address *</label>
              <input className="field-input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required placeholder="you@example.com" />
            </div>
            {mode !== "forgot" && (
              <div className="field-group">
                <label className="field-label">Password *</label>
                <input className="field-input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required minLength={6} placeholder="Min 6 characters" />
              </div>
            )}
            {error && <div style={{ color: "var(--red)", fontSize: 12.5, fontWeight: 600 }}>{error}</div>}
            <button type="submit" className="btn btn-primary btn-full" disabled={loading}>
              {loading ? "Please wait..." : mode === "signup" ? "Create Account" : mode === "forgot" ? "Send Reset Link" : "Sign In"}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}

/* ==================== CART & CHECKOUT DRAWER ==================== */
export function CartDrawer({ onClose, onRequireAuth, onOrderPlaced }) {
  const {
    cartDetailed,
    totalCartCount,
    storeSettings,
    coupons,
    appliedCoupon,
    setAppliedCoupon,
    updateCartQty,
    removeFromCart,
    user,
    placeOrder,
    showToast,
  } = useStore();

  const [couponInput, setCouponInput] = useState("");
  const [name, setName] = useState(user?.displayName || "");
  const [mobile, setMobile] = useState("");
  const [address, setAddress] = useState("");
  const [pinCode, setPinCode] = useState("");
  const [paymentMethod, setPaymentMethod] = useState("COD");
  const [submitting, setSubmitting] = useState(false);

  const subtotal = cartDetailed.reduce((s, i) => s + i.product.price * i.quantity, 0);
  const freeAt = Number(storeSettings.freeDeliveryThreshold || 999);
  const delivery = subtotal === 0 || subtotal >= freeAt ? 0 : Number(storeSettings.deliveryCharge || 79);
  let discount = 0;
  if (appliedCoupon && subtotal >= Number(appliedCoupon.minOrderValue ?? appliedCoupon.minOrder ?? 0)) {
    const type = String(appliedCoupon.discountType || appliedCoupon.type || "FIXED").toUpperCase();
    const val = Number(appliedCoupon.discountValue ?? appliedCoupon.value ?? 0);
    discount = type.includes("PERCENT")
      ? Math.min(Number(appliedCoupon.maxDiscount || 99999), Math.round((subtotal * val) / 100))
      : val;
  }
  const total = Math.max(0, subtotal + delivery - discount);

  const handleApplyCoupon = () => {
    const code = couponInput.trim().toUpperCase();
    const match = coupons.find((c) => String(c.code || "").toUpperCase() === code);
    if (!match) {
      showToast("Coupon code not found or expired.", "error");
      return;
    }
    setAppliedCoupon(match);
    showToast(`Coupon ${code} applied!`, "success");
  };

  const handleCheckout = async (e) => {
    e.preventDefault();
    if (!user) {
      onClose();
      onRequireAuth("signin");
      return;
    }
    setSubmitting(true);
    try {
      await placeOrder({ customerName: name, mobile, address, pinCode, paymentMethod });
      onClose();
      onOrderPlaced();
    } catch (err) {
      showToast(err?.message || "Could not place order.", "error");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="overlay-backdrop drawer-mode" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div className="drawer-card">
        <div className="modal-head">
          <h3>Shopping Cart ({totalCartCount})</h3>
          <button type="button" className="icon-action-btn" onClick={onClose} aria-label="Close cart">
            <X size={20} />
          </button>
        </div>
        <div className="modal-body" style={{ display: "flex", flexDirection: "column", gap: 12 }}>
          {cartDetailed.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon"><ShoppingCart size={24} /></div>
              <h4 style={{ margin: "0 0 6px", color: "var(--maroon)" }}>Your Cart is Empty</h4>
              <p className="text-muted" style={{ fontSize: 13, margin: 0 }}>
                Add puja samagri, spiritual gifts, party decor or disposables to get started.
              </p>
            </div>
          ) : (
            <>
              {cartDetailed.map(({ product, quantity }) => (
                <div
                  key={product.id}
                  style={{
                    display: "flex",
                    gap: 10,
                    alignItems: "center",
                    padding: 10,
                    background: "#fff",
                    borderRadius: 12,
                    border: "1px solid var(--gold-border)",
                  }}
                >
                  <img
                    src={getProductImage(product)}
                    alt={product.name}
                    style={{ width: 54, height: 54, borderRadius: 9, objectFit: "cover", flexShrink: 0 }}
                  />
                  <div style={{ flex: 1, minWidth: 0 }}>
                    <div style={{ fontSize: 12.5, fontWeight: 700, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
                      {product.name}
                    </div>
                    <div style={{ fontSize: 12, color: "var(--maroon)", fontWeight: 700 }}>
                      {formatInr(product.price)} × {quantity}
                    </div>
                  </div>
                  <div style={{ display: "flex", alignItems: "center", gap: 4 }}>
                    <button type="button" className="btn btn-outline btn-sm" style={{ minHeight: 30, padding: "0 7px" }} onClick={() => updateCartQty(product.id, -1)}>
                      <Minus size={13} />
                    </button>
                    <strong style={{ minWidth: 18, textAlign: "center", fontSize: 13 }}>{quantity}</strong>
                    <button type="button" className="btn btn-outline btn-sm" style={{ minHeight: 30, padding: "0 7px" }} onClick={() => updateCartQty(product.id, 1)}>
                      <Plus size={13} />
                    </button>
                    <button type="button" className="icon-action-btn" style={{ minWidth: 30, minHeight: 30, color: "var(--red)" }} onClick={() => removeFromCart(product.id)} aria-label="Remove item">
                      <Trash2 size={14} />
                    </button>
                  </div>
                </div>
              ))}

              <div style={{ display: "flex", gap: 8 }}>
                <input
                  className="field-input"
                  value={couponInput}
                  onChange={(e) => setCouponInput(e.target.value)}
                  placeholder="Promo code"
                />
                <button type="button" className="btn btn-saffron" onClick={handleApplyCoupon}>
                  Apply
                </button>
              </div>

              <div style={{ background: "var(--cream)", padding: 12, borderRadius: 12, fontSize: 13, display: "flex", flexDirection: "column", gap: 5 }}>
                <div className="flex-between"><span>Subtotal</span><strong>{formatInr(subtotal)}</strong></div>
                <div className="flex-between">
                  <span>Delivery</span>
                  <strong style={{ color: delivery === 0 ? "var(--green)" : "inherit" }}>
                    {delivery === 0 ? "FREE" : formatInr(delivery)}
                  </strong>
                </div>
                {discount > 0 && (
                  <div className="flex-between">
                    <span>Discount ({appliedCoupon?.code})</span>
                    <strong style={{ color: "var(--green)" }}>−{formatInr(discount)}</strong>
                  </div>
                )}
                <div className="flex-between" style={{ borderTop: "1px solid var(--gold-border)", paddingTop: 6, fontSize: 15 }}>
                  <strong>Grand Total</strong>
                  <strong style={{ color: "var(--maroon)" }}>{formatInr(total)}</strong>
                </div>
              </div>

              <form onSubmit={handleCheckout} style={{ display: "flex", flexDirection: "column", gap: 10 }}>
                <h4 style={{ margin: "4px 0 0", color: "var(--maroon)", fontSize: 14 }}>Delivery Details</h4>
                <input className="field-input" required value={name} onChange={(e) => setName(e.target.value)} placeholder="Recipient Full Name *" />
                <input className="field-input" required value={mobile} onChange={(e) => setMobile(e.target.value)} placeholder="10-Digit Mobile Number *" />
                <textarea className="field-textarea" rows={2} required value={address} onChange={(e) => setAddress(e.target.value)} placeholder="House / Street / Area / City *" />
                <input className="field-input" value={pinCode} onChange={(e) => setPinCode(e.target.value)} placeholder="6-Digit Pincode" maxLength={6} />
                <select className="field-select" value={paymentMethod} onChange={(e) => setPaymentMethod(e.target.value)}>
                  <option value="COD">Cash on Delivery (COD)</option>
                  <option value="UPI">UPI / Online Payment</option>
                </select>
                <button type="submit" className="btn btn-primary btn-full" disabled={submitting}>
                  {submitting ? "Placing Order..." : `Place Order • ${formatInr(total)}`}
                </button>
              </form>
            </>
          )}
        </div>
      </div>
    </div>
  );
}

/* ==================== BOOKING MODAL (PANDIT / PUJA / CONSULTANCY) ==================== */
export function BookingModal({ booking, onClose, onRequireAuth, onBooked }) {
  const { user, submitBooking, showToast } = useStore();
  const [form, setForm] = useState({
    name: user?.displayName || "",
    mobile: "",
    preferredDate: todayIsoDate(),
    preferredTime: TIME_SLOTS[1],
    pujaType: booking?.kind === "pandit" ? (booking.item.specializations || ["Vedic Puja"])[0] : "",
    samagriOption: "PANDIT_PLUS_SAMAGRI",
    samagriDetails: "",
    city: booking?.item?.city || "",
    state: booking?.item?.state || "",
    pinCode: "",
    address: "",
    mode: "PHONE",
    dateOfBirth: "",
    birthPlace: "",
    notes: "",
  });
  const [submitting, setSubmitting] = useState(false);

  if (!booking) return null;
  const { kind, item } = booking;
  const baseFee = Number(kind === "consultancy" ? item.fee || 999 : item.startingPrice || 2500);
  const samagriCharges =
    kind === "pandit"
      ? form.samagriOption === "PANDIT_PLUS_SAMAGRI"
        ? 1100
        : form.samagriOption === "COMPLETE_ARRANGEMENT"
        ? 2500
        : 0
      : 0;
  const total = baseFee + samagriCharges;

  const update = (k, v) => setForm((p) => ({ ...p, [k]: v }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!user) {
      onClose();
      onRequireAuth("signin");
      return;
    }
    setSubmitting(true);
    try {
      await submitBooking(kind, item, form);
      onClose();
      onBooked(kind);
    } catch (err) {
      showToast(err?.message || "Booking failed.", "error");
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="overlay-backdrop" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div className="modal-card">
        <div className="modal-head">
          <h3>Book {item.name}</h3>
          <button type="button" className="icon-action-btn" onClick={onClose} aria-label="Close">
            <X size={20} />
          </button>
        </div>
        <div className="modal-body">
          <form onSubmit={handleSubmit} className="form-grid">
            <div className="field-group">
              <label className="field-label">Your Name *</label>
              <input className="field-input" required value={form.name} onChange={(e) => update("name", e.target.value)} />
            </div>
            <div className="field-group">
              <label className="field-label">Mobile Number *</label>
              <input className="field-input" required value={form.mobile} onChange={(e) => update("mobile", e.target.value)} placeholder="10-digit mobile" />
            </div>
            <div className="field-group">
              <label className="field-label">Preferred Date *</label>
              <input className="field-input" type="date" required value={form.preferredDate} onChange={(e) => update("preferredDate", e.target.value)} />
            </div>
            <div className="field-group">
              <label className="field-label">Time Slot *</label>
              <select className="field-select" value={form.preferredTime} onChange={(e) => update("preferredTime", e.target.value)}>
                {TIME_SLOTS.map((t) => <option key={t} value={t}>{t}</option>)}
              </select>
            </div>
            {kind === "pandit" && (
              <>
                <div className="field-group form-full">
                  <label className="field-label">Puja / Ceremony Type</label>
                  <input className="field-input" value={form.pujaType} onChange={(e) => update("pujaType", e.target.value)} />
                </div>
                <div className="field-group form-full">
                  <label className="field-label">Samagri Option</label>
                  <select className="field-select" value={form.samagriOption} onChange={(e) => update("samagriOption", e.target.value)}>
                    <option value="PANDIT_ONLY">Pandit Ji Only (Self Samagri) — +₹0</option>
                    <option value="PANDIT_PLUS_SAMAGRI">Pandit Ji + Authentic Samagri Kit — +₹1,100</option>
                    <option value="COMPLETE_ARRANGEMENT">Complete VIP Puja Arrangement — +₹2,500</option>
                  </select>
                </div>
              </>
            )}
            {kind === "consultancy" ? (
              <>
                <div className="field-group form-full">
                  <label className="field-label">Consultation Mode</label>
                  <select className="field-select" value={form.mode} onChange={(e) => update("mode", e.target.value)}>
                    <option value="PHONE">Phone Call</option>
                    <option value="VIDEO">Video Call</option>
                    <option value="ONLINE">Online Report</option>
                  </select>
                </div>
                <div className="field-group">
                  <label className="field-label">Date of Birth</label>
                  <input className="field-input" type="date" value={form.dateOfBirth} onChange={(e) => update("dateOfBirth", e.target.value)} />
                </div>
                <div className="field-group">
                  <label className="field-label">Birth Place &amp; Time</label>
                  <input className="field-input" value={form.birthPlace} onChange={(e) => update("birthPlace", e.target.value)} placeholder="City, 06:30 AM" />
                </div>
              </>
            ) : (
              <>
                <div className="field-group">
                  <label className="field-label">City *</label>
                  <input className="field-input" required value={form.city} onChange={(e) => update("city", e.target.value)} />
                </div>
                <div className="field-group">
                  <label className="field-label">Pincode</label>
                  <input className="field-input" maxLength={6} value={form.pinCode} onChange={(e) => update("pinCode", e.target.value)} placeholder="110001" />
                </div>
                <div className="field-group form-full">
                  <label className="field-label">Complete Ceremony Address *</label>
                  <textarea className="field-textarea" rows={2} required value={form.address} onChange={(e) => update("address", e.target.value)} />
                </div>
              </>
            )}
            <div className="field-group form-full">
              <label className="field-label">Notes / Sankalp (optional)</label>
              <textarea className="field-textarea" rows={2} value={form.notes} onChange={(e) => update("notes", e.target.value)} />
            </div>
            <div className="form-full">
              <button type="submit" className="btn btn-primary btn-full" disabled={submitting}>
                <CheckCircle2 size={16} />
                <span>{submitting ? "Confirming..." : `Confirm Booking • ${formatInr(total)}`}</span>
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

/* ==================== NOTIFICATIONS DRAWER ==================== */
export function NotificationsDrawer({ onClose, onRequireAuth }) {
  const { user, notifications, markNotificationRead, deleteNotification } = useStore();

  return (
    <div className="overlay-backdrop drawer-mode" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div className="drawer-card">
        <div className="modal-head">
          <h3>Notifications ({notifications.length})</h3>
          <button type="button" className="icon-action-btn" onClick={onClose} aria-label="Close">
            <X size={20} />
          </button>
        </div>
        <div className="modal-body" style={{ display: "flex", flexDirection: "column", gap: 10 }}>
          {!user ? (
            <div className="empty-state">
              <div className="empty-icon"><Bell size={24} /></div>
              <p className="text-muted" style={{ fontSize: 13 }}>Sign in to view live order &amp; booking updates.</p>
              <button type="button" className="btn btn-primary mt-2" onClick={() => { onClose(); onRequireAuth("signin"); }}>
                Sign In
              </button>
            </div>
          ) : notifications.length === 0 ? (
            <div className="empty-state">
              <div className="empty-icon"><Bell size={24} /></div>
              <p className="text-muted" style={{ fontSize: 13 }}>No notifications yet.</p>
            </div>
          ) : (
            notifications.map((n) => (
              <div
                key={n.id}
                onClick={() => markNotificationRead(n.id)}
                style={{
                  background: n.readFlag ? "#fff" : "var(--saffron-soft)",
                  border: "1px solid var(--gold-border)",
                  borderRadius: 12,
                  padding: 12,
                  cursor: "pointer",
                }}
              >
                <div className="flex-between">
                  <strong style={{ fontSize: 13, color: "var(--maroon)" }}>{n.title}</strong>
                  <button
                    type="button"
                    className="icon-action-btn"
                    style={{ minWidth: 28, minHeight: 28 }}
                    onClick={(e) => {
                      e.stopPropagation();
                      deleteNotification(n.id);
                    }}
                    aria-label="Delete notification"
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
                <p style={{ margin: "4px 0 0", fontSize: 12.5, color: "var(--dark)" }}>{n.message}</p>
              </div>
            ))
          )}
        </div>
      </div>
    </div>
  );
}
