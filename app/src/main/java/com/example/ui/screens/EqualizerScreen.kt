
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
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

private val EqGlassBackground = Color(0xFFF1F8F8)
private val EqGlassSurface = Color(0xDFFFFFFF)
private val EqGlassHighlight = Color(0xF5FFFFFF)
private val EqGlassBorder = Color(0xBFFFFFFF)
private val EqGlassInk = Color(0xFF17282D)
private val EqGlassMuted = Color(0xFF60757A)
private val EqGlassTrack = Color(0xFFE0EAEA)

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
    val accent = spec.primary
    var showReverbMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EqGlassBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(15.dp))
                        .background(EqGlassSurface)
                        .border(
                            1.dp,
                            EqGlassBorder,
                            RoundedCornerShape(15.dp)
                        )
                        .testTag("eq_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = EqGlassInk
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    "Equalizer",
                    style = MaterialTheme.typography.headlineSmall,
                    color = EqGlassInk
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("eq_reset_button")
                ) {
                    Icon(
                        Icons.Rounded.Refresh,
                        contentDescription = "Reset equalizer",
                        tint = EqGlassMuted
                    )
                }

                Switch(
                    checked = eq.enabled,
                    onCheckedChange = onToggleEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accent,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = EqGlassTrack,
                        uncheckedBorderColor = EqGlassBorder
                    ),
                    modifier = Modifier.testTag("eq_master_switch")
                )
            }
        }

        Column {
            Text(
                "Presets",
                style = MaterialTheme.typography.labelLarge,
                color = EqGlassMuted,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EqPresetOption.entries.forEach { preset ->
                    val selected = eq.preset == preset

                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) accent else EqGlassSurface
                            )
                            .border(
                                1.dp,
                                if (selected) {
                                    accent.copy(alpha = 0.25f)
                                } else {
                                    EqGlassBorder
                                },
                                CircleShape
                            )
                            .clickable { onSelectPreset(preset) }
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            preset.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) spec.onPrimary else EqGlassInk
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            EqGlassHighlight,
                            EqGlassSurface,
                            Color(0xFFEAF3F3)
                        )
                    )
                )
                .border(
                    1.dp,
                    EqGlassBorder,
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp)
        ) {
            Text(
                "FREQUENCY BANDS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = EqGlassMuted,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                eq.bandLevelsDb.forEachIndexed { idx, db ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val labelText = if (db > 0) "+$db dB" else "$db dB"

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(accent.copy(alpha = 0.10f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                labelText,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = EqGlassInk
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .pointerInput(idx) {
                                    detectTapGestures { offset ->
                                        val frac = 1f - (
                                            offset.y / size.height.toFloat()
                                        ).coerceIn(0f, 1f)

                                        onUpdateBand(
                                            idx,
                                            (frac * 24f - 12f).roundToInt()
                                        )
                                    }
                                }
                                .pointerInput(idx) {
                                    detectVerticalDragGestures { change, _ ->
                                        change.consume()

                                        val frac = 1f - (
                                            change.position.y / size.height.toFloat()
                                        ).coerceIn(0f, 1f)

                                        onUpdateBand(
                                            idx,
                                            (frac * 24f - 12f).roundToInt()
                                        )
                                    }
                                }
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val padY = 10.dp.toPx()
                                val usableH = (
                                    size.height - padY * 2
                                ).coerceAtLeast(1f)

                                val dash = PathEffect.dashPathEffect(
                                    floatArrayOf(6f, 6f)
                                )

                                for (g in listOf(0f, 0.5f, 1f)) {
                                    val gy = padY + g * usableH

                                    drawLine(
                                        EqGlassBorder,
                                        Offset(4.dp.toPx(), gy),
                                        Offset(size.width - 4.dp.toPx(), gy),
                                        strokeWidth = 1.dp.toPx(),
                                        pathEffect = dash
                                    )
                                }

                                val frac = (
                                    (db + 12f) / 24f
                                ).coerceIn(0f, 1f)

                                val thumbY = padY + (1f - frac) * usableH

                                drawLine(
                                    EqGlassTrack,
                                    Offset(cx, padY),
                                    Offset(cx, size.height - padY),
                                    strokeWidth = 7.dp.toPx(),
                                    cap = StrokeCap.Round
                                )

                                drawLine(
                                    if (eq.enabled) {
                                        accent
                                    } else {
                                        EqGlassMuted.copy(alpha = 0.45f)
                                    },
                                    Offset(cx, thumbY),
                                    Offset(cx, size.height - padY),
                                    strokeWidth = 7.dp.toPx(),
                                    cap = StrokeCap.Round
                                )

                                drawCircle(
                                    accent.copy(alpha = 0.15f),
                                    radius = 15.dp.toPx(),
                                    center = Offset(cx, thumbY)
                                )

                                drawCircle(
                                    Color.White,
                                    radius = 11.dp.toPx(),
                                    center = Offset(cx, thumbY)
                                )

                                drawCircle(
                                    accent,
                                    radius = 7.dp.toPx(),
                                    center = Offset(cx, thumbY)
                                )

                                drawCircle(
                                    Color.White,
                                    radius = 3.dp.toPx(),
                                    center = Offset(cx, thumbY)
                                )
                            }
                        }

                        Spacer(Modifier.height(6.dp))

                        Text(
                            BAND_LABELS[idx],
                            style = MaterialTheme.typography.labelSmall,
                            color = EqGlassMuted
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EqArcDialCard(
                title = "Bass Boost",
                percent = eq.bassBoostPercent,
                activeColor = accent,
                showSpeakerIcon = false,
                isVirtualizer = false,
                onChange = onBassBoostChange,
                modifier = Modifier.weight(1f)
            )

            EqArcDialCard(
                title = "Virtualizer",
                percent = eq.virtualizerPercent,
                activeColor = accent,
                showSpeakerIcon = true,
                isVirtualizer = true,
                onChange = onVirtualizerChange,
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            EqGlassHighlight,
                            EqGlassSurface
                        )
                    )
                )
                .border(
                    1.dp,
                    EqGlassBorder,
                    RoundedCornerShape(20.dp)
                )
                .clickable { showReverbMenu = true }
                .padding(horizontal = 16.dp, vertical = 15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = accent
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column {
                        Text(
                            "Reverb",
                            style = MaterialTheme.typography.labelMedium,
                            color = EqGlassMuted
                        )

                        Text(
                            eq.reverb.label,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = EqGlassInk
                        )
                    }
                }

                Icon(
                    Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Choose reverb",
                    tint = EqGlassMuted
                )
            }

            DropdownMenu(
                expanded = showReverbMenu,
                onDismissRequest = { showReverbMenu = false }
            ) {
                ReverbPresetOption.entries.forEach { opt ->
                    DropdownMenuItem(
                        text = { Text(opt.label) },
                        onClick = {
                            onSelectReverb(opt)
                            showReverbMenu = false
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            EqGlassHighlight,
                            EqGlassSurface
                        )
                    )
                )
                .border(
                    1.dp,
                    EqGlassBorder,
                    RoundedCornerShape(20.dp)
                )
                .clickable { onOpenSystemEq() }
                .padding(horizontal = 16.dp, vertical = 15.dp)
                .testTag("eq_dolby_system_button"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.SurroundSound,
                        contentDescription = null,
                        tint = accent
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        "System Equalizer / Dolby Atmos",
                        style = MaterialTheme.typography.titleSmall,
                        color = EqGlassInk
                    )

                    Text(
                        "Open device sound effects panel",
                        style = MaterialTheme.typography.bodySmall,
                        color = EqGlassMuted
                    )
                }
            }

            Icon(
                Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = EqGlassMuted
            )
        }

        if (state.playback.currentSong != null) {
            val song = state.playback.currentSong

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                EqGlassHighlight,
                                EqGlassSurface
                            )
                        )
                    )
                    .border(
                        1.dp,
                        EqGlassBorder,
                        RoundedCornerShape(18.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtwork(
                    song.albumArtUri,
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(10.dp)
                )

                Spacer(Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        song.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = EqGlassInk,
                        maxLines = 1
                    )

                    Text(
                        "Playback",
                        style = MaterialTheme.typography.labelSmall,
                        color = EqGlassMuted
                    )
                }

                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        if (state.playback.isPlaying) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = if (state.playback.isPlaying) {
                            "Pause"
                        } else {
                            "Play"
                        },
                        tint = accent
                    )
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        EqGlassHighlight,
                        EqGlassSurface,
                        Color(0xFFEAF3F3)
                    )
                )
            )
            .border(
                1.dp,
                EqGlassBorder,
                RoundedCornerShape(24.dp)
            )
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = EqGlassMuted
        )

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .size(116.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()

                        val cx = size.width / 2f
                        val cy = size.height / 2f

                        val angleDeg = (
                            atan2(
                                change.position.y - cy,
                                change.position.x - cx
                            ) * 180.0 / PI
                        ).toFloat()

                        val normalized = (
                            (angleDeg + 360f - 135f) % 360f
                        ).coerceIn(0f, 270f)

                        onChange(
                            (
                                (normalized / 270f) * 100f
                            ).roundToInt().coerceIn(0, 100)
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 7.dp.toPx()
                val inset = strokeW * 1.8f
                val arcSize = Size(
                    size.width - inset * 2,
                    size.height - inset * 2
                )
                val topLeft = Offset(inset, inset)

                val tickCount = 15
                val outerR = size.minDimension * 0.49f
                val innerR = size.minDimension * 0.43f

                for (i in 0..tickCount) {
                    val deg = 135f + (
                        i.toFloat() / tickCount
                    ) * 270f

                    val rad = deg * PI / 180.0

                    val p1 = Offset(
                        center.x + (cos(rad) * innerR).toFloat(),
                        center.y + (sin(rad) * innerR).toFloat()
                    )

                    val p2 = Offset(
                        center.x + (cos(rad) * outerR).toFloat(),
                        center.y + (sin(rad) * outerR).toFloat()
                    )

                    drawLine(
                        EqGlassBorder,
                        p1,
                        p2,
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                drawArc(
                    color = EqGlassTrack,
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = strokeW,
                        cap = StrokeCap.Round
                    )
                )

                drawArc(
                    color = activeColor,
                    startAngle = 135f,
                    sweepAngle = 270f * (percent / 100f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = strokeW,
                        cap = StrokeCap.Round
                    )
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "$percent%",
                    style = MaterialTheme.typography.titleLarge,
                    color = EqGlassInk
                )

                if (showSpeakerIcon) {
                    Icon(
                        imageVector = if (isVirtualizer) {
                            Icons.Rounded.Headphones
                        } else {
                            Icons.Rounded.Speaker
                        },
                        contentDescription = null,
                        tint = activeColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
