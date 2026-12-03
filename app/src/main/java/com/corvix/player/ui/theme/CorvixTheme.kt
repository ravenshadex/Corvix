package com.corvix.player.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.corvix.player.model.AppSkin
import com.corvix.player.model.AppTypography
import com.corvix.player.model.ArtStyle
import com.corvix.player.model.GlassThemePreset
import com.corvix.player.model.GlassTone

@Immutable
data class CorvixPalette(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val isIpod: Boolean,
    val isWinamp: Boolean = false,
    val skin: AppSkin = AppSkin.LIQUID_SHELL,
    val preset: GlassThemePreset,
    val tone: GlassTone,
    val accent: Color,
    val accentSecondary: Color,
    val orbColors: List<Color>,
    val orbAlpha: Float,
    val backgroundBrush: Brush,
    val viewportBackground: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val accentText: Color,
    val divider: Color,
    val surfaceBrush: Brush,
    val surfaceBorder: Color,
    val surfaceBorderWidth: Dp,
    val surfaceHighlight: Color,
    val surfaceStrongBrush: Brush,
    val surfaceStrongBorder: Color,
    val pillBrush: Brush,
    val pillBorder: Color,
    val activePillBrush: Brush,
    val activePillBorder: Color,
    val activePillContent: Color,
    val rowActiveBrush: Brush,
    val dockCapsuleBrush: Brush,
    val dockCapsuleBorder: Color,
    val dockIndicatorBrush: Brush,
    val dockIndicatorBorder: Color,
    val dockTabInactive: Color,
    val dockTabActive: Color,
    val sliderTrack: Color,
    val eqBarColor: Color,
    val cornerCard: Dp,
    val blurDp: Dp
) {
    val isNeonMood: Boolean get() = skin == AppSkin.NEON_MOOD
    val isMureka: Boolean get() = skin == AppSkin.MUREKA_CRIMSON
    val isObsidianLux: Boolean get() = skin == AppSkin.OBSIDIAN_LUX
    val isLiquidShell: Boolean get() = skin == AppSkin.LIQUID_SHELL
    val isAppleMusic: Boolean get() = skin == AppSkin.APPLE_MUSIC
    val isVlc: Boolean get() = skin == AppSkin.VLC_PLAYER
    val isSonyEricsson: Boolean get() = skin == AppSkin.SONY_ERICSSON
    val isNokiaXpressMusic: Boolean get() = skin == AppSkin.NOKIA_XPRESSMUSIC
}

val LocalCorvixPalette = staticCompositionLocalOf<CorvixPalette> {
    error("LocalCorvixPalette not provided")
}

val LocalCorvixFont = staticCompositionLocalOf<CorvixTypographyTokens> {
    CorvixTypographyTokens.default()
}

val LocalCorvixMetrics = staticCompositionLocalOf {
    CorvixMetrics.fromViewport(390.dp, 844.dp)
}

@Immutable
data class CorvixMetrics(
    val widthDp: Dp,
    val heightDp: Dp,
    val scale: Float,
    val textScale: Float,
    val isCompactWidth: Boolean,
    val isWideOrLandscape: Boolean,
    val isShortHeight: Boolean,
    val horizontalPadding: Dp,
    val maxContentWidth: Dp,
    val dockMaxWidth: Dp,
    val dockBottomClearance: Dp,
    val artThumbSize: Dp,
    val ipodWheelSize: Dp
) {
    companion object {
        fun fromViewport(widthDp: Dp, heightDp: Dp): CorvixMetrics {
            val w = widthDp.value.coerceAtLeast(280f)
            val h = heightDp.value.coerceAtLeast(360f)
            val scale = (w / 355f).coerceIn(0.94f, 1.24f)
            val textScale = (w / 310f).coerceIn(1.12f, 1.32f)
            val isCompact = w < 340f
            val isWide = w >= 600f || w > h
            val isShort = h < 660f
            val hPad = when {
                w < 340f -> 12.dp
                w >= 600f -> 24.dp
                else -> 14.dp
            }
            val wheelDp = minOf(w * 0.74f, h * 0.36f).coerceIn(200f, 300f).dp
            return CorvixMetrics(
                widthDp = widthDp,
                heightDp = heightDp,
                scale = scale,
                textScale = textScale,
                isCompactWidth = isCompact,
                isWideOrLandscape = isWide,
                isShortHeight = isShort,
                horizontalPadding = hPad,
                maxContentWidth = 680.dp,
                dockMaxWidth = 560.dp,
                dockBottomClearance = (134f * scale + 12f).dp,
                artThumbSize = (46f * scale).coerceIn(40f, 54f).dp,
                ipodWheelSize = wheelDp
            )
        }
    }
}

@Immutable
data class CorvixTypographyTokens(
    val family: FontFamily,
    val weightBoost: FontWeight,
    val letterSpacingScale: Float,
    val sizeScale: Float = 1f
) {
    fun style(
        sizeSp: Float,
        weight: FontWeight = FontWeight.Normal,
        color: Color = Color.Unspecified,
        mono: Boolean = false
    ): TextStyle {
        val resolvedFamily = if (mono) FontFamily.Monospace else family
        val resolvedWeight = if (weightBoost == FontWeight.Light && weight == FontWeight.Normal) {
            FontWeight.Light
        } else {
            weight
        }
        return TextStyle(
            fontFamily = resolvedFamily,
            fontWeight = resolvedWeight,
            fontSize = (sizeSp * sizeScale).sp,
            color = color,
            letterSpacing = (0.25f * letterSpacingScale).sp
        )
    }

    companion object {
        fun default() = CorvixTypographyTokens(
            family = FontFamily.SansSerif,
            weightBoost = FontWeight.Normal,
            letterSpacingScale = 1f,
            sizeScale = 1f
        )
    }
}

fun resolveTypographyTokens(typography: AppTypography): CorvixTypographyTokens = when (typography) {
    AppTypography.SANS -> CorvixTypographyTokens(FontFamily.SansSerif, FontWeight.Normal, 1f)
    AppTypography.ROUNDED -> CorvixTypographyTokens(FontFamily.SansSerif, FontWeight.Medium, 1.15f)
    AppTypography.HUMANIST -> CorvixTypographyTokens(FontFamily.SansSerif, FontWeight.Normal, 1.3f)
    AppTypography.SERIF -> CorvixTypographyTokens(FontFamily.Serif, FontWeight.Normal, 1.0f)
    AppTypography.BOOK -> CorvixTypographyTokens(FontFamily.Serif, FontWeight.Medium, 1.15f)
    AppTypography.MONO -> CorvixTypographyTokens(FontFamily.Monospace, FontWeight.Normal, 0.85f)
    AppTypography.CONDENSED -> CorvixTypographyTokens(FontFamily.SansSerif, FontWeight.SemiBold, -0.45f)
    AppTypography.IPOD -> CorvixTypographyTokens(FontFamily.SansSerif, FontWeight.Medium, -0.25f)
    AppTypography.SLAB -> CorvixTypographyTokens(FontFamily.Serif, FontWeight.SemiBold, 1.4f)
    AppTypography.WIDE -> CorvixTypographyTokens(FontFamily.SansSerif, FontWeight.Medium, 1.85f)
    AppTypography.MINIMAL -> CorvixTypographyTokens(FontFamily.SansSerif, FontWeight.Light, 1.1f)
}

fun buildCorvixPalette(
    tone: GlassTone,
    preset: GlassThemePreset,
    skin: AppSkin = AppSkin.LIQUID_SHELL,
    adaptiveAlbumColor: Boolean,
    trackPrimary: Color,
    trackSecondary: Color,
    trackOrbs: List<Color>,
    blurIntensity: Float
): CorvixPalette {
    val isIpod = skin == AppSkin.CLASSIC_IPOD
    val isWinamp = skin == AppSkin.WINAMP_CLASSIC
    val isDark = if (isIpod) false else tone != GlassTone.LIGHT
    val isAmoled = !isIpod && tone == GlassTone.AMOLED

    val accent = if (isWinamp) Color(0xFF00FF00) else if (adaptiveAlbumColor) trackPrimary else Color(0xFF94A3B8)
    val accent2 = if (isWinamp) Color(0xFFD8B95B) else if (adaptiveAlbumColor) trackSecondary else Color(0xFF64748B)
    val orbs = if (adaptiveAlbumColor) trackOrbs else listOf(Color(0xFF64748B), Color(0xFF475569), Color(0xFF94A3B8))

    if (isWinamp) {
        val winampBg = when {
            isAmoled -> Color.Black
            isDark -> Color(0xFF090B12)
            else -> Color(0xFFE2E8F0)
        }
        val winampViewport = when {
            isAmoled -> Color(0xFF0B0C12)
            isDark -> Color(0xFF1D1F30)
            else -> Color(0xFFF1F5F9)
        }
        val winampCardTop = when {
            isAmoled -> Color(0xFF161824)
            isDark -> Color(0xFF282A3E)
            else -> Color(0xFFFFFFFF)
        }
        val winampCardBot = when {
            isAmoled -> Color(0xFF0D0E16)
            isDark -> Color(0xFF1D1F30)
            else -> Color(0xFFE2E8F0)
        }
        val winampBorder = if (isDark) Color(0xFF5B627B) else Color(0xFF94A3B8)
        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            isWinamp = true,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = if (isDark) Color(0xFF00FF00) else Color(0xFF0F766E),
            accentSecondary = if (isDark) Color(0xFFD8B95B) else Color(0xFF1D4ED8),
            orbColors = orbs,
            orbAlpha = 0f,
            backgroundBrush = Brush.verticalGradient(listOf(winampBg, winampBg)),
            viewportBackground = winampViewport,
            textPrimary = if (isDark) Color(0xFFFFFFFF) else Color(0xFF0F172A),
            textMuted = if (isDark) Color(0xFFA4ABC2) else Color(0xFF475569),
            accentText = if (isDark) Color(0xFF00E800) else Color(0xFF047857),
            divider = if (isDark) Color(0xFF3E4459) else Color(0xFFCBD5E1),
            surfaceBrush = Brush.verticalGradient(listOf(winampCardTop, winampCardBot)),
            surfaceBorder = winampBorder,
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = if (isDark) Color(0xFF636A84) else Color.White,
            surfaceStrongBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF2D3047), Color(0xFF1C1E2E))
                else listOf(Color.White, Color(0xFFDCE3ED))
            ),
            surfaceStrongBorder = if (isDark) Color(0xFFD8B95B) else Color(0xFF64748B),
            pillBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xFFE5E9F2), Color(0xFFAEB6C9))
                else listOf(Color.White, Color(0xFFDDE4EE))
            ),
            pillBorder = if (isDark) Color(0xFF3C4254) else Color(0xFF94A3B8),
            activePillBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF0000C0), Color(0xFF000090))
                else listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
            ),
            activePillBorder = if (isDark) Color(0xFFD8B95B) else Color(0xFF1E40AF),
            activePillContent = Color.White,
            rowActiveBrush = Brush.horizontalGradient(
                if (isDark) listOf(Color(0xFF0000C0), Color(0xFF0000C0))
                else listOf(Color(0xFF2563EB).copy(alpha = 0.16f), Color(0xFF1D4ED8).copy(alpha = 0.08f))
            ),
            dockCapsuleBrush = Brush.verticalGradient(listOf(winampCardTop, winampCardBot)),
            dockCapsuleBorder = winampBorder,
            dockIndicatorBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF0000C0), Color(0xFF000090))
                else listOf(Color(0xFF2563EB), Color(0xFF1D4ED8))
            ),
            dockIndicatorBorder = if (isDark) Color(0xFFD8B95B) else Color(0xFF1E40AF),
            dockTabInactive = if (isDark) Color(0xFFA4ABC2) else Color(0xFF475569),
            dockTabActive = if (isDark) Color(0xFF00FF00) else Color(0xFF1D4ED8),
            sliderTrack = if (isDark) Color(0xFF0D0F18) else Color(0xFFCBD5E1),
            eqBarColor = if (isDark) Color(0xFFE6D615) else Color(0xFF059669),
            cornerCard = 2.dp,
            blurDp = 0.dp
        )
    }

    if (isIpod) {
        val ipodBlue = Color(0xFF1D4ED8)
        val ipodBlueTop = Color(0xFF3B82F6)
        return CorvixPalette(
            isDark = false,
            isAmoled = false,
            isIpod = true,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = ipodBlueTop,
            accentSecondary = ipodBlue,
            orbColors = orbs,
            orbAlpha = 0f,
            backgroundBrush = Brush.linearGradient(
                listOf(Color(0xFFE7EAEF), Color(0xFFCDD3DD), Color(0xFFAEB6C4))
            ),
            viewportBackground = Color(0xFFF4F8FC),
            textPrimary = Color(0xFF0F172A),
            textMuted = Color(0xFF475569),
            accentText = ipodBlue,
            divider = Color(0xFFCBD5E1),
            surfaceBrush = Brush.verticalGradient(listOf(Color.White, Color.White)),
            surfaceBorder = Color(0xFFCBD5E1),
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = Color.White,
            surfaceStrongBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFF8FAFC))),
            surfaceStrongBorder = Color(0xFF94A3B8),
            pillBrush = Brush.verticalGradient(listOf(Color.White, Color.White)),
            pillBorder = Color(0xFFCBD5E1),
            activePillBrush = Brush.verticalGradient(listOf(ipodBlueTop, ipodBlue)),
            activePillBorder = Color(0xFF1E40AF),
            activePillContent = Color.White,
            rowActiveBrush = Brush.verticalGradient(listOf(ipodBlueTop, ipodBlue)),
            dockCapsuleBrush = Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0))),
            dockCapsuleBorder = Color(0xFF94A3B8),
            dockIndicatorBrush = Brush.verticalGradient(listOf(ipodBlueTop, ipodBlue)),
            dockIndicatorBorder = Color(0xFF1E40AF),
            dockTabInactive = Color(0xFF475569),
            dockTabActive = Color.White,
            sliderTrack = Color(0xFFCBD5E1),
            eqBarColor = ipodBlue,
            cornerCard = 8.dp,
            blurDp = 0.dp
        )
    }

    if (skin == AppSkin.NEON_MOOD) {
        val neonChartreuse = Color(0xFFEAFF00)
        val nmCanvas = if (isAmoled) Color.Black else if (isDark) Color(0xFF050505) else Color(0xFFF6F7F2)
        val nmCard = if (isAmoled) Color(0xFF0A0A0A) else if (isDark) Color(0xFF111111) else Color.White
        val nmSurface = if (isAmoled) Color(0xFF121212) else if (isDark) Color(0xFF1A1A1A) else Color(0xFFECEEE6)
        val nmBorder = if (isDark) Color(0x14FFFFFF) else Color(0x1F000000)
        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = neonChartreuse,
            accentSecondary = if (adaptiveAlbumColor) trackPrimary else Color(0xFF4A1D96),
            orbColors = listOf(Color(0xFF4A1D96), Color(0xFF7A121C), neonChartreuse),
            orbAlpha = if (isDark) 0.16f else 0.08f,
            backgroundBrush = Brush.verticalGradient(listOf(nmCanvas, nmCanvas)),
            viewportBackground = Color.Transparent,
            textPrimary = if (isDark) Color.White else Color(0xFF0A0A0C),
            textMuted = if (isDark) Color(0xFF8E8E93) else Color(0xFF606066),
            accentText = if (isDark) neonChartreuse else Color(0xFF657000),
            divider = nmBorder,
            surfaceBrush = Brush.verticalGradient(listOf(nmCard, nmCard)),
            surfaceBorder = nmBorder,
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = if (isDark) Color(0x1FFFFFFF) else Color.White,
            surfaceStrongBrush = Brush.verticalGradient(listOf(nmSurface, nmCard)),
            surfaceStrongBorder = nmBorder,
            pillBrush = Brush.verticalGradient(listOf(nmSurface, nmCard)),
            pillBorder = nmBorder,
            activePillBrush = Brush.verticalGradient(listOf(neonChartreuse, Color(0xFFD8EB00))),
            activePillBorder = neonChartreuse,
            activePillContent = Color(0xFF050505),
            rowActiveBrush = Brush.horizontalGradient(
                listOf(neonChartreuse.copy(alpha = 0.14f), Color.Transparent)
            ),
            dockCapsuleBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xF5141414), Color(0xFA0B0B0B))
                else listOf(Color(0xF7FFFFFF), Color(0xF2F3F4EE))
            ),
            dockCapsuleBorder = nmBorder,
            dockIndicatorBrush = Brush.verticalGradient(
                listOf(neonChartreuse.copy(alpha = 0.22f), neonChartreuse.copy(alpha = 0.08f))
            ),
            dockIndicatorBorder = neonChartreuse.copy(alpha = 0.65f),
            dockTabInactive = if (isDark) Color(0xFF8E8E93) else Color(0xFF6E6E73),
            dockTabActive = if (isDark) neonChartreuse else Color(0xFF050505),
            sliderTrack = if (isDark) Color(0xFF262628) else Color(0xFFDADCD4),
            eqBarColor = neonChartreuse,
            cornerCard = 28.dp,
            blurDp = 16.dp
        )
    }

    if (skin == AppSkin.MUREKA_CRIMSON) {
        val murekaCrimson = Color(0xFFE51D2E)
        val murekaAmber = Color(0xFFF59E0B)
        val murekaRose = Color(0xFFFF4D5A)
        val mkCanvas = when {
            isAmoled -> Color.Black
            isDark -> Color(0xFF0A0303)
            else -> Color(0xFFFBF5F5)
        }
        val mkCard = when {
            isAmoled -> Color(0xFF100606)
            isDark -> Color(0xFF180809)
            else -> Color.White
        }
        val mkSurface = when {
            isAmoled -> Color(0xFF16090A)
            isDark -> Color(0xFF220B0D)
            else -> Color(0xFFF6EBEB)
        }
        val mkBorder = if (isDark) Color(0x1FFFFFFF) else Color(0x1F18181B)
        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = murekaCrimson,
            accentSecondary = if (adaptiveAlbumColor) trackPrimary else murekaAmber,
            orbColors = listOf(murekaCrimson, murekaAmber, murekaRose),
            orbAlpha = if (isDark) 0.24f else 0.12f,
            backgroundBrush = Brush.verticalGradient(
                if (isAmoled) listOf(Color.Black, Color.Black)
                else if (isDark) listOf(Color(0xFF280608), Color(0xFF120405), mkCanvas)
                else listOf(Color(0xFFFFF5F5), mkCanvas)
            ),
            viewportBackground = Color.Transparent,
            textPrimary = if (isDark) Color(0xFFFDF7F7) else Color(0xFF180809),
            textMuted = if (isDark) Color(0xFFB39B9D) else Color(0xFF6B5355),
            accentText = if (isDark) Color(0xFFFF6B77) else Color(0xFFC81424),
            divider = mkBorder,
            surfaceBrush = Brush.verticalGradient(listOf(mkCard, mkCard)),
            surfaceBorder = mkBorder,
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = if (isDark) Color(0x28FFFFFF) else Color.White,
            surfaceStrongBrush = Brush.verticalGradient(listOf(mkSurface, mkCard)),
            surfaceStrongBorder = if (isDark) Color(0x26FFFFFF) else Color(0x28000000),
            pillBrush = Brush.verticalGradient(listOf(mkSurface, mkCard)),
            pillBorder = mkBorder,
            activePillBrush = Brush.verticalGradient(
                listOf(murekaCrimson.copy(alpha = 0.28f), murekaAmber.copy(alpha = 0.14f))
            ),
            activePillBorder = murekaCrimson,
            activePillContent = if (isDark) Color.White else Color(0xFF180809),
            rowActiveBrush = Brush.horizontalGradient(
                listOf(murekaCrimson.copy(alpha = 0.22f), murekaAmber.copy(alpha = 0.08f), Color.Transparent)
            ),
            dockCapsuleBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xF522090B), Color(0xFA120506))
                else listOf(Color(0xF7FFFFFF), Color(0xF5F8EEEE))
            ),
            dockCapsuleBorder = if (isDark) Color(0x26FFFFFF) else Color(0x1F000000),
            dockIndicatorBrush = Brush.verticalGradient(
                listOf(murekaCrimson.copy(alpha = 0.30f), murekaAmber.copy(alpha = 0.14f))
            ),
            dockIndicatorBorder = murekaCrimson.copy(alpha = 0.72f),
            dockTabInactive = if (isDark) Color(0xFFA38C8E) else Color(0xFF70585A),
            dockTabActive = if (isDark) Color.White else murekaCrimson,
            sliderTrack = if (isDark) Color(0xFF331416) else Color(0xFFE8D8D9),
            eqBarColor = murekaCrimson,
            cornerCard = 18.dp,
            blurDp = 22.dp
        )
    }

    if (skin == AppSkin.OBSIDIAN_LUX) {
        val champagneGold = Color(0xFFD4AF37)
        val antiqueGold = Color(0xFFC5A059)
        val emeraldHarmonic = Color(0xFF4ADE80)
        val obsCanvas = when {
            isAmoled -> Color.Black
            isDark -> Color(0xFF0A0A0B)
            else -> Color(0xFFF8F7F3)
        }
        val obsCard = when {
            isAmoled -> Color(0xFF0E0E10)
            isDark -> Color(0xFF141416)
            else -> Color.White
        }
        val obsSurface = when {
            isAmoled -> Color(0xFF121215)
            isDark -> Color(0xFF18181B)
            else -> Color(0xFFF1EDE4)
        }
        val obsBorder = if (isDark) Color(0x14FFFFFF) else Color(0x1F18181B)
        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = champagneGold,
            accentSecondary = if (adaptiveAlbumColor) trackPrimary else antiqueGold,
            orbColors = listOf(champagneGold, emeraldHarmonic, antiqueGold),
            orbAlpha = if (isDark) 0.14f else 0.08f,
            backgroundBrush = Brush.verticalGradient(listOf(obsCanvas, obsCanvas)),
            viewportBackground = Color.Transparent,
            textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF121214),
            textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF64646E),
            accentText = if (isDark) champagneGold else Color(0xFF9A7B16),
            divider = obsBorder,
            surfaceBrush = Brush.verticalGradient(listOf(obsCard, obsCard)),
            surfaceBorder = obsBorder,
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = if (isDark) Color(0x1FFFFFFF) else Color.White,
            surfaceStrongBrush = Brush.verticalGradient(listOf(obsSurface, obsCard)),
            surfaceStrongBorder = if (isDark) Color(0x1FFFFFFF) else Color(0x28000000),
            pillBrush = Brush.verticalGradient(listOf(obsSurface, Color(if (isDark) 0xFF161618 else 0xFFEAE5D9))),
            pillBorder = obsBorder,
            activePillBrush = Brush.verticalGradient(
                if (isDark) listOf(champagneGold.copy(alpha = 0.20f), antiqueGold.copy(alpha = 0.12f))
                else listOf(champagneGold.copy(alpha = 0.24f), antiqueGold.copy(alpha = 0.16f))
            ),
            activePillBorder = champagneGold,
            activePillContent = if (isDark) Color.White else Color(0xFF121214),
            rowActiveBrush = Brush.horizontalGradient(
                listOf(
                    champagneGold.copy(alpha = if (isDark) 0.18f else 0.14f),
                    antiqueGold.copy(alpha = if (isDark) 0.08f else 0.05f),
                    Color.Transparent
                )
            ),
            dockCapsuleBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xEB18181B), Color(0xE8111113))
                else listOf(Color(0xF5FFFFFF), Color(0xF0F4F1EA))
            ),
            dockCapsuleBorder = if (isDark) Color(0x22FFFFFF) else Color(0x1F000000),
            dockIndicatorBrush = Brush.verticalGradient(
                listOf(champagneGold.copy(alpha = 0.22f), antiqueGold.copy(alpha = 0.12f))
            ),
            dockIndicatorBorder = champagneGold.copy(alpha = 0.65f),
            dockTabInactive = if (isDark) Color(0xFF8E8E98) else Color(0xFF6B6B76),
            dockTabActive = if (isDark) champagneGold else Color(0xFF9A7B16),
            sliderTrack = if (isDark) Color(0xFF27272A) else Color(0xFFE4E0D5),
            eqBarColor = champagneGold,
            cornerCard = 14.dp,
            blurDp = 20.dp
        )
    }

    if (skin == AppSkin.APPLE_MUSIC) {
        val amCrimson = Color(0xFFFA2D48)
        val amRose = Color(0xFFFF375F)
        val amSoftPink = Color(0xFFFF6482)
        val amDarkBg = Color.Black
        val amLightBg = Color(0xFFF2F2F7)
        val amCardDark = Color(0xFF1C1C1E)
        val amCardLight = Color(0xFFFFFFFF)
        val amBorder = if (isDark) Color(0xFF2C2C2E) else Color(0x1F000000)

        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = amCrimson,
            accentSecondary = amRose,
            orbColors = listOf(amCrimson, amSoftPink, if (adaptiveAlbumColor) trackPrimary else amRose),
            orbAlpha = 0f,
            backgroundBrush = if (isDark) {
                Brush.verticalGradient(listOf(amDarkBg, amDarkBg))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFFFFFFF), amLightBg))
            },
            viewportBackground = Color.Transparent,
            textPrimary = if (isDark) Color.White else Color(0xFF000000),
            textMuted = if (isDark) Color(0xFF8E8E93) else Color(0xFF6E6E73),
            accentText = amCrimson,
            divider = if (isDark) Color(0xFF1C1C1E) else Color(0xFFE5E5EA),
            surfaceBrush = Brush.verticalGradient(
                listOf(
                    if (isDark) amCardDark else amCardLight,
                    if (isDark) amCardDark else amCardLight
                )
            ),
            surfaceBorder = amBorder,
            surfaceBorderWidth = 0.7.dp,
            surfaceHighlight = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White,
            surfaceStrongBrush = Brush.verticalGradient(
                listOf(
                    if (isDark) Color(0xFF1C1C1E) else Color.White,
                    if (isDark) Color(0xFF1C1C1E) else Color(0xFFF9F9FB)
                )
            ),
            surfaceStrongBorder = amCrimson.copy(alpha = 0.42f),
            pillBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF1C1C1E), Color(0xFF1C1C1E))
                else listOf(Color(0xFFE5E5EA), Color(0xFFE5E5EA))
            ),
            pillBorder = if (isDark) Color(0xFF2C2C2E) else Color(0x14000000),
            activePillBrush = Brush.linearGradient(listOf(amCrimson, amCrimson)),
            activePillBorder = amCrimson,
            activePillContent = Color.White,
            rowActiveBrush = Brush.horizontalGradient(
                listOf(amCrimson.copy(alpha = if (isDark) 0.14f else 0.10f), Color.Transparent)
            ),
            dockCapsuleBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xE61C1C1E), Color(0xE61C1C1E))
                else listOf(Color(0xEBFFFFFF), Color(0xEBF4F4F8))
            ),
            dockCapsuleBorder = if (isDark) Color(0xFF2C2C2E) else Color(0x1A000000),
            dockIndicatorBrush = Brush.linearGradient(
                listOf(amCrimson.copy(alpha = 0.20f), amRose.copy(alpha = 0.14f))
            ),
            dockIndicatorBorder = amCrimson.copy(alpha = 0.45f),
            dockTabInactive = Color(0xFF8E8E93),
            dockTabActive = amCrimson,
            sliderTrack = if (isDark) Color(0x3DFFFFFF) else Color(0x29000000),
            eqBarColor = amCrimson,
            cornerCard = 12.dp,
            blurDp = 0.dp
        )
    }

    if (skin == AppSkin.VLC_PLAYER) {
        val vlcOrange = Color(0xFFFF8800)
        val vlcAmber = Color(0xFFFFAB40)
        val vlcCanvas = when {
            isAmoled -> Color.Black
            isDark -> Color(0xFF121212)
            else -> Color.White
        }
        val vlcSurface = when {
            isAmoled -> Color(0xFF161616)
            isDark -> Color(0xFF1E1E1E)
            else -> Color.White
        }
        val vlcSurfaceElevated = when {
            isAmoled -> Color(0xFF1E1E1E)
            isDark -> Color(0xFF262629)
            else -> Color(0xFFF8F9FA)
        }
        val vlcBorder = if (isDark) Color(0xFF2E2E34) else Color(0xFFE0E0E0)

        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = vlcOrange,
            accentSecondary = vlcAmber,
            orbColors = listOf(vlcOrange, vlcAmber, vlcOrange),
            orbAlpha = 0f,
            backgroundBrush = Brush.verticalGradient(listOf(vlcCanvas, vlcCanvas)),
            viewportBackground = Color.Transparent,
            textPrimary = if (isDark) Color(0xFFF3F4F6) else Color(0xFF181A1F),
            textMuted = if (isDark) Color(0xFF9CA3AF) else Color(0xFF5F6368),
            accentText = vlcOrange,
            divider = vlcBorder,
            surfaceBrush = Brush.verticalGradient(listOf(vlcSurface, vlcSurface)),
            surfaceBorder = vlcBorder,
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = if (isDark) Color.White.copy(alpha = 0.06f) else Color.White,
            surfaceStrongBrush = Brush.verticalGradient(listOf(vlcSurfaceElevated, vlcSurfaceElevated)),
            surfaceStrongBorder = if (isDark) Color(0xFF3A3A40) else Color(0xFFE0E0E0),
            pillBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF2A2A2E), Color(0xFF2A2A2E))
                else listOf(Color(0xFFE8EAED), Color(0xFFE8EAED))
            ),
            pillBorder = if (isDark) Color(0xFF38383E) else Color(0xFFE0E0E0),
            activePillBrush = Brush.linearGradient(listOf(vlcOrange, vlcOrange)),
            activePillBorder = vlcOrange,
            activePillContent = Color.White,
            rowActiveBrush = Brush.horizontalGradient(
                listOf(
                    vlcOrange.copy(alpha = if (isDark) 0.16f else 0.09f),
                    vlcOrange.copy(alpha = if (isDark) 0.06f else 0.04f)
                )
            ),
            dockCapsuleBrush = Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF1A1A1D), Color(0xFF141416))
                else listOf(Color.White, Color.White)
            ),
            dockCapsuleBorder = vlcBorder,
            dockIndicatorBrush = Brush.linearGradient(
                listOf(vlcOrange.copy(alpha = 0.24f), vlcAmber.copy(alpha = 0.16f))
            ),
            dockIndicatorBorder = vlcOrange,
            dockTabInactive = if (isDark) Color(0xFF9CA3AF) else Color(0xFF5F6368),
            dockTabActive = vlcOrange,
            sliderTrack = if (isDark) Color(0xFF3A3A3A) else Color(0xFFE0E0E0),
            eqBarColor = vlcOrange,
            cornerCard = 12.dp,
            blurDp = 0.dp
        )
    }

    if (skin == AppSkin.SONY_ERICSSON) {
        val walkmanOrange = Color(0xFFFF6A00)
        val walkmanAmber = Color(0xFFFF9500)
        val seBgBrush = when {
            isAmoled -> Brush.verticalGradient(listOf(Color.Black, Color(0xFF090B10)))
            isDark -> Brush.verticalGradient(listOf(Color(0xFF1A1D24), Color(0xFF0E1117), Color(0xFF080A0E)))
            else -> Brush.verticalGradient(listOf(Color(0xFFE5E9F0), Color(0xFFCFD6E2)))
        }
        val seCardBrush = if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF262A36), Color(0xFF171A22)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFE2E8F0)))
        }
        val seBorder = if (isDark) Color(0xFF475066) else Color(0xFF94A3B8)

        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = walkmanOrange,
            accentSecondary = walkmanAmber,
            orbColors = listOf(walkmanOrange, walkmanAmber, walkmanOrange),
            orbAlpha = 0f,
            backgroundBrush = seBgBrush,
            viewportBackground = Color.Transparent,
            textPrimary = if (isDark) Color(0xFFF1F5F9) else Color(0xFF0F172A),
            textMuted = if (isDark) Color(0xFFA0AAC0) else Color(0xFF475569),
            accentText = if (isDark) walkmanAmber else Color(0xFFEA580C),
            divider = if (isDark) Color(0xFF2E3442) else Color(0xFFCBD5E1),
            surfaceBrush = seCardBrush,
            surfaceBorder = seBorder,
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = if (isDark) Color(0xFF64708C).copy(alpha = 0.55f) else Color.White,
            surfaceStrongBrush = if (isDark) {
                Brush.verticalGradient(listOf(Color(0xFF2F3545), Color(0xFF1B1F29)))
            } else {
                Brush.verticalGradient(listOf(Color.White, Color(0xFFDAE1EC)))
            },
            surfaceStrongBorder = walkmanOrange.copy(alpha = 0.72f),
            pillBrush = if (isDark) {
                Brush.verticalGradient(listOf(Color(0xFF323848), Color(0xFF1F2430)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFD5DCE8)))
            },
            pillBorder = seBorder,
            activePillBrush = Brush.verticalGradient(listOf(walkmanAmber, walkmanOrange)),
            activePillBorder = Color(0xFFFFB266),
            activePillContent = Color.White,
            rowActiveBrush = Brush.horizontalGradient(
                listOf(walkmanOrange.copy(alpha = if (isDark) 0.28f else 0.18f), Color(0xFF282E3B).copy(alpha = if (isDark) 0.35f else 0.08f), Color.Transparent)
            ),
            dockCapsuleBrush = if (isDark) {
                Brush.verticalGradient(listOf(Color(0xFF252A36), Color(0xFF13161D)))
            } else {
                Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color(0xFFCBD5E1)))
            },
            dockCapsuleBorder = if (isDark) Color(0xFF525B73) else Color(0xFF94A3B8),
            dockIndicatorBrush = Brush.verticalGradient(
                listOf(walkmanOrange.copy(alpha = 0.30f), walkmanAmber.copy(alpha = 0.14f))
            ),
            dockIndicatorBorder = walkmanOrange.copy(alpha = 0.85f),
            dockTabInactive = if (isDark) Color(0xFF9AA4BA) else Color(0xFF475569),
            dockTabActive = walkmanOrange,
            sliderTrack = if (isDark) Color(0xFF363C4D) else Color(0xFFCBD5E1),
            eqBarColor = walkmanOrange,
            cornerCard = 10.dp,
            blurDp = 0.dp
        )
    }

    if (skin == AppSkin.NOKIA_XPRESSMUSIC) {
        val xpressRed = Color(0xFFD91E2A)
        val xpressBrightRed = if (isDark) Color(0xFFE52430) else Color(0xFFC81925)
        val xpressDarkRed = Color(0xFF8E1118)
        val nokiaCanvas = when {
            isAmoled -> Color.Black
            isDark -> Color(0xFF121212)
            else -> Color(0xFFF3F4F6)
        }
        val nokiaBarTop = if (isDark) Color(0xFF262626) else Color(0xFFFFFFFF)
        val nokiaBarBot = if (isDark) Color(0xFF171717) else Color(0xFFE5E7EB)
        val nokiaSurfaceTop = if (isDark) Color(0xFF222222) else Color(0xFFFFFFFF)
        val nokiaSurfaceBot = if (isDark) Color(0xFF171717) else Color(0xFFEEF1F5)
        val nokiaBorder = if (isDark) Color(0xFF2A2A2A) else Color(0xFFD1D5DB)

        return CorvixPalette(
            isDark = isDark,
            isAmoled = isAmoled,
            isIpod = false,
            skin = skin,
            preset = preset,
            tone = tone,
            accent = xpressRed,
            accentSecondary = xpressBrightRed,
            orbColors = listOf(xpressRed, xpressBrightRed, xpressDarkRed),
            orbAlpha = 0f,
            backgroundBrush = Brush.verticalGradient(listOf(nokiaCanvas, nokiaCanvas)),
            viewportBackground = Color.Transparent,
            textPrimary = if (isDark) Color.White else Color(0xFF111827),
            textMuted = if (isDark) Color(0xFF9E9E9E) else Color(0xFF525B6C),
            accentText = xpressBrightRed,
            divider = nokiaBorder,
            surfaceBrush = Brush.verticalGradient(listOf(nokiaSurfaceTop, nokiaSurfaceBot)),
            surfaceBorder = nokiaBorder,
            surfaceBorderWidth = 1.dp,
            surfaceHighlight = if (isDark) Color(0xFF3A3A3A) else Color.White,
            surfaceStrongBrush = Brush.verticalGradient(listOf(nokiaBarTop, nokiaBarBot)),
            surfaceStrongBorder = xpressRed.copy(alpha = 0.65f),
            pillBrush = Brush.verticalGradient(listOf(nokiaBarTop, nokiaBarBot)),
            pillBorder = nokiaBorder,
            activePillBrush = Brush.verticalGradient(listOf(xpressRed, xpressDarkRed)),
            activePillBorder = Color(0xFFFF5A65),
            activePillContent = Color.White,
            rowActiveBrush = Brush.verticalGradient(listOf(xpressRed, xpressDarkRed)),
            dockCapsuleBrush = Brush.verticalGradient(listOf(nokiaBarTop, nokiaBarBot)),
            dockCapsuleBorder = nokiaBorder,
            dockIndicatorBrush = Brush.verticalGradient(listOf(xpressRed, xpressDarkRed)),
            dockIndicatorBorder = xpressBrightRed,
            dockTabInactive = if (isDark) Color(0xFF9E9E9E) else Color(0xFF525B6C),
            dockTabActive = xpressBrightRed,
            sliderTrack = if (isDark) Color(0xFF2A2A2A) else Color(0xFFD1D5DB),
            eqBarColor = xpressBrightRed,
            cornerCard = 8.dp,
            blurDp = 0.dp
        )
    }

    val textPrimary = if (isDark) Color(0xFFFFFFFF) else Color(0xFF0F172A)
    val textMuted = if (isDark) Color(0xFFCBD5E1) else Color(0xA60F172A)
    val accentText = if (isDark) accent else accent2
    val divider = if (isDark) Color(0x24FFFFFF) else Color(0x180F172A)

    val bgBrush = when {
        isAmoled -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
        preset == GlassThemePreset.SMOKE && isDark -> Brush.verticalGradient(listOf(Color(0xFF090C12), Color(0xFF090C12)))
        preset == GlassThemePreset.SAKURA && isDark -> Brush.verticalGradient(listOf(Color(0xFF331428), Color(0xFF160A14)))
        preset == GlassThemePreset.SAKURA && !isDark -> Brush.verticalGradient(listOf(Color(0xFFFCE7F3), Color(0xFFFFF7FA)))
        preset == GlassThemePreset.VELVET && isDark -> Brush.verticalGradient(listOf(Color(0xFF17163B), Color(0xFF08071A)))
        isDark -> Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.22f), Color(0xFF090C12)),
            center = Offset(500f, 0f),
            radius = 1250f
        )
        else -> Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.14f), Color(0xFFF8FBFF)),
            center = Offset(500f, 0f),
            radius = 1200f
        )
    }

    val surfaceBrush = when {
        isAmoled -> Brush.linearGradient(
            listOf(Color(0xFFE2E8F0).copy(alpha = 0.08f), Color(0xFF060609).copy(alpha = 0.85f))
        )
        preset == GlassThemePreset.FROST && isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.24f), accent.copy(alpha = 0.16f))
        )
        preset == GlassThemePreset.FROST && !isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.90f), accent.copy(alpha = 0.14f))
        )
        preset == GlassThemePreset.MERCURY && isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color(0xFF94A3B8).copy(alpha = 0.12f), accent.copy(alpha = 0.22f))
        )
        preset == GlassThemePreset.MERCURY && !isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.94f), Color(0xFFCBD5E1).copy(alpha = 0.55f), accent.copy(alpha = 0.22f))
        )
        preset == GlassThemePreset.AURORA && isDark -> Brush.linearGradient(
            listOf(accent.copy(alpha = 0.26f), accent2.copy(alpha = 0.22f), Color(0xFFEC4899).copy(alpha = 0.18f))
        )
        preset == GlassThemePreset.AURORA && !isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.86f), accent.copy(alpha = 0.14f), Color(0xFFF472B6).copy(alpha = 0.12f))
        )
        preset == GlassThemePreset.PRISM && isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.24f), accent.copy(alpha = 0.12f), Color.White.copy(alpha = 0.04f), accent2.copy(alpha = 0.18f))
        )
        preset == GlassThemePreset.PRISM && !isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.94f), accent.copy(alpha = 0.12f), Color.White.copy(alpha = 0.82f))
        )
        preset == GlassThemePreset.SMOKE && isDark -> Brush.linearGradient(
            listOf(Color(0xFF1E222A).copy(alpha = 0.78f), Color(0xFF0F1117).copy(alpha = 0.68f))
        )
        preset == GlassThemePreset.SMOKE && !isDark -> Brush.linearGradient(
            listOf(Color(0xFFF1F5F9).copy(alpha = 0.88f), Color(0xFFE2E8F0).copy(alpha = 0.78f))
        )
        preset == GlassThemePreset.SAKURA && isDark -> Brush.linearGradient(
            listOf(Color(0xFFFBCFE8).copy(alpha = 0.16f), Color(0xFFF472B6).copy(alpha = 0.08f))
        )
        preset == GlassThemePreset.SAKURA && !isDark -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.90f), Color(0xFFFCE7F3).copy(alpha = 0.68f))
        )
        preset == GlassThemePreset.VELVET && isDark -> Brush.linearGradient(
            listOf(Color(0xFF818CF8).copy(alpha = 0.18f), Color(0xFF1E1B4B).copy(alpha = 0.55f))
        )
        isDark -> Brush.linearGradient(
            listOf(accent.copy(alpha = 0.17f), Color.White.copy(alpha = 0.07f), accent2.copy(alpha = 0.12f))
        )
        else -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.68f), accent.copy(alpha = 0.09f))
        )
    }

    val surfaceStrongBrush = if (isAmoled) {
        Brush.linearGradient(listOf(accent.copy(alpha = 0.14f), Color(0xFF05070E).copy(alpha = 0.94f)))
    } else if (isDark) {
        Brush.linearGradient(
            listOf(accent.copy(alpha = 0.24f), Color(0xFF0C1220).copy(alpha = 0.78f), accent2.copy(alpha = 0.20f))
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.96f), Color.White.copy(alpha = 0.84f), accent.copy(alpha = 0.12f))
        )
    }

    val surfaceBorder = when {
        preset == GlassThemePreset.CYBER -> accent.copy(alpha = 0.72f)
        preset == GlassThemePreset.MERCURY && isDark -> Color.White.copy(alpha = 0.45f)
        preset == GlassThemePreset.MERCURY && !isDark -> Color.White
        preset == GlassThemePreset.SMOKE && isDark -> Color.White.copy(alpha = 0.14f)
        preset == GlassThemePreset.SMOKE && !isDark -> Color(0x1A0F172A)
        preset == GlassThemePreset.SAKURA && isDark -> Color(0xFFFBCFE8).copy(alpha = 0.34f)
        preset == GlassThemePreset.SAKURA && !isDark -> Color(0xFFF472B6).copy(alpha = 0.22f)
        preset == GlassThemePreset.VELVET && isDark -> Color(0xFFC7D2FE).copy(alpha = 0.28f)
        isDark -> accent.copy(alpha = 0.30f)
        else -> Color.White.copy(alpha = 0.96f)
    }

    val borderW = if (preset == GlassThemePreset.CYBER || preset == GlassThemePreset.MERCURY) 1.5.dp else 1.dp

    val orbAlpha = when {
        isAmoled -> 0.08f
        preset == GlassThemePreset.AURORA && isDark -> 0.25f
        preset == GlassThemePreset.AURORA && !isDark -> 0.20f
        isDark -> 0.22f
        else -> 0.14f
    }

    return CorvixPalette(
        isDark = isDark,
        isAmoled = isAmoled,
        isIpod = false,
        skin = skin,
        preset = preset,
        tone = tone,
        accent = accent,
        accentSecondary = accent2,
        orbColors = orbs,
        orbAlpha = orbAlpha,
        backgroundBrush = bgBrush,
        viewportBackground = Color.Transparent,
        textPrimary = textPrimary,
        textMuted = textMuted,
        accentText = accentText,
        divider = divider,
        surfaceBrush = surfaceBrush,
        surfaceBorder = surfaceBorder,
        surfaceBorderWidth = borderW,
        surfaceHighlight = if (isDark) Color.White.copy(alpha = 0.40f) else Color.White,
        surfaceStrongBrush = surfaceStrongBrush,
        surfaceStrongBorder = if (isDark) accent.copy(alpha = 0.45f) else Color.White,
        pillBrush = if (isDark) {
            Brush.linearGradient(listOf(accent.copy(alpha = 0.20f), Color.White.copy(alpha = 0.06f)))
        } else {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.92f), Color.White.copy(alpha = 0.72f)))
        },
        pillBorder = if (isDark) accent.copy(alpha = 0.32f) else Color(0x140F172A),
        activePillBrush = Brush.linearGradient(listOf(accent.copy(alpha = 0.90f), accent2.copy(alpha = 0.90f))),
        activePillBorder = Color.White.copy(alpha = 0.60f),
        activePillContent = Color.White,
        rowActiveBrush = if (isDark) {
            Brush.horizontalGradient(listOf(accent.copy(alpha = 0.22f), accent2.copy(alpha = 0.08f), Color.Transparent))
        } else {
            Brush.horizontalGradient(listOf(accent.copy(alpha = 0.14f), Color.White.copy(alpha = 0.72f), Color.Transparent))
        },
        dockCapsuleBrush = if (isDark) {
            Brush.linearGradient(
                listOf(
                    Color(0xE8141D32),
                    Color(0xEB0B101D),
                    Color(0xE8131B2E)
                )
            )
        } else {
            Brush.linearGradient(
                listOf(
                    Color(0xF0FFFFFF),
                    Color(0xEBF4F8FF),
                    Color(0xEBEDF4FF)
                )
            )
        },
        dockCapsuleBorder = if (isDark) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.94f),
        dockIndicatorBrush = if (isDark) {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.22f), accent.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f)))
        } else {
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.96f), accent.copy(alpha = 0.18f)))
        },
        dockIndicatorBorder = if (isDark) Color.White.copy(alpha = 0.36f) else Color.White,
        dockTabInactive = if (isDark) Color.White.copy(alpha = 0.90f) else Color(0xD60F172A),
        dockTabActive = if (isDark) accent else accent2,
        sliderTrack = if (isDark) Color.White.copy(alpha = 0.22f) else Color(0x3D787880),
        eqBarColor = accent,
        cornerCard = 24.dp,
        blurDp = blurIntensity.dp
    )
}

fun artBrushFor(style: ArtStyle): Brush = when (style) {
    ArtStyle.MIDNIGHT -> Brush.radialGradient(listOf(Color(0xFF38BDF8), Color(0xFF4338CA), Color(0xFF0F172A)))
    ArtStyle.AMBER -> Brush.radialGradient(listOf(Color(0xFFFBBF24), Color(0xFFEA580C), Color(0xFF29150B)))
    ArtStyle.EMERALD -> Brush.radialGradient(listOf(Color(0xFF34D399), Color(0xFF059669), Color(0xFF022C22)))
    ArtStyle.ROSE -> Brush.radialGradient(listOf(Color(0xFFFB7185), Color(0xFFBE185D), Color(0xFF240B18)))
    ArtStyle.VIOLET -> Brush.radialGradient(listOf(Color(0xFFC084FC), Color(0xFF6D28D9), Color(0xFF1E1B4B)))
    ArtStyle.GOLD -> Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFF0D9488), Color(0xFF042F2E)))
}

@Composable
fun ProvideCorvixTheme(
    palette: CorvixPalette,
    typography: AppTypography,
    metrics: CorvixMetrics = CorvixMetrics.fromViewport(390.dp, 844.dp),
    liquidGlassConfig: LiquidGlassConfig = LiquidGlassConfig(),
    content: @Composable () -> Unit
) {
    val tokens = if (palette.isNokiaXpressMusic) {
        CorvixTypographyTokens(
            family = FontFamily.SansSerif,
            weightBoost = FontWeight.Normal,
            letterSpacingScale = 1.25f,
            sizeScale = metrics.textScale
        )
    } else {
        resolveTypographyTokens(typography).copy(sizeScale = metrics.textScale)
    }
    CompositionLocalProvider(
        LocalCorvixPalette provides palette,
        LocalCorvixFont provides tokens,
        LocalCorvixMetrics provides metrics,
        LocalLiquidGlassConfig provides liquidGlassConfig,
        content = content
    )
}
