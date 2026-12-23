package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.AppThemeId

enum class ArtworkShapeStyle {
  ROUNDED_SQUARE,
  CRISP_SQUARE,
  CIRCULAR,
  CIRCULAR_HALO,
  CIRCULAR_ORBIT
}

enum class ScrubberStyle {
  THIN_BAR_THUMB,
  DOT_LINE,
  WAVEFORM
}

enum class PlayerTransportStyle {
  SQUIRCLE_THREE,
  FIVE_GLOW_HALO,
  FIVE_MONO,
  FIVE_OVAL_PEACH,
  FIVE_SQUIRCLE_MINT,
  FIVE_ELEVATED_WHITE
}

enum class VolumePlacement {
  COMBINED_CAPSULE,
  BELOW_TRANSPORT,
  ABOVE_TRANSPORT
}

enum class BottomActionStyle {
  HORIZONTAL_PILLS,
  FOUR_BORDERED_CARDS,
  FRAMELESS_MINIMAL,
  FOUR_STATUS_CARDS
}

@Immutable
data class BeeThemeSpec(
  val id: AppThemeId,
  val isLight: Boolean,
  val background: Color,
  val surface: Color,
  val surfaceAlt: Color,
  val border: Color,
  val primary: Color,
  val onPrimary: Color,
  val secondary: Color,
  val onSecondary: Color,
  val accent: Color,
  val onAccent: Color,
  val ink: Color,
  val mutedInk: Color,
  val featuredBg: Color,
  val featuredInk: Color,
  val miniBarBg: Color,
  val miniBarInk: Color,
  val miniBarMuted: Color,
  val playButtonBg: Color,
  val playButtonIcon: Color,
  val artworkShape: ArtworkShapeStyle,
  val scrubberStyle: ScrubberStyle,
  val transportStyle: PlayerTransportStyle,
  val volumePlacement: VolumePlacement,
  val bottomActionStyle: BottomActionStyle,
  val useTwoToneTitle: Boolean = false,
  val showsLyricsPreviewStrip: Boolean = false,
  val showsUpNextStrip: Boolean = false,
  val showsCenteredLyricsPill: Boolean = false,
  val showsMiniEqPlayerInEq: Boolean = false,
  val usesEqBadgePills: Boolean = false,
  val usesTickedDials: Boolean = false,
  val usesTopLeftDialLabels: Boolean = false
)
