package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.MantraPlaybackState
import com.example.audio.MantraRepeatMode
import com.example.audio.formatAudioMillis
import com.example.data.model.SpiritualMantra
import com.example.ui.components.CatalogImage
import com.example.ui.theme.*

private val ColorMaroonWarm = androidx.compose.ui.graphics.Color(0xFF9A3412)

/**
 * Dedicated always-visible MP3 Mantra & Bhajan Player Deck placed right inside the Mantra section.
 * Supports Playlist Queue, Repeat Off / Repeat All / Repeat One, and Shuffle, live-synced with Admin Backend.
 */
@Composable
fun MantraSectionMp3PlayerDeck(
    mantras: List<SpiritualMantra>,
    playbackState: MantraPlaybackState,
    onPlayMantra: (SpiritualMantra) -> Unit,
    onPreviousTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSeekBy: (Int) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenLyrics: (SpiritualMantra) -> Unit,
    modifier: Modifier = Modifier
) {
    val playableTracks = remember(mantras) {
        mantras.filter { it.audioUrl.isNotBlank() }
    }

    val activeTrack = remember(mantras, playableTracks, playbackState.currentMantraId) {
        mantras.firstOrNull { it.id == playbackState.currentMantraId }
            ?: playableTracks.firstOrNull()
            ?: mantras.firstOrNull()
    }

    val hasAnyMp3 = playableTracks.isNotEmpty()
    val hasActiveAudio = activeTrack?.audioUrl?.isNotBlank() == true
    val isThisLoaded = activeTrack != null && playbackState.currentMantraId == activeTrack.id
    val isPlaying = isThisLoaded && playbackState.isPlaying
    val isBuffering = isThisLoaded && playbackState.isBuffering
    val queueCount = playbackState.queueIds.size

    val currentMs = if (isThisLoaded) playbackState.currentPositionMs else 0
    val durationMs = if (isThisLoaded && playbackState.durationMs > 0) playbackState.durationMs else 0

    var sliderPosition by remember(activeTrack?.id) { mutableFloatStateOf(0f) }
    var isDragging by remember(activeTrack?.id) { mutableStateOf(false) }

    LaunchedEffect(currentMs, durationMs, isDragging) {
        if (!isDragging && durationMs > 0) {
            sliderPosition = (currentMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else if (!isDragging && durationMs == 0) {
            sliderPosition = 0f
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mantra_section_mp3_player"),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, GoldenAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepMaroonDark, DeepMaroon, ColorMaroonWarm)
                    )
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Top Player Status Header + Playlist Queue Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = GoldenAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "MP3 / MPEG MANTRA PLAYER",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldenAccent,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (queueCount > 0) GoldenAccent else PureWhite.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, GoldenAccent.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .testTag("section_mp3_queue_button")
                                .clickable(onClick = onOpenQueue)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                                    contentDescription = "Open Playlist Queue",
                                    tint = if (queueCount > 0) DeepMaroonDark else GoldenAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (queueCount > 0) "Queue ($queueCount)" else "Playlist",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (queueCount > 0) DeepMaroonDark else PureWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (hasAnyMp3) SuccessGreen.copy(alpha = 0.24f) else PureWhite.copy(alpha = 0.14f),
                            border = BorderStroke(
                                1.dp,
                                if (hasAnyMp3) SuccessGreen.copy(alpha = 0.7f) else GoldenAccent.copy(alpha = 0.5f)
                            )
                        ) {
                            Text(
                                text = if (hasAnyMp3) "● ${playableTracks.size} MP3" else "● LIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Now Playing / Selected Track Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(PureWhite.copy(alpha = 0.10f))
                        .clickable(enabled = activeTrack != null) {
                            activeTrack?.let(onOpenLyrics)
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (activeTrack != null && activeTrack.imageUrl.isNotBlank()) {
                        CatalogImage(
                            imageUrl = activeTrack.imageUrl,
                            fallbackRes = if (activeTrack.imageRes != 0) activeTrack.imageRes else R.drawable.img_puja_samagri,
                            contentDescription = activeTrack.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(colors = listOf(GoldenAccent, PremiumSaffron))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "ॐ",
                                fontFamily = DevanagariFontFamily,
                                fontSize = 26.sp,
                                color = DeepMaroonDark,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = activeTrack?.title ?: "Sacred Mantras & Bhajans",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val activeLoopSummary = when {
                            isThisLoaded -> playbackState.countBadgeLabel
                            activeTrack?.loopEnabled == true && activeTrack.loopCount == 0 -> "Loop ∞"
                            activeTrack?.loopEnabled == true -> "Loop ${activeTrack.loopCount}×"
                            else -> "1× Play"
                        }
                        val modeTag = buildString {
                            if (playbackState.isShuffleEnabled) append("Shuffle • ")
                            append(activeLoopSummary)
                            if (queueCount > 0) append(" • $queueCount Queued")
                        }
                        val subtitle = when {
                            isBuffering -> "Streaming Audio from Cloud..."
                            isPlaying -> "Now Playing • $modeTag"
                            hasActiveAudio -> "${activeTrack?.deity.orEmpty()} • $modeTag"
                            else -> "Upload MP3 / MPEG in Admin Panel — plays live here instantly"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmCream.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Seekbar + Time Display
                Column(modifier = Modifier.fillMaxWidth()) {
                    Slider(
                        value = sliderPosition,
                        onValueChange = {
                            isDragging = true
                            sliderPosition = it
                        },
                        onValueChangeFinished = {
                            if (durationMs > 0) {
                                onSeekTo((sliderPosition * durationMs).toInt())
                            }
                            isDragging = false
                        },
                        enabled = durationMs > 0,
                        colors = SliderDefaults.colors(
                            thumbColor = GoldenAccent,
                            activeTrackColor = GoldenAccent,
                            inactiveTrackColor = PureWhite.copy(alpha = 0.25f),
                            disabledThumbColor = PureWhite.copy(alpha = 0.55f),
                            disabledActiveTrackColor = PureWhite.copy(alpha = 0.25f),
                            disabledInactiveTrackColor = PureWhite.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("section_mp3_seek_slider")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val curLabel = if (isDragging && durationMs > 0) {
                            formatAudioMillis((sliderPosition * durationMs).toInt())
                        } else {
                            formatAudioMillis(currentMs)
                        }
                        val totLabel = when {
                            durationMs > 0 -> formatAudioMillis(durationMs)
                            !activeTrack?.audioDuration.isNullOrBlank() -> activeTrack!!.audioDuration
                            else -> "00:00"
                        }
                        Text(
                            text = curLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldenAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = totLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmCream.copy(alpha = 0.85f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Main MP3 Player Controls Row: Shuffle | Prev | Play/Pause | Next | Repeat (Off/All/One)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("section_mp3_shuffle_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = if (playbackState.isShuffleEnabled) "Shuffle On" else "Shuffle Off",
                                tint = if (playbackState.isShuffleEnabled) GoldenAccent else PureWhite.copy(alpha = 0.45f),
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = if (playbackState.isShuffleEnabled) "On" else "Shuf",
                                fontSize = 9.sp,
                                color = if (playbackState.isShuffleEnabled) GoldenAccent else PureWhite.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onPreviousTrack,
                        enabled = playableTracks.size > 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("section_mp3_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "Previous Mantra MP3",
                            tint = if (playableTracks.size > 1) PureWhite else PureWhite.copy(alpha = 0.35f),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = { onSeekBy(-10_000) },
                        enabled = isThisLoaded && durationMs > 0,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("section_mp3_rewind_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Replay10,
                            contentDescription = "Rewind 10s",
                            tint = if (isThisLoaded && durationMs > 0) WarmCream else PureWhite.copy(alpha = 0.35f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(
                                if (hasActiveAudio) {
                                    Brush.linearGradient(colors = listOf(GoldenAccent, PremiumSaffron))
                                } else {
                                    Brush.linearGradient(colors = listOf(PureWhite.copy(alpha = 0.25f), PureWhite.copy(alpha = 0.18f)))
                                }
                            )
                            .testTag("section_mp3_play_pause_button")
                            .clickable(enabled = hasActiveAudio && activeTrack != null) {
                                activeTrack?.let(onPlayMantra)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = DeepMaroonDark
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause MP3" else "Play MP3",
                                tint = if (hasActiveAudio) DeepMaroonDark else PureWhite.copy(alpha = 0.6f),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { onSeekBy(10_000) },
                        enabled = isThisLoaded && durationMs > 0,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("section_mp3_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forward10,
                            contentDescription = "Forward 10s",
                            tint = if (isThisLoaded && durationMs > 0) WarmCream else PureWhite.copy(alpha = 0.35f),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    IconButton(
                        onClick = onNextTrack,
                        enabled = playableTracks.size > 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("section_mp3_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next Mantra MP3",
                            tint = if (playableTracks.size > 1) PureWhite else PureWhite.copy(alpha = 0.35f),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    IconButton(
                        onClick = onCycleRepeat,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("section_mp3_repeat_button")
                    ) {
                        val repeatActive = playbackState.repeatMode != MantraRepeatMode.OFF
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (playbackState.repeatMode == MantraRepeatMode.REPEAT_ONE) {
                                    Icons.Filled.RepeatOne
                                } else {
                                    Icons.Filled.Repeat
                                },
                                contentDescription = playbackState.repeatMode.label,
                                tint = if (repeatActive) GoldenAccent else PureWhite.copy(alpha = 0.45f),
                                modifier = Modifier.size(21.dp)
                            )
                            Text(
                                text = playbackState.repeatMode.shortLabel,
                                fontSize = 9.sp,
                                color = if (repeatActive) GoldenAccent else PureWhite.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Live MP3 Track Quick-Switch Pills
                if (playableTracks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        playableTracks.forEach { track ->
                            val selected = activeTrack?.id == track.id
                            val trackPlaying = playbackState.currentMantraId == track.id && playbackState.isPlaying
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) GoldenAccent else PureWhite.copy(alpha = 0.14f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) GoldenAccent else PureWhite.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .testTag("mp3_queue_chip_${track.id}")
                                    .clickable { onPlayMantra(track) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = if (trackPlaying) Icons.Filled.GraphicEq else Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = if (selected) DeepMaroonDark else GoldenAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) DeepMaroonDark else PureWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (isThisLoaded && !playbackState.errorMessage.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PureWhite.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, SaffronSoft.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = playbackState.errorMessage,
                            style = MaterialTheme.typography.labelSmall,
                            color = SaffronSoft,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MantraMiniPlayerBar(
    playbackState: MantraPlaybackState,
    hasMultipleTracks: Boolean = false,
    onTogglePlay: () -> Unit,
    onNextTrack: () -> Unit = {},
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onOpenQueue: () -> Unit = {},
    onStop: () -> Unit,
    onOpenMantra: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (playbackState.currentMantraId == null) return

    val progress = if (playbackState.durationMs > 0) {
        (playbackState.currentPositionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val repeatActive = playbackState.repeatMode != MantraRepeatMode.OFF

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mantra_footer_audio_bar"),
        color = DeepMaroonDark,
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = GoldenAccent,
                trackColor = PureWhite.copy(alpha = 0.18f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenMantra)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(colors = listOf(PremiumSaffron, GoldenAccent))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = DeepMaroonDark,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = playbackState.title.ifBlank { "Sacred Mantra" },
                        style = MaterialTheme.typography.titleSmall,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val timeStatus = when {
                        playbackState.isBuffering -> "Streaming Audio..."
                        playbackState.errorMessage != null -> playbackState.errorMessage
                        playbackState.durationMs > 0 ->
                            "${formatAudioMillis(playbackState.currentPositionMs)} / ${formatAudioMillis(playbackState.durationMs)} • ${playbackState.countBadgeLabel}"
                        else -> "${playbackState.deity.ifBlank { "Audio" }} • ${playbackState.countBadgeLabel}"
                    }
                    Text(
                        text = timeStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (playbackState.errorMessage != null) SaffronSoft else WarmCream.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("footer_player_shuffle_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = if (playbackState.isShuffleEnabled) "Shuffle On" else "Shuffle Off",
                        tint = if (playbackState.isShuffleEnabled) GoldenAccent else PureWhite.copy(alpha = 0.45f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("footer_player_repeat_button")
                ) {
                    Icon(
                        imageVector = if (playbackState.repeatMode == MantraRepeatMode.REPEAT_ONE) {
                            Icons.Filled.RepeatOne
                        } else {
                            Icons.Filled.Repeat
                        },
                        contentDescription = playbackState.repeatMode.label,
                        tint = if (repeatActive) GoldenAccent else PureWhite.copy(alpha = 0.45f),
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PureWhite)
                        .testTag("footer_player_play_pause_button")
                ) {
                    if (playbackState.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = DeepMaroon
                        )
                    } else {
                        Icon(
                            imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (playbackState.isPlaying) "Pause MP3" else "Play MP3",
                            tint = DeepMaroon,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                if (hasMultipleTracks || playbackState.queueIds.size > 1) {
                    IconButton(
                        onClick = onNextTrack,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("footer_player_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Next Mantra MP3",
                            tint = WarmCream,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                if (playbackState.queueIds.isNotEmpty()) {
                    IconButton(
                        onClick = onOpenQueue,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("footer_player_queue_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.QueueMusic,
                            contentDescription = "Open Mantra Playlist Queue",
                            tint = GoldenAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onStop,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("footer_player_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Stop & Close Audio Player",
                        tint = WarmCream.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MantraFullAudioPlayerCard(
    mantra: SpiritualMantra,
    playbackState: MantraPlaybackState,
    onPlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSeekBy: (Int) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onStop: () -> Unit
) {
    if (mantra.audioUrl.isBlank()) return

    val isThisTrack = playbackState.currentMantraId == mantra.id
    val isPlayingThis = isThisTrack && playbackState.isPlaying
    val isBufferingThis = isThisTrack && playbackState.isBuffering
    val repeatActive = playbackState.repeatMode != MantraRepeatMode.OFF

    val currentMs = if (isThisTrack) playbackState.currentPositionMs else 0
    val durationMs = if (isThisTrack && playbackState.durationMs > 0) playbackState.durationMs else 0

    var sliderPosition by remember(mantra.id) { mutableFloatStateOf(0f) }
    var isDragging by remember(mantra.id) { mutableStateOf(false) }

    LaunchedEffect(currentMs, durationMs, isDragging) {
        if (!isDragging && durationMs > 0) {
            sliderPosition = (currentMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else if (!isDragging && durationMs == 0) {
            sliderPosition = 0f
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mantra_mp3_player_card"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(1.2.dp, if (isPlayingThis) PremiumSaffron else GoldenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SaffronSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GraphicEq,
                            contentDescription = null,
                            tint = DeepMaroon,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "MP3 / MPEG Mantra Audio Player",
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                isPlayingThis && playbackState.backendLoopEnabled && playbackState.targetPlayCount == 0 ->
                                    "Playing in Infinite Loop (#${playbackState.currentPlayCount.coerceAtLeast(1)})"
                                isPlayingThis && playbackState.backendLoopEnabled && playbackState.targetPlayCount > 1 ->
                                    "Playing Count ${playbackState.currentPlayCount.coerceAtLeast(1)} of ${playbackState.targetPlayCount}"
                                isPlayingThis -> "Playing Sacred Audio"
                                mantra.loopEnabled && mantra.loopCount == 0 -> "Backend Loop: Continuous (∞)"
                                mantra.loopEnabled -> "Backend Loop: ${mantra.loopCount}× Auto Count"
                                else -> "Ready to Stream • Single Play (1×)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SaffronSoft
                ) {
                    val badgeText = when {
                        isThisTrack -> playbackState.countBadgeLabel
                        mantra.loopEnabled && mantra.loopCount == 0 -> "Loop ∞"
                        mantra.loopEnabled -> "Loop ${mantra.loopCount}×"
                        else -> "1× Play"
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Seekbar + timestamps
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = sliderPosition,
                    onValueChange = {
                        isDragging = true
                        sliderPosition = it
                    },
                    onValueChangeFinished = {
                        if (durationMs > 0) {
                            onSeekTo((sliderPosition * durationMs).toInt())
                        }
                        isDragging = false
                    },
                    enabled = durationMs > 0,
                    colors = SliderDefaults.colors(
                        thumbColor = DeepMaroon,
                        activeTrackColor = PremiumSaffron,
                        inactiveTrackColor = WarmCreamDarker
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mantra_audio_seek_slider")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val displayCurrent = if (isDragging && durationMs > 0) {
                        formatAudioMillis((sliderPosition * durationMs).toInt())
                    } else {
                        formatAudioMillis(currentMs)
                    }
                    val displayTotal = when {
                        durationMs > 0 -> formatAudioMillis(durationMs)
                        mantra.audioDuration.isNotBlank() -> mantra.audioDuration
                        else -> "--:--"
                    }
                    Text(
                        text = displayCurrent,
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepMaroon,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = displayTotal,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Playback controls row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sheet_audio_shuffle_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Shuffle,
                            contentDescription = if (playbackState.isShuffleEnabled) "Shuffle On" else "Shuffle Off",
                            tint = if (playbackState.isShuffleEnabled) PremiumSaffron else MutedText,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = if (playbackState.isShuffleEnabled) "Shuf" else "Off",
                            fontSize = 9.sp,
                            color = if (playbackState.isShuffleEnabled) PremiumSaffron else MutedText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                IconButton(
                    onClick = { onSeekBy(-10_000) },
                    enabled = isThisTrack && durationMs > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sheet_audio_rewind_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Replay10,
                        contentDescription = "Rewind 10 seconds",
                        tint = if (isThisTrack && durationMs > 0) DeepMaroon else MutedText.copy(alpha = 0.45f),
                        modifier = Modifier.size(26.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(colors = listOf(PremiumSaffron, DeepMaroon))
                        )
                        .testTag("sheet_audio_play_pause_button")
                        .clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    if (isBufferingThis) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.6.dp,
                            color = PureWhite
                        )
                    } else {
                        Icon(
                            imageVector = if (isPlayingThis) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlayingThis) "Pause Mantra MP3" else "Play Mantra MP3",
                            tint = PureWhite,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                IconButton(
                    onClick = { onSeekBy(10_000) },
                    enabled = isThisTrack && durationMs > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sheet_audio_forward_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Forward10,
                        contentDescription = "Forward 10 seconds",
                        tint = if (isThisTrack && durationMs > 0) DeepMaroon else MutedText.copy(alpha = 0.45f),
                        modifier = Modifier.size(26.dp)
                    )
                }

                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("sheet_audio_repeat_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (playbackState.repeatMode == MantraRepeatMode.REPEAT_ONE) {
                                Icons.Filled.RepeatOne
                            } else {
                                Icons.Filled.Repeat
                            },
                            contentDescription = playbackState.repeatMode.label,
                            tint = if (repeatActive) PremiumSaffron else MutedText,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = playbackState.repeatMode.shortLabel,
                            fontSize = 9.sp,
                            color = if (repeatActive) PremiumSaffron else MutedText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isThisTrack && !playbackState.errorMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WishlistRed.copy(alpha = 0.1f),
                    border = BorderStroke(1.dp, WishlistRed.copy(alpha = 0.3f))
                ) {
                    Text(
                        text = playbackState.errorMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = WishlistRed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MantraPlaylistQueueSheet(
    mantras: List<SpiritualMantra>,
    playbackState: MantraPlaybackState,
    onPlayTrack: (SpiritualMantra) -> Unit,
    onPlayQueue: () -> Unit,
    onAddToQueue: (SpiritualMantra) -> Unit,
    onRemoveFromQueue: (String) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onClearQueue: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onDismiss: () -> Unit
) {
    val playableById = remember(mantras) {
        mantras.filter { it.audioUrl.isNotBlank() }.associateBy { it.id }
    }
    val queuedMantras = remember(playbackState.queueIds, playableById) {
        playbackState.queueIds.mapNotNull { playableById[it] }
    }
    val unqueuedPlayable = remember(mantras, playbackState.queueIds) {
        val queuedSet = playbackState.queueIds.toSet()
        mantras.filter { it.audioUrl.isNotBlank() && it.id !in queuedSet }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IvoryWhite,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Sacred Playlist Queue",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${queuedMantras.size} mantra(s) queued • ${playbackState.repeatMode.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MutedText
                    )
                }
                if (queuedMantras.isNotEmpty()) {
                    TextButton(
                        onClick = onClearQueue,
                        modifier = Modifier.testTag("queue_clear_button")
                    ) {
                        Text("Clear All", color = WishlistRed, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Quick Mode Controls Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = playbackState.isShuffleEnabled,
                    onClick = onToggleShuffle,
                    leadingIcon = {
                        Icon(Icons.Filled.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text(if (playbackState.isShuffleEnabled) "Shuffle ON" else "Shuffle") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = PureWhite,
                        selectedLeadingIconColor = GoldenAccent
                    ),
                    modifier = Modifier.testTag("queue_shuffle_chip")
                )
                FilterChip(
                    selected = playbackState.repeatMode != MantraRepeatMode.OFF,
                    onClick = onCycleRepeat,
                    leadingIcon = {
                        Icon(
                            imageVector = if (playbackState.repeatMode == MantraRepeatMode.REPEAT_ONE) {
                                Icons.Filled.RepeatOne
                            } else {
                                Icons.Filled.Repeat
                            },
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = { Text(playbackState.repeatMode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepMaroon,
                        selectedLabelColor = PureWhite,
                        selectedLeadingIconColor = GoldenAccent
                    ),
                    modifier = Modifier.testTag("queue_repeat_chip")
                )
                if (queuedMantras.isNotEmpty()) {
                    Spacer(modifier = Modifier.weight(1f))
                    Button(
                        onClick = onPlayQueue,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("queue_play_all_button")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = PureWhite)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (queuedMantras.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = WarmCream,
                            border = BorderStroke(1.dp, GoldenBorder)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.QueueMusic,
                                    contentDescription = null,
                                    tint = DeepMaroon,
                                    modifier = Modifier.size(30.dp)
                                )
                                Text(
                                    "Your Mantra Playlist Queue is empty",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Tap + below or 'Queue' on any MP3 Mantra card to build your continuous bhajan & chant queue.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedText
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(queuedMantras, key = { _, item -> "q_${item.id}" }) { index, track ->
                        val isPlayingThis = playbackState.currentMantraId == track.id && playbackState.isPlaying
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isPlayingThis) SaffronSoft else PureWhite,
                            border = BorderStroke(1.dp, if (isPlayingThis) PremiumSaffron else DividerWarm),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayTrack(track) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${index + 1}.",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepMaroon,
                                    fontWeight = FontWeight.Bold
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DarkText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${track.deity} • ${track.category}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveItem(index, index - 1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.KeyboardArrowUp,
                                        contentDescription = "Move Up",
                                        tint = if (index > 0) DeepMaroon else MutedText.copy(alpha = 0.35f)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveItem(index, index + 1) },
                                    enabled = index < queuedMantras.lastIndex,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "Move Down",
                                        tint = if (index < queuedMantras.lastIndex) DeepMaroon else MutedText.copy(alpha = 0.35f)
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveFromQueue(track.id) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = "Remove from Queue",
                                        tint = WishlistRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (unqueuedPlayable.isNotEmpty()) {
                    item {
                        Text(
                            text = "Add Available MP3 Mantras & Bhajans",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    itemsIndexed(unqueuedPlayable, key = { _, item -> "add_${item.id}" }) { _, track ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PureWhite,
                            border = BorderStroke(1.dp, DividerWarm),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.MusicNote, contentDescription = null, tint = PremiumSaffron, modifier = Modifier.size(18.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, style = MaterialTheme.typography.bodyMedium, color = DarkText, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.deity, style = MaterialTheme.typography.labelSmall, color = MutedText)
                                }
                                FilledTonalButton(
                                    onClick = { onAddToQueue(track) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = SaffronSoft, contentColor = DeepMaroon)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Add", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
