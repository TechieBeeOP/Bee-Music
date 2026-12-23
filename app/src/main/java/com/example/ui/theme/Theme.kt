package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeId
import com.example.data.model.BrightnessMode

val LocalBeeThemeSpec = staticCompositionLocalOf {
    buildThemeSpec(AppThemeId.DYNAMIC, isDark = true, amoled = false)
}
val LocalLiquidGlass = staticCompositionLocalOf { true }
val LocalAlbumTint = staticCompositionLocalOf<Color?> { null }

fun buildThemeSpec(
    themeId: AppThemeId,
    isDark: Boolean,
    amoled: Boolean,
    dynamicPrimary: Color? = null,
    dynamicBg: Color? = null,
    dynamicSurface: Color? = null
): BeeThemeSpec = when (themeId) {
    AppThemeId.DYNAMIC -> {
        if (isDark) {
            val bg = if (amoled) Color.Black else (dynamicBg ?: DynDarkBg)
            val surf = if (amoled) Color(0xFF0A0E0D) else (dynamicSurface ?: DynDarkSurface)
            val surfAlt = if (amoled) Color(0xFF141A18) else DynDarkSurfaceHigh
            val primary = dynamicPrimary ?: DynMint
            BeeThemeSpec(
                id = themeId,
                isLight = false,
                background = bg,
                surface = surf,
                surfaceAlt = surfAlt,
                border = if (amoled) Color(0xFF1F2724) else DynDarkBorder,
                primary = primary,
                onPrimary = Color(0xFF08120F),
                secondary = DynMintSoft,
                onSecondary = DynTextDark,
                accent = primary,
                onAccent = Color(0xFF08120F),
                ink = DynTextDark,
                mutedInk = DynMutedDark,
                featuredBg = surfAlt,
                featuredInk = DynTextDark,
                miniBarBg = Color(0xFF16211D),
                miniBarInk = Color.White,
                miniBarMuted = Color(0xFFB3C4BE),
                playButtonBg = Color(0xFFE7EFEA),
                playButtonIcon = Color(0xFF0E1714),
                artworkShape = ArtworkShapeStyle.ROUNDED_SQUARE,
                scrubberStyle = ScrubberStyle.THIN_BAR_THUMB,
                transportStyle = PlayerTransportStyle.SQUIRCLE_THREE,
                volumePlacement = VolumePlacement.COMBINED_CAPSULE,
                bottomActionStyle = BottomActionStyle.HORIZONTAL_PILLS
            )
        } else {
            val primary = dynamicPrimary ?: Color(0xFF0E7C5D)
            BeeThemeSpec(
                id = themeId,
                isLight = true,
                background = dynamicBg ?: DynLightBg,
                surface = dynamicSurface ?: DynLightSurface,
                surfaceAlt = DynLightSurfaceHigh,
                border = DynLightBorder,
                primary = primary,
                onPrimary = Color.White,
                secondary = Color(0xFFD6EDE5),
                onSecondary = DynTextLight,
                accent = primary,
                onAccent = Color.White,
                ink = DynTextLight,
                mutedInk = DynMutedLight,
                featuredBg = Color(0xFF152923),
                featuredInk = Color.White,
                miniBarBg = Color(0xFF125A6D),
                miniBarInk = Color.White,
                miniBarMuted = Color(0xFFD5EBF0),
                playButtonBg = Color.White,
                playButtonIcon = DynTextLight,
                artworkShape = ArtworkShapeStyle.ROUNDED_SQUARE,
                scrubberStyle = ScrubberStyle.THIN_BAR_THUMB,
                transportStyle = PlayerTransportStyle.SQUIRCLE_THREE,
                volumePlacement = VolumePlacement.COMBINED_CAPSULE,
                bottomActionStyle = BottomActionStyle.HORIZONTAL_PILLS
            )
        }
    }

    AppThemeId.NEON_LIME -> BeeThemeSpec(
        id = themeId,
        isLight = false,
        background = LimeBg,
        surface = LimeSurface,
        surfaceAlt = LimeSurfaceAlt,
        border = LimeBorder,
        primary = LimeAccent,
        onPrimary = LimeCharcoal,
        secondary = LimeSoftTint,
        onSecondary = Color(0xFFEAF4DF),
        accent = LimeAccent,
        onAccent = LimeCharcoal,
        ink = Color(0xFFF0F5E9),
        mutedInk = LimeMuted,
        featuredBg = LimeCharcoal,
        featuredInk = Color.White,
        miniBarBg = LimeCharcoal,
        miniBarInk = Color.White,
        miniBarMuted = Color(0xFFB7C5AA),
        playButtonBg = LimeAccent,
        playButtonIcon = LimeCharcoal,
        artworkShape = ArtworkShapeStyle.CIRCULAR,
        scrubberStyle = ScrubberStyle.WAVEFORM,
        transportStyle = PlayerTransportStyle.FIVE_GLOW_HALO,
        volumePlacement = VolumePlacement.BELOW_TRANSPORT,
        bottomActionStyle = BottomActionStyle.FOUR_BORDERED_CARDS
    )

    AppThemeId.MINIMAL_WHITE -> BeeThemeSpec(
        id = themeId,
        isLight = true,
        background = MonoBg,
        surface = MonoSurface,
        surfaceAlt = MonoSurfaceAlt,
        border = MonoBorder,
        primary = MonoInk,
        onPrimary = Color.White,
        secondary = MonoSurfaceAlt,
        onSecondary = MonoInk,
        accent = MonoInk,
        onAccent = Color.White,
        ink = MonoInk,
        mutedInk = MonoMuted,
        featuredBg = MonoInk,
        featuredInk = Color.White,
        miniBarBg = Color.White,
        miniBarInk = MonoInk,
        miniBarMuted = MonoMuted,
        playButtonBg = MonoInk,
        playButtonIcon = Color.White,
        artworkShape = ArtworkShapeStyle.CRISP_SQUARE,
        scrubberStyle = ScrubberStyle.DOT_LINE,
        transportStyle = PlayerTransportStyle.FIVE_MONO,
        volumePlacement = VolumePlacement.BELOW_TRANSPORT,
        bottomActionStyle = BottomActionStyle.FRAMELESS_MINIMAL,
        usesEqBadgePills = true,
        usesTickedDials = true
    )

    AppThemeId.WARM_TERRACOTTA -> BeeThemeSpec(
        id = themeId,
        isLight = true,
        background = TerraBg,
        surface = TerraSurface,
        surfaceAlt = TerraSurfaceAlt,
        border = TerraBorder,
        primary = TerraAccent,
        onPrimary = Color.White,
        secondary = TerraSurfaceAlt,
        onSecondary = TerraInk,
        accent = TerraAccent,
        onAccent = Color.White,
        ink = TerraInk,
        mutedInk = TerraMuted,
        featuredBg = TerraAccentDeep,
        featuredInk = Color.White,
        miniBarBg = TerraAccentDeep,
        miniBarInk = Color.White,
        miniBarMuted = Color(0xFFF6D9C7),
        playButtonBg = TerraAccent,
        playButtonIcon = Color.White,
        artworkShape = ArtworkShapeStyle.CIRCULAR_HALO,
        scrubberStyle = ScrubberStyle.WAVEFORM,
        transportStyle = PlayerTransportStyle.FIVE_OVAL_PEACH,
        volumePlacement = VolumePlacement.ABOVE_TRANSPORT,
        bottomActionStyle = BottomActionStyle.FOUR_BORDERED_CARDS,
        showsUpNextStrip = true,
        usesTickedDials = true
    )

    AppThemeId.TEAL_YELLOW -> BeeThemeSpec(
        id = themeId,
        isLight = false,
        background = TealBg,
        surface = TealSurface,
        surfaceAlt = TealSurfaceAlt,
        border = TealBorder,
        primary = TealPrimary,
        onPrimary = TealDark,
        secondary = TealSurfaceAlt,
        onSecondary = Color(0xFFD9EEEE),
        accent = TealYellow,
        onAccent = TealDark,
        ink = Color(0xFFE7F4F2),
        mutedInk = TealMuted,
        featuredBg = Color(0xFF104448),
        featuredInk = Color(0xFFF1FAF8),
        miniBarBg = Color(0xFF0B2428),
        miniBarInk = Color(0xFFF1FAF8),
        miniBarMuted = Color(0xFFBBD0D3),
        playButtonBg = TealYellow,
        playButtonIcon = TealDark,
        artworkShape = ArtworkShapeStyle.CIRCULAR,
        scrubberStyle = ScrubberStyle.WAVEFORM,
        transportStyle = PlayerTransportStyle.FIVE_SQUIRCLE_MINT,
        volumePlacement = VolumePlacement.BELOW_TRANSPORT,
        bottomActionStyle = BottomActionStyle.FOUR_BORDERED_CARDS,
        showsLyricsPreviewStrip = true,
        showsMiniEqPlayerInEq = true
    )

    AppThemeId.NAVY_CORAL -> BeeThemeSpec(
        id = themeId,
        isLight = true,
        background = NavyBg,
        surface = NavySurface,
        surfaceAlt = NavySurfaceAlt,
        border = NavyBorder,
        primary = NavyPrimary,
        onPrimary = Color.White,
        secondary = NavyCoralSoft,
        onSecondary = NavyPrimary,
        accent = NavyCoral,
        onAccent = Color.White,
        ink = NavyPrimary,
        mutedInk = NavyMuted,
        featuredBg = NavyPrimary,
        featuredInk = Color.White,
        miniBarBg = NavyPrimary,
        miniBarInk = Color.White,
        miniBarMuted = Color(0xFFC2CEE5),
        playButtonBg = NavyCoral,
        playButtonIcon = Color.White,
        artworkShape = ArtworkShapeStyle.CIRCULAR_ORBIT,
        scrubberStyle = ScrubberStyle.WAVEFORM,
        transportStyle = PlayerTransportStyle.FIVE_ELEVATED_WHITE,
        volumePlacement = VolumePlacement.ABOVE_TRANSPORT,
        bottomActionStyle = BottomActionStyle.FOUR_STATUS_CARDS,
        useTwoToneTitle = true,
        showsCenteredLyricsPill = true,
        usesTickedDials = true,
        usesTopLeftDialLabels = true
    )
}

fun BeeThemeSpec.toColorScheme(): ColorScheme = if (isLight) {
    lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        tertiary = accent,
        onTertiary = onAccent,
        background = background,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceAlt,
        onSurfaceVariant = mutedInk,
        outline = border
    )
} else {
    darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        tertiary = accent,
        onTertiary = onAccent,
        background = background,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = surfaceAlt,
        onSurfaceVariant = mutedInk,
        outline = border
    )
}

fun Modifier.beeSurface(
    spec: BeeThemeSpec,
    liquidGlass: Boolean,
    shape: Shape = RoundedCornerShape(20.dp),
    solidColor: Color = spec.surface,
    borderWidth: Dp = if (liquidGlass) 1.2.dp else 1.dp,
    glassTint: Color? = null,
    lightAlpha: Float = 0.62f,
    darkAlpha: Float = 0.12f
): Modifier {
    return if (liquidGlass) {
        val topFill = glassTint ?: if (spec.isLight) {
            Color.White.copy(alpha = (lightAlpha + 0.18f).coerceAtMost(0.92f))
        } else {
            Color.White.copy(alpha = (darkAlpha + 0.08f).coerceAtMost(0.32f))
        }
        val botFill = glassTint?.copy(alpha = (glassTint.alpha * 0.72f).coerceAtLeast(0.08f))
            ?: if (spec.isLight) {
                Color.White.copy(alpha = (lightAlpha - 0.10f).coerceAtLeast(0.35f))
            } else {
                Color.White.copy(alpha = (darkAlpha - 0.04f).coerceAtLeast(0.05f))
            }
        val rimTop = if (spec.isLight) Color.White.copy(alpha = 0.96f) else Color.White.copy(alpha = 0.44f)
        val rimMid = if (spec.isLight) spec.border.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.10f)
        val rimBot = if (spec.isLight) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.24f)
        this
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topFill, botFill)), shape)
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(listOf(rimTop, rimMid, rimBot)),
                shape = shape
            )
    } else {
        this
            .clip(shape)
            .background(solidColor, shape)
            .border(width = borderWidth, color = spec.border, shape = shape)
    }
}

fun Modifier.beeGlassAccentPill(
    accentColor: Color,
    liquidGlass: Boolean,
    shape: Shape = RoundedCornerShape(50),
    borderWidth: Dp = 1.2.dp
): Modifier {
    return if (liquidGlass) {
        this
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        accentColor.copy(alpha = 0.96f),
                        accentColor.copy(alpha = 0.74f)
                    )
                ),
                shape
            )
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.85f),
                        accentColor.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.55f)
                    )
                ),
                shape = shape
            )
    } else {
        this
            .clip(shape)
            .background(accentColor, shape)
    }
}

@Composable
fun GlassAmbientBackdrop(
    spec: BeeThemeSpec,
    liquidGlass: Boolean,
    modifier: Modifier = Modifier,
    albumTint: Color? = null
) {
    if (!liquidGlass) return
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (spec.id) {
            AppThemeId.DYNAMIC -> {
                val tint = albumTint ?: if (spec.isLight) Color(0xFF2FA889) else Color(0xFF22A06B)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tint.copy(alpha = if (spec.isLight) 0.24f else 0.30f), Color.Transparent),
                        center = Offset(w * 0.16f, h * 0.16f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.16f, h * 0.16f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFF5F9A8A).copy(alpha = if (spec.isLight) 0.18f else 0.20f), Color.Transparent),
                        center = Offset(w * 0.85f, h * 0.52f),
                        radius = w * 0.72f
                    ),
                    center = Offset(w * 0.85f, h * 0.52f),
                    radius = w * 0.72f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(tint.copy(alpha = if (spec.isLight) 0.20f else 0.24f), Color.Transparent),
                        center = Offset(w * 0.40f, h * 0.90f),
                        radius = w * 0.65f
                    ),
                    center = Offset(w * 0.40f, h * 0.90f),
                    radius = w * 0.65f
                )
            }
            AppThemeId.NEON_LIME -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(LimeAccent.copy(alpha = 0.34f), Color.Transparent), center = Offset(w * 0.88f, h * 0.12f), radius = w * 0.68f),
                    center = Offset(w * 0.88f, h * 0.12f),
                    radius = w * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF6D8F16).copy(alpha = 0.22f), Color.Transparent), center = Offset(w * 0.12f, h * 0.45f), radius = w * 0.65f),
                    center = Offset(w * 0.12f, h * 0.45f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(LimeAccent.copy(alpha = 0.26f), Color.Transparent), center = Offset(w * 0.55f, h * 0.85f), radius = w * 0.65f),
                    center = Offset(w * 0.55f, h * 0.85f),
                    radius = w * 0.65f
                )
            }
            AppThemeId.MINIMAL_WHITE -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFCFE0FF).copy(alpha = 0.42f), Color.Transparent), center = Offset(w * 0.80f, h * 0.10f), radius = w * 0.68f),
                    center = Offset(w * 0.80f, h * 0.10f),
                    radius = w * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFEAD9FF).copy(alpha = 0.36f), Color.Transparent), center = Offset(w * 0.15f, h * 0.50f), radius = w * 0.65f),
                    center = Offset(w * 0.15f, h * 0.50f),
                    radius = w * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFFE5D9).copy(alpha = 0.35f), Color.Transparent), center = Offset(w * 0.82f, h * 0.82f), radius = w * 0.60f),
                    center = Offset(w * 0.82f, h * 0.82f),
                    radius = w * 0.60f
                )
            }
            AppThemeId.WARM_TERRACOTTA -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFF6C2A3).copy(alpha = 0.44f), Color.Transparent), center = Offset(w * 0.85f, h * 0.14f), radius = w * 0.68f),
                    center = Offset(w * 0.85f, h * 0.14f),
                    radius = w * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFE58A63).copy(alpha = 0.25f), Color.Transparent), center = Offset(w * 0.14f, h * 0.56f), radius = w * 0.64f),
                    center = Offset(w * 0.14f, h * 0.56f),
                    radius = w * 0.64f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFFDE0C9).copy(alpha = 0.46f), Color.Transparent), center = Offset(w * 0.62f, h * 0.90f), radius = w * 0.62f),
                    center = Offset(w * 0.62f, h * 0.90f),
                    radius = w * 0.62f
                )
            }
            AppThemeId.TEAL_YELLOW -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF8CD9D6).copy(alpha = 0.36f), Color.Transparent), center = Offset(w * 0.18f, h * 0.22f), radius = w * 0.68f),
                    center = Offset(w * 0.18f, h * 0.22f),
                    radius = w * 0.68f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(TealYellow.copy(alpha = 0.34f), Color.Transparent), center = Offset(w * 0.86f, h * 0.18f), radius = w * 0.58f),
                    center = Offset(w * 0.86f, h * 0.18f),
                    radius = w * 0.58f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF8CD9D6).copy(alpha = 0.28f), Color.Transparent), center = Offset(w * 0.72f, h * 0.82f), radius = w * 0.64f),
                    center = Offset(w * 0.72f, h * 0.82f),
                    radius = w * 0.64f
                )
            }
            AppThemeId.NAVY_CORAL -> {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFAEC3EC).copy(alpha = 0.36f), Color.Transparent), center = Offset(w * 0.16f, h * 0.14f), radius = w * 0.62f),
                    center = Offset(w * 0.16f, h * 0.14f),
                    radius = w * 0.62f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(NavyCoral.copy(alpha = 0.22f), Color.Transparent), center = Offset(w * 0.86f, h * 0.38f), radius = w * 0.58f),
                    center = Offset(w * 0.86f, h * 0.38f),
                    radius = w * 0.58f
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFF9CB6E8).copy(alpha = 0.28f), Color.Transparent), center = Offset(w * 0.25f, h * 0.84f), radius = w * 0.62f),
                    center = Offset(w * 0.25f, h * 0.84f),
                    radius = w * 0.62f
                )
            }
        }
    }
}

@Composable
fun BeeMusicTheme(
    settings: AppSettings,
    albumTint: Color? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = if (settings.themeId.supportsBrightness) {
        when (settings.brightnessMode) {
            BrightnessMode.SYSTEM -> systemDark
            BrightnessMode.LIGHT -> false
            BrightnessMode.DARK -> true
        }
    } else {
        false
    }

    val amoled = settings.themeId.supportsAmoled && settings.extraDarkAmoled && effectiveDark
    val useMaterialYou = settings.themeId.supportsMaterialYou &&
        settings.materialYouEnabled &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val dynamicScheme = if (useMaterialYou) {
        if (effectiveDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        null
    }

    val spec = buildThemeSpec(
        themeId = settings.themeId,
        isDark = effectiveDark,
        amoled = amoled,
        dynamicPrimary = dynamicScheme?.primary,
        dynamicBg = if (amoled) Color.Black else dynamicScheme?.background,
        dynamicSurface = if (amoled) Color(0xFF0A0E0D) else dynamicScheme?.surface
    )

    val colorScheme = dynamicScheme?.let {
        if (amoled) it.copy(background = Color.Black, surface = Color(0xFF0A0E0D)) else it
    } ?: spec.toColorScheme()

    CompositionLocalProvider(
        LocalBeeThemeSpec provides spec,
        LocalLiquidGlass provides settings.liquidGlassEnabled,
        LocalAlbumTint provides albumTint
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
