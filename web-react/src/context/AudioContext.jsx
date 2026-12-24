import React, { createContext, useContext, useEffect, useRef, useState, useCallback } from "react";
import { db, doc, getDoc } from "../lib/firebase";
import { base64ToUint8, sanitizeAudioUrl } from "../lib/helpers";
import { useStore } from "./StoreContext";

const AudioContext = createContext(null);

export function AudioProvider({ children }) {
  const { mantras, showToast } = useStore();
  const audioRef = useRef(null);
  const blobCache = useRef(new Map());
  const loadSeq = useRef(0);

  const [state, setState] = useState({
    currentMantraId: null,
    title: "",
    deity: "",
    audioUrl: "",
    isPlaying: false,
    isBuffering: false,
    currentTime: 0,
    duration: 0,
    repeatMode: "OFF", // OFF | REPEAT_ONE | REPEAT_ALL
    backendLoopEnabled: false,
    targetPlayCount: 1,
    currentPlayCount: 0,
    error: "",
  });

  const stateRef = useRef(state);
  stateRef.current = state;

  useEffect(() => {
    const el = new Audio();
    el.preload = "metadata";
    audioRef.current = el;

    const onWaiting = () => setState((s) => ({ ...s, isBuffering: true }));
    const onPlaying = () => setState((s) => ({ ...s, isPlaying: true, isBuffering: false, error: "" }));
    const onPause = () => setState((s) => ({ ...s, isPlaying: false, isBuffering: false }));
    const onLoaded = () => setState((s) => ({ ...s, duration: Number.isFinite(el.duration) ? el.duration : 0 }));
    const onTime = () =>
      setState((s) => ({
        ...s,
        currentTime: el.currentTime || 0,
        duration: Number.isFinite(el.duration) && el.duration > 0 ? el.duration : s.duration,
      }));
    const onError = () =>
      setState((s) => ({
        ...s,
        isPlaying: false,
        isBuffering: false,
        error: "Unable to play this audio stream.",
      }));
    const onEnded = () => {
      const cur = stateRef.current;
      if (cur.backendLoopEnabled) {
        const infinite = cur.targetPlayCount === 0;
        const played = Math.max(1, cur.currentPlayCount);
        if (infinite || played < cur.targetPlayCount) {
          setState((s) => ({ ...s, currentPlayCount: played + 1 }));
          el.currentTime = 0;
          el.play().catch(() => {});
          return;
        }
        setState((s) => ({ ...s, isPlaying: false }));
        return;
      }
      if (cur.repeatMode === "REPEAT_ONE") {
        setState((s) => ({ ...s, currentPlayCount: Math.max(1, s.currentPlayCount) + 1 }));
        el.currentTime = 0;
        el.play().catch(() => {});
        return;
      }
      setState((s) => ({ ...s, isPlaying: false }));
    };

    el.addEventListener("waiting", onWaiting);
    el.addEventListener("playing", onPlaying);
    el.addEventListener("pause", onPause);
    el.addEventListener("loadedmetadata", onLoaded);
    el.addEventListener("timeupdate", onTime);
    el.addEventListener("error", onError);
    el.addEventListener("ended", onEnded);

    return () => {
      el.pause();
      el.removeEventListener("waiting", onWaiting);
      el.removeEventListener("playing", onPlaying);
      el.removeEventListener("pause", onPause);
      el.removeEventListener("loadedmetadata", onLoaded);
      el.removeEventListener("timeupdate", onTime);
      el.removeEventListener("error", onError);
      el.removeEventListener("ended", onEnded);
    };
  }, []);

  const resolveAudioUrl = useCallback(async (cleanUrl) => {
    if (!/^firestore-audio:\/\//i.test(cleanUrl)) return cleanUrl;
    if (blobCache.current.has(cleanUrl)) return blobCache.current.get(cleanUrl);
    const m = cleanUrl.match(/^firestore-audio:\/\/(mantraAudio|appSettings|appConfig)\/([a-zA-Z0-9_-]{3,110})(?:\?([^#]*))?$/i);
    if (!m) throw new Error("Invalid cloud audio link.");
    const [, colName, audioId, qs] = m;
    const params = new URLSearchParams(qs || "");
    let chunkCount = Math.max(0, parseInt(params.get("chunks") || "0", 10) || 0);
    let mime = params.get("mime") || "audio/mpeg";
    if (!chunkCount) {
      const metaSnap = await getDoc(doc(db, colName, `${audioId}_meta`));
      if (!metaSnap.exists()) throw new Error("Cloud audio metadata missing.");
      const meta = metaSnap.data() || {};
      chunkCount = Math.max(1, Number(meta.chunkCount || 0));
      mime = meta.contentType || mime;
    }
    const parts = new Array(chunkCount);
    for (let i = 0; i < chunkCount; i += 6) {
      const batch = [];
      for (let j = i; j < Math.min(chunkCount, i + 6); j++) batch.push(j);
      await Promise.all(
        batch.map(async (idx) => {
          const snap = await getDoc(doc(db, colName, `${audioId}_c${String(idx).padStart(3, "0")}`));
          if (!snap.exists()) throw new Error(`Missing audio part #${idx + 1}`);
          parts[idx] = base64ToUint8(String(snap.data()?.data || ""));
        })
      );
    }
    const blobUrl = URL.createObjectURL(new Blob(parts, { type: mime }));
    blobCache.current.set(cleanUrl, blobUrl);
    return blobUrl;
  }, []);

  const playOrToggle = useCallback(
    async (mantra) => {
      const el = audioRef.current;
      if (!el || !mantra) return;
      const cleanUrl = sanitizeAudioUrl(mantra.audioUrl);
      if (!cleanUrl) {
        showToast("No MP3/MPEG audio uploaded for this mantra yet. Upload from Admin Panel.", "info");
        return;
      }

      if (stateRef.current.currentMantraId === mantra.id && stateRef.current.audioUrl === cleanUrl && el.src) {
        if (el.paused) {
          el.play().catch(() => {});
        } else {
          el.pause();
        }
        return;
      }

      const seq = ++loadSeq.current;
      const loopEnabled = Boolean(mantra.loopEnabled);
      const targetPlayCount = loopEnabled ? Math.max(0, Math.min(1008, Number(mantra.loopCount ?? mantra.recommendedCount ?? 108))) : 1;

      setState({
        currentMantraId: mantra.id,
        title: mantra.title,
        deity: mantra.deity || "Vedic Devotion",
        audioUrl: cleanUrl,
        isPlaying: false,
        isBuffering: true,
        currentTime: 0,
        duration: 0,
        repeatMode: loopEnabled ? "REPEAT_ONE" : "OFF",
        backendLoopEnabled: loopEnabled,
        targetPlayCount,
        currentPlayCount: 1,
        error: "",
      });

      try {
        const playableUrl = await resolveAudioUrl(cleanUrl);
        if (seq !== loadSeq.current) return;
        el.src = playableUrl;
        el.currentTime = 0;
        await el.play();
      } catch (err) {
        if (seq !== loadSeq.current) return;
        setState((s) => ({
          ...s,
          isPlaying: false,
          isBuffering: false,
          error: err?.message || "Could not start playback.",
        }));
      }
    },
    [resolveAudioUrl, showToast]
  );

  const stop = useCallback(() => {
    const el = audioRef.current;
    if (el) {
      el.pause();
      el.src = "";
    }
    setState((s) => ({ ...s, currentMantraId: null, isPlaying: false, isBuffering: false, currentTime: 0, duration: 0 }));
  }, []);

  const cycleRepeat = useCallback(() => {
    setState((s) => ({
      ...s,
      backendLoopEnabled: false,
      repeatMode: s.repeatMode === "OFF" ? "REPEAT_ONE" : "OFF",
    }));
  }, []);

  const playNext = useCallback(() => {
    const playable = mantras.filter((m) => sanitizeAudioUrl(m.audioUrl));
    if (!playable.length) return;
    const idx = playable.findIndex((m) => m.id === stateRef.current.currentMantraId);
    const next = playable[(idx + 1) % playable.length];
    playOrToggle(next);
  }, [mantras, playOrToggle]);

  return (
    <AudioContext.Provider value={{ audioState: state, playOrToggle, stop, cycleRepeat, playNext }}>
      {children}
    </AudioContext.Provider>
  );
}

export function useAudio() {
  const ctx = useContext(AudioContext);
  if (!ctx) throw new Error("useAudio must be used inside AudioProvider");
  return ctx;
}
