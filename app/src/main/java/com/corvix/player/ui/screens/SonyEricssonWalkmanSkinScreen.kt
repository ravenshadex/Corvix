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
import androidx.compose.ui.res.painterResource
import com.corvix.player.R
import com.corvix.player.model.RepeatMode
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.corvix.player.model.AppScreen
import com.corvix.player.model.SheetType
import com.corvix.player.model.Track
import com.corvix.player.model.formatSeconds
import com.corvix.player.ui.components.ArtworkBox
import com.corvix.player.ui.theme.LocalCorvixPalette
import com.corvix.player.viewmodel.CorvixUiState
import com.corvix.player.viewmodel.CorvixViewModel
import kotlin.math.roundToInt

@Immutable
private data class WalkmanThemeColors(
    val isDark: Boolean,
    val bgCharcoal: Color,
    val headerTop: Color,
    val headerBottom: Color,
    val dividerHighlight: Color,
    val dividerDark: Color,
    val rowHairline: Color,
    val orangeStart: Color,
    val orangeMid: Color,
    val orangeEnd: Color,
    val orangeHighlight: Color,
    val textPrimary: Color,
    val mutedSilver: Color,
    val dimSilver: Color,
    val ledDim: Color,
    val seekTrackTop: Color,
    val seekTrackBot: Color,
    val seekTrackBorder: Color,
    val transportTop: Color,
    val transportBot: Color
)

private val DarkWalkmanColors = WalkmanThemeColors(
    isDark = true,
    bgCharcoal = Color(0xFF0E0E0E),
    headerTop = Color(0xFF282828),
    headerBottom = Color(0xFF171717),
    dividerHighlight = Color(0xFF3A3A3A),
    dividerDark = Color(0xFF050505),
    rowHairline = Color(0xFF1D1D1D),
    orangeStart = Color(0xFFFF7A1A),
    orangeMid = Color(0xFFFF6600),
    orangeEnd = Color(0xFFE65100),
    orangeHighlight = Color(0xFFFFB074),
    textPrimary = Color(0xFFFFFFFF),
    mutedSilver = Color(0xFFA0A0A0),
    dimSilver = Color(0xFF6B6B6B),
    ledDim = Color(0xFF2B180B),
    seekTrackTop = Color(0xFF1A1A1A),
    seekTrackBot = Color(0xFF333333),
    seekTrackBorder = Color(0xFF555555),
    transportTop = Color(0xFFF3F4F6),
    transportBot = Color(0xFF9CA3AF)
)

private val AmoledWalkmanColors = DarkWalkmanColors.copy(
    bgCharcoal = Color(0xFF000000),
    rowHairline = Color(0xFF151515)
)

private val LightWalkmanColors = WalkmanThemeColors(
    isDark = false,
    bgCharcoal = Color(0xFFF2F4F8),
    headerTop = Color(0xFFFFFFFF),
    headerBottom = Color(0xFFDCE3EE),
    dividerHighlight = Color(0xFFFFFFFF),
    dividerDark = Color(0xFFB8C2D1),
    rowHairline = Color(0xFFD8DEE9),
    orangeStart = Color(0xFFFF7A1A),
    orangeMid = Color(0xFFFF6600),
    orangeEnd = Color(0xFFE05200),
    orangeHighlight = Color(0xFFFFB074),
    textPrimary = Color(0xFF111827),
    mutedSilver = Color(0xFF4B5563),
    dimSilver = Color(0xFF6B7280),
    ledDim = Color(0xFFE2E6EE),
    seekTrackTop = Color(0xFFD1D5DB),
    seekTrackBot = Color(0xFFE5E7EB),
    seekTrackBorder = Color(0xFF94A3B8),
    transportTop = Color(0xFF374151),
    transportBot = Color(0xFF111827)
)

private val LocalWalkmanTheme = staticCompositionLocalOf { DarkWalkmanColors }

private object WalkmanPalette {
    val BgCharcoal: Color @Composable get() = LocalWalkmanTheme.current.bgCharcoal
    val HeaderTop: Color @Composable get() = LocalWalkmanTheme.current.headerTop
    val HeaderBottom: Color @Composable get() = LocalWalkmanTheme.current.headerBottom
    val DividerHighlight: Color @Composable get() = LocalWalkmanTheme.current.dividerHighlight
    val DividerDark: Color @Composable get() = LocalWalkmanTheme.current.dividerDark
    val RowHairline: Color @Composable get() = LocalWalkmanTheme.current.rowHairline
    val OrangeStart: Color @Composable get() = LocalWalkmanTheme.current.orangeStart
    val OrangeMid: Color @Composable get() = LocalWalkmanTheme.current.orangeMid
    val OrangeEnd: Color @Composable get() = LocalWalkmanTheme.current.orangeEnd
    val OrangeHighlight: Color @Composable get() = LocalWalkmanTheme.current.orangeHighlight
    val White: Color @Composable get() = LocalWalkmanTheme.current.textPrimary
    val MutedSilver: Color @Composable get() = LocalWalkmanTheme.current.mutedSilver
    val DimSilver: Color @Composable get() = LocalWalkmanTheme.current.dimSilver
    val LedDim: Color @Composable get() = LocalWalkmanTheme.current.ledDim
}

private enum class WalkmanSubView {
    HOME,
    ARTISTS,
    ALBUMS,
    TRACKS,
    PLAYLISTS
}

@Composable
fun SonyEricssonWalkmanSkinScreen(
    state: CorvixUiState,
    viewModel: CorvixViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalCorvixPalette.current
    val walkmanColors = when {
        !palette.isDark -> LightWalkmanColors
        palette.isAmoled -> AmoledWalkmanColors
        else -> DarkWalkmanColors
    }
    val isNowPlaying = state.currentScreen == AppScreen.NOW_PLAYING
    var subView by remember { mutableStateOf(WalkmanSubView.HOME) }
    var focusedMenuIndex by remember { mutableIntStateOf(0) }
    var selectedArtist by remember { mutableStateOf<String?>(null) }
    var selectedAlbum by remember { mutableStateOf<String?>(null) }

    val elapsedSec by viewModel.elapsedSecFlow.collectAsState()
    val visualizerLevels by viewModel.visualizerLevelsFlow.collectAsState()

    BackHandler(enabled = !isNowPlaying && (selectedArtist != null || selectedAlbum != null || subView != WalkmanSubView.HOME)) {
        when {
            selectedArtist != null -> selectedArtist = null
            selectedAlbum != null -> selectedAlbum = null
            subView != WalkmanSubView.HOME -> subView = WalkmanSubView.HOME
        }
    }

    CompositionLocalProvider(LocalWalkmanTheme provides walkmanColors) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(WalkmanPalette.BgCharcoal)
        ) {
            if (isNowPlaying) {
                WalkmanNowPlayingScreen(
                    state = state,
                    elapsedSec = elapsedSec,
                    visualizerLevels = visualizerLevels,
                    onBackToHome = { viewModel.navigate(AppScreen.LIBRARY) },
                    onOptions = { viewModel.openSheet(SheetType.NP_MENU) },
                    onPrev = { viewModel.prevTrack() },
                    onTogglePlay = { viewModel.togglePlay() },
                    onNext = { viewModel.nextTrack() },
                    onToggleShuffle = { viewModel.toggleShuffle() },
                    onCycleRepeat = { viewModel.cycleRepeat() },
                    onSeek = { sec -> viewModel.seekTo(sec) },
                    modifier = Modifier.weight(1f)
                )
            } else {
                WalkmanHomeAndBrowseScreen(
                    state = state,
                    subView = subView,
                    focusedMenuIndex = focusedMenuIndex,
                    selectedArtist = selectedArtist,
                    selectedAlbum = selectedAlbum,
                    onChangeSubView = { target ->
                        subView = target
                        selectedArtist = null
                        selectedAlbum = null
                    },
                    onFocusMenu = { focusedMenuIndex = it },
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
                            subView != WalkmanSubView.HOME -> subView = WalkmanSubView.HOME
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
private fun WalkmanHomeAndBrowseScreen(
    state: CorvixUiState,
    subView: WalkmanSubView,
    focusedMenuIndex: Int,
    selectedArtist: String?,
    selectedAlbum: String?,
    onChangeSubView: (WalkmanSubView) -> Unit,
    onFocusMenu: (Int) -> Unit,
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
    val memoryUsedLabel = remember(state.storageSummaryLabel, totalTracks) {
        if (state.storageSummaryLabel.isNotBlank() && state.storageSummaryLabel != "0 MB") {
            "Memory Stick: ${state.storageSummaryLabel}"
        } else {
            "Memory Stick: ${(totalTracks * 3.6f).roundToInt()} MB"
        }
    }

    fun activateFocusedMenuItem(idx: Int) {
        onFocusMenu(idx)
        when (idx) {
            0 -> onOpenNowPlaying()
            1 -> onChangeSubView(WalkmanSubView.ARTISTS)
            2 -> onChangeSubView(WalkmanSubView.ALBUMS)
            3 -> onChangeSubView(WalkmanSubView.TRACKS)
            4 -> onChangeSubView(WalkmanSubView.PLAYLISTS)
            5 -> onOpenSettings()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Dark brushed-metal top bar
        val theme = LocalWalkmanTheme.current
        WalkmanBrushedTopHeader(
            title = when (subView) {
                WalkmanSubView.HOME -> "Walkman"
                WalkmanSubView.ARTISTS -> selectedArtist ?: "Artists"
                WalkmanSubView.ALBUMS -> selectedAlbum ?: "Albums"
                WalkmanSubView.TRACKS -> "Tracks"
                WalkmanSubView.PLAYLISTS -> "Playlists"
            },
            subtitle = if (subView == WalkmanSubView.HOME) "Music player" else "$totalTracks tracks",
            showBackArrow = subView != WalkmanSubView.HOME,
            onBackClick = onExit,
            trailingContent = {
                if (subView == WalkmanSubView.TRACKS || selectedArtist != null || selectedAlbum != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (theme.isDark) Color(0xFF262626) else Color(0xFFF8FAFC))
                            .border(0.9.dp, WalkmanPalette.OrangeMid.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                            .clickable { onOpenSort() }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Sort music",
                            tint = WalkmanPalette.OrangeMid,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = state.librarySortOrder.label,
                            color = WalkmanPalette.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                } else if (subView == WalkmanSubView.HOME) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (theme.isDark) Color(0xFF262626) else Color(0xFFF8FAFC))
                            .border(0.9.dp, WalkmanPalette.OrangeMid.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                            .clickable { onOpenSettings() }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = WalkmanPalette.OrangeMid,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Settings",
                            color = WalkmanPalette.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = "${state.tracks.indexOfFirst { it.id == track.id }.let { if (it >= 0) it + 1 else 1 }.toString().padStart(2, '0')} / $totalTracks",
                        color = WalkmanPalette.MutedSilver,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )

        // Centered orange W. divider accent
        WalkmanDividerAccent(modifier = Modifier.padding(top = 6.dp, bottom = 4.dp))

        // Main menu or sub-list body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (subView) {
                WalkmanSubView.HOME -> {
                    val nowSub = if (track.id != 0L) "${track.title} • ${track.artist}" else "Tap to open player"
                    val menuItems = listOf(
                        "1. Now Playing" to nowSub,
                        "2. Artists" to null,
                        "3. Albums" to null,
                        "4. Tracks" to null,
                        "5. Playlists" to null,
                        "6. Settings" to null
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        menuItems.forEachIndexed { idx, (label, sub) ->
                            val focused = idx == focusedMenuIndex
                            WalkmanMenuRow(
                                index = idx,
                                label = label,
                                subtitle = sub,
                                focused = focused,
                                onClick = { activateFocusedMenuItem(idx) }
                            )
                        }
                    }
                }

                WalkmanSubView.ARTISTS -> {
                    if (selectedArtist == null) {
                        val artists = remember(state.tracks) {
                            state.tracks.groupBy { it.artist }.toList().sortedBy { it.first }
                        }
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                            itemsIndexed(artists) { idx, (artistName, artistTracks) ->
                                WalkmanSubListRow(
                                    title = artistName,
                                    subtitle = "${artistTracks.size} track${if (artistTracks.size == 1) "" else "s"}",
                                    highlighted = idx == 0,
                                    onClick = { onSelectArtist(artistName) }
                                )
                            }
                        }
                    } else {
                        val artistTracks = remember(state.tracks, selectedArtist) {
                            state.tracks.filter { it.artist == selectedArtist }
                        }
                        WalkmanTracksList(
                            tracks = artistTracks,
                            activeTrackId = track.id,
                            onPlayTrack = onPlayTrack
                        )
                    }
                }

                WalkmanSubView.ALBUMS -> {
                    if (selectedAlbum == null) {
                        val albums = remember(state.tracks) {
                            state.tracks.groupBy { it.album }.toList().sortedBy { it.first }
                        }
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                            itemsIndexed(albums) { idx, (albumName, albumTracks) ->
                                WalkmanSubListRow(
                                    title = albumName,
                                    subtitle = "${albumTracks.firstOrNull()?.artist.orEmpty()} • ${albumTracks.size} tracks",
                                    highlighted = idx == 0,
                                    onClick = { onSelectAlbum(albumName) }
                                )
                            }
                        }
                    } else {
                        val albumTracks = remember(state.tracks, selectedAlbum) {
                            state.tracks.filter { it.album == selectedAlbum }
                        }
                        WalkmanTracksList(
                            tracks = albumTracks,
                            activeTrackId = track.id,
                            onPlayTrack = onPlayTrack
                        )
                    }
                }

                WalkmanSubView.TRACKS -> {
                    WalkmanTracksList(
                        tracks = state.tracks,
                        activeTrackId = track.id,
                        onPlayTrack = onPlayTrack
                    )
                }

                WalkmanSubView.PLAYLISTS -> {
                    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        itemsIndexed(state.queues) { _, queue ->
                            WalkmanSubListRow(
                                title = queue.label,
                                subtitle = "${queue.trackIds.size} tracks",
                                highlighted = queue.key == state.activeQueueKey,
                                onClick = { onLoadPlaylist(queue.key) }
                            )
                        }
                    }
                }
            }
        }

        // Footer metadata strip
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            WalkmanDividerAccent(modifier = Modifier.padding(bottom = 6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$totalTracks tracks total",
                    color = WalkmanPalette.MutedSilver,
                    fontSize = 13.5.sp
                )
                Text(
                    text = memoryUsedLabel,
                    color = WalkmanPalette.MutedSilver,
                    fontSize = 13.5.sp
                )
            }
        }

        // Home Softkey Bar: Select | Walkman | Exit/Back
        WalkmanSoftkeyBar(
            leftLabel = if (subView == WalkmanSubView.HOME) "Select" else "Play",
            leftIcon = {
                WalkmanSoftkeyTargetIcon(modifier = Modifier.size(18.dp))
            },
            onLeftClick = {
                if (subView == WalkmanSubView.HOME) {
                    activateFocusedMenuItem(focusedMenuIndex)
                } else if (track.id != 0L) {
                    onOpenNowPlaying()
                }
            },
            centerLabel = "Walkman",
            onCenterClick = onOpenNowPlaying,
            rightLabel = if (subView == WalkmanSubView.HOME) "Exit" else "Back",
            onRightClick = onExit
        )
    }
}

@Composable
private fun WalkmanNowPlayingScreen(
    state: CorvixUiState,
    elapsedSec: Int,
    visualizerLevels: FloatArray,
    onBackToHome: () -> Unit,
    onOptions: () -> Unit,
    onPrev: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSeek: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val orderedTracks = state.orderedPlayTracks
    val totalTracks = orderedTracks.size.coerceAtLeast(1)
    val trackIndex = orderedTracks.indexOfFirst { it.id == track.id }.let { if (it >= 0) it + 1 else 1 }
    val duration = track.durationSec.coerceAtLeast(1)
    val progressFrac = (elapsedSec.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxSize()) {
        // App Header with clean track counter (no SD card or extra status icon)
        WalkmanBrushedTopHeader(
            title = "Walkman",
            subtitle = null,
            showBackArrow = false,
            onBackClick = onBackToHome,
            trailingContent = {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = trackIndex.toString().padStart(2, '0'),
                        color = WalkmanPalette.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " / $totalTracks",
                        color = WalkmanPalette.MutedSilver,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal
                    )
                }
            }
        )

        // Centered Artwork Bezel + 5-Band Equalizer + Metadata + Segmented Seekbar + Transport
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Framed Album Artwork inside metallic brushed-silver bezel with corner rivets + #FF6600 outer glow
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val frameSize = (maxWidth * 0.90f).coerceIn(236.dp, 336.dp)
                Box(
                    modifier = Modifier
                        .size(frameSize)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFD1D5DB), Color(0xFF9CA3AF), Color(0xFFE5E7EB), Color(0xFF6B7280))
                            )
                        )
                        .border(2.5.dp, WalkmanPalette.OrangeMid, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // 4 Corner Rivets
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = 3.dp.toPx()
                        val pad = 4.dp.toPx()
                        val corners = listOf(
                            Offset(pad - 6.dp.toPx(), pad - 6.dp.toPx()),
                            Offset(size.width - pad + 6.dp.toPx(), pad - 6.dp.toPx()),
                            Offset(pad - 6.dp.toPx(), size.height - pad + 6.dp.toPx()),
                            Offset(size.width - pad + 6.dp.toPx(), size.height - pad + 6.dp.toPx())
                        )
                        corners.forEach { c ->
                            drawCircle(Color(0xFF4B5563), radius = r, center = c)
                            drawCircle(Color(0xFFF3F4F6), radius = r * 0.55f, center = Offset(c.x - 0.8f, c.y - 0.8f))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFF374151), RoundedCornerShape(4.dp))
                            .clickable { onTogglePlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        ArtworkBox(
                            artStyle = track.artStyle,
                            track = track,
                            highRes = true,
                            cornerRadius = 4.dp,
                            showPlayIcon = false,
                            showBorder = false,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .size(66.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.24f))
                                .border(1.6.dp, Color.White.copy(alpha = 0.78f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Toggle Play",
                                tint = Color.White,
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                }
            }

            // 5-Band Glowing Orange Horizontal-Bar LED Graphic Equalizer
            WalkmanFiveBandEqualizer(
                levels = visualizerLevels,
                isPlaying = state.isPlaying,
                modifier = Modifier.height(58.dp).width(172.dp)
            )

            // Centered Track Metadata
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = track.title.ifBlank { "No Track Loaded" },
                    color = WalkmanPalette.White,
                    fontSize = 22.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = track.artist.ifBlank { "Select a song from Walkman menu" },
                    color = WalkmanPalette.OrangeMid,
                    fontSize = 16.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (track.album.isNotBlank()) {
                    Text(
                        text = if (track.album == track.title) "Single" else track.album,
                        color = WalkmanPalette.MutedSilver,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Segmented Seek Bar + Time Labels + Metallic Transport Icons + Repeat & Shuffle
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WalkmanSegmentedSeekBar(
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
                        color = WalkmanPalette.MutedSilver,
                        fontSize = 14.sp
                    )
                    Text(
                        text = formatSeconds(duration),
                        color = WalkmanPalette.MutedSilver,
                        fontSize = 14.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.repeatMode != RepeatMode.OFF) WalkmanPalette.OrangeMid.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .clickable { onCycleRepeat() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = "Repeat mode",
                            tint = if (state.repeatMode != RepeatMode.OFF) WalkmanPalette.OrangeMid else WalkmanPalette.MutedSilver,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WalkmanTransportButton(type = 0, onClick = onPrev)
                        WalkmanTransportButton(type = if (state.isPlaying) 2 else 1, onClick = onTogglePlay)
                        WalkmanTransportButton(type = 3, onClick = onNext)
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.isShuffle) WalkmanPalette.OrangeMid.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .border(
                                width = if (state.isShuffle) 1.dp else 0.dp,
                                color = if (state.isShuffle) WalkmanPalette.OrangeMid else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { onToggleShuffle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Toggle Shuffle",
                            tint = if (state.isShuffle) WalkmanPalette.OrangeMid else WalkmanPalette.MutedSilver,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // Now Playing Softkey Bar: Options | Pause/Play | Back
        WalkmanSoftkeyBar(
            leftLabel = "Options",
            leftIcon = {
                WalkmanSoftkeyOptionsIcon(modifier = Modifier.size(19.dp))
            },
            onLeftClick = onOptions,
            centerLabel = if (state.isPlaying) "Pause" else "Play",
            onCenterClick = onTogglePlay,
            rightLabel = "Back",
            onRightClick = onBackToHome
        )
    }
}

@Composable
private fun WalkmanBrushedTopHeader(
    title: String,
    subtitle: String?,
    showBackArrow: Boolean,
    onBackClick: () -> Unit,
    trailingContent: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(WalkmanPalette.HeaderTop, WalkmanPalette.HeaderBottom))
            )
    ) {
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
                if (showBackArrow) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = WalkmanPalette.OrangeMid,
                        modifier = Modifier
                            .size(26.dp)
                            .clickable { onBackClick() }
                    )
                } else {
                    WalkmanWaveLogo(modifier = Modifier.size(width = 42.dp, height = 30.dp))
                }
                Column {
                    Text(
                        text = title,
                        color = WalkmanPalette.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = WalkmanPalette.MutedSilver,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            trailingContent()
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(WalkmanPalette.DividerDark))
        Box(modifier = Modifier.fillMaxWidth().height(0.7.dp).background(WalkmanPalette.DividerHighlight))
    }
}

@Composable
private fun WalkmanMenuRow(
    index: Int,
    label: String,
    subtitle: String?,
    focused: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalWalkmanTheme.current
    val shape = RoundedCornerShape(10.dp)
    val rowMod = if (focused) {
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(WalkmanPalette.OrangeStart, WalkmanPalette.OrangeMid, WalkmanPalette.OrangeEnd)
                ),
                shape
            )
            .border(1.2.dp, WalkmanPalette.OrangeHighlight, shape)
            .clickable(onClick = onClick)
    } else {
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(shape)
            .background(
                if (theme.isDark) Color(0xFF16181D) else Color.White,
                shape
            )
            .border(1.2.dp, WalkmanPalette.RowHairline, shape)
            .clickable(onClick = onClick)
    }

    Box(modifier = rowMod, contentAlignment = Alignment.CenterStart) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (index) {
                0 -> WalkmanCdNoteIcon(modifier = Modifier.size(40.dp))
                1 -> WalkmanArtistsIcon(modifier = Modifier.size(40.dp))
                2 -> WalkmanAlbumCaseIcon(modifier = Modifier.size(40.dp))
                3 -> WalkmanEighthNoteIcon(modifier = Modifier.size(40.dp))
                4 -> WalkmanPlaylistsIcon(modifier = Modifier.size(40.dp))
                else -> WalkmanSettingsGearIcon(modifier = Modifier.size(40.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    color = if (focused) Color.White else WalkmanPalette.White,
                    fontSize = 16.5.sp,
                    fontWeight = if (focused) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = if (focused) Color(0xFFFFEDE0) else WalkmanPalette.MutedSilver,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (focused) Color.White else WalkmanPalette.MutedSilver,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun WalkmanTracksList(
    tracks: List<Track>,
    activeTrackId: Long,
    onPlayTrack: (Long, List<Long>) -> Unit
) {
    val queueIds = remember(tracks) { tracks.map { it.id } }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
    ) {
        itemsIndexed(tracks, key = { _, item -> item.id }) { idx, item ->
            val isCurrent = item.id == activeTrackId
            WalkmanSubListRow(
                title = "${idx + 1}. ${item.title}",
                subtitle = "${item.artist} • ${item.shortFormat}",
                highlighted = isCurrent,
                onClick = { onPlayTrack(item.id, queueIds) }
            )
        }
    }
}

@Composable
private fun WalkmanSubListRow(
    title: String,
    subtitle: String,
    highlighted: Boolean,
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
                    if (highlighted) {
                        Modifier
                            .background(
                                Brush.verticalGradient(listOf(WalkmanPalette.OrangeStart, WalkmanPalette.OrangeEnd)),
                                shape
                            )
                            .border(0.8.dp, WalkmanPalette.OrangeHighlight, shape)
                    } else {
                        Modifier.border(0.8.dp, Color.Transparent, shape)
                    }
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = title,
                    color = if (highlighted) Color.White else WalkmanPalette.White,
                    fontSize = 16.sp,
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = if (highlighted) Color(0xFFFFE5D1) else WalkmanPalette.MutedSilver,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (highlighted) Color.White else WalkmanPalette.MutedSilver,
                modifier = Modifier.size(20.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(WalkmanPalette.RowHairline)
        )
    }
}

@Composable
private fun WalkmanDividerAccent(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(WalkmanPalette.OrangeMid.copy(alpha = 0.65f))
        )
        Box(modifier = Modifier.padding(horizontal = 8.dp)) {
            WalkmanWaveLogo(modifier = Modifier.size(width = 18.dp, height = 12.dp))
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(WalkmanPalette.OrangeMid.copy(alpha = 0.65f))
        )
    }
}

@Composable
private fun WalkmanSoftkeyBar(
    leftLabel: String,
    leftIcon: @Composable () -> Unit,
    onLeftClick: () -> Unit,
    centerLabel: String,
    onCenterClick: () -> Unit,
    rightLabel: String,
    onRightClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(WalkmanPalette.HeaderTop, WalkmanPalette.HeaderBottom))
            )
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(0.8.dp).background(WalkmanPalette.DividerHighlight))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLeftClick
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                leftIcon()
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = leftLabel,
                    color = WalkmanPalette.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(WalkmanPalette.DividerDark))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCenterClick
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                WalkmanWavePauseLogo(modifier = Modifier.size(width = 36.dp, height = 20.dp))
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = centerLabel,
                    color = WalkmanPalette.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(WalkmanPalette.DividerDark))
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
                    color = WalkmanPalette.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun WalkmanFiveBandEqualizer(
    levels: FloatArray,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val bandLevels = remember(levels, isPlaying) {
        val defaults = listOf(0.85f, 0.58f, 0.36f, 0.56f, 0.42f)
        List(5) { idx ->
            if (!isPlaying) {
                0.15f
            } else {
                val src = levels.getOrNull(idx * 3) ?: defaults[idx]
                src.coerceIn(0.22f, 1f)
            }
        }
    }

    val theme = LocalWalkmanTheme.current
    Canvas(modifier = modifier) {
        val cols = 5
        val rows = 6
        val colGap = 4.dp.toPx()
        val rowGap = 2.5.dp.toPx()
        val colW = (size.width - colGap * (cols - 1)) / cols
        val rowH = (size.height - rowGap * (rows - 1)) / rows

        for (c in 0 until cols) {
            val activeRows = (bandLevels[c] * rows).roundToInt().coerceIn(1, rows)
            val x = c * (colW + colGap)
            for (r in 0 until rows) {
                val rowFromBottom = rows - 1 - r
                val y = r * (rowH + rowGap)
                val lit = rowFromBottom < activeRows
                val color = if (lit) {
                    if (rowFromBottom == activeRows - 1) theme.orangeStart else theme.orangeMid
                } else {
                    theme.ledDim
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, y),
                    size = Size(colW, rowH),
                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                )
            }
        }
    }
}

@Composable
private fun WalkmanSegmentedSeekBar(
    fraction: Float,
    durationSec: Int,
    onSeek: (Int) -> Unit
) {
    var widthPx by remember { mutableFloatStateOf(1f) }
    val theme = LocalWalkmanTheme.current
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
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
        ) {
            val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            // Metallic outer channel
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(theme.seekTrackTop, theme.seekTrackBot)),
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
            val segments = 24
            val gap = 2.dp.toPx()
            val innerPad = 2.dp.toPx()
            val usableW = (size.width - innerPad * 2f).coerceAtLeast(1f)
            val segW = ((usableW - gap * (segments - 1)) / segments).coerceAtLeast(1f)
            val litCount = (fraction * segments).roundToInt().coerceIn(0, segments)
            for (i in 0 until litCount) {
                val x = innerPad + i * (segW + gap)
                drawRect(
                    color = theme.orangeMid,
                    topLeft = Offset(x, innerPad),
                    size = Size(segW, size.height - innerPad * 2f)
                )
            }
            // Bright vertical playhead marker
            val headX = (innerPad + fraction * usableW).coerceIn(innerPad, size.width - innerPad)
            drawRect(
                color = theme.orangeHighlight,
                topLeft = Offset(headX - 1.5.dp.toPx(), -2.dp.toPx()),
                size = Size(3.dp.toPx(), size.height + 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun WalkmanTransportButton(type: Int, onClick: () -> Unit) {
    // 0: Prev |<<, 1: Play >, 2: Pause ||, 3: Next >>|
    val theme = LocalWalkmanTheme.current
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(7.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val metallic = Brush.verticalGradient(listOf(theme.transportTop, theme.transportBot))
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
                        moveTo(w * 0.22f, h * 0.14f)
                        lineTo(w * 0.84f, h * 0.50f)
                        lineTo(w * 0.22f, h * 0.86f)
                        close()
                    }
                    drawPath(p, metallic)
                }
                2 -> {
                    val p = Path().apply {
                        moveTo(w * 0.14f, h * 0.20f)
                        lineTo(w * 0.48f, h * 0.50f)
                        lineTo(w * 0.14f, h * 0.80f)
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
private fun WalkmanWaveLogo(modifier: Modifier = Modifier) {
    val theme = LocalWalkmanTheme.current
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val wave = Path().apply {
            moveTo(w * 0.08f, h * 0.28f)
            lineTo(w * 0.24f, h * 0.78f)
            lineTo(w * 0.44f, h * 0.24f)
            lineTo(w * 0.64f, h * 0.78f)
            lineTo(w * 0.78f, h * 0.36f)
        }
        drawPath(
            path = wave,
            color = theme.orangeMid,
            style = Stroke(width = h * 0.20f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = theme.orangeMid,
            radius = h * 0.13f,
            center = Offset(w * 0.88f, h * 0.74f)
        )
    }
}

@Composable
private fun WalkmanWavePauseLogo(modifier: Modifier = Modifier) {
    val theme = LocalWalkmanTheme.current
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val wave = Path().apply {
            moveTo(w * 0.06f, h * 0.28f)
            lineTo(w * 0.20f, h * 0.78f)
            lineTo(w * 0.36f, h * 0.24f)
            lineTo(w * 0.52f, h * 0.78f)
            lineTo(w * 0.66f, h * 0.36f)
        }
        drawPath(
            path = wave,
            color = theme.orangeMid,
            style = Stroke(width = h * 0.19f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawRect(theme.orangeMid, Offset(w * 0.75f, h * 0.36f), Size(w * 0.08f, h * 0.48f))
        drawRect(theme.orangeMid, Offset(w * 0.88f, h * 0.36f), Size(w * 0.08f, h * 0.48f))
    }
}

@Composable
private fun WalkmanSoftkeyTargetIcon(modifier: Modifier = Modifier) {
    val theme = LocalWalkmanTheme.current
    Canvas(modifier = modifier) {
        val c = center
        drawCircle(theme.orangeMid, radius = size.minDimension * 0.45f, center = c, style = Stroke(1.4.dp.toPx()))
        drawCircle(theme.orangeMid, radius = size.minDimension * 0.20f, center = c)
    }
}

@Composable
private fun WalkmanSoftkeyOptionsIcon(modifier: Modifier = Modifier) {
    val theme = LocalWalkmanTheme.current
    Canvas(modifier = modifier) {
        val barH = size.height * 0.16f
        val xs = listOf(0.18f, 0.44f, 0.70f)
        xs.forEach { yFrac ->
            drawCircle(theme.orangeMid, radius = barH * 0.6f, center = Offset(size.width * 0.14f, size.height * yFrac))
            drawRect(
                color = theme.orangeMid,
                topLeft = Offset(size.width * 0.28f, size.height * yFrac - barH / 2f),
                size = Size(size.width * 0.66f, barH)
            )
        }
    }
}

@Composable
private fun WalkmanCdNoteIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_walkman_now_playing),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun WalkmanArtistsIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_walkman_artists),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun WalkmanAlbumCaseIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_walkman_albums),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun WalkmanEighthNoteIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_walkman_tracks),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun WalkmanPlaylistsIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_walkman_playlists),
        contentDescription = null,
        modifier = modifier
    )
}

@Composable
private fun WalkmanSettingsGearIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_walkman_settings),
        contentDescription = null,
        modifier = modifier
    )
}
