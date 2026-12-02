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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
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
import com.corvix.player.viewmodel.CorvixUiState
import com.corvix.player.viewmodel.CorvixViewModel
import kotlin.math.roundToInt

private object XpressPalette {
    val Charcoal = Color(0xFF121212)
    val BarTop = Color(0xFF262626)
    val BarBottom = Color(0xFF171717)
    val BarBevel = Color(0xFF3A3A3A)
    val Hairline = Color(0xFF2A2A2A)
    val SoftkeyDivider = Color(0xFF0A0A0A)
    val CrimsonTop = Color(0xFFD91E2A)
    val CrimsonBottom = Color(0xFF8E1118)
    val CrimsonBorder = Color(0xFFFF5A65)
    val CrimsonGlow = Color(0xFFE52430)
    val ArtFrame = Color(0xFF3A181A)
    val TickerTop = Color(0xFF330C10)
    val TickerBot = Color(0xFF190A0C)
    val White = Color(0xFFFFFFFF)
    val Silver = Color(0xFF9E9E9E)
}

private enum class XpressSubView {
    HOME,
    ALL_SONGS,
    PLAYLISTS,
    ARTISTS,
    ALBUMS,
    GENRES,
    PODCASTS
}

private fun nokiaStyle(
    sizeSp: Float,
    weight: FontWeight = FontWeight.Normal,
    color: Color = XpressPalette.White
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
    val isNowPlaying = state.currentScreen == AppScreen.NOW_PLAYING
    var subView by remember { mutableStateOf(XpressSubView.HOME) }
    var focusedIndex by remember { mutableIntStateOf(0) }
    var selectedArtist by remember { mutableStateOf<String?>(null) }
    var selectedAlbum by remember { mutableStateOf<String?>(null) }
    var selectedGenre by remember { mutableStateOf<String?>(null) }

    val elapsedSec by viewModel.elapsedSecFlow.collectAsState()

    BackHandler(
        enabled = !isNowPlaying && (selectedArtist != null || selectedAlbum != null || selectedGenre != null || subView != XpressSubView.HOME)
    ) {
        when {
            selectedArtist != null -> selectedArtist = null
            selectedAlbum != null -> selectedAlbum = null
            selectedGenre != null -> selectedGenre = null
            subView != XpressSubView.HOME -> subView = XpressSubView.HOME
        }
    }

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
                selectedGenre = selectedGenre,
                onChangeSubView = { target ->
                    subView = target
                    selectedArtist = null
                    selectedAlbum = null
                    selectedGenre = null
                },
                onFocusIndex = { focusedIndex = it },
                onSelectArtist = { selectedArtist = it },
                onSelectAlbum = { selectedAlbum = it },
                onSelectGenre = { selectedGenre = it },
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
                        selectedGenre != null -> selectedGenre = null
                        subView != XpressSubView.HOME -> subView = XpressSubView.HOME
                        else -> (context as? Activity)?.moveTaskToBack(true)
                    }
                },
                modifier = Modifier.weight(1f)
            )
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
    selectedGenre: String?,
    onChangeSubView: (XpressSubView) -> Unit,
    onFocusIndex: (Int) -> Unit,
    onSelectArtist: (String?) -> Unit,
    onSelectAlbum: (String?) -> Unit,
    onSelectGenre: (String?) -> Unit,
    onOpenNowPlaying: () -> Unit,
    onOpenSettings: () -> Unit,
    onPlayTrack: (Long) -> Unit,
    onLoadPlaylist: (String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = state.currentTrack
    val totalTracks = state.tracks.size
    val artistGroups = remember(state.tracks) { state.tracks.groupBy { it.artist }.toList().sortedBy { it.first } }
    val albumGroups = remember(state.tracks) { state.tracks.groupBy { it.album }.toList().sortedBy { it.first } }
    val genreGroups = remember(state.tracks) { state.tracks.groupBy { it.genre }.toList().sortedBy { it.first } }

    fun openSubViewForIndex(idx: Int) {
        onFocusIndex(idx)
        when (idx) {
            0 -> onChangeSubView(XpressSubView.ALL_SONGS)
            1 -> onChangeSubView(XpressSubView.PLAYLISTS)
            2 -> onChangeSubView(XpressSubView.ARTISTS)
            3 -> onChangeSubView(XpressSubView.ALBUMS)
            4 -> onChangeSubView(XpressSubView.GENRES)
            else -> onChangeSubView(XpressSubView.PODCASTS)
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
                XpressSubView.GENRES -> selectedGenre ?: "Genres"
                XpressSubView.PODCASTS -> "Podcasts"
            },
            rightLabel = "$totalTracks tracks",
            showBack = subView != XpressSubView.HOME,
            onBackClick = onExit
        )

        // Body
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (subView) {
                XpressSubView.HOME -> {
                    val categories = listOf(
                        "All songs" to "$totalTracks tracks",
                        "Playlists" to "${state.queues.size} playlists",
                        "Artists" to "${artistGroups.size} artists",
                        "Albums" to "${albumGroups.size} albums",
                        "Genres" to "${genreGroups.size} genres",
                        "Podcasts" to "0 podcasts"
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        itemsIndexed(categories) { idx, (label, sub) ->
                            val focused = idx == focusedIndex
                            XpressCategoryRow(
                                index = idx,
                                label = label,
                                subtitle = sub,
                                focused = focused,
                                onClick = { openSubViewForIndex(idx) }
                            )
                            if (idx < categories.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp)
                                        .height(1.dp)
                                        .background(XpressPalette.Hairline)
                                )
                            }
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
                        XpressTrackList(
                            tracks = artistGroups.firstOrNull { it.first == selectedArtist }?.second.orEmpty(),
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
                        XpressTrackList(
                            tracks = albumGroups.firstOrNull { it.first == selectedAlbum }?.second.orEmpty(),
                            activeTrackId = track.id,
                            onPlayTrack = onPlayTrack
                        )
                    }
                }

                XpressSubView.GENRES -> {
                    if (selectedGenre == null) {
                        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)) {
                            itemsIndexed(genreGroups) { idx, (name, items) ->
                                XpressDetailRow(
                                    title = name,
                                    subtitle = "${items.size} tracks",
                                    active = idx == 0,
                                    onClick = { onSelectGenre(name) }
                                )
                            }
                        }
                    } else {
                        XpressTrackList(
                            tracks = genreGroups.firstOrNull { it.first == selectedGenre }?.second.orEmpty(),
                            activeTrackId = track.id,
                            onPlayTrack = onPlayTrack
                        )
                    }
                }

                XpressSubView.PODCASTS -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            NokiaPodcastWavesIcon(modifier = Modifier.size(44.dp))
                            Text("0 podcasts", style = nokiaStyle(16f, FontWeight.SemiBold, XpressPalette.White))
                            Text(
                                "No local podcast episodes found on device.",
                                style = nokiaStyle(12.5f, FontWeight.Normal, XpressPalette.Silver),
                                textAlign = TextAlign.Center
                            )
                        }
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
    val totalTracks = state.tracks.size.coerceAtLeast(1)
    val trackIdx = state.tracks.indexOfFirst { it.id == track.id }.let { if (it >= 0) it else state.currentTrackIndex.coerceAtLeast(0) }
    val displayNum = (trackIdx + 1).toString().padStart(2, '0')
    val duration = track.durationSec.coerceAtLeast(1)
    val progressFrac = (elapsedSec.toFloat() / duration.toFloat()).coerceIn(0f, 1f)

    val nextTrack = remember(state.tracks, trackIdx, state.isShuffle) {
        if (state.tracks.isEmpty()) null else state.tracks.getOrNull((trackIdx + 1) % state.tracks.size)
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
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // Album Artwork Frame (3dp #3A181A beveled frame with soft shadow)
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val artSide = (maxWidth * 0.78f).coerceIn(192.dp, 264.dp)
                Box(
                    modifier = Modifier
                        .size(artSide)
                        .shadow(16.dp, RoundedCornerShape(4.dp))
                        .background(XpressPalette.ArtFrame, RoundedCornerShape(4.dp))
                        .border(1.5.dp, Color(0xFF542024), RoundedCornerShape(4.dp))
                        .padding(3.dp)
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
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = track.title.ifBlank { "No Track Loaded" },
                    style = nokiaStyle(17f, FontWeight.Bold, XpressPalette.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = track.artist.ifBlank { "Corvix Offline Audio" },
                    style = nokiaStyle(14f, FontWeight.SemiBold, XpressPalette.CrimsonGlow),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (track.album.isNotBlank()) {
                    Text(
                        text = track.album,
                        style = nokiaStyle(12.5f, FontWeight.Normal, XpressPalette.Silver),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Glowing Crimson Progress Seek Bar + Time Labels + Metallic Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                        style = nokiaStyle(12.5f, FontWeight.Normal, XpressPalette.White)
                    )
                    Text(
                        text = formatSeconds(duration),
                        style = nokiaStyle(12.5f, FontWeight.Normal, XpressPalette.White)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        XpressMetallicTransportButton(type = 0, onClick = onPrev)
                        XpressMetallicTransportButton(type = if (state.isPlaying) 2 else 1, onClick = onTogglePlay)
                        XpressMetallicTransportButton(type = 3, onClick = onNext)
                    }
                    Row(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = "Repeat mode",
                            tint = if (state.repeatMode != RepeatMode.OFF) XpressPalette.CrimsonGlow else XpressPalette.Silver,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onCycleRepeat() }
                        )
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle mode",
                            tint = if (state.isShuffle) XpressPalette.CrimsonGlow else XpressPalette.Silver,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { onToggleShuffle() }
                        )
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
                        Brush.verticalGradient(listOf(Color(0xFF421216), Color(0xFF1F0A0C)))
                    )
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = XpressPalette.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${track.title} — ${track.artist}",
                    style = nokiaStyle(12.5f, FontWeight.SemiBold, XpressPalette.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (nextTrack != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF171717))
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
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(XpressPalette.BarTop, XpressPalette.BarBottom)))
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(XpressPalette.BarBevel))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (showBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = XpressPalette.CrimsonGlow,
                        modifier = Modifier
                            .size(21.dp)
                            .clickable { onBackClick() }
                    )
                } else {
                    NokiaDualNoteHeaderIcon(modifier = Modifier.size(24.dp))
                }
                Text(
                    text = title,
                    style = nokiaStyle(18f, FontWeight.Normal, XpressPalette.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = rightLabel,
                style = nokiaStyle(12.5f, FontWeight.Normal, XpressPalette.Silver)
            )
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
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(7.dp)
    val rowMod = if (focused) {
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(XpressPalette.CrimsonTop, XpressPalette.CrimsonBottom)),
                shape
            )
            .border(1.dp, XpressPalette.CrimsonBorder, shape)
            .clickable(onClick = onClick)
    } else {
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
    }

    Box(modifier = rowMod) {
        if (focused) {
            // Subtle upper glass sheen inside crimson card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.20f), Color.Transparent))
                    )
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                when (index) {
                    0 -> NokiaDualNoteSilverIcon(modifier = Modifier.size(32.dp))
                    1 -> NokiaPlaylistPageIcon(modifier = Modifier.size(32.dp))
                    2 -> NokiaArtistBustNoteIcon(modifier = Modifier.size(32.dp))
                    3 -> NokiaAlbumRedSpineIcon(modifier = Modifier.size(32.dp))
                    4 -> NokiaGenreTagIcon(modifier = Modifier.size(32.dp))
                    else -> NokiaPodcastWavesIcon(modifier = Modifier.size(32.dp))
                }
                Column {
                    Text(
                        text = label,
                        style = nokiaStyle(16f, if (focused) FontWeight.Bold else FontWeight.SemiBold, XpressPalette.White),
                        maxLines = 1
                    )
                    Text(
                        text = subtitle,
                        style = nokiaStyle(12f, FontWeight.Normal, if (focused) Color(0xFFFFD6D9) else XpressPalette.Silver),
                        maxLines = 1
                    )
                }
            }
            if (focused) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = XpressPalette.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun XpressTrackList(
    tracks: List<Track>,
    activeTrackId: Long,
    onPlayTrack: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        itemsIndexed(tracks, key = { _, t -> t.id }) { idx, item ->
            val active = item.id == activeTrackId
            XpressDetailRow(
                title = "${idx + 1}. ${item.title}",
                subtitle = "${item.artist} • ${item.shortFormat}",
                active = active,
                onClick = { onPlayTrack(item.id) }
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
    val shape = RoundedCornerShape(6.dp)
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .then(
                    if (active) {
                        Modifier
                            .background(Brush.verticalGradient(listOf(XpressPalette.CrimsonTop, XpressPalette.CrimsonBottom)), shape)
                            .border(0.8.dp, XpressPalette.CrimsonBorder, shape)
                    } else {
                        Modifier
                    }
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = nokiaStyle(14f, if (active) FontWeight.Bold else FontWeight.Medium, XpressPalette.White),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = nokiaStyle(11.5f, FontWeight.Normal, if (active) Color(0xFFFFD6D9) else XpressPalette.Silver),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = if (active) XpressPalette.White else XpressPalette.Silver,
                modifier = Modifier.size(18.dp)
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
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = XpressPalette.CrimsonGlow,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Now Playing:",
                style = nokiaStyle(12.5f, FontWeight.SemiBold, XpressPalette.CrimsonGlow)
            )
            Text(
                text = if (track.id != 0L) "${track.title} — ${track.artist}" else "Select a track",
                style = nokiaStyle(12.5f, FontWeight.Normal, XpressPalette.White),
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
                .height(48.dp),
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
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = leftLabel,
                    style = nokiaStyle(14.5f, FontWeight.Normal, XpressPalette.White),
                    modifier = Modifier.padding(start = 12.dp)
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
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = rightLabel,
                    style = nokiaStyle(14.5f, FontWeight.Normal, XpressPalette.White),
                    modifier = Modifier.padding(end = 12.dp)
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
                color = XpressPalette.Hairline,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = radius
            )
            drawRoundRect(
                color = Color(0xFF3B3B3B),
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = radius,
                style = Stroke(1.dp.toPx())
            )
            val fillW = (size.width * fraction).coerceIn(size.height, size.width)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFF4D58), XpressPalette.CrimsonGlow, Color(0xFFA8141E))),
                topLeft = Offset.Zero,
                size = Size(fillW, size.height),
                cornerRadius = radius
            )
        }
    }
}

@Composable
private fun XpressMetallicTransportButton(type: Int, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val metallic = Brush.verticalGradient(listOf(Color.White, Color(0xFFA3A3A3)))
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
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val redBrush = Brush.verticalGradient(listOf(Color(0xFFFF4D58), XpressPalette.CrimsonTop))
        val silverBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFF9CA3AF)))
        drawRect(redBrush, Offset(w * 0.26f, h * 0.14f), Size(w * 0.58f, h * 0.16f))
        drawRect(redBrush, Offset(w * 0.26f, h * 0.14f), Size(w * 0.14f, h * 0.58f))
        drawRect(silverBrush, Offset(w * 0.70f, h * 0.26f), Size(w * 0.14f, h * 0.52f))
        drawCircle(redBrush, radius = w * 0.16f, center = Offset(w * 0.22f, h * 0.74f))
        drawCircle(silverBrush, radius = w * 0.16f, center = Offset(w * 0.66f, h * 0.78f))
    }
}

@Composable
private fun NokiaDualNoteSilverIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val silver = Brush.verticalGradient(listOf(Color.White, Color(0xFFCBD5E1)))
        drawRect(silver, Offset(w * 0.28f, h * 0.14f), Size(w * 0.54f, h * 0.16f))
        drawRect(silver, Offset(w * 0.28f, h * 0.14f), Size(w * 0.13f, h * 0.58f))
        drawRect(silver, Offset(w * 0.69f, h * 0.14f), Size(w * 0.13f, h * 0.54f))
        drawCircle(silver, radius = w * 0.15f, center = Offset(w * 0.22f, h * 0.74f))
        drawCircle(silver, radius = w * 0.15f, center = Offset(w * 0.63f, h * 0.70f))
    }
}

@Composable
private fun NokiaPlaylistPageIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFF9FAFB), Color(0xFFD1D5DB))),
            topLeft = Offset(size.width * 0.16f, size.height * 0.12f),
            size = Size(size.width * 0.54f, size.height * 0.68f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        listOf(0.30f, 0.45f, 0.60f).forEach { y ->
            drawRect(Color(0xFF4B5563), Offset(size.width * 0.28f, size.height * y), Size(size.width * 0.30f, 1.8.dp.toPx()))
        }
        drawRect(XpressPalette.CrimsonTop, Offset(size.width * 0.66f, size.height * 0.40f), Size(2.5.dp.toPx(), size.height * 0.40f))
        drawCircle(XpressPalette.CrimsonTop, radius = 3.5.dp.toPx(), center = Offset(size.width * 0.60f, size.height * 0.80f))
    }
}

@Composable
private fun NokiaArtistBustNoteIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val silver = Brush.verticalGradient(listOf(Color.White, Color(0xFF9CA3AF)))
        drawCircle(silver, radius = size.width * 0.18f, center = Offset(size.width * 0.40f, size.height * 0.32f))
        drawRoundRect(
            brush = silver,
            topLeft = Offset(size.width * 0.14f, size.height * 0.52f),
            size = Size(size.width * 0.52f, size.height * 0.34f),
            cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
        )
        drawRect(XpressPalette.CrimsonTop, Offset(size.width * 0.72f, size.height * 0.38f), Size(2.6.dp.toPx(), size.height * 0.42f))
        drawCircle(XpressPalette.CrimsonTop, radius = 3.6.dp.toPx(), center = Offset(size.width * 0.66f, size.height * 0.80f))
    }
}

@Composable
private fun NokiaAlbumRedSpineIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE5E7EB), Color(0xFF9CA3AF))),
            topLeft = Offset(size.width * 0.14f, size.height * 0.16f),
            size = Size(size.width * 0.74f, size.height * 0.70f),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        )
        drawRect(XpressPalette.CrimsonTop, Offset(size.width * 0.14f, size.height * 0.16f), Size(size.width * 0.14f, size.height * 0.70f))
        drawCircle(Color(0xFFD1D5DB), radius = size.minDimension * 0.25f, center = Offset(size.width * 0.57f, size.height * 0.51f))
        drawCircle(Color(0xFF1F2937), radius = size.minDimension * 0.08f, center = Offset(size.width * 0.57f, size.height * 0.51f))
    }
}

@Composable
private fun NokiaGenreTagIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val tag = Path().apply {
            moveTo(w * 0.18f, h * 0.54f)
            lineTo(w * 0.56f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.46f)
            lineTo(w * 0.48f, h * 0.84f)
            close()
        }
        drawPath(tag, Brush.verticalGradient(listOf(Color.White, Color(0xFFCBD5E1))))
        drawCircle(XpressPalette.Charcoal, radius = 2.2.dp.toPx(), center = Offset(w * 0.74f, h * 0.28f))
        drawCircle(XpressPalette.CrimsonTop, radius = 3.2.dp.toPx(), center = Offset(w * 0.50f, h * 0.56f))
    }
}

@Composable
private fun NokiaPodcastWavesIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width * 0.50f, size.height * 0.46f)
        drawCircle(XpressPalette.CrimsonTop, radius = size.minDimension * 0.42f, center = c, style = Stroke(2.dp.toPx()))
        drawCircle(XpressPalette.CrimsonTop, radius = size.minDimension * 0.27f, center = c, style = Stroke(2.dp.toPx()))
        drawCircle(Color.White, radius = 3.5.dp.toPx(), center = c)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF9CA3AF))),
            topLeft = Offset(c.x - 3.dp.toPx(), c.y + 4.dp.toPx()),
            size = Size(6.dp.toPx(), size.height * 0.36f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )
    }
}
