package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.util.Base64
import com.example.data.model.SpiritualMantra
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.random.Random

enum class MantraRepeatMode(val shortLabel: String, val label: String) {
    OFF("Off", "Repeat Off"),
    REPEAT_ALL("All", "Repeat All"),
    REPEAT_ONE("1", "Repeat One")
}

data class MantraPlaybackState(
    val currentMantraId: String? = null,
    val title: String = "",
    val deity: String = "",
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val repeatMode: MantraRepeatMode = MantraRepeatMode.OFF,
    val backendLoopEnabled: Boolean = false,
    val targetPlayCount: Int = 1,
    val currentPlayCount: Int = 0,
    val isShuffleEnabled: Boolean = false,
    val queueIds: List<String> = emptyList(),
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
) {
    val isLooping: Boolean
        get() = backendLoopEnabled || repeatMode != MantraRepeatMode.OFF

    val countBadgeLabel: String
        get() = when {
            backendLoopEnabled && targetPlayCount == 0 ->
                if (currentPlayCount > 0) "Loop ∞ • #$currentPlayCount" else "Loop ∞"
            backendLoopEnabled && targetPlayCount > 1 ->
                "Count ${currentPlayCount.coerceAtLeast(1)} / $targetPlayCount"
            repeatMode == MantraRepeatMode.REPEAT_ONE ->
                if (currentPlayCount > 1) "Repeat 1 • #$currentPlayCount" else "Repeat One"
            repeatMode == MantraRepeatMode.REPEAT_ALL -> "Repeat All"
            else -> "1× Play"
        }
}

fun formatAudioMillis(ms: Int): String {
    val totalSeconds = (ms.coerceAtLeast(0)) / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

class MantraAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(MantraPlaybackState())
    val state: StateFlow<MantraPlaybackState> = _state.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var loadJob: Job? = null
    private var activeSource: String = ""
    private var latestCatalog: List<SpiritualMantra> = emptyList()

    fun playOrToggle(mantra: SpiritualMantra) {
        val source = mantra.audioUrl.trim()
        if (source.isBlank()) {
            _state.update {
                it.copy(
                    currentMantraId = mantra.id,
                    title = mantra.title,
                    deity = mantra.deity,
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "Audio is not available for this mantra yet."
                )
            }
            return
        }

        val current = _state.value
        if (current.currentMantraId == mantra.id &&
            activeSource == source &&
            mediaPlayer != null &&
            !current.isBuffering
        ) {
            val player = mediaPlayer ?: return
            if (current.isPlaying) {
                runCatching { player.pause() }
                stopProgressPolling()
                _state.update { it.copy(isPlaying = false, errorMessage = null) }
            } else {
                val atEnd = current.durationMs > 0 && current.currentPositionMs >= (current.durationMs - 400).coerceAtLeast(0)
                if (atEnd) {
                    runCatching { player.seekTo(0) }
                    _state.update { it.copy(currentPositionMs = 0, currentPlayCount = 1) }
                }
                runCatching { player.start() }
                startProgressPolling()
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
            }
            return
        }

        startNewTrack(mantra, source)
    }

    private fun resolveActivePlayList(mantras: List<SpiritualMantra>): List<SpiritualMantra> {
        val catalog = if (mantras.isNotEmpty()) mantras else latestCatalog
        val playableById = catalog.filter { it.audioUrl.isNotBlank() }.associateBy { it.id }
        val queued = _state.value.queueIds.mapNotNull { playableById[it] }
        return if (queued.isNotEmpty()) queued else catalog.filter { it.audioUrl.isNotBlank() }
    }

    fun playNext(mantras: List<SpiritualMantra> = latestCatalog) {
        val activeList = resolveActivePlayList(mantras)
        if (activeList.isEmpty()) return
        val currentId = _state.value.currentMantraId
        val next = if (_state.value.isShuffleEnabled && activeList.size > 1) {
            val candidates = activeList.filterNot { it.id == currentId }
            candidates[Random.nextInt(candidates.size)]
        } else {
            val currentIdx = activeList.indexOfFirst { it.id == currentId }
            activeList[(currentIdx + 1) % activeList.size]
        }
        startNewTrack(next, next.audioUrl.trim())
    }

    fun playPrevious(mantras: List<SpiritualMantra> = latestCatalog) {
        val activeList = resolveActivePlayList(mantras)
        if (activeList.isEmpty()) return
        val currentId = _state.value.currentMantraId
        val prev = if (_state.value.isShuffleEnabled && activeList.size > 1) {
            val candidates = activeList.filterNot { it.id == currentId }
            candidates[Random.nextInt(candidates.size)]
        } else {
            val currentIdx = activeList.indexOfFirst { it.id == currentId }
            val prevIdx = if (currentIdx <= 0) activeList.lastIndex else currentIdx - 1
            activeList[prevIdx]
        }
        startNewTrack(prev, prev.audioUrl.trim())
    }

    fun addToQueue(mantra: SpiritualMantra) {
        if (mantra.audioUrl.isBlank()) return
        _state.update { state ->
            if (mantra.id in state.queueIds) state
            else state.copy(queueIds = state.queueIds + mantra.id)
        }
    }

    fun toggleQueueItem(mantra: SpiritualMantra) {
        if (mantra.audioUrl.isBlank()) return
        _state.update { state ->
            val updated = if (mantra.id in state.queueIds) {
                state.queueIds - mantra.id
            } else {
                state.queueIds + mantra.id
            }
            state.copy(queueIds = updated)
        }
    }

    fun removeFromQueue(mantraId: String) {
        _state.update { state ->
            state.copy(queueIds = state.queueIds.filterNot { it == mantraId })
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        _state.update { state ->
            val current = state.queueIds.toMutableList()
            if (fromIndex !in current.indices || toIndex !in current.indices || fromIndex == toIndex) {
                return@update state
            }
            val item = current.removeAt(fromIndex)
            current.add(toIndex, item)
            state.copy(queueIds = current)
        }
    }

    fun clearQueue() {
        _state.update { it.copy(queueIds = emptyList()) }
    }

    fun playQueue(mantras: List<SpiritualMantra> = latestCatalog, startIndex: Int = 0) {
        val catalog = if (mantras.isNotEmpty()) mantras else latestCatalog
        val playableById = catalog.filter { it.audioUrl.isNotBlank() }.associateBy { it.id }
        val queued = _state.value.queueIds.mapNotNull { playableById[it] }
        if (queued.isEmpty()) return
        val target = queued[startIndex.coerceIn(0, queued.lastIndex)]
        startNewTrack(target, target.audioUrl.trim())
    }

    fun cycleRepeatMode() {
        val current = _state.value
        val nextMode = when (current.repeatMode) {
            MantraRepeatMode.OFF -> MantraRepeatMode.REPEAT_ALL
            MantraRepeatMode.REPEAT_ALL -> MantraRepeatMode.REPEAT_ONE
            MantraRepeatMode.REPEAT_ONE -> MantraRepeatMode.OFF
        }
        runCatching { mediaPlayer?.isLooping = false }
        _state.update {
            when (nextMode) {
                MantraRepeatMode.OFF -> it.copy(repeatMode = nextMode, backendLoopEnabled = false, targetPlayCount = 1)
                MantraRepeatMode.REPEAT_ALL -> it.copy(repeatMode = nextMode, backendLoopEnabled = false)
                MantraRepeatMode.REPEAT_ONE -> it.copy(repeatMode = nextMode)
            }
        }
    }

    fun toggleLoop() {
        cycleRepeatMode()
    }

    fun toggleShuffle() {
        _state.update { it.copy(isShuffleEnabled = !it.isShuffleEnabled) }
    }

    private fun handleTrackCompleted(mp: MediaPlayer) {
        val currentState = _state.value

        // 1) Backend-managed per-mantra Loop & Count rule takes priority
        if (currentState.backendLoopEnabled) {
            val infiniteLoop = currentState.targetPlayCount == 0
            val playedSoFar = currentState.currentPlayCount.coerceAtLeast(1)
            if (infiniteLoop || playedSoFar < currentState.targetPlayCount) {
                val nextCount = playedSoFar + 1
                _state.update {
                    it.copy(
                        currentPlayCount = nextCount,
                        currentPositionMs = 0,
                        isPlaying = true,
                        errorMessage = null
                    )
                }
                runCatching {
                    mp.seekTo(0)
                    mp.start()
                }
                startProgressPolling()
                return
            } else {
                // Reached the backend-configured repeat target (e.g. 11/11 or 108/108)
                stopProgressPolling()
                val totalDuration = runCatching { mp.duration }.getOrDefault(currentState.durationMs)
                _state.update {
                    it.copy(
                        isPlaying = false,
                        currentPositionMs = totalDuration.coerceAtLeast(0)
                    )
                }
                return
            }
        }

        // 2) User manual Repeat One mode
        if (currentState.repeatMode == MantraRepeatMode.REPEAT_ONE) {
            val nextCount = currentState.currentPlayCount.coerceAtLeast(1) + 1
            _state.update {
                it.copy(
                    currentPlayCount = nextCount,
                    currentPositionMs = 0,
                    isPlaying = true
                )
            }
            runCatching {
                mp.seekTo(0)
                mp.start()
            }
            startProgressPolling()
            return
        }

        // 3) Single-play (Loop OFF) stops cleanly when repeatMode == OFF
        if (currentState.repeatMode == MantraRepeatMode.OFF) {
            stopProgressPolling()
            val totalDuration = runCatching { mp.duration }.getOrDefault(currentState.durationMs)
            _state.update {
                it.copy(
                    isPlaying = false,
                    currentPositionMs = totalDuration.coerceAtLeast(0)
                )
            }
            return
        }

        val activeList = resolveActivePlayList(latestCatalog)
        if (activeList.isEmpty()) {
            stopProgressPolling()
            val totalDuration = runCatching { mp.duration }.getOrDefault(currentState.durationMs)
            _state.update { it.copy(isPlaying = false, currentPositionMs = totalDuration.coerceAtLeast(0)) }
            return
        }

        if (currentState.isShuffleEnabled && activeList.size > 1) {
            val candidates = activeList.filterNot { it.id == currentState.currentMantraId }
            val next = candidates[Random.nextInt(candidates.size)]
            startNewTrack(next, next.audioUrl.trim())
            return
        }

        val currentIdx = activeList.indexOfFirst { it.id == currentState.currentMantraId }
        val hasNext = currentIdx >= 0 && currentIdx + 1 < activeList.size
        when {
            hasNext -> {
                val next = activeList[currentIdx + 1]
                startNewTrack(next, next.audioUrl.trim())
            }
            currentState.repeatMode == MantraRepeatMode.REPEAT_ALL -> {
                val first = activeList.first()
                startNewTrack(first, first.audioUrl.trim())
            }
            else -> {
                stopProgressPolling()
                val totalDuration = runCatching { mp.duration }.getOrDefault(currentState.durationMs)
                _state.update {
                    it.copy(
                        isPlaying = false,
                        currentPositionMs = totalDuration.coerceAtLeast(0)
                    )
                }
            }
        }
    }

    private fun startNewTrack(mantra: SpiritualMantra, source: String) {
        loadJob?.cancel()
        releasePlayerOnly()
        activeSource = source

        val current = _state.value
        val backendLoop = mantra.loopEnabled
        val backendTarget = if (backendLoop) mantra.loopCount.coerceIn(0, 1008) else 1
        val effectiveRepeat = if (backendLoop) {
            MantraRepeatMode.REPEAT_ONE
        } else if (current.queueIds.isNotEmpty() && current.repeatMode == MantraRepeatMode.REPEAT_ALL) {
            MantraRepeatMode.REPEAT_ALL
        } else {
            MantraRepeatMode.OFF
        }

        _state.value = current.copy(
            currentMantraId = mantra.id,
            title = mantra.title,
            deity = mantra.deity,
            isPlaying = false,
            isBuffering = true,
            repeatMode = effectiveRepeat,
            backendLoopEnabled = backendLoop,
            targetPlayCount = backendTarget,
            currentPlayCount = 1,
            currentPositionMs = 0,
            durationMs = 0,
            errorMessage = null
        )

        loadJob = scope.launch {
            try {
                val playableTarget = resolvePlayableSource(source)
                val player = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    // Keep native MediaPlayer looping off so handleTrackCompleted accurately increments repeat counts
                    isLooping = false
                    setOnPreparedListener { mp ->
                        val totalDuration = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
                        mp.start()
                        _state.update {
                            it.copy(
                                isPlaying = true,
                                isBuffering = false,
                                durationMs = totalDuration,
                                currentPositionMs = 0,
                                errorMessage = null
                            )
                        }
                        startProgressPolling()
                    }
                    setOnCompletionListener { mp ->
                        handleTrackCompleted(mp)
                    }
                    setOnErrorListener { _, _, _ ->
                        stopProgressPolling()
                        _state.update {
                            it.copy(
                                isPlaying = false,
                                isBuffering = false,
                                errorMessage = "Unable to stream MP3 / MPEG audio. Please check your connection."
                            )
                        }
                        true
                    }
                }

                mediaPlayer = player
                if (playableTarget.startsWith("http://", ignoreCase = true) ||
                    playableTarget.startsWith("https://", ignoreCase = true)
                ) {
                    player.setDataSource(playableTarget)
                    player.prepareAsync()
                } else {
                    withContext(Dispatchers.IO) {
                        player.setDataSource(playableTarget)
                        player.prepare()
                    }
                    val totalDuration = runCatching { player.duration }.getOrDefault(0).coerceAtLeast(0)
                    player.start()
                    _state.update {
                        it.copy(
                            isPlaying = true,
                            isBuffering = false,
                            durationMs = totalDuration,
                            currentPositionMs = 0,
                            errorMessage = null
                        )
                    }
                    startProgressPolling()
                }
            } catch (e: Exception) {
                releasePlayerOnly()
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                            ?: "Unable to load mantra audio."
                    )
                }
            }
        }
    }

    private suspend fun resolvePlayableSource(source: String): String {
        if (source.startsWith("firestore-audio://", ignoreCase = true)) {
            return resolveFirestoreAudioToCacheFile(source)
        }
        val isBase64Media = source.startsWith("data:audio/", ignoreCase = true) ||
            source.startsWith("data:video/mpeg", ignoreCase = true) ||
            source.startsWith("data:video/mpg", ignoreCase = true)
        if (!isBase64Media) {
            return source
        }
        return withContext(Dispatchers.IO) {
            val commaIndex = source.indexOf(',')
            require(commaIndex > 0) { "Invalid audio data" }
            val header = source.substring(0, commaIndex).lowercase()
            val ext = when {
                header.contains("wav") -> "wav"
                header.contains("ogg") -> "ogg"
                header.contains("mp4") || header.contains("m4a") -> "m4a"
                header.contains("aac") -> "aac"
                header.contains("mpeg") || header.contains("mpg") -> "mp3"
                else -> "mp3"
            }
            val base64Body = source.substring(commaIndex + 1)
            val bytes = Base64.decode(base64Body, Base64.DEFAULT)
            val cacheDir = File(appContext.cacheDir, "mantra_audio_cache").apply { mkdirs() }
            val outFile = File(cacheDir, "mantra_${source.hashCode().toUInt()}.$ext")
            if (!outFile.exists() || outFile.length() != bytes.size.toLong()) {
                FileOutputStream(outFile).use { it.write(bytes) }
            }
            outFile.absolutePath
        }
    }

    private suspend fun resolveFirestoreAudioToCacheFile(source: String): String = withContext(Dispatchers.IO) {
        val uri = Uri.parse(source)
        val collectionName = uri.host.orEmpty().trim()
        require(collectionName in setOf("mantraAudio", "appSettings", "appConfig")) {
            "Unsupported cloud audio collection"
        }
        val audioId = uri.path.orEmpty().trimStart('/').trim()
        require(audioId.matches(Regex("^[a-zA-Z0-9_-]{3,110}$"))) {
            "Invalid cloud audio identifier"
        }
        val rawExt = uri.getQueryParameter("ext").orEmpty().lowercase().trim()
        val ext = when (rawExt) {
            "wav", "ogg", "m4a", "aac", "webm", "mp3" -> rawExt
            else -> "mp3"
        }

        val cacheDir = File(appContext.cacheDir, "mantra_audio_cache").apply { mkdirs() }
        val outFile = File(cacheDir, "fs_${collectionName}_${audioId}.$ext")
        if (outFile.exists() && outFile.length() > 0L) {
            return@withContext outFile.absolutePath
        }

        val db = FirebaseFirestore.getInstance()
        val col = db.collection(collectionName)
        var chunkCount = uri.getQueryParameter("chunks")?.toIntOrNull() ?: 0
        if (chunkCount <= 0) {
            val metaSnap = col.document("${audioId}_meta").get().await()
            require(metaSnap.exists()) { "Cloud audio metadata not found." }
            chunkCount = (metaSnap.getLong("chunkCount")?.toInt() ?: 0)
        }
        require(chunkCount in 1..200) { "Invalid cloud audio chunk count." }

        val tmpFile = File(cacheDir, "fs_${collectionName}_${audioId}.${ext}.tmp")
        try {
            FileOutputStream(tmpFile).use { fos ->
                // Fetch in bounded parallel batches of 6 and stream directly to disk to keep memory usage low
                val batchSize = 6
                var start = 0
                while (start < chunkCount) {
                    val end = minOf(chunkCount, start + batchSize)
                    val batchData: List<String> = coroutineScope {
                        (start until end).map { idx ->
                            async {
                                val chunkId = "${audioId}_c${idx.toString().padStart(3, '0')}"
                                val snap = col.document(chunkId).get().await()
                                require(snap.exists()) { "Missing audio chunk #${idx + 1}" }
                                snap.getString("data").orEmpty()
                            }
                        }.awaitAll()
                    }
                    batchData.forEach { b64 ->
                        if (b64.isNotEmpty()) {
                            fos.write(Base64.decode(b64, Base64.DEFAULT))
                        }
                    }
                    start = end
                }
                fos.flush()
            }
            if (outFile.exists()) outFile.delete()
            if (!tmpFile.renameTo(outFile)) {
                tmpFile.copyTo(outFile, overwrite = true)
                tmpFile.delete()
            }
        } catch (e: Exception) {
            runCatching { tmpFile.delete() }
            throw e
        }
        outFile.absolutePath
    }

    fun seekTo(positionMs: Int) {
        val player = mediaPlayer ?: return
        val maxDuration = _state.value.durationMs.coerceAtLeast(0)
        val clamped = positionMs.coerceIn(0, maxDuration)
        runCatching { player.seekTo(clamped) }
        _state.update { it.copy(currentPositionMs = clamped) }
    }

    fun seekBy(deltaMs: Int) {
        seekTo(_state.value.currentPositionMs + deltaMs)
    }

    fun stop() {
        loadJob?.cancel()
        releasePlayerOnly()
        activeSource = ""
        val keepRepeat = _state.value.repeatMode
        val keepShuffle = _state.value.isShuffleEnabled
        val keepQueue = _state.value.queueIds
        _state.value = MantraPlaybackState(
            repeatMode = keepRepeat,
            isShuffleEnabled = keepShuffle,
            queueIds = keepQueue
        )
    }

    fun syncLiveCatalog(mantras: List<SpiritualMantra>) {
        latestCatalog = mantras
        val playableIds = mantras.filter { it.audioUrl.isNotBlank() }.mapTo(mutableSetOf()) { it.id }
        val filteredQueue = _state.value.queueIds.filter { it in playableIds }
        if (filteredQueue.size != _state.value.queueIds.size) {
            _state.update { it.copy(queueIds = filteredQueue) }
        }
        val currentId = _state.value.currentMantraId ?: return
        val updated = mantras.firstOrNull { it.id == currentId }
        if (updated == null || updated.audioUrl.isBlank()) {
            stop()
            return
        }
        val latestUrl = updated.audioUrl.trim()
        val updatedBackendLoop = updated.loopEnabled
        val updatedTargetCount = if (updatedBackendLoop) updated.loopCount.coerceIn(0, 1008) else 1
        val cur = _state.value
        if (updated.title != cur.title ||
            updated.deity != cur.deity ||
            updatedBackendLoop != cur.backendLoopEnabled ||
            updatedTargetCount != cur.targetPlayCount
        ) {
            _state.update {
                it.copy(
                    title = updated.title,
                    deity = updated.deity,
                    backendLoopEnabled = updatedBackendLoop,
                    targetPlayCount = updatedTargetCount,
                    repeatMode = if (updatedBackendLoop) MantraRepeatMode.REPEAT_ONE else MantraRepeatMode.OFF
                )
            }
        }
        if (latestUrl.isNotBlank() && latestUrl != activeSource && _state.value.isPlaying) {
            startNewTrack(updated, latestUrl)
        }
    }

    fun release() {
        loadJob?.cancel()
        releasePlayerOnly()
        scope.cancel()
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null) {
                    val playing = runCatching { player.isPlaying }.getOrDefault(false)
                    val pos = runCatching { player.currentPosition }.getOrDefault(0).coerceAtLeast(0)
                    val dur = runCatching { player.duration }.getOrDefault(_state.value.durationMs).coerceAtLeast(0)
                    _state.update {
                        it.copy(
                            isPlaying = playing,
                            currentPositionMs = pos,
                            durationMs = if (dur > 0) dur else it.durationMs
                        )
                    }
                    if (!playing) break
                } else {
                    break
                }
                delay(300L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayerOnly() {
        stopProgressPolling()
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.reset() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }
}
