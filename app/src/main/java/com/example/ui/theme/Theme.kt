package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeId
import com.example.data.model.BrightnessMode

val LocalBeeThemeSpec = staticCompositionLocalOf { buildThemeSpec(AppThemeId.DYNAMIC, isDark = true, amoled = false) }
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
    isLight = true,
    background = LimeBg,
    surface = LimeSurface,
    surfaceAlt = LimeSurfaceAlt,
    border = LimeBorder,
    primary = LimeAccent,
    onPrimary = LimeCharcoal,
    secondary = LimeSoftTint,
    onSecondary = LimeCharcoal,
    accent = LimeAccent,
    onAccent = LimeCharcoal,
    ink = LimeCharcoal,
    mutedInk = LimeMuted,
    featuredBg = LimeCharcoal,
    featuredInk = Color.White,
    miniBarBg = LimeCharcoal,
    miniBarInk = Color.White,
    miniBarMuted = Color(0xFFC5CFC0),
    playButtonBg = LimeCharcoal,
    playButtonIcon = Color.White,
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
    isLight = true,
    background = TealBg,
    surface = TealSurface,
    surfaceAlt = TealSurfaceAlt,
    border = TealBorder,
    primary = TealPrimary,
    onPrimary = Color.White,
    secondary = TealSurfaceAlt,
    onSecondary = TealDark,
    accent = TealYellow,
    onAccent = TealDark,
    ink = TealDark,
    mutedInk = TealMuted,
    featuredBg = TealPrimary,
    featuredInk = Color.White,
    miniBarBg = TealDark,
    miniBarInk = Color.White,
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
  borderWidth: Dp = if (liquidGlass) 1.3.dp else 1.dp,
  glassTint: Color? = null,
  lightAlpha: Float = 0.84f,
  darkAlpha: Float = 0.16f
): Modifier {
  return if (liquidGlass) {
    val topFill = glassTint ?: if (spec.isLight) Color.White.copy(alpha = (lightAlpha + 0.10f).coerceAtMost(0.96f)) else Color.White.copy(alpha = (darkAlpha + 0.08f).coerceAtMost(0.32f))
    val botFill = glassTint?.copy(alpha = (glassTint.alpha * 0.82f).coerceAtLeast(0.10f))
      ?: if (spec.isLight) Color.White.copy(alpha = (lightAlpha - 0.12f).coerceAtLeast(0.58f)) else Color.White.copy(alpha = (darkAlpha - 0.04f).coerceAtLeast(0.06f))
    val rimTop = if (spec.isLight) Color.White.copy(alpha = 0.99f) else Color.White.copy(alpha = 0.48f)
    val rimMid = if (spec.isLight) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f)
    val rimBot = if (spec.isLight) spec.border.copy(alpha = 0.52f) else Color.White.copy(alpha = 0.28f)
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

/**
 * Multi-layer watery "liquid glass" modifier (shadow + frosted refraction fill +
 * curved top white sheen + bottom caustic glow + double specular bevel rim).
 */
fun Modifier.wateryGlass(
  liquidGlass: Boolean,
  shape: Shape = RoundedCornerShape(20.dp),
  cornerRadius: Dp = 20.dp,
  isPill: Boolean = false,
  tintColor: Color = Color(0xFFEAF7F6),
  tintAlpha: Float = 0.62f,
  darkBase: Boolean = false,
  shadowElevation: Dp = 8.dp,
  shadowTint: Color = Color(0xFF0A4E54)
): Modifier {
  if (!liquidGlass) {
    return this
      .clip(shape)
      .background(if (darkBase) tintColor else Color.White, shape)
      .border(1.dp, if (darkBase) Color.White.copy(alpha = 0.14f) else Color(0xFFDCE7E5), shape)
  }
  val bodyBrush = if (darkBase) {
    Brush.verticalGradient(
      listOf(
        tintColor.copy(alpha = (tintAlpha + 0.12f).coerceAtMost(0.95f)),
        tintColor.copy(alpha = tintAlpha.coerceAtLeast(0.68f)),
        Color(0xFF052B30).copy(alpha = (tintAlpha + 0.08f).coerceAtMost(0.96f))
      )
    )
  } else {
    Brush.verticalGradient(
      listOf(
        Color.White.copy(alpha = (tintAlpha + 0.28f).coerceAtMost(0.94f)),
        tintColor.copy(alpha = (tintAlpha + 0.04f).coerceAtMost(0.84f)),
        Color.White.copy(alpha = (tintAlpha + 0.14f).coerceAtMost(0.88f))
      )
    )
  }
  val outerRim = if (darkBase) {
    Brush.linearGradient(
      listOf(
        Color.White.copy(alpha = 0.72f),
        Color(0xFF7CE7E2).copy(alpha = 0.22f),
        Color.White.copy(alpha = 0.56f)
      )
    )
  } else {
    Brush.linearGradient(
      listOf(
        Color.White.copy(alpha = 0.99f),
        Color(0xFF9ADBD8).copy(alpha = 0.42f),
        Color.White.copy(alpha = 0.92f)
      )
    )
  }
  return this
    .shadow(
      elevation = shadowElevation,
      shape = shape,
      ambientColor = shadowTint.copy(alpha = if (darkBase) 0.34f else 0.16f),
      spotColor = shadowTint.copy(alpha = if (darkBase) 0.38f else 0.20f)
    )
    .clip(shape)
    .background(bodyBrush, shape)
    .drawWithContent {
      val r = if (isPill) size.minDimension / 2f else cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
      val cr = CornerRadius(r, r)
      // 1. Top-edge liquid sheen reflection (gives curved water-droplet depth)
      val sheenH = (size.height * 0.46f).coerceAtLeast(6f)
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(
            Color.White.copy(alpha = if (darkBase) 0.26f else 0.78f),
            Color.White.copy(alpha = if (darkBase) 0.06f else 0.18f),
            Color.Transparent
          ),
          startY = 0f,
          endY = sheenH
        ),
        topLeft = Offset(1.5.dp.toPx(), 1.dp.toPx()),
        size = Size((size.width - 3.dp.toPx()).coerceAtLeast(0f), sheenH),
        cornerRadius = cr
      )
      // 2. Bottom inner caustic refraction glow
      val causticH = (size.height * 0.26f).coerceAtLeast(4f)
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(
            Color.Transparent,
            (if (darkBase) Color(0xFF70E8E2) else Color.White).copy(alpha = if (darkBase) 0.18f else 0.56f)
          ),
          startY = size.height - causticH,
          endY = size.height
        ),
        topLeft = Offset(2.dp.toPx(), size.height - causticH - 1.dp.toPx()),
        size = Size((size.width - 4.dp.toPx()).coerceAtLeast(0f), causticH),
        cornerRadius = cr
      )
      // 3. Draw actual content above the liquid base sheen
      drawContent()
      // 4. Inner recessed refraction bevel
      val inset = 2.dp.toPx()
      drawRoundRect(
        brush = Brush.linearGradient(
          listOf(
            Color.White.copy(alpha = if (darkBase) 0.34f else 0.75f),
            Color.Transparent,
            (if (darkBase) Color(0xFF3CB9B5) else Color(0xFF6ABCB9)).copy(alpha = if (darkBase) 0.26f else 0.28f)
          )
        ),
        topLeft = Offset(inset, inset),
        size = Size((size.width - inset * 2f).coerceAtLeast(0f), (size.height - inset * 2f).coerceAtLeast(0f)),
        cornerRadius = CornerRadius((r - inset).coerceAtLeast(0f), (r - inset).coerceAtLeast(0f)),
        style = Stroke(width = 1.dp.toPx())
      )
    }
    .border(width = 1.5.dp, brush = outerRim, shape = shape)
}

/**
 * Glossy colored liquid-glass accent button/pill (e.g. golden-yellow Shuffle/Play or teal Active chip).
 */
fun Modifier.wateryAccentGlass(
  liquidGlass: Boolean,
  topColor: Color,
  bottomColor: Color,
  shape: Shape = RoundedCornerShape(50),
  cornerRadius: Dp = 20.dp,
  isPill: Boolean = true,
  glowColor: Color = bottomColor,
  shadowElevation: Dp = 10.dp
): Modifier {
  if (!liquidGlass) {
    return this
      .clip(shape)
      .background(Brush.verticalGradient(listOf(topColor, bottomColor)), shape)
  }
  return this
    .shadow(
      elevation = shadowElevation,
      shape = shape,
      ambientColor = glowColor.copy(alpha = 0.45f),
      spotColor = glowColor.copy(alpha = 0.55f)
    )
    .clip(shape)
    .background(Brush.verticalGradient(listOf(topColor, bottomColor)), shape)
    .drawWithContent {
      val r = if (isPill) size.minDimension / 2f else cornerRadius.toPx().coerceAtMost(size.minDimension / 2f)
      // Upper-half liquid glass highlight arc
      val sheenH = (size.height * 0.48f).coerceAtLeast(6f)
      drawRoundRect(
        brush = Brush.verticalGradient(
          colors = listOf(
            Color.White.copy(alpha = 0.68f),
            Color.White.copy(alpha = 0.16f),
            Color.Transparent
          ),
          startY = 0f,
          endY = sheenH
        ),
        topLeft = Offset(2.dp.toPx(), 1.2.dp.toPx()),
        size = Size((size.width - 4.dp.toPx()).coerceAtLeast(0f), sheenH),
        cornerRadius = CornerRadius(r, r)
      )
      drawContent()
      // Inner luminous bevel line around the colored drop
      val inset = 2.dp.toPx()
      drawRoundRect(
        brush = Brush.linearGradient(
          listOf(
            Color.White.copy(alpha = 0.85f),
            Color.White.copy(alpha = 0.12f),
            Color.White.copy(alpha = 0.55f)
          )
        ),
        topLeft = Offset(inset, inset),
        size = Size((size.width - inset * 2f).coerceAtLeast(0f), (size.height - inset * 2f).coerceAtLeast(0f)),
        cornerRadius = CornerRadius((r - inset).coerceAtLeast(0f), (r - inset).coerceAtLeast(0f)),
        style = Stroke(width = 1.dp.toPx())
      )
    }
    .border(
      width = 1.5.dp,
      brush = Brush.linearGradient(
        listOf(
          Color.White.copy(alpha = 0.96f),
          topColor.copy(alpha = 0.45f),
          Color.White.copy(alpha = 0.78f)
        )
      ),
      shape = shape
    )
}

@Composable
fun GlassAmbientBackdrop(
  spec: BeeThemeSpec,
  liquidGlass: Boolean,
  modifier: Modifier = Modifier,
  albumTint: Color? = null,
  isPlayer: Boolean = false
) {
  if (!liquidGlass) return
  if (spec.id == AppThemeId.NEON_LIME) {
    Image(
      painter = painterResource(
        id = if (isPlayer) R.drawable.img_neon_lime_player_bg else R.drawable.img_neon_lime_home_bg
      ),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = modifier.fillMaxSize()
    )
    return
  }
  if (spec.id == AppThemeId.TEAL_YELLOW) {
    Image(
      painter = painterResource(id = R.drawable.img_teal_yellow_bg),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = modifier.fillMaxSize()
    )
    return
  }
  androidx.compose.foundation.Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    when (spec.id) {
      AppThemeId.DYNAMIC -> {
        val tint = albumTint ?: if (spec.isLight) Color(0xFF2FA889) else Color(0xFF22A06B)
        drawCircle(
          brush = Brush.radialGradient(
            listOf(tint.copy(alpha = if (spec.isLight) 0.24f else 0.30f), Color.Transparent),
            center = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.16f),
            radius = w * 0.65f
          ),
          center = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.16f),
          radius = w * 0.65f
        )
        drawCircle(
          brush = Brush.radialGradient(
            listOf(Color(0xFF5F9A8A).copy(alpha = if (spec.isLight) 0.18f else 0.20f), Color.Transparent),
            center = androidx.compose.ui.geometry.Offset(w * 0.85f, h * 0.52f),
            radius = w * 0.72f
          ),
          center = androidx.compose.ui.geometry.Offset(w * 0.85f, h * 0.52f),
          radius = w * 0.72f
        )
        drawCircle(
          brush = Brush.radialGradient(
            listOf(tint.copy(alpha = if (spec.isLight) 0.20f else 0.24f), Color.Transparent),
            center = androidx.compose.ui.geometry.Offset(w * 0.40f, h * 0.90f),
            radius = w * 0.65f
          ),
          center = androidx.compose.ui.geometry.Offset(w * 0.40f, h * 0.90f),
          radius = w * 0.65f
        )
      }
      AppThemeId.NEON_LIME -> {
        drawCircle(
          brush = Brush.radialGradient(listOf(LimeAccent.copy(alpha = 0.34f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.88f, h * 0.12f), radius = w * 0.68f),
          center = androidx.compose.ui.geometry.Offset(w * 0.88f, h * 0.12f),
          radius = w * 0.68f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFCDE6FF).copy(alpha = 0.45f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.12f, h * 0.45f), radius = w * 0.65f),
          center = androidx.compose.ui.geometry.Offset(w * 0.12f, h * 0.45f),
          radius = w * 0.65f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(LimeAccent.copy(alpha = 0.26f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.55f, h * 0.85f), radius = w * 0.65f),
          center = androidx.compose.ui.geometry.Offset(w * 0.55f, h * 0.85f),
          radius = w * 0.65f
        )
      }
      AppThemeId.MINIMAL_WHITE -> {
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFCFE0FF).copy(alpha = 0.42f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.80f, h * 0.10f), radius = w * 0.68f),
          center = androidx.compose.ui.geometry.Offset(w * 0.80f, h * 0.10f),
          radius = w * 0.68f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFEAD9FF).copy(alpha = 0.36f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.15f, h * 0.50f), radius = w * 0.65f),
          center = androidx.compose.ui.geometry.Offset(w * 0.15f, h * 0.50f),
          radius = w * 0.65f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFFFE5D9).copy(alpha = 0.35f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.82f), radius = w * 0.60f),
          center = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.82f),
          radius = w * 0.60f
        )
      }
      AppThemeId.WARM_TERRACOTTA -> {
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFF6C2A3).copy(alpha = 0.44f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.85f, h * 0.14f), radius = w * 0.68f),
          center = androidx.compose.ui.geometry.Offset(w * 0.85f, h * 0.14f),
          radius = w * 0.68f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFE58A63).copy(alpha = 0.25f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.56f), radius = w * 0.64f),
          center = androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.56f),
          radius = w * 0.64f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFFDE0C9).copy(alpha = 0.46f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.90f), radius = w * 0.62f),
          center = androidx.compose.ui.geometry.Offset(w * 0.62f, h * 0.90f),
          radius = w * 0.62f
        )
      }
      AppThemeId.TEAL_YELLOW -> {
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFF8CD9D6).copy(alpha = 0.36f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.22f), radius = w * 0.68f),
          center = androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.22f),
          radius = w * 0.68f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(TealYellow.copy(alpha = 0.34f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.86f, h * 0.18f), radius = w * 0.58f),
          center = androidx.compose.ui.geometry.Offset(w * 0.86f, h * 0.18f),
          radius = w * 0.58f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFF8CD9D6).copy(alpha = 0.28f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.82f), radius = w * 0.64f),
          center = androidx.compose.ui.geometry.Offset(w * 0.72f, h * 0.82f),
          radius = w * 0.64f
        )
      }
      AppThemeId.NAVY_CORAL -> {
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFFAEC3EC).copy(alpha = 0.36f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.14f), radius = w * 0.62f),
          center = androidx.compose.ui.geometry.Offset(w * 0.16f, h * 0.14f),
          radius = w * 0.62f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(NavyCoral.copy(alpha = 0.22f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.86f, h * 0.38f), radius = w * 0.58f),
          center = androidx.compose.ui.geometry.Offset(w * 0.86f, h * 0.38f),
          radius = w * 0.58f
        )
        drawCircle(
          brush = Brush.radialGradient(listOf(Color(0xFF9CB6E8).copy(alpha = 0.28f), Color.Transparent), center = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.84f), radius = w * 0.62f),
          center = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.84f),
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
