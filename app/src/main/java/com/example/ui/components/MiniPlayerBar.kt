package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import com.example.ui.theme.LocalLiquidGlass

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
  val liquidGlass = LocalLiquidGlass.current
  val albumTint = LocalAlbumTint.current
  val progress = (playback.positionMs.toFloat() / playback.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

  val shape = CircleShape
  val isDynamic = spec.id == AppThemeId.DYNAMIC
  val isDarkGlassMini = spec.id in listOf(
    AppThemeId.DYNAMIC,
    AppThemeId.NEON_LIME,
    AppThemeId.WARM_TERRACOTTA,
    AppThemeId.TEAL_YELLOW,
    AppThemeId.NAVY_CORAL
  ) && liquidGlass
  val isCircularArt = spec.id in listOf(
    AppThemeId.NEON_LIME,
    AppThemeId.WARM_TERRACOTTA,
    AppThemeId.TEAL_YELLOW,
    AppThemeId.NAVY_CORAL
  )

  val tintBase = when (spec.id) {
    AppThemeId.DYNAMIC -> albumTint ?: spec.miniBarBg
    AppThemeId.NEON_LIME -> Color(0xFF1A221D)
    AppThemeId.WARM_TERRACOTTA -> Color(0xFF6F351F)
    AppThemeId.TEAL_YELLOW -> Color(0xFF0A4A50)
    AppThemeId.NAVY_CORAL -> Color(0xFF0D2144)
    AppThemeId.MINIMAL_WHITE -> Color.White
  }

  val useDarkInk = !isDarkGlassMini && !isDynamic
  val containerBgModifier = when {
    isDarkGlassMini -> Modifier.background(
      brush = Brush.verticalGradient(
        listOf(
          Color.White.copy(alpha = 0.14f),
          tintBase.copy(alpha = 0.78f),
          tintBase.copy(alpha = 0.56f)
        )
      ),
      shape = shape
    )
    isDynamic -> Modifier.background(color = spec.miniBarBg, shape = shape)
    liquidGlass -> Modifier.background(
      brush = Brush.verticalGradient(
        listOf(
          Color.White.copy(alpha = 0.92f),
          Color.White.copy(alpha = 0.64f)
        )
      ),
      shape = shape
    )
    else -> Modifier.background(color = Color.White, shape = shape)
  }

  val borderBrush = if (liquidGlass) {
    Brush.linearGradient(
      listOf(
        Color.White.copy(alpha = if (useDarkInk) 0.98f else 0.62f),
        Color.White.copy(alpha = if (useDarkInk) 0.45f else 0.18f),
        (if (useDarkInk) Color.White else spec.accent).copy(alpha = if (useDarkInk) 0.80f else 0.42f)
      )
    )
  } else {
    Brush.linearGradient(
      listOf(
        if (useDarkInk) spec.border else Color.White.copy(alpha = 0.18f),
        if (useDarkInk) spec.border else Color.White.copy(alpha = 0.10f)
      )
    )
  }

  val titleColor = if (useDarkInk) spec.ink else Color.White
  val subtitleColor = if (useDarkInk) spec.mutedInk else Color.White.copy(alpha = 0.78f)
  val iconTint = if (useDarkInk) spec.ink else Color.White
  val progressActiveColor = when (spec.id) {
    AppThemeId.DYNAMIC -> Color.White
    AppThemeId.NEON_LIME -> spec.primary
    AppThemeId.MINIMAL_WHITE -> spec.ink
    AppThemeId.WARM_TERRACOTTA -> if (isDarkGlassMini) Color.White else spec.primary
    AppThemeId.TEAL_YELLOW -> if (isDarkGlassMini) spec.accent else spec.primary
    AppThemeId.NAVY_CORAL -> spec.accent
  }
  val playCircleBg = when (spec.id) {
    AppThemeId.DYNAMIC -> Color.White
    AppThemeId.NEON_LIME -> if (isDarkGlassMini) spec.primary else spec.ink
    AppThemeId.MINIMAL_WHITE -> spec.ink
    AppThemeId.WARM_TERRACOTTA -> if (isDarkGlassMini) Color.White else spec.primary
    AppThemeId.TEAL_YELLOW -> if (isDarkGlassMini) Color.White.copy(alpha = 0.24f) else spec.accent
    AppThemeId.NAVY_CORAL -> if (isDarkGlassMini) Color.White else spec.accent
  }
  val playCircleIcon = when (spec.id) {
    AppThemeId.DYNAMIC -> Color(0xFF0E1714)
    AppThemeId.NEON_LIME -> if (isDarkGlassMini) Color(0xFF141914) else Color.White
    AppThemeId.WARM_TERRACOTTA -> if (isDarkGlassMini) Color(0xFF6F351F) else Color.White
    AppThemeId.TEAL_YELLOW -> if (isDarkGlassMini) Color.White else spec.ink
    AppThemeId.NAVY_CORAL -> if (isDarkGlassMini) spec.primary else Color.White
    else -> Color.White
  }
  val showHalo = spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL)
  val haloColor = when (spec.id) {
    AppThemeId.NEON_LIME -> spec.primary.copy(alpha = if (isDarkGlassMini) 0.36f else 0.55f)
    AppThemeId.TEAL_YELLOW -> spec.accent.copy(alpha = if (isDarkGlassMini) 0.24f else 0.45f)
    AppThemeId.NAVY_CORAL -> (if (isDarkGlassMini) Color.White else spec.accent).copy(alpha = 0.34f)
    else -> Color.Transparent
  }
  val showHeart = spec.id != AppThemeId.MINIMAL_WHITE && !isDynamic
  val showThumbDot = spec.id != AppThemeId.DYNAMIC && spec.id != AppThemeId.NAVY_CORAL

  Box(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 12.dp, vertical = 4.dp)
      .shadow(
        elevation = if (liquidGlass) 16.dp else 8.dp,
        shape = shape,
        ambientColor = Color.Black.copy(alpha = if (liquidGlass) 0.24f else 0.16f),
        spotColor = Color.Black.copy(alpha = if (liquidGlass) 0.24f else 0.16f)
      )
      .clip(shape)
      .then(containerBgModifier)
      .border(if (liquidGlass) 1.35.dp else 1.dp, borderBrush, shape)
      .clickable { onClick() }
      .testTag("mini_player_bar")
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        AlbumArtwork(
          model = song.albumArtUri,
          shape = if (isCircularArt) CircleShape else RoundedCornerShape(10.dp),
          modifier = Modifier
            .size(44.dp)
            .then(
              if (liquidGlass) {
                Modifier.border(
                  1.dp,
                  Color.White.copy(alpha = if (useDarkInk) 0.85f else 0.45f),
                  if (isCircularArt) CircleShape else RoundedCornerShape(10.dp)
                )
              } else Modifier
            )
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          TwoToneTitleText(
            title = song.title,
            primaryColor = titleColor,
            accentColor = spec.accent,
            useTwoTone = spec.useTwoToneTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1
          )
          Text(
            text = if (spec.id == AppThemeId.NAVY_CORAL) "${song.artist} • ${song.folderName}" else song.artist,
            style = MaterialTheme.typography.bodySmall,
            color = subtitleColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        if (spec.id == AppThemeId.TEAL_YELLOW && liquidGlass) {
          MiniInlineWaveform(
            color = spec.accent,
            progress = progress,
            bars = 12,
            modifier = Modifier
              .width(42.dp)
              .padding(end = 6.dp)
          )
        }
        if (!isDynamic) {
          IconButton(onClick = onPrevious, modifier = Modifier.testTag("mini_prev_button")) {
            Icon(
              imageVector = Icons.Rounded.SkipPrevious,
              contentDescription = stringResource(R.string.cd_previous),
              tint = iconTint,
              modifier = Modifier.size(22.dp)
            )
          }
        }
        Box(contentAlignment = Alignment.Center) {
          if (showHalo) {
            Box(
              modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(haloColor)
            )
          }
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(playCircleBg)
              .then(
                if (liquidGlass) {
                  Modifier.border(1.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                } else Modifier
              )
              .clickable { onPlayPause() }
              .testTag("mini_play_pause_button"),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = stringResource(if (playback.isPlaying) R.string.cd_pause else R.string.cd_play),
              tint = playCircleIcon,
              modifier = Modifier.size(22.dp)
            )
          }
        }
        IconButton(onClick = onNext, modifier = Modifier.testTag("mini_next_button")) {
          Icon(
            imageVector = Icons.Rounded.SkipNext,
            contentDescription = stringResource(R.string.cd_next),
            tint = iconTint,
            modifier = Modifier.size(22.dp)
          )
        }
        if (showHeart) {
          IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("mini_favorite_button")) {
            val heartTint = when {
              !isFavorite && isDarkGlassMini -> Color.White.copy(alpha = 0.85f)
              !isFavorite -> spec.mutedInk
              spec.id == AppThemeId.WARM_TERRACOTTA -> if (isDarkGlassMini) Color.White else spec.primary
              spec.id == AppThemeId.TEAL_YELLOW -> spec.accent
              spec.id == AppThemeId.NAVY_CORAL -> spec.accent
              else -> spec.primary
            }
            Icon(
              imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = stringResource(R.string.cd_favorite),
              tint = heartTint,
              modifier = Modifier.size(20.dp)
            )
          }
        }
      }
      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(if (showThumbDot) 10.dp else 4.dp)
          .padding(horizontal = 16.dp)
      ) {
        val cy = size.height / 2f
        val trackInactive = if (isDynamic) Color.White.copy(alpha = 0.22f) else spec.ink.copy(alpha = 0.12f)
        drawLine(
          trackInactive,
          Offset(0f, cy),
          Offset(size.width, cy),
          strokeWidth = 2.8.dp.toPx(),
          cap = StrokeCap.Round
        )
        val endX = (size.width * progress).coerceIn(0f, size.width)
        drawLine(
          progressActiveColor,
          Offset(0f, cy),
          Offset(endX, cy),
          strokeWidth = 3.dp.toPx(),
          cap = StrokeCap.Round
        )
        if (showThumbDot) {
          if (spec.id == AppThemeId.NEON_LIME) {
            drawCircle(Color.White, radius = 4.5.dp.toPx(), center = Offset(endX, cy))
            drawCircle(spec.ink, radius = 3.dp.toPx(), center = Offset(endX, cy))
          } else if (spec.id == AppThemeId.TEAL_YELLOW) {
            drawCircle(spec.border, radius = 4.5.dp.toPx(), center = Offset(endX, cy))
            drawCircle(Color.White, radius = 3.2.dp.toPx(), center = Offset(endX, cy))
          } else {
            drawCircle(progressActiveColor, radius = 4.dp.toPx(), center = Offset(endX, cy))
          }
        }
      }
      Spacer(Modifier.height(4.dp))
    }
  }
}
