package com.corvix.player.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.corvix.player.model.AppScreen
import com.corvix.player.model.Track
import androidx.compose.foundation.layout.widthIn
import com.corvix.player.ui.theme.LocalCorvixFont
import com.corvix.player.ui.theme.LocalCorvixMetrics
import com.corvix.player.ui.theme.LocalCorvixPalette
import com.corvix.player.ui.theme.liquidGlassLens
import com.corvix.player.ui.theme.liquidGlassSurface
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

private data class DockTab(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector
)

@Composable
fun FloatingGlassBottomDock(
    currentScreen: AppScreen,
    currentTrack: Track,
    isPlaying: Boolean,
    isShuffle: Boolean = false,
    onNavigate: (AppScreen) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevTrack: () -> Unit = {},
    onNextTrack: () -> Unit,
    onToggleShuffle: () -> Unit = {},
    onCloseMiniPlayer: () -> Unit = {},
    onSeekFraction: ((Float) -> Unit)? = null,
    onSearchTabClick: () -> Unit = { onNavigate(AppScreen.LIBRARY) },
    modifier: Modifier = Modifier,
    elapsedSecFlow: StateFlow<Int>? = null
) {
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val metrics = LocalCorvixMetrics.current
    val elapsedSec = elapsedSecFlow?.collectAsState()?.value ?: 0
    val progressFrac = (elapsedSec.toFloat() / currentTrack.durationSec.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    if (palette.isObsidianLux) {
        ObsidianLuxuryBottomDock(
            currentScreen = currentScreen,
            currentTrack = currentTrack,
            isPlaying = isPlaying,
            progressFrac = progressFrac,
            onNavigate = onNavigate,
            onTogglePlay = onTogglePlay,
            onPrevTrack = onPrevTrack,
            onNextTrack = onNextTrack,
            onSeekFraction = onSeekFraction,
            modifier = modifier
        )
        return
    }

    if (palette.isVlc) {
        var vlcMiniDismissed by remember(currentTrack.id) { mutableStateOf(false) }
        androidx.compose.runtime.LaunchedEffect(isPlaying) {
            if (isPlaying) vlcMiniDismissed = false
        }
        val vlcOrange = Color(0xFFFF8800)
        val vlcNavBg = if (palette.isDark) Color(0xFF141416) else Color.White
        val vlcMiniBg = if (palette.isDark) Color(0xFF1E1E20) else Color(0xFFF8F9FA)
        val vlcDivider = if (palette.isDark) Color(0xFF2E2E34) else Color(0xFFE0E0E0)
        val vlcTabs = remember {
            listOf(
                DockTab(AppScreen.LIBRARY, "Audio", Icons.Rounded.MusicNote),
                DockTab(AppScreen.FOLDERS, "Browse", Icons.Rounded.Folder),
                DockTab(AppScreen.PLAYLISTS, "Playlists", Icons.AutoMirrored.Rounded.QueueMusic),
                DockTab(AppScreen.SETTINGS, "More", Icons.Rounded.MoreHoriz)
            )
        }

        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(vlcNavBg)
        ) {
            if (currentTrack.id != 0L && !vlcMiniDismissed) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(vlcMiniBg)
                        .clickable { onNavigate(AppScreen.NOW_PLAYING) }
                ) {
                    // Thin 3dp VLC Orange Progress Bar along the top edge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(vlcDivider)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFrac)
                                .fillMaxHeight()
                                .background(vlcOrange)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ArtworkBox(
                            artStyle = currentTrack.artStyle,
                            track = currentTrack,
                            cornerRadius = 6.dp,
                            modifier = Modifier.size(42.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTrack.title,
                                style = font.style(13.5f, FontWeight.Bold, palette.textPrimary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentTrack.artist,
                                style = font.style(11.5f, FontWeight.Normal, palette.textMuted),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous track",
                                tint = palette.textPrimary,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onPrevTrack() }
                                    .padding(4.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(vlcOrange)
                                    .clickable { onTogglePlay() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or Pause",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next track",
                                tint = palette.textPrimary,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onNextTrack() }
                                    .padding(4.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close mini-player",
                                tint = palette.textMuted,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        vlcMiniDismissed = true
                                        onCloseMiniPlayer()
                                    }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }

            // Top divider line above VLC 4-tab bottom navigation bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(vlcDivider)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(vlcNavBg)
                    .navigationBarsPadding()
                    .height(58.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                vlcTabs.forEach { tab ->
                    val selected = tab.screen == currentScreen
                    val tint = if (selected) vlcOrange else palette.dockTabInactive
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onNavigate(tab.screen) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            maxLines = 1,
                            softWrap = false,
                            style = font.style(
                                sizeSp = 11f,
                                weight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint
                            )
                        )
                    }
                }
            }
        }
        return
    }

    if (palette.isAppleMusic) {
        val amCrimson = Color(0xFFFA2D48)
        val amBarBg = if (palette.isDark) Color(0xE81C1C1E) else Color(0xF0F9F9FB)
        val amMiniBg = if (palette.isDark) Color(0xEB1C1C1E) else Color(0xF5FFFFFF)
        val amDivider = if (palette.isDark) Color(0xFF2C2C2E) else Color(0xFFE5E5EA)

        Column(modifier = modifier.fillMaxWidth()) {
            // 5. Floating Glassmorphic Mini-Player Pill (14dp radius)
            if (currentTrack.id != 0L) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .height(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(amMiniBg)
                        .border(0.75.dp, amDivider, RoundedCornerShape(14.dp))
                        .clickable { onNavigate(AppScreen.NOW_PLAYING) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ArtworkBox(
                            artStyle = currentTrack.artStyle,
                            track = currentTrack,
                            cornerRadius = 8.dp,
                            modifier = Modifier.size(44.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTrack.title,
                                style = font.style(13.5f, FontWeight.SemiBold, palette.textPrimary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentTrack.artist,
                                style = font.style(11.5f, FontWeight.Normal, palette.textMuted),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = palette.textPrimary,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onTogglePlay() }
                                    .padding(3.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = "Next track",
                                tint = palette.textPrimary,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable { onNextTrack() }
                                    .padding(2.dp)
                            )
                        }
                    }
                }
            }

            // 6. Apple Music 4-Tab Translucent Bottom Navigation Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(amDivider)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(amBarBg)
                    .navigationBarsPadding()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val amTabs = listOf(
                    Triple("Listen Now", Icons.Rounded.PlayCircleFilled, currentScreen == AppScreen.NOW_PLAYING) to { onNavigate(AppScreen.NOW_PLAYING) },
                    Triple("Browse", Icons.Rounded.GridView, currentScreen == AppScreen.FOLDERS) to { onNavigate(AppScreen.FOLDERS) },
                    Triple("Library", Icons.Rounded.LibraryMusic, currentScreen == AppScreen.LIBRARY) to { onNavigate(AppScreen.LIBRARY) },
                    Triple("Search", Icons.Rounded.Search, false) to onSearchTabClick
                )
                amTabs.forEach { (tabMeta, action) ->
                    val (label, icon, selected) = tabMeta
                    val tint = if (selected) amCrimson else Color(0xFF8E8E93)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { action() },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            maxLines = 1,
                            softWrap = false,
                            style = font.style(
                                sizeSp = 10.5f,
                                weight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint
                            )
                        )
                    }
                }
            }
        }
        return
    }

    val tabs = remember {
        listOf(
            DockTab(AppScreen.LIBRARY, "Library", Icons.Rounded.LibraryMusic),
            DockTab(AppScreen.PLAYLISTS, "Playlists", Icons.AutoMirrored.Rounded.QueueMusic),
            DockTab(AppScreen.PROFILE, "Profile", Icons.Rounded.Person),
            DockTab(AppScreen.SETTINGS, "Settings", Icons.Rounded.Settings)
        )
    }
    val activeIdx = tabs.indexOfFirst { it.screen == currentScreen }.let { if (it >= 0) it else 0 }
    val frostBoost = ((palette.blurDp.value - 10f) / 38f).coerceIn(0f, 1f)

    val dockBackdrop = Color.Transparent

    Column(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = metrics.dockMaxWidth)
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = if (metrics.isShortHeight) 4.dp else 8.dp,
                bottom = if (metrics.isShortHeight) 16.dp else 22.dp
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Compact Half-Screen Floating Mini-Player + Nearby Shuffle Pill
        val miniShapeRadius = when {
            palette.isSonyEricsson -> 10.dp
            palette.isVlc -> 12.dp
            palette.isAppleMusic -> 16.dp
            else -> 22.dp
        }
        val miniShape = RoundedCornerShape(miniShapeRadius)
        val miniBgColor = when {
            palette.isSonyEricsson -> if (palette.isDark) Color(0xF2222631) else Color(0xF5ECEFF5)
            palette.isVlc -> if (palette.isDark) Color(0xF51E1E1E) else Color(0xFAFFFFFF)
            palette.isAppleMusic -> if (palette.isDark) Color(0xEE1C1C1E) else Color(0xF5FFFFFF)
            else -> if (palette.isDark) Color(0xD90B0E14) else Color(0xEDF4F7FC)
        }
        val miniModifier = if (palette.isLiquidShell) {
            Modifier
                .fillMaxWidth(0.54f)
                .height(54.dp)
                .background(color = miniBgColor, shape = miniShape)
                .liquidGlassSurface(
                    shape = miniShape,
                    isDark = palette.isDark,
                    isAmoled = palette.isAmoled,
                    strong = true,
                    frostBoost = frostBoost,
                    elevation = 16.dp,
                    brightRim = true,
                    preset = palette.preset,
                    accent = palette.accent,
                    accentSecondary = palette.accentSecondary
                )
                .liquidGlassLens(cornerRadius = miniShapeRadius)
                .clickable { onNavigate(AppScreen.NOW_PLAYING) }
        } else {
            Modifier
                .fillMaxWidth(0.54f)
                .height(54.dp)
                .clip(miniShape)
                .background(palette.surfaceStrongBrush, miniShape)
                .border(
                    width = if (palette.isSonyEricsson) 1.2.dp else palette.surfaceBorderWidth,
                    color = if (palette.isSonyEricsson) palette.accent.copy(alpha = 0.55f) else palette.surfaceStrongBorder,
                    shape = miniShape
                )
                .clickable { onNavigate(AppScreen.NOW_PLAYING) }
        }

        if (currentTrack.id != 0L) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(modifier = miniModifier) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        ArtworkBox(
                            artStyle = currentTrack.artStyle,
                            track = currentTrack,
                            cornerRadius = if (palette.isSonyEricsson) 6.dp else if (palette.isVlc) 8.dp else 10.dp,
                            modifier = Modifier.size(36.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentTrack.title,
                                style = font.style(12f, FontWeight.Bold, palette.textPrimary),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = currentTrack.artist,
                                style = font.style(10f, FontWeight.Normal, palette.textMuted),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(if (palette.isSonyEricsson || palette.isVlc) 2.5.dp else 2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (palette.isDark) Color.White.copy(alpha = 0.16f)
                                        else Color(0xFF0F172A).copy(alpha = 0.14f)
                                    )
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressFrac)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                palette.isAppleMusic || palette.isVlc || palette.isSonyEricsson -> palette.accent
                                                palette.isDark -> Color.White.copy(alpha = 0.90f)
                                                else -> Color(0xFF0F172A)
                                            }
                                        )
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = if (palette.isVlc || palette.isSonyEricsson) palette.accent else palette.textPrimary,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable { onTogglePlay() }
                                    .padding(2.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = "Next track",
                                tint = palette.textPrimary,
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable { onNextTrack() }
                                    .padding(2.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .height(54.dp)
                        .clip(miniShape)
                        .background(
                            color = miniBgColor,
                            shape = miniShape
                        )
                ) {
                    GlassPill(
                        onClick = onToggleShuffle,
                        active = isShuffle,
                        shape = miniShape,
                        modifier = Modifier.height(54.dp),
                        padding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Toggle Shuffle",
                            tint = if (isShuffle) palette.activePillContent else palette.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isShuffle) "Shuffled" else "Shuffle",
                            style = font.style(
                                12f,
                                FontWeight.SemiBold,
                                if (isShuffle) palette.activePillContent else palette.textPrimary
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Translucent 64dp 4-Tab Dock (Liquid Glass pill or skin-matched dock bar)
        val dockHeight = (64f * metrics.scale).coerceIn(58f, 68f).dp
        val dockRadius = when {
            palette.isSonyEricsson -> 14.dp
            palette.isVlc -> 16.dp
            palette.isAppleMusic -> 26.dp
            else -> 999.dp
        }
        val dockShape = RoundedCornerShape(dockRadius)
        val dockModifier = if (palette.isLiquidShell) {
            Modifier
                .fillMaxWidth()
                .height(dockHeight)
                .background(
                    color = if (palette.isDark) Color(0xD90B0E14) else Color(0xEDF4F7FC),
                    shape = CircleShape
                )
                .liquidGlassSurface(
                    shape = CircleShape,
                    isDark = palette.isDark,
                    isAmoled = palette.isAmoled,
                    strong = true,
                    frostBoost = frostBoost,
                    elevation = 16.dp,
                    brightRim = true,
                    preset = palette.preset,
                    accent = palette.accent,
                    accentSecondary = palette.accentSecondary
                )
                .liquidGlassLens(cornerRadius = 999.dp)
                .padding(5.dp)
        } else {
            Modifier
                .fillMaxWidth()
                .height(dockHeight)
                .clip(dockShape)
                .background(palette.surfaceStrongBrush, dockShape)
                .border(
                    width = if (palette.isSonyEricsson) 1.2.dp else palette.surfaceBorderWidth,
                    color = if (palette.isSonyEricsson) palette.surfaceHighlight.copy(alpha = 0.25f) else palette.surfaceStrongBorder,
                    shape = dockShape
                )
                .padding(5.dp)
        }
        val activeCapsuleShape = RoundedCornerShape(
            when {
                palette.isSonyEricsson -> 10.dp
                palette.isVlc -> 12.dp
                palette.isAppleMusic -> 22.dp
                else -> 999.dp
            }
        )
        BoxWithConstraints(modifier = dockModifier) {
            val tabWidth = maxWidth / 4f
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * activeIdx,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                label = "dock_lens"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp)
                    .clip(activeCapsuleShape)
                    .background(
                        when {
                            palette.isAppleMusic -> Brush.verticalGradient(
                                listOf(palette.accent.copy(alpha = 0.22f), palette.accent.copy(alpha = 0.14f))
                            )
                            palette.isVlc -> Brush.verticalGradient(
                                listOf(palette.accent.copy(alpha = 0.24f), palette.accent.copy(alpha = 0.16f))
                            )
                            palette.isSonyEricsson -> Brush.verticalGradient(
                                listOf(palette.accent.copy(alpha = 0.30f), palette.accentSecondary.copy(alpha = 0.16f))
                            )
                            else -> Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = if (palette.isDark) 0.24f else 0.96f),
                                    Color.White.copy(alpha = if (palette.isDark) 0.12f else 0.80f)
                                )
                            )
                        },
                        activeCapsuleShape
                    )
                    .border(
                        1.1.dp,
                        when {
                            palette.isAppleMusic || palette.isVlc || palette.isSonyEricsson ->
                                Brush.verticalGradient(listOf(palette.accent.copy(alpha = 0.75f), palette.accent.copy(alpha = 0.25f)))
                            else -> Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.16f))
                            )
                        },
                        activeCapsuleShape
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { tab ->
                    val selected = tab.screen == currentScreen
                    val tint = when {
                        selected && (palette.isAppleMusic || palette.isVlc || palette.isSonyEricsson) -> palette.accent
                        selected -> if (palette.isDark) Color.White else Color(0xFF0F172A)
                        else -> if (palette.isDark) Color(0xFFCBD5E1) else Color(0xA60F172A)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(activeCapsuleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onNavigate(tab.screen) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = tab.label,
                            maxLines = 1,
                            softWrap = false,
                            style = font.style(
                                sizeSp = 10.5f,
                                weight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ObsidianLuxuryBottomDock(
    currentScreen: AppScreen,
    currentTrack: Track,
    isPlaying: Boolean,
    progressFrac: Float,
    onNavigate: (AppScreen) -> Unit,
    onTogglePlay: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onSeekFraction: ((Float) -> Unit)?,
    modifier: Modifier = Modifier
) {
    val palette = LocalCorvixPalette.current
    val font = LocalCorvixFont.current
    val metrics = LocalCorvixMetrics.current
    val gold = Color(0xFFD4AF37)
    val goldBright = Color(0xFFF3D572)
    val miniGlassBg = if (palette.isDark) Color(0xF518181B) else Color(0xF7FFFFFF)
    val dockGlassBg = if (palette.isDark) Color(0xF7141416) else Color(0xFAFFFFFF)
    val dockScrim = if (palette.isDark) {
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.22f to Color(0xCC0A0A0B),
            1f to Color(0xF70A0A0B)
        )
    } else {
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.22f to Color(0xCCF8F7F3),
            1f to Color(0xF7F8F7F3)
        )
    }
    val rimColor = if (palette.isDark) Color(0x1EFFFFFF) else Color(0x1F000000)

    val spinTransition = rememberInfiniteTransition(label = "obsidian_vinyl_spin")
    val spinDeg by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_angle"
    )

    val tabs = remember {
        listOf(
            DockTab(AppScreen.LIBRARY, "Library", Icons.Rounded.LibraryMusic),
            DockTab(AppScreen.PLAYLISTS, "Playlists", Icons.AutoMirrored.Rounded.QueueMusic),
            DockTab(AppScreen.FOLDERS, "Discover", Icons.Rounded.Explore),
            DockTab(AppScreen.PROFILE, "Acoustics", Icons.Rounded.GraphicEq),
            DockTab(AppScreen.SETTINGS, "Settings", Icons.Rounded.Settings)
        )
    }
    val activeIdx = tabs.indexOfFirst { it.screen == currentScreen }.let { if (it >= 0) it else 0 }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(dockScrim)
            .widthIn(max = metrics.dockMaxWidth)
            .navigationBarsPadding()
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = 6.dp,
                bottom = if (metrics.isShortHeight) 12.dp else 16.dp
            ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section 5: Floating Glassmorphic Mini-Player Capsule
        if (currentTrack.id != 0L) {
            val miniShape = RoundedCornerShape(999.dp)
            val miniGlassBrush = if (palette.isDark) {
                Brush.verticalGradient(
                    listOf(Color(0xF5232120), Color(0xF5161517), Color(0xFA121113))
                )
            } else {
                Brush.verticalGradient(listOf(Color(0xFCFFFFFF), Color(0xF7F5F2EA)))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(miniShape)
                    .background(miniGlassBrush, miniShape)
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                if (palette.isDark) Color.White.copy(alpha = 0.26f) else Color.White,
                                if (palette.isDark) Color(0xFFD4AF37).copy(alpha = 0.22f) else rimColor,
                                rimColor
                            )
                        ),
                        shape = miniShape
                    )
                    .clickable { onNavigate(AppScreen.NOW_PLAYING) }
                    .padding(horizontal = 11.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                // Circular spinning album art thumbnail (44x44)
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .rotate(if (isPlaying) spinDeg else 0f)
                        .clip(CircleShape)
                        .border(1.2.dp, gold.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    ArtworkBox(
                        artStyle = currentTrack.artStyle,
                        track = currentTrack,
                        cornerRadius = 22.dp,
                        showBorder = false,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Center title + artist + champagne-gold scrubber with glowing playhead dot
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = currentTrack.title,
                        style = font.style(13.5f, FontWeight.Bold, palette.textPrimary),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = currentTrack.artist,
                        style = font.style(11f, FontWeight.Normal, palette.textMuted),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    var scrubW by remember { mutableStateOf(1f) }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .onSizeChanged { scrubW = it.width.toFloat().coerceAtLeast(1f) }
                            .pointerInput(currentTrack.id) {
                                detectTapGestures { offset ->
                                    onSeekFraction?.invoke((offset.x / scrubW).coerceIn(0f, 1f))
                                }
                            }
                            .pointerInput(currentTrack.id) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    onSeekFraction?.invoke((change.position.x / scrubW).coerceIn(0f, 1f))
                                }
                            },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (palette.isDark) Color.White.copy(alpha = 0.14f)
                                    else Color(0xFF18181B).copy(alpha = 0.14f)
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progressFrac)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(Color(0xFFC5A059), goldBright)))
                            )
                        }
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val dotOffset = (maxWidth - 14.dp) * progressFrac
                            Box(
                                modifier = Modifier
                                    .offset(x = dotOffset)
                                    .size(14.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(goldBright.copy(alpha = 0.55f), Color.Transparent)
                                        ),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(goldBright)
                                        .border(1.dp, Color.White.copy(alpha = 0.90f), CircleShape)
                                )
                            }
                        }
                    }
                }

                // Right: Rewind <<, Pause/Play, Fast-Forward >>
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastRewind,
                        contentDescription = "Previous track",
                        tint = palette.textPrimary,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { onPrevTrack() }
                            .padding(4.dp)
                    )
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = palette.textPrimary,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { onTogglePlay() }
                            .padding(4.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = "Next track",
                        tint = palette.textPrimary,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { onNextTrack() }
                            .padding(4.dp)
                    )
                }
            }
        }

        // Section 6: 5-Tab Floating Glass Bottom Navigation Bar (30dp radius capsule)
        val dockShape = RoundedCornerShape(30.dp)
        val indicatorShape = RoundedCornerShape(26.dp)
        val dockHeight = (66f * metrics.scale).coerceIn(62f, 70f).dp
        val dockBrush = if (palette.isDark) {
            Brush.verticalGradient(listOf(Color(0xF51E1D1C), Color(0xF8131315)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFCFFFFFF), Color(0xF7F5F2EA)))
        }
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(dockHeight)
                .clip(dockShape)
                .background(dockBrush, dockShape)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (palette.isDark) Color.White.copy(alpha = 0.22f) else Color.White,
                            rimColor
                        )
                    ),
                    shape = dockShape
                )
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / 5f
            val indicatorOffset by animateDpAsState(
                targetValue = tabWidth * activeIdx,
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
                label = "obsidian_dock_spotlight"
            )

            // Warm gold-tinted radial spotlight pill behind active tab
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(tabWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 2.dp)
                    .clip(indicatorShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                goldBright.copy(alpha = if (palette.isDark) 0.34f else 0.24f),
                                gold.copy(alpha = if (palette.isDark) 0.16f else 0.12f),
                                Color.Transparent
                            )
                        ),
                        indicatorShape
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(goldBright.copy(alpha = 0.78f), gold.copy(alpha = 0.18f))
                        ),
                        indicatorShape
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { tab ->
                    val selected = tab.screen == currentScreen
                    val tint = if (selected) palette.dockTabActive else palette.dockTabInactive
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(indicatorShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onNavigate(tab.screen) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            maxLines = 1,
                            softWrap = false,
                            style = font.style(
                                sizeSp = 9.8f,
                                weight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClassicIpodWheel(
    wheelDegrees: Float,
    onStepWheel: (delta: Int, degreesDelta: Float) -> Unit,
    onMenuClick: () -> Unit,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onCenterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val font = LocalCorvixFont.current
    val metrics = LocalCorvixMetrics.current
    val wheelDp = metrics.ipodWheelSize
    val centerDp = wheelDp * 0.353f
    var wheelSizePx by remember { mutableStateOf(1f) }
    var lastAngle by remember { mutableStateOf(0f) }
    var accum by remember { mutableStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(wheelDp)
                .onSizeChanged { wheelSizePx = it.width.toFloat().coerceAtLeast(1f) }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xFFFFFFFF), Color(0xFFF6F7F9), Color(0xFFEBECEE))
                    ),
                    CircleShape
                )
                .border(1.dp, Color(0xFFB6BFC9), CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { start ->
                            val c = wheelSizePx / 2f
                            lastAngle = (atan2(start.y - c, start.x - c) * 180.0 / PI).toFloat()
                            accum = 0f
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val c = wheelSizePx / 2f
                            val angle = (atan2(change.position.y - c, change.position.x - c) * 180.0 / PI).toFloat()
                            var delta = angle - lastAngle
                            if (delta > 180f) delta -= 360f
                            if (delta < -180f) delta += 360f
                            lastAngle = angle
                            accum += delta
                            while (accum >= 18f) {
                                onStepWheel(1, 18f)
                                accum -= 18f
                            }
                            while (accum <= -18f) {
                                onStepWheel(-1, -18f)
                                accum += 18f
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Rotating subtle ring texture
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding((wheelDp.value * 0.05f).dp)
                    .rotate(wheelDegrees)
                    .clip(CircleShape)
                    .border(1.dp, Color(0x180F172A), CircleShape)
            )

            Text(
                text = "MENU",
                style = font.style(14f, FontWeight.Bold, Color(0xFF475569)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = (wheelDp.value * 0.07f).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onMenuClick() }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )

            Icon(
                imageVector = Icons.Rounded.FastRewind,
                contentDescription = "Previous",
                tint = Color(0xFF475569),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = (wheelDp.value * 0.075f).dp)
                    .size((wheelDp.value * 0.115f).coerceIn(24f, 34f).dp)
                    .clip(CircleShape)
                    .clickable { onPrevClick() }
            )

            Icon(
                imageVector = Icons.Rounded.FastForward,
                contentDescription = "Next",
                tint = Color(0xFF475569),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = (wheelDp.value * 0.075f).dp)
                    .size((wheelDp.value * 0.115f).coerceIn(24f, 34f).dp)
                    .clip(CircleShape)
                    .clickable { onNextClick() }
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = (wheelDp.value * 0.065f).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onPlayPauseClick() }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.PlayArrow, null, tint = Color(0xFF475569), modifier = Modifier.size((wheelDp.value * 0.085f).coerceIn(18f, 26f).dp))
                Icon(Icons.Rounded.Pause, null, tint = Color(0xFF475569), modifier = Modifier.size((wheelDp.value * 0.08f).coerceIn(17f, 24f).dp))
            }

            // Center Select Button
            Box(
                modifier = Modifier
                    .size(centerDp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFCBD5E1), Color(0xFFE2E8F0), Color(0xFFF8FAFC))
                        ),
                        CircleShape
                    )
                    .border(1.dp, Color(0xFF94A3B8), CircleShape)
                    .clickable { onCenterClick() }
            )
        }
    }
}
