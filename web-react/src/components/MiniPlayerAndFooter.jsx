import React from "react";
import { Mail, Pause, Phone, Play, Repeat, SkipForward, X } from "lucide-react";
import { useAudio } from "../context/AudioContext";
import { useStore } from "../context/StoreContext";
import { formatTimeSec } from "../lib/helpers";

export function MantraMiniPlayer({ onOpenMantras }) {
  const { audioState, playOrToggle, stop, cycleRepeat, playNext } = useAudio();
  const { mantras } = useStore();

  if (!audioState.currentMantraId) return null;

  const activeMantra = mantras.find((m) => m.id === audioState.currentMantraId);
  const pct =
    audioState.duration > 0 ? Math.min(100, Math.max(0, (audioState.currentTime / audioState.duration) * 100)) : 0;

  return (
    <div className="mini-player-bar" role="region" aria-label="Mantra audio player">
      <div className="mini-player-progress">
        <div className="mini-player-fill" style={{ width: `${pct}%` }} />
      </div>
      <div className="mini-player-inner">
        <button
          type="button"
          className="btn btn-saffron btn-sm"
          style={{ width: 38, height: 38, padding: 0, borderRadius: "50%", flexShrink: 0 }}
          onClick={() => activeMantra && playOrToggle(activeMantra)}
          aria-label={audioState.isPlaying ? "Pause mantra" : "Play mantra"}
        >
          {audioState.isPlaying ? <Pause size={17} /> : <Play size={17} />}
        </button>

        <div style={{ flex: 1, minWidth: 0, cursor: "pointer" }} onClick={onOpenMantras}>
          <div style={{ fontWeight: 700, fontSize: 13.5, whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" }}>
            {audioState.title}
          </div>
          <div style={{ fontSize: 11, opacity: 0.85 }}>
            {audioState.error
              ? audioState.error
              : audioState.isBuffering
              ? "Loading MP3 audio..."
              : audioState.duration > 0
              ? `${formatTimeSec(audioState.currentTime)} / ${formatTimeSec(audioState.duration)} • ${audioState.deity}`
              : audioState.deity}
          </div>
        </div>

        <button
          type="button"
          className="icon-action-btn"
          style={{ color: audioState.repeatMode === "REPEAT_ONE" || audioState.backendLoopEnabled ? "var(--saffron)" : "#fff", minWidth: 36, minHeight: 36 }}
          onClick={cycleRepeat}
          aria-label="Toggle loop"
          title="Loop"
        >
          <Repeat size={18} />
        </button>
        <button
          type="button"
          className="icon-action-btn"
          style={{ color: "#fff", minWidth: 36, minHeight: 36 }}
          onClick={playNext}
          aria-label="Next mantra"
        >
          <SkipForward size={18} />
        </button>
        <button
          type="button"
          className="icon-action-btn"
          style={{ color: "#fff", minWidth: 36, minHeight: 36 }}
          onClick={stop}
          aria-label="Close player"
        >
          <X size={18} />
        </button>
      </div>
    </div>
  );
}

export function DesktopFooter({ onNavigate }) {
  const { storeSettings } = useStore();

  return (
    <footer className="site-footer">
      <div className="container">
        <div className="footer-grid">
          <div>
            <div style={{ display: "flex", alignItems: "center", gap: 10, marginBottom: 12 }}>
              <div style={{ background: "#fff", padding: "4px 8px", borderRadius: 10 }}>
                <img src="./assets/images/img_brand_logo.png" alt="The Spiritual Shop" style={{ height: 34 }} />
              </div>
              <div>
                <div className="font-display" style={{ fontWeight: 700, fontSize: 17, color: "#fff" }}>
                  {storeSettings.storeName || "The Spiritual Shop"}
                </div>
                <div className="font-devanagari" style={{ fontSize: 11.5, opacity: 0.8 }}>
                  {storeSettings.tagline}
                </div>
              </div>
            </div>
            <p style={{ fontSize: 13, lineHeight: 1.6, opacity: 0.82, maxWidth: 320, margin: 0 }}>
              Authentic brass puja essentials, Rudraksha, spiritual gifts, celebration decor, party disposables,
              verified Pandit Ji booking &amp; devotional Mantras — live-synced with our mobile app.
            </p>
          </div>

          <div>
            <h4 className="font-display" style={{ color: "var(--saffron)", margin: "0 0 10px", fontSize: 14 }}>
              Shop Categories
            </h4>
            <button type="button" className="footer-link" onClick={() => onNavigate("shop", "PUJA_SAMAGRI")}>Puja Samagri</button>
            <button type="button" className="footer-link" onClick={() => onNavigate("shop", "SPIRITUAL_PRODUCTS")}>Spiritual Products</button>
            <button type="button" className="footer-link" onClick={() => onNavigate("shop", "SPIRITUAL_GIFTS")}>Spiritual Gifts</button>
            <button type="button" className="footer-link" onClick={() => onNavigate("shop", "PARTY_DECORATION")}>Birthday &amp; Party Decor</button>
            <button type="button" className="footer-link" onClick={() => onNavigate("shop", "PARTY_DISPOSABLES")}>Party Disposables</button>
          </div>

          <div>
            <h4 className="font-display" style={{ color: "var(--saffron)", margin: "0 0 10px", fontSize: 14 }}>
              Sacred Services
            </h4>
            <button type="button" className="footer-link" onClick={() => onNavigate("pandits")}>Book Pandit Ji</button>
            <button type="button" className="footer-link" onClick={() => onNavigate("pujas")}>Puja &amp; Katha Packages</button>
            <button type="button" className="footer-link" onClick={() => onNavigate("consultancy")}>Astrology &amp; Vastu</button>
            <button type="button" className="footer-link" onClick={() => onNavigate("mantras")}>Sacred Mantras &amp; MP3</button>
          </div>

          <div>
            <h4 className="font-display" style={{ color: "var(--saffron)", margin: "0 0 10px", fontSize: 14 }}>
              Customer Support
            </h4>
            <div style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 13, opacity: 0.85, marginBottom: 8 }}>
              <Phone size={15} />
              <span>{storeSettings.supportPhone || "+91 98110 10808"}</span>
            </div>
            <div style={{ display: "flex", alignItems: "center", gap: 8, fontSize: 13, opacity: 0.85, marginBottom: 12 }}>
              <Mail size={15} />
              <span>{storeSettings.supportEmail || "bajaokirtan@gmail.com"}</span>
            </div>
            <div style={{ fontSize: 12, opacity: 0.72 }}>
              Free Pan-India delivery on orders above ₹{storeSettings.freeDeliveryThreshold || 999}.
            </div>
          </div>
        </div>

        <div className="footer-bottom">
          <span>© {new Date().getFullYear()} {storeSettings.storeName || "The Spiritual Shop"}. All rights reserved.</span>
          <span>Live synced with Android App &amp; Admin Panel</span>
        </div>
      </div>
    </footer>
  );
}

export function ToastRoot() {
  const { toasts } = useStore();
  if (!toasts.length) return null;
  return (
    <div className="toast-root" aria-live="polite">
      {toasts.map((t) => (
        <div key={t.id} className={`toast-item ${t.type}`}>
          {t.message}
        </div>
      ))}
    </div>
  );
}
