export function formatInr(amount) {
  return "\u20B9" + Math.round(Number(amount) || 0).toLocaleString("en-IN");
}

export function formatTimeSec(sec) {
  if (!Number.isFinite(sec) || sec <= 0) return "00:00";
  const s = Math.floor(sec);
  return `${String(Math.floor(s / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}`;
}

export function todayIsoDate() {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(
    d.getDate()
  ).padStart(2, "0")}`;
}

export function expectedDeliveryString() {
  const d = new Date();
  d.setDate(d.getDate() + 5);
  return d.toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
}

export function sanitizeImageUrl(raw) {
  if (typeof raw !== "string") return "";
  const t = raw.trim();
  if (!t) return "";
  if (/^https?:\/\//i.test(t)) return t;
  if (/^\.\/assets\/(products|images)\/[a-zA-Z0-9_-]+\.(webp|jpg|jpeg|png)$/i.test(t)) return t;
  if (/^data:image\/(png|jpeg|jpg|webp);base64,[A-Za-z0-9+/=]+$/i.test(t)) return t;
  return "";
}

export function sanitizeAudioUrl(raw) {
  if (typeof raw !== "string") return "";
  const t = raw.trim();
  if (!t) return "";
  if (/^https?:\/\//i.test(t)) return t;
  if (/^firestore-audio:\/\/(mantraAudio|appSettings|appConfig)\/[a-zA-Z0-9_-]{3,110}(\?[a-zA-Z0-9_=&./%+-]*)?$/i.test(t)) {
    return t;
  }
  if (/^data:audio\/[a-z0-9.+-]+;base64,[A-Za-z0-9+/=\s]+$/i.test(t)) {
    return t.replace(/\s+/g, "");
  }
  if (/^data:video\/(mpeg|mpg);base64,[A-Za-z0-9+/=\s]+$/i.test(t)) {
    const idx = t.indexOf(",");
    return "data:audio/mpeg;base64," + t.slice(idx + 1).replace(/\s+/g, "");
  }
  return "";
}

export function getCategoryFallbackImage(categoryId) {
  const key = String(categoryId || "").toUpperCase();
  if (key.includes("PARTY_DECORATION")) return "./assets/products/prod_party_red_gold_crown_kit.webp";
  if (key.includes("PARTY_DISPOSABLES")) return "./assets/images/img_party_disposables.jpg";
  if (key.includes("SPIRITUAL_GIFTS")) return "./assets/images/img_spiritual_gifts.jpg";
  if (key.includes("SPIRITUAL_PRODUCTS")) return "./assets/images/img_spiritual_products.jpg";
  if (key.includes("PANDIT")) return "./assets/images/img_pandit_puja.jpg";
  if (key.includes("PUJA_KATHA") || key.includes("KATHA")) return "./assets/images/img_havan_ceremony.jpg";
  if (key.includes("CONSULTANCY")) return "./assets/images/img_consultancy_astrology.jpg";
  return "./assets/images/img_puja_samagri.jpg";
}

export function getProductImage(product) {
  const arr = Array.isArray(product?.imageUrls) ? product.imageUrls : [];
  for (const raw of arr) {
    const clean = sanitizeImageUrl(raw);
    if (clean) return clean;
  }
  const single = sanitizeImageUrl(product?.imageUrl || "");
  if (single) return single;
  return getCategoryFallbackImage(product?.category || product?.categoryId);
}

export function getPanditImage(pandit) {
  return sanitizeImageUrl(pandit?.imageUrl || pandit?.profileImageUrl || "") || "./assets/images/img_pandit_portrait.jpg";
}

export function getPujaImage(service) {
  return sanitizeImageUrl(service?.imageUrl || "") || "./assets/images/img_havan_ceremony.jpg";
}

export function getConsultancyImage(service) {
  const name = String(service?.name || "").toLowerCase();
  const live = sanitizeImageUrl(service?.imageUrl || "");
  if (live) return live;
  if (name.includes("vastu")) return "./assets/images/img_vastu_pyramid.jpg";
  if (name.includes("tarot") || name.includes("numero")) return "./assets/images/img_kundli_chart.jpg";
  return "./assets/images/img_consultancy_astrology.jpg";
}

export function getBannerImage(banner) {
  const live = sanitizeImageUrl(banner?.imageUrl || "");
  if (live) return live;
  const target = String(banner?.targetAction || banner?.targetCategory || "").toUpperCase();
  if (target.includes("PARTY_DECORATION")) return "./assets/products/prod_party_red_gold_crown_kit.webp";
  if (target.includes("PARTY_DISPOSABLES")) return "./assets/images/img_party_disposables.jpg";
  if (target.includes("PANDIT")) return "./assets/images/img_pandit_puja.jpg";
  if (target.includes("MANTRA")) return "./assets/images/img_brass_diya.jpg";
  return "./assets/images/img_kalash_thali.jpg";
}

export function discountPercent(price, mrp) {
  const p = Number(price) || 0;
  const m = Number(mrp) || 0;
  if (m <= p || m <= 0) return 0;
  return Math.round(((m - p) / m) * 100);
}

export function base64ToUint8(b64) {
  const bin = atob(b64);
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}

export const ORDER_STEPS = ["PLACED", "CONFIRMED", "PACKED", "SHIPPED", "OUT_FOR_DELIVERY", "DELIVERED"];

export const TIME_SLOTS = [
  "06:00 AM – 08:00 AM (Morning)",
  "08:30 AM – 11:00 AM (Shubh Morning)",
  "11:30 AM – 02:00 PM (Abhijit Muhurat)",
  "04:00 PM – 06:30 PM (Evening Sandhya)",
  "07:00 PM – 09:00 PM (Night Aarti)",
];
