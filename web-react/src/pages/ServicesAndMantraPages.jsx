import React, { useMemo, useState } from "react";
import {
  BookOpen,
  Flame,
  Pause,
  Play,
  Repeat,
  RotateCcw,
  Sparkles,
  Users,
  Volume2,
} from "lucide-react";
import { useStore } from "../context/StoreContext";
import { useAudio } from "../context/AudioContext";
import { sanitizeAudioUrl } from "../lib/helpers";
import { PanditCard, ServiceCard } from "../components/Cards";

export function PanditsPage({ onOpenBooking }) {
  const { pandits } = useStore();
  const [cityFilter, setCityFilter] = useState("ALL");

  const cities = useMemo(() => {
    const set = new Set(pandits.map((p) => String(p.city || "").trim()).filter(Boolean));
    return ["ALL", ...Array.from(set)];
  }, [pandits]);

  const filtered = useMemo(
    () =>
      cityFilter === "ALL"
        ? pandits
        : pandits.filter((p) => String(p.city || "").trim() === cityFilter),
    [pandits, cityFilter]
  );

  return (
    <div className="container">
      <div className="page-header-box">
        <h1>Book Verified Pandit Ji</h1>
        <p>
          Experienced Vedic acharyas synced live with the Pandit Ji app — book with or without pure samagri kits.
        </p>
      </div>

      {cities.length > 2 && (
        <div className="chip-row" style={{ marginBottom: 16 }}>
          {cities.map((c) => (
            <button
              key={c}
              type="button"
              className={`filter-chip ${cityFilter === c ? "active" : ""}`}
              onClick={() => setCityFilter(c)}
            >
              {c === "ALL" ? "All Cities" : c}
            </button>
          ))}
        </div>
      )}

      {filtered.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon"><Users size={24} /></div>
          <h3 className="font-display" style={{ margin: "0 0 6px", color: "var(--maroon)" }}>
            No Pandits Found
          </h3>
          <p className="text-muted" style={{ margin: 0, fontSize: 13 }}>
            Try selecting All Cities to view all available acharyas.
          </p>
        </div>
      ) : (
        <div className="services-grid">
          {filtered.map((p) => (
            <PanditCard
              key={p.id}
              pandit={p}
              onBook={(pandit) => onOpenBooking({ kind: "pandit", item: pandit })}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export function PujasPage({ onOpenBooking }) {
  const { pujaServices } = useStore();
  return (
    <div className="container">
      <div className="page-header-box">
        <h1>Puja &amp; Katha Packages</h1>
        <p>Complete Vedic ceremony arrangements including Satyanarayan Katha, Griha Pravesh, Rudrabhishek &amp; Hawan.</p>
      </div>
      {pujaServices.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon"><Flame size={24} /></div>
          <p className="text-muted" style={{ margin: 0, fontSize: 13 }}>No puja packages available right now.</p>
        </div>
      ) : (
        <div className="services-grid">
          {pujaServices.map((s) => (
            <ServiceCard
              key={s.id}
              service={s}
              kind="puja"
              onBook={(svc) => onOpenBooking({ kind: "puja", item: svc })}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export function ConsultancyPage({ onOpenBooking }) {
  const { consultancyServices } = useStore();
  return (
    <div className="container">
      <div className="page-header-box">
        <h1>Expert Spiritual Consultancy</h1>
        <p>Connect by phone, video call, or detailed report for Astrology, Vastu Shastra, Kundli &amp; Numerology.</p>
      </div>
      {consultancyServices.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon"><Sparkles size={24} /></div>
          <p className="text-muted" style={{ margin: 0, fontSize: 13 }}>No consultancy sessions available right now.</p>
        </div>
      ) : (
        <div className="services-grid">
          {consultancyServices.map((c) => (
            <ServiceCard
              key={c.id}
              service={c}
              kind="consultancy"
              onBook={(svc) => onOpenBooking({ kind: "consultancy", item: svc })}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export function MantrasPage() {
  const { mantras } = useStore();
  const { audioState, playOrToggle } = useAudio();
  const [catFilter, setCatFilter] = useState("ALL");
  const [jaapCounts, setJaapCounts] = useState({});

  const categories = useMemo(() => {
    const set = new Set(mantras.map((m) => String(m.category || "Daily Chants").trim()));
    return ["ALL", ...Array.from(set)];
  }, [mantras]);

  const filtered = useMemo(
    () =>
      catFilter === "ALL"
        ? mantras
        : mantras.filter((m) => String(m.category || "Daily Chants").trim() === catFilter),
    [mantras, catFilter]
  );

  const incrementJaap = (mantraId, target) => {
    setJaapCounts((prev) => {
      const cur = prev[mantraId] || 0;
      const next = cur >= target ? 1 : cur + 1;
      return { ...prev, [mantraId]: next };
    });
  };

  const resetJaap = (mantraId) => {
    setJaapCounts((prev) => ({ ...prev, [mantraId]: 0 }));
  };

  return (
    <div className="container">
      <div className="page-header-box">
        <h1>Sacred Mantras &amp; MP3 Chants</h1>
        <p>
          Read, chant with an interactive 108 Jaap counter, and listen to MP3/MPEG audio synced live from the Admin Panel.
        </p>
      </div>

      {categories.length > 2 && (
        <div className="chip-row" style={{ marginBottom: 16 }}>
          {categories.map((cat) => (
            <button
              key={cat}
              type="button"
              className={`filter-chip ${catFilter === cat ? "active" : ""}`}
              onClick={() => setCatFilter(cat)}
            >
              {cat === "ALL" ? "All Mantras" : cat}
            </button>
          ))}
        </div>
      )}

      {filtered.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon"><BookOpen size={24} /></div>
          <p className="text-muted" style={{ margin: 0, fontSize: 13 }}>No mantras in this category yet.</p>
        </div>
      ) : (
        <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(310px, 1fr))", gap: 16 }}>
          {filtered.map((m) => {
            const hasAudio = Boolean(sanitizeAudioUrl(m.audioUrl));
            const isActive = audioState.currentMantraId === m.id;
            const isPlaying = isActive && audioState.isPlaying;
            const target = Math.max(1, Number(m.recommendedCount || 108));
            const count = jaapCounts[m.id] || 0;
            const showText = m.showText !== false;

            return (
              <article key={m.id} className="mantra-card">
                <div className="flex-between" style={{ alignItems: "flex-start" }}>
                  <div style={{ minWidth: 0 }}>
                    <h3 className="font-display" style={{ margin: 0, fontSize: 15.5, color: "var(--maroon)" }}>
                      {m.title}
                    </h3>
                    <div style={{ fontSize: 11.5, color: "var(--muted)", marginTop: 2 }}>
                      {m.deity} • {m.bestTime || "Morning & Evening"}
                    </div>
                  </div>
                  <span className="status-pill">{m.category || "Daily Chants"}</span>
                </div>

                {showText && m.sanskritText ? (
                  <div className="mantra-sanskrit">{m.sanskritText}</div>
                ) : (
                  <div
                    style={{
                      background: "var(--cream)",
                      borderRadius: 12,
                      padding: "10px 12px",
                      fontSize: 12,
                      color: "var(--muted)",
                      display: "flex",
                      alignItems: "center",
                      gap: 8,
                    }}
                  >
                    <Volume2 size={15} color="var(--saffron)" />
                    <span>Audio-focused chant mode enabled from backend.</span>
                  </div>
                )}

                {showText && m.transliteration && (
                  <div style={{ fontSize: 12.5, color: "var(--dark)", fontStyle: "italic" }}>
                    {m.transliteration}
                  </div>
                )}

                {showText && m.meaning && (
                  <div style={{ fontSize: 12.5, color: "var(--muted)", lineHeight: 1.45 }}>
                    <strong style={{ color: "var(--maroon)" }}>Meaning: </strong>
                    {m.meaning}
                  </div>
                )}

                {m.loopEnabled && (
                  <div style={{ display: "inline-flex", alignItems: "center", gap: 5, fontSize: 11.5, color: "var(--saffron-dark)", fontWeight: 600 }}>
                    <Repeat size={13} />
                    <span>
                      Auto-loop: {m.loopCount === 0 ? "Continuous" : `${m.loopCount}x chants`}
                    </span>
                  </div>
                )}

                <div style={{ display: "flex", flexWrap: "wrap", gap: 8, marginTop: "auto", paddingTop: 6 }}>
                  <button
                    type="button"
                    className={`btn ${isPlaying ? "btn-saffron" : "btn-primary"} btn-sm`}
                    style={{ flex: 1, minWidth: 120 }}
                    onClick={() => playOrToggle(m)}
                  >
                    {isPlaying ? <Pause size={15} /> : <Play size={15} />}
                    <span>
                      {isPlaying
                        ? "Pause Audio"
                        : hasAudio
                        ? "Play MP3"
                        : "Audio Coming Soon"}
                    </span>
                  </button>

                  <button
                    type="button"
                    className="btn btn-outline-saffron btn-sm"
                    onClick={() => incrementJaap(m.id, target)}
                  >
                    <span>Jaap: {count}/{target}</span>
                  </button>

                  {count > 0 && (
                    <button
                      type="button"
                      className="btn btn-ghost btn-sm"
                      style={{ padding: "0 8px" }}
                      onClick={() => resetJaap(m.id)}
                      aria-label="Reset Jaap counter"
                      title="Reset counter"
                    >
                      <RotateCcw size={14} />
                    </button>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
}
