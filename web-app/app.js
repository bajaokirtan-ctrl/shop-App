(function () {
  "use strict";

  // ==================== SAFE DOM & FORMAT HELPERS ====================
  function el(tag, props, ...children) {
    const node = document.createElement(tag);
    for (const [k, v] of Object.entries(props || {})) {
      if (v === null || v === undefined || v === false) continue;
      if (k === "className") node.className = v;
      else if (k === "style" && typeof v === "object") Object.assign(node.style, v);
      else if (k.startsWith("on") && typeof v === "function") node.addEventListener(k.slice(2).toLowerCase(), v);
      else if (k === "checked" || k === "disabled" || k === "selected" || k === "required" || k === "readOnly") {
        node[k] = Boolean(v);
      } else if (k === "value") {
        node.value = v;
      } else {
        node.setAttribute(k, String(v));
      }
    }
    for (const child of children.flat(Infinity)) {
      if (child === null || child === undefined || child === false) continue;
      if (child instanceof Node) node.appendChild(child);
      else node.appendChild(document.createTextNode(String(child)));
    }
    return node;
  }

  function clearEl(node) {
    while (node && node.firstChild) node.removeChild(node.firstChild);
  }

  function sanitizeImageUrl(raw) {
    if (typeof raw !== "string") return "";
    const t = raw.trim();
    if (!t) return "";
    if (/^https?:\/\//i.test(t)) return t;
    if (/^\.\/assets\/products\/[a-z0-9_]+\.(webp|jpg|jpeg|png)$/i.test(t)) return t;
    if (/^data:image\/(png|jpeg|jpg|webp);base64,[A-Za-z0-9+/=]+$/i.test(t)) return t;
    return "";
  }

  function sanitizeAudioUrl(raw) {
    if (typeof raw !== "string") return "";
    const t = raw.trim();
    if (!t) return "";
    if (/^https?:\/\//i.test(t)) return t;
    if (/^firestore-audio:\/\/(mantraAudio|appSettings|appConfig)\/[a-zA-Z0-9_-]{3,110}(\?[a-zA-Z0-9_=&./%+-]*)?$/i.test(t)) {
      return t;
    }
    if (/^data:audio\/[a-z0-9.+-]+;base64,[A-Za-z0-9+/=\s]+$/i.test(t)) return t.replace(/\s+/g, "");
    if (/^data:video\/(mpeg|mpg);base64,[A-Za-z0-9+/=\s]+$/i.test(t)) {
      const commaIdx = t.indexOf(",");
      return "data:audio/mpeg;base64," + t.slice(commaIdx + 1).replace(/\s+/g, "");
    }
    return "";
  }

  function formatInr(amount) {
    return "\u20B9" + Math.round(Number(amount) || 0).toLocaleString("en-IN");
  }

  function formatTimeSec(sec) {
    if (!Number.isFinite(sec) || sec <= 0) return "00:00";
    const s = Math.floor(sec);
    const m = Math.floor(s / 60);
    const r = s % 60;
    return `${String(m).padStart(2, "0")}:${String(r).padStart(2, "0")}`;
  }

  function todayIsoDate() {
    const d = new Date();
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, "0");
    const day = String(d.getDate()).padStart(2, "0");
    return `${y}-${m}-${day}`;
  }

  function showToast(msg, type = "info") {
    const root = document.getElementById("toast-root");
    if (!root) return;
    const toast = el("div", { className: `toast ${type}` }, msg);
    root.appendChild(toast);
    setTimeout(() => {
      toast.style.opacity = "0";
      toast.style.transition = "opacity 0.25s";
      setTimeout(() => toast.remove(), 260);
    }, 3200);
  }

  const ORDER_STEPS = ["PLACED", "CONFIRMED", "PACKED", "SHIPPED", "OUT_FOR_DELIVERY", "DELIVERED"];
  const TIME_SLOTS = [
    "06:00 AM – 08:00 AM (Brahma / Morning)",
    "08:30 AM – 11:00 AM (Shubh Morning)",
    "11:30 AM – 02:00 PM (Abhijit Muhurat)",
    "04:00 PM – 06:30 PM (Evening Sandhya)",
    "07:00 PM – 09:00 PM (Night Aarti)"
  ];

  // ==================== STATE ====================
  const DEFAULTS = window.__TSS_DEFAULTS__ || {
    categories: [], banners: [], products: [], pandits: [],
    pujaServices: [], consultancyServices: [], mantras: [], storeSettings: {}
  };

  function loadLocalJson(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  function saveLocalJson(key, val) {
    try { localStorage.setItem(key, JSON.stringify(val)); } catch {}
  }

  const state = {
    firebaseReady: false,
    liveConnected: false,
    user: null,
    db: null,
    auth: null,
    activePage: "home", // home | shop | pandits | pujas | consultancy | mantras | wishlist | account | pandit_portal
    accountTab: "orders", // orders | pandit | puja | consultancy
    searchQuery: "",
    shopCategory: "ALL",
    shopSort: "featured",
    panditCity: "ALL",
    mantraCategory: "ALL",
    heroIndex: 0,

    storeSettings: { ...DEFAULTS.storeSettings },
    rawLive: {
      products: [], banners: [], categories: [], pandits: [],
      pujaServices: [], consultancyServices: [], mantras: []
    },
    products: [...DEFAULTS.products],
    banners: [...DEFAULTS.banners],
    categories: [...DEFAULTS.categories],
    pandits: [...DEFAULTS.pandits],
    pujaServices: [...DEFAULTS.pujaServices],
    consultancyServices: [...DEFAULTS.consultancyServices],
    mantras: [...DEFAULTS.mantras],
    coupons: [],

    cart: loadLocalJson("tss_web_cart_v1", []), // [{ productId, quantity }]
    wishlist: new Set(loadLocalJson("tss_web_wish_v1", [])),
    appliedCoupon: null,

    orders: [],
    panditBookings: [],
    pujaBookings: [],
    consultancyBookings: [],
    notifications: [],
    myPanditApp: null,
    panditIncomingBookings: [],
    knownIncomingIds: new Set(),
    showPanditRegForm: false,

    userUnsubs: []
  };

  // ==================== PERSISTENT HTML5 MP3 AUDIO CONTROLLER ====================
  const audioEl = new Audio();
  audioEl.preload = "metadata";
  audioEl.loop = false;

  const audioState = {
    currentMantraId: null,
    title: "",
    deity: "",
    audioUrl: "",
    isPlaying: false,
    isBuffering: false,
    repeatMode: "OFF", // OFF | REPEAT_ALL | REPEAT_ONE
    backendLoopEnabled: false,
    targetPlayCount: 1,
    currentPlayCount: 0,
    isShuffleEnabled: false,
    queueIds: loadLocalJson("tss_web_mantra_queue_v1", []),
    currentTime: 0,
    duration: 0,
    error: ""
  };

  function getAudioCountLabel(forMantra = null) {
    if (forMantra && forMantra.id !== audioState.currentMantraId) {
      if (forMantra.loopEnabled && Number(forMantra.loopCount) === 0) return "Loop ∞";
      if (forMantra.loopEnabled && Number(forMantra.loopCount) > 1) return `Loop ${Number(forMantra.loopCount)}×`;
      return "1× Play";
    }
    if (audioState.backendLoopEnabled && audioState.targetPlayCount === 0) {
      return audioState.currentPlayCount > 0 ? `Loop ∞ • #${audioState.currentPlayCount}` : "Loop ∞";
    }
    if (audioState.backendLoopEnabled && audioState.targetPlayCount > 1) {
      return `Count ${Math.max(1, audioState.currentPlayCount)} / ${audioState.targetPlayCount}`;
    }
    if (audioState.repeatMode === "REPEAT_ONE") {
      return audioState.currentPlayCount > 1 ? `Repeat 1 • #${audioState.currentPlayCount}` : "Repeat One";
    }
    if (audioState.repeatMode === "REPEAT_ALL") return "Repeat All";
    return "1× Play";
  }

  function getPlayableMantras() {
    return state.mantras.filter((m) => sanitizeAudioUrl(m.audioUrl));
  }

  function getQueuedMantras() {
    const byId = new Map(getPlayableMantras().map((m) => [m.id, m]));
    return (audioState.queueIds || []).map((id) => byId.get(id)).filter(Boolean);
  }

  function getActivePlaybackList() {
    const q = getQueuedMantras();
    return q.length ? q : getPlayableMantras();
  }

  function persistMantraQueue() {
    saveLocalJson("tss_web_mantra_queue_v1", audioState.queueIds);
  }

  function toggleQueueMantra(mantra) {
    if (!mantra || !sanitizeAudioUrl(mantra.audioUrl)) {
      showToast("Only Mantras with MP3 audio can be added to playlist queue.", "error");
      return;
    }
    const idx = audioState.queueIds.indexOf(mantra.id);
    if (idx >= 0) {
      audioState.queueIds.splice(idx, 1);
      showToast(`Removed "${mantra.title}" from Playlist Queue`, "info");
    } else {
      audioState.queueIds.push(mantra.id);
      showToast(`Added "${mantra.title}" to Playlist Queue (${audioState.queueIds.length})`, "success");
    }
    persistMantraQueue();
    render();
  }

  function moveQueueItem(index, delta) {
    const target = index + delta;
    if (target < 0 || target >= audioState.queueIds.length) return;
    const copy = [...audioState.queueIds];
    const [moved] = copy.splice(index, 1);
    copy.splice(target, 0, moved);
    audioState.queueIds = copy;
    persistMantraQueue();
    openPlaylistQueueDrawer();
    render();
  }

  function clearMantraQueue() {
    audioState.queueIds = [];
    persistMantraQueue();
    showToast("Playlist queue cleared", "info");
    render();
  }

  function queueAllPlayableMantras() {
    audioState.queueIds = getPlayableMantras().map((m) => m.id);
    persistMantraQueue();
    showToast(`Queued all ${audioState.queueIds.length} MP3 tracks!`, "success");
    render();
  }

  function updateAudioTimeDomOnly() {
    const pct = audioState.duration > 0 ? Math.min(100, Math.max(0, (audioState.currentTime / audioState.duration) * 100)) : 0;
    const fill = document.getElementById("footer-audio-fill");
    if (fill) fill.style.width = `${pct}%`;
    const footerTime = document.getElementById("footer-audio-time");
    if (footerTime && !audioState.isBuffering && !audioState.error) {
      footerTime.textContent = audioState.duration > 0
        ? `${formatTimeSec(audioState.currentTime)} / ${formatTimeSec(audioState.duration)} • ${getAudioCountLabel()}`
        : `${audioState.deity || "Audio Player"} • ${getAudioCountLabel()}`;
    }
    const deckRange = document.getElementById("deck-mp3-range");
    if (deckRange && document.activeElement !== deckRange && audioState.duration > 0) {
      deckRange.value = String(Math.round(pct * 10));
    }
    const deckCur = document.getElementById("deck-mp3-cur");
    if (deckCur) deckCur.textContent = formatTimeSec(audioState.currentTime);
    const deckTot = document.getElementById("deck-mp3-tot");
    if (deckTot && audioState.duration > 0) deckTot.textContent = formatTimeSec(audioState.duration);
  }

  audioEl.addEventListener("waiting", () => {
    audioState.isBuffering = true;
    render();
  });
  audioEl.addEventListener("playing", () => {
    audioState.isBuffering = false;
    audioState.isPlaying = true;
    audioState.error = "";
    render();
  });
  audioEl.addEventListener("pause", () => {
    audioState.isPlaying = false;
    audioState.isBuffering = false;
    render();
  });
  audioEl.addEventListener("loadedmetadata", () => {
    audioState.duration = Number.isFinite(audioEl.duration) ? audioEl.duration : 0;
    updateAudioTimeDomOnly();
  });
  audioEl.addEventListener("timeupdate", () => {
    audioState.currentTime = audioEl.currentTime || 0;
    if (Number.isFinite(audioEl.duration) && audioEl.duration > 0) {
      audioState.duration = audioEl.duration;
    }
    updateAudioTimeDomOnly();
  });
  audioEl.addEventListener("ended", () => {
    // 1) Backend-managed per-mantra loop & repeat count
    if (audioState.backendLoopEnabled) {
      const infiniteLoop = audioState.targetPlayCount === 0;
      const playedSoFar = Math.max(1, audioState.currentPlayCount);
      if (infiniteLoop || playedSoFar < audioState.targetPlayCount) {
        audioState.currentPlayCount = playedSoFar + 1;
        audioEl.currentTime = 0;
        audioEl.play().catch(() => {});
        render();
        return;
      }
      audioState.isPlaying = false;
      render();
      return;
    }

    // 2) Manual Repeat One
    if (audioState.repeatMode === "REPEAT_ONE") {
      audioState.currentPlayCount = Math.max(1, audioState.currentPlayCount) + 1;
      audioEl.currentTime = 0;
      audioEl.play().catch(() => {});
      render();
      return;
    }

    // 3) Single-play (Loop OFF)
    if (audioState.repeatMode === "OFF") {
      audioState.isPlaying = false;
      render();
      return;
    }

    const tracks = getActivePlaybackList();
    if (!tracks.length) {
      audioState.isPlaying = false;
      render();
      return;
    }
    if (audioState.isShuffleEnabled && tracks.length > 1) {
      const others = tracks.filter((t) => t.id !== audioState.currentMantraId);
      const next = others[Math.floor(Math.random() * others.length)] || tracks[0];
      playOrToggleMantra(next);
      return;
    }
    const idx = tracks.findIndex((m) => m.id === audioState.currentMantraId);
    const hasNext = idx >= 0 && idx + 1 < tracks.length;
    if (hasNext) {
      playOrToggleMantra(tracks[idx + 1]);
    } else if (audioState.repeatMode === "REPEAT_ALL") {
      playOrToggleMantra(tracks[0]);
    } else {
      audioState.isPlaying = false;
      render();
    }
  });
  audioEl.addEventListener("error", () => {
    audioState.isPlaying = false;
    audioState.isBuffering = false;
    audioState.error = "Unable to stream MP3 / MPEG audio. Please check the uploaded file link.";
    render();
  });

  const resolvedCloudAudioBlobs = new Map();
  let audioLoadRequestSeq = 0;

  function base64ToUint8(b64) {
    const bin = atob(b64);
    const out = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
    return out;
  }

  async function resolvePlayableAudioUrl(cleanUrl) {
    if (!/^firestore-audio:\/\//i.test(cleanUrl)) return cleanUrl;
    if (resolvedCloudAudioBlobs.has(cleanUrl)) return resolvedCloudAudioBlobs.get(cleanUrl);
    if (!state.db || !fb.doc || !fb.getDoc) {
      throw new Error("Connecting to Cloud Audio... please try again in a moment.");
    }
    const m = cleanUrl.match(/^firestore-audio:\/\/(mantraAudio|appSettings|appConfig)\/([a-zA-Z0-9_-]{3,110})(?:\?([^#]*))?$/i);
    if (!m) throw new Error("Invalid cloud audio link.");
    const colName = m[1];
    const audioId = m[2];
    const params = new URLSearchParams(m[3] || "");
    let chunkCount = Math.max(0, parseInt(params.get("chunks") || "0", 10) || 0);
    let mime = params.get("mime") || "audio/mpeg";
    if (!chunkCount) {
      const metaSnap = await fb.getDoc(fb.doc(state.db, colName, `${audioId}_meta`));
      if (!metaSnap.exists()) throw new Error("Cloud audio metadata not found.");
      const meta = metaSnap.data() || {};
      chunkCount = Math.max(1, Number(meta.chunkCount || 0));
      mime = meta.contentType || mime;
    }
    const byteParts = new Array(chunkCount);
    const batchSize = 6;
    for (let start = 0; start < chunkCount; start += batchSize) {
      const indices = [];
      for (let i = start; i < Math.min(chunkCount, start + batchSize); i++) indices.push(i);
      await Promise.all(indices.map(async (idx) => {
        const chunkId = `${audioId}_c${String(idx).padStart(3, "0")}`;
        const snap = await fb.getDoc(fb.doc(state.db, colName, chunkId));
        if (!snap.exists()) throw new Error(`Missing audio part #${idx + 1}`);
        byteParts[idx] = base64ToUint8(String(snap.data()?.data || ""));
      }));
    }
    const blobUrl = URL.createObjectURL(new Blob(byteParts, { type: mime }));
    resolvedCloudAudioBlobs.set(cleanUrl, blobUrl);
    return blobUrl;
  }

  function playOrToggleMantra(mantra) {
    if (!mantra) return;
    const cleanUrl = sanitizeAudioUrl(mantra.audioUrl);
    if (!cleanUrl) {
      showToast("No MP3 / MPEG audio uploaded for this mantra yet. Upload from Admin Panel to play live.", "error");
      return;
    }
    if (audioState.currentMantraId === mantra.id && audioState.audioUrl === cleanUrl && audioEl.src) {
      if (audioEl.paused) {
        const atEnd = audioEl.ended || (audioState.duration > 0 && audioEl.currentTime >= audioState.duration - 0.35);
        if (atEnd) {
          audioEl.currentTime = 0;
          audioState.currentPlayCount = 1;
        }
        audioState.isBuffering = true;
        audioEl.play().catch(() => {
          audioState.isBuffering = false;
          audioState.error = "Tap Play again to start audio playback.";
          render();
        });
      } else {
        audioEl.pause();
      }
      render();
      return;
    }

    const reqId = ++audioLoadRequestSeq;
    const backendLoop = Boolean(mantra.loopEnabled);
    const backendTarget = backendLoop
      ? Math.max(0, Math.min(1008, Number(mantra.loopCount ?? mantra.recommendedCount ?? 108)))
      : 1;
    audioState.currentMantraId = mantra.id;
    audioState.title = mantra.title;
    audioState.deity = mantra.deity || "Vedic Devotion";
    audioState.audioUrl = cleanUrl;
    audioState.backendLoopEnabled = backendLoop;
    audioState.targetPlayCount = backendTarget;
    audioState.currentPlayCount = 1;
    audioState.repeatMode = backendLoop
      ? "REPEAT_ONE"
      : (getQueuedMantras().length && audioState.repeatMode === "REPEAT_ALL" ? "REPEAT_ALL" : "OFF");
    audioState.currentTime = 0;
    audioState.duration = 0;
    audioState.error = "";
    audioState.isBuffering = true;
    // Keep native HTMLAudioElement loop off so the 'ended' event counts every repeat accurately
    audioEl.loop = false;
    audioEl.pause();
    render();

    const startWithResolvedSrc = (resolvedSrc) => {
      if (reqId !== audioLoadRequestSeq) return;
      audioEl.src = resolvedSrc;
      audioEl.load();
      audioEl.play().catch(() => {
        if (reqId !== audioLoadRequestSeq) return;
        audioState.isBuffering = false;
        audioState.error = "Browser blocked autoplay — click Play to listen.";
        render();
      });
    };

    if (/^firestore-audio:\/\//i.test(cleanUrl)) {
      resolvePlayableAudioUrl(cleanUrl)
        .then(startWithResolvedSrc)
        .catch((err) => {
          if (reqId !== audioLoadRequestSeq) return;
          audioState.isBuffering = false;
          audioState.isPlaying = false;
          audioState.error = err?.message || "Unable to load cloud audio.";
          render();
        });
    } else {
      startWithResolvedSrc(cleanUrl);
    }
  }

  function playNextMantra() {
    const tracks = getActivePlaybackList();
    if (!tracks.length) return;
    if (audioState.isShuffleEnabled && tracks.length > 1) {
      const others = tracks.filter((t) => t.id !== audioState.currentMantraId);
      playOrToggleMantra(others[Math.floor(Math.random() * others.length)] || tracks[0]);
      return;
    }
    const idx = tracks.findIndex((m) => m.id === audioState.currentMantraId);
    playOrToggleMantra(tracks[(idx + 1) % tracks.length]);
  }

  function playPrevMantra() {
    const tracks = getActivePlaybackList();
    if (!tracks.length) return;
    const idx = tracks.findIndex((m) => m.id === audioState.currentMantraId);
    const prevIdx = idx <= 0 ? tracks.length - 1 : idx - 1;
    playOrToggleMantra(tracks[prevIdx]);
  }

  function seekAudioBy(deltaSec) {
    if (!audioState.duration) return;
    audioEl.currentTime = Math.max(0, Math.min(audioState.duration, (audioEl.currentTime || 0) + deltaSec));
    audioState.currentTime = audioEl.currentTime;
    updateAudioTimeDomOnly();
  }

  function cycleRepeatMode() {
    const order = ["OFF", "REPEAT_ALL", "REPEAT_ONE"];
    const next = order[(order.indexOf(audioState.repeatMode) + 1) % order.length];
    audioState.repeatMode = next;
    if (next === "OFF") {
      audioState.backendLoopEnabled = false;
      audioState.targetPlayCount = 1;
    } else if (next === "REPEAT_ALL") {
      audioState.backendLoopEnabled = false;
    }
    audioEl.loop = false;
    const label = next === "REPEAT_ONE" ? "Repeat One (Loop Track)" : next === "REPEAT_ALL" ? "Repeat All (Loop Playlist)" : "Repeat Off";
    showToast(label, "info");
    render();
  }

  function toggleShuffle() {
    audioState.isShuffleEnabled = !audioState.isShuffleEnabled;
    showToast(audioState.isShuffleEnabled ? "Shuffle ON" : "Shuffle OFF", "info");
    render();
  }

  function getRepeatBadgeIcon() {
    if (audioState.repeatMode === "REPEAT_ONE") return "🔂";
    if (audioState.repeatMode === "REPEAT_ALL") return "🔁";
    return "↻";
  }

  function getRepeatTooltip() {
    if (audioState.repeatMode === "REPEAT_ONE") return "Repeat One (Active)";
    if (audioState.repeatMode === "REPEAT_ALL") return "Repeat All (Active)";
    return "Repeat Off (Click to cycle)";
  }

  function stopAudio() {
    audioEl.pause();
    audioEl.removeAttribute("src");
    audioEl.load();
    audioState.currentMantraId = null;
    audioState.title = "";
    audioState.deity = "";
    audioState.audioUrl = "";
    audioState.isPlaying = false;
    audioState.isBuffering = false;
    audioState.backendLoopEnabled = false;
    audioState.targetPlayCount = 1;
    audioState.currentPlayCount = 0;
    audioState.currentTime = 0;
    audioState.duration = 0;
    audioState.error = "";
    render();
  }

  function syncAudioWithLiveMantras() {
    if (!audioState.currentMantraId) return;
    const updated = state.mantras.find((m) => m.id === audioState.currentMantraId);
    if (!updated || !sanitizeAudioUrl(updated.audioUrl)) {
      stopAudio();
      return;
    }
    audioState.title = updated.title;
    audioState.deity = updated.deity || "Vedic Devotion";
    const nextLoop = Boolean(updated.loopEnabled);
    const nextTarget = nextLoop
      ? Math.max(0, Math.min(1008, Number(updated.loopCount ?? updated.recommendedCount ?? 108)))
      : 1;
    if (nextLoop !== audioState.backendLoopEnabled || nextTarget !== audioState.targetPlayCount) {
      audioState.backendLoopEnabled = nextLoop;
      audioState.targetPlayCount = nextTarget;
      audioState.repeatMode = nextLoop ? "REPEAT_ONE" : "OFF";
    }
    const latestUrl = sanitizeAudioUrl(updated.audioUrl);
    if (latestUrl && latestUrl !== audioState.audioUrl && audioState.isPlaying) {
      playOrToggleMantra(updated);
    }
  }

  // ==================== FIREBASE LIVE SYNC ====================
  let fb = {};

  function mergeCatalog(liveList, defaultList, seeded) {
    if (!liveList || !liveList.length) return [...defaultList];
    if (seeded) return [...liveList];
    const liveMap = new Map(liveList.map((item) => [item.id, item]));
    const defIds = new Set(defaultList.map((d) => d.id));
    const added = liveList.filter((item) => !defIds.has(item.id));
    const overlaid = defaultList.map((def) => liveMap.get(def.id) || def);
    return [...added, ...overlaid];
  }

  function recomputeCatalog() {
    const seeded = Boolean(state.storeSettings.catalogSeeded);
    const defaultProductMap = new Map(DEFAULTS.products.map((p) => [p.id, p]));
    const normalizedLiveProducts = (state.rawLive.products || []).map((live) => {
      const def = defaultProductMap.get(live.id);
      const hasLiveImg = Array.isArray(live.imageUrls) && live.imageUrls.some((u) => sanitizeImageUrl(u));
      const closing = live.closingStock !== undefined && live.closingStock !== null ? Number(live.closingStock) : 50;
      const inStock = live.inStock !== false && closing > 0;
      return {
        ...(def || {}),
        ...live,
        inStock,
        imageUrls: hasLiveImg ? live.imageUrls : (def?.imageUrls || live.imageUrls || [])
      };
    });
    const mergedProducts = mergeCatalog(normalizedLiveProducts, DEFAULTS.products, seeded);
    if (seeded && normalizedLiveProducts.length) {
      const existingIds = new Set(mergedProducts.map((p) => p.id));
      const newlyBundled = DEFAULTS.products.filter(
        (p) => (p.id.startsWith("prod_up_") || p.id.startsWith("prod_party_") || p.id.startsWith("prod_disp_")) && !existingIds.has(p.id)
      );
      state.products = [...newlyBundled, ...mergedProducts].filter((p) => p.active !== false);
    } else {
      state.products = mergedProducts.filter((p) => p.active !== false);
    }

    const defaultBannerMap = new Map(DEFAULTS.banners.map((b) => [b.id, b]));
    const normalizedLiveBanners = (state.rawLive.banners || []).map((live) => {
      const def = defaultBannerMap.get(live.id);
      const hasLiveImg = Boolean(sanitizeImageUrl(live.imageUrl || ""));
      return {
        ...(def || {}),
        ...live,
        targetAction: live.targetAction || live.targetCategory || def?.targetAction || "PUJA_SAMAGRI",
        imageUrl: hasLiveImg ? live.imageUrl : (def?.imageUrl || "")
      };
    });
    let mergedBanners = mergeCatalog(normalizedLiveBanners, DEFAULTS.banners, seeded);
    if (seeded && normalizedLiveBanners.length) {
      const existingBannerIds = new Set(mergedBanners.map((b) => b.id));
      const newCoreBanners = DEFAULTS.banners.filter(
        (b) => (b.id === "banner_6" || b.id === "banner_7") && !existingBannerIds.has(b.id)
      );
      mergedBanners = [...mergedBanners, ...newCoreBanners];
    }
    state.banners = mergedBanners
      .filter((b) => b.active !== false)
      .sort((a, b) => (a.sortOrder || 99) - (b.sortOrder || 99));

    const defaultCatMap = new Map(DEFAULTS.categories.map((c) => [c.id, c]));
    const normalizedLiveCats = (state.rawLive.categories || []).map((live) => {
      const def = defaultCatMap.get(live.id);
      const hasLiveImg = Boolean(sanitizeImageUrl(live.imageUrl || ""));
      return {
        ...(def || {}),
        ...live,
        subtitle: live.subtitle || live.shortDesc || def?.subtitle || "",
        imageUrl: hasLiveImg ? live.imageUrl : (def?.imageUrl || "")
      };
    });
    let mergedCategories = mergeCatalog(normalizedLiveCats, DEFAULTS.categories, seeded);
    if (seeded && normalizedLiveCats.length) {
      const existingCatIds = new Set(mergedCategories.map((c) => c.id));
      const newCoreCats = DEFAULTS.categories.filter(
        (c) => (c.id === "PARTY_DECORATION" || c.id === "PARTY_DISPOSABLES") && !existingCatIds.has(c.id)
      );
      mergedCategories = [...mergedCategories, ...newCoreCats];
    }
    state.categories = mergedCategories
      .filter((c) => c.active !== false)
      .sort((a, b) => (a.sortOrder || 99) - (b.sortOrder || 99));
    state.pandits = mergeCatalog(state.rawLive.pandits, DEFAULTS.pandits, seeded).filter(
      (p) => p.active !== false && (!p.verificationStatus || p.verificationStatus === "APPROVED")
    );
    state.pujaServices = mergeCatalog(state.rawLive.pujaServices, DEFAULTS.pujaServices, seeded).filter((s) => s.active !== false);
    state.consultancyServices = mergeCatalog(state.rawLive.consultancyServices, DEFAULTS.consultancyServices, seeded).filter((c) => c.active !== false);
    state.mantras = mergeCatalog(state.rawLive.mantras, DEFAULTS.mantras, seeded)
      .filter((m) => m.active !== false)
      .sort((a, b) => {
        if (Boolean(a.featured) !== Boolean(b.featured)) return a.featured ? -1 : 1;
        return (a.sortOrder || 99) - (b.sortOrder || 99);
      });
    syncAudioWithLiveMantras();
    render();
  }

  function normalizeMantraDoc(d) {
    const data = d.data() || {};
    const fallback = DEFAULTS.mantras.find((m) => m.id === d.id);
    const audioUrl = sanitizeAudioUrl(
      data.audioUrl || data.mp3Url || data.mpegUrl || data.audio || data.bhajanUrl || data.audioFile || data.mp3 || ""
    );
    const recommendedCount = Math.max(1, Math.min(1008, Number(data.recommendedCount ?? fallback?.recommendedCount ?? 108)));
    const loopEnabled = Boolean(data.loopEnabled ?? data.allowLoop ?? fallback?.loopEnabled ?? false);
    const rawLoopCount = data.loopCount ?? data.repeatCount;
    const loopCount = rawLoopCount !== undefined && rawLoopCount !== null
      ? Math.max(0, Math.min(1008, Math.round(Number(rawLoopCount))))
      : (loopEnabled ? recommendedCount : 1);
    return {
      id: d.id,
      title: String(data.title || fallback?.title || "Sacred Mantra").trim(),
      deity: String(data.deity || fallback?.deity || "Vedic Devotion").trim(),
      category: String(data.category || fallback?.category || "Daily Chants").trim(),
      sanskritText: String(data.sanskritText || fallback?.sanskritText || "").trim(),
      transliteration: String(data.transliteration || fallback?.transliteration || "").trim(),
      meaning: String(data.meaning || fallback?.meaning || "").trim(),
      benefits: String(data.benefits || fallback?.benefits || "").trim(),
      bestTime: String(data.bestTime || fallback?.bestTime || "Morning & Evening").trim(),
      recommendedCount,
      loopEnabled,
      loopCount,
      showText: data.showText !== undefined ? Boolean(data.showText) : (fallback?.showText !== false),
      imageUrl: sanitizeImageUrl(data.imageUrl || (Array.isArray(data.imageUrls) ? data.imageUrls[0] : "") || ""),
      audioUrl,
      audioDuration: String(data.audioDuration || "").trim(),
      sortOrder: Number(data.sortOrder ?? fallback?.sortOrder ?? 99),
      featured: data.featured !== undefined ? Boolean(data.featured) : Boolean(fallback?.featured),
      active: data.active !== false
    };
  }

  function clearUserListeners() {
    state.userUnsubs.forEach((u) => { try { u(); } catch {} });
    state.userUnsubs = [];
    state.orders = [];
    state.panditBookings = [];
    state.pujaBookings = [];
    state.consultancyBookings = [];
    state.notifications = [];
    state.myPanditApp = null;
    state.panditIncomingBookings = [];
    state.knownIncomingIds = new Set();
  }

  function attachUserListeners(uid) {
    clearUserListeners();
    if (!state.db || !uid) return;
    const { collection, doc, query, where, onSnapshot } = fb;
    const safeErr = (err) => console.warn("User listener:", err?.code || err?.message);

    const bind = (subcol, targetKey) => {
      const unsub = onSnapshot(collection(state.db, "users", uid, subcol), (snap) => {
        state[targetKey] = snap.docs
          .map((d) => ({ id: d.id, ...d.data() }))
          .sort((a, b) => {
            const ta = a.createdAt?.seconds || Date.parse(a.createdAt || 0) / 1000 || 0;
            const tb = b.createdAt?.seconds || Date.parse(b.createdAt || 0) / 1000 || 0;
            return tb - ta;
          });
        render();
      }, safeErr);
      state.userUnsubs.push(unsub);
    };

    bind("orders", "orders");
    bind("panditBookings", "panditBookings");
    bind("pujaBookings", "pujaBookings");
    bind("consultancyBookings", "consultancyBookings");
    bind("notifications", "notifications");

    // Live Pandit Application & Approval Status listener
    state.userUnsubs.push(
      onSnapshot(doc(state.db, "panditApplications", uid), (snap) => {
        const prevStatus = state.myPanditApp?.verificationStatus;
        const nextApp = snap.exists() ? { id: snap.id, ...snap.data() } : null;
        state.myPanditApp = nextApp;
        if (prevStatus === "PENDING" && nextApp?.verificationStatus === "APPROVED") {
          showToast("🎉 बधाई हो! बैकएंड एडमिन ने आपकी प्रोफाइल वेरीफाई व अप्रूव कर दी है। अब आप LIVE ON/OFF कर सकते हैं!", "success");
        }
        render();
      }, safeErr)
    );

    // Live Incoming Puja Bookings dispatched to this Pandit Ji
    let firstIncomingSnap = true;
    state.userUnsubs.push(
      onSnapshot(
        query(collection(state.db, "panditBookingRequests"), where("panditUserId", "==", uid)),
        (snap) => {
          const list = snap.docs
            .map((d) => ({ id: d.id, ...d.data() }))
            .sort((a, b) => (b.createdAt?.seconds || 0) - (a.createdAt?.seconds || 0));
          if (!firstIncomingSnap) {
            list.forEach((b) => {
              if (!state.knownIncomingIds.has(b.id) && (b.panditVerificationStatus || "PENDING") === "PENDING") {
                showToast(`🔔 New Puja Request from ${b.customerName} (${b.pujaType})! Check Pandit Portal.`, "success");
              }
            });
          }
          firstIncomingSnap = false;
          state.knownIncomingIds = new Set(list.map((b) => b.id));
          state.panditIncomingBookings = list;
          render();
        },
        safeErr
      )
    );
  }

  async function initFirebase() {
    const cfg = window.__TSS_FIREBASE_CONFIG__;
    if (!cfg || !cfg.projectId) return;
    try {
      const [appMod, authMod, fsMod] = await Promise.all([
        import("https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js"),
        import("https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js"),
        import("https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js")
      ]);
      fb = { ...appMod, ...authMod, ...fsMod };
      const existing = appMod.getApps();
      const app = existing.length ? existing[0] : appMod.initializeApp(cfg);
      state.auth = authMod.getAuth(app);
      state.db = fsMod.getFirestore(app);
      state.firebaseReady = true;

      const safeErr = (err) => console.warn("Catalog sync:", err?.code || err?.message);
      const { collection, doc, onSnapshot } = fsMod;

      const watchCol = (colName, transform) => {
        onSnapshot(collection(state.db, colName), (snap) => {
          state.liveConnected = true;
          state.rawLive[colName] = snap.docs.map((d) => transform ? transform(d) : ({ id: d.id, ...d.data() }));
          recomputeCatalog();
        }, safeErr);
      };

      watchCol("products");
      watchCol("banners");
      watchCol("categories");
      watchCol("pandits");
      watchCol("pujaServices");
      watchCol("consultancyServices");
      watchCol("mantras", normalizeMantraDoc);

      onSnapshot(doc(state.db, "appConfig", "storeSettings"), (snap) => {
        state.liveConnected = true;
        if (snap.exists()) {
          state.storeSettings = { ...DEFAULTS.storeSettings, ...snap.data() };
          recomputeCatalog();
        }
      }, safeErr);

      onSnapshot(collection(state.db, "coupons"), (snap) => {
        state.coupons = snap.docs.map((d) => ({ id: d.id, ...d.data() })).filter((c) => c.active !== false);
      }, safeErr);

      authMod.onAuthStateChanged(state.auth, (user) => {
        state.user = user || null;
        if (user) {
          attachUserListeners(user.uid);
        } else {
          clearUserListeners();
        }
        render();
      });
    } catch (err) {
      console.warn("Firebase Web SDK init skipped (offline fallback active):", err);
    }
  }

  // ==================== CART & WISHLIST ====================
  function getProductById(id) {
    return state.products.find((p) => p.id === id);
  }

  function getCartItemsDetailed() {
    return state.cart
      .map((entry) => {
        const product = getProductById(entry.productId);
        return product ? { product, quantity: entry.quantity } : null;
      })
      .filter(Boolean);
  }

  function getCartCount() {
    return state.cart.reduce((sum, item) => sum + (item.quantity || 0), 0);
  }

  function persistCart() {
    saveLocalJson("tss_web_cart_v1", state.cart);
  }

  function addToCart(product, qty = 1) {
    if (!product || product.inStock === false) {
      showToast("This item is currently out of stock.", "error");
      return;
    }
    const existing = state.cart.find((i) => i.productId === product.id);
    if (existing) existing.quantity += qty;
    else state.cart.push({ productId: product.id, quantity: qty });
    persistCart();
    showToast(`Added "${product.name}" to cart`, "success");
    render();
  }

  function updateCartQty(productId, delta) {
    const idx = state.cart.findIndex((i) => i.productId === productId);
    if (idx === -1) return;
    state.cart[idx].quantity += delta;
    if (state.cart[idx].quantity <= 0) state.cart.splice(idx, 1);
    persistCart();
    render();
  }

  function toggleWishlist(productId) {
    if (state.wishlist.has(productId)) {
      state.wishlist.delete(productId);
      showToast("Removed from wishlist");
    } else {
      state.wishlist.add(productId);
      showToast("Saved to wishlist", "success");
    }
    saveLocalJson("tss_web_wish_v1", Array.from(state.wishlist));
    render();
  }

  // ==================== OVERLAYS (MODALS & DRAWERS) ====================
  function closeOverlay() {
    const root = document.getElementById("overlay-root");
    if (root) clearEl(root);
  }

  function openModal(title, bodyNode) {
    const root = document.getElementById("overlay-root");
    clearEl(root);
    const backdrop = el("div", {
      className: "modal-backdrop",
      onclick: (e) => { if (e.target === backdrop) closeOverlay(); }
    },
      el("div", { className: "modal-card" },
        el("div", { className: "modal-head" },
          el("h3", { className: "serif", style: { color: "var(--maroon)", fontSize: "20px" } }, title),
          el("button", { className: "btn btn-outline btn-sm", onclick: closeOverlay }, "✕")
        ),
        el("div", { className: "modal-body" }, bodyNode)
      )
    );
    root.appendChild(backdrop);
  }

  function openDrawer(title, contentNode) {
    const root = document.getElementById("overlay-root");
    clearEl(root);
    const backdrop = el("div", {
      className: "drawer-backdrop",
      onclick: (e) => { if (e.target === backdrop) closeOverlay(); }
    },
      el("div", { className: "drawer-card" },
        el("div", { className: "modal-head" },
          el("h3", { className: "serif", style: { color: "var(--maroon)", fontSize: "20px" } }, title),
          el("button", { className: "btn btn-outline btn-sm", onclick: closeOverlay }, "✕")
        ),
        el("div", { style: { flex: 1, overflowY: "auto", padding: "18px 20px", display: "flex", flexDirection: "column", gap: "14px" } }, contentNode)
      )
    );
    root.appendChild(backdrop);
  }

  // ==================== AUTH MODAL ====================
  function openAuthModal(initialMode = "signin") {
    let mode = initialMode;
    const container = el("div", { style: { display: "flex", flexDirection: "column", gap: "14px" } });

    function drawAuth() {
      clearEl(container);
      const nameIn = el("input", { className: "field-input", placeholder: "Full Name" });
      const mobileIn = el("input", { className: "field-input", placeholder: "+91 98XXXXXXXX" });
      const emailIn = el("input", { className: "field-input", type: "email", placeholder: "you@example.com" });
      const passIn = el("input", { className: "field-input", type: "password", placeholder: "Password (min 6 chars)" });
      const errBox = el("div", { style: { color: "var(--red)", fontSize: "13px", fontWeight: "700" } });

      const submitBtn = el("button", {
        className: "btn btn-primary",
        style: { width: "100%" },
        onclick: async () => {
          errBox.textContent = "";
          if (!state.auth) {
            errBox.textContent = "Connecting to Firebase... please try again in a moment.";
            return;
          }
          const email = emailIn.value.trim();
          const pass = passIn.value;
          if (!email) { errBox.textContent = "Please enter your email."; return; }
          submitBtn.disabled = true;
          try {
            if (mode === "forgot") {
              await fb.sendPasswordResetEmail(state.auth, email);
              showToast("Password reset link sent to your email!", "success");
              mode = "signin";
              drawAuth();
              return;
            }
            if (!pass || pass.length < 6) {
              errBox.textContent = "Password must be at least 6 characters.";
              submitBtn.disabled = false;
              return;
            }
            if (mode === "signup") {
              const cred = await fb.createUserWithEmailAndPassword(state.auth, email, pass);
              const fullName = nameIn.value.trim() || email.split("@")[0];
              await fb.updateProfile(cred.user, { displayName: fullName });
              await fb.setDoc(fb.doc(state.db, "users", cred.user.uid), {
                userId: cred.user.uid,
                fullName,
                email,
                mobile: mobileIn.value.trim(),
                avatarIndex: 0,
                wishlistIds: [],
                recentSearches: [],
                createdAt: fb.serverTimestamp(),
                updatedAt: fb.serverTimestamp()
              }, { merge: true });
              showToast(`Welcome, ${fullName}!`, "success");
            } else {
              await fb.signInWithEmailAndPassword(state.auth, email, pass);
              showToast("Signed in successfully!", "success");
            }
            closeOverlay();
          } catch (err) {
            errBox.textContent = err?.message || "Authentication failed.";
            submitBtn.disabled = false;
          }
        }
      }, mode === "signup" ? "Create User Registration" : mode === "forgot" ? "Send Reset Email" : "User Sign In");

      container.appendChild(
        el("div", { className: "chip-row" },
          el("button", { className: `filter-chip ${mode === "signin" ? "active" : ""}`, onclick: () => { mode = "signin"; drawAuth(); } }, "Sign In"),
          el("button", { className: `filter-chip ${mode === "signup" ? "active" : ""}`, onclick: () => { mode = "signup"; drawAuth(); } }, "Sign Up (Create User)"),
          el("button", { className: `filter-chip ${mode === "forgot" ? "active" : ""}`, onclick: () => { mode = "forgot"; drawAuth(); } }, "Forgot Password")
        )
      );

      if (mode === "signup") {
        container.appendChild(el("div", { style: { fontSize: "12.5px", color: "var(--green)", fontWeight: "700" } }, "✓ Instant auto-approval — start shopping & booking Pujas immediately."));
        container.appendChild(el("div", {}, el("label", { className: "field-label" }, "Full Name *"), nameIn));
        container.appendChild(el("div", {}, el("label", { className: "field-label" }, "Mobile Number"), mobileIn));
      }
      container.appendChild(el("div", {}, el("label", { className: "field-label" }, "Email Address *"), emailIn));
      if (mode !== "forgot") {
        container.appendChild(el("div", {}, el("label", { className: "field-label" }, "Password *"), passIn));
      }
      container.appendChild(errBox);
      container.appendChild(submitBtn);
    }

    drawAuth();
    openModal("User Login & Registration", container);
  }

  // ==================== PRODUCT DETAIL MODAL ====================
  function openProductModal(product) {
    const imgUrl = sanitizeImageUrl((product.imageUrls || [])[0] || product.imageUrl || "");
    const discount = product.mrp > product.price ? Math.round(((product.mrp - product.price) / product.mrp) * 100) : 0;
    const isWished = state.wishlist.has(product.id);

    openModal(product.name,
      el("div", { style: { display: "flex", flexDirection: "column", gap: "14px" } },
        el("div", {
          style: {
            borderRadius: "16px", overflow: "hidden", background: "var(--cream)",
            height: "240px", display: "grid", placeItems: "center", border: "1px solid var(--gold-border)"
          }
        },
          imgUrl
            ? el("img", { src: imgUrl, alt: product.name, style: { width: "100%", height: "100%", objectFit: "cover" } })
            : el("div", { className: "media-fallback" }, "🪔")
        ),
        el("div", { className: "meta-row" },
          el("span", { className: "pill" }, product.subcategory || product.category),
          el("span", { className: `pill ${product.inStock !== false ? "pill-green" : "pill-red"}` }, product.inStock !== false ? "In Stock" : "Out of Stock")
        ),
        el("div", { className: "price-row" },
          el("span", { className: "price-now", style: { fontSize: "24px" } }, formatInr(product.price)),
          product.mrp > product.price ? el("span", { className: "price-mrp" }, formatInr(product.mrp)) : null,
          discount > 0 ? el("span", { className: "pill pill-green" }, `${discount}% OFF`) : null
        ),
        el("p", { style: { fontSize: "14px", color: "var(--ink)" } }, product.fullDescription || product.shortDescription || "Authentic devotional offering from The Spiritual Shop."),
        Array.isArray(product.benefits) && product.benefits.length
          ? el("div", { style: { background: "var(--cream)", padding: "12px 14px", borderRadius: "12px" } },
              el("div", { style: { fontWeight: "800", color: "var(--maroon)", marginBottom: "6px", fontSize: "13px" } }, "Sacred Highlights"),
              ...product.benefits.map((b) => el("div", { style: { fontSize: "13px", color: "var(--ink)", marginBottom: "3px" } }, `✦ ${b}`))
            )
          : null,
        el("div", { style: { display: "flex", gap: "10px", marginTop: "6px" } },
          el("button", {
            className: "btn btn-primary",
            style: { flex: 1 },
            disabled: product.inStock === false,
            onclick: () => { addToCart(product, 1); closeOverlay(); openCartDrawer(); }
          }, "Add to Cart & Checkout"),
          el("button", {
            className: "btn btn-outline",
            onclick: () => { toggleWishlist(product.id); openProductModal(product); }
          }, isWished ? "♥ Saved" : "♡ Wishlist")
        )
      )
    );
  }

  // ==================== BOOKING MODALS (PANDIT / PUJA / CONSULTANCY) ====================
  function openBookingModal(kind, item) {
    if (!state.user) {
      showToast("Please sign in to place a booking and receive live confirmation notifications.", "info");
      openAuthModal("signin");
      return;
    }

    const nameIn = el("input", { className: "field-input", value: state.user.displayName || "", placeholder: "Your Full Name *" });
    const phoneIn = el("input", { className: "field-input", placeholder: "10-digit Mobile Number *" });
    const dateIn = el("input", { className: "field-input", type: "date", min: todayIsoDate(), value: todayIsoDate() });
    const slotSelect = el("select", { className: "field-input" },
      ...TIME_SLOTS.map((s) => el("option", { value: s }, s))
    );
    const pujaTypeIn = el("input", {
      className: "field-input",
      value: kind === "pandit" ? ((item.specializations || [])[0] || "Griha Pravesh") : item.name,
      placeholder: "Puja / Ceremony Type"
    });
    const samagriSelect = el("select", { className: "field-input" },
      el("option", { value: "PANDIT_ONLY" }, "Pandit Ji Only (I will arrange Samagri)"),
      el("option", { value: "PANDIT_PLUS_SAMAGRI" }, "Pandit Ji + Complete Puja Samagri (+₹1,100)"),
      el("option", { value: "COMPLETE_ARRANGEMENT" }, "Complete VIP Puja Arrangement (+₹2,500)")
    );
    const samagriDetailsIn = el("textarea", {
      className: "field-input",
      rows: 2,
      placeholder: "Specify Samagri preferences or items you need Pandit Ji to verify (optional)"
    });
    const cityIn = el("input", { className: "field-input", value: item.city || "Delhi", placeholder: "City *" });
    const stateIn = el("input", { className: "field-input", value: item.state || "Delhi", placeholder: "State *" });
    const pinIn = el("input", { className: "field-input", value: "110001", maxLength: 6, placeholder: "6-digit Pincode *" });
    const addressIn = el("textarea", { className: "field-input", rows: 2, placeholder: "Complete Home / Temple Address *" });
    const modeSelect = el("select", { className: "field-input" },
      ...(item.modes || ["PHONE", "VIDEO", "ONLINE"]).map((m) => el("option", { value: m }, m))
    );
    const birthDateIn = el("input", { className: "field-input", type: "date" });
    const birthPlaceIn = el("input", { className: "field-input", placeholder: "Birth City & Time (e.g., Varanasi, 06:45 AM)" });
    const notesIn = el("textarea", { className: "field-input", rows: 2, placeholder: "Special sankalp or questions (optional)" });

    const baseFee = kind === "consultancy" ? (item.fee || 999) : (item.startingPrice || 2500);
    const getSamagriFee = () => {
      if (kind !== "pandit") return 0;
      if (samagriSelect.value === "PANDIT_PLUS_SAMAGRI") return 1100;
      if (samagriSelect.value === "COMPLETE_ARRANGEMENT") return 2500;
      return 0;
    };
    const getTotal = () => baseFee + getSamagriFee();

    const submitBtn = el("button", {
      className: "btn btn-primary",
      style: { width: "100%" },
      onclick: async () => {
        const cleanPhone = phoneIn.value.replace(/[^0-9]/g, "").slice(-15);
        if (!nameIn.value.trim() || cleanPhone.length < 10) {
          showToast("Please enter your name and valid 10-digit mobile number.", "error");
          return;
        }
        if (!dateIn.value) {
          showToast("Please select a preferred date.", "error");
          return;
        }
        if (kind !== "consultancy" && !addressIn.value.trim()) {
          showToast("Please enter your address for the ceremony.", "error");
          return;
        }
        const pinVal = pinIn.value.replace(/[^0-9]/g, "").padStart(6, "0").slice(0, 6);
        submitBtn.disabled = true;
        submitBtn.textContent = "Confirming Booking...";
        try {
          const uid = state.user.uid;
          const prefix = kind === "pandit" ? "TSS-PND" : kind === "puja" ? "TSS-PUJ" : "TSS-CON";
          const colName = kind === "pandit" ? "panditBookings" : kind === "puja" ? "pujaBookings" : "consultancyBookings";
          const bookingId = `${prefix}-${Date.now().toString().slice(-6)}`;
          const total = getTotal();
          const samagriFee = getSamagriFee();
          const chosenSamagri = samagriSelect.value || "PANDIT_ONLY";
          const samagriNoteText = samagriDetailsIn.value.trim() ||
            (chosenSamagri === "PANDIT_ONLY"
              ? "Customer will arrange Puja Samagri themselves"
              : chosenSamagri === "PANDIT_PLUS_SAMAGRI"
                ? "Pandit Ji + Authentic Puja Samagri Kit requested"
                : "Complete Vedic Puja & Samagri VIP Arrangement requested");

          if (kind === "pandit") {
            const payload = {
              panditId: item.id,
              panditUserId: item.panditUserId || "",
              panditName: item.name,
              customerName: nameIn.value.trim(),
              mobile: cleanPhone,
              email: state.user.email || "devotee@spiritualshop.app",
              pujaType: pujaTypeIn.value.trim() || "Vedic Puja",
              preferredDate: dateIn.value,
              preferredTime: slotSelect.value.slice(0, 40),
              city: cityIn.value.trim() || item.city || "India",
              state: stateIn.value.trim() || item.state || "India",
              pinCode: /^[0-9]{6}$/.test(pinVal) ? pinVal : "110001",
              address: addressIn.value.trim(),
              participants: "Family",
              languagePreference: (item.languages || ["Hindi"])[0] || "Hindi",
              specialRequirements: notesIn.value.trim(),
              locationPreference: "HOME",
              samagriOption: chosenSamagri,
              samagriDetails: samagriNoteText,
              panditVerificationStatus: "PENDING",
              panditNote: "",
              panditCharges: baseFee,
              samagriCharges: samagriFee,
              serviceCharges: 0,
              totalAmount: total,
              bookingDate: todayIsoDate(),
              status: "UPCOMING",
              createdAt: fb.serverTimestamp(),
              updatedAt: fb.serverTimestamp()
            };
            await fb.setDoc(fb.doc(state.db, "users", uid, colName, bookingId), payload);

            // Mirror to live /panditBookingRequests/{bookingId} for Pandit Portal + Admin Dispatch
            await fb.setDoc(fb.doc(state.db, "panditBookingRequests", bookingId), {
              bookingId,
              customerId: uid,
              panditId: item.id,
              panditUserId: item.panditUserId || "",
              panditName: item.name,
              customerName: payload.customerName,
              mobile: payload.mobile,
              email: payload.email,
              pujaType: payload.pujaType,
              preferredDate: payload.preferredDate,
              preferredTime: payload.preferredTime,
              city: payload.city,
              state: payload.state,
              address: payload.address,
              locationPreference: "HOME",
              languagePreference: payload.languagePreference,
              samagriOption: chosenSamagri,
              samagriDetails: samagriNoteText,
              samagriVerified: false,
              totalAmount: total,
              status: "UPCOMING",
              panditVerificationStatus: "PENDING",
              panditNote: "",
              createdAt: fb.serverTimestamp(),
              updatedAt: fb.serverTimestamp()
            });

            // Push instant notification to linked Pandit Ji
            if (item.panditUserId) {
              try {
                await fb.setDoc(fb.doc(state.db, "users", item.panditUserId, "notifications", `pnd_req_${bookingId}`), {
                  title: `New Puja Request: ${payload.pujaType}`,
                  message: `${payload.customerName} booked ${payload.pujaType} on ${payload.preferredDate} (${chosenSamagri.replace(/_/g, " ")}). Open Pandit Portal to verify Samagri & confirm!`,
                  category: "Pandit Portal",
                  bookingId,
                  readFlag: false,
                  createdAt: fb.serverTimestamp(),
                  updatedAt: fb.serverTimestamp()
                });
              } catch (e) { console.warn("Pandit alert skipped:", e?.message); }
            }
          } else if (kind === "puja") {
            await fb.setDoc(fb.doc(state.db, "users", uid, colName, bookingId), {
              serviceId: item.id,
              serviceName: item.name,
              customerName: nameIn.value.trim(),
              mobile: cleanPhone,
              email: state.user.email || "devotee@spiritualshop.app",
              preferredDate: dateIn.value,
              preferredTime: slotSelect.value.slice(0, 40),
              city: cityIn.value.trim() || "India",
              state: stateIn.value.trim() || "India",
              pinCode: /^[0-9]{6}$/.test(pinVal) ? pinVal : "110001",
              address: addressIn.value.trim(),
              participants: "Family",
              specialInstructions: notesIn.value.trim(),
              samagriOption: "PANDIT_PLUS_SAMAGRI",
              totalEstimatedAmount: baseFee,
              bookingDate: todayIsoDate(),
              status: "UPCOMING",
              createdAt: fb.serverTimestamp(),
              updatedAt: fb.serverTimestamp()
            });
          } else {
            await fb.setDoc(fb.doc(state.db, "users", uid, colName, bookingId), {
              serviceId: item.id,
              serviceName: item.name,
              expertName: item.expertName || "Senior Acharya",
              fullName: nameIn.value.trim(),
              mobile: cleanPhone,
              email: state.user.email || "devotee@spiritualshop.app",
              dateOfBirth: birthDateIn.value || "",
              birthTime: "",
              birthPlace: birthPlaceIn.value.trim(),
              consultationMode: modeSelect.value || "PHONE",
              preferredDate: dateIn.value,
              preferredTime: slotSelect.value.slice(0, 40),
              additionalInfo: notesIn.value.trim(),
              fee: baseFee,
              bookingDate: todayIsoDate(),
              status: "UPCOMING",
              createdAt: fb.serverTimestamp(),
              updatedAt: fb.serverTimestamp()
            });
          }
          showToast(`Booking ${bookingId} sent live to Pandit Ji & Admin!`, "success");
          closeOverlay();
          state.activePage = "account";
          state.accountTab = kind === "pandit" ? "pandit" : kind === "puja" ? "puja" : "consultancy";
          render();
        } catch (err) {
          showToast(err?.message || "Booking failed. Please try again.", "error");
          submitBtn.disabled = false;
          submitBtn.textContent = `Confirm Booking • ${formatInr(getTotal())}`;
        }
      }
    }, `Confirm Booking • ${formatInr(baseFee)}`);

    samagriSelect.addEventListener("change", () => {
      submitBtn.textContent = `Confirm Booking • ${formatInr(getTotal())}`;
    });

    const grid = el("div", { className: "form-grid" },
      el("div", {}, el("label", { className: "field-label" }, "Your Name *"), nameIn),
      el("div", {}, el("label", { className: "field-label" }, "Mobile Number *"), phoneIn),
      el("div", {}, el("label", { className: "field-label" }, "Select Date (Calendar) *"), dateIn),
      el("div", {}, el("label", { className: "field-label" }, "Select Auspicious Time Slot *"), slotSelect),
      kind === "pandit"
        ? [
            el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Puja / Ceremony Type"), pujaTypeIn),
            el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Samagri Arrangement Choice *"), samagriSelect),
            el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Samagri Details / Instructions for Pandit Ji"), samagriDetailsIn)
          ]
        : null,
      kind === "consultancy"
        ? el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Consultation Mode"), modeSelect)
        : [
            el("div", {}, el("label", { className: "field-label" }, "City *"), cityIn),
            el("div", {}, el("label", { className: "field-label" }, "State & Pincode *"), el("div", { style: { display: "flex", gap: "6px" } }, stateIn, pinIn)),
            el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Ceremony Address *"), addressIn)
          ],
      kind === "consultancy" && item.requiresBirthDetails
        ? [
            el("div", {}, el("label", { className: "field-label" }, "Date of Birth"), birthDateIn),
            el("div", {}, el("label", { className: "field-label" }, "Birth Place & Time"), birthPlaceIn)
          ]
        : null,
      el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Notes / Sankalp"), notesIn),
      el("div", { className: "form-full" }, submitBtn)
    );

    openModal(`Book ${item.name}`, grid);
  }

  // ==================== MANTRA READER & 108 JAAP COUNTER MODAL ====================
  function openMantraModal(mantra) {
    let fontSize = 20;
    let count = 0;
    let malas = 0;
    const target = Math.max(1, Number(mantra.recommendedCount || 108));
    const hasAudio = Boolean(sanitizeAudioUrl(mantra.audioUrl));

    const wrap = el("div", { style: { display: "flex", flexDirection: "column", gap: "14px" } });

    function draw() {
      clearEl(wrap);
      const isPlayingThis = audioState.currentMantraId === mantra.id && audioState.isPlaying;
      const pct = Math.min(100, Math.round((count / target) * 100));

      wrap.appendChild(
        el("div", { className: "meta-row" },
          el("div", { style: { display: "flex", gap: "6px", flexWrap: "wrap" } },
            el("span", { className: "pill" }, mantra.category),
            el("span", { className: "pill pill-green" }, mantra.deity)
          ),
          el("div", { style: { display: "flex", gap: "6px" } },
            el("button", { className: "btn btn-outline btn-sm", onclick: () => { fontSize = Math.max(14, fontSize - 2); draw(); } }, "A-"),
            el("button", { className: "btn btn-outline btn-sm", onclick: () => { fontSize = Math.min(30, fontSize + 2); draw(); } }, "A+"),
            el("button", {
              className: "btn btn-outline btn-sm",
              onclick: () => {
                navigator.clipboard?.writeText(`${mantra.title}\n${mantra.sanskritText || ""}\n${mantra.meaning || ""}`.trim());
                showToast("Mantra copied!", "success");
              }
            }, "Copy")
          )
        )
      );

      if (hasAudio) {
        const countTag = getAudioCountLabel(mantra);
        wrap.appendChild(
          el("div", {
            style: {
              background: "linear-gradient(135deg, var(--maroon-dark), var(--maroon))",
              color: "#fff", borderRadius: "16px", padding: "14px 16px",
              display: "flex", alignItems: "center", justifyContent: "space-between", gap: "12px"
            }
          },
            el("div", {},
              el("div", { style: { fontWeight: "800", fontSize: "14px", color: "#ffd57e" } }, `MP3 / MPEG Mantra Audio • ${countTag}`),
              el("div", { style: { fontSize: "12px", opacity: 0.9 } }, isPlayingThis ? `Now Playing Live (${countTag})` : `Ready to Stream${mantra.audioDuration ? ` • ${mantra.audioDuration}` : ""}`)
            ),
            el("button", {
              className: "btn btn-gold btn-sm",
              onclick: () => { playOrToggleMantra(mantra); draw(); }
            }, isPlayingThis ? "⏸ Pause Audio" : "▶ Play Audio")
          )
        );
      }

      if (mantra.showText !== false && mantra.sanskritText) {
        wrap.appendChild(
          el("div", {
            className: "verse-box devanagari",
            style: { fontSize: `${fontSize}px`, textAlign: "center" }
          }, mantra.sanskritText)
        );
      }
      if (mantra.showText !== false && mantra.transliteration) {
        wrap.appendChild(el("p", { style: { fontSize: "14px", textAlign: "center", color: "var(--muted)" } }, mantra.transliteration));
      }

      // Interactive Jaap Counter
      wrap.appendChild(
        el("div", {
          style: {
            background: "var(--white)", border: "1px solid var(--gold-border)",
            borderRadius: "16px", padding: "16px", textAlign: "center"
          }
        },
          el("div", { className: "meta-row", style: { marginBottom: "10px" } },
            el("strong", { style: { color: "var(--maroon)", fontSize: "14px" } }, malas > 0 ? `Completed Malas: ${malas}` : `Jaap Mala Counter (${target}x)`),
            el("button", { className: "btn btn-outline btn-sm", onclick: () => { count = 0; malas = 0; draw(); } }, "Reset")
          ),
          el("div", { style: { height: "8px", borderRadius: "99px", background: "var(--cream-dark)", overflow: "hidden", marginBottom: "14px" } },
            el("div", { style: { height: "100%", width: `${pct}%`, background: "var(--saffron)", transition: "width 0.15s" } })
          ),
          el("button", {
            style: {
              width: "92px", height: "92px", borderRadius: "50%", border: "none",
              background: "radial-gradient(circle, var(--saffron), var(--maroon))",
              color: "#fff", cursor: "pointer", fontSize: "24px", fontWeight: "800",
              boxShadow: "0 8px 20px rgba(107,20,34,0.28)"
            },
            onclick: () => {
              count += 1;
              if (count >= target) {
                malas += 1;
                count = 0;
                showToast(`Mala #${malas} completed!`, "success");
              }
              draw();
            }
          }, `${count}`, el("div", { style: { fontSize: "11px", opacity: 0.9 } }, `/ ${target}`)),
          el("div", { style: { fontSize: "12px", color: "var(--muted)", marginTop: "8px" } }, "Tap bead each time you chant")
        )
      );

      if (mantra.showText !== false && mantra.meaning) {
        wrap.appendChild(el("div", {}, el("strong", { style: { color: "var(--maroon)", fontSize: "13px" } }, "Meaning"), el("p", { style: { fontSize: "13px", marginTop: "3px" } }, mantra.meaning)));
      }
      if (mantra.showText !== false && mantra.benefits) {
        wrap.appendChild(el("div", {}, el("strong", { style: { color: "var(--maroon)", fontSize: "13px" } }, "Spiritual Benefits"), el("p", { style: { fontSize: "13px", marginTop: "3px" } }, mantra.benefits)));
      }
    }

    draw();
    openModal(mantra.title, wrap);
  }

  // ==================== CART & CHECKOUT DRAWER ====================
  function openCartDrawer() {
    const items = getCartItemsDetailed();
    const subtotal = items.reduce((s, i) => s + i.product.price * i.quantity, 0);
    const freeAt = Number(state.storeSettings.freeDeliveryThreshold || 999);
    const baseDelivery = Number(state.storeSettings.deliveryCharge || 79);
    const delivery = subtotal === 0 || subtotal >= freeAt ? 0 : baseDelivery;

    let discount = 0;
    if (state.appliedCoupon && subtotal >= Number(state.appliedCoupon.minOrder || 0)) {
      discount = state.appliedCoupon.type === "PERCENT"
        ? Math.min(Number(state.appliedCoupon.maxDiscount || 99999), Math.round((subtotal * Number(state.appliedCoupon.value || 0)) / 100))
        : Number(state.appliedCoupon.value || 0);
    }
    const total = Math.max(0, subtotal + delivery - discount);

    if (!items.length) {
      openDrawer("Shopping Cart",
        el("div", { style: { textAlign: "center", padding: "40px 16px" } },
          el("div", { style: { fontSize: "48px", marginBottom: "10px" } }, "🛒"),
          el("h4", { style: { color: "var(--maroon)", marginBottom: "6px" } }, "Your Sacred Cart is Empty"),
          el("p", { style: { fontSize: "13px", color: "var(--muted)", marginBottom: "16px" } }, "Explore authentic brass puja thalis, Rudraksha malas & Vedic gift boxes."),
          el("button", { className: "btn btn-primary", onclick: () => { closeOverlay(); state.activePage = "shop"; render(); } }, "Browse Shop")
        )
      );
      return;
    }

    const couponIn = el("input", { className: "field-input", placeholder: "Promo code (e.g., SHUBH10)" });
    const nameIn = el("input", { className: "field-input", value: state.user?.displayName || "", placeholder: "Recipient Full Name *" });
    const phoneIn = el("input", { className: "field-input", placeholder: "Mobile Number *" });
    const addrIn = el("textarea", { className: "field-input", rows: 2, placeholder: "House / Street / City / Pincode *" });
    const paySelect = el("select", { className: "field-input" },
      state.storeSettings.codEnabled !== false ? el("option", { value: "COD" }, "Cash on Delivery (COD)") : null,
      el("option", { value: "UPI" }, "UPI / Online Payment")
    );

    const placeBtn = el("button", {
      className: "btn btn-primary",
      style: { width: "100%" },
      onclick: async () => {
        if (!state.user) {
          showToast("Please sign in to place your order and track delivery live.", "info");
          openAuthModal("signin");
          return;
        }
        if (!nameIn.value.trim() || !phoneIn.value.trim() || !addrIn.value.trim()) {
          showToast("Please fill in recipient name, phone, and delivery address.", "error");
          return;
        }
        placeBtn.disabled = true;
        placeBtn.textContent = "Placing Order...";
        try {
          const uid = state.user.uid;
          const orderId = `TSS-ORD-${Date.now().toString().slice(-6)}`;
          await fb.setDoc(fb.doc(state.db, "users", uid, "orders", orderId), {
            id: orderId,
            userId: uid,
            customerName: nameIn.value.trim(),
            customerPhone: phoneIn.value.trim(),
            customerEmail: state.user.email || "",
            addressSummary: addrIn.value.trim(),
            paymentMethod: paySelect.value,
            items: items.map((i) => ({
              productId: i.product.id,
              name: i.product.name,
              price: i.product.price,
              quantity: i.quantity
            })),
            subtotal,
            deliveryCharge: delivery,
            discount,
            couponCode: state.appliedCoupon?.code || "",
            totalAmount: total,
            status: "ACTIVE",
            currentStep: "PLACED",
            createdAt: fb.serverTimestamp(),
            updatedAt: fb.serverTimestamp()
          });
          state.cart = [];
          state.appliedCoupon = null;
          persistCart();
          showToast(`Order ${orderId} placed! Live updates will arrive from our store team.`, "success");
          closeOverlay();
          state.activePage = "account";
          state.accountTab = "orders";
          render();
        } catch (err) {
          showToast(err?.message || "Could not place order.", "error");
          placeBtn.disabled = false;
          placeBtn.textContent = `Place Order • ${formatInr(total)}`;
        }
      }
    }, `Place Order • ${formatInr(total)}`);

    openDrawer(`Shopping Cart (${getCartCount()})`,
      el("div", { style: { display: "flex", flexDirection: "column", gap: "12px" } },
        ...items.map(({ product, quantity }) =>
          el("div", {
            style: {
              display: "flex", gap: "10px", alignItems: "center",
              padding: "10px", borderRadius: "12px", background: "var(--white)", border: "1px solid var(--gold-border)"
            }
          },
            el("div", { style: { flex: 1 } },
              el("div", { style: { fontWeight: "800", fontSize: "13px" } }, product.name),
              el("div", { style: { fontSize: "12px", color: "var(--maroon)", fontWeight: "700" } }, `${formatInr(product.price)} × ${quantity} = ${formatInr(product.price * quantity)}`)
            ),
            el("div", { style: { display: "flex", alignItems: "center", gap: "6px" } },
              el("button", { className: "btn btn-outline btn-sm", onclick: () => { updateCartQty(product.id, -1); openCartDrawer(); } }, "−"),
              el("strong", {}, String(quantity)),
              el("button", { className: "btn btn-outline btn-sm", onclick: () => { updateCartQty(product.id, 1); openCartDrawer(); } }, "+")
            )
          )
        ),
        el("div", { style: { display: "flex", gap: "8px" } },
          couponIn,
          el("button", {
            className: "btn btn-saffron btn-sm",
            onclick: () => {
              const code = couponIn.value.trim().toUpperCase();
              const found = state.coupons.find((c) => String(c.code || "").toUpperCase() === code);
              if (!found) {
                showToast("Coupon code not found or expired.", "error");
                return;
              }
              state.appliedCoupon = found;
              showToast(`Coupon ${code} applied!`, "success");
              openCartDrawer();
            }
          }, "Apply")
        ),
        el("div", { style: { background: "var(--cream)", padding: "12px", borderRadius: "12px", fontSize: "13px", display: "flex", flexDirection: "column", gap: "5px" } },
          el("div", { className: "meta-row" }, el("span", {}, "Subtotal"), el("strong", {}, formatInr(subtotal))),
          el("div", { className: "meta-row" }, el("span", {}, "Delivery"), el("strong", { style: { color: delivery === 0 ? "var(--green)" : "inherit" } }, delivery === 0 ? "FREE" : formatInr(delivery))),
          discount > 0 ? el("div", { className: "meta-row" }, el("span", {}, "Coupon Discount"), el("strong", { style: { color: "var(--green)" } }, `−${formatInr(discount)}`)) : null,
          el("div", { className: "meta-row", style: { borderTop: "1px solid var(--gold-border)", paddingTop: "6px", fontSize: "15px" } }, el("strong", {}, "Grand Total"), el("strong", { style: { color: "var(--maroon)" } }, formatInr(total)))
        ),
        el("h4", { style: { color: "var(--maroon)", marginTop: "4px" } }, "Delivery Details"),
        nameIn,
        phoneIn,
        addrIn,
        paySelect,
        placeBtn
      )
    );
  }

  // ==================== NOTIFICATIONS DRAWER ====================
  function openNotificationsDrawer() {
    if (!state.user) {
      showToast("Sign in to view live order & booking notifications.", "info");
      openAuthModal("signin");
      return;
    }
    const list = state.notifications;
    openDrawer(`Notifications (${list.length})`,
      list.length
        ? el("div", { style: { display: "flex", flexDirection: "column", gap: "10px" } },
            ...list.map((n) => {
              const isRead = Boolean(n.readFlag ?? n.read);
              return el("div", {
                style: {
                  padding: "12px 14px", borderRadius: "14px", cursor: "pointer",
                  background: isRead ? "var(--white)" : "var(--saffron-soft)",
                  border: `1px solid ${isRead ? "var(--gold-border)" : "var(--saffron)"}`
                },
                onclick: async () => {
                  if (!isRead && state.db && state.user) {
                    fb.updateDoc(fb.doc(state.db, "users", state.user.uid, "notifications", n.id), { readFlag: true, updatedAt: fb.serverTimestamp() }).catch(() => {});
                  }
                  const txt = `${n.title || ""} ${n.message || ""} ${n.category || ""}`.toLowerCase();
                  closeOverlay();
                  if (txt.includes("pandit portal") || txt.includes("new puja request") || txt.includes("profile approved")) {
                    state.activePage = "pandit_portal";
                  } else {
                    state.activePage = "account";
                    if (txt.includes("pandit") || txt.includes("tss-pnd")) state.accountTab = "pandit";
                    else if (txt.includes("puja") || txt.includes("katha") || txt.includes("tss-puj")) state.accountTab = "puja";
                    else if (txt.includes("consult") || txt.includes("tss-con")) state.accountTab = "consultancy";
                    else state.accountTab = "orders";
                  }
                  render();
                }
              },
                el("div", { className: "meta-row", style: { marginBottom: "4px" } },
                  el("strong", { style: { color: "var(--maroon)", fontSize: "13px" } }, n.title || "Store Update"),
                  !isRead ? el("span", { className: "pill pill-green" }, "NEW") : null
                ),
                el("p", { style: { fontSize: "13px", color: "var(--ink)" } }, n.message || "")
              );
            })
          )
        : el("div", { style: { textAlign: "center", padding: "40px 12px", color: "var(--muted)" } }, "No notifications yet. Order, Puja & Pandit Portal alerts will appear here live.")
    );
  }

  // ==================== PLAYLIST QUEUE DRAWER ====================
  function openPlaylistQueueDrawer() {
    const queued = getQueuedMantras();
    const playable = getPlayableMantras();
    const content = el("div", { style: { display: "flex", flexDirection: "column", gap: "12px" } },
      el("div", { style: { display: "flex", gap: "8px", flexWrap: "wrap" } },
        el("button", {
          className: "btn btn-primary btn-sm",
          disabled: !playable.length,
          onclick: () => {
            const list = queued.length ? queued : playable;
            if (list.length) playOrToggleMantra(list[0]);
            closeOverlay();
          }
        }, queued.length ? `▶ Play Queue (${queued.length})` : "▶ Play All MP3s"),
        el("button", {
          className: "btn btn-outline btn-sm",
          disabled: !playable.length,
          onclick: () => { queueAllPlayableMantras(); openPlaylistQueueDrawer(); }
        }, "+ Queue All"),
        queued.length
          ? el("button", {
              className: "btn btn-outline btn-sm",
              onclick: () => { clearMantraQueue(); openPlaylistQueueDrawer(); }
            }, "Clear Queue")
          : null
      ),
      el("div", { style: { display: "flex", gap: "8px", flexWrap: "wrap", padding: "10px 12px", borderRadius: "12px", background: "var(--cream)" } },
        el("button", {
          className: `filter-chip ${audioState.isShuffleEnabled ? "active" : ""}`,
          onclick: () => { toggleShuffle(); openPlaylistQueueDrawer(); }
        }, `🔀 Shuffle: ${audioState.isShuffleEnabled ? "ON" : "OFF"}`),
        el("button", {
          className: `filter-chip ${audioState.repeatMode !== "OFF" ? "active" : ""}`,
          onclick: () => { cycleRepeatMode(); openPlaylistQueueDrawer(); }
        }, `${getRepeatBadgeIcon()} ${audioState.repeatMode === "REPEAT_ONE" ? "Repeat One" : audioState.repeatMode === "REPEAT_ALL" ? "Repeat All" : "Repeat Off"}`)
      ),
      queued.length
        ? el("div", { style: { display: "flex", flexDirection: "column", gap: "8px" } },
            ...queued.map((track, idx) => {
              const isCur = audioState.currentMantraId === track.id;
              return el("div", {
                style: {
                  display: "flex", alignItems: "center", gap: "8px", padding: "10px 12px",
                  borderRadius: "12px", background: isCur ? "var(--saffron-soft)" : "var(--white)",
                  border: `1px solid ${isCur ? "var(--saffron)" : "var(--gold-border)"}`
                }
              },
                el("strong", { style: { color: "var(--maroon)", width: "22px" } }, `${idx + 1}.`),
                el("div", { style: { flex: 1, minWidth: 0, cursor: "pointer" }, onclick: () => { playOrToggleMantra(track); openPlaylistQueueDrawer(); } },
                  el("div", { style: { fontWeight: "700", fontSize: "13px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" } }, track.title),
                  el("div", { style: { fontSize: "11.5px", color: "var(--muted)" } }, `${track.deity}${track.audioDuration ? ` • ${track.audioDuration}` : ""}`)
                ),
                el("button", { className: "btn btn-outline btn-sm", disabled: idx === 0, onclick: () => moveQueueItem(idx, -1) }, "↑"),
                el("button", { className: "btn btn-outline btn-sm", disabled: idx === queued.length - 1, onclick: () => moveQueueItem(idx, 1) }, "↓"),
                el("button", { className: "btn btn-outline btn-sm", onclick: () => { toggleQueueMantra(track); openPlaylistQueueDrawer(); } }, "✕")
              );
            })
          )
        : el("div", { style: { textAlign: "center", padding: "28px 12px", color: "var(--muted)", fontSize: "13px" } },
            "Your custom playlist queue is empty. Click '+ Queue' on any Mantra or Bhajan card to build a devotional listening queue!"
          )
    );
    openDrawer(`Mantra Playlist Queue (${queued.length})`, content);
  }

  // ==================== SHARED UI COMPONENTS ====================
  function renderProductCard(product) {
    const imgUrl = sanitizeImageUrl((product.imageUrls || [])[0] || product.imageUrl || "");
    const discount = product.mrp > product.price ? Math.round(((product.mrp - product.price) / product.mrp) * 100) : 0;
    const wished = state.wishlist.has(product.id);
    return el("div", { className: "product-card" },
      el("div", { className: "product-media", onclick: () => openProductModal(product) },
        imgUrl ? el("img", { src: imgUrl, alt: product.name, loading: "lazy" }) : el("div", { className: "media-fallback" }, "🪔"),
        discount > 0 ? el("span", { className: "discount-tag" }, `${discount}% OFF`) : null,
        el("button", {
          className: "wish-fab",
          title: wished ? "Remove from wishlist" : "Add to wishlist",
          onclick: (e) => { e.stopPropagation(); toggleWishlist(product.id); }
        }, wished ? "❤️" : "🤍")
      ),
      el("div", { className: "product-body" },
        el("div", { className: "meta-row" },
          el("span", { className: "pill" }, product.subcategory || "Sacred Item"),
          el("span", { style: { color: "var(--saffron)", fontWeight: "800" } }, `★ ${product.rating || 4.9}`)
        ),
        el("div", { className: "card-title", onclick: () => openProductModal(product) }, product.name),
        el("div", { className: "card-desc" }, product.shortDescription || ""),
        el("div", { className: "price-row" },
          el("span", { className: "price-now" }, formatInr(product.price)),
          product.mrp > product.price ? el("span", { className: "price-mrp" }, formatInr(product.mrp)) : null
        ),
        el("button", {
          className: "btn btn-primary btn-sm",
          style: { width: "100%", marginTop: "6px" },
          disabled: product.inStock === false,
          onclick: () => addToCart(product, 1)
        }, product.inStock === false ? "Out of Stock" : "Add to Cart")
      )
    );
  }

  function renderMp3PlayerDeck() {
    const playable = getPlayableMantras();
    const active = state.mantras.find((m) => m.id === audioState.currentMantraId) || playable[0] || state.mantras[0] || null;
    const hasActiveAudio = Boolean(active && sanitizeAudioUrl(active.audioUrl));
    const isLoaded = Boolean(active && audioState.currentMantraId === active.id);
    const pct = isLoaded && audioState.duration > 0 ? Math.round((audioState.currentTime / audioState.duration) * 1000) : 0;

    return el("section", { className: "mp3-deck" },
      el("div", { className: "mp3-deck-top" },
        el("div", { className: "mp3-deck-label" }, "🎵 MP3 / MPEG MANTRA & BHAJAN PLAYER"),
        el("span", { className: "pill", style: { background: "rgba(255,255,255,0.16)", color: "#fff" } },
          playable.length ? `● LIVE • ${playable.length} Track${playable.length === 1 ? "" : "s"}` : "● LIVE SYNC ON"
        )
      ),
      el("div", {
        className: "mp3-now-box",
        style: { cursor: active ? "pointer" : "default" },
        onclick: () => active && openMantraModal(active)
      },
        el("div", { className: "mp3-art" },
          active && sanitizeImageUrl(active.imageUrl)
            ? el("img", { src: sanitizeImageUrl(active.imageUrl), alt: active.title })
            : el("span", { className: "devanagari" }, "ॐ")
        ),
        el("div", { style: { flex: 1, minWidth: 0 } },
          el("div", { style: { fontSize: "18px", fontWeight: "800" } }, active ? active.title : "Sacred Mantras & Bhajans"),
          el("div", { style: { fontSize: "13px", color: "#ffe3b0" } },
            isLoaded && audioState.isBuffering
              ? "Streaming Audio from Cloud..."
              : isLoaded && audioState.isPlaying
                ? `Now Playing • ${active.deity} • ${getAudioCountLabel(active)}`
                : hasActiveAudio
                  ? `${active.deity} • ${getAudioCountLabel(active)}`
                  : "Upload MP3 / MPEG in Admin Backend — plays live here instantly"
          )
        ),
        active ? el("button", { className: "btn btn-outline btn-sm", onclick: (e) => { e.stopPropagation(); openMantraModal(active); } }, "Lyrics & Jaap") : null
      ),
      el("input", {
        id: "deck-mp3-range",
        type: "range",
        className: "mp3-range",
        min: 0,
        max: 1000,
        value: pct,
        disabled: !(isLoaded && audioState.duration > 0),
        oninput: (e) => {
          if (audioState.duration > 0) {
            const targetSec = (Number(e.target.value) / 1000) * audioState.duration;
            audioEl.currentTime = targetSec;
            audioState.currentTime = targetSec;
            updateAudioTimeDomOnly();
          }
        }
      }),
      el("div", { className: "mp3-time-row" },
        el("span", { id: "deck-mp3-cur" }, isLoaded ? formatTimeSec(audioState.currentTime) : "00:00"),
        el("span", { id: "deck-mp3-tot" }, isLoaded && audioState.duration > 0 ? formatTimeSec(audioState.duration) : (active?.audioDuration || "00:00"))
      ),
      el("div", { className: "mp3-controls" },
        el("button", { className: `mp3-ctrl-btn ${audioState.isShuffleEnabled ? "active" : ""}`, title: "Toggle Shuffle", onclick: toggleShuffle }, "🔀"),
        el("button", { className: "mp3-ctrl-btn", title: "Previous Track", disabled: playable.length < 2, onclick: playPrevMantra }, "⏮"),
        el("button", { className: "mp3-ctrl-btn", title: "Rewind 10s", disabled: !(isLoaded && audioState.duration > 0), onclick: () => seekAudioBy(-10) }, "-10"),
        el("button", {
          className: "mp3-play-big",
          title: isLoaded && audioState.isPlaying ? "Pause MP3" : "Play MP3",
          disabled: !hasActiveAudio,
          onclick: () => active && playOrToggleMantra(active)
        }, isLoaded && audioState.isBuffering ? "…" : (isLoaded && audioState.isPlaying ? "⏸" : "▶")),
        el("button", { className: "mp3-ctrl-btn", title: "Forward 10s", disabled: !(isLoaded && audioState.duration > 0), onclick: () => seekAudioBy(10) }, "+10"),
        el("button", { className: "mp3-ctrl-btn", title: "Next Track", disabled: playable.length < 2, onclick: playNextMantra }, "⏭"),
        el("button", { className: `mp3-ctrl-btn ${audioState.repeatMode !== "OFF" ? "active" : ""}`, title: getRepeatTooltip(), onclick: cycleRepeatMode }, getRepeatBadgeIcon()),
        el("button", { className: `mp3-ctrl-btn ${getQueuedMantras().length ? "active" : ""}`, title: "Open Playlist Queue", onclick: openPlaylistQueueDrawer }, `☰${getQueuedMantras().length ? getQueuedMantras().length : ""}`)
      ),
      playable.length
        ? el("div", { className: "mp3-queue" },
            ...playable.map((track) =>
              el("button", {
                className: `mp3-queue-chip ${active?.id === track.id ? "active" : ""}`,
                onclick: () => playOrToggleMantra(track)
              }, `${audioState.currentMantraId === track.id && audioState.isPlaying ? "🔊 " : "🎵 "}${track.title}`)
            )
          )
        : null,
      isLoaded && audioState.error
        ? el("div", { style: { marginTop: "10px", padding: "8px 12px", borderRadius: "10px", background: "rgba(255,255,255,0.14)", fontSize: "12px", color: "#ffd57e" } }, audioState.error)
        : null
    );
  }

  function renderMantraCard(mantra) {
    const hasAudio = Boolean(sanitizeAudioUrl(mantra.audioUrl));
    const isPlayingThis = audioState.currentMantraId === mantra.id && audioState.isPlaying;
    const isQueued = audioState.queueIds.includes(mantra.id);
    return el("div", { className: `mantra-card ${isPlayingThis ? "playing" : ""}` },
      el("div", { style: { display: "flex", alignItems: "center", justifyContent: "space-between", gap: "12px" } },
        el("div", { style: { display: "flex", alignItems: "center", gap: "12px", minWidth: 0 } },
          el("div", {
            style: {
              width: "48px", height: "48px", borderRadius: "50%", background: "var(--saffron-soft)",
              display: "grid", placeItems: "center", fontSize: "22px", color: "var(--maroon)",
              fontWeight: "800", flexShrink: 0, overflow: "hidden"
            }
          },
            sanitizeImageUrl(mantra.imageUrl)
              ? el("img", { src: sanitizeImageUrl(mantra.imageUrl), alt: mantra.title, style: { width: "100%", height: "100%", objectFit: "cover" } })
              : el("span", { className: "devanagari" }, "ॐ")
          ),
          el("div", { style: { minWidth: 0 } },
            el("div", { style: { display: "flex", gap: "6px", flexWrap: "wrap", marginBottom: "2px" } },
              el("span", { className: "pill" }, mantra.category),
              el("span", { style: { fontSize: "12px", color: "var(--saffron)", fontWeight: "700" } }, mantra.deity)
            ),
            el("div", { className: "card-title", onclick: () => openMantraModal(mantra) }, mantra.title)
          )
        ),
        hasAudio
          ? el("div", { style: { display: "flex", gap: "6px", flexShrink: 0 } },
              el("button", {
                className: `btn ${isQueued ? "btn-primary" : "btn-outline"} btn-sm`,
                style: { borderRadius: "999px" },
                title: isQueued ? "Remove from Playlist Queue" : "Add to Playlist Queue",
                onclick: () => toggleQueueMantra(mantra)
              }, isQueued ? "✓ Queued" : "+ Queue"),
              el("button", {
                className: "btn btn-saffron btn-sm",
                style: { borderRadius: "999px" },
                onclick: () => playOrToggleMantra(mantra)
              }, isPlayingThis ? "⏸ Pause" : "▶ Play")
            )
          : null
      ),
      mantra.showText !== false && mantra.sanskritText
        ? el("div", { className: "verse-box devanagari", style: { cursor: "pointer" }, onclick: () => openMantraModal(mantra) }, mantra.sanskritText)
        : null,
      mantra.showText !== false && mantra.meaning ? el("div", { className: "card-desc" }, mantra.meaning) : null,
      el("div", { className: "meta-row", style: { marginTop: "auto" } },
        hasAudio
          ? el("span", { className: "pill pill-green" },
              isPlayingThis
                ? `🔊 Playing • ${getAudioCountLabel(mantra)}`
                : `🎵 ${mantra.audioDuration ? `${mantra.audioDuration} • ` : ""}${getAudioCountLabel(mantra)}`
            )
          : el("span", { style: { fontSize: "12px", color: "var(--muted)" } }, `☀️ ${mantra.bestTime}`),
        el("button", { className: "btn btn-outline btn-sm", onclick: () => openMantraModal(mantra) }, `Jaap ${mantra.recommendedCount}x →`)
      )
    );
  }

  // ==================== PAGES ====================
  function renderHomePage() {
    const banners = state.banners.length ? state.banners : DEFAULTS.banners;
    const activeBanner = banners[state.heroIndex % banners.length] || banners[0];
    const bannerImg = sanitizeImageUrl(activeBanner?.imageUrl || "");

    const navigateTarget = (target) => {
      if (target === "PANDIT_BOOKING") state.activePage = "pandits";
      else if (target === "PUJA_KATHA") state.activePage = "pujas";
      else if (target === "EXPERT_CONSULTANCY") state.activePage = "consultancy";
      else if (target === "MANTRAS") state.activePage = "mantras";
      else {
        state.activePage = "shop";
        state.shopCategory = ["PUJA_SAMAGRI", "SPIRITUAL_PRODUCTS", "SPIRITUAL_GIFTS", "PARTY_DECORATION", "PARTY_DISPOSABLES"].includes(target) ? target : "ALL";
      }
      window.scrollTo({ top: 0, behavior: "smooth" });
      render();
    };

    const featuredProducts = state.products.filter((p) => p.featured && p.category !== "PARTY_DECORATION" && p.category !== "PARTY_DISPOSABLES").slice(0, 8);
    const displayProducts = featuredProducts.length ? featuredProducts : state.products.slice(0, 8);
    const partyDecorProducts = state.products.filter((p) => p.category === "PARTY_DECORATION");
    const partyDisposableProducts = state.products.filter((p) => p.category === "PARTY_DISPOSABLES");

    return el("div", {},
      // Guest-only Welcome Back dual-role access card (strictly hidden once logged in)
      !state.user
        ? el("section", {
            style: {
              background: "var(--cream)", border: "1.5px solid var(--gold-border)", borderRadius: "18px",
              padding: "16px 20px", marginBottom: "18px", display: "flex", alignItems: "center",
              justifyContent: "space-between", gap: "14px", flexWrap: "wrap"
            }
          },
            el("div", {},
              el("div", { className: "serif", style: { fontWeight: "800", fontSize: "20px", color: "var(--maroon)" } }, "Welcome Back"),
              el("div", { style: { fontSize: "13px", color: "var(--muted)" } }, "Choose User Login or Pandit Ji Login to Sign In / Sign Up")
            ),
            el("div", { style: { display: "flex", gap: "10px", flexWrap: "wrap" } },
              el("button", {
                className: "btn btn-primary",
                onclick: () => openAuthModal("signin")
              }, "👤 User Login"),
              el("button", {
                className: "btn btn-saffron",
                onclick: () => {
                  state.showPanditRegForm = false;
                  state.activePage = "pandit_portal";
                  window.scrollTo({ top: 0, behavior: "smooth" });
                  render();
                }
              }, "🙏 Pandit Ji Login")
            )
          )
        : null,

      // Hero Banner Carousel
      el("section", { className: "hero-carousel" },
        el("div", { className: "hero-slide" },
          el("div", {},
            el("div", { className: "hero-badge" }, `✦ ${activeBanner.badge || "THE SPIRITUAL SHOP"}`),
            el("h1", { className: "hero-title" }, activeBanner.title),
            el("p", { className: "hero-sub" }, activeBanner.subtitle || ""),
            el("div", { style: { display: "flex", gap: "10px", flexWrap: "wrap" } },
              el("button", { className: "btn btn-gold", onclick: () => navigateTarget(activeBanner.targetAction || activeBanner.targetCategory) }, activeBanner.ctaText || "Explore Store"),
              el("button", { className: "btn btn-outline", style: { background: "rgba(255,255,255,0.12)", color: "#fff", borderColor: "rgba(255,255,255,0.35)" }, onclick: () => navigateTarget("MANTRAS") }, "🎵 Mantra & Bhajan MP3")
            )
          ),
          el("div", { className: "hero-visual" },
            bannerImg
              ? el("img", { src: bannerImg, alt: activeBanner.title })
              : el("div", { className: "hero-om-orb devanagari" }, "ॐ")
          )
        ),
        banners.length > 1
          ? el("div", { className: "hero-dots" },
              ...banners.map((_, idx) =>
                el("button", {
                  className: `hero-dot ${idx === (state.heroIndex % banners.length) ? "active" : ""}`,
                  title: `Slide ${idx + 1}`,
                  onclick: () => { state.heroIndex = idx; render(); }
                })
              )
            )
          : null
      ),

      // Sacred Categories Grid
      el("div", { className: "section-head" },
        el("div", {},
          el("h2", { className: "section-title" }, "Explore Sacred Offerings"),
          el("div", { className: "section-sub" }, "Puja Samagri, Spiritual Products, Verified Pandit Ji, Katha & Astrology")
        )
      ),
      el("div", { className: "cat-grid" },
        ...state.categories.map((cat) => {
          const cImg = sanitizeImageUrl(cat.imageUrl || "");
          return el("button", { className: "cat-card", onclick: () => navigateTarget(cat.id) },
            el("div", { className: "cat-icon" }, cImg ? el("img", { src: cImg, alt: cat.title }) : (cat.icon || "🪔")),
            el("div", { className: "cat-name" }, cat.title),
            el("div", { className: "cat-sub" }, cat.subtitle || "")
          );
        })
      ),

      // Featured Products
      el("div", { className: "section-head" },
        el("div", {},
          el("h2", { className: "section-title" }, "Featured Sacred Products"),
          el("div", { className: "section-sub" }, "Handpicked Puja Samagri, Rudraksha, Brass Murtis & Gift Boxes — live prices")
        ),
        el("button", { className: "btn btn-outline btn-sm", onclick: () => { state.activePage = "shop"; state.shopCategory = "ALL"; render(); } }, `View All (${state.products.length}) →`)
      ),
      el("div", { className: "cards-grid" }, ...displayProducts.map(renderProductCard)),

      // Birthday & Party Decoration Section
      partyDecorProducts.length
        ? el("div", {},
            el("div", { className: "section-head" },
              el("div", {},
                el("h2", { className: "section-title" }, "🎈 Birthday & Party Decoration"),
                el("div", { className: "section-sub" }, "Balloons, Happy Birthday foil banners, arch kits, curtains & party poppers")
              ),
              el("button", { className: "btn btn-outline btn-sm", onclick: () => navigateTarget("PARTY_DECORATION") }, `View All (${partyDecorProducts.length}) →`)
            ),
            el("div", { className: "cards-grid" }, ...partyDecorProducts.slice(0, 8).map(renderProductCard))
          )
        : null,

      // Party Disposables & Serveware Section
      partyDisposableProducts.length
        ? el("div", {},
            el("div", { className: "section-head" },
              el("div", {},
                el("h2", { className: "section-title" }, "🍽️ Party Disposables & Serveware"),
                el("div", { className: "section-sub" }, "Disposable glasses, dinner plates, spoons, dona bowls & eco leaf thalis")
              ),
              el("button", { className: "btn btn-outline btn-sm", onclick: () => navigateTarget("PARTY_DISPOSABLES") }, `View All (${partyDisposableProducts.length}) →`)
            ),
            el("div", { className: "cards-grid" }, ...partyDisposableProducts.slice(0, 6).map(renderProductCard))
          )
        : null,

      // Live Mantras & Bhajans Preview
      el("div", { className: "section-head" },
        el("div", {},
          el("h2", { className: "section-title" }, "Sacred Mantras & Bhajans (MP3)"),
          el("div", { className: "section-sub" }, "Stream live MP3 mantras & chant with our 108-bead Jaap counter")
        ),
        el("button", { className: "btn btn-saffron btn-sm", onclick: () => { state.activePage = "mantras"; window.scrollTo({ top: 0, behavior: "smooth" }); render(); } }, "Open MP3 Player →")
      ),
      el("div", { className: "cards-grid-2" }, ...state.mantras.slice(0, 4).map(renderMantraCard)),

      // Top Verified Pandits
      el("div", { className: "section-head" },
        el("div", {},
          el("h2", { className: "section-title" }, "Verified Vedic Pandit Ji"),
          el("div", { className: "section-sub" }, "Choose date & auspicious time slot for rituals at home")
        ),
        el("button", { className: "btn btn-outline btn-sm", onclick: () => { state.activePage = "pandits"; window.scrollTo({ top: 0, behavior: "smooth" }); render(); } }, "All Pandit Ji →")
      ),
      el("div", { className: "cards-grid-2" }, ...state.pandits.slice(0, 4).map(renderPanditCard))
    );
  }

  function renderShopPage() {
    const q = state.searchQuery.trim().toLowerCase();
    let list = state.products.filter((p) => {
      const catOk = state.shopCategory === "ALL" || p.category === state.shopCategory;
      const qOk = !q || [p.name, p.subcategory, p.category, p.shortDescription].some((v) => String(v || "").toLowerCase().includes(q));
      return catOk && qOk;
    });
    if (state.shopSort === "price_asc") list = [...list].sort((a, b) => a.price - b.price);
    else if (state.shopSort === "price_desc") list = [...list].sort((a, b) => b.price - a.price);
    else if (state.shopSort === "rating") list = [...list].sort((a, b) => (b.rating || 0) - (a.rating || 0));

    const cats = [
      ["ALL", "All Products"],
      ["PUJA_SAMAGRI", "Puja Samagri"],
      ["SPIRITUAL_PRODUCTS", "Spiritual Products"],
      ["SPIRITUAL_GIFTS", "Spiritual Gifts"],
      ["PARTY_DECORATION", "Birthday & Party Decor"],
      ["PARTY_DISPOSABLES", "Party Disposables"]
    ];

    return el("div", {},
      el("div", { className: "section-head", style: { marginTop: "4px" } },
        el("div", {},
          el("h1", { className: "section-title" }, "Sacred Storefront"),
          el("div", { className: "section-sub" }, `Showing ${list.length} authentic spiritual products`)
        )
      ),
      el("div", { className: "filter-bar" },
        el("div", { className: "chip-row" },
          ...cats.map(([id, label]) =>
            el("button", {
              className: `filter-chip ${state.shopCategory === id ? "active" : ""}`,
              onclick: () => { state.shopCategory = id; render(); }
            }, label)
          )
        ),
        el("select", {
          className: "sort-select",
          value: state.shopSort,
          onchange: (e) => { state.shopSort = e.target.value; render(); }
        },
          el("option", { value: "featured" }, "Sort: Featured"),
          el("option", { value: "price_asc" }, "Price: Low to High"),
          el("option", { value: "price_desc" }, "Price: High to Low"),
          el("option", { value: "rating" }, "Top Rated")
        )
      ),
      list.length
        ? el("div", { className: "cards-grid" }, ...list.map(renderProductCard))
        : el("div", { style: { textAlign: "center", padding: "50px 20px", background: "var(--white)", borderRadius: "18px", border: "1px solid var(--gold-border)" } }, "No products match your filter.")
    );
  }

  function renderPanditCard(p) {
    const img = sanitizeImageUrl(p.imageUrl || "");
    const isLive = p.isLiveOnline !== false;
    const locDisplay = p.currentLocation || `${p.city || "India"}${p.state ? `, ${p.state}` : ""}`;
    return el("div", { className: "mantra-card" },
      el("div", { style: { display: "flex", gap: "14px", alignItems: "center" } },
        el("div", {
          style: {
            width: "64px", height: "64px", borderRadius: "16px", background: "var(--saffron-soft)",
            display: "grid", placeItems: "center", fontSize: "30px", flexShrink: 0, overflow: "hidden"
          }
        }, img ? el("img", { src: img, alt: p.name, style: { width: "100%", height: "100%", objectFit: "cover" } }) : "🙏"),
        el("div", { style: { flex: 1 } },
          el("div", { style: { display: "flex", alignItems: "center", gap: "8px", flexWrap: "wrap" } },
            el("div", { className: "card-title" }, p.name),
            el("span", { className: `pill ${isLive ? "pill-green" : ""}` }, isLive ? "● LIVE" : "Offline")
          ),
          el("div", { style: { fontSize: "13px", color: "var(--muted)" } }, `📍 ${locDisplay} • ${p.experienceYears || 12}+ yrs exp`),
          el("div", { style: { fontSize: "12px", color: "var(--green)", fontWeight: "700", marginTop: "2px" } }, `★ ${p.rating || 4.9} • ⏰ ${p.availableTimeFrame || p.availabilityText || "Available"}`)
        )
      ),
      (p.biography || p.bio) ? el("p", { className: "card-desc" }, p.biography || p.bio) : null,
      el("div", { className: "chip-row" }, ...(p.specializations || []).slice(0, 4).map((sp) => el("span", { className: "pill" }, sp))),
      el("div", { className: "meta-row", style: { marginTop: "auto", paddingTop: "6px", borderTop: "1px solid var(--cream-dark)" } },
        el("div", {},
          el("div", { style: { fontSize: "11px", color: "var(--muted)" } }, "Starting Dakshina"),
          el("div", { className: "price-now" }, formatInr(p.startingPrice || 2500))
        ),
        el("button", { className: "btn btn-primary btn-sm", onclick: () => openBookingModal("pandit", p) }, "📅 Book Date & Time")
      )
    );
  }

  function renderPanditsPage() {
    const cities = ["ALL", ...Array.from(new Set(state.pandits.map((p) => p.city).filter(Boolean)))];
    const q = state.searchQuery.trim().toLowerCase();
    const list = state.pandits.filter((p) => {
      const cOk = state.panditCity === "ALL" || p.city === state.panditCity;
      const qOk = !q || [p.name, p.city, p.currentLocation, ...(p.specializations || [])].some((v) => String(v || "").toLowerCase().includes(q));
      return cOk && qOk;
    });

    return el("div", {},
      el("div", { className: "section-head", style: { marginTop: "4px" } },
        el("div", {},
          el("h1", { className: "section-title" }, "Book Verified Pandit Ji"),
          el("div", { className: "section-sub" }, "See LIVE availability, location & timing — instant dispatch to Pandit Ji & Admin")
        )
      ),
      el("div", { className: "filter-bar" },
        el("div", { className: "chip-row" },
          ...cities.map((c) =>
            el("button", { className: `filter-chip ${state.panditCity === c ? "active" : ""}`, onclick: () => { state.panditCity = c; render(); } }, c === "ALL" ? "All Cities" : c)
          )
        )
      ),
      el("div", { className: "cards-grid-2" }, ...list.map(renderPanditCard))
    );
  }

  function renderPujasPage() {
    return el("div", {},
      el("div", { className: "section-head", style: { marginTop: "4px" } },
        el("div", {},
          el("h1", { className: "section-title" }, "Puja, Katha & Vedic Havans"),
          el("div", { className: "section-sub" }, "Complete Vedic ceremonies arranged with Acharyas and authentic Samagri checklists")
        )
      ),
      el("div", { className: "cards-grid-3" },
        ...state.pujaServices.map((s) =>
          el("div", { className: "mantra-card" },
            el("div", { className: "meta-row" },
              el("span", { className: "pill" }, s.categoryTag || "Puja"),
              el("span", { style: { fontSize: "12px", color: "var(--muted)", fontWeight: "700" } }, `⏱ ${s.duration || "2–3 Hours"}`)
            ),
            el("div", { className: "card-title", style: { fontSize: "17px" } }, s.name),
            el("p", { style: { fontSize: "13px", color: "var(--muted)" } }, s.shortDescription || ""),
            Array.isArray(s.samagriRequirements) && s.samagriRequirements.length
              ? el("div", { style: { background: "var(--cream)", padding: "10px 12px", borderRadius: "10px", fontSize: "12px" } },
                  el("strong", { style: { color: "var(--maroon)" } }, "Key Samagri: "),
                  s.samagriRequirements.slice(0, 3).join(" • ")
                )
              : null,
            el("div", { className: "meta-row", style: { marginTop: "auto", paddingTop: "8px", borderTop: "1px solid var(--cream-dark)" } },
              el("span", { className: "price-now" }, formatInr(s.startingPrice || 3100)),
              el("button", { className: "btn btn-primary btn-sm", onclick: () => openBookingModal("puja", s) }, "Book Puja")
            )
          )
        )
      )
    );
  }

  function renderConsultancyPage() {
    return el("div", {},
      el("div", { className: "section-head", style: { marginTop: "4px" } },
        el("div", {},
          el("h1", { className: "section-title" }, "Expert Spiritual Consultancy"),
          el("div", { className: "section-sub" }, "1-on-1 Vedic Astrology, Kundli Milan, Vastu Shastra, Numerology & Tarot Guidance")
        )
      ),
      el("div", { className: "cards-grid-2" },
        ...state.consultancyServices.map((c) =>
          el("div", { className: "mantra-card" },
            el("div", { className: "meta-row" },
              el("span", { className: "pill" }, c.expertName || "Senior Acharya"),
              el("span", { className: "pill pill-green" }, c.duration || "30 Mins")
            ),
            el("div", { className: "card-title", style: { fontSize: "18px" } }, c.name),
            el("p", { style: { fontSize: "13px", color: "var(--muted)" } }, c.shortDescription || ""),
            el("div", { className: "chip-row" }, ...(c.modes || ["PHONE", "VIDEO"]).map((m) => el("span", { className: "pill" }, m))),
            el("div", { className: "meta-row", style: { marginTop: "auto", paddingTop: "8px", borderTop: "1px solid var(--cream-dark)" } },
              el("span", { className: "price-now" }, formatInr(c.fee || 999)),
              el("button", { className: "btn btn-primary btn-sm", onclick: () => openBookingModal("consultancy", c) }, "Book Session")
            )
          )
        )
      )
    );
  }

  function renderMantrasPage() {
    const categories = ["ALL", ...Array.from(new Set(state.mantras.map((m) => m.category).filter(Boolean)))];
    const q = state.searchQuery.trim().toLowerCase();
    const list = state.mantras.filter((m) => {
      const catOk = state.mantraCategory === "ALL" || m.category === state.mantraCategory;
      const qOk = !q || [m.title, m.deity, m.category, m.sanskritText, m.meaning].some((v) => String(v || "").toLowerCase().includes(q));
      return catOk && qOk;
    });

    return el("div", {},
      renderMp3PlayerDeck(),
      el("div", { className: "section-head", style: { marginTop: "6px" } },
        el("div", {},
          el("h1", { className: "section-title" }, "Mantras & Bhajans Library"),
          el("div", { className: "section-sub" }, "Updated live from Backend Admin Panel — tap any mantra to play MP3 or start 108 Jaap")
        )
      ),
      el("div", { className: "filter-bar" },
        el("div", { className: "chip-row" },
          ...categories.map((cat) =>
            el("button", {
              className: `filter-chip ${state.mantraCategory === cat ? "active" : ""}`,
              onclick: () => { state.mantraCategory = cat; render(); }
            }, cat === "ALL" ? `All (${state.mantras.length})` : cat)
          )
        )
      ),
      list.length
        ? el("div", { className: "cards-grid-2" }, ...list.map(renderMantraCard))
        : el("div", { style: { textAlign: "center", padding: "40px", background: "var(--white)", borderRadius: "16px" } }, "No mantras match your search.")
    );
  }

  function renderWishlistPage() {
    const items = state.products.filter((p) => state.wishlist.has(p.id));
    return el("div", {},
      el("div", { className: "section-head", style: { marginTop: "4px" } },
        el("div", {},
          el("h1", { className: "section-title" }, `Saved Wishlist (${items.length})`),
          el("div", { className: "section-sub" }, "Your favourite sacred items ready to move to cart")
        )
      ),
      items.length
        ? el("div", { className: "cards-grid" }, ...items.map(renderProductCard))
        : el("div", { style: { textAlign: "center", padding: "50px 20px", background: "var(--white)", borderRadius: "18px", border: "1px solid var(--gold-border)" } },
            el("div", { style: { fontSize: "42px", marginBottom: "8px" } }, "🤍"),
            el("p", { style: { color: "var(--muted)", marginBottom: "14px" } }, "No items saved to your wishlist yet."),
            el("button", { className: "btn btn-primary", onclick: () => { state.activePage = "shop"; render(); } }, "Explore Sacred Shop")
          )
    );
  }

  function renderAccountPage() {
    if (!state.user) {
      return el("div", {
        style: {
          maxWidth: "520px", margin: "30px auto", textAlign: "center",
          background: "var(--white)", border: "1.5px solid var(--gold-border)",
          borderRadius: "22px", padding: "36px 24px", boxShadow: "var(--shadow-sm)"
        }
      },
        el("div", { style: { fontSize: "52px", marginBottom: "10px" } }, "🙏"),
        el("h2", { className: "serif", style: { color: "var(--maroon)", marginBottom: "8px" } }, "Sign In to Your Devotee Account"),
        el("p", { style: { fontSize: "14px", color: "var(--muted)", marginBottom: "20px" } }, "Track live product orders, Pandit Ji bookings, Puja appointments, and receive real-time confirmation notifications from our store team."),
        el("div", { style: { display: "flex", gap: "10px", justifyContent: "center", flexWrap: "wrap" } },
          el("button", { className: "btn btn-primary", onclick: () => openAuthModal("signin") }, "User Sign In"),
          el("button", { className: "btn btn-outline", onclick: () => openAuthModal("signup") }, "Create User Registration")
        )
      );
    }

    const tabs = [
      ["orders", `Orders (${state.orders.length})`],
      ["pandit", `Pandit Ji (${state.panditBookings.length})`],
      ["puja", `Puja & Katha (${state.pujaBookings.length})`],
      ["consultancy", `Consultancy (${state.consultancyBookings.length})`]
    ];

    const renderList = () => {
      if (state.accountTab === "orders") {
        if (!state.orders.length) return el("div", { style: { padding: "30px", textAlign: "center", color: "var(--muted)" } }, "No orders placed yet.");
        return el("div", { style: { display: "flex", flexDirection: "column", gap: "14px" } },
          ...state.orders.map((o) => {
            const stepIdx = ORDER_STEPS.indexOf(o.currentStep || "PLACED");
            return el("div", { className: "mantra-card" },
              el("div", { className: "meta-row" },
                el("strong", { style: { color: "var(--maroon)" } }, o.id),
                el("span", { className: `pill ${o.status === "CANCELLED" ? "pill-red" : "pill-green"}` }, o.status === "CANCELLED" ? "CANCELLED" : (o.currentStep || "PLACED").replace(/_/g, " "))
              ),
              el("div", { style: { fontSize: "13px", color: "var(--muted)" } },
                (o.items || []).map((i) => `${i.name} × ${i.quantity}`).join(", ") || "Spiritual Shop Order"
              ),
              el("div", { className: "meta-row" },
                el("span", { style: { fontSize: "13px" } }, `Payment: ${o.paymentMethod || "COD"}`),
                el("strong", { className: "price-now" }, formatInr(o.totalAmount || 0))
              ),
              o.status !== "CANCELLED"
                ? el("div", { className: "timeline-row" },
                    ...ORDER_STEPS.map((st, idx) =>
                      el("span", { className: `timeline-step ${idx <= stepIdx ? "done" : ""}` }, `${idx <= stepIdx ? "✓ " : ""}${st.replace(/_/g, " ")}`)
                    )
                  )
                : null
            );
          })
        );
      }

      const items = state.accountTab === "pandit"
        ? state.panditBookings
        : state.accountTab === "puja"
          ? state.pujaBookings
          : state.consultancyBookings;

      if (!items.length) return el("div", { style: { padding: "30px", textAlign: "center", color: "var(--muted)" } }, "No bookings in this section yet.");
      return el("div", { style: { display: "flex", flexDirection: "column", gap: "14px" } },
        ...items.map((b) =>
          el("div", { className: "mantra-card" },
            el("div", { className: "meta-row" },
              el("strong", { style: { color: "var(--maroon)" } }, b.panditName || b.serviceName || b.id),
              el("span", { className: `pill ${b.status === "CANCELLED" ? "pill-red" : "pill-green"}` }, b.status || "UPCOMING")
            ),
            el("div", { style: { fontSize: "13px", color: "var(--ink)" } }, `📅 ${b.preferredDate || b.date || "Scheduled"} • ⏰ ${b.preferredTime || b.timeSlot || "TBD"}`),
            b.pujaType ? el("div", { style: { fontSize: "13px", color: "var(--muted)" } }, `Ritual: ${b.pujaType}`) : null,
            b.samagriOption ? el("div", { style: { fontSize: "12.5px", color: "var(--maroon)", fontWeight: "600" } }, `🪔 Samagri: ${String(b.samagriOption).replace(/_/g, " ")}${b.panditVerificationStatus ? ` • Pandit: ${b.panditVerificationStatus}` : ""}`) : null,
            b.panditNote ? el("div", { style: { fontSize: "12px", color: "var(--green)" } }, `Pandit Note: ${b.panditNote}`) : null,
            b.address ? el("div", { style: { fontSize: "12px", color: "var(--muted)" } }, `📍 ${b.address}`) : null,
            el("div", { className: "meta-row" },
              el("span", { style: { fontSize: "12px", color: "var(--muted)" } }, `ID: ${b.id}`),
              el("strong", { className: "price-now" }, formatInr(b.totalAmount || b.totalEstimatedAmount || b.fee || b.amount || 0))
            )
          )
        )
      );
    };

    return el("div", {},
      el("div", {
        style: {
          background: "var(--white)", border: "1px solid var(--gold-border)", borderRadius: "18px",
          padding: "20px 22px", marginBottom: "20px", display: "flex", alignItems: "center",
          justifyContent: "space-between", gap: "12px", flexWrap: "wrap"
        }
      },
        el("div", {},
          el("h2", { className: "serif", style: { color: "var(--maroon)" } }, state.user.displayName || "Devotee"),
          el("div", { style: { fontSize: "13px", color: "var(--muted)" } }, state.user.email || "")
        ),
        el("div", { style: { display: "flex", gap: "8px", flexWrap: "wrap" } },
          state.myPanditApp
            ? el("button", {
                className: "btn btn-saffron btn-sm",
                onclick: () => { state.activePage = "pandit_portal"; render(); }
              }, state.myPanditApp.verificationStatus === "APPROVED" ? (state.myPanditApp.isLiveOnline ? "🙏 My Pandit Dashboard (● LIVE)" : "🙏 My Pandit Dashboard (Offline)") : "🙏 My Pandit Dashboard")
            : null,
          el("button", { className: "btn btn-outline btn-sm", onclick: openNotificationsDrawer }, `🔔 Notifications (${state.notifications.filter((n) => !(n.readFlag ?? n.read)).length})`),
          el("button", {
            className: "btn btn-outline btn-sm",
            onclick: async () => {
              await fb.signOut(state.auth);
              showToast("Signed out");
            }
          }, "Sign Out")
        )
      ),
      el("div", { className: "chip-row", style: { marginBottom: "16px" } },
        ...tabs.map(([id, label]) =>
          el("button", { className: `filter-chip ${state.accountTab === id ? "active" : ""}`, onclick: () => { state.accountTab = id; render(); } }, label)
        )
      ),
      renderList()
    );
  }

  // ==================== PANDIT JI LOGIN, REGISTRATION & LIVE DASHBOARD PORTAL ====================
  function compressWebProfilePhoto(file) {
    return new Promise((resolve, reject) => {
      if (!file || !/^image\/(png|jpeg|jpg|webp)$/i.test(file.type)) {
        reject(new Error("Please choose a JPG, PNG, or WebP photo."));
        return;
      }
      const reader = new FileReader();
      reader.onerror = () => reject(new Error("Could not read photo."));
      reader.onload = () => {
        const img = new Image();
        img.onerror = () => reject(new Error("Invalid image file."));
        img.onload = () => {
          const maxEdge = 480;
          let w = img.width, h = img.height;
          if (w > maxEdge || h > maxEdge) {
            const ratio = Math.min(maxEdge / w, maxEdge / h);
            w = Math.max(1, Math.round(w * ratio));
            h = Math.max(1, Math.round(h * ratio));
          }
          const canvas = document.createElement("canvas");
          canvas.width = w;
          canvas.height = h;
          canvas.getContext("2d").drawImage(img, 0, 0, w, h);
          let out = canvas.toDataURL("image/jpeg", 0.72);
          if (out.length > 260000) out = canvas.toDataURL("image/jpeg", 0.5);
          resolve(out);
        };
        img.src = reader.result;
      };
      reader.readAsDataURL(file);
    });
  }

  function renderPanditRegistrationForm(existingApp) {
    const app = existingApp || {};
    const dobParts = String(app.dateOfBirth || "15-08-1988").split("-");
    let photoDataUrl = sanitizeImageUrl(app.profileImageUrl || "");
    const defaultSkills = [
      "Griha Pravesh", "Satyanarayan Katha", "Rudrabhishek", "Navagraha Shanti",
      "Vastu Shanti", "Vivah Sanskar", "Mundan Sanskar", "Shrimad Bhagwat Katha",
      "Sundarkand Path", "Mahamrityunjaya Jaap", "Ganesh Puja", "Lakshmi Puja"
    ];
    const defaultLangs = ["Hindi", "Sanskrit", "English", "Marathi", "Gujarati", "Bengali", "Bhojpuri", "Punjabi"];
    const selectedSkills = new Set(Array.isArray(app.skills) && app.skills.length ? app.skills : ["Griha Pravesh", "Satyanarayan Katha"]);
    const selectedLangs = new Set(Array.isArray(app.languages) && app.languages.length ? app.languages : ["Hindi", "Sanskrit"]);

    const firstIn = el("input", { className: "field-input", value: app.firstName || "", placeholder: "Real First Name *" });
    const lastIn = el("input", { className: "field-input", value: app.lastName || "", placeholder: "Real Last Name *" });
    const dobDayIn = el("select", { className: "field-input" }, ...Array.from({ length: 31 }, (_, i) => String(i + 1).padStart(2, "0")).map((d) => el("option", { value: d, selected: dobParts[0] === d }, d)));
    const dobMonthIn = el("select", { className: "field-input" }, ...["01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"].map((m) => el("option", { value: m, selected: dobParts[1] === m }, m)));
    const dobYearIn = el("select", { className: "field-input" }, ...Array.from({ length: 65 }, (_, i) => String(2007 - i)).map((y) => el("option", { value: y, selected: dobParts[2] === y }, y)));
    const genderIn = el("select", { className: "field-input" }, ...["Male", "Female", "Other"].map((g) => el("option", { value: g, selected: (app.gender || "Male") === g }, g)));

    const mobileIn = el("input", { className: "field-input", value: app.mobile || "", placeholder: "10-digit Mobile Number *" });
    const waIn = el("input", { className: "field-input", value: app.whatsappNumber || "", placeholder: "WhatsApp Number" });
    const sameWaChk = el("input", { type: "checkbox", onchange: () => { if (sameWaChk.checked) waIn.value = mobileIn.value; } });
    const emailIn = el("input", { className: "field-input", type: "email", value: app.email || state.user?.email || "", placeholder: "Gmail / Email ID *" });
    const passIn = el("input", { className: "field-input", type: "password", placeholder: "Create Login Password (min 6 chars) *" });

    const qualIn = el("input", { className: "field-input", value: app.qualification || "", placeholder: "e.g., Acharya in Vedic Karmakand, Shastri *" });
    const expIn = el("input", { className: "field-input", type: "number", min: 0, max: 70, value: app.experienceYears ?? 5 });
    const cityIn = el("input", { className: "field-input", value: app.city || "", placeholder: "City (e.g., Varanasi, Delhi) *" });
    const stateIn = el("input", { className: "field-input", value: app.state || "", placeholder: "State (e.g., Uttar Pradesh) *" });
    const curLocIn = el("input", { className: "field-input", value: app.currentLocation || "", placeholder: "Current Location / Area *" });
    const addrIn = el("textarea", { className: "field-input", rows: 2, value: app.address || "", placeholder: "Complete Residential / Ashram Address *" });

    const fromTimeIn = el("input", { className: "field-input", value: app.availableFromTime || "06:00 AM", placeholder: "e.g., 06:00 AM" });
    const toTimeIn = el("input", { className: "field-input", value: app.availableToTime || "09:00 PM", placeholder: "e.g., 09:00 PM" });

    const bioWordLabel = el("span", { style: { fontSize: "12px", color: "var(--muted)" } }, "0 words (Optional — supports 1,000+ words)");
    const bioIn = el("textarea", {
      className: "field-input",
      rows: 5,
      value: app.bio || "",
      placeholder: "Optional Bio: Share your Vedic lineage, Guru Parampara, major Kathas & Pujas performed (1,000+ words supported)...",
      oninput: () => {
        const words = bioIn.value.trim() ? bioIn.value.trim().split(/\s+/).length : 0;
        bioWordLabel.textContent = `${words} word${words === 1 ? "" : "s"} (Optional — supports 1,000+ words)`;
      }
    });
    if (app.bio) {
      const w = String(app.bio).trim().split(/\s+/).filter(Boolean).length;
      bioWordLabel.textContent = `${w} words (Optional — supports 1,000+ words)`;
    }

    // Optional private Bank / UPI fields
    const holderIn = el("input", { className: "field-input", value: app.bankAccountHolderName || "", placeholder: "Account Holder Name (Optional — Admin can also add)" });
    const bankNameIn = el("input", { className: "field-input", value: app.bankName || "", placeholder: "Bank Name (Optional)" });
    const accNumIn = el("input", { className: "field-input", value: app.bankAccountNumber || "", placeholder: "Bank Account Number (Optional)" });
    const ifscIn = el("input", { className: "field-input", value: app.bankIfscCode || "", placeholder: "IFSC Code (Optional)" });
    const upiIn = el("input", { className: "field-input", value: app.upiId || "", placeholder: "UPI ID (Optional)" });

    const photoPreview = el("div", {
      style: {
        width: "82px", height: "82px", borderRadius: "16px", background: "var(--cream)",
        border: "1.5px dashed var(--gold)", display: "grid", placeItems: "center", overflow: "hidden", flexShrink: 0
      }
    });
    const renderPhotoPreview = () => {
      clearEl(photoPreview);
      if (photoDataUrl) {
        photoPreview.appendChild(el("img", { src: photoDataUrl, alt: "Profile", style: { width: "100%", height: "100%", objectFit: "cover" } }));
      } else {
        photoPreview.appendChild(el("span", { style: { fontSize: "28px" } }, "📷"));
      }
    };
    renderPhotoPreview();

    const photoInput = el("input", {
      type: "file",
      accept: "image/png,image/jpeg,image/webp",
      onchange: async (e) => {
        const f = e.target.files?.[0];
        if (!f) return;
        try {
          photoDataUrl = await compressWebProfilePhoto(f);
          renderPhotoPreview();
          showToast("Profile photo uploaded & ready!", "success");
        } catch (err) {
          showToast(err?.message || "Could not process photo.", "error");
        }
      }
    });

    const skillsWrap = el("div", { className: "chip-row" });
    const customSkillIn = el("input", { className: "field-input", placeholder: "Add custom Puja / Katha..." });
    const drawSkills = () => {
      clearEl(skillsWrap);
      Array.from(new Set([...defaultSkills, ...selectedSkills])).forEach((sk) => {
        const active = selectedSkills.has(sk);
        skillsWrap.appendChild(el("button", {
          type: "button",
          className: `filter-chip ${active ? "active" : ""}`,
          onclick: () => { if (active) selectedSkills.delete(sk); else selectedSkills.add(sk); drawSkills(); }
        }, `${active ? "✓ " : "+ "}${sk}`));
      });
    };
    drawSkills();

    const langsWrap = el("div", { className: "chip-row" });
    const drawLangs = () => {
      clearEl(langsWrap);
      Array.from(new Set([...defaultLangs, ...selectedLangs])).forEach((lg) => {
        const active = selectedLangs.has(lg);
        langsWrap.appendChild(el("button", {
          type: "button",
          className: `filter-chip ${active ? "active" : ""}`,
          onclick: () => { if (active) selectedLangs.delete(lg); else selectedLangs.add(lg); drawLangs(); }
        }, `${active ? "✓ " : "+ "}${lg}`));
      });
    };
    drawLangs();

    const errBox = el("div", { style: { color: "var(--red)", fontWeight: "700", fontSize: "13px" } });
    const submitBtn = el("button", {
      type: "button",
      className: "btn btn-primary",
      style: { width: "100%" },
      onclick: async () => {
        errBox.textContent = "";
        if (!state.auth || !state.db) { errBox.textContent = "Connecting to Firebase... try again shortly."; return; }
        const firstName = firstIn.value.trim();
        const lastName = lastIn.value.trim();
        const mobile = mobileIn.value.replace(/[^0-9]/g, "").slice(-15);
        const email = emailIn.value.trim();
        const currentLocation = curLocIn.value.trim() || cityIn.value.trim();
        if (!firstName || !lastName) { errBox.textContent = "Please enter First Name and Last Name."; return; }
        if (mobile.length < 10) { errBox.textContent = "Please enter a valid 10-digit Mobile Number."; return; }
        if (!email || !email.includes("@")) { errBox.textContent = "Please enter a valid Gmail / Email ID."; return; }
        if (!currentLocation) { errBox.textContent = "Please enter your Current Location / City."; return; }
        if (!selectedSkills.size) { errBox.textContent = "Select at least one Puja / Katha skill."; return; }
        if (!selectedLangs.size) { errBox.textContent = "Select at least one Language."; return; }
        if (!state.user && passIn.value.length < 6) { errBox.textContent = "Please create a Login Password (min 6 characters)."; return; }

        submitBtn.disabled = true;
        submitBtn.textContent = "Submitting Application...";
        try {
          let uid = state.user?.uid;
          if (!uid) {
            const cred = await fb.createUserWithEmailAndPassword(state.auth, email, passIn.value);
            uid = cred.user.uid;
            await fb.updateProfile(cred.user, { displayName: `${firstName} ${lastName}` });
            await fb.setDoc(fb.doc(state.db, "users", uid), {
              userId: uid,
              fullName: `${firstName} ${lastName}`,
              email,
              mobile,
              avatarIndex: 0,
              wishlistIds: [],
              recentSearches: [],
              createdAt: fb.serverTimestamp(),
              updatedAt: fb.serverTimestamp()
            }, { merge: true });
          }
          const fromT = fromTimeIn.value.trim() || "06:00 AM";
          const toT = toTimeIn.value.trim() || "09:00 PM";
          const dob = `${dobDayIn.value}-${dobMonthIn.value}-${dobYearIn.value}`;
          const payload = {
            userId: uid,
            firstName,
            lastName,
            mobile,
            whatsappNumber: (sameWaChk.checked ? mobile : waIn.value.replace(/[^0-9]/g, "").slice(-15)) || mobile,
            email,
            dateOfBirth: dob,
            gender: genderIn.value || "Male",
            qualification: qualIn.value.trim() || "Vedic Pandit",
            experienceYears: Math.max(0, Math.min(70, Number(expIn.value) || 0)),
            skills: Array.from(selectedSkills),
            languages: Array.from(selectedLangs),
            city: cityIn.value.trim() || currentLocation,
            state: stateIn.value.trim(),
            currentLocation,
            address: addrIn.value.trim() || currentLocation,
            availableFromTime: fromT,
            availableToTime: toT,
            availabilityTimeFrame: `${fromT} - ${toT}`,
            bio: bioIn.value.trim(),
            profileImageUrl: photoDataUrl || "",
            bankAccountHolderName: holderIn.value.trim(),
            bankName: bankNameIn.value.trim(),
            bankAccountNumber: accNumIn.value.trim(),
            bankIfscCode: ifscIn.value.trim().toUpperCase(),
            upiId: upiIn.value.trim(),
            verificationStatus: "PENDING",
            bankVerified: false,
            isLiveOnline: false,
            livePanditId: `pandit_${uid}`,
            submittedAt: fb.serverTimestamp(),
            updatedAt: fb.serverTimestamp()
          };
          await fb.setDoc(fb.doc(state.db, "panditApplications", uid), payload, { merge: true });

          // Also save locked PENDING profile into unified /pandits/pandit_{uid} (zero bank/UPI fields!)
          const realFullName = `${firstName} ${lastName}`.trim();
          const displayName = /^(pt\.|acharya)/i.test(realFullName) ? realFullName : `Pt. ${realFullName}`;
          const resolvedCity = cityIn.value.trim() || currentLocation;
          const resolvedState = stateIn.value.trim();
          const unifiedPanditPayload = {
            panditUserId: uid,
            name: displayName,
            firstName,
            lastName,
            title: qualIn.value.trim() || "Vedic Pandit & Karmakandi Acharya",
            qualification: qualIn.value.trim() || "Vedic Acharya",
            qualifications: [qualIn.value.trim() || "Vedic Acharya"],
            gender: genderIn.value || "Male",
            experienceYears: Math.max(0, Math.min(70, Number(expIn.value) || 0)),
            city: resolvedCity,
            state: resolvedState,
            currentLocation,
            availableFromTime: fromT,
            availableToTime: toT,
            availableTimeFrame: `${fromT} - ${toT}`,
            availabilityText: "Pending Admin Verification",
            availabilityStatus: "PENDING_VERIFICATION",
            languages: Array.from(selectedLangs),
            specializations: Array.from(selectedSkills),
            biography: bioIn.value.trim(),
            imageUrl: photoDataUrl || "",
            serviceLocations: Array.from(new Set([resolvedCity, resolvedState, "Online Video Puja"].filter(Boolean))),
            availableDates: ["Tomorrow", "This Weekend", "Next Week"],
            startingPrice: 2100,
            rating: 4.9,
            reviewCount: 0,
            active: false,
            isLiveOnline: false,
            isVerified: false,
            verificationStatus: "PENDING",
            createdAt: fb.serverTimestamp(),
            updatedAt: fb.serverTimestamp()
          };
          try {
            await fb.setDoc(fb.doc(state.db, "pandits", `pandit_${uid}`), unifiedPanditPayload, { merge: true });
          } catch {}

          // Persist Registration Complete notification into Pandit Ji's notifications inbox
          try {
            await fb.setDoc(fb.doc(state.db, "users", uid, "notifications", `pandit_reg_${uid}_${Date.now()}`), {
              title: "Pandit Ji Registration Complete!",
              message: `Namaste ${displayName}! आपका रजिस्ट्रेशन सफलतापूर्वक पूर्ण हुआ। आपका सेपरेट अकाउंट बन गया है और बैकएंड एडमिन वेरिफिकेशन के लिए भेज दिया गया है। एडमिन अप्रूवल व वेरिफिकेशन के बाद आपकी प्रोफाइल लाइव होगी।`,
              category: "Pandit Portal",
              readFlag: false,
              createdAt: fb.serverTimestamp(),
              updatedAt: fb.serverTimestamp()
            });
          } catch {}

          state.myPanditApp = { id: uid, ...payload };
          state.showPanditRegForm = false;
          state.panditRegSuccessBanner = true;
          showToast("✅ Successful Registration Complete! आपका सेपरेट अकाउंट बन गया है और बैकएंड एडमिन वेरिफिकेशन के लिए भेज दिया गया है।", "success");
          render();
        } catch (err) {
          errBox.textContent = err?.message || "Submission failed.";
          submitBtn.disabled = false;
          submitBtn.textContent = "Submit Pandit Ji Registration";
        }
      }
    }, existingApp ? "Update & Resubmit Application" : "Submit Pandit Ji Registration");

    return el("div", {
      style: {
        background: "var(--white)", border: "1.5px solid var(--gold-border)",
        borderRadius: "20px", padding: "22px", display: "flex", flexDirection: "column", gap: "16px"
      }
    },
      el("div", { className: "meta-row" },
        el("h2", { className: "serif", style: { color: "var(--maroon)", fontSize: "22px" } }, "New Pandit Ji Registration Form"),
        el("button", { className: "btn btn-outline btn-sm", onclick: () => { state.showPanditRegForm = false; render(); } }, "Close Form")
      ),
      // Photo Upload
      el("div", { style: { display: "flex", alignItems: "center", gap: "14px", flexWrap: "wrap", padding: "12px", background: "var(--cream)", borderRadius: "14px" } },
        photoPreview,
        el("div", { style: { flex: 1, minWidth: "200px" } },
          el("div", { style: { fontWeight: "800", color: "var(--maroon)", marginBottom: "4px" } }, "Upload Pandit Ji Profile Photo"),
          el("div", { style: { fontSize: "12px", color: "var(--muted)", marginBottom: "6px" } }, "Clear photo shown on your public verified profile after Admin approval."),
          photoInput
        )
      ),
      el("div", { className: "form-grid" },
        el("div", {}, el("label", { className: "field-label" }, "First Name (Real Name) *"), firstIn),
        el("div", {}, el("label", { className: "field-label" }, "Last Name *"), lastIn),
        el("div", {},
          el("label", { className: "field-label" }, "Date of Birth (Date / Month / Year) *"),
          el("div", { style: { display: "grid", gridTemplateColumns: "1fr 1fr 1.3fr", gap: "6px" } }, dobDayIn, dobMonthIn, dobYearIn)
        ),
        el("div", {}, el("label", { className: "field-label" }, "Gender *"), genderIn),
        el("div", {}, el("label", { className: "field-label" }, "Mobile Number *"), mobileIn),
        el("div", {},
          el("label", { className: "field-label" }, "WhatsApp Number"),
          waIn,
          el("label", { style: { fontSize: "12px", display: "flex", alignItems: "center", gap: "6px", marginTop: "4px" } }, sameWaChk, "Same as Mobile Number")
        ),
        el("div", {}, el("label", { className: "field-label" }, "Gmail / Email ID *"), emailIn),
        !state.user
          ? el("div", {}, el("label", { className: "field-label" }, "Create Password for Pandit Login *"), passIn)
          : el("div", {}, el("label", { className: "field-label" }, "Signed In Account"), el("div", { style: { padding: "10px", background: "var(--cream)", borderRadius: "10px", fontSize: "13px" } }, state.user.email)),
        el("div", {}, el("label", { className: "field-label" }, "Qualification *"), qualIn),
        el("div", {}, el("label", { className: "field-label" }, "Experience (Years) *"), expIn),
        el("div", {}, el("label", { className: "field-label" }, "City *"), cityIn),
        el("div", {}, el("label", { className: "field-label" }, "State *"), stateIn),
        el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Current Location / Area *"), curLocIn),
        el("div", { className: "form-full" }, el("label", { className: "field-label" }, "Complete Address *"), addrIn),
        el("div", {}, el("label", { className: "field-label" }, "Available From Time *"), fromTimeIn),
        el("div", {}, el("label", { className: "field-label" }, "Available To Time *"), toTimeIn)
      ),
      el("div", {},
        el("label", { className: "field-label" }, "Pujas, Kathas & Vedic Skills (Select all you perform) *"),
        skillsWrap,
        el("div", { style: { display: "flex", gap: "8px", marginTop: "8px" } },
          customSkillIn,
          el("button", {
            type: "button",
            className: "btn btn-outline btn-sm",
            onclick: () => {
              const v = customSkillIn.value.trim();
              if (v) { selectedSkills.add(v); customSkillIn.value = ""; drawSkills(); }
            }
          }, "+ Add Puja")
        )
      ),
      el("div", {},
        el("label", { className: "field-label" }, "Languages Known *"),
        langsWrap
      ),
      el("div", {},
        el("div", { className: "meta-row", style: { marginBottom: "4px" } },
          el("label", { className: "field-label", style: { marginBottom: 0 } }, "Biography (Optional — 1,000+ words supported)"),
          bioWordLabel
        ),
        bioIn
      ),
      el("div", { style: { padding: "14px", borderRadius: "14px", background: "var(--cream)", border: "1px solid var(--gold-border)" } },
        el("div", { style: { fontWeight: "800", color: "var(--maroon)", marginBottom: "4px", fontSize: "13.5px" } }, "🔒 Private Bank Account & UPI Details (Optional)"),
        el("div", { style: { fontSize: "12px", color: "var(--muted)", marginBottom: "10px" } }, "Optional during registration — Admin can also add/verify your Bank Account, IFSC & UPI securely in the Admin Panel. Never shown to customers."),
        el("div", { className: "form-grid" },
          el("div", {}, el("label", { className: "field-label" }, "Account Holder Name"), holderIn),
          el("div", {}, el("label", { className: "field-label" }, "Bank Name"), bankNameIn),
          el("div", {}, el("label", { className: "field-label" }, "Account Number"), accNumIn),
          el("div", {}, el("label", { className: "field-label" }, "IFSC Code"), ifscIn),
          el("div", { className: "form-full" }, el("label", { className: "field-label" }, "UPI ID"), upiIn)
        )
      ),
      errBox,
      submitBtn
    );
  }

  function renderPanditPortalPage() {
    // 1. Not signed in: Pandit Ji Login + New Pandit Registration CTA
    if (!state.user) {
      if (state.showPanditRegForm) {
        return el("div", { style: { maxWidth: "820px", margin: "0 auto" } }, renderPanditRegistrationForm(null));
      }
      const emailIn = el("input", { className: "field-input", type: "email", placeholder: "Pandit Ji Registered Gmail / Email *" });
      const passIn = el("input", { className: "field-input", type: "password", placeholder: "Password *" });
      const errBox = el("div", { style: { color: "var(--red)", fontSize: "13px", fontWeight: "700" } });
      const loginBtn = el("button", {
        className: "btn btn-primary",
        style: { width: "100%" },
        onclick: async () => {
          errBox.textContent = "";
          if (!state.auth) { errBox.textContent = "Connecting to Firebase..."; return; }
          if (!emailIn.value.trim() || !passIn.value) { errBox.textContent = "Enter email and password."; return; }
          loginBtn.disabled = true;
          try {
            await fb.signInWithEmailAndPassword(state.auth, emailIn.value.trim(), passIn.value);
            showToast("Signed in to Pandit Ji Portal!", "success");
          } catch (err) {
            errBox.textContent = err?.message || "Login failed.";
            loginBtn.disabled = false;
          }
        }
      }, "Pandit Ji Sign In / Login");

      return el("div", { style: { maxWidth: "560px", margin: "12px auto", display: "flex", flexDirection: "column", gap: "18px" } },
        el("div", { style: { background: "var(--white)", border: "1.5px solid var(--gold-border)", borderRadius: "20px", padding: "26px", display: "flex", flexDirection: "column", gap: "12px" } },
          el("div", { style: { textAlign: "center" } },
            el("div", { style: { fontSize: "44px" } }, "🙏"),
            el("h1", { className: "serif", style: { color: "var(--maroon)", fontSize: "24px" } }, "Pandit Ji Login & Partner Portal"),
            el("p", { style: { fontSize: "13px", color: "var(--muted)" } }, "Sign in to toggle LIVE availability ON/OFF, update location & timing, and verify/confirm incoming Puja & Samagri requests.")
          ),
          el("div", { className: "chip-row", style: { justifyContent: "center" } },
            el("button", { className: "filter-chip active", onclick: () => { state.showPanditRegForm = false; render(); } }, "Sign In"),
            el("button", { className: "filter-chip", onclick: () => { state.showPanditRegForm = true; render(); } }, "Sign Up (New Pandit Ji)")
          ),
          el("div", {}, el("label", { className: "field-label" }, "Registered Email / Gmail"), emailIn),
          el("div", {}, el("label", { className: "field-label" }, "Password"), passIn),
          errBox,
          loginBtn,
          el("button", {
            className: "btn btn-outline btn-sm",
            onclick: async () => {
              if (!emailIn.value.trim()) { errBox.textContent = "Enter your email first to reset password."; return; }
              try {
                await fb.sendPasswordResetEmail(state.auth, emailIn.value.trim());
                showToast("Password reset link sent to your email!", "success");
              } catch (e) { errBox.textContent = e?.message || "Reset failed."; }
            }
          }, "Forgot Password?")
        ),
        el("div", { style: { background: "linear-gradient(135deg, var(--maroon-dark), var(--maroon))", color: "#fff", borderRadius: "20px", padding: "24px", textAlign: "center" } },
          el("h3", { className: "serif", style: { color: "#ffd57e", marginBottom: "6px" } }, "New Pandit Ji Registration"),
          el("p", { style: { fontSize: "13px", opacity: 0.9, marginBottom: "14px" } }, "Join The Spiritual Shop! Fill out your Vedic profile, upload your photo, skills, location & timing. Once Admin verifies your profile, go LIVE instantly."),
          el("button", {
            className: "btn btn-gold",
            onclick: () => { state.showPanditRegForm = true; render(); }
          }, "📝 Open New Pandit Ji Registration Form")
        )
      );
    }

    // 2. Signed in: Check Pandit Application Status
    const app = state.myPanditApp;
    const handlePanditLogout = async () => {
      try { await fb.signOut(state.auth); } catch {}
      state.showPanditRegForm = false;
      state.panditRegSuccessBanner = false;
      state.myPanditApp = null;
      navigate("home");
    };

    // Only allow opening registration form if NOT yet registered OR if Admin explicitly REJECTED and asked for corrections
    const canOpenForm = !app || (app.verificationStatus === "REJECTED" && state.showPanditRegForm);
    if (canOpenForm) {
      return el("div", { style: { maxWidth: "820px", margin: "0 auto", display: "flex", flexDirection: "column", gap: "14px" } },
        !app
          ? el("div", { style: { background: "var(--saffron-soft)", border: "1px solid var(--gold-border)", borderRadius: "14px", padding: "14px 18px", display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: "8px" } },
              el("div", {},
                el("strong", { style: { color: "var(--maroon)" } }, `Signed in as ${state.user.email}`),
                el("div", { style: { fontSize: "12.5px", color: "var(--muted)" } }, "Complete your Pandit Ji Registration Form below to submit your profile to Backend Admin for verification.")
              ),
              el("button", { className: "btn btn-outline btn-sm", onclick: handlePanditLogout }, "Logout")
            )
          : null,
        renderPanditRegistrationForm(app)
      );
    }

    const status = app.verificationStatus || "PENDING";
    const fullName = `${app.firstName || ""} ${app.lastName || ""}`.trim() || "Pandit Ji";

    // Approved Pandit Live Controls & Incoming Bookings
    const cityIn = el("input", { className: "field-input", value: app.city || "", placeholder: "City" });
    const stateIn = el("input", { className: "field-input", value: app.state || "", placeholder: "State" });
    const locIn = el("input", { className: "field-input", value: app.currentLocation || "", placeholder: "Current Location / Area" });
    const timeIn = el("input", { className: "field-input", value: app.availabilityTimeFrame || "06:00 AM - 09:00 PM", placeholder: "e.g., 06:00 AM - 09:00 PM" });

    const syncLivePresence = async (nextLive) => {
      try {
        const uid = state.user.uid;
        const nextCity = cityIn.value.trim() || app.city || "India";
        const nextState = stateIn.value.trim() || app.state || "";
        const nextLoc = locIn.value.trim() || app.currentLocation || nextCity;
        const nextFrame = timeIn.value.trim() || app.availabilityTimeFrame || "06:00 AM - 09:00 PM";
        await fb.updateDoc(fb.doc(state.db, "panditApplications", uid), {
          isLiveOnline: nextLive,
          city: nextCity,
          state: nextState,
          currentLocation: nextLoc,
          availabilityTimeFrame: nextFrame,
          updatedAt: fb.serverTimestamp()
        });
        if (app.livePanditId) {
          await fb.updateDoc(fb.doc(state.db, "pandits", app.livePanditId), {
            isLiveOnline: nextLive,
            city: nextCity,
            state: nextState,
            currentLocation: nextLoc,
            availableTimeFrame: nextFrame,
            availabilityText: nextLive ? `LIVE Now • ${nextFrame}` : `Offline • ${nextFrame}`,
            updatedAt: fb.serverTimestamp()
          });
        }
        showToast(nextLive ? "You are now LIVE ONLINE to all devotees!" : "Your profile is now OFFLINE.", nextLive ? "success" : "info");
      } catch (err) {
        showToast(`Could not update live status: ${err?.message || err}`, "error");
      }
    };

    const respondIncoming = async (req, nextPanditStatus, nextBookingStatus, samagriVerified, noteText) => {
      try {
        await fb.updateDoc(fb.doc(state.db, "panditBookingRequests", req.id), {
          panditVerificationStatus: nextPanditStatus,
          status: nextBookingStatus,
          samagriVerified: Boolean(samagriVerified),
          panditNote: noteText || "",
          updatedAt: fb.serverTimestamp()
        });
        if (req.customerId) {
          try {
            await fb.updateDoc(fb.doc(state.db, "users", req.customerId, "panditBookings", req.bookingId || req.id), {
              status: nextBookingStatus,
              panditVerificationStatus: nextPanditStatus,
              panditNote: noteText || "",
              updatedAt: fb.serverTimestamp()
            });
          } catch {}
          try {
            await fb.setDoc(fb.doc(state.db, "users", req.customerId, "notifications", `pnd_resp_${req.id}_${Date.now()}`), {
              title: `${req.panditName}: Booking ${nextPanditStatus}`,
              message: `Your ${req.pujaType} request (#${req.bookingId || req.id}) was marked ${nextPanditStatus}${noteText ? ` — ${noteText}` : ""}.`,
              category: "Pandit Ji",
              bookingId: req.bookingId || req.id,
              readFlag: false,
              createdAt: fb.serverTimestamp(),
              updatedAt: fb.serverTimestamp()
            });
          } catch {}
        }
        showToast(`Booking #${req.bookingId || req.id} marked ${nextPanditStatus}!`, "success");
      } catch (err) {
        showToast(`Action failed: ${err?.message || err}`, "error");
      }
    };

    return el("div", { style: { maxWidth: "960px", margin: "0 auto", display: "flex", flexDirection: "column", gap: "18px" } },
      // Prominent Registration Successfully Completed Banner right on top
      state.panditRegSuccessBanner
        ? el("div", {
            style: {
              background: "#E8F6EE", border: "1.5px solid var(--green)", borderRadius: "18px",
              padding: "18px 20px", display: "flex", justifyContent: "space-between", alignItems: "flex-start", gap: "12px"
            }
          },
            el("div", { style: { display: "flex", flexDirection: "column", gap: "6px" } },
              el("div", { style: { fontWeight: "800", fontSize: "17px", color: "var(--green)" } }, "✅ Registration Successfully Completed! (पंडित जी रजिस्ट्रेशन सफलतापूर्वक पूर्ण हुआ)"),
              el("div", { style: { fontSize: "13.5px", color: "var(--ink)" } }, "आपका सेपरेट पंडित जी अकाउंट बन गया है और आपका डेटा बैकएंड एडमिन वेरिफिकेशन के लिए भेज दिया गया है। एडमिन द्वारा सभी विवरण वेरीफाई व अप्रूव होने के बाद ही आपकी प्रोफाइल लाइव होगी।")
            ),
            el("button", {
              className: "btn btn-outline btn-sm",
              onclick: () => { state.panditRegSuccessBanner = false; render(); }
            }, "✕")
          )
        : null,

      // Top Pandit Profile Header (NO "New Pandit Registration Form" below!)
      el("div", {
        style: {
          background: "var(--white)", border: "1.5px solid var(--gold-border)", borderRadius: "18px",
          padding: "18px 22px", display: "flex", alignItems: "center", justifyContent: "space-between", gap: "14px", flexWrap: "wrap"
        }
      },
        el("div", { style: { display: "flex", alignItems: "center", gap: "14px" } },
          sanitizeImageUrl(app.profileImageUrl)
            ? el("img", { src: sanitizeImageUrl(app.profileImageUrl), alt: fullName, style: { width: "64px", height: "64px", borderRadius: "16px", objectFit: "cover", border: "2px solid var(--gold)" } })
            : el("div", { style: { width: "64px", height: "64px", borderRadius: "16px", background: "var(--saffron-soft)", display: "grid", placeItems: "center", fontSize: "28px" } }, "🙏"),
          el("div", {},
            el("h2", { className: "serif", style: { color: "var(--maroon)" } }, fullName),
            el("div", { style: { fontSize: "13px", color: "var(--muted)" } }, `${app.qualification || "Vedic Pandit"} • ${app.email || state.user.email}`),
            el("div", { style: { display: "flex", gap: "6px", marginTop: "5px", flexWrap: "wrap" } },
              el("span", { className: `pill ${status === "APPROVED" ? "pill-green" : status === "REJECTED" ? "pill-red" : ""}` }, `Verification: ${status}`),
              status === "APPROVED"
                ? el("span", { className: `pill ${app.isLiveOnline ? "pill-green" : ""}` }, app.isLiveOnline ? "● LIVE ONLINE" : "⚪ OFFLINE")
                : null
            )
          )
        ),
        el("div", { style: { display: "flex", gap: "8px" } },
          status === "REJECTED"
            ? el("button", { className: "btn btn-outline btn-sm", onclick: () => { state.showPanditRegForm = true; render(); } }, "Update Requested Details")
            : null,
          el("button", { className: "btn btn-outline btn-sm", onclick: handlePanditLogout }, "Logout")
        )
      ),

      // Status-specific Body
      status === "PENDING"
        ? el("div", { style: { background: "var(--saffron-soft)", border: "1.5px solid var(--gold-border)", borderRadius: "18px", padding: "24px", display: "flex", flexDirection: "column", gap: "12px" } },
            el("div", { style: { textAlign: "center" } },
              el("div", { style: { fontSize: "38px", marginBottom: "6px" } }, "⏳"),
              el("h3", { className: "serif", style: { color: "var(--maroon)", marginBottom: "6px" } }, "Pending Backend Admin Verification"),
              el("p", { style: { fontSize: "13.5px", color: "var(--ink)", maxWidth: "600px", margin: "0 auto" } }, "आपका डेटा बैकएंड एडमिन के पंडित जी रिकॉर्ड में सेव हो गया है। एडमिन द्वारा सभी विवरण वेरीफाई व अप्रूव करने के बाद ही आपकी प्रोफाइल लाइव (LIVE ON/OFF) होगी।")
            ),
            el("div", { style: { background: "var(--white)", borderRadius: "14px", padding: "14px 16px", border: "1px solid var(--gold-border)", display: "flex", flexDirection: "column", gap: "6px", fontSize: "13px" } },
              el("div", { style: { color: "var(--green)", fontWeight: "700" } }, "✓ 1. Registration Completed & Separate Pandit Ji Account Active"),
              el("div", { style: { color: "#b45309", fontWeight: "700" } }, "⏳ 2. Backend Admin Verification & Details Approval (In Progress)"),
              el("div", { style: { color: "var(--muted)" } }, "🔒 3. Go LIVE ON/OFF & Accept Devotee Bookings (Unlocks Automatically After Admin Approval)")
            ),
            el("div", { style: { fontSize: "12.5px", color: "var(--maroon)", fontWeight: "600", textAlign: "center" } },
              `📍 ${app.currentLocation || app.city || ""} • ⏰ ${app.availabilityTimeFrame || ""} • Skills: ${(app.skills || []).join(", ")}`
            )
          )
        : status === "REJECTED"
          ? el("div", { style: { background: "#FDECEE", border: "1.5px solid #F6C5CA", borderRadius: "18px", padding: "24px", textAlign: "center" } },
              el("h3", { className: "serif", style: { color: "#9C1B26", marginBottom: "6px" } }, "Changes Requested by Admin"),
              el("p", { style: { fontSize: "13.5px", color: "#7F1D1D", marginBottom: "14px" } }, app.adminNotes || "Please review your registration details and update."),
              el("button", { className: "btn btn-primary", onclick: () => { state.showPanditRegForm = true; render(); } }, "Update Requested Details")
            )
          : [
              // URGENT LIVE INCOMING PUJA REQUEST ALERT BANNER
              (() => {
                const pendingReqs = state.panditIncomingBookings.filter((r) => (r.panditVerificationStatus || "PENDING") === "PENDING");
                if (!pendingReqs.length) return null;
                const latest = pendingReqs[0];
                return el("div", {
                  style: {
                    background: "linear-gradient(135deg, var(--maroon-dark), var(--maroon))",
                    color: "#fff", borderRadius: "18px", padding: "18px 20px",
                    border: "1.5px solid var(--gold)", display: "flex", flexDirection: "column", gap: "8px"
                  }
                },
                  el("div", { style: { fontWeight: "800", fontSize: "16px", color: "#ffd57e" } }, `🔔 ${pendingReqs.length} Live Client Puja Booking Request(s) Waiting!`),
                  el("div", { style: { fontSize: "13.5px" } }, `${latest.pujaType} • Client: ${latest.customerName} (${latest.city || ""}) • ${latest.preferredDate} at ${latest.preferredTime}`),
                  el("div", { style: { fontSize: "13px", color: "#ffd57e" } }, `Samagri: ${String(latest.samagriOption || "PANDIT_ONLY").replace(/_/g, " ")} • ${formatInr(latest.totalAmount || 0)}`),
                  el("div", { style: { display: "flex", gap: "8px", flexWrap: "wrap", marginTop: "4px" } },
                    el("button", { className: "btn btn-gold btn-sm", onclick: () => respondIncoming(latest, "CONFIRMED", "CONFIRMED", true, "Confirmed live by Pandit Ji") }, "✓ Confirm Puja Now"),
                    el("button", { className: "btn btn-outline btn-sm", style: { background: "rgba(255,255,255,0.14)", color: "#fff", borderColor: "rgba(255,255,255,0.4)" }, onclick: () => respondIncoming(latest, "VERIFIED", "UPCOMING", true, "Samagri & schedule verified") }, "Verify Samagri")
                  )
                );
              })(),

              // APPROVED: LIVE ON/OFF SWITCH + LOCATION & TIMING UPDATER
              el("div", { style: { background: app.isLiveOnline ? "#E8F6EE" : "var(--white)", border: `2px solid ${app.isLiveOnline ? "var(--green)" : "var(--gold-border)"}`, borderRadius: "18px", padding: "20px" } },
                el("div", { className: "meta-row", style: { marginBottom: "14px" } },
                  el("div", {},
                    el("h3", { className: "serif", style: { color: "var(--maroon)", fontSize: "19px" } }, app.isLiveOnline ? "🟢 You are LIVE ON — Visible to Devotees" : "⚪ Your Profile is Currently OFF"),
                    el("div", { style: { fontSize: "13px", color: "var(--muted)" } }, "Switch LIVE ON when available for Pujas. Customers immediately see your LIVE status, location & timing.")
                  ),
                  el("button", {
                    className: app.isLiveOnline ? "btn btn-outline" : "btn btn-primary",
                    onclick: () => syncLivePresence(!app.isLiveOnline)
                  }, app.isLiveOnline ? "Turn OFF (Go Offline)" : "🟢 Turn ON (Go LIVE)")
                ),
                el("div", { className: "form-grid" },
                  el("div", {}, el("label", { className: "field-label" }, "Current City"), cityIn),
                  el("div", {}, el("label", { className: "field-label" }, "State"), stateIn),
                  el("div", {}, el("label", { className: "field-label" }, "Live Location / Area"), locIn),
                  el("div", {}, el("label", { className: "field-label" }, "Available Time Frame"), timeIn)
                ),
                el("div", { style: { marginTop: "10px", textAlign: "right" } },
                  el("button", { className: "btn btn-saffron btn-sm", onclick: () => syncLivePresence(Boolean(app.isLiveOnline)) }, "Save Live Location & Timing")
                )
              ),

              // APPROVED: INCOMING PUJA & SAMAGRI BOOKING REQUESTS
              el("div", {},
                el("h3", { className: "serif", style: { color: "var(--maroon)", marginBottom: "10px", fontSize: "20px" } }, `🔔 Incoming Puja & Samagri Requests (${state.panditIncomingBookings.length})`),
                state.panditIncomingBookings.length
                  ? el("div", { style: { display: "flex", flexDirection: "column", gap: "12px" } },
                      ...state.panditIncomingBookings.map((req) => {
                        const noteIn = el("input", { className: "field-input", value: req.panditNote || "", placeholder: "Optional note for devotee / Samagri confirmation..." });
                        const pst = req.panditVerificationStatus || "PENDING";
                        return el("div", { className: "mantra-card" },
                          el("div", { className: "meta-row" },
                            el("strong", { style: { color: "var(--maroon)", fontSize: "16px" } }, `${req.pujaType} — ${req.customerName}`),
                            el("span", { className: `pill ${pst === "CONFIRMED" ? "pill-green" : pst === "DECLINED" ? "pill-red" : ""}` }, `Status: ${pst}`)
                          ),
                          el("div", { style: { fontSize: "13px", color: "var(--ink)" } }, `📅 ${req.preferredDate} • ⏰ ${req.preferredTime} • 📞 ${req.mobile}`),
                          el("div", { style: { fontSize: "13px", color: "var(--muted)" } }, `📍 ${req.address} (${req.city || ""})`),
                          el("div", { style: { background: "var(--saffron-soft)", padding: "10px 12px", borderRadius: "10px", fontSize: "13px" } },
                            el("strong", { style: { color: "var(--maroon)" } }, `🪔 User's Samagri Choice: ${String(req.samagriOption || "PANDIT_ONLY").replace(/_/g, " ")}`),
                            el("div", { style: { marginTop: "3px" } }, req.samagriDetails || "Standard Samagri package")
                          ),
                          el("div", { className: "meta-row" },
                            el("span", { style: { fontSize: "12px", color: "var(--muted)" } }, `Booking ID: ${req.bookingId || req.id}`),
                            el("strong", { className: "price-now" }, formatInr(req.totalAmount || 0))
                          ),
                          noteIn,
                          el("div", { style: { display: "flex", gap: "8px", flexWrap: "wrap" } },
                            el("button", { className: "btn btn-outline btn-sm", onclick: () => respondIncoming(req, "VERIFIED", "UPCOMING", true, noteIn.value.trim()) }, "✓ Verify Samagri"),
                            el("button", { className: "btn btn-primary btn-sm", onclick: () => respondIncoming(req, "CONFIRMED", "CONFIRMED", true, noteIn.value.trim()) }, "✅ Confirm Puja Booking"),
                            el("button", { className: "btn btn-outline btn-sm", style: { color: "#b91c1c" }, onclick: () => respondIncoming(req, "DECLINED", "CANCELLED", false, noteIn.value.trim()) }, "✕ Decline")
                          )
                        );
                      })
                    )
                  : el("div", { style: { background: "var(--white)", border: "1px solid var(--gold-border)", borderRadius: "16px", padding: "28px", textAlign: "center", color: "var(--muted)" } },
                      "No Puja requests yet. Keep your LIVE switch ON to receive instant customer bookings & Samagri details!"
                    )
              )
            ]
    );
  }

  // ==================== PERSISTENT FOOTER AUDIO BAR ====================
  function renderFooterAudioBar() {
    if (!audioState.currentMantraId) return null;
    const playableCount = getPlayableMantras().length;
    const queueCount = getQueuedMantras().length;
    const pct = audioState.duration > 0 ? Math.min(100, (audioState.currentTime / audioState.duration) * 100) : 0;

    return el("div", { className: "footer-audio-bar" },
      el("div", { className: "footer-audio-progress" },
        el("div", { id: "footer-audio-fill", className: "footer-audio-progress-fill", style: { width: `${pct}%` } })
      ),
      el("div", { className: "footer-audio-inner" },
        el("div", {
          style: {
            width: "40px", height: "40px", borderRadius: "50%",
            background: "linear-gradient(135deg, var(--saffron), var(--gold))",
            color: "var(--maroon-dark)", display: "grid", placeItems: "center",
            fontSize: "18px", fontWeight: "800", flexShrink: 0, cursor: "pointer"
          },
          onclick: () => { state.activePage = "mantras"; window.scrollTo({ top: 0, behavior: "smooth" }); render(); }
        }, "🎵"),
        el("div", {
          style: { flex: 1, minWidth: 0, cursor: "pointer" },
          onclick: () => { state.activePage = "mantras"; window.scrollTo({ top: 0, behavior: "smooth" }); render(); }
        },
          el("div", { style: { fontWeight: "800", fontSize: "14px", whiteSpace: "nowrap", overflow: "hidden", textOverflow: "ellipsis" } }, audioState.title),
          el("div", { id: "footer-audio-time", style: { fontSize: "12px", color: "#ffe3b0" } },
            audioState.isBuffering
              ? "Streaming Audio..."
              : audioState.error || (audioState.duration > 0
                  ? `${formatTimeSec(audioState.currentTime)} / ${formatTimeSec(audioState.duration)} • ${getAudioCountLabel()}`
                  : `${audioState.deity} • ${getAudioCountLabel()}`)
          )
        ),
        el("button", { className: `mp3-ctrl-btn ${audioState.isShuffleEnabled ? "active" : ""}`, style: { width: "34px", height: "34px" }, title: "Shuffle", onclick: toggleShuffle }, "🔀"),
        el("button", { className: `mp3-ctrl-btn ${audioState.repeatMode !== "OFF" ? "active" : ""}`, style: { width: "34px", height: "34px" }, title: getRepeatTooltip(), onclick: cycleRepeatMode }, getRepeatBadgeIcon()),
        el("button", {
          className: "mp3-play-big",
          style: { width: "42px", height: "42px", fontSize: "18px" },
          title: audioState.isPlaying ? "Pause" : "Play",
          onclick: () => {
            const current = state.mantras.find((m) => m.id === audioState.currentMantraId);
            if (current) playOrToggleMantra(current);
          }
        }, audioState.isBuffering ? "…" : (audioState.isPlaying ? "⏸" : "▶")),
        playableCount > 1
          ? el("button", { className: "mp3-ctrl-btn", style: { width: "34px", height: "34px" }, title: "Next Track", onclick: playNextMantra }, "⏭")
          : null,
        el("button", { className: `mp3-ctrl-btn ${queueCount ? "active" : ""}`, style: { width: "34px", height: "34px" }, title: "Playlist Queue", onclick: openPlaylistQueueDrawer }, `☰${queueCount || ""}`),
        el("button", { className: "mp3-ctrl-btn", style: { width: "34px", height: "34px" }, title: "Close Player", onclick: stopAudio }, "✕")
      )
    );
  }

  // ==================== MAIN RENDER ====================
  function render() {
    const root = document.getElementById("app-root");
    if (!root) return;

    const activeFocus = document.activeElement?.getAttribute?.("data-focus-id");
    const selStart = document.activeElement?.selectionStart;

    clearEl(root);

    const showPanditNav = !state.user || Boolean(state.myPanditApp);
    const navItems = [
      ["home", "🏠", "Home"],
      ["shop", "🛍️", "Shop"],
      ["pandits", "🙏", "Pandit Ji"],
      ["pujas", "🔥", "Puja & Katha"],
      ["consultancy", "✨", "Consultancy"],
      ["mantras", "🎵", "Mantras & Bhajans"],
      ...(showPanditNav ? [["pandit_portal", "🪔", "Pandit Portal"]] : [])
    ];

    const unreadNotifs = state.notifications.filter((n) => !(n.readFlag ?? n.read)).length;
    const cartCount = getCartCount();

    const searchInput = el("input", {
      type: "search",
      "data-focus-id": "global-search",
      value: state.searchQuery,
      placeholder: "Search Puja Samagri, Pandit Ji, Mantras & Bhajans...",
      oninput: (e) => {
        state.searchQuery = e.target.value;
        if (state.activePage === "home" && state.searchQuery.trim()) {
          state.activePage = "shop";
        }
        render();
      }
    });

    const pageView = (() => {
      switch (state.activePage) {
        case "shop": return renderShopPage();
        case "pandits": return renderPanditsPage();
        case "pujas": return renderPujasPage();
        case "consultancy": return renderConsultancyPage();
        case "mantras": return renderMantrasPage();
        case "wishlist": return renderWishlistPage();
        case "account": return renderAccountPage();
        case "pandit_portal": return renderPanditPortalPage();
        default: return renderHomePage();
      }
    })();

    const tree = el("div", {},
      state.storeSettings.announcementBar
        ? el("div", { className: "announcement-bar" }, state.storeSettings.announcementBar)
        : null,

      // Sticky Web Header
      el("header", { className: "site-header" },
        el("div", { className: "header-inner" },
          el("button", { className: "brand-btn", onclick: () => { state.activePage = "home"; render(); } },
            el("div", { className: "brand-emblem devanagari" }, "ॐ"),
            el("div", {},
              el("div", { className: "brand-title" }, state.storeSettings.storeName || "The Spiritual Shop"),
              el("div", { className: "brand-sub devanagari" }, state.storeSettings.tagline || "पूजन सामग्री, Pandit Ji & Mantras")
            )
          ),
          el("div", { className: "header-search" },
            el("span", { className: "search-icon" }, "🔍"),
            searchInput
          ),
          el("div", { className: "header-actions" },
            el("button", { className: "icon-pill-btn", title: "Notifications", onclick: openNotificationsDrawer },
              "🔔",
              unreadNotifs > 0 ? el("span", { className: "count-badge" }, String(unreadNotifs)) : null
            ),
            el("button", { className: "icon-pill-btn", title: "Wishlist", onclick: () => { state.activePage = "wishlist"; render(); } },
              "♡",
              state.wishlist.size > 0 ? el("span", { className: "count-badge" }, String(state.wishlist.size)) : null
            ),
            el("button", { className: "icon-pill-btn primary", onclick: openCartDrawer },
              "🛒 Cart",
              cartCount > 0 ? el("span", { className: "count-badge" }, String(cartCount)) : null
            ),
            el("button", {
              className: "icon-pill-btn",
              onclick: () => {
                if (state.user) { state.activePage = "account"; render(); }
                else openAuthModal("signin");
              }
            }, state.user ? `👤 ${(state.user.displayName || "Account").split(" ")[0]}` : "Sign In")
          )
        ),
        el("nav", { className: "nav-strip" },
          el("div", { className: "nav-strip-inner" },
            el("div", { className: "nav-links" },
              ...navItems.map(([id, icon, label]) =>
                el("button", {
                  className: `nav-tab ${state.activePage === id ? "active" : ""}`,
                  onclick: () => { state.activePage = id; window.scrollTo({ top: 0, behavior: "smooth" }); render(); }
                }, icon, " ", label)
              )
            ),
            el("div", { className: "live-pill" },
              el("span", { className: "live-dot" }),
              state.liveConnected ? "Firebase Live Synced" : "Connecting Live..."
            )
          )
        )
      ),

      // Main Page Content
      el("main", { className: `page-main ${audioState.currentMantraId ? "has-audio-bar" : ""}` }, pageView),

      // Web Footer
      el("footer", { className: "site-footer" },
        el("div", { className: "footer-inner" },
          el("div", {},
            el("h3", { className: "serif", style: { color: "#ffd57e", marginBottom: "8px", fontSize: "22px" } }, state.storeSettings.storeName || "The Spiritual Shop"),
            el("p", { style: { fontSize: "13px", opacity: 0.88, maxWidth: "360px" } }, "Authentic Puja Samagri, certified Rudraksha, verified Vedic Pandit Ji booking, Puja & Katha arrangements, Astrology consultancy, and live MP3 Mantras & Bhajans.")
          ),
          el("div", {},
            el("strong", { style: { color: "#ffd57e", display: "block", marginBottom: "8px" } }, "Quick Links"),
            ...navItems.map(([id, , label]) =>
              el("div", { style: { marginBottom: "5px" } },
                el("button", {
                  style: { background: "none", border: "none", color: "#f9ead8", cursor: "pointer", fontSize: "13px" },
                  onclick: () => { state.activePage = id; window.scrollTo({ top: 0, behavior: "smooth" }); render(); }
                }, label)
              )
            )
          ),
          el("div", {},
            el("strong", { style: { color: "#ffd57e", display: "block", marginBottom: "8px" } }, "Devotee Support"),
            el("div", { style: { fontSize: "13px", marginBottom: "5px" } }, `📞 ${state.storeSettings.supportPhone || "+91 98110 10808"}`),
            el("div", { style: { fontSize: "13px", marginBottom: "5px" } }, `✉️ ${state.storeSettings.supportEmail || "bajaokirtan@gmail.com"}`),
            el("div", { style: { fontSize: "12px", opacity: 0.75, marginTop: "10px" } }, "Free Delivery on orders above " + formatInr(state.storeSettings.freeDeliveryThreshold || 999))
          )
        )
      ),

      // Persistent Footer MP3 Audio Control Bar
      renderFooterAudioBar(),

      // Mobile Responsive Bottom Bar
      el("nav", { className: "mobile-bottom-nav" },
        ...[
          ["home", "🏠", "Home"],
          ["shop", "🛍️", "Shop"],
          ["pandits", "🙏", "Pandit"],
          ["mantras", "🎵", "Mantra"],
          ["account", "👤", "Account"]
        ].map(([id, icon, label]) =>
          el("button", {
            className: `mobile-nav-btn ${state.activePage === id ? "active" : ""}`,
            onclick: () => { state.activePage = id; window.scrollTo({ top: 0, behavior: "smooth" }); render(); }
          }, el("span", { style: { fontSize: "17px" } }, icon), label)
        )
      )
    );

    root.appendChild(tree);

    if (activeFocus) {
      const target = root.querySelector(`[data-focus-id="${activeFocus}"]`);
      if (target) {
        target.focus();
        if (typeof selStart === "number") {
          try { target.setSelectionRange(selStart, selStart); } catch {}
        }
      }
    }
  }

  // Auto-rotate hero banner every 6 seconds
  setInterval(() => {
    if (state.activePage === "home" && state.banners.length > 1) {
      state.heroIndex = (state.heroIndex + 1) % state.banners.length;
      render();
    }
  }, 6000);

  render();
  initFirebase();
})();
