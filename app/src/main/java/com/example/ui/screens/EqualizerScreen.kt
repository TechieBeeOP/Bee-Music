package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppThemeId
import com.example.data.model.EqPresetOption
import com.example.data.model.ReverbPresetOption
import com.example.ui.components.AlbumArtwork
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeUiState
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val BAND_LABELS = listOf("60Hz", "230Hz", "910Hz", "3.6kHz", "14kHz")

@Composable
fun EqualizerScreen(
  state: BeeUiState,
  onBack: () -> Unit,
  onToggleEnabled: (Boolean) -> Unit,
  onSelectPreset: (EqPresetOption) -> Unit,
  onUpdateBand: (Int, Int) -> Unit,
  onBassBoostChange: (Int) -> Unit,
  onVirtualizerChange: (Int) -> Unit,
  onSelectReverb: (ReverbPresetOption) -> Unit,
  onReset: () -> Unit,
  onOpenSystemEq: () -> Unit,
  onTogglePlayPause: () -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val eq = state.settings.eq
  var showReverbMenu by remember { mutableStateOf(false) }

  val barActiveColor = when (spec.id) {
    AppThemeId.NAVY_CORAL -> spec.accent
    else -> spec.primary
  }
  val dialActiveColor = when (spec.id) {
    AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL -> spec.accent
    else -> spec.primary
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
      .statusBarsPadding()
      .navigationBarsPadding()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (spec.id == AppThemeId.MINIMAL_WHITE) Color.Transparent else spec.surface)
            .border(1.dp, if (spec.id == AppThemeId.MINIMAL_WHITE) Color.Transparent else spec.border, RoundedCornerShape(14.dp))
            .testTag("eq_back_button")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = spec.ink)
        }
        Spacer(Modifier.width(12.dp))
        Text("Equalizer", style = MaterialTheme.typography.headlineSmall, color = spec.ink)
      }
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = onReset, modifier = Modifier.testTag("eq_reset_button")) {
          Icon(Icons.Rounded.Refresh, contentDescription = "Reset equalizer", tint = spec.mutedInk)
        }
        Switch(
          checked = eq.enabled,
          onCheckedChange = onToggleEnabled,
          colors = SwitchDefaults.colors(
            checkedThumbColor = if (spec.id == AppThemeId.TEAL_YELLOW) spec.primary else Color.White,
            checkedTrackColor = dialActiveColor
          ),
          modifier = Modifier.testTag("eq_master_switch")
        )
      }
    }

    // Presets row
    Column {
      if (spec.id == AppThemeId.TEAL_YELLOW) {
        Text("Presets", style = MaterialTheme.typography.labelLarge, color = spec.mutedInk, modifier = Modifier.padding(bottom = 6.dp))
      }
      Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        EqPresetOption.entries.forEach { preset ->
          val selected = eq.preset == preset
          val chipBg = when {
            !selected -> spec.surface
            spec.id in listOf(AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL) -> spec.accent
            else -> spec.primary
          }
          val chipFg = when {
            !selected -> spec.ink
            spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.TEAL_YELLOW) -> spec.ink
            else -> Color.White
          }
          Box(
            modifier = Modifier
              .height(38.dp)
              .clip(CircleShape)
              .background(chipBg)
              .border(1.dp, if (selected) Color.Transparent else spec.border, CircleShape)
              .clickable { onSelectPreset(preset) }
              .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(preset.label, style = MaterialTheme.typography.labelLarge, color = chipFg)
          }
        }
      }
    }

    // 5-band vertical EQ panel
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(22.dp))
        .background(if (spec.id == AppThemeId.TEAL_YELLOW) spec.background else spec.surface)
        .border(if (spec.id == AppThemeId.TEAL_YELLOW) 0.dp else 1.dp, spec.border, RoundedCornerShape(22.dp))
        .padding(16.dp)
    ) {
      if (spec.id == AppThemeId.NAVY_CORAL) {
        Text("AUDIO BANDS • 5-BAND EQ", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = spec.mutedInk, modifier = Modifier.padding(bottom = 10.dp))
      }
      Row(modifier = Modifier.fillMaxWidth().height(250.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
        eq.bandLevelsDb.forEachIndexed { idx, db ->
          Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
          ) {
            val labelText = if (db > 0) "+$db dB" else "$db dB"
            if (spec.usesEqBadgePills) {
              Box(
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(spec.surfaceAlt).padding(horizontal = 6.dp, vertical = 2.dp)
              ) {
                Text(labelText, style = MaterialTheme.typography.labelSmall, color = spec.ink)
              }
            } else {
              Text(labelText, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = spec.ink)
            }
            Spacer(Modifier.height(8.dp))
            Box(
              modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(idx) {
                  detectTapGestures { offset ->
                    val frac = 1f - (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onUpdateBand(idx, (frac * 24f - 12f).roundToInt())
                  }
                }
                .pointerInput(idx) {
                  detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val frac = 1f - (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onUpdateBand(idx, (frac * 24f - 12f).roundToInt())
                  }
                }
            ) {
              Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val padY = 10.dp.toPx()
                val usableH = (size.height - padY * 2).coerceAtLeast(1f)
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                // Gridlines (+12, 0, -12)
                for (g in listOf(0f, 0.5f, 1f)) {
                  val gy = padY + g * usableH
                  drawLine(spec.border, Offset(4.dp.toPx(), gy), Offset(size.width - 4.dp.toPx(), gy), strokeWidth = 1.dp.toPx(), pathEffect = dash)
                }
                val frac = ((db + 12f) / 24f).coerceIn(0f, 1f)
                val thumbY = padY + (1f - frac) * usableH
                val trackColor = spec.ink.copy(alpha = 0.14f)
                drawLine(trackColor, Offset(cx, padY), Offset(cx, size.height - padY), strokeWidth = 7.dp.toPx(), cap = StrokeCap.Round)
                drawLine(
                  if (eq.enabled) barActiveColor else spec.mutedInk,
                  Offset(cx, thumbY),
                  Offset(cx, size.height - padY),
                  strokeWidth = 7.dp.toPx(),
                  cap = StrokeCap.Round
                )
                // Thumb styling matching each theme
                when (spec.id) {
                  AppThemeId.NAVY_CORAL -> {
                    drawCircle(spec.primary, radius = 11.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(spec.accent, radius = 4.5.dp.toPx(), center = Offset(cx, thumbY))
                  }
                  AppThemeId.WARM_TERRACOTTA -> {
                    drawCircle(spec.ink, radius = 11.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(Color.White, radius = 9.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(spec.ink, radius = 3.dp.toPx(), center = Offset(cx, thumbY))
                  }
                  AppThemeId.NEON_LIME -> {
                    drawCircle(spec.primary.copy(alpha = 0.45f), radius = 14.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(spec.ink, radius = 10.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(spec.primary, radius = 4.dp.toPx(), center = Offset(cx, thumbY))
                  }
                  AppThemeId.TEAL_YELLOW -> {
                    drawCircle(Color.White, radius = 11.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(spec.accent, radius = 8.5.dp.toPx(), center = Offset(cx, thumbY))
                  }
                  else -> {
                    drawCircle(Color.White, radius = 10.dp.toPx(), center = Offset(cx, thumbY))
                    drawCircle(if (spec.id == AppThemeId.MINIMAL_WHITE) spec.ink else Color.White, radius = 7.dp.toPx(), center = Offset(cx, thumbY))
                  }
                }
              }
            }
            Spacer(Modifier.height(6.dp))
            Text(BAND_LABELS[idx], style = MaterialTheme.typography.labelSmall, color = spec.mutedInk)
          }
        }
      }
    }

    // 2-column circular arc dials: Bass Boost & Virtualizer
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      EqArcDialCard(
        title = "Bass Boost",
        percent = eq.bassBoostPercent,
        activeColor = dialActiveColor,
        showSpeakerIcon = spec.id == AppThemeId.TEAL_YELLOW,
        isVirtualizer = false,
        onChange = onBassBoostChange,
        modifier = Modifier.weight(1f)
      )
      EqArcDialCard(
        title = "Virtualizer",
        percent = eq.virtualizerPercent,
        activeColor = dialActiveColor,
        showSpeakerIcon = spec.id == AppThemeId.TEAL_YELLOW,
        isVirtualizer = true,
        onChange = onVirtualizerChange,
        modifier = Modifier.weight(1f)
      )
    }

    // Reverb selector card
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(spec.surface)
        .border(1.dp, spec.border, RoundedCornerShape(18.dp))
        .clickable { showReverbMenu = true }
        .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = spec.ink)
          Spacer(Modifier.width(12.dp))
          Column {
            Text("Reverb", style = MaterialTheme.typography.labelMedium, color = spec.mutedInk)
            Text(eq.reverb.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = spec.ink)
          }
        }
        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Choose reverb", tint = spec.mutedInk)
      }
      DropdownMenu(expanded = showReverbMenu, onDismissRequest = { showReverbMenu = false }) {
        ReverbPresetOption.entries.forEach { opt ->
          DropdownMenuItem(text = { Text(opt.label) }, onClick = { onSelectReverb(opt); showReverbMenu = false })
        }
      }
    }

    // System Equalizer / Dolby Atmos trigger
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(18.dp))
        .background(spec.surfaceAlt)
        .clickable { onOpenSystemEq() }
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag("eq_dolby_system_button"),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.SurroundSound, contentDescription = null, tint = spec.primary)
        Spacer(Modifier.width(12.dp))
        Column {
          Text("System Equalizer / Dolby Atmos", style = MaterialTheme.typography.titleSmall, color = spec.ink)
          Text("Open device sound effects panel", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
        }
      }
      Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = spec.mutedInk)
    }

    // Teal Yellow compact MiniPlayer strip inside EQ screen
    if (spec.showsMiniEqPlayerInEq && state.playback.currentSong != null) {
      val s = state.playback.currentSong
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(16.dp))
          .background(spec.surface)
          .border(1.dp, spec.border, RoundedCornerShape(16.dp))
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        AlbumArtwork(s.albumArtUri, modifier = Modifier.size(36.dp), shape = RoundedCornerShape(8.dp))
        Spacer(Modifier.width(10.dp))
        Text("${s.title} • Playback", style = MaterialTheme.typography.labelLarge, color = spec.ink, modifier = Modifier.weight(1f), maxLines = 1)
        IconButton(onClick = onTogglePlayPause) {
          Icon(if (state.playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, tint = spec.ink)
        }
      }
    }

    Spacer(Modifier.height(16.dp))
  }
}

@Composable
private fun EqArcDialCard(
  title: String,
  percent: Int,
  activeColor: Color,
  showSpeakerIcon: Boolean,
  isVirtualizer: Boolean,
  onChange: (Int) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(22.dp))
      .background(spec.surface)
      .border(1.dp, spec.border, RoundedCornerShape(22.dp))
      .padding(14.dp),
    horizontalAlignment = if (spec.usesTopLeftDialLabels) Alignment.Start else Alignment.CenterHorizontally
  ) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = spec.mutedInk)
    if (spec.usesTopLeftDialLabels) {
      Text("$percent%", style = MaterialTheme.typography.titleLarge, color = spec.ink)
    }
    Spacer(Modifier.height(6.dp))
    Box(
      modifier = Modifier
        .size(116.dp)
        .align(Alignment.CenterHorizontally)
        .pointerInput(Unit) {
          detectDragGestures { change, _ ->
            change.consume()
            val cx = size.width / 2f
            val cy = size.height / 2f
            val angleDeg = (atan2(change.position.y - cy, change.position.x - cx) * 180.0 / PI).toFloat()
            val normalized = ((angleDeg + 360f - 135f) % 360f).coerceIn(0f, 270f)
            onChange(((normalized / 270f) * 100f).roundToInt().coerceIn(0, 100))
          }
        },
      contentAlignment = Alignment.Center
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val strokeW = 7.dp.toPx()
        val inset = strokeW * 1.8f
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val topLeft = Offset(inset, inset)
        if (spec.usesTickedDials) {
          val tickCount = 15
          val outerR = size.minDimension * 0.49f
          val innerR = size.minDimension * 0.43f
          for (i in 0..tickCount) {
            val deg = 135f + (i.toFloat() / tickCount) * 270f
            val rad = deg * PI / 180.0
            val p1 = Offset(center.x + (cos(rad) * innerR).toFloat(), center.y + (sin(rad) * innerR).toFloat())
            val p2 = Offset(center.x + (cos(rad) * outerR).toFloat(), center.y + (sin(rad) * outerR).toFloat())
            drawLine(spec.border, p1, p2, strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
          }
        }
        drawArc(
          color = spec.ink.copy(alpha = 0.12f),
          startAngle = 135f,
          sweepAngle = 270f,
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        drawArc(
          color = activeColor,
          startAngle = 135f,
          sweepAngle = 270f * (percent / 100f),
          useCenter = false,
          topLeft = topLeft,
          size = arcSize,
          style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
      }
      if (!spec.usesTopLeftDialLabels) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("$percent%", style = MaterialTheme.typography.titleLarge, color = spec.ink)
          if (showSpeakerIcon) {
            Icon(
              imageVector = if (isVirtualizer) Icons.Rounded.Headphones else Icons.Rounded.Speaker,
              contentDescription = null,
              tint = spec.ink,
              modifier = Modifier.size(16.dp)
            )
          }
        }
      }
    }
  }
}
