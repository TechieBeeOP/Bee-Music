package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppThemeId
import com.example.data.model.BrightnessMode
import com.example.ui.theme.DynDarkBg
import com.example.ui.theme.DynMint
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBg
import com.example.ui.theme.LimeCharcoal
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.theme.MonoBg
import com.example.ui.theme.MonoInk
import com.example.ui.theme.NavyBg
import com.example.ui.theme.NavyCoral
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealBg
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealYellow
import com.example.ui.theme.TerraAccent
import com.example.ui.theme.TerraBg
import com.example.ui.theme.TerraInk
import com.example.ui.viewmodel.BeeUiState

@Composable
fun ThemesColorsScreen(
  state: BeeUiState,
  onBack: () -> Unit,
  onSelectTheme: (AppThemeId) -> Unit,
  onSelectBrightness: (BrightnessMode) -> Unit,
  onToggleMaterialYou: (Boolean) -> Unit,
  onToggleAmoled: (Boolean) -> Unit,
  onToggleLiquidGlass: (Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val settings = state.settings
  val dynamicUnlocked = settings.themeId.supportsBrightness

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
      .statusBarsPadding()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("themes_back_button")) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = spec.ink)
      }
      Spacer(Modifier.width(4.dp))
      Text("Themes & Colors", style = MaterialTheme.typography.headlineSmall, color = spec.ink)
    }

    Text(
      "Choose a complete visual layout system",
      style = MaterialTheme.typography.bodyMedium,
      color = spec.mutedInk,
      modifier = Modifier.padding(horizontal = 4.dp)
    )

    // 2x3 Grid of all 6 themes
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      AppThemeId.entries.chunked(2).forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          pair.forEach { themeId ->
            ThemeSwatchCard(
              themeId = themeId,
              selected = settings.themeId == themeId,
              onClick = { onSelectTheme(themeId) },
              modifier = Modifier.weight(1f)
            )
          }
        }
      }
    }

    // Dynamic-only controls (visibly locked for the other 5 themes!)
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(spec.surface)
        .border(1.dp, spec.border, RoundedCornerShape(22.dp))
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text("Dynamic Controls", style = MaterialTheme.typography.titleMedium, color = spec.ink)
        if (!dynamicUnlocked) {
          Row(
            modifier = Modifier
              .clip(CircleShape)
              .background(spec.surfaceAlt)
              .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = spec.mutedInk, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text("Dynamic only", style = MaterialTheme.typography.labelSmall, color = spec.mutedInk)
          }
        }
      }

      if (!dynamicUnlocked) {
        Text(
          "${settings.themeId.displayName} uses its own fixed visual system. Switch to Dynamic to adjust Brightness, Material You, or Extra Dark (AMOLED).",
          style = MaterialTheme.typography.bodySmall,
          color = spec.mutedInk
        )
      }

      // Brightness selector
      Column(modifier = Modifier.alpha(if (dynamicUnlocked) 1f else 0.45f)) {
        Text("Brightness", style = MaterialTheme.typography.labelLarge, color = spec.ink)
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          BrightnessMode.entries.forEach { mode ->
            val selected = settings.brightnessMode == mode
            Box(
              modifier = Modifier
                .weight(1f)
                .height(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (selected && dynamicUnlocked) spec.primary else spec.surfaceAlt)
                .clickable(enabled = dynamicUnlocked) { onSelectBrightness(mode) }
                .testTag("brightness_${mode.name.lowercase()}"),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = mode.label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected && dynamicUnlocked) spec.onPrimary else spec.ink
              )
            }
          }
        }
      }

      // Material You toggle
      Row(
        modifier = Modifier.fillMaxWidth().alpha(if (dynamicUnlocked) 1f else 0.45f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Material You", style = MaterialTheme.typography.titleSmall, color = spec.ink)
          Text("Pull wallpaper accent colors on Android 12+", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
        }
        Switch(
          checked = settings.materialYouEnabled,
          onCheckedChange = onToggleMaterialYou,
          enabled = dynamicUnlocked,
          modifier = Modifier.testTag("material_you_switch")
        )
      }

      // Extra Dark AMOLED toggle
      Row(
        modifier = Modifier.fillMaxWidth().alpha(if (dynamicUnlocked) 1f else 0.45f),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text("Extra Dark (AMOLED)", style = MaterialTheme.typography.titleSmall, color = spec.ink)
          Text("Use pure true-black backgrounds in dark mode", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
        }
        Switch(
          checked = settings.extraDarkAmoled,
          onCheckedChange = onToggleAmoled,
          enabled = dynamicUnlocked,
          modifier = Modifier.testTag("amoled_switch")
        )
      }
    }

    // Liquid Glass DataStore toggle (available across ALL 6 themes!)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(spec.surface)
        .border(1.dp, spec.border, RoundedCornerShape(22.dp))
        .padding(16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(spec.secondary),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = spec.primary)
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text("Liquid Glass", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = spec.ink)
        Text("Translucent frosted glass with specular rim across MiniPlayer, volume pill, and chips", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
      }
      Switch(
        checked = settings.liquidGlassEnabled,
        onCheckedChange = onToggleLiquidGlass,
        modifier = Modifier.testTag("liquid_glass_switch")
      )
    }

    Spacer(Modifier.height(120.dp))
  }
}

@Composable
private fun ThemeSwatchCard(
  themeId: AppThemeId,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val (bg, c1, c2) = when (themeId) {
    AppThemeId.DYNAMIC -> Triple(DynDarkBg, DynMint, Color(0xFF1F352E))
    AppThemeId.NEON_LIME -> Triple(LimeBg, LimeAccent, LimeCharcoal)
    AppThemeId.MINIMAL_WHITE -> Triple(MonoBg, MonoInk, Color(0xFFE5E7EB))
    AppThemeId.WARM_TERRACOTTA -> Triple(TerraBg, TerraAccent, TerraInk)
    AppThemeId.TEAL_YELLOW -> Triple(TealBg, TealPrimary, TealYellow)
    AppThemeId.NAVY_CORAL -> Triple(NavyBg, NavyPrimary, NavyCoral)
  }

  Column(
    modifier = modifier
      .clip(RoundedCornerShape(20.dp))
      .background(spec.surface)
      .border(if (selected) 2.5.dp else 1.dp, if (selected) spec.primary else spec.border, RoundedCornerShape(20.dp))
      .clickable { onClick() }
      .padding(12.dp)
      .testTag("theme_card_${themeId.name.lowercase()}")
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(64.dp)
        .clip(RoundedCornerShape(14.dp))
        .background(bg)
        .border(1.dp, Color.Black.copy(0.08f), RoundedCornerShape(14.dp))
        .padding(10.dp)
    ) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.align(Alignment.BottomStart)) {
        Box(Modifier.size(20.dp).clip(CircleShape).background(c1))
        Box(Modifier.size(20.dp).clip(CircleShape).background(c2))
      }
      if (selected) {
        Box(
          modifier = Modifier.align(Alignment.TopEnd).size(22.dp).clip(CircleShape).background(spec.primary),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = spec.onPrimary, modifier = Modifier.size(14.dp))
        }
      }
    }
    Spacer(Modifier.height(8.dp))
    Text(themeId.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = spec.ink, maxLines = 1)
    Text(
      text = if (themeId == AppThemeId.DYNAMIC) "Adaptive + AMOLED" else "Fixed layout system",
      style = MaterialTheme.typography.labelSmall,
      color = spec.mutedInk,
      maxLines = 1
    )
  }
}
