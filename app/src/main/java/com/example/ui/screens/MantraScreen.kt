package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.MantraAudioPlayer
import com.example.audio.MantraPlaybackState
import com.example.data.model.SpiritualMantra
import com.example.ui.components.CatalogImage
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SpiritualTopBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MantraScreen(
    mantras: List<SpiritualMantra>,
    audioPlayer: MantraAudioPlayer,
    openMantraId: String? = null,
    onConsumeOpenMantra: () -> Unit = {},
    onRefreshLive: () -> Unit = {},
    cartCount: Int = 0,
    onCartClick: () -> Unit = {}
) {
    val playbackState by audioPlayer.state.collectAsStateWithLifecycle()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var activeMantraId by remember { mutableStateOf<String?>(null) }
    var showQueueSheet by remember { mutableStateOf(false) }

    LaunchedEffect(openMantraId, mantras) {
        if (!openMantraId.isNullOrBlank() && mantras.any { it.id == openMantraId }) {
            activeMantraId = openMantraId
            onConsumeOpenMantra()
        }
    }

    val activeMantra = remember(mantras, activeMantraId) {
        activeMantraId?.let { id -> mantras.firstOrNull { it.id == id } }
    }

    val categories = remember(mantras) {
        listOf("All") + mantras.map { it.category.trim() }
            .filter { it.isNotBlank() }
            .distinct()
    }

    LaunchedEffect(categories) {
        if (selectedCategory != "All" && selectedCategory !in categories) {
            selectedCategory = "All"
        }
    }

    val featuredMantra = remember(mantras) {
        mantras.firstOrNull { it.featured } ?: mantras.firstOrNull()
    }

    val filteredMantras = remember(mantras, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        mantras.filter { m ->
            val catOk = selectedCategory == "All" || m.category.equals(selectedCategory, ignoreCase = true)
            val queryOk = q.isBlank() ||
                m.title.lowercase().contains(q) ||
                m.deity.lowercase().contains(q) ||
                m.category.lowercase().contains(q) ||
                m.sanskritText.lowercase().contains(q) ||
                m.transliteration.lowercase().contains(q) ||
                m.meaning.lowercase().contains(q)
            catOk && queryOk
        }
    }

    Scaffold(
        containerColor = IvoryWhite,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            SpiritualTopBar(
                title = "Mantras & Bhajans",
                subtitle = "वैदिक मंत्र, भजन एवं MP3 प्लेयर • Live",
                onBack = null,
                cartCount = cartCount,
                onCartClick = onCartClick
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Dedicated MP3 Mantra & Bhajan Player Deck (always visible in Mantra section)
            item(key = "mantra_mp3_player_deck") {
                MantraSectionMp3PlayerDeck(
                    mantras = mantras,
                    playbackState = playbackState,
                    onPlayMantra = { audioPlayer.playOrToggle(it) },
                    onPreviousTrack = { audioPlayer.playPrevious(mantras) },
                    onNextTrack = { audioPlayer.playNext(mantras) },
                    onSeekTo = { audioPlayer.seekTo(it) },
                    onSeekBy = { audioPlayer.seekBy(it) },
                    onCycleRepeat = { audioPlayer.cycleRepeatMode() },
                    onToggleShuffle = { audioPlayer.toggleShuffle() },
                    onOpenQueue = { showQueueSheet = true },
                    onOpenLyrics = { activeMantraId = it.id }
                )
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mantra_search_input"),
                    placeholder = { Text("Search Mantra, Bhajan, Gayatri, Shiva...", color = MutedText) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = DeepMaroon) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = MutedText)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite,
                        focusedBorderColor = DeepMaroon,
                        unfocusedBorderColor = GoldenBorder
                    )
                )
            }

            // Featured "Mantra of the Day" Hero Card
            if (featuredMantra != null && searchQuery.isBlank() && selectedCategory == "All") {
                item(key = "featured_${featuredMantra.id}") {
                    val hasAudio = featuredMantra.audioUrl.isNotBlank()
                    val isThisFeatured = playbackState.currentMantraId == featuredMantra.id
                    FeaturedMantraHeroCard(
                        mantra = featuredMantra,
                        hasAudio = hasAudio,
                        isPlaying = isThisFeatured && playbackState.isPlaying,
                        isBuffering = isThisFeatured && playbackState.isBuffering,
                        onOpen = { activeMantraId = featuredMantra.id },
                        onPlayToggle = { audioPlayer.playOrToggle(featuredMantra) }
                    )
                }
            }

            // Category Filter Chips (Live-derived from backend mantras)
            if (categories.size > 1) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { cat ->
                            val isSelected = selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedCategory = cat },
                                modifier = Modifier.testTag("mantra_filter_$cat"),
                                label = {
                                    Text(
                                        text = cat,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = PureWhite,
                                    labelColor = DarkText,
                                    selectedContainerColor = DeepMaroon,
                                    selectedLabelColor = PureWhite
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = GoldenBorder,
                                    selectedBorderColor = DeepMaroon
                                )
                            )
                        }
                    }
                }
            }

            // Section Title + Live Refresh
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == "All") "All Mantras & Bhajans" else "$selectedCategory Collection",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${filteredMantras.size} live",
                            style = MaterialTheme.typography.labelMedium,
                            color = SuccessGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = onRefreshLive,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("mantra_live_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh Live Mantras & Bhajans",
                                tint = DeepMaroon,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            if (filteredMantras.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Outlined.MenuBook,
                        title = "No Mantras Found",
                        subtitle = "Try another deity or clear your filter to browse all Vedic mantras.",
                        ctaText = "Show All Mantras",
                        onCtaClick = {
                            searchQuery = ""
                            selectedCategory = "All"
                        }
                    )
                }
            } else {
                items(filteredMantras, key = { it.id }) { mantra ->
                    val hasAudio = mantra.audioUrl.isNotBlank()
                    val isThis = playbackState.currentMantraId == mantra.id
                    val isQueued = mantra.id in playbackState.queueIds
                    MantraListCard(
                        mantra = mantra,
                        hasAudio = hasAudio,
                        isPlaying = isThis && playbackState.isPlaying,
                        isBuffering = isThis && playbackState.isBuffering,
                        isQueued = isQueued,
                        onClick = { activeMantraId = mantra.id },
                        onPlayToggle = { audioPlayer.playOrToggle(mantra) },
                        onToggleQueue = { audioPlayer.toggleQueueItem(mantra) }
                    )
                }
            }
        }
    }

    activeMantra?.let { mantra ->
        MantraReaderAndJaapSheet(
            mantra = mantra,
            playbackState = playbackState,
            onPlayPause = { audioPlayer.playOrToggle(mantra) },
            onSeekTo = { audioPlayer.seekTo(it) },
            onSeekBy = { audioPlayer.seekBy(it) },
            onCycleRepeat = { audioPlayer.cycleRepeatMode() },
            onToggleShuffle = { audioPlayer.toggleShuffle() },
            onStop = { audioPlayer.stop() },
            onDismiss = { activeMantraId = null }
        )
    }

    if (showQueueSheet) {
        MantraPlaylistQueueSheet(
            mantras = mantras,
            playbackState = playbackState,
            onPlayTrack = { audioPlayer.playOrToggle(it) },
            onPlayQueue = { audioPlayer.playQueue(mantras) },
            onAddToQueue = { audioPlayer.addToQueue(it) },
            onRemoveFromQueue = { audioPlayer.removeFromQueue(it) },
            onMoveItem = { from, to -> audioPlayer.moveQueueItem(from, to) },
            onClearQueue = { audioPlayer.clearQueue() },
            onCycleRepeat = { audioPlayer.cycleRepeatMode() },
            onToggleShuffle = { audioPlayer.toggleShuffle() },
            onDismiss = { showQueueSheet = false }
        )
    }
}

@Composable
private fun FeaturedMantraHeroCard(
    mantra: SpiritualMantra,
    hasAudio: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onOpen: () -> Unit,
    onPlayToggle: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("featured_mantra_card")
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.5.dp, GoldenAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(DeepMaroonDark, DeepMaroon, PremiumSaffron)
                    )
                )
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SaffronSoft.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, GoldenAccent.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = SaffronSoft,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "MANTRA OF THE DAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = SaffronSoft,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                    Text(
                        text = mantra.deity,
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmCream,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = mantra.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )

                if (mantra.showText && mantra.sanskritText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PureWhite.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.18f))
                    ) {
                        Text(
                            text = mantra.sanskritText,
                            fontFamily = DevanagariFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 28.sp,
                            color = PureWhite,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                if (mantra.showText && mantra.transliteration.isNotBlank()) {
                    Text(
                        text = mantra.transliteration,
                        style = MaterialTheme.typography.bodySmall,
                        color = WarmCream.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasAudio) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onPlayToggle,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("featured_mantra_audio_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldenAccent,
                                    contentColor = DeepMaroonDark
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                if (isBuffering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = DeepMaroonDark
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isBuffering -> "Streaming..."
                                        isPlaying -> "Pause MP3"
                                        else -> "Play MP3"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = onOpen,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("featured_mantra_jaap_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PureWhite,
                                    contentColor = DeepMaroon
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.SelfImprovement, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Read & Jaap", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = SaffronSoft,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${mantra.recommendedCount}x • ${mantra.bestTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 180.dp)
                            )
                        }
                        Button(
                            onClick = onOpen,
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("featured_mantra_jaap_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureWhite,
                                contentColor = DeepMaroon
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.SelfImprovement, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Jaap", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MantraListCard(
    mantra: SpiritualMantra,
    hasAudio: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isQueued: Boolean,
    onClick: () -> Unit,
    onPlayToggle: () -> Unit,
    onToggleQueue: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mantra_card_${mantra.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = BorderStroke(if (isPlaying) 1.5.dp else 1.dp, if (isPlaying) PremiumSaffron else GoldenBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPlaying) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mantra.imageUrl.isNotBlank()) {
                    CatalogImage(
                        imageUrl = mantra.imageUrl,
                        fallbackRes = if (mantra.imageRes != 0) mantra.imageRes else R.drawable.img_puja_samagri,
                        contentDescription = mantra.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(SaffronSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "ॐ",
                            fontFamily = DevanagariFontFamily,
                            fontSize = 24.sp,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SaffronSoft
                        ) {
                            Text(
                                text = mantra.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepMaroon,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = "• ${mantra.deity}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PremiumSaffron,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = mantra.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (hasAudio) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = if (isPlaying) listOf(DeepMaroon, PremiumSaffron)
                                    else listOf(PremiumSaffron, DeepMaroon)
                                )
                            )
                            .testTag("mantra_play_btn_${mantra.id}")
                            .clickable(onClick = onPlayToggle),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.2.dp,
                                color = PureWhite
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "Pause ${mantra.title} MP3" else "Play ${mantra.title} MP3",
                                tint = PureWhite,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Open Mantra",
                        tint = DeepMaroon
                    )
                }
            }

            // Sacred Sanskrit / Lyrics Preview Box (controlled live by backend showText flag)
            if (mantra.showText && mantra.sanskritText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmCream,
                    border = BorderStroke(1.dp, DividerWarm)
                ) {
                    Text(
                        text = mantra.sanskritText,
                        fontFamily = DevanagariFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 24.sp,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Medium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            if (mantra.showText && mantra.meaning.isNotBlank()) {
                Text(
                    text = mantra.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasAudio) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = SuccessGreen.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.35f)),
                        modifier = Modifier.clickable(onClick = onPlayToggle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = SuccessGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            val loopTag = when {
                                mantra.loopEnabled && mantra.loopCount == 0 -> " • Loop ∞"
                                mantra.loopEnabled && mantra.loopCount > 1 -> " • ${mantra.loopCount}×"
                                else -> ""
                            }
                            Text(
                                text = when {
                                    isPlaying -> "Playing$loopTag"
                                    mantra.audioDuration.isNotBlank() -> "Audio • ${mantra.audioDuration}$loopTag"
                                    else -> "Audio$loopTag"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = GoldenAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = mantra.bestTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 190.dp)
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasAudio) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isQueued) DeepMaroon else SaffronSoft,
                            border = BorderStroke(1.dp, if (isQueued) DeepMaroon else GoldenBorder),
                            modifier = Modifier
                                .testTag("mantra_queue_btn_${mantra.id}")
                                .clickable(onClick = onToggleQueue)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isQueued) Icons.Filled.PlaylistAddCheck else Icons.Filled.PlaylistAdd,
                                    contentDescription = if (isQueued) "Remove from Queue" else "Add to Playlist Queue",
                                    tint = if (isQueued) GoldenAccent else DeepMaroon,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isQueued) "Queued" else "Queue",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isQueued) PureWhite else DeepMaroon,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaroonSoft
                    ) {
                        Text(
                            text = "Jaap ${mantra.recommendedCount}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MantraReaderAndJaapSheet(
    mantra: SpiritualMantra,
    playbackState: MantraPlaybackState,
    onPlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onSeekBy: (Int) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var fontSizeSp by remember(mantra.id) { mutableFloatStateOf(21f) }
    var chantCount by remember(mantra.id) { mutableIntStateOf(0) }
    var completedMalas by remember(mantra.id) { mutableIntStateOf(0) }
    var pulseTrigger by remember { mutableStateOf(false) }

    val beadScale by animateFloatAsState(
        targetValue = if (pulseTrigger) 0.92f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "jaap_bead_scale"
    )

    LaunchedEffect(pulseTrigger) {
        if (pulseTrigger) {
            delay(110)
            pulseTrigger = false
        }
    }

    val target = mantra.recommendedCount.coerceAtLeast(1)
    val progress = (chantCount.toFloat() / target.toFloat()).coerceIn(0f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = IvoryWhite,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header badges + font size controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(8.dp), color = SaffronSoft) {
                        Text(
                            text = mantra.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepMaroon,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = mantra.deity,
                        style = MaterialTheme.typography.labelMedium,
                        color = PremiumSaffron,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp - 2f).coerceAtLeast(15f) },
                        modifier = Modifier.size(36.dp).testTag("mantra_font_decrease")
                    ) {
                        Text("A-", color = DeepMaroon, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    IconButton(
                        onClick = { fontSizeSp = (fontSizeSp + 2f).coerceAtMost(30f) },
                        modifier = Modifier.size(36.dp).testTag("mantra_font_increase")
                    ) {
                        Text("A+", color = DeepMaroon, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                    IconButton(
                        onClick = {
                            val clipText = buildString {
                                appendLine(mantra.title)
                                appendLine(mantra.sanskritText)
                                if (mantra.transliteration.isNotBlank()) appendLine(mantra.transliteration)
                                if (mantra.meaning.isNotBlank()) appendLine("Meaning: ${mantra.meaning}")
                            }.trim()
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            clipboard?.setPrimaryClip(ClipData.newPlainText(mantra.title, clipText))
                            Toast.makeText(context, "Mantra copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(36.dp).testTag("mantra_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy Mantra",
                            tint = DeepMaroon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = mantra.title,
                style = MaterialTheme.typography.headlineSmall,
                color = DeepMaroon,
                fontWeight = FontWeight.Bold
            )

            // Full Sacred MP3 Player Card (shown when backend MP3 is available)
            if (mantra.audioUrl.isNotBlank()) {
                MantraFullAudioPlayerCard(
                    mantra = mantra,
                    playbackState = playbackState,
                    onPlayPause = onPlayPause,
                    onSeekTo = onSeekTo,
                    onSeekBy = onSeekBy,
                    onCycleRepeat = onCycleRepeat,
                    onToggleShuffle = onToggleShuffle,
                    onStop = onStop
                )
            }

            // Full Sanskrit / Bhajan Lyrics Card (controlled live by backend showText flag)
            if (mantra.showText && (mantra.sanskritText.isNotBlank() || mantra.transliteration.isNotBlank())) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmCream),
                    border = BorderStroke(1.2.dp, GoldenAccent)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (mantra.sanskritText.isNotBlank()) {
                            Text(
                                text = mantra.sanskritText,
                                fontFamily = DevanagariFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.55f).sp,
                                color = DeepMaroon,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (mantra.transliteration.isNotBlank()) {
                            if (mantra.sanskritText.isNotBlank()) {
                                HorizontalDivider(color = DividerWarm)
                            }
                            Text(
                                text = mantra.transliteration,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DarkText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Interactive Jaap Mala Counter
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, GoldenBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Interactive Jaap Counter",
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepMaroon,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (completedMalas > 0) "Completed Malas: $completedMalas" else "Target: $target chants",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (completedMalas > 0) SuccessGreen else MutedText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(
                            onClick = {
                                chantCount = 0
                                completedMalas = 0
                            },
                            modifier = Modifier.testTag("jaap_reset_button")
                        ) {
                            Text("Reset", color = DeepMaroon)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = PremiumSaffron,
                        trackColor = WarmCreamDarker
                    )

                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .scale(beadScale)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(PremiumSaffron, DeepMaroon)
                                )
                            )
                            .testTag("jaap_chant_button")
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                pulseTrigger = true
                                val next = chantCount + 1
                                if (next >= target) {
                                    completedMalas += 1
                                    chantCount = 0
                                    Toast.makeText(context, "Mala #$completedMalas completed!", Toast.LENGTH_SHORT).show()
                                } else {
                                    chantCount = next
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$chantCount",
                                style = MaterialTheme.typography.headlineMedium,
                                color = PureWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "/ $target",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmCream
                            )
                        }
                    }

                    Text(
                        text = "Tap bead each time you chant",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedText
                    )
                }
            }

            if (mantra.showText && mantra.meaning.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Meaning",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = mantra.meaning,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkText
                    )
                }
            }

            if (mantra.showText && mantra.benefits.isNotBlank()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Spiritual Benefits",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepMaroon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = mantra.benefits,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkText
                    )
                }
            }

            if (mantra.bestTime.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarmCream,
                    border = BorderStroke(1.dp, DividerWarm)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = PremiumSaffron)
                        Column {
                            Text("Best Time to Chant", style = MaterialTheme.typography.labelSmall, color = MutedText)
                            Text(mantra.bestTime, style = MaterialTheme.typography.bodyMedium, color = DarkText, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("mantra_sheet_close_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepMaroon)
            ) {
                Text("Done", color = PureWhite, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
