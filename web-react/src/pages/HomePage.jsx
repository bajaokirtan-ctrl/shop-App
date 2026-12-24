import React, { useEffect, useMemo, useState } from "react";
import {
  ChevronLeft,
  ChevronRight,
  LogIn,
  ShieldCheck,
  Sparkles,
  Truck,
  UserPlus,
  Wallet,
} from "lucide-react";
import { useStore } from "../context/StoreContext";
import { getBannerImage } from "../lib/helpers";
import {
  CategoryCard,
  PanditCard,
  ProductCard,
  SectionHeader,
  ServiceCard,
} from "../components/Cards";

function resolveTarget(rawTarget) {
  const key = String(rawTarget || "").toUpperCase();
  if (key.includes("PANDIT")) return { tab: "pandits", category: "ALL" };
  if (key.includes("PUJA_KATHA") || key.includes("PUJA_BOOK") || key.includes("KATHA")) {
    return { tab: "pujas", category: "ALL" };
  }
  if (key.includes("CONSULT")) return { tab: "consultancy", category: "ALL" };
  if (key.includes("MANTRA")) return { tab: "mantras", category: "ALL" };
  if (key.includes("PARTY_DECOR")) return { tab: "shop", category: "PARTY_DECORATION" };
  if (key.includes("PARTY_DISP")) return { tab: "shop", category: "PARTY_DISPOSABLES" };
  if (key.includes("GIFT")) return { tab: "shop", category: "SPIRITUAL_GIFTS" };
  if (key.includes("SPIRITUAL_PROD")) return { tab: "shop", category: "SPIRITUAL_PRODUCTS" };
  if (key.includes("SAMAGRI")) return { tab: "shop", category: "PUJA_SAMAGRI" };
  return { tab: "shop", category: "ALL" };
}

export default function HomePage({
  onNavigate,
  onOpenProduct,
  onOpenAuth,
  onOpenBooking,
}) {
  const {
    user,
    featureToggles,
    storeSettings,
    banners,
    categories,
    products,
    pandits,
    pujaServices,
    consultancyServices,
    wishlistIds,
    toggleWishlist,
    addToCart,
  } = useStore();

  const [bannerIdx, setBannerIdx] = useState(0);
  const safeBanners = banners.length > 0 ? banners : [];
  const activeBanner = safeBanners[bannerIdx % Math.max(1, safeBanners.length)];

  useEffect(() => {
    if (safeBanners.length <= 1) return undefined;
    const timer = setInterval(() => {
      setBannerIdx((prev) => (prev + 1) % safeBanners.length);
    }, 5200);
    return () => clearInterval(timer);
  }, [safeBanners.length]);

  const bestsellers = useMemo(() => {
    const featured = products.filter(
      (p) =>
        p.featured &&
        !String(p.category || p.categoryId || "").toUpperCase().includes("PARTY_")
    );
    const pool = featured.length >= 4
      ? featured
      : products.filter(
          (p) => !String(p.category || p.categoryId || "").toUpperCase().includes("PARTY_")
        );
    return pool.slice(0, 10);
  }, [products]);

  const partyDecorItems = useMemo(
    () =>
      products
        .filter((p) =>
          String(p.category || p.categoryId || "").toUpperCase().includes("PARTY_DECORATION")
        )
        .slice(0, 10),
    [products]
  );

  const partyDisposableItems = useMemo(
    () =>
      products
        .filter((p) =>
          String(p.category || p.categoryId || "").toUpperCase().includes("PARTY_DISPOSABLES")
        )
        .slice(0, 10),
    [products]
  );

  const visibleCategories = useMemo(
    () =>
      categories.filter((c) => {
        const id = String(c.id || "").toUpperCase();
        if (id === "PUJA_SAMAGRI" && !featureToggles.pujaSamagriEnabled) return false;
        if (id === "SPIRITUAL_PRODUCTS" && !featureToggles.spiritualProductsEnabled) return false;
        if (id === "SPIRITUAL_GIFTS" && !featureToggles.spiritualGiftsEnabled) return false;
        if (id === "PARTY_DECORATION" && !featureToggles.partyDecorationEnabled) return false;
        if (id === "PARTY_DISPOSABLES" && !featureToggles.partyDisposablesEnabled) return false;
        if (id.includes("PANDIT") && !featureToggles.panditBookingEnabled) return false;
        if (id.includes("PUJA_KATHA") && !featureToggles.pujaBookingEnabled) return false;
        if (id.includes("CONSULT") && !featureToggles.consultancyEnabled) return false;
        return true;
      }),
    [categories, featureToggles]
  );

  const handleBannerAction = (banner) => {
    const { tab, category } = resolveTarget(banner?.targetAction || banner?.targetCategory);
    onNavigate(tab, category);
  };

  const handleCategoryClick = (category) => {
    const { tab, category: catId } = resolveTarget(category?.id || category?.targetAction);
    onNavigate(tab, catId);
  };

  return (
    <div className="container">
      {/* Guest Welcome Bar */}
      {!user && (
        <section className="welcome-card" aria-label="Welcome to The Spiritual Shop">
          <div>
            <div style={{ display: "flex", alignItems: "center", gap: 6, color: "var(--saffron-dark)", fontSize: 12, fontWeight: 700 }}>
              <Sparkles size={14} />
              <span>Welcome Back</span>
            </div>
            <h2 className="font-display" style={{ margin: "2px 0 3px", fontSize: 17, color: "var(--maroon)" }}>
              Sign in for Live Orders, Bookings &amp; Saved Wishlist
            </h2>
            <p className="text-muted" style={{ margin: 0, fontSize: 12.5 }}>
              Connected directly with {storeSettings.storeName || "The Spiritual Shop"} mobile app &amp; database.
            </p>
          </div>
          <div className="welcome-actions">
            <button type="button" className="btn btn-primary" onClick={() => onOpenAuth("signin")}>
              <LogIn size={16} />
              <span>User Login</span>
            </button>
            <button type="button" className="btn btn-outline-saffron" onClick={() => onOpenAuth("signup")}>
              <UserPlus size={16} />
              <span>Create Account</span>
            </button>
          </div>
        </section>
      )}

      {/* Auto-rotating Hero Banner Carousel */}
      {activeBanner && (
        <section className="hero-section" aria-label="Featured promotions">
          <div className="hero-frame">
            <img
              src={getBannerImage(activeBanner)}
              alt={activeBanner.title || "Featured Spiritual Offer"}
              className="hero-bg-img"
              onError={(e) => {
                e.currentTarget.src = "./assets/images/img_kalash_thali.jpg";
              }}
            />
            <div className="hero-gradient" />

            <div className="hero-logo-stamp">
              <img src="./assets/images/img_brand_logo.png" alt="The Spiritual Shop" />
            </div>

            <div className="hero-content">
              <span className="hero-badge">
                {activeBanner.badgeText || activeBanner.tag || "FEATURED"}
              </span>
              <div>
                <h1 className="hero-title">{activeBanner.title}</h1>
                {activeBanner.subtitle && (
                  <p className="hero-subtitle">{activeBanner.subtitle}</p>
                )}
                <button
                  type="button"
                  className="hero-cta"
                  onClick={() => handleBannerAction(activeBanner)}
                >
                  <span>{activeBanner.ctaText || "Explore Now"}</span>
                  <ChevronRight size={16} />
                </button>
              </div>
            </div>

            {safeBanners.length > 1 && (
              <>
                <button
                  type="button"
                  className="hero-arrow left"
                  onClick={() =>
                    setBannerIdx((prev) => (prev - 1 + safeBanners.length) % safeBanners.length)
                  }
                  aria-label="Previous banner"
                >
                  <ChevronLeft size={20} />
                </button>
                <button
                  type="button"
                  className="hero-arrow right"
                  onClick={() => setBannerIdx((prev) => (prev + 1) % safeBanners.length)}
                  aria-label="Next banner"
                >
                  <ChevronRight size={20} />
                </button>
              </>
            )}
          </div>

          {safeBanners.length > 1 && (
            <div className="hero-dots" role="tablist" aria-label="Banner slides">
              {safeBanners.map((b, i) => (
                <button
                  key={b.id || i}
                  type="button"
                  role="tab"
                  aria-selected={i === bannerIdx}
                  aria-label={`Slide ${i + 1}`}
                  className={`hero-dot ${i === bannerIdx ? "active" : ""}`}
                  onClick={() => setBannerIdx(i)}
                />
              ))}
            </div>
          )}
        </section>
      )}

      {/* Adaptive 2 -> 3 -> 4 Category Grid */}
      {visibleCategories.length > 0 && (
        <section className="section-block">
          <SectionHeader
            title="Explore Categories"
            subtitle="Puja samagri, idols, gifts, party celebrations, pandits & Vedic guidance"
            actionText="View Shop"
            onAction={() => onNavigate("shop", "ALL")}
          />
          <div className="category-grid">
            {visibleCategories.map((cat) => (
              <CategoryCard key={cat.id} category={cat} onClick={handleCategoryClick} />
            ))}
          </div>
        </section>
      )}

      {/* Sacred Bestsellers */}
      {bestsellers.length > 0 && (
        <section className="section-block">
          <SectionHeader
            title="Sacred Bestsellers"
            subtitle="Most loved brass diyas, puja kits, Rudraksha & temple essentials"
            actionText="View All"
            onAction={() => onNavigate("shop", "ALL")}
          />
          <div className="h-scroll-row">
            {bestsellers.map((prod) => (
              <ProductCard
                key={prod.id}
                product={prod}
                isWishlisted={wishlistIds.includes(prod.id)}
                onOpen={onOpenProduct}
                onToggleWishlist={toggleWishlist}
                onAddToCart={addToCart}
              />
            ))}
          </div>
        </section>
      )}

      {/* Book Pandit Ji Online */}
      {featureToggles.panditBookingEnabled && pandits.length > 0 && (
        <section className="section-block">
          <SectionHeader
            title="Book Pandit Ji Online"
            subtitle="Verified Vedic acharyas for Griha Pravesh, Satyanarayan Katha & Hawan"
            actionText="See All Pandits"
            onAction={() => onNavigate("pandits")}
          />
          <div className="h-scroll-row wide-cards">
            {pandits.slice(0, 8).map((p) => (
              <PanditCard
                key={p.id}
                pandit={p}
                onBook={(pandit) => onOpenBooking({ kind: "pandit", item: pandit })}
              />
            ))}
          </div>
        </section>
      )}

      {/* Puja & Katha Arrangements */}
      {featureToggles.pujaBookingEnabled && pujaServices.length > 0 && (
        <section className="section-block">
          <SectionHeader
            title="Puja & Katha Arrangements"
            subtitle="Complete rituals with pure samagri kits & experienced priests"
            actionText="All Packages"
            onAction={() => onNavigate("pujas")}
          />
          <div className="services-grid">
            {pujaServices.slice(0, 6).map((s) => (
              <ServiceCard
                key={s.id}
                service={s}
                kind="puja"
                onBook={(svc) => onOpenBooking({ kind: "puja", item: svc })}
              />
            ))}
          </div>
        </section>
      )}

      {/* Expert Spiritual Consultancy */}
      {featureToggles.consultancyEnabled && consultancyServices.length > 0 && (
        <section className="section-block">
          <SectionHeader
            title="Expert Spiritual Consultancy"
            subtitle="Vedic astrology, Vastu Shastra, Kundli matching & Tarot guidance"
            actionText="Explore All"
            onAction={() => onNavigate("consultancy")}
          />
          <div className="services-grid">
            {consultancyServices.slice(0, 6).map((c) => (
              <ServiceCard
                key={c.id}
                service={c}
                kind="consultancy"
                onBook={(svc) => onOpenBooking({ kind: "consultancy", item: svc })}
              />
            ))}
          </div>
        </section>
      )}

      {/* Birthday & Party Decoration */}
      {featureToggles.partyDecorationEnabled && partyDecorItems.length > 0 && (
        <section className="section-block">
          <SectionHeader
            title="Birthday & Party Decoration"
            subtitle="Balloons, LED backdrop kits, foil banners & celebration essentials"
            actionText="Shop Decor"
            onAction={() => onNavigate("shop", "PARTY_DECORATION")}
          />
          <div className="h-scroll-row">
            {partyDecorItems.map((prod) => (
              <ProductCard
                key={prod.id}
                product={prod}
                isWishlisted={wishlistIds.includes(prod.id)}
                onOpen={onOpenProduct}
                onToggleWishlist={toggleWishlist}
                onAddToCart={addToCart}
              />
            ))}
          </div>
        </section>
      )}

      {/* Party Disposables & Serveware */}
      {featureToggles.partyDisposablesEnabled && partyDisposableItems.length > 0 && (
        <section className="section-block">
          <SectionHeader
            title="Party Disposables & Serveware"
            subtitle="Eco-friendly plates, dona bowls, silver cups, spoons & bulk event packs"
            actionText="Shop Serveware"
            onAction={() => onNavigate("shop", "PARTY_DISPOSABLES")}
          />
          <div className="h-scroll-row">
            {partyDisposableItems.map((prod) => (
              <ProductCard
                key={prod.id}
                product={prod}
                isWishlisted={wishlistIds.includes(prod.id)}
                onOpen={onOpenProduct}
                onToggleWishlist={toggleWishlist}
                onAddToCart={addToCart}
              />
            ))}
          </div>
        </section>
      )}

      {/* The Spiritual Shop Promise */}
      <section className="section-block">
        <div className="promise-card">
          <div style={{ textAlign: "center" }}>
            <h2 className="font-display" style={{ margin: 0, fontSize: 19, color: "var(--maroon)" }}>
              The Spiritual Shop Promise
            </h2>
            <p className="text-muted" style={{ margin: "4px 0 0", fontSize: 12.5 }}>
              Trusted purity, timely delivery &amp; real-time sync across web and mobile
            </p>
          </div>
          <div className="promise-grid">
            <div className="promise-item">
              <div className="promise-icon-circle">
                <Truck size={20} />
              </div>
              <span>Pan India Delivery</span>
              <span className="text-muted" style={{ fontSize: 11, fontWeight: 400 }}>
                Free above ₹{storeSettings.freeDeliveryThreshold || 999}
              </span>
            </div>
            <div className="promise-item">
              <div className="promise-icon-circle">
                <ShieldCheck size={20} />
              </div>
              <span>Authentic Samagri</span>
              <span className="text-muted" style={{ fontSize: 11, fontWeight: 400 }}>
                100% curated &amp; pure
              </span>
            </div>
            <div className="promise-item">
              <div className="promise-icon-circle">
                <Wallet size={20} />
              </div>
              <span>Cash on Delivery</span>
              <span className="text-muted" style={{ fontSize: 11, fontWeight: 400 }}>
                COD &amp; UPI supported
              </span>
            </div>
          </div>
        </div>
      </section>
    </div>
  );
}
