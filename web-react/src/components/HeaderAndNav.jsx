import React from "react";
import {
  Bell,
  BookOpen,
  Flame,
  Grid,
  Heart,
  Home,
  Search,
  ShoppingCart,
  Sparkles,
  User,
  Users,
  X,
} from "lucide-react";
import { useStore } from "../context/StoreContext";

export const NAV_TABS = [
  { id: "home", label: "Home", icon: Home },
  { id: "shop", label: "Shop", icon: Grid },
  { id: "pandits", label: "Pandit", icon: Users },
  { id: "mantras", label: "Mantra", icon: BookOpen },
  { id: "wishlist", label: "Wishlist", icon: Heart },
  { id: "account", label: "Account", icon: User },
];

export function Header({
  activeTab,
  onNavigate,
  searchQuery,
  onSearchChange,
  onOpenCart,
  onOpenNotifications,
  onOpenAuth,
}) {
  const {
    storeSettings,
    featureToggles,
    liveConnected,
    totalCartCount,
    wishlistIds,
    unreadNotificationCount,
    user,
  } = useStore();

  const handleSearchKey = (e) => {
    if (e.key === "Enter" && searchQuery.trim()) {
      onNavigate("shop");
    }
  };

  return (
    <>
      {storeSettings.announcementBar && (
        <div className="announcement-bar">
          <Sparkles size={14} />
          <span>{storeSettings.announcementBar}</span>
        </div>
      )}

      <header className="site-header">
        <div className="container">
          <div className="header-top">
            {/* Official Brand Logo + Name */}
            <button
              type="button"
              className="brand-btn"
              onClick={() => onNavigate("home")}
              aria-label="Go to The Spiritual Shop Home"
            >
              <div className="brand-logo-box">
                <img src="./assets/images/img_brand_logo.png" alt="The Spiritual Shop Logo" />
              </div>
              <div style={{ minWidth: 0 }}>
                <div className="brand-title">{storeSettings.storeName || "The Spiritual Shop"}</div>
                <div className="brand-tagline">
                  {storeSettings.tagline || "पूजन सामग्री, Pandit Ji & Mantras"}
                </div>
              </div>
            </button>

            {/* Desktop Search Bar */}
            {featureToggles.searchEnabled && (
              <div className="header-search-desktop">
                <div className="search-box">
                  <span className="search-icon-left">
                    <Search size={18} />
                  </span>
                  <input
                    type="text"
                    value={searchQuery}
                    onChange={(e) => {
                      onSearchChange(e.target.value);
                      if (e.target.value.trim() && activeTab !== "shop") {
                        onNavigate("shop");
                      }
                    }}
                    onKeyDown={handleSearchKey}
                    placeholder="Search puja samagri, idols, balloons, pandits, mantras..."
                    aria-label="Search store"
                  />
                  {searchQuery && (
                    <button
                      type="button"
                      className="search-clear-btn"
                      onClick={() => onSearchChange("")}
                      aria-label="Clear search"
                    >
                      <X size={16} />
                    </button>
                  )}
                </div>
              </div>
            )}

            {/* Right Header Quick Actions */}
            <div className="header-actions">
              <button
                type="button"
                className="icon-action-btn"
                onClick={onOpenNotifications}
                aria-label="Notifications"
                title="Notifications"
              >
                <Bell size={21} />
                {unreadNotificationCount > 0 && (
                  <span className="badge-pill">
                    {unreadNotificationCount > 9 ? "9+" : unreadNotificationCount}
                  </span>
                )}
              </button>

              {featureToggles.wishlistEnabled && (
                <button
                  type="button"
                  className="icon-action-btn"
                  onClick={() => onNavigate("wishlist")}
                  aria-label="Wishlist"
                  title="Wishlist"
                >
                  <Heart size={21} />
                  {wishlistIds.length > 0 && (
                    <span className="badge-pill red">{wishlistIds.length}</span>
                  )}
                </button>
              )}

              {featureToggles.cartEnabled && (
                <button
                  type="button"
                  className="icon-action-btn"
                  onClick={onOpenCart}
                  aria-label="Shopping Cart"
                  title="Cart"
                >
                  <ShoppingCart size={21} />
                  <span className="action-label-desktop">Cart</span>
                  {totalCartCount > 0 && <span className="badge-pill">{totalCartCount}</span>}
                </button>
              )}

              <button
                type="button"
                className="icon-action-btn maroon"
                onClick={() => (user ? onNavigate("account") : onOpenAuth("signin"))}
                aria-label="My Account"
                title={user ? user.displayName || user.email : "Sign In"}
              >
                <User size={21} />
                <span className="action-label-desktop">
                  {user ? (user.displayName || "Account").split(" ")[0] : "Login"}
                </span>
              </button>
            </div>
          </div>

          {/* Mobile Search Bar */}
          {featureToggles.searchEnabled && (
            <div className="header-search-mobile">
              <div className="search-box">
                <span className="search-icon-left">
                  <Search size={18} />
                </span>
                <input
                  type="text"
                  value={searchQuery}
                  onChange={(e) => {
                    onSearchChange(e.target.value);
                    if (e.target.value.trim() && activeTab !== "shop") {
                      onNavigate("shop");
                    }
                  }}
                  onKeyDown={handleSearchKey}
                  placeholder="Search puja items, party decor, pandits, mantras..."
                  aria-label="Search store"
                />
                {searchQuery && (
                  <button
                    type="button"
                    className="search-clear-btn"
                    onClick={() => onSearchChange("")}
                    aria-label="Clear search"
                  >
                    <X size={16} />
                  </button>
                )}
              </div>
            </div>
          )}
        </div>

        {/* Desktop Primary Navigation Bar (Desktop adaptation of Mobile Bottom Nav) */}
        <nav className="desktop-nav" aria-label="Primary navigation">
          <div className="container desktop-nav-inner">
            <div className="desktop-nav-links">
              {NAV_TABS.map((tab) => {
                const Icon = tab.icon;
                const active = activeTab === tab.id;
                return (
                  <button
                    key={tab.id}
                    type="button"
                    className={`nav-tab-btn ${active ? "active" : ""}`}
                    onClick={() => onNavigate(tab.id)}
                  >
                    <Icon size={17} strokeWidth={active ? 2.4 : 1.9} />
                    <span>{tab.label}</span>
                    {tab.id === "wishlist" && wishlistIds.length > 0 && (
                      <span
                        style={{
                          background: "var(--red)",
                          color: "#fff",
                          borderRadius: 999,
                          fontSize: 10,
                          padding: "1px 6px",
                          fontWeight: 700,
                        }}
                      >
                        {wishlistIds.length}
                      </span>
                    )}
                  </button>
                );
              })}

              <button
                type="button"
                className={`nav-tab-btn ${activeTab === "pujas" ? "active" : ""}`}
                onClick={() => onNavigate("pujas")}
              >
                <Flame size={17} strokeWidth={activeTab === "pujas" ? 2.4 : 1.9} />
                <span>Puja &amp; Katha</span>
              </button>

              <button
                type="button"
                className={`nav-tab-btn ${activeTab === "consultancy" ? "active" : ""}`}
                onClick={() => onNavigate("consultancy")}
              >
                <Sparkles size={17} strokeWidth={activeTab === "consultancy" ? 2.4 : 1.9} />
                <span>Consultancy</span>
              </button>
            </div>

            <div className={`live-sync-pill ${liveConnected ? "" : "offline"}`}>
              <span className="live-dot" />
              <span>{liveConnected ? "Live Synced" : "Catalog Ready"}</span>
            </div>
          </div>
        </nav>
      </header>
    </>
  );
}

export function MobileBottomNav({ activeTab, onNavigate }) {
  const { wishlistIds } = useStore();
  return (
    <nav className="mobile-bottom-nav" aria-label="Bottom navigation">
      {NAV_TABS.map((tab) => {
        const Icon = tab.icon;
        const active = activeTab === tab.id;
        return (
          <button
            key={tab.id}
            type="button"
            className={`mobile-nav-item ${active ? "active" : ""}`}
            onClick={() => onNavigate(tab.id)}
          >
            <div className="mobile-nav-pill">
              <Icon size={20} strokeWidth={active ? 2.4 : 1.9} />
              {tab.id === "wishlist" && wishlistIds.length > 0 && (
                <span className="badge-pill red" style={{ top: -2, right: 4, minWidth: 15, height: 15, fontSize: 9 }}>
                  {wishlistIds.length}
                </span>
              )}
            </div>
            <span>{tab.label}</span>
          </button>
        );
      })}
    </nav>
  );
}
