package com.corvix.player.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.corvix.player.viewmodel.CorvixUiState
import com.corvix.player.viewmodel.CorvixViewModel
import kotlin.math.roundToInt

private object WalkmanPalette {
    val BgCharcoal = Color(0xFF0E0E0E)
    val HeaderTop = Color(0xFF282828)
    val HeaderBottom = Color(0xFF171717)
    val DividerHighlight = Color(0xFF3A3A3A)
    val DividerDark = Color(0xFF050505)
    val RowHairline = Color(0xFF1D1D1D)
    val OrangeStart = Color(0xFFFF7A1A)
    val OrangeMid = Color(0xFFFF6600)
    val OrangeEnd = Color(0xFFE65100)
    val OrangeHighlight = Color(0xFFFFB074)
    val White = Color(0xFFFFFFFF)
    val MutedSilver = Color(0xFFA0A0A0)
    val DimSilver = Color(0xFF6B6B6B)
    val LedDim = Color(0xFF2B180B)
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
                onPlayTrack = { trackId ->
                    viewModel.playTrackById(trackId)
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
    onPlayTrack: (Long) -> Unit,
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
                if (subView != WalkmanSubView.HOME) {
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

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        itemsIndexed(menuItems) { idx, (label, sub) ->
                            val focused = idx == focusedMenuIndex
                            WalkmanMenuRow(
                                index = idx,
                                label = label,
                                subtitle = sub,
                                focused = focused,
                                onClick = { activateFocusedMenuItem(idx) }
                            )
                            if (idx < menuItems.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp)
                                        .height(1.dp)
                                        .background(WalkmanPalette.RowHairline)
                                )
                            }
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
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$totalTracks tracks total",
                    color = WalkmanPalette.MutedSilver,
                    fontSize = 11.5.sp
                )
                Text(
                    text = memoryUsedLabel,
                    color = WalkmanPalette.MutedSilver,
                    fontSize = 11.5.sp
                )
            }
        }

        // Home Softkey Bar: Select | Walkman | Exit/Back
        WalkmanSoftkeyBar(
            leftLabel = if (subView == WalkmanSubView.HOME) "Select" else "Play",
            leftIcon = {
                WalkmanSoftkeyTargetIcon(modifier = Modifier.size(15.dp))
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
    onSeek: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val totalTracks = state.tracks.size.coerceAtLeast(1)
    val trackIndex = state.tracks.indexOfFirst { it.id == track.id }.let { if (it >= 0) it + 1 else (state.currentTrackIndex + 1).coerceAtLeast(1) }
    val duration = track.durationSec.coerceAtLeast(1)
    val progressFrac = (elapsedSec.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    Column(modifier = modifier.fillMaxSize()) {
        // App Header with track counter & tiny micro-SD/play badges
        WalkmanBrushedTopHeader(
            title = "Walkman",
            subtitle = null,
            showBackArrow = false,
            onBackClick = onBackToHome,
            trailingContent = {
                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Tiny Memory Stick icon
                        WalkmanMemoryStickBadge(modifier = Modifier.size(width = 11.dp, height = 13.dp))
                        // Tiny Play / Pause status box
                        Box(
                            modifier = Modifier
                                .size(width = 14.dp, height = 11.dp)
                                .border(1.dp, WalkmanPalette.MutedSilver, RoundedCornerShape(2.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = null,
                                tint = WalkmanPalette.White,
                                modifier = Modifier.size(9.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = trackIndex.toString().padStart(2, '0'),
                            color = WalkmanPalette.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = " / $totalTracks",
                            color = WalkmanPalette.MutedSilver,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                    }
                }
            }
        )

        // Centered Artwork Bezel + 5-Band Equalizer + Metadata + Segmented Seekbar + Transport
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Framed Album Artwork inside metallic brushed-silver bezel with corner rivets + #FF6600 outer glow
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val frameSize = (maxWidth * 0.78f).coerceIn(190.dp, 268.dp)
                Box(
                    modifier = Modifier
                        .size(frameSize)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFD1D5DB), Color(0xFF9CA3AF), Color(0xFFE5E7EB), Color(0xFF6B7280))
                            )
                        )
                        .border(2.2.dp, WalkmanPalette.OrangeMid, RoundedCornerShape(10.dp))
                        .padding(10.dp),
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
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.4.dp, Color.White.copy(alpha = 0.72f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (state.isPlaying) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = "Toggle Play",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // 5-Band Glowing Orange Horizontal-Bar LED Graphic Equalizer
            WalkmanFiveBandEqualizer(
                levels = visualizerLevels,
                isPlaying = state.isPlaying,
                modifier = Modifier.height(40.dp).width(122.dp)
            )

            // Centered Track Metadata
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = track.title.ifBlank { "No Track Loaded" },
                    color = WalkmanPalette.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = track.artist.ifBlank { "Select a song from Walkman menu" },
                    color = WalkmanPalette.OrangeMid,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (track.album.isNotBlank()) {
                    Text(
                        text = if (track.album == track.title) "Single" else track.album,
                        color = WalkmanPalette.MutedSilver,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = track.title,
                    color = WalkmanPalette.DimSilver,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }

            // Segmented Seek Bar + Time Labels + Metallic Transport Icons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        fontSize = 12.5.sp
                    )
                    Text(
                        text = formatSeconds(duration),
                        color = WalkmanPalette.MutedSilver,
                        fontSize = 12.5.sp
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WalkmanTransportButton(type = 0, onClick = onPrev)
                    Spacer(modifier = Modifier.width(26.dp))
                    WalkmanTransportButton(type = if (state.isPlaying) 2 else 1, onClick = onTogglePlay)
                    Spacer(modifier = Modifier.width(26.dp))
                    WalkmanTransportButton(type = 3, onClick = onNext)
                }
            }
        }

        // Now Playing Softkey Bar: Options | Pause/Play | Back
        WalkmanSoftkeyBar(
            leftLabel = "Options",
            leftIcon = {
                WalkmanSoftkeyOptionsIcon(modifier = Modifier.size(15.dp))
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (showBackArrow) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = WalkmanPalette.OrangeMid,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { onBackClick() }
                    )
                } else {
                    WalkmanWaveLogo(modifier = Modifier.size(width = 30.dp, height = 22.dp))
                }
                Column {
                    Text(
                        text = title,
                        color = WalkmanPalette.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            color = WalkmanPalette.MutedSilver,
                            fontSize = 11.5.sp,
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
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(7.dp)
    val rowModifier = if (focused) {
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(WalkmanPalette.OrangeStart, WalkmanPalette.OrangeMid, WalkmanPalette.OrangeEnd)
                ),
                shape
            )
            .border(1.dp, WalkmanPalette.OrangeHighlight, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
    }

    Row(
        modifier = rowModifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (index) {
            0 -> WalkmanCdNoteIcon(modifier = Modifier.size(30.dp))
            1 -> WalkmanArtistsIcon(modifier = Modifier.size(30.dp))
            2 -> WalkmanAlbumCaseIcon(modifier = Modifier.size(30.dp))
            3 -> WalkmanEighthNoteIcon(modifier = Modifier.size(30.dp))
            4 -> WalkmanPlaylistsIcon(modifier = Modifier.size(30.dp))
            else -> WalkmanSettingsGearIcon(modifier = Modifier.size(30.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                color = WalkmanPalette.White,
                fontSize = 16.sp,
                fontWeight = if (focused) FontWeight.Bold else FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    color = if (focused) Color(0xFFFFEDE0) else WalkmanPalette.MutedSilver,
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WalkmanTracksList(
    tracks: List<Track>,
    activeTrackId: Long,
    onPlayTrack: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
    ) {
        itemsIndexed(tracks, key = { _, item -> item.id }) { idx, item ->
            val isCurrent = item.id == activeTrackId
            WalkmanSubListRow(
                title = "${idx + 1}. ${item.title}",
                subtitle = "${item.artist} • ${item.shortFormat}",
                highlighted = isCurrent,
                onClick = { onPlayTrack(item.id) }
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
    val shape = RoundedCornerShape(6.dp)
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                        Modifier
                    }
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = WalkmanPalette.White,
                    fontSize = 14.sp,
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = if (highlighted) Color(0xFFFFE5D1) else WalkmanPalette.MutedSilver,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (highlighted) WalkmanPalette.White else WalkmanPalette.MutedSilver,
                modifier = Modifier.size(18.dp)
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
                .height(50.dp),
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
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = leftLabel,
                    color = WalkmanPalette.White,
                    fontSize = 14.sp,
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
                WalkmanWavePauseLogo(modifier = Modifier.size(width = 24.dp, height = 13.dp))
                Spacer(modifier = Modifier.height(1.dp))
                Text(
                    text = centerLabel,
                    color = WalkmanPalette.White,
                    fontSize = 14.sp,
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
                    fontSize = 14.sp,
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
                    if (rowFromBottom == activeRows - 1) WalkmanPalette.OrangeStart else WalkmanPalette.OrangeMid
                } else {
                    WalkmanPalette.LedDim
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
                .height(10.dp)
        ) {
            val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            // Metallic outer channel
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1A1A1A), Color(0xFF333333))),
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = radius
            )
            drawRoundRect(
                color = Color(0xFF555555),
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
                    color = WalkmanPalette.OrangeMid,
                    topLeft = Offset(x, innerPad),
                    size = Size(segW, size.height - innerPad * 2f)
                )
            }
            // Bright vertical playhead marker
            val headX = (innerPad + fraction * usableW).coerceIn(innerPad, size.width - innerPad)
            drawRect(
                color = WalkmanPalette.OrangeHighlight,
                topLeft = Offset(headX - 1.5.dp.toPx(), -2.dp.toPx()),
                size = Size(3.dp.toPx(), size.height + 4.dp.toPx())
            )
        }
    }
}

@Composable
private fun WalkmanTransportButton(type: Int, onClick: () -> Unit) {
    // 0: Prev |<<, 1: Play >, 2: Pause ||, 3: Next >>|
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val metallic = Brush.verticalGradient(listOf(Color(0xFFF3F4F6), Color(0xFF9CA3AF)))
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
            color = WalkmanPalette.OrangeMid,
            style = Stroke(width = h * 0.20f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawCircle(
            color = WalkmanPalette.OrangeMid,
            radius = h * 0.13f,
            center = Offset(w * 0.88f, h * 0.74f)
        )
    }
}

@Composable
private fun WalkmanWavePauseLogo(modifier: Modifier = Modifier) {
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
            color = WalkmanPalette.OrangeMid,
            style = Stroke(width = h * 0.19f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawRect(WalkmanPalette.OrangeMid, Offset(w * 0.75f, h * 0.36f), Size(w * 0.08f, h * 0.48f))
        drawRect(WalkmanPalette.OrangeMid, Offset(w * 0.88f, h * 0.36f), Size(w * 0.08f, h * 0.48f))
    }
}

@Composable
private fun WalkmanMemoryStickBadge(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            color = WalkmanPalette.MutedSilver,
            topLeft = Offset.Zero,
            size = size,
            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
            style = Stroke(1.dp.toPx())
        )
        drawRect(WalkmanPalette.MutedSilver, Offset(size.width * 0.2f, size.height * 0.18f), Size(size.width * 0.18f, size.height * 0.22f))
        drawRect(WalkmanPalette.MutedSilver, Offset(size.width * 0.48f, size.height * 0.18f), Size(size.width * 0.18f, size.height * 0.22f))
    }
}

@Composable
private fun WalkmanSoftkeyTargetIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = center
        drawCircle(WalkmanPalette.OrangeMid, radius = size.minDimension * 0.45f, center = c, style = Stroke(1.4.dp.toPx()))
        drawCircle(WalkmanPalette.OrangeMid, radius = size.minDimension * 0.20f, center = c)
    }
}

@Composable
private fun WalkmanSoftkeyOptionsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val barH = size.height * 0.16f
        val xs = listOf(0.18f, 0.44f, 0.70f)
        xs.forEach { yFrac ->
            drawCircle(WalkmanPalette.OrangeMid, radius = barH * 0.6f, center = Offset(size.width * 0.14f, size.height * yFrac))
            drawRect(
                color = WalkmanPalette.OrangeMid,
                topLeft = Offset(size.width * 0.28f, size.height * yFrac - barH / 2f),
                size = Size(size.width * 0.66f, barH)
            )
        }
    }
}

@Composable
private fun WalkmanCdNoteIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.42f
        val c = Offset(size.width * 0.44f, size.height * 0.48f)
        drawCircle(
            brush = Brush.linearGradient(listOf(Color(0xFFF3F4F6), Color(0xFF9CA3AF), Color(0xFFE5E7EB))),
            radius = r,
            center = c
        )
        drawCircle(Color(0xFF374151), radius = r, center = c, style = Stroke(1.dp.toPx()))
        drawCircle(Color(0xFF1F2937), radius = r * 0.26f, center = c)
        // Orange music note overlay
        val nx = size.width * 0.74f
        drawRect(WalkmanPalette.OrangeMid, Offset(nx, size.height * 0.26f), Size(2.5.dp.toPx(), size.height * 0.48f))
        drawRect(WalkmanPalette.OrangeMid, Offset(nx, size.height * 0.26f), Size(size.width * 0.16f, 2.5.dp.toPx()))
        drawCircle(WalkmanPalette.OrangeMid, radius = 3.5.dp.toPx(), center = Offset(nx - 1.dp.toPx(), size.height * 0.76f))
    }
}

@Composable
private fun WalkmanArtistsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        // Back orange user
        drawCircle(WalkmanPalette.OrangeMid, radius = size.width * 0.15f, center = Offset(size.width * 0.34f, size.height * 0.34f))
        drawRoundRect(
            color = WalkmanPalette.OrangeMid,
            topLeft = Offset(size.width * 0.12f, size.height * 0.50f),
            size = Size(size.width * 0.44f, size.height * 0.36f),
            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        )
        // Front silver user
        drawCircle(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF9CA3AF))),
            radius = size.width * 0.18f,
            center = Offset(size.width * 0.62f, size.height * 0.38f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF3F4F6), Color(0xFF9CA3AF))),
            topLeft = Offset(size.width * 0.36f, size.height * 0.56f),
            size = Size(size.width * 0.52f, size.height * 0.34f),
            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
        )
    }
}

@Composable
private fun WalkmanAlbumCaseIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF9CA3AF), Color(0xFF4B5563))),
            topLeft = Offset(size.width * 0.12f, size.height * 0.14f),
            size = Size(size.width * 0.76f, size.height * 0.74f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRect(Color(0xFF1F2937), Offset(size.width * 0.14f, size.height * 0.22f), Size(size.width * 0.14f, size.height * 0.60f))
        drawCircle(
            brush = Brush.linearGradient(listOf(Color.White, Color(0xFF9CA3AF))),
            radius = size.minDimension * 0.26f,
            center = Offset(size.width * 0.56f, size.height * 0.52f)
        )
        drawCircle(Color(0xFF1F2937), radius = size.minDimension * 0.08f, center = Offset(size.width * 0.56f, size.height * 0.52f))
    }
}

@Composable
private fun WalkmanEighthNoteIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val barH = 3.5.dp.toPx()
        drawRect(WalkmanPalette.OrangeMid, Offset(size.width * 0.28f, size.height * 0.18f), Size(size.width * 0.52f, barH))
        drawRect(WalkmanPalette.OrangeMid, Offset(size.width * 0.28f, size.height * 0.18f), Size(3.dp.toPx(), size.height * 0.56f))
        drawRect(WalkmanPalette.OrangeMid, Offset(size.width * 0.72f, size.height * 0.18f), Size(3.dp.toPx(), size.height * 0.52f))
        drawCircle(WalkmanPalette.OrangeMid, radius = 4.2.dp.toPx(), center = Offset(size.width * 0.22f, size.height * 0.76f))
        drawCircle(WalkmanPalette.OrangeMid, radius = 4.2.dp.toPx(), center = Offset(size.width * 0.66f, size.height * 0.72f))
    }
}

@Composable
private fun WalkmanPlaylistsIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF9FAFB), Color(0xFFD1D5DB))),
            topLeft = Offset(size.width * 0.14f, size.height * 0.14f),
            size = Size(size.width * 0.56f, size.height * 0.68f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        listOf(0.32f, 0.48f, 0.64f).forEach { yFrac ->
            drawRect(Color(0xFF4B5563), Offset(size.width * 0.26f, size.height * yFrac), Size(size.width * 0.32f, 1.8.dp.toPx()))
        }
        // Small orange note overlapping bottom right
        drawRect(WalkmanPalette.OrangeMid, Offset(size.width * 0.66f, size.height * 0.42f), Size(2.5.dp.toPx(), size.height * 0.40f))
        drawCircle(WalkmanPalette.OrangeMid, radius = 3.6.dp.toPx(), center = Offset(size.width * 0.60f, size.height * 0.82f))
    }
}

@Composable
private fun WalkmanSettingsGearIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width * 0.44f, size.height * 0.48f)
        val r = size.minDimension * 0.30f
        drawCircle(
            brush = Brush.verticalGradient(listOf(Color(0xFFF3F4F6), Color(0xFF9CA3AF))),
            radius = r,
            center = c
        )
        drawCircle(Color(0xFF1F2937), radius = r * 0.42f, center = c)
        // Orange note overlapping
        drawRect(WalkmanPalette.OrangeMid, Offset(size.width * 0.66f, size.height * 0.44f), Size(2.5.dp.toPx(), size.height * 0.40f))
        drawCircle(WalkmanPalette.OrangeMid, radius = 3.5.dp.toPx(), center = Offset(size.width * 0.60f, size.height * 0.84f))
    }
}
