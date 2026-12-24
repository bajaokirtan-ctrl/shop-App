import React, { useMemo, useState } from "react";
import { Heart, Search, ShoppingBag, SlidersHorizontal, X } from "lucide-react";
import { useStore } from "../context/StoreContext";
import { ProductCard, SectionHeader, PanditCard, ServiceCard } from "../components/Cards";

const CATEGORY_FILTERS = [
  { id: "ALL", label: "All Products" },
  { id: "PUJA_SAMAGRI", label: "Puja Samagri" },
  { id: "SPIRITUAL_PRODUCTS", label: "Spiritual Products" },
  { id: "SPIRITUAL_GIFTS", label: "Spiritual Gifts" },
  { id: "PARTY_DECORATION", label: "Birthday & Party Decor" },
  { id: "PARTY_DISPOSABLES", label: "Party Disposables" },
];

export function ShopPage({
  selectedCategory,
  onSelectCategory,
  searchQuery,
  onSearchChange,
  onOpenProduct,
  onOpenBooking,
}) {
  const {
    products,
    pandits,
    pujaServices,
    consultancyServices,
    wishlistIds,
    toggleWishlist,
    addToCart,
    featureToggles,
  } = useStore();

  const [sortBy, setSortBy] = useState("featured");

  const availableChips = useMemo(
    () =>
      CATEGORY_FILTERS.filter((c) => {
        if (c.id === "PUJA_SAMAGRI" && !featureToggles.pujaSamagriEnabled) return false;
        if (c.id === "SPIRITUAL_PRODUCTS" && !featureToggles.spiritualProductsEnabled) return false;
        if (c.id === "SPIRITUAL_GIFTS" && !featureToggles.spiritualGiftsEnabled) return false;
        if (c.id === "PARTY_DECORATION" && !featureToggles.partyDecorationEnabled) return false;
        if (c.id === "PARTY_DISPOSABLES" && !featureToggles.partyDisposablesEnabled) return false;
        return true;
      }),
    [featureToggles]
  );

  const q = searchQuery.trim().toLowerCase();

  const filteredProducts = useMemo(() => {
    const list = products.filter((p) => {
      const cat = String(p.category || p.categoryId || "").toUpperCase();
      if (selectedCategory !== "ALL" && !cat.includes(selectedCategory)) return false;
      if (!q) return true;
      return (
        String(p.name || "").toLowerCase().includes(q) ||
        String(p.brand || "").toLowerCase().includes(q) ||
        String(p.shortDescription || "").toLowerCase().includes(q) ||
        cat.toLowerCase().includes(q)
      );
    });

    const sorted = [...list];
    if (sortBy === "price_asc") sorted.sort((a, b) => Number(a.price) - Number(b.price));
    else if (sortBy === "price_desc") sorted.sort((a, b) => Number(b.price) - Number(a.price));
    else if (sortBy === "rating") sorted.sort((a, b) => Number(b.rating || 0) - Number(a.rating || 0));
    else sorted.sort((a, b) => Number(Boolean(b.featured)) - Number(Boolean(a.featured)));
    return sorted;
  }, [products, selectedCategory, q, sortBy]);

  const matchingPandits = useMemo(() => {
    if (!q) return [];
    return pandits.filter(
      (p) =>
        String(p.name || "").toLowerCase().includes(q) ||
        String(p.city || "").toLowerCase().includes(q) ||
        (p.specializations || []).some((s) => String(s).toLowerCase().includes(q))
    );
  }, [pandits, q]);

  const matchingServices = useMemo(() => {
    if (!q) return [];
    const pujas = pujaServices
      .filter(
        (s) =>
          String(s.name || "").toLowerCase().includes(q) ||
          String(s.shortDescription || "").toLowerCase().includes(q)
      )
      .map((s) => ({ kind: "puja", item: s }));
    const consults = consultancyServices
      .filter(
        (c) =>
          String(c.name || "").toLowerCase().includes(q) ||
          String(c.shortDescription || "").toLowerCase().includes(q)
      )
      .map((c) => ({ kind: "consultancy", item: c }));
    return [...pujas, ...consults];
  }, [pujaServices, consultancyServices, q]);

  const currentChipLabel =
    availableChips.find((c) => c.id === selectedCategory)?.label || "All Products";

  return (
    <div className="container">
      <div className="page-header-box">
        <h1>{q ? `Search results for "${searchQuery.trim()}"` : currentChipLabel}</h1>
        <p>
          {filteredProducts.length} product{filteredProducts.length === 1 ? "" : "s"} available
          {q && (matchingPandits.length > 0 || matchingServices.length > 0)
            ? ` • ${matchingPandits.length} pandits & ${matchingServices.length} services matched`
            : " • Instant stock & price sync with the mobile app"}
        </p>
      </div>

      <div className="toolbar-row">
        <div className="chip-row" style={{ flex: 1, minWidth: 0 }}>
          {availableChips.map((chip) => (
            <button
              key={chip.id}
              type="button"
              className={`filter-chip ${selectedCategory === chip.id ? "active" : ""}`}
              onClick={() => onSelectCategory(chip.id)}
            >
              {chip.label}
            </button>
          ))}
        </div>

        <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
          {q && (
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => onSearchChange("")}
            >
              <X size={14} />
              <span>Clear</span>
            </button>
          )}
          <div style={{ display: "inline-flex", alignItems: "center", gap: 6 }}>
            <SlidersHorizontal size={15} color="var(--maroon)" />
            <select
              className="field-select"
              style={{ width: "auto", minHeight: 38, padding: "6px 10px", fontSize: 12.5 }}
              value={sortBy}
              onChange={(e) => setSortBy(e.target.value)}
              aria-label="Sort products"
            >
              <option value="featured">Featured</option>
              <option value="price_asc">Price: Low to High</option>
              <option value="price_desc">Price: High to Low</option>
              <option value="rating">Top Rated</option>
            </select>
          </div>
        </div>
      </div>

      {filteredProducts.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">
            <Search size={24} />
          </div>
          <h3 className="font-display" style={{ margin: "0 0 6px", color: "var(--maroon)" }}>
            No matching products found
          </h3>
          <p className="text-muted" style={{ margin: "0 0 14px", fontSize: 13 }}>
            Try clearing your search or switching to another category filter.
          </p>
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => {
              onSearchChange("");
              onSelectCategory("ALL");
            }}
          >
            Reset Filters
          </button>
        </div>
      ) : (
        <div className="product-grid">
          {filteredProducts.map((prod) => (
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
      )}

      {matchingPandits.length > 0 && (
        <section className="section-block">
          <SectionHeader title="Matching Pandits" subtitle="Verified acharyas matching your search" />
          <div className="services-grid">
            {matchingPandits.map((p) => (
              <PanditCard
                key={p.id}
                pandit={p}
                onBook={(pandit) => onOpenBooking({ kind: "pandit", item: pandit })}
              />
            ))}
          </div>
        </section>
      )}

      {matchingServices.length > 0 && (
        <section className="section-block">
          <SectionHeader title="Matching Puja & Consultancy Services" />
          <div className="services-grid">
            {matchingServices.map(({ kind, item }) => (
              <ServiceCard
                key={`${kind}-${item.id}`}
                service={item}
                kind={kind}
                onBook={(svc) => onOpenBooking({ kind, item: svc })}
              />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}

export function WishlistPage({ onNavigate, onOpenProduct }) {
  const { products, wishlistIds, toggleWishlist, addToCart } = useStore();
  const savedProducts = useMemo(
    () => products.filter((p) => wishlistIds.includes(p.id)),
    [products, wishlistIds]
  );

  return (
    <div className="container">
      <div className="page-header-box">
        <h1>Saved Wishlist</h1>
        <p>
          {savedProducts.length} item{savedProducts.length === 1 ? "" : "s"} saved for later
        </p>
      </div>

      {savedProducts.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">
            <Heart size={24} />
          </div>
          <h3 className="font-display" style={{ margin: "0 0 6px", color: "var(--maroon)" }}>
            Your Wishlist is Empty
          </h3>
          <p className="text-muted" style={{ margin: "0 0 14px", fontSize: 13 }}>
            Tap the heart icon on any puja item, gift, or celebration kit to save it here.
          </p>
          <button
            type="button"
            className="btn btn-primary"
            onClick={() => onNavigate("shop", "ALL")}
          >
            <ShoppingBag size={16} />
            <span>Explore Shop</span>
          </button>
        </div>
      ) : (
        <div className="product-grid">
          {savedProducts.map((prod) => (
            <ProductCard
              key={prod.id}
              product={prod}
              isWishlisted
              onOpen={onOpenProduct}
              onToggleWishlist={toggleWishlist}
              onAddToCart={addToCart}
            />
          ))}
        </div>
      )}
    </div>
  );
}
