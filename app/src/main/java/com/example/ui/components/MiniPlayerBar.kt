
package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppThemeId
import com.example.data.model.PlaybackSnapshot
import com.example.ui.theme.LocalAlbumTint
import com.example.ui.theme.LocalBeeThemeSpec

@Composable
fun MiniPlayerBar(
    playback: PlaybackSnapshot,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    val song = playback.currentSong ?: return
    val spec = LocalBeeThemeSpec.current
    val albumTint = LocalAlbumTint.current

    val progress = (
        playback.positionMs.toFloat() /
            playback.durationMs.coerceAtLeast(1L).toFloat()
        ).coerceIn(0f, 1f)

    // Same light glass design for all six themes.
    val accent = if (spec.id == AppThemeId.DYNAMIC) {
        albumTint ?: spec.accent
    } else {
        spec.accent
    }

    val shape = RoundedCornerShape(28.dp)
    val ink = Color(0xFF183036)
    val mutedInk = Color(0xFF60777C)

    val glassBackground = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.96f),
            Color(0xFFF9FFFF).copy(alpha = 0.91f),
            accent.copy(alpha = 0.13f)
        )
    )

    val glassBorder = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.98f),
            accent.copy(alpha = 0.32f),
            Color.White.copy(alpha = 0.78f),
            accent.copy(alpha = 0.22f)
        )
    )

    val playButtonBackground = Brush.verticalGradient(
        colors = listOf(
            Color.White,
            accent.copy(alpha = 0.92f),
            accent
        )
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .shadow(
                elevation = 15.dp,
                shape = shape,
                ambientColor = accent.copy(alpha = 0.13f),
                spotColor = Color(0xFF49636A).copy(alpha = 0.17f)
            )
            .clip(shape)
            .background(glassBackground)
            .border(
                width = 1.35.dp,
                brush = glassBorder,
                shape = shape
            )
            .clickable { onClick() }
            .testTag("mini_player_bar")
    ) {
        // Soft glass highlight.
        Canvas(
            modifier = Modifier.matchParentSize()
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.72f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.16f, size.height * 0.08f),
                    radius = size.width * 0.62f
                ),
                center = Offset(size.width * 0.16f, size.height * 0.08f),
                radius = size.width * 0.62f
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.88f),
                    radius = size.width * 0.48f
                ),
                center = Offset(size.width * 0.92f, size.height * 0.88f),
                radius = size.width * 0.48f
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 10.dp,
                        end = 7.dp,
                        top = 8.dp,
                        bottom = 5.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Album artwork.
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .shadow(
                            elevation = 4.dp,
                            shape = CircleShape,
                            ambientColor = accent.copy(alpha = 0.18f)
                        )
                        .clip(CircleShape)
                        .border(
                            width = 1.4.dp,
                            color = Color.White.copy(alpha = 0.95f),
                            shape = CircleShape
                        )
                ) {
                    AlbumArtwork(
                        model = song.albumArtUri,
                        shape = CircleShape,
                        modifier = Modifier.matchParentSize()
                    )
                }

                Spacer(Modifier.width(10.dp))

                // Song information.
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    TwoToneTitleText(
                        title = song.title,
                        primaryColor = ink,
                        accentColor = accent,
                        useTwoTone = spec.useTwoToneTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 1
                    )

                    Text(
                        text = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Previous.
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("mini_prev_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_previous),
                        tint = ink,
                        modifier = Modifier.size(23.dp)
                    )
                }

                // Play / Pause.
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .shadow(
                            elevation = 5.dp,
                            shape = CircleShape,
                            ambientColor = accent.copy(alpha = 0.28f)
                        )
                        .clip(CircleShape)
                        .background(playButtonBackground)
                        .border(
                            width = 1.3.dp,
                            color = Color.White.copy(alpha = 0.92f),
                            shape = CircleShape
                        )
                        .clickable { onPlayPause() }
                        .testTag("mini_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (playback.isPlaying) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },
                        contentDescription = stringResource(
                            if (playback.isPlaying) {
                                R.string.cd_pause
                            } else {
                                R.string.cd_play
                            }
                        ),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Next.
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("mini_next_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = ink,
                        modifier = Modifier.size(23.dp)
                    )
                }

                // Favorite.
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("mini_favorite_button")
                ) {
                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Rounded.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isFavorite) accent else mutedInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Playback progress.
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .padding(horizontal = 16.dp)
            ) {
                val centerY = size.height / 2f
                val endX = (size.width * progress)
                    .coerceIn(0f, size.width)

                // Inactive track.
                drawLine(
                    color = ink.copy(alpha = 0.12f),
                    start = Offset(0f, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Active progress.
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.68f),
                            accent,
                            accent.copy(alpha = 0.92f)
                        ),
                        startX = 0f,
                        endX = size.width.coerceAtLeast(1f)
                    ),
                    start = Offset(0f, centerY),
                    end = Offset(endX, centerY),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Progress thumb.
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(endX, centerY)
                )

                drawCircle(
                    color = accent,
                    radius = 3.2.dp.toPx(),
                    center = Offset(endX, centerY)
                )
            }

            Spacer(Modifier.height(3.dp))
        }
    }
}
