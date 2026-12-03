package com.corvix.player.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import kotlin.math.absoluteValue
import androidx.compose.ui.unit.dp
import com.corvix.player.model.AppScreen
import com.corvix.player.model.LibrarySortOrder
import com.corvix.player.model.LibraryView
import com.corvix.player.model.formatSeconds
import com.corvix.player.model.SheetType
import com.corvix.player.model.Track
import com.corvix.player.model.TrackLanguage
import com.corvix.player.ui.components.ArtworkBox
import com.corvix.player.ui.components.GlassPill
import com.corvix.player.ui.components.GlassSurface
import com.corvix.player.ui.components.IpodListEntry
import com.corvix.player.ui.components.IpodRightGraphic
import com.corvix.player.ui.components.IpodSplitScreenScaffold
import com.corvix.player.ui.components.PlayingEqBars
import com.corvix.player.ui.theme.LocalCorvixFont
import com.corvix.player.ui.theme.LocalCorvixMetrics
import com.corvix.player.ui.theme.LocalCorvixPalette
import com.corvix.player.ui.theme.liquidGlassSurface
import com.corvix.player.viewmodel.CorvixUiState
import com.corvix.player.viewmodel.CorvixViewModel
import com.corvix.player.viewmodel.filterAndRankTracks
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun IpodMenuScreen(
    state: CorvixUiState,
    viewModel: CorvixViewModel,
    modifier: Modifier = Modifier
) {
    val entries = listOf(
        IpodListEntry("Music") { viewModel.setLibraryView(LibraryView.SONGS); viewModel.navigate(AppScreen.LIBRARY) },
        IpodListEntry("Playlists") { viewModel.navigate(AppScreen.PLAYLISTS) },
        IpodListEntry("Artists") { viewModel.setLibraryView(LibraryView.ARTISTS); viewModel.navigate(AppScreen.LIBRARY) },
        IpodListEntry("Albums") { viewModel.setLibraryView(LibraryView.ALBUMS); viewModel.navigate(AppScreen.LIBRARY) },
        IpodListEntry("Songs") { viewModel.setLibraryView(LibraryView.SONGS); viewModel.navigate(AppScreen.LIBRARY) },
        IpodListEntry("Folders") { viewModel.navigate(AppScreen.FOLDERS) },
        IpodListEntry("Search") { viewModel.openIpodSearch() },
        IpodListEntry("Now Playing") { viewModel.navigate(AppScreen.NOW_PLAYING) },
        IpodListEntry("Settings") { viewModel.navigate(AppScreen.SETTINGS) }
    )

    IpodSplitScreenScaffold(
        headerTitle = "iPod",
        isPlaying = state.isPlaying,
        entries = entries,
        focusedIndex = state.ipodFocusIndex,
        rightGraphic = IpodRightGraphic.MUSIC_NOTE,
        fallbackTrack = state.currentTrack,
        modifier = modifier
    )
}

private sealed interface LibraryRowItem {
    val key: String

    data class LangHeader(val language: String) : LibraryRowItem {
        override val key: String = "lang_$language"
    }

    data class SongItem(val index: Int, val track: Track) : LibraryRowItem {
        override val key: String = "song_${track.id}"
    }
}

@Composable
fun LibraryScreen(
    state: CorvixUiState,
    viewModel: CorvixViewModel,
    searchFocusTrigger: Int = 0,
    modifier: Modifier = Modifier
) {
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val metrics = LocalCorvixMetrics.current
    if (palette.isNeonMood) {
        NeonMoodLibraryDashboard(
            state = state,
            viewModel = viewModel,
            modifier = modifier
        )
        return
    }
    val searchFocusRequester = remember { FocusRequester() }
    val filteredTracks = state.filteredTracks
    val bottomClearance = when {
        palette.isIpod -> 14.dp
        palette.isObsidianLux -> 168.dp
        palette.isVlc || palette.isAppleMusic -> 152.dp
        else -> metrics.dockBottomClearance
    }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val groupedEntries: List<Pair<String, List<Track>>> = remember(filteredTracks, state.libraryView) {
        when (state.libraryView) {
            LibraryView.SONGS -> emptyList()
            LibraryView.ARTISTS -> filteredTracks.groupBy { it.artist }.toList()
            LibraryView.ALBUMS -> filteredTracks.groupBy { it.album }.toList()
        }
    }

    val songRows: List<LibraryRowItem> = remember(filteredTracks, state.libraryView) {
        if (state.libraryView != LibraryView.SONGS) {
            emptyList()
        } else {
            filteredTracks.mapIndexed { idx, track ->
                LibraryRowItem.SongItem(idx, track)
            }
        }
    }

    if (palette.isIpod) {
        val ipodTracks = remember(state.tracks, state.searchQuery, state.librarySortOrder, state.playCounts) {
            filterAndRankTracks(
                tracks = state.tracks,
                query = state.searchQuery,
                selectedLanguage = TrackLanguage.ALL,
                librarySortOrder = state.librarySortOrder,
                playCounts = state.playCounts
            )
        }
        val ipodGrouped = remember(ipodTracks, state.libraryView) {
            when (state.libraryView) {
                LibraryView.SONGS -> emptyList()
                LibraryView.ARTISTS -> ipodTracks.groupBy { it.artist }.toList()
                LibraryView.ALBUMS -> ipodTracks.groupBy { it.album }.toList()
            }
        }
        val entries = if (state.libraryView == LibraryView.SONGS) {
            ipodTracks.map { trk ->
                IpodListEntry(
                    title = trk.title,
                    trailingValue = trk.durationFormatted,
                    previewTrack = trk,
                    onClick = {
                        viewModel.playTrackById(trk.id)
                        viewModel.navigate(AppScreen.NOW_PLAYING)
                    }
                )
            }
        } else {
            ipodGrouped.map { (groupName, groupTracks) ->
                val firstTrack = groupTracks.first()
                IpodListEntry(
                    title = groupName,
                    trailingValue = "${groupTracks.size}",
                    previewTrack = firstTrack,
                    onClick = {
                        viewModel.playTrackById(firstTrack.id)
                        viewModel.navigate(AppScreen.NOW_PLAYING)
                    }
                )
            }
        }
        val safeFocus = state.ipodFocusIndex.coerceIn(0, (entries.size - 1).coerceAtLeast(0))
        val previewEntry = entries.getOrNull(safeFocus)
        Column(modifier = modifier.fillMaxSize().background(Color.White)) {
            if (state.ipodSearchFocusSignal > 0 || state.searchQuery.isNotEmpty()) {
                LaunchedEffect(state.ipodSearchFocusSignal) {
                    if (state.ipodSearchFocusSignal > 0) {
                        runCatching { searchFocusRequester.requestFocus() }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF1F5F9))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Search, null, tint = Color(0xFF475569), modifier = Modifier.size(16.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.searchQuery.isEmpty()) {
                            Text("Search songs, artists, albums...", style = font.style(12.5f, FontWeight.Normal, Color(0xFF64748B)))
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.updateSearchQuery(it) },
                            singleLine = true,
                            textStyle = font.style(12.5f, FontWeight.SemiBold, Color(0xFF0F172A)),
                            cursorBrush = SolidColor(Color(0xFF1D6CE0)),
                            modifier = Modifier.fillMaxWidth().focusRequester(searchFocusRequester)
                        )
                    }
                    if (state.searchQuery.isNotEmpty()) {
                        Text(
                            text = "Clear",
                            style = font.style(11.5f, FontWeight.SemiBold, Color(0xFF1D6CE0)),
                            modifier = Modifier.clickable { viewModel.updateSearchQuery("") }
                        )
                    }
                }
            }
            IpodSplitScreenScaffold(
                headerTitle = state.libraryView.label,
                isPlaying = state.isPlaying,
                entries = entries,
                focusedIndex = safeFocus,
                rightGraphic = IpodRightGraphic.TRACK_ART,
                fallbackTrack = state.currentTrack,
                rightCaptionTitle = previewEntry?.title ?: state.currentTrack.title,
                rightCaptionSub = previewEntry?.previewTrack?.artist ?: state.currentTrack.artist,
                modifier = Modifier.weight(1f)
            )
        }
        return
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var isSearchFocused by remember { mutableStateOf(false) }
    val isSearching = state.searchQuery.isNotBlank()
    val isSearchEngaged = isSearchFocused || isSearching

    LaunchedEffect(isSearching) {
        if (isSearching && listState.firstVisibleItemIndex > 1) {
            listState.animateScrollToItem(1)
        }
    }

    LaunchedEffect(searchFocusTrigger) {
        if (searchFocusTrigger > 0) {
            listState.animateScrollToItem(1)
            runCatching { searchFocusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = metrics.horizontalPadding, end = metrics.horizontalPadding, top = 8.dp, bottom = bottomClearance),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header Row
            item(key = "header", contentType = "lib_header") {
                if (palette.isVlc) {
                    val vlcOrange = Color(0xFFFF8800)
                    val vlcDivider = if (palette.isDark) Color(0xFF2E2E34) else Color(0xFFE0E0E0)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Top Bar: Cone + VLC / Audio + Search, History, Sort/Filter, Overflow
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VlcTrafficConeIcon(modifier = Modifier.size(30.dp))
                                Column {
                                    Text("VLC", style = font.style(20f, FontWeight.ExtraBold, palette.textPrimary))
                                    Text("Audio", style = font.style(11.5f, FontWeight.Medium, palette.textMuted))
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            scope.launch {
                                                listState.animateScrollToItem(1)
                                                runCatching { searchFocusRequester.requestFocus() }
                                                keyboardController?.show()
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = palette.textPrimary, modifier = Modifier.size(21.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable { viewModel.navigate(AppScreen.PROFILE) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.History, contentDescription = "History", tint = palette.textPrimary, modifier = Modifier.size(21.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable { viewModel.openSheet(SheetType.SORT_ORDER) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.FilterList, contentDescription = "Sort and Filter", tint = palette.textPrimary, modifier = Modifier.size(21.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .clickable { viewModel.navigate(AppScreen.SETTINGS) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = palette.textPrimary, modifier = Modifier.size(21.dp))
                                }
                            }
                        }

                        // Horizontal VLC Category Tabs (Artists, Albums, Tracks, Genres, Playlists)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val vlcTabs = listOf(
                                    Triple("Artists", state.libraryView == LibraryView.ARTISTS) { viewModel.setLibraryView(LibraryView.ARTISTS) },
                                    Triple("Albums", state.libraryView == LibraryView.ALBUMS) { viewModel.setLibraryView(LibraryView.ALBUMS) },
                                    Triple("Tracks", state.libraryView == LibraryView.SONGS) { viewModel.setLibraryView(LibraryView.SONGS) },
                                    Triple("Playlists", false) { viewModel.navigate(AppScreen.PLAYLISTS) }
                                )
                                vlcTabs.forEach { (label, active, onTabClick) ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onTabClick() },
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            softWrap = false,
                                            style = font.style(
                                                sizeSp = 13f,
                                                weight = if (active) FontWeight.Bold else FontWeight.Medium,
                                                color = if (active) vlcOrange else palette.textMuted
                                            ),
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.72f)
                                                .height(2.5.dp)
                                                .background(if (active) vlcOrange else Color.Transparent, CircleShape)
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(vlcDivider)
                            )
                        }
                    }
                } else if (palette.isAppleMusic) {
                    val amBtnBg = if (palette.isDark) Color(0xFF1C1C1E) else Color(0xFFE5E5EA)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Library", style = font.style(28f, FontWeight.Bold, palette.textPrimary))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(amBtnBg)
                                    .clickable { viewModel.navigate(AppScreen.SETTINGS) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = "Settings and skins",
                                    tint = palette.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(amBtnBg)
                                    .clickable {
                                        scope.launch {
                                            listState.animateScrollToItem(1)
                                            runCatching { searchFocusRequester.requestFocus() }
                                            keyboardController?.show()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = "Search local files",
                                    tint = if (isSearchEngaged) Color(0xFFFA2D48) else palette.textMuted,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                } else {
                    val headerIconScale by animateFloatAsState(
                        targetValue = if (isSearchEngaged) 1.06f else 1.0f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                        label = "header_search_scale"
                    )
                    if (palette.isObsidianLux) {
                        val obsBtnBrush = if (palette.isDark) {
                            Brush.verticalGradient(listOf(Color(0xFF232225), Color(0xFF141416)))
                        } else {
                            Brush.verticalGradient(listOf(Color.White, Color(0xFFF3EFE5)))
                        }
                        val obsRim = Brush.verticalGradient(
                            listOf(
                                if (palette.isDark) Color.White.copy(alpha = 0.24f) else Color.White,
                                if (palette.isDark) Color.White.copy(alpha = 0.05f) else Color(0x1F000000)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "LIBRARY",
                                    style = font.style(24f, FontWeight.SemiBold, palette.textPrimary).copy(letterSpacing = 3.8.sp)
                                )
                                Text(
                                    text = "${state.indexedTrackCount} tracks · On-device lossless",
                                    style = font.style(12f, FontWeight.Normal, palette.textMuted)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .scale(headerIconScale)
                                    .clip(CircleShape)
                                    .background(obsBtnBrush, CircleShape)
                                    .border(1.dp, obsRim, CircleShape)
                                    .clickable {
                                        scope.launch {
                                            listState.animateScrollToItem(1)
                                            runCatching { searchFocusRequester.requestFocus() }
                                            keyboardController?.show()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = "Search sonic library",
                                    tint = if (isSearchEngaged) palette.accent else palette.textPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (palette.isSonyEricsson) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(
                                                    Brush.verticalGradient(listOf(Color(0xFFFF8C00), Color(0xFFFF5500)))
                                                )
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text("W.", style = font.style(10.5f, FontWeight.ExtraBold, Color.White))
                                        }
                                    }
                                    Text(
                                        text = if (palette.isSonyEricsson) "Walkman" else "Library",
                                        style = font.style(26f, FontWeight.Bold, palette.textPrimary)
                                    )
                                }
                                Text("${state.indexedTrackCount} tracks · On device", style = font.style(12.5f, FontWeight.Normal, palette.textMuted))
                            }
                            GlassPill(
                                onClick = {
                                    scope.launch {
                                        listState.animateScrollToItem(1)
                                        runCatching { searchFocusRequester.requestFocus() }
                                        keyboardController?.show()
                                    }
                                },
                                active = isSearchEngaged,
                                modifier = Modifier
                                    .size(44.dp)
                                    .scale(headerIconScale),
                                padding = PaddingValues(0.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = "Search local files",
                                    tint = if (isSearchEngaged) palette.activePillContent else palette.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Search Capsule (48dp height)
            item(key = "search") {
                LivelyLibrarySearchBar(
                    query = state.searchQuery,
                    resultCount = filteredTracks.size,
                    isFocused = isSearchFocused,
                    focusRequester = searchFocusRequester,
                    onFocusChanged = { isSearchFocused = it },
                    onQueryChange = { viewModel.updateSearchQuery(it) },
                    onClear = {
                        viewModel.updateSearchQuery("")
                        if (!isSearchFocused) {
                            runCatching { searchFocusRequester.requestFocus() }
                        }
                    },
                    onSubmitSearch = {
                        focusManager.clearFocus()
                        keyboardController?.hide()
                    }
                )
            }

            // Quick Action Pills (Shuffle All & Sort)
            item(key = "actions") {
                if (palette.isVlc) {
                    val vlcChipBg = if (palette.isDark) Color(0xFF2A2A2E) else Color(0xFFE8EAED)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(vlcChipBg)
                                .clickable { viewModel.openSheet(SheetType.SORT_ORDER) }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = "Shuffle All",
                                tint = palette.textPrimary,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable { viewModel.shuffleAll() }
                            )
                            Text(
                                text = "Sort: ${state.librarySortOrder.label}",
                                style = font.style(12f, FontWeight.SemiBold, palette.textPrimary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                } else if (palette.isAppleMusic) {
                    val amBtnBg = if (palette.isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
                    val amCrimson = Color(0xFFFA2D48)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(amBtnBg)
                                .clickable { viewModel.shuffleAll() },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = amCrimson, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle", style = font.style(14f, FontWeight.SemiBold, amCrimson))
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(amBtnBg)
                                .clickable { viewModel.openSheet(SheetType.SORT_ORDER) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SwapVert, null, tint = amCrimson, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sort", style = font.style(14f, FontWeight.SemiBold, amCrimson))
                        }
                    }
                } else if (palette.isObsidianLux) {
                    val obsPillBrush = if (palette.isDark) {
                        Brush.verticalGradient(listOf(Color(0xFF232225), Color(0xFF151517)))
                    } else {
                        Brush.verticalGradient(listOf(Color.White, Color(0xFFF3EFE5)))
                    }
                    val obsSpecularRim = Brush.verticalGradient(
                        listOf(
                            if (palette.isDark) Color.White.copy(alpha = 0.24f) else Color.White,
                            if (palette.isDark) Color.White.copy(alpha = 0.05f) else Color(0x1F000000)
                        )
                    )
                    val sortDisplay = if (state.librarySortOrder == LibrarySortOrder.DATE_ADDED) {
                        "Recent"
                    } else {
                        state.librarySortOrder.label
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(obsPillBrush, RoundedCornerShape(999.dp))
                                .border(1.dp, obsSpecularRim, RoundedCornerShape(999.dp))
                                .clickable { viewModel.shuffleAll() }
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle All", style = font.style(12.5f, FontWeight.SemiBold, palette.textPrimary))
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(obsPillBrush, RoundedCornerShape(999.dp))
                                .border(1.dp, obsSpecularRim, RoundedCornerShape(999.dp))
                                .clickable { viewModel.openSheet(SheetType.SORT_ORDER) }
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.SwapVert, null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Sort: $sortDisplay",
                                style = font.style(12f, FontWeight.SemiBold, palette.textPrimary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassPill(
                            onClick = { viewModel.shuffleAll() },
                            active = true,
                            modifier = Modifier.weight(1f).height(48.dp),
                            padding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = palette.activePillContent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Shuffle All", style = font.style(12.5f, FontWeight.SemiBold, palette.activePillContent))
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            GlassPill(
                                onClick = { viewModel.openSheet(SheetType.SORT_ORDER) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                padding = PaddingValues(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "Sort: ${state.librarySortOrder.label}",
                                    style = font.style(12.5f, FontWeight.SemiBold, palette.textPrimary),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.KeyboardArrowDown, null, tint = palette.textPrimary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            // Library Browse View Tabs
            if (!palette.isVlc) {
                item(key = "tabs") {
                    if (palette.isAppleMusic) {
                        val amChipBg = if (palette.isDark) Color(0xFF1C1C1E) else Color(0xFFE5E5EA)
                        val amCrimson = Color(0xFFFA2D48)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val amPills = listOf(
                                Triple("Songs", state.libraryView == LibraryView.SONGS) { viewModel.setLibraryView(LibraryView.SONGS) },
                                Triple("Artists", state.libraryView == LibraryView.ARTISTS) { viewModel.setLibraryView(LibraryView.ARTISTS) },
                                Triple("Albums", state.libraryView == LibraryView.ALBUMS) { viewModel.setLibraryView(LibraryView.ALBUMS) },
                                Triple("Playlists", false) { viewModel.navigate(AppScreen.PLAYLISTS) }
                            )
                            amPills.forEach { (label, active, onTabClick) ->
                                Box(
                                    modifier = Modifier
                                        .height(34.dp)
                                        .clip(CircleShape)
                                        .background(if (active) amCrimson else amChipBg)
                                        .clickable { onTabClick() }
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = font.style(
                                            sizeSp = 13f,
                                            weight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (active) Color.White else if (palette.isDark) Color(0xFFD1D1D6) else Color(0xFF3C3C43)
                                        )
                                    )
                                }
                            }
                        }
                    } else if (palette.isObsidianLux) {
                        val gold = Color(0xFFD4AF37)
                        val goldBright = Color(0xFFF3D572)
                        val obsChipBg = if (palette.isDark) {
                            Brush.verticalGradient(listOf(Color(0xFF1D1D20), Color(0xFF141416)))
                        } else {
                            Brush.verticalGradient(listOf(Color(0xFFEBE7DD), Color(0xFFE2DDD1)))
                        }
                        val obsActiveBg = Brush.verticalGradient(
                            if (palette.isDark) listOf(Color(0xFF3A2B12), Color(0xFF1D170B))
                            else listOf(gold.copy(alpha = 0.28f), gold.copy(alpha = 0.16f))
                        )
                        val obsTabs = listOf(
                            Triple("Songs", state.libraryView == LibraryView.SONGS) { viewModel.setLibraryView(LibraryView.SONGS) },
                            Triple("Artists", state.libraryView == LibraryView.ARTISTS) { viewModel.setLibraryView(LibraryView.ARTISTS) },
                            Triple("Albums", state.libraryView == LibraryView.ALBUMS) { viewModel.setLibraryView(LibraryView.ALBUMS) },
                            Triple("Neuro-Playlists", false) {
                                if (state.playlists.isEmpty()) viewModel.autoCreateSmartPlaylists()
                                viewModel.navigate(AppScreen.PLAYLISTS)
                            }
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            obsTabs.forEach { (label, active, onTabClick) ->
                                Box(
                                    modifier = Modifier
                                        .then(
                                            if (active) {
                                                Modifier.drawBehind {
                                                    drawCircle(
                                                        brush = Brush.radialGradient(
                                                            listOf(gold.copy(alpha = 0.34f), Color.Transparent)
                                                        ),
                                                        radius = size.maxDimension * 0.72f,
                                                        center = center
                                                    )
                                                }
                                            } else Modifier
                                        )
                                        .height(35.dp)
                                        .clip(CircleShape)
                                        .background(if (active) obsActiveBg else obsChipBg, CircleShape)
                                        .border(
                                            1.dp,
                                            if (active) {
                                                Brush.verticalGradient(listOf(goldBright, gold.copy(alpha = 0.7f)))
                                            } else {
                                                Brush.verticalGradient(
                                                    listOf(
                                                        if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color(0x22000000),
                                                        if (palette.isDark) Color.White.copy(alpha = 0.04f) else Color(0x0F000000)
                                                    )
                                                )
                                            },
                                            CircleShape
                                        )
                                        .clickable { onTabClick() }
                                        .padding(horizontal = 15.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = font.style(
                                            sizeSp = 12f,
                                            weight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (active) {
                                                if (palette.isDark) Color.White else Color(0xFF121214)
                                            } else {
                                                if (palette.isDark) Color(0xFFD4D4D8) else Color(0xFF4B4B55)
                                            }
                                        )
                                    )
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LibraryView.entries.forEach { view ->
                                val active = state.libraryView == view
                                GlassPill(
                                    onClick = { viewModel.setLibraryView(view) },
                                    active = active,
                                    modifier = Modifier.height(34.dp),
                                    padding = PaddingValues(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = view.label,
                                        style = font.style(
                                            sizeSp = 12f,
                                            weight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                            color = if (active) palette.activePillContent else palette.textPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Recently Played Coverflow Carousel (smoothly collapses during active search so results lift immediately)
            item(key = "recent_shelf") {
                AnimatedVisibility(
                    visible = !isSearching,
                    enter = expandVertically(
                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(animationSpec = tween(240)),
                    exit = shrinkVertically(animationSpec = tween(220)) + fadeOut(animationSpec = tween(160))
                ) {
                    RecentlyPlayedCoverflow(
                        tracks = state.recentlyPlayedTracks,
                        onPlayTrack = { viewModel.playTrackFromCarousel(it.id) },
                        onLongPressTrack = { viewModel.openTrackActions(it.id) }
                    )
                }
            }

            // List Heading
            item(key = "list_heading") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val headingTitle = when {
                        palette.isAppleMusic && isSearching -> "Search Results · ${state.libraryView.heading}"
                        palette.isAppleMusic -> state.libraryView.heading
                        palette.isObsidianLux && isSearching -> "SEARCH RESULTS"
                        palette.isObsidianLux && state.libraryView == LibraryView.SONGS -> "ALL SONGS"
                        isSearching -> "SEARCH RESULTS · ${state.libraryView.heading.uppercase()}"
                        else -> state.libraryView.heading.uppercase()
                    }
                    Text(
                        text = headingTitle,
                        style = font.style(
                            sizeSp = if (palette.isAppleMusic) 16f else 11.5f,
                            weight = if (palette.isAppleMusic) FontWeight.Bold else FontWeight.SemiBold,
                            color = when {
                                isSearching -> palette.accentText
                                palette.isAppleMusic -> palette.textPrimary
                                else -> palette.textMuted
                            }
                        ).let { if (palette.isObsidianLux) it.copy(letterSpacing = 1.8.sp) else it }
                    )
                    AnimatedContent(
                        targetState = filteredTracks.size,
                        transitionSpec = {
                            (slideInVertically { -it / 2 } + fadeIn(tween(180)))
                                .togetherWith(slideOutVertically { it / 2 } + fadeOut(tween(140)))
                        },
                        label = "track_count_anim"
                    ) { count ->
                        Text(
                            text = if (isSearching) "$count match${if (count == 1) "" else "es"}" else "$count tracks",
                            style = font.style(10.5f, if (isSearching) FontWeight.SemiBold else FontWeight.Normal, if (isSearching) palette.accentText else palette.textMuted)
                        )
                    }
                }
            }

            // Virtualized Tracks or Grouped Entries
            if (state.libraryView == LibraryView.SONGS) {
                if (songRows.isEmpty()) {
                    item(key = "empty_songs", contentType = "empty_msg") {
                        AnimatedSearchEmptyCard(
                            query = state.searchQuery,
                            isSearching = isSearching,
                            onReset = { viewModel.updateSearchQuery("") }
                        )
                    }
                } else {
                    items(
                        items = songRows,
                        key = { it.key },
                        contentType = { if (it is LibraryRowItem.LangHeader) "lang_header" else "song_row" }
                    ) { item ->
                        val rowAnimModifier = Modifier.animateItem(
                            fadeInSpec = tween(220),
                            fadeOutSpec = tween(160),
                            placementSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                        )
                        when (item) {
                            is LibraryRowItem.LangHeader -> {
                                Text(
                                    text = item.language.uppercase(),
                                    style = font.style(10f, FontWeight.Bold, palette.accentText),
                                    modifier = rowAnimModifier.padding(start = 8.dp, top = 4.dp)
                                )
                            }
                            is LibraryRowItem.SongItem -> {
                                val track = item.track
                                val isActive = track.id == state.currentTrack.id
                                BoxlessTrackRow(
                                    trackNumber = item.index + 1,
                                    track = track,
                                    isActive = isActive,
                                    isPlaying = state.isPlaying,
                                    ipodHighlighted = palette.isIpod && item.index == state.ipodFocusIndex,
                                    onClick = { viewModel.playTrackById(track.id, queueTrackIds = filteredTracks.map { it.id }) },
                                    onLongClick = { viewModel.openTrackActions(track.id) },
                                    onAddToQueue = { viewModel.addToQueue(track.id) },
                                    onEditTags = {
                                        val realIdx = state.tracks.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
                                        viewModel.openSheet(SheetType.TAGS, realIdx)
                                    },
                                    modifier = rowAnimModifier
                                )
                            }
                        }
                    }
                }
            } else {
                if (groupedEntries.isEmpty()) {
                    item(key = "empty_groups", contentType = "empty_msg") {
                        AnimatedSearchEmptyCard(
                            query = state.searchQuery,
                            isSearching = isSearching,
                            onReset = { viewModel.updateSearchQuery("") }
                        )
                    }
                } else {
                    itemsIndexed(
                        items = groupedEntries,
                        key = { _, entry -> "grp_${state.libraryView.name}_${entry.first}" },
                        contentType = { _, _ -> "group_row" }
                    ) { _, (groupName, items) ->
                        val formats = items.map { it.shortFormat }.distinct().joinToString(" · ")
                        val firstTrack = items.first()
                        Row(
                            modifier = Modifier
                                .animateItem(
                                    fadeInSpec = tween(220),
                                    fadeOutSpec = tween(160),
                                    placementSpec = spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                                )
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { viewModel.playTrackById(firstTrack.id, queueTrackIds = items.map { it.id }) }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkBox(
                                    artStyle = firstTrack.artStyle,
                                    track = firstTrack,
                                    cornerRadius = 11.dp,
                                    modifier = Modifier.size(42.dp)
                                )
                                Column {
                                    Text(groupName, style = font.style(12.5f, FontWeight.SemiBold, palette.textPrimary), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${items.size} tracks · $formats", style = font.style(11.5f, FontWeight.Normal, palette.textMuted), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            GlassPill(
                                onClick = { viewModel.playTrackById(firstTrack.id, queueTrackIds = items.map { it.id }) },
                                padding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("Play ›", style = font.style(10.5f, FontWeight.SemiBold, palette.textPrimary))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LivelyLibrarySearchBar(
    query: String,
    resultCount: Int,
    isFocused: Boolean,
    focusRequester: FocusRequester,
    onFocusChanged: (Boolean) -> Unit,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onSubmitSearch: () -> Unit
) {
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val isActive = isFocused || query.isNotEmpty()

    val containerScale by animateFloatAsState(
        targetValue = if (isFocused) 1.018f else 1.0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "search_bar_scale"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isFocused) 1.18f else if (query.isNotEmpty()) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "search_icon_scale"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isActive) palette.accentText else palette.textMuted,
        animationSpec = tween(220),
        label = "search_icon_tint"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused -> palette.accent.copy(alpha = 0.72f)
            query.isNotEmpty() -> palette.accent.copy(alpha = 0.45f)
            else -> Color.Transparent
        },
        animationSpec = tween(240),
        label = "search_border_color"
    )

    val shimmerProgress = if (isActive) {
        val inf = rememberInfiniteTransition(label = "search_shimmer")
        inf.animateFloat(
            initialValue = -0.35f,
            targetValue = 1.35f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "shimmer_x"
        ).value
    } else {
        -1f
    }

    val hints = remember {
        listOf(
            "Search songs, artists, albums...",
            "Try artist + title together...",
            "Filter by FLAC, WAV, MP3...",
            "Search your offline library..."
        )
    }
    var hintIndex by remember { mutableIntStateOf(0) }
    LaunchedEffect(query.isEmpty(), isFocused) {
        if (query.isEmpty() && !isFocused) {
            while (true) {
                delay(2800)
                hintIndex = (hintIndex + 1) % hints.size
            }
        }
    }

    @Composable
    fun SearchBarInnerContent() {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                Brush.radialGradient(
                                    listOf(palette.accent.copy(alpha = 0.28f), Color.Transparent)
                                ),
                                CircleShape
                            )
                    )
                }
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .size(16.dp)
                        .scale(iconScale)
                )
            }

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    val activeHint = when {
                        palette.isObsidianLux -> "Search sonic library..."
                        palette.isVlc -> "Search songs, artists, albums..."
                        palette.isAppleMusic -> "Try artist + title together..."
                        isFocused -> "Type title, artist, album, format..."
                        else -> hints[hintIndex]
                    }
                    AnimatedContent(
                        targetState = activeHint,
                        transitionSpec = {
                            (slideInVertically { it / 2 } + fadeIn(tween(220)))
                                .togetherWith(slideOutVertically { -it / 2 } + fadeOut(tween(180)))
                        },
                        label = "search_hint_cycle"
                    ) { labelText ->
                        Text(
                            text = labelText,
                            style = font.style(12.5f, FontWeight.Normal, palette.textMuted),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = font.style(12.5f, FontWeight.Medium, palette.textPrimary),
                    cursorBrush = SolidColor(palette.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .onFocusChanged { onFocusChanged(it.isFocused) }
                )
            }

            AnimatedVisibility(
                visible = query.isNotEmpty(),
                enter = scaleIn(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
                ) + fadeIn(tween(180)),
                exit = scaleOut(tween(140)) + fadeOut(tween(120))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.accent.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        AnimatedContent(
                            targetState = resultCount,
                            transitionSpec = {
                                (slideInVertically { -it / 2 } + fadeIn(tween(150)))
                                    .togetherWith(slideOutVertically { it / 2 } + fadeOut(tween(120)))
                            },
                            label = "search_badge_count"
                        ) { count ->
                            Text(
                                text = "$count",
                                style = font.style(10.5f, FontWeight.Bold, palette.accentText, mono = true)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(
                                if (palette.isDark) Color.White.copy(alpha = 0.14f)
                                else Color(0xFF0F172A).copy(alpha = 0.08f)
                            )
                            .clickable(onClick = onClear),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = palette.textPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }

    val searchContainerCorner = if (palette.isAppleMusic) 10.dp else 999.dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .scale(containerScale)
            .clip(RoundedCornerShape(searchContainerCorner))
            .then(
                if (borderColor.alpha > 0.01f) {
                    Modifier.border(1.2.dp, borderColor, RoundedCornerShape(searchContainerCorner))
                } else {
                    Modifier
                }
            )
    ) {
        if (palette.isVlc || palette.isAppleMusic || palette.isObsidianLux) {
            val obsSpecularBorder = if (palette.isObsidianLux && !isActive) {
                Brush.verticalGradient(
                    listOf(
                        if (palette.isDark) Color.White.copy(alpha = 0.20f) else Color(0x22000000),
                        if (palette.isDark) Color.White.copy(alpha = 0.05f) else Color(0x0D000000)
                    )
                )
            } else {
                null
            }
            val flatSearchBrush = when {
                palette.isObsidianLux && palette.isDark -> Brush.verticalGradient(listOf(Color(0xFF1F1F21), Color(0xFF141416)))
                palette.isObsidianLux -> Brush.verticalGradient(listOf(Color.White, Color(0xFFF6F4EE)))
                palette.isAppleMusic -> Brush.verticalGradient(
                    if (palette.isDark) listOf(Color(0xFF1C1C1E), Color(0xFF1C1C1E))
                    else listOf(Color(0xFFF2F2F7), Color(0xFFF2F2F7))
                )
                palette.isDark -> Brush.verticalGradient(listOf(Color(0xFF232326), Color(0xFF232326)))
                else -> Brush.verticalGradient(listOf(Color(0xFFF1F3F4), Color(0xFFF1F3F4)))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (palette.isAppleMusic) 44.dp else 46.dp)
                    .clip(RoundedCornerShape(searchContainerCorner))
                    .background(flatSearchBrush, RoundedCornerShape(searchContainerCorner))
                    .then(
                        if (obsSpecularBorder != null) {
                            Modifier.border(1.dp, obsSpecularBorder, RoundedCornerShape(searchContainerCorner))
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 14.dp)
            ) {
                SearchBarInnerContent()
            }
        } else {
            GlassSurface(
                cornerRadius = 999.dp,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .then(
                        if (isActive && shimmerProgress >= -0.35f) {
                            Modifier.drawWithContent {
                                drawContent()
                                val x = shimmerProgress * size.width
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            palette.accent.copy(alpha = 0.14f),
                                            Color.White.copy(alpha = 0.12f),
                                            Color.Transparent
                                        ),
                                        start = Offset(x - size.height * 1.4f, 0f),
                                        end = Offset(x + size.height * 1.4f, size.height)
                                    )
                                )
                            }
                        } else {
                            Modifier
                        }
                    )
            ) {
                SearchBarInnerContent()
            }
        }
    }
}

@Composable
private fun AnimatedSearchEmptyCard(
    query: String,
    isSearching: Boolean,
    onReset: () -> Unit
) {
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val inf = rememberInfiniteTransition(label = "empty_search_pulse")
    val pulseScale by inf.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "empty_icon_pulse"
    )

    GlassSurface(
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(palette.accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = null,
                    tint = palette.accentText,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = if (isSearching) "No matching tracks for \"${query.trim()}\"" else "No matching local files.",
                style = font.style(12.5f, FontWeight.SemiBold, palette.textPrimary),
                textAlign = TextAlign.Center
            )
            if (isSearching) {
                GlassPill(
                    onClick = onReset,
                    active = true,
                    padding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Reset Search", style = font.style(11.5f, FontWeight.SemiBold, palette.activePillContent))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecentlyPlayedCoverflow(
    tracks: List<Track>,
    onPlayTrack: (Track) -> Unit,
    onLongPressTrack: (Track) -> Unit
) {
    if (tracks.isEmpty()) return
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val count = tracks.size
    val totalPages = if (count > 1) Int.MAX_VALUE else 1
    val startPage = remember(count) {
        if (count > 1) {
            val mid = Int.MAX_VALUE / 2
            mid - (mid % count) + (if (count >= 3) 1 else 0)
        } else 0
    }
    val pagerState = rememberPagerState(initialPage = startPage, pageCount = { totalPages })
    val activeIdx = pagerState.currentPage % count

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (palette.isAppleMusic) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Recently Played",
                    style = font.style(17f, FontWeight.Bold, palette.textPrimary)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = palette.textMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Text(
                text = "RECENTLY PLAYED",
                style = font.style(11.5f, FontWeight.SemiBold, palette.textMuted).let {
                    if (palette.isObsidianLux) it.copy(letterSpacing = 1.8.sp) else it
                }
            )
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val cardSize = if (palette.isObsidianLux) {
                (maxWidth * 0.50f).coerceIn(184.dp, 200.dp)
            } else {
                (maxWidth * 0.44f).coerceIn(142.dp, 188.dp)
            }
            val sidePad = ((maxWidth - cardSize) / 2f).coerceAtLeast(60.dp)

            // Flowing 3D golden-green harmonic wave mesh aura behind center card (Obsidian Gold)
            if (palette.isObsidianLux) {
                val focusedTrack = tracks.getOrNull(activeIdx)
                val reactiveTint = focusedTrack?.primaryColor ?: Color(0xFFD4AF37)
                ObsidianHarmonicWaveAura(
                    reactiveColor = reactiveTint,
                    isDark = palette.isDark,
                    modifier = Modifier.size(cardSize * 1.56f)
                )
            } else if (palette.isLiquidShell) {
                // Ambient glass glow behind center card (Liquid Shell only)
                Box(
                    modifier = Modifier
                        .size(cardSize * 1.25f)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    palette.accent.copy(alpha = if (palette.isDark) 0.28f else 0.16f),
                                    palette.accentSecondary.copy(alpha = 0.08f),
                                    Color.Transparent
                                )
                            ),
                            CircleShape
                        )
                )
            }

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 2,
                contentPadding = PaddingValues(horizontal = sidePad),
                pageSpacing = if (palette.isObsidianLux) (-16).dp else (-10).dp,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                val track = tracks[page % count]
                val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                val absOffset = rawOffset.absoluteValue
                val cardScale = lerp(1.0f, if (palette.isObsidianLux) 0.80f else 0.76f, absOffset.coerceIn(0f, 1.4f))
                val cardAlpha = lerp(1.0f, if (palette.isObsidianLux) 0.68f else 0.56f, absOffset.coerceIn(0f, 1.5f))
                val tiltDeg = (-rawOffset * 26f).coerceIn(-36f, 36f)
                val isCenter = absOffset < 0.35f
                val cardCorner = when {
                    palette.isObsidianLux -> 16.dp
                    palette.isAppleMusic || palette.isVlc -> 12.dp
                    else -> 24.dp
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .zIndex(10f - absOffset)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            rotationY = tiltDeg
                            alpha = cardAlpha
                            cameraDistance = 12f * density
                        }
                ) {
                    // Main Album Card inside Bezel
                    Box(
                        modifier = Modifier
                            .size(cardSize)
                            .clip(RoundedCornerShape(cardCorner))
                            .border(
                                width = when {
                                    palette.isObsidianLux && isCenter -> 1.2.dp
                                    isCenter && !palette.isAppleMusic -> 1.5.dp
                                    else -> 0.8.dp
                                },
                                color = when {
                                    palette.isObsidianLux && isCenter -> Color(0xFFD4AF37).copy(alpha = 0.55f)
                                    palette.isObsidianLux -> Color.White.copy(alpha = 0.10f)
                                    palette.isAppleMusic -> Color.White.copy(alpha = 0.12f)
                                    isCenter -> Color.White.copy(alpha = 0.55f)
                                    else -> palette.surfaceBorder
                                },
                                shape = RoundedCornerShape(cardCorner)
                            )
                            .combinedClickable(
                                onClick = {
                                    if (pagerState.currentPage == page) {
                                        onPlayTrack(track)
                                    } else {
                                        scope.launch { pagerState.animateScrollToPage(page) }
                                    }
                                },
                                onLongClick = { onLongPressTrack(track) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ArtworkBox(
                            artStyle = track.artStyle,
                            track = track,
                            highRes = isCenter,
                            cornerRadius = cardCorner,
                            showPlayIcon = false,
                            showBorder = false,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Soft dark vignette on angled side cards in Obsidian Lux
                        if (palette.isObsidianLux && !isCenter) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f))
                                        )
                                    )
                            )
                        }
                        // Curved top specular sheen on bezel
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(cardSize * 0.30f)
                                .align(Alignment.TopCenter)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color.White.copy(alpha = if (isCenter) 0.22f else 0.12f), Color.Transparent)
                                    )
                                )
                        )
                        // Faint circular play icon overlay on center card
                        if (isCenter) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = if (palette.isObsidianLux) 0.16f else 0.20f), CircleShape)
                                    .border(1.1.dp, Color.White.copy(alpha = if (palette.isObsidianLux) 0.42f else 0.65f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    // True alpha fade-away mirror reflection (Liquid Shell)
                    if (!palette.isObsidianLux) {
                        Box(
                            modifier = Modifier
                                .width(cardSize)
                                .height(26.dp)
                                .graphicsLayer {
                                    compositingStrategy = CompositingStrategy.Offscreen
                                }
                                .drawWithContent {
                                    drawContent()
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = if (isCenter) 0.40f else 0.20f),
                                                Color.Transparent
                                            )
                                        ),
                                        blendMode = BlendMode.DstIn
                                    )
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(cardSize)
                                    .graphicsLayer { scaleY = -1f }
                            ) {
                                ArtworkBox(
                                    artStyle = track.artStyle,
                                    track = track,
                                    cornerRadius = 20.dp,
                                    showBorder = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }

        // Focused track title + artist
        val focused = tracks.getOrNull(activeIdx)
        if (focused != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayTrack(focused) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = focused.title,
                    style = font.style(13.5f, FontWeight.Bold, palette.textPrimary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = focused.artist,
                    style = font.style(11.5f, FontWeight.Normal, palette.textMuted),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Carousel indicator dots
        if (!palette.isVlc) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dotCount = if (palette.isAppleMusic || palette.isObsidianLux) tracks.size.coerceAtMost(6) else tracks.size
                val activeDot = if ((palette.isAppleMusic || palette.isObsidianLux) && dotCount > 0) activeIdx % dotCount else activeIdx
                repeat(dotCount) { idx ->
                    val selected = idx == activeDot
                    Box(
                        modifier = Modifier
                            .padding(horizontal = if (palette.isAppleMusic) 4.dp else 3.dp)
                            .width(
                                when {
                                    palette.isAppleMusic -> 6.dp
                                    palette.isObsidianLux -> if (selected) 22.dp else 5.dp
                                    selected -> 18.dp
                                    else -> 5.dp
                                }
                            )
                            .height(if (palette.isAppleMusic) 6.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    palette.isAppleMusic && selected -> palette.textPrimary
                                    palette.isAppleMusic -> if (palette.isDark) Color(0xFF3A3A3C) else Color(0xFFC7C7CC)
                                    palette.isObsidianLux && selected -> if (palette.isDark) Color.White else Color(0xFF121214)
                                    palette.isObsidianLux -> if (palette.isDark) Color(0xFF3F3F46) else Color(0xFFD4D0C5)
                                    selected -> Color.White
                                    else -> Color.White.copy(alpha = 0.25f)
                                }
                            )
                            .clickable {
                                val delta = idx - activeDot
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + delta) }
                            }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoxlessTrackRow(
    trackNumber: Int,
    track: Track,
    isActive: Boolean,
    isPlaying: Boolean,
    ipodHighlighted: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAddToQueue: () -> Unit,
    onEditTags: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val metrics = LocalCorvixMetrics.current
    val useActiveBg = isActive || ipodHighlighted
    val rowBg = if (useActiveBg) palette.rowActiveBrush else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    val titleColor = when {
        palette.isIpod && useActiveBg -> Color.White
        isActive -> palette.accentText
        else -> palette.textPrimary
    }
    val subColor = if (palette.isIpod && useActiveBg) Color.White.copy(alpha = 0.88f) else palette.textMuted

    val rowCorner = when {
        palette.isObsidianLux -> 14.dp
        palette.isSonyEricsson -> 8.dp
        palette.isVlc -> 10.dp
        palette.isAppleMusic -> 12.dp
        else -> 18.dp
    }
    val rowShape = RoundedCornerShape(rowCorner)
    val rowModifier = if (palette.isObsidianLux) {
        val gold = Color(0xFFD4AF37)
        val goldBright = Color(0xFFF3D572)
        val obsBgBrush = if (isActive) {
            if (palette.isDark) {
                Brush.horizontalGradient(
                    0f to Color(0xFF3A2A10),
                    0.35f to Color(0xFF281D0C),
                    0.75f to Color(0xFF2B1F0D),
                    1f to Color(0xFF422F11)
                )
            } else {
                Brush.horizontalGradient(listOf(gold.copy(alpha = 0.24f), gold.copy(alpha = 0.12f), gold.copy(alpha = 0.22f)))
            }
        } else {
            if (palette.isDark) {
                Brush.verticalGradient(listOf(Color(0xFF19191C), Color(0xFF131315)))
            } else {
                Brush.verticalGradient(listOf(Color.White, Color(0xFFF6F4EE)))
            }
        }
        val obsBorderBrush = if (isActive) {
            Brush.verticalGradient(listOf(goldBright.copy(alpha = 0.80f), gold.copy(alpha = 0.36f)))
        } else {
            Brush.verticalGradient(
                listOf(
                    if (palette.isDark) Color.White.copy(alpha = 0.15f) else Color(0x22000000),
                    if (palette.isDark) Color.White.copy(alpha = 0.03f) else Color(0x0A000000)
                )
            )
        }
        modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .then(
                if (isActive && palette.isDark) {
                    Modifier.drawBehind {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(gold.copy(alpha = 0.18f), Color.Transparent)
                            ),
                            cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx())
                        )
                    }
                } else Modifier
            )
            .clip(rowShape)
            .background(obsBgBrush, rowShape)
            .border(1.dp, obsBorderBrush, rowShape)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
    } else if (palette.isLiquidShell) {
        modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = rowShape,
                isDark = palette.isDark,
                isAmoled = palette.isAmoled,
                strong = isActive,
                elevation = 0.dp,
                brightRim = isActive,
                preset = palette.preset,
                accent = palette.accent,
                accentSecondary = palette.accentSecondary
            )
            .then(
                if (isActive) Modifier.background(palette.rowActiveBrush, rowShape)
                else Modifier
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
    } else if (palette.isAppleMusic) {
        modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 2.dp, vertical = 9.dp)
    } else {
        val activeBorder = when {
            isActive && palette.isVlc -> Color(0xFFFF8800)
            isActive && palette.isSonyEricsson -> palette.accent.copy(alpha = 0.55f)
            palette.isVlc -> palette.surfaceBorder
            else -> palette.surfaceBorder.copy(alpha = 0.75f)
        }
        val bgBrush = when {
            useActiveBg -> rowBg
            palette.isSonyEricsson || palette.isVlc -> palette.surfaceBrush
            else -> Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
        }
        modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(bgBrush, rowShape)
            .then(
                if (!palette.isIpod && !palette.isWinamp && (isActive || palette.isSonyEricsson || palette.isVlc)) {
                    Modifier.border(if (palette.isVlc) 1.dp else 0.8.dp, activeBorder, rowShape)
                } else {
                    Modifier
                }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 10.dp, vertical = 9.dp)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = rowModifier,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (palette.isSonyEricsson && isActive) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(34.dp)
                            .clip(CircleShape)
                            .background(palette.accent)
                    )
                }
                if (palette.isAppleMusic && isActive) {
                    Box(
                        modifier = Modifier.width(26.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        PlayingEqBars(
                            isPlaying = isPlaying,
                            barColor = Color(0xFFFA2D48)
                        )
                    }
                } else {
                    Text(
                        text = if (palette.isObsidianLux) trackNumber.toString().padStart(2, '0') else trackNumber.toString(),
                        style = font.style(11.5f, FontWeight.SemiBold, if (isActive) palette.accentText else palette.textMuted, mono = !palette.isAppleMusic),
                        modifier = Modifier.width(26.dp)
                    )
                }
                ArtworkBox(
                    artStyle = track.artStyle,
                    track = track,
                    cornerRadius = when {
                        palette.isObsidianLux -> 10.dp
                        palette.isSonyEricsson -> 6.dp
                        palette.isVlc || palette.isAppleMusic -> 8.dp
                        else -> 12.dp
                    },
                    showBorder = !palette.isAppleMusic,
                    modifier = Modifier
                        .size(if (palette.isObsidianLux) 46.dp else 48.dp)
                        .then(
                            if (palette.isAppleMusic) {
                                Modifier
                            } else {
                                Modifier.border(
                                    0.8.dp,
                                    if (isActive && !palette.isLiquidShell) palette.accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.25f),
                                    RoundedCornerShape(
                                        when {
                                            palette.isObsidianLux -> 10.dp
                                            palette.isSonyEricsson -> 6.dp
                                            palette.isVlc -> 8.dp
                                            else -> 12.dp
                                        }
                                    )
                                )
                            }
                        )
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = font.style(
                            sizeSp = if (palette.isAppleMusic) 14f else 13.5f,
                            weight = FontWeight.SemiBold,
                            color = if (palette.isObsidianLux && isActive) palette.textPrimary else titleColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val cleanFormat = track.formatLabel.removeSuffix(" · Offline").trim().ifBlank { track.shortFormat }
                    val qualityLabel = when {
                        palette.isAppleMusic -> track.artist
                        palette.isObsidianLux && isActive -> "${track.artist} · Lossless ${track.shortFormat}"
                        palette.isObsidianLux -> "${track.artist} · $cleanFormat"
                        else -> "${track.artist} · ${track.shortFormat}"
                    }
                    Text(
                        text = qualityLabel,
                        style = font.style(12f, FontWeight.Normal, subColor),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 6.dp)
            ) {
                if (isActive && !palette.isAppleMusic && !palette.isObsidianLux) {
                    PlayingEqBars(
                        isPlaying = isPlaying,
                        barColor = if (palette.isIpod) Color.White else palette.eqBarColor
                    )
                }
                when {
                    palette.isObsidianLux -> {
                        ObsidianTrackWaveform(
                            active = isActive,
                            isPlaying = isPlaying,
                            modifier = Modifier.size(width = if (isActive) 48.dp else 30.dp, height = 22.dp)
                        )
                    }
                    palette.isAppleMusic -> {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { onLongClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreHoriz,
                                contentDescription = "Track options",
                                tint = palette.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    palette.isVlc -> {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { onLongClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "Track options",
                                tint = palette.textMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    !metrics.isCompactWidth -> {
                        GlassPill(
                            onClick = onClick,
                            padding = PaddingValues(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(track.shortFormat, style = font.style(9.5f, FontWeight.SemiBold, palette.textPrimary, mono = true))
                        }
                    }
                }
            }
        }
        if (palette.isAppleMusic) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 36.dp)
                    .height(0.75.dp)
                    .background(palette.divider)
            )
        }
    }
}

@Composable
private fun VlcTrafficConeIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val orange = Color(0xFFFF8800)
        val darkOrange = Color(0xFFE67300)
        // Base platform
        val basePath = Path().apply {
            moveTo(w * 0.08f, h * 0.88f)
            lineTo(w * 0.92f, h * 0.88f)
            lineTo(w * 0.96f, h * 0.96f)
            lineTo(w * 0.04f, h * 0.96f)
            close()
        }
        drawPath(basePath, darkOrange)
        // Cone body
        val conePath = Path().apply {
            moveTo(w * 0.42f, h * 0.06f)
            lineTo(w * 0.58f, h * 0.06f)
            lineTo(w * 0.82f, h * 0.88f)
            lineTo(w * 0.18f, h * 0.88f)
            close()
        }
        drawPath(conePath, orange)
        // Upper white stripe
        val stripe1 = Path().apply {
            moveTo(w * 0.35f, h * 0.30f)
            lineTo(w * 0.65f, h * 0.30f)
            lineTo(w * 0.70f, h * 0.46f)
            lineTo(w * 0.30f, h * 0.46f)
            close()
        }
        drawPath(stripe1, Color.White)
        // Lower white stripe
        val stripe2 = Path().apply {
            moveTo(w * 0.26f, h * 0.60f)
            lineTo(w * 0.74f, h * 0.60f)
            lineTo(w * 0.78f, h * 0.75f)
            lineTo(w * 0.22f, h * 0.75f)
            close()
        }
        drawPath(stripe2, Color.White)
    }
}

@Composable
private fun ObsidianHarmonicWaveAura(
    reactiveColor: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "obsidian_harmonic_aura")
    val phase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "harmonic_phase"
    )
    val gold = Color(0xFFD4AF37)
    val champagne = Color(0xFFF3DE96)
    val sageGreen = Color(0xFFA7CB6E)
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseR = size.minDimension * 0.345f
        // Rich warm golden-green harmonic backlight glow behind center artwork
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    champagne.copy(alpha = if (isDark) 0.40f else 0.24f),
                    sageGreen.copy(alpha = if (isDark) 0.28f else 0.16f),
                    reactiveColor.copy(alpha = if (isDark) 0.14f else 0.08f),
                    Color.Transparent
                ),
                center = center,
                radius = size.minDimension * 0.50f
            ),
            radius = size.minDimension * 0.50f,
            center = center
        )

        // Multi-strand 3D woven harmonic wave mesh surrounding the center square art
        val filamentCount = 22
        val steps = 84
        for (f in 0 until filamentCount) {
            val t = f.toFloat() / (filamentCount - 1).coerceAtLeast(1)
            val path = Path()
            val radiusBias = baseR * (0.96f + 0.20f * t)
            val amp = baseR * (0.055f + 0.045f * sin(t * PI.toFloat()))
            val freq = if (f % 2 == 0) 4f else 6f
            val strandShift = f * 0.24f
            for (s in 0..steps) {
                val theta = (s.toFloat() / steps) * (2f * PI.toFloat())
                val lobe = sin(theta * freq + phase + strandShift) * 0.65f +
                    cos(theta * 3f - phase * 0.7f + strandShift * 0.6f) * 0.35f
                val r = radiusBias + amp * lobe
                val x = center.x + r * cos(theta)
                val y = center.y + r * sin(theta)
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            val strokeAlpha = (0.09f + 0.16f * sin(t * PI.toFloat())).coerceIn(0.08f, 0.28f)
            val strokeColor = when (f % 3) {
                0 -> champagne.copy(alpha = strokeAlpha)
                1 -> sageGreen.copy(alpha = strokeAlpha * 0.92f)
                else -> gold.copy(alpha = strokeAlpha * 0.85f)
            }
            drawPath(
                path = path,
                color = strokeColor,
                style = Stroke(width = 0.85.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun ObsidianTrackWaveform(
    active: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "obsidian_track_wave")
    val wavePhase by inf.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val palette = LocalCorvixPalette.current
    val gold = Color(0xFFD4AF37)
    val goldBright = Color(0xFFF6DF89)
    val inactiveColor = if (palette.isDark) Color(0xFF71717A) else Color(0xFF9CA3AF)
    Canvas(modifier = modifier) {
        if (active) {
            // Mirrored golden harmonic wave burst around luminous spine
            val filaments = 23
            val midY = size.height / 2f
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, goldBright.copy(alpha = 0.75f), goldBright, goldBright.copy(alpha = 0.75f), Color.Transparent)
                ),
                start = Offset(0f, midY),
                end = Offset(size.width, midY),
                strokeWidth = 1.dp.toPx()
            )
            for (i in 0 until filaments) {
                val u = i.toFloat() / (filaments - 1)
                val x = u * size.width
                val bell = sin(u * PI.toFloat()).let { it * it }
                val motion = if (isPlaying) 0.55f + 0.45f * sin(wavePhase * 1.4f + u * 6.5f) else 0.72f + 0.28f * sin(u * 9.5f)
                val halfH = (size.height * 0.48f * bell * motion).coerceAtLeast(0.8f)
                val alpha = (0.30f + 0.70f * bell).coerceIn(0.25f, 1f)
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(
                            gold.copy(alpha = alpha * 0.25f),
                            goldBright.copy(alpha = alpha),
                            gold.copy(alpha = alpha * 0.25f)
                        ),
                        startY = midY - halfH,
                        endY = midY + halfH
                    ),
                    start = Offset(x, midY - halfH),
                    end = Offset(x, midY + halfH),
                    strokeWidth = 1.15.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        } else {
            // Crisp minimal 9-bar symmetric gray acoustic glyph
            val bars = 9
            val barW = 1.5.dp.toPx()
            val gap = (size.width - bars * barW) / (bars - 1).coerceAtLeast(1)
            val heights = floatArrayOf(0.24f, 0.40f, 0.62f, 0.85f, 0.54f, 0.96f, 0.60f, 0.36f, 0.22f)
            for (i in 0 until bars) {
                val barH = size.height * 0.76f * heights[i]
                val x = i * (barW + gap)
                val y = (size.height - barH) / 2f
                drawRoundRect(
                    color = inactiveColor,
                    topLeft = Offset(x, y),
                    size = Size(barW, barH),
                    cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                )
            }
        }
    }
}

@Composable
private fun NeonMoodLibraryDashboard(
    state: CorvixUiState,
    viewModel: CorvixViewModel,
    modifier: Modifier = Modifier
) {
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val metrics = LocalCorvixMetrics.current
    val tracks = state.tracks
    val current = state.currentTrack
    val elapsedSec by viewModel.elapsedSecFlow.collectAsState()
    val dur = current.durationSec.coerceAtLeast(1)
    val frac = (elapsedSec.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
    val neon = Color(0xFFEAFF00)

    val moodGradient = remember(current.id) {
        when ((current.id % 4L).toInt()) {
            0 -> listOf(Color(0xFF7A121C), Color(0xFF3B080D), Color(0xFF140406)) // Crimson Mood
            1 -> listOf(Color(0xFF8C5327), Color(0xFF3D210D), Color(0xFF120904)) // Porcelain Amber
            2 -> listOf(Color(0xFF4A1D96), Color(0xFF240B52), Color(0xFF0E0521)) // Midnight Violet
            else -> listOf(Color(0xFF6B1D7A), Color(0xFF2D0A38), Color(0xFF120418)) // Electric Purple
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = metrics.dockBottomClearance
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Logo-Free Top Header & Greeting Row
        item(key = "nm_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1A1A1A))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        ArtworkBox(
                            artStyle = current.artStyle,
                            track = current,
                            cornerRadius = 18.dp,
                            showBorder = false,
                            showPlayIcon = false,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Hey, ", style = font.style(16f, FontWeight.Normal, Color(0xFF8E8E93)))
                        Text("Listener", style = font.style(16f, FontWeight.Medium, Color.White))
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF141414))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .clickable { viewModel.navigate(AppScreen.FOLDERS) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Search, "Search", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(neon)
                            .clickable { viewModel.navigate(AppScreen.PLAYLISTS) }
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Chart", style = font.style(13f, FontWeight.Bold, Color(0xFF050505)))
                    }
                }
            }
        }

        // 2. Hero Adaptive Player Card (32dp radius)
        item(key = "nm_hero") {
            val isLiked = current.id in state.likedTrackIds
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.radialGradient(moodGradient))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(32.dp))
                    .clickable { viewModel.navigate(AppScreen.NOW_PLAYING) }
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = current.artist,
                            style = font.style(13f, FontWeight.Normal, Color.White.copy(alpha = 0.72f)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = current.title,
                            style = font.style(18f, FontWeight.Medium, Color.White),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .clickable { viewModel.toggleLike() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isLiked) "♥" else "♡",
                            style = font.style(16f, FontWeight.Medium, if (isLiked) neon else Color.White)
                        )
                    }
                }

                // Custom Neon Progress Scrubber + dotted remaining track
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val midY = size.height / 2f
                            val thumbX = (size.width * frac).coerceIn(5.dp.toPx(), size.width - 5.dp.toPx())
                            drawLine(
                                color = neon,
                                start = Offset(0f, midY),
                                end = Offset(thumbX, midY),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            var dotX = thumbX + 6.dp.toPx()
                            while (dotX < size.width) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.25f),
                                    radius = 1.1.dp.toPx(),
                                    center = Offset(dotX, midY)
                                )
                                dotX += 5.dp.toPx()
                            }
                            drawCircle(
                                color = neon.copy(alpha = 0.35f),
                                radius = 9.dp.toPx(),
                                center = Offset(thumbX, midY)
                            )
                            drawCircle(
                                color = neon,
                                radius = 5.dp.toPx(),
                                center = Offset(thumbX, midY)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatSeconds(elapsedSec), style = font.style(11f, FontWeight.Normal, Color.White.copy(alpha = 0.72f), mono = true))
                        Text(formatSeconds(dur), style = font.style(11f, FontWeight.Normal, Color.White.copy(alpha = 0.72f), mono = true))
                    }
                }

                // Playback Controls Row: Shuffle (48dp), Play/Pause (88x52dp), Repeat (48dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .clickable { viewModel.toggleShuffle() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Shuffle,
                            "Shuffle",
                            tint = if (state.isShuffle) neon else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(88.dp)
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.36f))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                            .clickable { viewModel.togglePlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.isPlaying) "❚❚" else "▶",
                            style = font.style(16f, FontWeight.Bold, if (state.isPlaying) neon else Color.White)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                            .clickable { viewModel.cycleRepeat() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.SwapVert,
                            "Repeat",
                            tint = if (state.repeatMode != com.corvix.player.model.RepeatMode.OFF) neon else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 3. Horizontal Mood/Album Carousel (140x140dp, 26dp radius)
        item(key = "nm_carousel") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(tracks.take(10), key = { "nm_card_${it.id}" }) { item ->
                    val liked = item.id in state.likedTrackIds
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(26.dp))
                            .clickable { viewModel.playTrackById(item.id) }
                    ) {
                        ArtworkBox(
                            artStyle = item.artStyle,
                            track = item,
                            cornerRadius = 26.dp,
                            showBorder = false,
                            showPlayIcon = false,
                            modifier = Modifier.fillMaxSize()
                        )
                        Text(
                            text = if (liked) "♥" else "♡",
                            style = font.style(15f, FontWeight.Medium, if (liked) neon else Color.White),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                        )
                    }
                }
            }
        }

        // 4. Favourite Playlist Card (#121212, 28dp radius)
        item(key = "nm_fav_card") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF121212))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Favourite playlist", style = font.style(16f, FontWeight.Medium, Color.White))
                    Text("${state.likedTrackIds.size} Tracks", style = font.style(12f, FontWeight.Normal, Color(0xFF6E6E73)))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF1F1F1F))
                            .clickable { viewModel.navigate(AppScreen.PLAYLISTS) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text("Go to playlist", style = font.style(12.5f, FontWeight.Medium, Color.White))
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1F1F1F))
                            .clickable { viewModel.shuffleAll() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // 5. Tracklist Rows (#111111, 20dp radius, #EAFF00 active indicator)
        items(tracks.take(30), key = { "nm_row_${it.id}" }) { rowTrack ->
            val isActive = rowTrack.id == current.id
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF111111))
                    .border(1.dp, Color.White.copy(alpha = if (isActive) 0.16f else 0.06f), RoundedCornerShape(20.dp))
                    .clickable { viewModel.playTrackById(rowTrack.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(neon),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (state.isPlaying) "❚❚" else "▶",
                                style = font.style(11f, FontWeight.Bold, Color(0xFF050505))
                            )
                        }
                    } else {
                        ArtworkBox(
                            artStyle = rowTrack.artStyle,
                            track = rowTrack,
                            cornerRadius = 10.dp,
                            showBorder = false,
                            showPlayIcon = false,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = rowTrack.title,
                            style = font.style(13.5f, FontWeight.Medium, Color.White),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = rowTrack.artist,
                            style = font.style(11.5f, FontWeight.Normal, Color(0xFF8E8E93)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = rowTrack.durationFormatted,
                        style = font.style(11.5f, FontWeight.Normal, Color(0xFF8E8E93), mono = true)
                    )
                }
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac.coerceIn(0.05f, 1f))
                            .height(2.dp)
                            .background(neon)
                    )
                }
            }
        }
    }
}
