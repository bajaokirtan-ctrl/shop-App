import React from "react";
import { ChevronRight, Heart, ShoppingCart, Star, Verified } from "lucide-react";
import {
  discountPercent,
  formatInr,
  getCategoryFallbackImage,
  getConsultancyImage,
  getPanditImage,
  getProductImage,
  getPujaImage,
  sanitizeImageUrl,
} from "../lib/helpers";

export function SectionHeader({ title, subtitle, actionText, onAction }) {
  return (
    <div className="section-head">
      <div>
        <h2 className="section-title">{title}</h2>
        {subtitle && <p className="section-subtitle">{subtitle}</p>}
      </div>
      {actionText && onAction && (
        <button type="button" className="section-action" onClick={onAction}>
          <span>{actionText}</span>
          <ChevronRight size={16} />
        </button>
      )}
    </div>
  );
}

export function RatingPill({ rating = 4.8, reviewCount }) {
  return (
    <span className="rating-pill">
      <Star size={11} fill="currentColor" strokeWidth={0} />
      <span>{Number(rating).toFixed(1)}</span>
      {reviewCount ? <span style={{ opacity: 0.75 }}>({reviewCount})</span> : null}
    </span>
  );
}

export function CategoryCard({ category, onClick }) {
  const imgSrc = sanitizeImageUrl(category.imageUrl) || getCategoryFallbackImage(category.id);
  return (
    <button type="button" className="category-card" onClick={() => onClick(category)}>
      <div className="category-card-img-wrap">
        <img
          src={imgSrc}
          alt={category.title || category.displayTitle}
          loading="lazy"
          onError={(e) => {
            e.currentTarget.src = getCategoryFallbackImage(category.id);
          }}
        />
        <div className="category-card-scrim" />
      </div>
      <div className="category-card-body">
        <h3 className="category-card-title">{category.title || category.displayTitle}</h3>
        <p className="category-card-desc">{category.subtitle || category.shortDesc || ""}</p>
      </div>
    </button>
  );
}

export function ProductCard({ product, isWishlisted, onOpen, onToggleWishlist, onAddToCart }) {
  const imgSrc = getProductImage(product);
  const disc = discountPercent(product.price, product.mrp);
  const outOfStock = product.inStock === false;

  return (
    <article className="product-card">
      <div className="product-img-wrap" onClick={() => onOpen(product)}>
        <img
          src={imgSrc}
          alt={product.name}
          loading="lazy"
          onError={(e) => {
            e.currentTarget.src = getCategoryFallbackImage(product.category);
          }}
        />
        {disc > 0 && !outOfStock && <span className="discount-badge">{disc}% OFF</span>}
        {outOfStock && <div className="stock-badge-oos">OUT OF STOCK</div>}
        <button
          type="button"
          className={`wishlist-fab ${isWishlisted ? "active" : ""}`}
          onClick={(e) => {
            e.stopPropagation();
            onToggleWishlist(product.id);
          }}
          aria-label={isWishlisted ? "Remove from wishlist" : "Add to wishlist"}
        >
          <Heart size={16} fill={isWishlisted ? "currentColor" : "none"} />
        </button>
      </div>

      <div className="product-body">
        <div className="product-brand">{product.brand || "The Spiritual Shop"}</div>
        <h3 className="product-name" onClick={() => onOpen(product)}>
          {product.name}
        </h3>
        <RatingPill rating={product.rating || 4.8} reviewCount={product.reviewCount} />
        <div className="price-row">
          <span className="price-now">{formatInr(product.price)}</span>
          {Number(product.mrp) > Number(product.price) && (
            <span className="price-mrp">{formatInr(product.mrp)}</span>
          )}
        </div>
        <button
          type="button"
          className="btn btn-primary btn-sm btn-full mt-2"
          disabled={outOfStock}
          onClick={() => onAddToCart(product)}
        >
          <ShoppingCart size={14} />
          <span>{outOfStock ? "Out of Stock" : "Add to Cart"}</span>
        </button>
      </div>
    </article>
  );
}

export function PanditCard({ pandit, onBook }) {
  return (
    <article className="pandit-card">
      <div className="pandit-head">
        <img
          src={getPanditImage(pandit)}
          alt={pandit.name}
          className="pandit-avatar"
          loading="lazy"
          onError={(e) => {
            e.currentTarget.src = "./assets/images/img_pandit_portrait.jpg";
          }}
        />
        <div style={{ minWidth: 0, flex: 1 }}>
          <div style={{ display: "flex", alignItems: "center", gap: 4 }}>
            <h3
              className="font-display"
              style={{
                margin: 0,
                fontSize: 14,
                fontWeight: 700,
                color: "var(--dark)",
                overflow: "hidden",
                textOverflow: "ellipsis",
                whiteSpace: "nowrap",
              }}
            >
              {pandit.name}
            </h3>
            {pandit.isVerified && <Verified size={14} color="var(--green)" style={{ flexShrink: 0 }} />}
          </div>
          <div style={{ fontSize: 11.5, color: "var(--muted)", marginTop: 2 }}>
            {pandit.city} • {pandit.experienceYears || 10} yrs exp.
          </div>
          {pandit.isLiveOnline && (
            <span className="pandit-online-badge" style={{ marginTop: 4 }}>
              <span className="live-dot" style={{ width: 6, height: 6 }} />
              ONLINE
            </span>
          )}
        </div>
      </div>

      <div style={{ fontSize: 12, color: "var(--muted)", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
        {(pandit.specializations || []).slice(0, 3).join(" • ") || "Vedic Puja & Katha"}
      </div>

      <div className="flex-between">
        <RatingPill rating={pandit.rating || 4.9} reviewCount={pandit.reviewCount} />
        <strong style={{ fontSize: 13.5, color: "var(--maroon)" }}>
          From {formatInr(pandit.startingPrice || 2100)}
        </strong>
      </div>

      <button type="button" className="btn btn-primary btn-sm btn-full" onClick={() => onBook(pandit)}>
        Book Pandit Ji
      </button>
    </article>
  );
}

export function ServiceCard({ service, kind, onBook }) {
  const imgSrc = kind === "puja" ? getPujaImage(service) : getConsultancyImage(service);
  const priceLabel =
    kind === "puja" ? `From ${formatInr(service.startingPrice || 3100)}` : formatInr(service.fee || 999);
  const subtitle =
    kind === "puja"
      ? `${service.duration || "2–3 Hours"} • ${service.categoryTag || "Vedic Ritual"}`
      : `${service.duration || "30 Min"} • Phone / Video`;

  return (
    <article className="service-card" onClick={() => onBook(service)}>
      <img
        src={imgSrc}
        alt={service.name}
        className="service-card-img"
        loading="lazy"
        onError={(e) => {
          e.currentTarget.src =
            kind === "puja"
              ? "./assets/images/img_havan_ceremony.jpg"
              : "./assets/images/img_consultancy_astrology.jpg";
        }}
      />
      <div className="service-card-body">
        <h3 className="font-display" style={{ margin: 0, fontSize: 14.5, fontWeight: 700, color: "var(--dark)" }}>
          {service.name}
        </h3>
        <div style={{ fontSize: 11.5, color: "var(--muted)" }}>{subtitle}</div>
        {service.shortDescription && (
          <p
            style={{
              margin: "2px 0 4px",
              fontSize: 12,
              color: "var(--muted)",
              lineHeight: 1.4,
              display: "-webkit-box",
              WebkitLineClamp: 2,
              WebkitBoxOrient: "vertical",
              overflow: "hidden",
            }}
          >
            {service.shortDescription}
          </p>
        )}
        <div className="flex-between" style={{ marginTop: "auto", paddingTop: 6 }}>
          <strong style={{ color: "var(--maroon)", fontSize: 14 }}>{priceLabel}</strong>
          <RatingPill rating={service.rating || 4.9} />
        </div>
      </div>
    </article>
  );
}
