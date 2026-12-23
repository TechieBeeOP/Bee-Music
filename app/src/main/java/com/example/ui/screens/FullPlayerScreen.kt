
package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.Song
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeUiState
import java.util.Locale

@Composable
fun FullPlayerScreen(
    state: BeeUiState,
    onBack: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenQueue: () -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenOutputPicker: () -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onShareSong: (Song) -> Unit,
    onOverflow: (Song) -> Unit
) {
    val spec = LocalBeeThemeSpec.current
    val playback = state.playback
    val song = playback.currentSong

    // Full Light Liquid Glass is used across all six themes.
    // Each theme keeps its own accent color.
    val isGlass = true
    val accent = state.albumTint ?: spec.accent

    // Keep the player bright in every theme.
    val surfaceColor = Color(0xFFF9FFFF)
    val onSurfaceColor = Color(0xFF17282D)
    val onSurfaceVariantColor = Color(0xFF52676C)
    val outlineColor = accent.copy(alpha = 0.32f)
    val backgroundColor = Color(0xFFF1F8F8)

    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            accent.copy(alpha = 0.20f),
            Color(0xFFF7FBFB),
            backgroundColor,
            Color(0xFFEDF5F5)
        )
    )

    var dragAccumY by remember { mutableFloatStateOf(0f) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumY = 0f },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        dragAccumY += dragAmount
                    },
                    onDragEnd = {
                        if (dragAccumY > 140f) onBack()
                        dragAccumY = 0f
                    }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.22f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.16f, size.height * 0.22f),
                radius = size.width * 0.65f
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.13f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.18f),
                    radius = size.width * 0.50f
                ),
                center = Offset(size.width * 0.88f, size.height * 0.18f),
                radius = size.width * 0.50f
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.62f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.72f),
                    radius = size.width * 0.68f
                ),
                center = Offset(size.width * 0.50f, size.height * 0.72f),
                radius = size.width * 0.68f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                WaterGlassIconButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Back",
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    onClick = onBack
                )

                Column(
                    modifier = Modifier
                        .waterGlassSurface(
                            shape = RoundedCornerShape(22.dp),
                            isGlass = isGlass,
                            surface = surfaceColor,
                            accent = accent,
                            outline = outlineColor,
                            elevation = 5.dp
                        )
                        .clickable(onClick = onOpenOutputPicker)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "NOW PLAYING",
                        color = accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Speaker,
                            contentDescription = null,
                            tint = onSurfaceColor,
                            modifier = Modifier.size(14.dp)
                        )

                        Spacer(modifier = Modifier.width(5.dp))

                        Text(
                            text = "Phone speaker",
                            color = onSurfaceColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                WaterGlassIconButton(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = "More",
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    onClick = { song?.let(onOverflow) }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(1f)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = accent.copy(alpha = 0.28f),
                        spotColor = accent.copy(alpha = 0.28f)
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.90f),
                                accent.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.62f)
                            )
                        )
                    )
                    .border(
                        width = 3.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.98f),
                                accent.copy(alpha = 0.48f),
                                Color.White.copy(alpha = 0.72f)
                            )
                        ),
                        shape = CircleShape
                    )
                    .padding(6.dp)
                    .clip(CircleShape)
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { dragAccumX = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                dragAccumX += dragAmount
                            },
                            onDragEnd = {
                                when {
                                    dragAccumX < -90f -> onNext()
                                    dragAccumX > 90f -> onPrevious()
                                }
                                dragAccumX = 0f
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                if (state.settings.showAlbumArt && song != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(song.albumArtUri)
                            .crossfade(true)
                            .build(),
                        contentDescription = song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = song?.title?.take(2)?.uppercase().orEmpty(),
                        color = onSurfaceColor,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.12f)
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(44.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = song?.title ?: "No track selected",
                        color = onSurfaceColor,
                        fontSize = 27.sp,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = listOfNotNull(song?.artist, song?.album)
                            .filter { it.isNotBlank() }
                            .joinToString(" • ")
                            .ifBlank { "Bee Music" },
                        color = onSurfaceVariantColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                val isFav = song?.let { state.isFavorite(it.id) } == true

                WaterGlassIconButton(
                    icon = if (isFav) {
                        Icons.Rounded.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = "Favorite",
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = if (isFav) accent else onSurfaceColor,
                    onClick = { song?.let { onToggleFavorite(it.id) } }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            val duration = playback.durationMs.coerceAtLeast(1L)
            val position = playback.positionMs.coerceIn(0L, duration)

            Slider(
                value = position.toFloat() / duration.toFloat(),
                onValueChange = { fraction ->
                    onSeekTo((fraction * duration).toLong())
                },
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = outlineColor.copy(alpha = 0.35f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(position),
                    color = onSurfaceColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = formatDuration(duration),
                    color = onSurfaceColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (playback.shuffleEnabled) accent else onSurfaceColor,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleShuffle)
                )

                WaterGlassIconButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = "Previous",
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    size = 56,
                    shape = RoundedCornerShape(18.dp),
                    onClick = onPrevious
                )

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(22.dp),
                            ambientColor = accent.copy(alpha = 0.32f),
                            spotColor = accent.copy(alpha = 0.32f)
                        )
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.88f),
                                    accent.copy(alpha = 0.72f),
                                    accent.copy(alpha = 0.54f)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.96f),
                                    accent.copy(alpha = 0.48f),
                                    Color.White.copy(alpha = 0.55f)
                                )
                            ),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playback.isPlaying) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = if (playback.isPlaying) "Pause" else "Play",
                        tint = Color(0xFF17282D),
                        modifier = Modifier.size(36.dp)
                    )
                }

                WaterGlassIconButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = "Next",
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    size = 56,
                    shape = RoundedCornerShape(18.dp),
                    onClick = onNext
                )

                val repeatModeValue = playback.repeatMode.toString()
                val isRepeatOne =
                    repeatModeValue.endsWith("ONE") || repeatModeValue == "1"
                val isRepeatOff =
                    repeatModeValue.endsWith("OFF") || repeatModeValue == "0"

                val repeatIcon = if (isRepeatOne) {
                    Icons.Rounded.RepeatOne
                } else {
                    Icons.Rounded.Repeat
                }

                val repeatTint = if (!isRepeatOff) accent else onSurfaceColor

                Icon(
                    imageVector = repeatIcon,
                    contentDescription = "Repeat",
                    tint = repeatTint,
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onCycleRepeat)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeDown,
                    contentDescription = null,
                    tint = onSurfaceColor,
                    modifier = Modifier.size(20.dp)
                )

                Slider(
                    value = state.volumeFraction,
                    onValueChange = onVolumeChange,
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = outlineColor.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )

                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = onSurfaceColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WaterPlayerActionTile(
                    label = "Sleep",
                    icon = Icons.Rounded.Bedtime,
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    onClick = onOpenSleepTimer,
                    modifier = Modifier.weight(1f)
                )

                WaterPlayerActionTile(
                    label = "Equalizer",
                    icon = Icons.Rounded.GraphicEq,
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    onClick = onOpenEqualizer,
                    modifier = Modifier.weight(1f)
                )

                WaterPlayerActionTile(
                    label = "Share",
                    icon = Icons.Rounded.Share,
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    onClick = { song?.let(onShareSong) },
                    modifier = Modifier.weight(1f)
                )

                WaterPlayerActionTile(
                    label = "Queue",
                    icon = Icons.Rounded.QueueMusic,
                    isGlass = isGlass,
                    surface = surfaceColor,
                    accent = accent,
                    border = outlineColor,
                    tint = onSurfaceColor,
                    onClick = onOpenQueue,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val previewLine = state.currentLyrics.firstOrNull()?.text
                ?: "Tap to view or import synced lyrics"

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .waterGlassSurface(
                        shape = RoundedCornerShape(20.dp),
                        isGlass = isGlass,
                        surface = surfaceColor,
                        accent = accent,
                        outline = outlineColor,
                        elevation = 5.dp
                    )
                    .clickable(onClick = onOpenLyrics)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lyrics,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Lyrics",
                        color = onSurfaceColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = previewLine,
                        color = onSurfaceVariantColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = onSurfaceVariantColor
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

private fun Modifier.waterGlassSurface(
    shape: Shape,
    isGlass: Boolean,
    surface: Color,
    accent: Color,
    outline: Color,
    elevation: Dp = 0.dp
): Modifier {
    val base = if (elevation > 0.dp && isGlass) {
        this.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = accent.copy(alpha = 0.16f),
            spotColor = accent.copy(alpha = 0.16f)
        )
    } else {
        this
    }

    return base
        .clip(shape)
        .background(
            if (isGlass) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.78f),
                        surface.copy(alpha = 0.58f),
                        accent.copy(alpha = 0.13f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        surface.copy(alpha = 0.96f),
                        surface.copy(alpha = 0.96f)
                    )
                )
            }
        )
        .border(
            width = if (isGlass) 1.5.dp else 1.dp,
            brush = Brush.linearGradient(
                colors = if (isGlass) {
                    listOf(
                        Color.White.copy(alpha = 0.98f),
                        accent.copy(alpha = 0.38f),
                        Color.White.copy(alpha = 0.72f)
                    )
                } else {
                    listOf(
                        outline.copy(alpha = 0.65f),
                        outline.copy(alpha = 0.65f)
                    )
                }
            ),
            shape = shape
        )
}

@Composable
private fun WaterGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    isGlass: Boolean,
    surface: Color,
    accent: Color,
    border: Color,
    tint: Color,
    onClick: () -> Unit,
    size: Int = 44,
    shape: Shape = CircleShape
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .waterGlassSurface(
                shape = shape,
                isGlass = isGlass,
                surface = surface,
                accent = accent,
                outline = border,
                elevation = if (isGlass) 5.dp else 0.dp
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size((size * 0.52f).dp)
        )
    }
}

@Composable
private fun WaterPlayerActionTile(
    label: String,
    icon: ImageVector,
    isGlass: Boolean,
    surface: Color,
    accent: Color,
    border: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .waterGlassSurface(
                shape = RoundedCornerShape(18.dp),
                isGlass = isGlass,
                surface = surface,
                accent = accent,
                outline = border,
                elevation = if (isGlass) 4.dp else 0.dp
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )

        Text(
            text = label,
            color = tint,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
