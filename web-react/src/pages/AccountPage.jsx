import React, { useState } from "react";
import {
  Calendar,
  LogIn,
  LogOut,
  Package,
  ShieldCheck,
  Sparkles,
  User,
  UserPlus,
} from "lucide-react";
import { useStore } from "../context/StoreContext";
import { ORDER_STEPS, formatInr } from "../lib/helpers";

export default function AccountPage({ onOpenAuth, onNavigate }) {
  const {
    user,
    orders,
    panditBookings,
    pujaBookings,
    consultancyBookings,
    myPanditApp,
    panditIncomingBookings,
    logout,
  } = useStore();

  const [section, setSection] = useState("orders");

  if (!user) {
    return (
      <div className="container">
        <div className="page-header-box">
          <h1>My Account</h1>
          <p>Sign in to track your orders, pandit bookings, and consultancy sessions across web and mobile.</p>
        </div>

        <div className="empty-state" style={{ maxWidth: 520, margin: "24px auto" }}>
          <div className="empty-icon">
            <User size={26} />
          </div>
          <h2 className="font-display" style={{ margin: "0 0 8px", color: "var(--maroon)", fontSize: 20 }}>
            Welcome to The Spiritual Shop
          </h2>
          <p className="text-muted" style={{ margin: "0 0 20px", fontSize: 13.5, lineHeight: 1.55 }}>
            Your orders, Puja &amp; Pandit Ji bookings, notifications, and profile stay live-synced with your Android app account.
          </p>
          <div style={{ display: "flex", gap: 10, justifyContent: "center", flexWrap: "wrap" }}>
            <button type="button" className="btn btn-primary" onClick={() => onOpenAuth("signin")}>
              <LogIn size={16} />
              <span>Sign In</span>
            </button>
            <button type="button" className="btn btn-outline-saffron" onClick={() => onOpenAuth("signup")}>
              <UserPlus size={16} />
              <span>Create Account</span>
            </button>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="container" style={{ paddingTop: 14 }}>
      {/* Account Profile Banner */}
      <div className="account-hero">
        <div style={{ display: "flex", alignItems: "center", gap: 14 }}>
          <div
            style={{
              width: 58,
              height: 58,
              borderRadius: "50%",
              background: "rgba(255,255,255,0.16)",
              border: "2px solid var(--saffron)",
              display: "flex",
              alignItems: "center",
              justifyContent: "center",
              fontSize: 22,
              fontWeight: 700,
              fontFamily: "var(--font-display)",
            }}
          >
            {(user.displayName || user.email || "D")[0].toUpperCase()}
          </div>
          <div>
            <h1 className="font-display" style={{ margin: 0, fontSize: 21 }}>
              {user.displayName || "Devotee"}
            </h1>
            <div style={{ fontSize: 13, opacity: 0.85, marginTop: 2 }}>{user.email}</div>
          </div>
        </div>

        <button
          type="button"
          className="btn btn-outline"
          style={{ background: "rgba(255,255,255,0.12)", color: "#fff", borderColor: "rgba(255,255,255,0.35)" }}
          onClick={logout}
        >
          <LogOut size={16} />
          <span>Sign Out</span>
        </button>
      </div>

      {/* Pandit Application Status Card (if user also applied as Pandit Ji) */}
      {myPanditApp && (
        <div className="account-card mt-3" style={{ borderColor: "var(--saffron)", background: "var(--saffron-soft)" }}>
          <div className="flex-between" style={{ flexWrap: "wrap" }}>
            <div style={{ display: "flex", alignItems: "center", gap: 10 }}>
              <ShieldCheck size={20} color="var(--maroon)" />
              <div>
                <strong style={{ color: "var(--maroon)", fontSize: 14 }}>
                  Pandit Ji Registration Status
                </strong>
                <div style={{ fontSize: 12.5, color: "var(--dark)" }}>
                  {myPanditApp.name || user.displayName} • {myPanditApp.city || "India"}
                  {panditIncomingBookings.length > 0
                    ? ` • ${panditIncomingBookings.length} incoming booking(s)`
                    : ""}
                </div>
              </div>
            </div>
            <span
              className={`status-pill ${
                myPanditApp.verificationStatus === "APPROVED"
                  ? "green"
                  : myPanditApp.verificationStatus === "REJECTED"
                  ? "red"
                  : ""
              }`}
            >
              {myPanditApp.verificationStatus || "PENDING"}
            </span>
          </div>
        </div>
      )}

      {/* Sub-navigation Tabs */}
      <div className="chip-row mt-4" style={{ marginBottom: 16 }}>
        <button
          type="button"
          className={`filter-chip ${section === "orders" ? "active" : ""}`}
          onClick={() => setSection("orders")}
        >
          Orders ({orders.length})
        </button>
        <button
          type="button"
          className={`filter-chip ${section === "pandits" ? "active" : ""}`}
          onClick={() => setSection("pandits")}
        >
          Pandit Bookings ({panditBookings.length})
        </button>
        <button
          type="button"
          className={`filter-chip ${section === "pujas" ? "active" : ""}`}
          onClick={() => setSection("pujas")}
        >
          Puja &amp; Katha ({pujaBookings.length})
        </button>
        <button
          type="button"
          className={`filter-chip ${section === "consultancy" ? "active" : ""}`}
          onClick={() => setSection("consultancy")}
        >
          Consultancy ({consultancyBookings.length})
        </button>
      </div>

      {/* Orders Tab */}
      {section === "orders" && (
        orders.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon"><Package size={24} /></div>
            <h3 className="font-display" style={{ margin: "0 0 6px", color: "var(--maroon)" }}>No Orders Yet</h3>
            <p className="text-muted" style={{ margin: "0 0 14px", fontSize: 13 }}>
              Orders placed from web or mobile will appear here with live tracking.
            </p>
            <button type="button" className="btn btn-primary" onClick={() => onNavigate("shop", "ALL")}>
              Start Shopping
            </button>
          </div>
        ) : (
          <div style={{ display: "flex", flexDirection: "column", gap: 12 }}>
            {orders.map((ord) => {
              const stepIdx = Math.max(0, ORDER_STEPS.indexOf(String(ord.currentStep || "PLACED").toUpperCase()));
              return (
                <div key={ord.id} className="account-card">
                  <div className="flex-between" style={{ flexWrap: "wrap" }}>
                    <div>
                      <strong style={{ color: "var(--maroon)", fontSize: 14.5 }}>Order #{ord.id}</strong>
                      <div className="text-muted" style={{ fontSize: 12 }}>
                        {ord.orderDate} • Expected delivery: {ord.expectedDeliveryDate || "Soon"}
                      </div>
                    </div>
                    <div style={{ textAlign: "right" }}>
                      <strong style={{ color: "var(--dark)", fontSize: 15 }}>{formatInr(ord.totalAmount)}</strong>
                      <div>
                        <span className={`status-pill ${ord.status === "DELIVERED" ? "green" : ord.status === "CANCELLED" ? "red" : ""}`}>
                          {ord.currentStep || ord.status || "PLACED"}
                        </span>
                      </div>
                    </div>
                  </div>
                  <div style={{ fontSize: 12.5, color: "var(--muted)", marginTop: 8 }}>
                    {(ord.items || []).map((i) => `${i.name} × ${i.quantity}`).join(", ")}
                  </div>
                  <div className="step-track" aria-label="Order progress">
                    {ORDER_STEPS.map((st, idx) => (
                      <div key={st} className={`step-bar ${idx <= stepIdx ? "done" : ""}`} title={st} />
                    ))}
                  </div>
                </div>
              );
            })}
          </div>
        )
      )}

      {/* Pandit Bookings Tab */}
      {section === "pandits" && (
        panditBookings.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon"><Calendar size={24} /></div>
            <p className="text-muted" style={{ margin: "0 0 12px", fontSize: 13 }}>No Pandit Ji bookings yet.</p>
            <button type="button" className="btn btn-primary" onClick={() => onNavigate("pandits")}>
              Book Pandit Ji
            </button>
          </div>
        ) : (
          <div style={{ display: "flex", flexDirection: "column", gap: 12 }}>
            {panditBookings.map((b) => (
              <div key={b.id} className="account-card">
                <div className="flex-between" style={{ flexWrap: "wrap" }}>
                  <div>
                    <strong style={{ color: "var(--maroon)", fontSize: 14.5 }}>
                      {b.panditName || "Pandit Ji"} — {b.pujaType || "Vedic Puja"}
                    </strong>
                    <div className="text-muted" style={{ fontSize: 12 }}>
                      #{b.id} • {b.preferredDate} • {b.preferredTime}
                    </div>
                    <div className="text-muted" style={{ fontSize: 12 }}>{b.address}, {b.city}</div>
                  </div>
                  <div style={{ textAlign: "right" }}>
                    <strong>{formatInr(b.totalAmount)}</strong>
                    <div>
                      <span className={`status-pill ${b.status === "COMPLETED" ? "green" : b.status === "CANCELLED" ? "red" : ""}`}>
                        {b.panditVerificationStatus || b.status || "UPCOMING"}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )
      )}

      {/* Puja & Katha Tab */}
      {section === "pujas" && (
        pujaBookings.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon"><Sparkles size={24} /></div>
            <p className="text-muted" style={{ margin: "0 0 12px", fontSize: 13 }}>No Puja &amp; Katha bookings yet.</p>
            <button type="button" className="btn btn-primary" onClick={() => onNavigate("pujas")}>
              Explore Packages
            </button>
          </div>
        ) : (
          <div style={{ display: "flex", flexDirection: "column", gap: 12 }}>
            {pujaBookings.map((b) => (
              <div key={b.id} className="account-card">
                <div className="flex-between" style={{ flexWrap: "wrap" }}>
                  <div>
                    <strong style={{ color: "var(--maroon)", fontSize: 14.5 }}>{b.serviceName}</strong>
                    <div className="text-muted" style={{ fontSize: 12 }}>
                      #{b.id} • {b.preferredDate} • {b.preferredTime}
                    </div>
                  </div>
                  <div style={{ textAlign: "right" }}>
                    <strong>{formatInr(b.totalEstimatedAmount)}</strong>
                    <div><span className="status-pill">{b.status || "UPCOMING"}</span></div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )
      )}

      {/* Consultancy Tab */}
      {section === "consultancy" && (
        consultancyBookings.length === 0 ? (
          <div className="empty-state">
            <div className="empty-icon"><Sparkles size={24} /></div>
            <p className="text-muted" style={{ margin: "0 0 12px", fontSize: 13 }}>No consultancy bookings yet.</p>
            <button type="button" className="btn btn-primary" onClick={() => onNavigate("consultancy")}>
              Book Consultancy
            </button>
          </div>
        ) : (
          <div style={{ display: "flex", flexDirection: "column", gap: 12 }}>
            {consultancyBookings.map((b) => (
              <div key={b.id} className="account-card">
                <div className="flex-between" style={{ flexWrap: "wrap" }}>
                  <div>
                    <strong style={{ color: "var(--maroon)", fontSize: 14.5 }}>{b.serviceName}</strong>
                    <div className="text-muted" style={{ fontSize: 12 }}>
                      #{b.id} • {b.consultationMode || "PHONE"} • {b.preferredDate} • {b.preferredTime}
                    </div>
                  </div>
                  <div style={{ textAlign: "right" }}>
                    <strong>{formatInr(b.fee)}</strong>
                    <div><span className="status-pill">{b.status || "UPCOMING"}</span></div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )
      )}
    </div>
  );
}
