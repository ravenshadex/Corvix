package com.corvix.player.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.corvix.player.R
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.corvix.player.model.AppScreen
import com.corvix.player.model.RepeatMode
import com.corvix.player.model.SheetType
import com.corvix.player.model.Track
import com.corvix.player.model.formatSeconds
import com.corvix.player.ui.components.ArtworkBox
import com.corvix.player.ui.theme.LocalCorvixPalette
import com.corvix.player.viewmodel.CorvixUiState
import com.corvix.player.viewmodel.CorvixViewModel
import kotlin.math.roundToInt

@Immutable
private data class XpressThemeColors(
    val isDark: Boolean,
    val bgCanvas: Color,
    val barTop: Color,
    val barBottom: Color,
    val barBevel: Color,
    val hairline: Color,
    val softkeyDivider: Color,
    val crimsonTop: Color,
    val crimsonBottom: Color,
    val crimsonBorder: Color,
    val crimsonGlow: Color,
    val artFrame: Color,
    val artFrameBorder: Color,
    val tickerTop: Color,
    val tickerBot: Color,
    val nextStripBg: Color,
    val queueStripTop: Color,
    val queueStripBot: Color,
    val queueStripContent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val iconMetallicTop: Color,
    val iconMetallicBot: Color,
    val seekTrackBorder: Color
)

private val DarkXpressColors = XpressThemeColors(
    isDark = true,
    bgCanvas = Color(0xFF121212),
    barTop = Color(0xFF262626),
    barBottom = Color(0xFF171717),
    barBevel = Color(0xFF3A3A3A),
    hairline = Color(0xFF2A2A2A),
    softkeyDivider = Color(0xFF0A0A0A),
    crimsonTop = Color(0xFFD91E2A),
    crimsonBottom = Color(0xFF8E1118),
    crimsonBorder = Color(0xFFFF5A65),
    crimsonGlow = Color(0xFFE52430),
    artFrame = Color(0xFF3A181A),
    artFrameBorder = Color(0xFF542024),
    tickerTop = Color(0xFF330C10),
    tickerBot = Color(0xFF190A0C),
    nextStripBg = Color(0xFF171717),
    queueStripTop = Color(0xFF421216),
    queueStripBot = Color(0xFF1F0A0C),
    queueStripContent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF9E9E9E),
    iconMetallicTop = Color(0xFFFFFFFF),
    iconMetallicBot = Color(0xFFA3A3A3),
    seekTrackBorder = Color(0xFF3B3B3B)
)

private val AmoledXpressColors = DarkXpressColors.copy(
    bgCanvas = Color(0xFF000000),
    nextStripBg = Color(0xFF000000)
)

private val LightXpressColors = XpressThemeColors(
    isDark = false,
    bgCanvas = Color(0xFFF3F4F6),
    barTop = Color(0xFFFFFFFF),
    barBottom = Color(0xFFE2E8F0),
    barBevel = Color(0xFFCBD5E1),
    hairline = Color(0xFFDCE1EA),
    softkeyDivider = Color(0xFFCBD5E1),
    crimsonTop = Color(0xFFD91E2A),
    crimsonBottom = Color(0xFF99121B),
    crimsonBorder = Color(0xFFFF6B76),
    crimsonGlow = Color(0xFFC81925),
    artFrame = Color(0xFFEAECEF),
    artFrameBorder = Color(0xFFD1D5DB),
    tickerTop = Color(0xFFFCE7EA),
    tickerBot = Color(0xFFF9D7DC),
    nextStripBg = Color(0xFFEBEFF5),
    queueStripTop = Color(0xFFFAE2E5),
    queueStripBot = Color(0xFFF4CCD2),
    queueStripContent = Color(0xFF7F1D1D),
    textPrimary = Color(0xFF111827),
    textSecondary = Color(0xFF525B6C),
    iconMetallicTop = Color(0xFF374151),
    iconMetallicBot = Color(0xFF111827),
    seekTrackBorder = Color(0xFF94A3B8)
)

private val LocalXpressTheme = staticCompositionLocalOf { DarkXpressColors }

private object XpressPalette {
    val Charcoal: Color @Composable get() = LocalXpressTheme.current.bgCanvas
    val BarTop: Color @Composable get() = LocalXpressTheme.current.barTop
    val BarBottom: Color @Composable get() = LocalXpressTheme.current.barBottom
    val BarBevel: Color @Composable get() = LocalXpressTheme.current.barBevel
    val Hairline: Color @Composable get() = LocalXpressTheme.current.hairline
    val SoftkeyDivider: Color @Composable get() = LocalXpressTheme.current.softkeyDivider
    val CrimsonTop: Color @Composable get() = LocalXpressTheme.current.crimsonTop
    val CrimsonBottom: Color @Composable get() = LocalXpressTheme.current.crimsonBottom
    val CrimsonBorder: Color @Composable get() = LocalXpressTheme.current.crimsonBorder
    val CrimsonGlow: Color @Composable get() = LocalXpressTheme.current.crimsonGlow
    val ArtFrame: Color @Composable get() = LocalXpressTheme.current.artFrame
    val TickerTop: Color @Composable get() = LocalXpressTheme.current.tickerTop
    val TickerBot: Color @Composable get() = LocalXpressTheme.current.tickerBot
    val White: Color @Composable get() = LocalXpressTheme.current.textPrimary
    val Silver: Color @Composable get() = LocalXpressTheme.current.textSecondary
}

private enum class XpressSubView {
    HOME,
    ALL_SONGS,
    PLAYLISTS,
    ARTISTS,
    ALBUMS
}

private fun nokiaStyle(
    sizeSp: Float,
    weight: FontWeight = FontWeight.Normal,
    color: Color
): TextStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontWeight = weight,
    fontSize = sizeSp.sp,
    lineHeight = (sizeSp * 1.18f).sp,
    letterSpacing = 0.35.sp,
    color = color
)

@Composable
fun NokiaXpressMusicSkinScreen(
    state: CorvixUiState,
    viewModel: CorvixViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalCorvixPalette.current
    val xpressColors = when {
        !palette.isDark -> LightXpressColors
        palette.isAmoled -> AmoledXpressColors
        else -> DarkXpressColors
    }
    val isNowPlaying = state.currentScreen == AppScreen.NOW_PLAYING
    var subView by remember { mutableStateOf(XpressSubView.HOME) }
    var focusedIndex by remember { mutableIntStateOf(0) }
    var selectedArtist by remember { mutableStateOf<String?>(null) }
    var selectedAlbum by remember { mutableStateOf<String?>(null) }

    val elapsedSec by viewModel.elapsedSecFlow.collectAsState()

    BackHandler(
        enabled = !isNowPlaying && (selectedArtist != null || selectedAlbum != null || subView != XpressSubView.HOME)
    ) {
        when {
            selectedArtist != null -> selectedArtist = null
            selectedAlbum != null -> selectedAlbum = null
            subView != XpressSubView.HOME -> subView = XpressSubView.HOME
        }
    }

    CompositionLocalProvider(LocalXpressTheme provides xpressColors) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(XpressPalette.Charcoal)
        ) {
            if (isNowPlaying) {
                XpressNowPlayingScreen(
                    state = state,
                    elapsedSec = elapsedSec,
                    onOptions = { viewModel.openSheet(SheetType.NP_MENU) },
                    onPrev = { viewModel.prevTrack() },
                    onTogglePlay = { viewModel.togglePlay() },
                    onNext = { viewModel.nextTrack() },
                    onCycleRepeat = { viewModel.cycleRepeat() },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onSeek = { sec -> viewModel.seekTo(sec) },
                    onBackToHome = { viewModel.navigate(AppScreen.LIBRARY) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                XpressHomeMenuAndBrowseScreen(
                    state = state,
                    subView = subView,
                    focusedIndex = focusedIndex,
                    selectedArtist = selectedArtist,
                    selectedAlbum = selectedAlbum,
                    onChangeSubView = { target ->
                        subView = target
                        selectedArtist = null
                        selectedAlbum = null
                    },
                    onFocusIndex = { focusedIndex = it },
                    onSelectArtist = { selectedArtist = it },
                    onSelectAlbum = { selectedAlbum = it },
                    onOpenNowPlaying = { viewModel.navigate(AppScreen.NOW_PLAYING) },
                    onOpenSettings = { viewModel.navigate(AppScreen.SETTINGS) },
                    onOpenSort = { viewModel.openSheet(SheetType.SORT_ORDER) },
                    onPlayTrack = { trackId, queueIds ->
                        viewModel.playTrackById(trackId, queueTrackIds = queueIds)
                        viewModel.navigate(AppScreen.NOW_PLAYING)
                    },
                    onLoadPlaylist = { key ->
                        viewModel.switchQueue(key)
                        viewModel.navigate(AppScreen.NOW_PLAYING)
                    },
                    onExit = {
                        when {
                            selectedArtist != null -> selectedArtist = null
                            selectedAlbum != null -> selectedAlbum = null
                            subView != XpressSubView.HOME -> subView = XpressSubView.HOME
                            else -> (context as? Activity)?.moveTaskToBack(true)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun XpressHomeMenuAndBrowseScreen(
    state: CorvixUiState,
    subView: XpressSubView,
    focusedIndex: Int,
    selectedArtist: String?,
    selectedAlbum: String?,
    onChangeSubView: (XpressSubView) -> Unit,
    onFocusIndex: (Int) -> Unit,
    onSelectArtist: (String?) -> Unit,
    onSelectAlbum: (String?) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSort: () -> Unit,
    onPlayTrack: (Long, List<Long>) -> Unit,
    onLoadPlaylist: (String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val totalTracks = state.tracks.size
    val artistGroups = remember(state.tracks) { state.tracks.groupBy { it.artist }.toList().sortedBy { it.first } }
    val albumGroups = remember(state.tracks) { state.tracks.groupBy { it.album }.toList().sortedBy { it.first } }

    fun openSubViewForIndex(idx: Int) {
        onFocusIndex(idx)
        when (idx) {
            0 -> onChangeSubView(XpressSubView.ALL_SONGS)
            1 -> onChangeSubView(XpressSubView.PLAYLISTS)
            2 -> onChangeSubView(XpressSubView.ARTISTS)
            3 -> onChangeSubView(XpressSubView.ALBUMS)
            else -> onOpenSettings()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // App Header
        XpressBrushedTopHeader(
            title = when (subView) {
                XpressSubView.HOME -> "Music player"
                XpressSubView.ALL_SONGS -> "All songs"
                XpressSubView.PLAYLISTS -> "Playlists"
                XpressSubView.ARTISTS -> selectedArtist ?: "Artists"
                XpressSubView.ALBUMS -> selectedAlbum ?: "Albums"
            },
            rightLabel = "$totalTracks tracks",
            showBack = subView != XpressSubView.HOME,
            onBackClick = onExit,
            showSortAction = subView == XpressSubView.ALL_SONGS || selectedArtist != null || selectedAlbum != null,
            sortLabel = state.librarySortOrder.label,
            onSortClick = onOpenSort,
            showSettingsAction = subView == XpressSubView.HOME,
            onSettingsClick = onOpenSettings
        )

        // Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (subView) {
                XpressSubView.HOME -> {
                    val qCount = state.queues.size
                    val aCount = artistGroups.size
                    val alCount = albumGroups.size
                    val categories = listOf(
                        "All songs" to "$totalTracks ${if (totalTracks == 1) "track" else "tracks"}",
                        "Playlists" to "$qCount ${if (qCount == 1) "playlist" else "playlists"}",
                        "Artists" to "$aCount ${if (aCount == 1) "artist" else "artists"}",
                        "Albums" to "$alCount ${if (alCount == 1) "album" else "albums"}",
                        "Settings" to "Skins, themes, EQ & scan"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEachIndexed { idx, (label, sub) ->
                            val focused = idx == focusedIndex
                            XpressCategoryRow(
                                index = idx,
                                label = label,
                                subtitle = sub,
                                focused = focused,
                                onClick = { openSubViewForIndex(idx) }
                            )
                        }
                    }
                }

                XpressSubView.ALL_SONGS -> {
                    XpressTrackList(
                        tracks = state.tracks,
                        activeTrackId = track.id,
                        onPlayTrack = onPlayTrack
                    )
                }

                XpressSubView.PLAYLISTS -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                        itemsIndexed(state.queues) { _, q ->
                            XpressDetailRow(
                                title = q.label,
                                subtitle = "${q.trackIds.size} tracks",
                                active = q.key == state.activeQueueKey,
                                onClick = { onLoadPlaylist(q.key) }
                            )
                        }
                    }
                }

                XpressSubView.ARTISTS -> {
                    if (selectedArtist == null) {
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                            itemsIndexed(artistGroups) { idx, (name, items) ->
                                XpressDetailRow(
                                    title = name,
                                    subtitle = "${items.size} tracks",
                                    active = idx == 0,
                                    onClick = { onSelectArtist(name) }
                                )
                            }
                        }
                    } else {
                        val artistTracks = artistGroups.firstOrNull { it.first == selectedArtist }?.second.orEmpty()
                        XpressTrackList(
                            tracks = artistTracks,
                            activeTrackId = track.id,
                            onPlayTrack = onPlayTrack
                        )
                    }
                }

                XpressSubView.ALBUMS -> {
                    if (selectedAlbum == null) {
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                            itemsIndexed(albumGroups) { idx, (name, items) ->
                                XpressDetailRow(
                                    title = name,
                                    subtitle = "${items.firstOrNull()?.artist.orEmpty()} • ${items.size} tracks",
                                    active = idx == 0,
                                    onClick = { onSelectAlbum(name) }
                                )
                            }
                        }
                    } else {
                        val albumTracks = albumGroups.firstOrNull { it.first == selectedAlbum }?.second.orEmpty()
                        XpressTrackList(
                            tracks = albumTracks,
                            activeTrackId = track.id,
                            onPlayTrack = onPlayTrack
                        )
                    }
                }
            }
        }

        // Active Now Playing Ticker Bar directly above softkey bar
        XpressNowPlayingTickerBar(
            track = track,
            onClick = onOpenNowPlaying
        )

        // Home Softkey Bar: Options (Settings/Skins) | Select | Exit/Back
        XpressSoftkeyBar(
            leftLabel = "Options",
            onLeftClick = onOpenSettings,
            centerContent = {
                Text(
                    text = if (subView == XpressSubView.HOME) "Select" else "Now Playing",
                    style = nokiaStyle(14.5f, FontWeight.SemiBold, XpressPalette.White)
                )
            },
            onCenterClick = {
                if (subView == XpressSubView.HOME) {
                    openSubViewForIndex(focusedIndex)
                } else {
                    onOpenNowPlaying()
                }
            },
            rightLabel = if (subView == XpressSubView.HOME) "Exit" else "Back",
            onRightClick = onExit
        )
    }
}

@Composable
private fun XpressNowPlayingScreen(
    state: CorvixUiState,
    elapsedSec: Int,
    onOptions: () -> Unit,
    onPrev: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSeek: (Int) -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val orderedTracks = state.orderedPlayTracks
    val totalTracks = orderedTracks.size.coerceAtLeast(1)
    val trackIdx = orderedTracks.indexOfFirst { it.id == track.id }.let { if (it >= 0) it else 0 }
    val displayNum = (trackIdx + 1).toString().padStart(2, '0')
    val duration = track.durationSec.coerceAtLeast(1)
    val progressFrac = (elapsedSec.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val theme = LocalXpressTheme.current

    val nextTrack = remember(state.tracks, orderedTracks, trackIdx, state.isShuffle, state.shuffledUpcomingIds, state.nextUpTrackIds) {
        val byId = state.tracks.associateBy { it.id }
        val nextUpId = state.nextUpTrackIds.firstOrNull()
        val nextFromQueue = nextUpId?.let { byId[it] }
        nextFromQueue ?: if (state.isShuffle && orderedTracks.size > 1) {
            state.shuffledUpcomingIds.firstNotNullOfOrNull { id -> if (id != track.id) byId[id] else null }
                ?: orderedTracks.getOrNull((trackIdx + 1) % orderedTracks.size)
        } else if (orderedTracks.isNotEmpty()) {
            orderedTracks.getOrNull((trackIdx + 1) % orderedTracks.size)
        } else {
            null
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // App Header with track index 03 / 338
        XpressBrushedTopHeader(
            title = "Music player",
            rightLabel = "$displayNum / $totalTracks",
            showBack = false,
            onBackClick = onBackToHome
        )

        // Centered Artwork, Metadata, Progress Bar & Controls
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Album Artwork Frame (3dp #3A181A beveled frame with soft shadow)
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val artSide = (maxWidth * 0.90f).coerceIn(240.dp, 340.dp)
                Box(
                    modifier = Modifier
                        .size(artSide)
                        .shadow(16.dp, RoundedCornerShape(4.dp))
                        .background(XpressPalette.ArtFrame, RoundedCornerShape(4.dp))
                        .border(1.5.dp, theme.artFrameBorder, RoundedCornerShape(4.dp))
                        .padding(4.dp)
                        .clickable { onTogglePlay() }
                ) {
                    ArtworkBox(
                        artStyle = track.artStyle,
                        track = track,
                        highRes = true,
                        cornerRadius = 2.dp,
                        showPlayIcon = false,
                        showBorder = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Track Metadata Block
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = track.title.ifBlank { "No Track Loaded" },
                    style = nokiaStyle(22f, FontWeight.Bold, XpressPalette.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = track.artist.ifBlank { "Corvix Offline Audio" },
                    style = nokiaStyle(16.5f, FontWeight.SemiBold, XpressPalette.CrimsonGlow),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (track.album.isNotBlank()) {
                    Text(
                        text = track.album,
                        style = nokiaStyle(14f, FontWeight.Normal, XpressPalette.Silver),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Glowing Crimson Progress Seek Bar + Time Labels + Metallic Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                XpressCrimsonSeekBar(
                    fraction = progressFrac,
                    durationSec = duration,
                    onSeek = onSeek
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatSeconds(elapsedSec),
                        style = nokiaStyle(14f, FontWeight.Normal, XpressPalette.White)
                    )
                    Text(
                        text = formatSeconds(duration),
                        style = nokiaStyle(14f, FontWeight.Normal, XpressPalette.White)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        XpressMetallicTransportButton(type = 0, onClick = onPrev)
                        XpressMetallicTransportButton(type = if (state.isPlaying) 2 else 1, onClick = onTogglePlay)
                        XpressMetallicTransportButton(type = 3, onClick = onNext)
                    }
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onCycleRepeat() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = "Repeat mode",
                                tint = if (state.repeatMode != RepeatMode.OFF) XpressPalette.CrimsonGlow else XpressPalette.Silver,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onToggleShuffle() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle mode",
                                tint = if (state.isShuffle) XpressPalette.CrimsonGlow else XpressPalette.Silver,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }

        // Up Next Queue Strip directly above softkey bar
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(XpressPalette.CrimsonTop.copy(alpha = 0.7f))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(theme.queueStripTop, theme.queueStripBot))
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = theme.queueStripContent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${track.title} — ${track.artist}",
                    style = nokiaStyle(12.5f, FontWeight.SemiBold, theme.queueStripContent),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (nextTrack != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(theme.nextStripBg)
                        .clickable { onNext() }
                        .padding(horizontal = 24.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Next: ${nextTrack.title} — ${nextTrack.artist}",
                        style = nokiaStyle(11.5f, FontWeight.Normal, XpressPalette.Silver),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Now Playing Softkey Bar: Options | Pause/Play | Back
        XpressSoftkeyBar(
            leftLabel = "Options",
            onLeftClick = onOptions,
            centerContent = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = XpressPalette.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (state.isPlaying) "Pause" else "Play",
                        style = nokiaStyle(14.5f, FontWeight.SemiBold, XpressPalette.White)
                    )
                }
            },
            onCenterClick = onTogglePlay,
            rightLabel = "Back",
            onRightClick = onBackToHome
        )
    }
}

@Composable
private fun XpressBrushedTopHeader(
    title: String,
    rightLabel: String,
    showBack: Boolean,
    onBackClick: () -> Unit,
    showSortAction: Boolean = false,
    sortLabel: String = "",
    onSortClick: (() -> Unit)? = null,
    showSettingsAction: Boolean = false,
    onSettingsClick: (() -> Unit)? = null
) {
    val theme = LocalXpressTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(XpressPalette.BarTop, XpressPalette.BarBottom)))
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(XpressPalette.BarBevel))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (showBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = XpressPalette.CrimsonGlow,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { onBackClick() }
                    )
                } else {
                    NokiaDualNoteHeaderIcon(modifier = Modifier.size(34.dp))
                }
                Text(
                    text = title,
                    style = nokiaStyle(20.5f, FontWeight.SemiBold, XpressPalette.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showSortAction && onSortClick != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (theme.isDark) Color(0xFF2B2B2B) else Color(0xFFF8FAFC)
                        )
                        .border(
                            0.9.dp,
                            XpressPalette.CrimsonGlow.copy(alpha = 0.72f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSortClick() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SwapVert,
                        contentDescription = "Sort music",
                        tint = XpressPalette.CrimsonGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = sortLabel.ifBlank { "Sort" },
                        style = nokiaStyle(12f, FontWeight.SemiBold, XpressPalette.White),
                        maxLines = 1
                    )
                }
            } else if (showSettingsAction && onSettingsClick != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (theme.isDark) Color(0xFF2B2B2B) else Color(0xFFF8FAFC)
                        )
                        .border(
                            0.9.dp,
                            XpressPalette.CrimsonGlow.copy(alpha = 0.72f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { onSettingsClick() }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = XpressPalette.CrimsonGlow,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Settings",
                        style = nokiaStyle(12f, FontWeight.SemiBold, XpressPalette.White),
                        maxLines = 1
                    )
                }
            } else {
                Text(
                    text = rightLabel,
                    style = nokiaStyle(13.5f, FontWeight.Normal, XpressPalette.Silver)
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(XpressPalette.SoftkeyDivider))
        Box(modifier = Modifier.fillMaxWidth().height(0.6.dp).background(XpressPalette.Hairline))
    }
}

@Composable
private fun XpressCategoryRow(
    index: Int,
    label: String,
    subtitle: String,
    focused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalXpressTheme.current
    val shape = RoundedCornerShape(10.dp)
    val rowMod = if (focused) {
        modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(XpressPalette.CrimsonTop, XpressPalette.CrimsonBottom)),
                shape
            )
            .border(1.2.dp, XpressPalette.CrimsonBorder, shape)
            .clickable(onClick = onClick)
    } else {
        modifier
            .fillMaxWidth()
            .height(68.dp)
            .clip(shape)
            .background(
                if (theme.isDark) Color(0xFF19191B) else Color.White,
                shape
            )
            .border(1.2.dp, XpressPalette.Hairline, shape)
            .clickable(onClick = onClick)
    }

    Box(modifier = rowMod, contentAlignment = Alignment.CenterStart) {
        if (focused) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(22.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.Transparent))
                    )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                when (index) {
                    0 -> NokiaDualNoteSilverIcon(modifier = Modifier.size(40.dp))
                    1 -> NokiaPlaylistPageIcon(modifier = Modifier.size(40.dp))
                    2 -> NokiaArtistBustNoteIcon(modifier = Modifier.size(40.dp))
                    3 -> NokiaAlbumRedSpineIcon(modifier = Modifier.size(40.dp))
                    else -> NokiaSettingsGearIcon(modifier = Modifier.size(40.dp))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = label,
                        style = nokiaStyle(
                            17f,
                            if (focused) FontWeight.Bold else FontWeight.SemiBold,
                            if (focused) Color.White else XpressPalette.White
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = nokiaStyle(12.5f, FontWeight.Normal, if (focused) Color(0xFFFFD6D9) else XpressPalette.Silver),
                        maxLines = 1
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (focused) Color.White else XpressPalette.Silver,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun XpressTrackList(
    tracks: List<Track>,
    activeTrackId: Long,
    onPlayTrack: (Long, List<Long>) -> Unit
) {
    val queueIds = remember(tracks) { tracks.map { it.id } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        itemsIndexed(tracks, key = { _, t -> t.id }) { idx, item ->
            val active = item.id == activeTrackId
            XpressDetailRow(
                title = "${idx + 1}. ${item.title}",
                subtitle = "${item.artist} • ${item.shortFormat}",
                active = active,
                onClick = { onPlayTrack(item.id, queueIds) }
            )
        }
    }
}

@Composable
private fun XpressDetailRow(
    title: String,
    subtitle: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(shape)
                .then(
                    if (active) {
                        Modifier
                            .background(Brush.verticalGradient(listOf(XpressPalette.CrimsonTop, XpressPalette.CrimsonBottom)), shape)
                            .border(0.8.dp, XpressPalette.CrimsonBorder, shape)
                    } else {
                        Modifier.border(0.8.dp, Color.Transparent, shape)
                    }
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    style = nokiaStyle(
                        16f,
                        if (active) FontWeight.Bold else FontWeight.SemiBold,
                        if (active) Color.White else XpressPalette.White
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = nokiaStyle(12.5f, FontWeight.Normal, if (active) Color(0xFFFFD6D9) else XpressPalette.Silver),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (active) Color.White else XpressPalette.Silver,
                modifier = Modifier.size(20.dp)
            )
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(XpressPalette.Hairline))
    }
}

@Composable
private fun XpressNowPlayingTickerBar(
    track: Track,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(XpressPalette.CrimsonTop.copy(alpha = 0.72f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(XpressPalette.TickerTop, XpressPalette.TickerBot)))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = XpressPalette.CrimsonGlow,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Now Playing:",
                style = nokiaStyle(14f, FontWeight.SemiBold, XpressPalette.CrimsonGlow)
            )
            Text(
                text = if (track.id != 0L) "${track.title} — ${track.artist}" else "Select a track",
                style = nokiaStyle(14f, FontWeight.Normal, XpressPalette.White),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun XpressSoftkeyBar(
    leftLabel: String,
    onLeftClick: () -> Unit,
    centerContent: @Composable () -> Unit,
    onCenterClick: () -> Unit,
    rightLabel: String,
    onRightClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(XpressPalette.BarTop, XpressPalette.BarBottom)))
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(XpressPalette.BarBevel))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLeftClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = leftLabel,
                    style = nokiaStyle(14.5f, FontWeight.SemiBold, XpressPalette.White)
                )
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(XpressPalette.SoftkeyDivider))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCenterClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                centerContent()
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(XpressPalette.SoftkeyDivider))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onRightClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rightLabel,
                    style = nokiaStyle(14.5f, FontWeight.SemiBold, XpressPalette.White)
                )
            }
        }
    }
}

@Composable
private fun XpressCrimsonSeekBar(
    fraction: Float,
    durationSec: Int,
    onSeek: (Int) -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val theme = LocalXpressTheme.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp)
            .onSizeChanged { widthPx = it.width.toFloat().coerceAtLeast(1f) }
            .pointerInput(durationSec) {
                detectTapGestures { offset ->
                    val frac = (offset.x / widthPx).coerceIn(0f, 1f)
                    onSeek((frac * durationSec).roundToInt())
                }
            }
            .pointerInput(durationSec) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / widthPx).coerceIn(0f, 1f)
                    onSeek((frac * durationSec).roundToInt())
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(9.dp)) {
            val radius = CornerRadius(size.height / 2f, size.height / 2f)
            drawRoundRect(
                color = theme.hairline,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = radius
            )
            drawRoundRect(
                color = theme.seekTrackBorder,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = radius,
                style = Stroke(1.dp.toPx())
            )
            val fillW = (size.width * fraction).coerceIn(size.height, size.width)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFF4D58), theme.crimsonGlow, Color(0xFFA8141E))),
                topLeft = Offset.Zero,
                size = Size(fillW, size.height),
                cornerRadius = radius
            )
        }
    }
}

@Composable
private fun XpressMetallicTransportButton(type: Int, onClick: () -> Unit) {
    val theme = LocalXpressTheme.current
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(7.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val metallic = Brush.verticalGradient(listOf(theme.iconMetallicTop, theme.iconMetallicBot))
            val w = size.width
            val h = size.height
            when (type) {
                0 -> {
                    drawRect(metallic, Offset(w * 0.08f, h * 0.18f), Size(w * 0.14f, h * 0.64f))
                    val t1 = Path().apply {
                        moveTo(w * 0.56f, h * 0.18f)
                        lineTo(w * 0.24f, h * 0.50f)
                        lineTo(w * 0.56f, h * 0.82f)
                        close()
                    }
                    val t2 = Path().apply {
                        moveTo(w * 0.92f, h * 0.18f)
                        lineTo(w * 0.58f, h * 0.50f)
                        lineTo(w * 0.92f, h * 0.82f)
                        close()
                    }
                    drawPath(t1, metallic)
                    drawPath(t2, metallic)
                }
                1 -> {
                    val p = Path().apply {
                        moveTo(w * 0.24f, h * 0.14f)
                        lineTo(w * 0.84f, h * 0.50f)
                        lineTo(w * 0.24f, h * 0.86f)
                        close()
                    }
                    drawPath(p, metallic)
                }
                2 -> {
                    val p = Path().apply {
                        moveTo(w * 0.12f, h * 0.20f)
                        lineTo(w * 0.46f, h * 0.50f)
                        lineTo(w * 0.12f, h * 0.80f)
                        close()
                    }
                    drawPath(p, metallic)
                    drawRect(metallic, Offset(w * 0.56f, h * 0.20f), Size(w * 0.14f, h * 0.60f))
                    drawRect(metallic, Offset(w * 0.78f, h * 0.20f), Size(w * 0.14f, h * 0.60f))
                }
                else -> {
                    val t1 = Path().apply {
                        moveTo(w * 0.08f, h * 0.18f)
                        lineTo(w * 0.42f, h * 0.50f)
                        lineTo(w * 0.08f, h * 0.82f)
                        close()
                    }
                    val t2 = Path().apply {
                        moveTo(w * 0.44f, h * 0.18f)
                        lineTo(w * 0.76f, h * 0.50f)
                        lineTo(w * 0.44f, h * 0.82f)
                        close()
                    }
                    drawPath(t1, metallic)
                    drawPath(t2, metallic)
                    drawRect(metallic, Offset(w * 0.78f, h * 0.18f), Size(w * 0.14f, h * 0.64f))
                }
            }
        }
    }
}

@Composable
private fun NokiaDualNoteHeaderIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_nokia_xpress_header),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun NokiaDualNoteSilverIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_nokia_all_songs),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun NokiaPlaylistPageIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_nokia_playlists),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun NokiaArtistBustNoteIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_nokia_artists),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun NokiaAlbumRedSpineIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_nokia_albums),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun NokiaSettingsGearIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_nokia_settings),
        contentDescription = null,
        modifier = modifier
    )
}
