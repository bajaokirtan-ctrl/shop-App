import React, { useCallback, useState } from "react";
import { StoreProvider } from "./context/StoreContext";
import { AudioProvider, useAudio } from "./context/AudioContext";
import { Header, MobileBottomNav } from "./components/HeaderAndNav";
import { DesktopFooter, MantraMiniPlayer, ToastRoot } from "./components/MiniPlayerAndFooter";
import {
  AuthModal,
  BookingModal,
  CartDrawer,
  NotificationsDrawer,
  ProductDetailModal,
} from "./components/Overlays";
import HomePage from "./pages/HomePage";
import { ShopPage, WishlistPage } from "./pages/ShopAndWishlistPages";
import {
  ConsultancyPage,
  MantrasPage,
  PanditsPage,
  PujasPage,
} from "./pages/ServicesAndMantraPages";
import AccountPage from "./pages/AccountPage";

function AppShell() {
  const { audioState } = useAudio();
  const [activeTab, setActiveTab] = useState("home");
  const [shopCategory, setShopCategory] = useState("ALL");
  const [searchQuery, setSearchQuery] = useState("");

  const [selectedProduct, setSelectedProduct] = useState(null);
  const [authModal, setAuthModal] = useState(null); // null | "signin" | "signup" | "forgot"
  const [cartOpen, setCartOpen] = useState(false);
  const [notifOpen, setNotifOpen] = useState(false);
  const [bookingModal, setBookingModal] = useState(null); // null | { kind, item }

  const navigate = useCallback((tab, category) => {
    setActiveTab(tab);
    if (category) {
      setShopCategory(category);
    } else if (tab === "home") {
      setShopCategory("ALL");
    }
    window.scrollTo({ top: 0, behavior: "smooth" });
  }, []);

  const hasMiniPlayer = Boolean(audioState.currentMantraId);

  return (
    <div className="app-shell">
      <Header
        activeTab={activeTab}
        onNavigate={navigate}
        searchQuery={searchQuery}
        onSearchChange={setSearchQuery}
        onOpenCart={() => setCartOpen(true)}
        onOpenNotifications={() => setNotifOpen(true)}
        onOpenAuth={(mode) => setAuthModal(mode || "signin")}
      />

      <main className={`main-content ${hasMiniPlayer ? "with-mini-player" : ""}`}>
        {activeTab === "home" && (
          <HomePage
            onNavigate={navigate}
            onOpenProduct={setSelectedProduct}
            onOpenAuth={(mode) => setAuthModal(mode || "signin")}
            onOpenBooking={setBookingModal}
          />
        )}

        {activeTab === "shop" && (
          <ShopPage
            selectedCategory={shopCategory}
            onSelectCategory={setShopCategory}
            searchQuery={searchQuery}
            onSearchChange={setSearchQuery}
            onOpenProduct={setSelectedProduct}
            onOpenBooking={setBookingModal}
          />
        )}

        {activeTab === "wishlist" && (
          <WishlistPage onNavigate={navigate} onOpenProduct={setSelectedProduct} />
        )}

        {activeTab === "pandits" && <PanditsPage onOpenBooking={setBookingModal} />}

        {activeTab === "pujas" && <PujasPage onOpenBooking={setBookingModal} />}

        {activeTab === "consultancy" && <ConsultancyPage onOpenBooking={setBookingModal} />}

        {activeTab === "mantras" && <MantrasPage />}

        {activeTab === "account" && (
          <AccountPage onOpenAuth={(mode) => setAuthModal(mode || "signin")} onNavigate={navigate} />
        )}
      </main>

      <DesktopFooter onNavigate={navigate} />
      <MantraMiniPlayer onOpenMantras={() => navigate("mantras")} />
      <MobileBottomNav activeTab={activeTab} onNavigate={navigate} />

      {selectedProduct && (
        <ProductDetailModal product={selectedProduct} onClose={() => setSelectedProduct(null)} />
      )}

      {authModal && (
        <AuthModal initialMode={authModal} onClose={() => setAuthModal(null)} />
      )}

      {cartOpen && (
        <CartDrawer
          onClose={() => setCartOpen(false)}
          onRequireAuth={(mode) => setAuthModal(mode || "signin")}
          onOrderPlaced={() => navigate("account")}
        />
      )}

      {notifOpen && (
        <NotificationsDrawer
          onClose={() => setNotifOpen(false)}
          onRequireAuth={(mode) => setAuthModal(mode || "signin")}
        />
      )}

      {bookingModal && (
        <BookingModal
          booking={bookingModal}
          onClose={() => setBookingModal(null)}
          onRequireAuth={(mode) => setAuthModal(mode || "signin")}
          onBooked={() => navigate("account")}
        />
      )}

      <ToastRoot />
    </div>
  );
}

export default function App() {
  return (
    <StoreProvider>
      <AudioProvider>
        <AppShell />
      </AudioProvider>
    </StoreProvider>
  );
}
