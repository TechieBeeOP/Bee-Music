package com.bee.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bee.music.data.Song
import com.bee.music.ui.components.liquidGlass
import com.bee.music.ui.theme.BeeThemeType
import com.bee.music.ui.theme.LocalBeeTheme

@Composable
fun FullPlayerScreen(
    song: Song,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    isShuffle: Boolean,
    isRepeat: Boolean,
    isFavorite: Boolean,
    onSeek: (Long) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onCollapse: () -> Unit
) {
    val theme = LocalBeeTheme.current

    val artShape: Shape = when (theme) {
        BeeThemeType.NAVY_CORAL -> CircleShape
        BeeThemeType.WARM_TERRACOTTA -> RoundedCornerShape(topStart = 120.dp, topEnd = 120.dp, bottomStart = 24.dp, bottomEnd = 24.dp)
        BeeThemeType.NEON_LIME -> RoundedCornerShape(10.dp)
        BeeThemeType.MINIMAL_WHITE -> RoundedCornerShape(18.dp)
        BeeThemeType.TEAL_YELLOW -> RoundedCornerShape(36.dp)
        BeeThemeType.DYNAMIC -> RoundedCornerShape(28.dp)
    }

    val playButtonShape: Shape = when (theme) {
        BeeThemeType.NEON_LIME -> RoundedCornerShape(14.dp)
        BeeThemeType.MINIMAL_WHITE -> CircleShape
        BeeThemeType.WARM_TERRACOTTA -> RoundedCornerShape(26.dp)
        BeeThemeType.TEAL_YELLOW -> RoundedCornerShape(22.dp)
        BeeThemeType.NAVY_CORAL -> CircleShape
        BeeThemeType.DYNAMIC -> CircleShape
    }

    val isLeftAlignedInfo = theme == BeeThemeType.MINIMAL_WHITE || theme == BeeThemeType.NEON_LIME
    val useControlDock = theme == BeeThemeType.TEAL_YELLOW || theme == BeeThemeType.NAVY_CORAL || theme == BeeThemeType.WARM_TERRACOTTA

    val bgBrush = when (theme) {
        BeeThemeType.WARM_TERRACOTTA -> Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f), MaterialTheme.colorScheme.background)
        )
        BeeThemeType.TEAL_YELLOW -> Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f), MaterialTheme.colorScheme.background)
        )
        BeeThemeType.NAVY_CORAL -> Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f), MaterialTheme.colorScheme.background)
        )
        BeeThemeType.NEON_LIME -> Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f), MaterialTheme.colorScheme.background)
        )
        else -> Brush.verticalGradient(
            listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onCollapse) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Minimize",
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = "NOW PLAYING",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(onClick = onOpenEqualizer) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Dolby Atmos",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth(if (theme == BeeThemeType.NAVY_CORAL) 0.84f else 1f)
                .aspectRatio(1f)
                .then(
                    when (theme) {
                        BeeThemeType.NEON_LIME -> Modifier.border(3.dp, MaterialTheme.colorScheme.primary, artShape)
                        BeeThemeType.MINIMAL_WHITE -> Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, artShape)
                        BeeThemeType.NAVY_CORAL -> Modifier.border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), artShape)
                        else -> Modifier
                    }
                )
                .liquidGlass(
                    shape = artShape,
                    baseColor = MaterialTheme.colorScheme.surfaceVariant,
                    alpha = 0.72f
                ),
            contentAlignment = Alignment.Center
        ) {
            if (song.albumArtUri != null) {
                AsyncImage(
                    model = song.albumArtUri,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(artShape)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(96.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        val controlsContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = if (isLeftAlignedInfo) Alignment.Start else Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = if (isLeftAlignedInfo) Alignment.Start else Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = if (isLeftAlignedInfo) TextAlign.Start else TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = song.artist,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val safeDuration = durationMs.coerceAtLeast(1L)
                val sliderValue = (positionMs.coerceIn(0L, safeDuration)).toFloat() / safeDuration.toFloat()

                Slider(
                    value = sliderValue,
                    onValueChange = { fraction -> onSeek((fraction * safeDuration).toLong()) },
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatTime(positionMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatTime(safeDuration), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (isShuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onPrevious, modifier = Modifier.size(52.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Previous",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Surface(
                        shape = playButtonShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = if (theme == BeeThemeType.NEON_LIME) Modifier.size(width = 88.dp, height = 60.dp) else Modifier.size(72.dp),
                        onClick = onPlayPause
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                    IconButton(onClick = onNext, modifier = Modifier.size(52.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    IconButton(onClick = onToggleRepeat) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            tint = if (isRepeat) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (useControlDock) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .liquidGlass(
                        shape = RoundedCornerShape(28.dp),
                        baseColor = MaterialTheme.colorScheme.surface,
                        alpha = 0.72f
                    )
                    .padding(18.dp)
            ) {
                controlsContent()
            }
        } else {
            controlsContent()
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
