package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.R
import com.example.data.model.AppThemeId
import com.example.data.model.Song
import com.example.data.model.buildDeterministicWaveform
import com.example.data.model.formatDuration
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.MiniInlineWaveform
import com.example.ui.components.ThinVolumeSlider
import com.example.ui.components.TrackScrubber
import com.example.ui.components.TwoToneTitleText
import com.example.ui.theme.ArtworkShapeStyle
import com.example.ui.theme.BadgeEyebrowStyle
import com.example.ui.theme.BeeThemeSpec
import com.example.ui.theme.BottomActionStyle
import com.example.ui.theme.GlassAmbientBackdrop
import com.example.ui.theme.LocalAlbumTint
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.PlayerTransportStyle
import com.example.ui.theme.VolumePlacement
import com.example.ui.theme.beeGlassAccentPill
import com.example.ui.theme.beeSurface
import com.example.ui.viewmodel.BeeUiState
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs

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
  onOverflow: (Song) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  val albumTint = LocalAlbumTint.current
  val playback = state.playback
  val song = playback.currentSong
  if (song == null) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .background(spec.background),
      contentAlignment = Alignment.Center
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Nothing playing yet", style = MaterialTheme.typography.titleMedium, color = spec.ink)
        Spacer(Modifier.height(12.dp))
        Text(
          "Back to library",
          color = spec.primary,
          modifier = Modifier
            .clickable { onBack() }
            .padding(12.dp)
        )
      }
    }
    return
  }

  val isFav = state.isFavorite(song.id)
  val waveform = remember(song.id) { buildDeterministicWaveform(song.id, 48) }
  val isDynamic = spec.id == AppThemeId.DYNAMIC
  val fg = if (isDynamic) Color.White else spec.ink
  val mutedFg = if (isDynamic) Color.White.copy(alpha = 0.74f) else spec.mutedInk

  val bgBrush = when (spec.id) {
    AppThemeId.DYNAMIC -> {
      val base = albumTint ?: Color(0xFF1D4E5F)
      Brush.verticalGradient(listOf(base.copy(alpha = 0.96f), Color(0xFF102226).copy(alpha = 0.98f)))
    }
    AppThemeId.NEON_LIME -> Brush.verticalGradient(listOf(Color(0xFFFCFEF7), Color(0xFFF3FBE1), Color(0xFFFAFCF7)))
    AppThemeId.WARM_TERRACOTTA -> Brush.verticalGradient(listOf(Color(0xFFFFF8F0), Color(0xFFFCEBDA)))
    AppThemeId.TEAL_YELLOW -> Brush.verticalGradient(listOf(Color(0xFFFDFBF4), Color(0xFFF5F3E8)))
    AppThemeId.NAVY_CORAL -> Brush.verticalGradient(listOf(Color(0xFFFCF8F2), Color(0xFFF7F2EA)))
    AppThemeId.MINIMAL_WHITE -> Brush.verticalGradient(listOf(Color.White, Color.White))
  }

  val activeLyric = state.currentLyrics.lastOrNull { it.timeMs <= playback.positionMs }?.text
    ?: "Tap to view or import synced lyrics"

  val scope = rememberCoroutineScope()
  val density = LocalDensity.current
  val dismissThresholdPx = with(density) { 110.dp.toPx() }
  val swipeTrackThresholdPx = with(density) { 72.dp.toPx() }
  val dismissOffsetY = remember { Animatable(0f) }
  val artOffsetX = remember { Animatable(0f) }
  var totalDragX by remember { mutableFloatStateOf(0f) }
  var totalDragY by remember { mutableFloatStateOf(0f) }
  var verticalDragLocked by remember { mutableStateOf(false) }

  val dismissAlpha = (1f - (dismissOffsetY.value / (dismissThresholdPx * 3.2f))).coerceIn(0.65f, 1f)
  val dismissScale = (1f - (dismissOffsetY.value / (dismissThresholdPx * 10f))).coerceIn(0.92f, 1f)

  Box(
    modifier = modifier
      .fillMaxSize()
      .graphicsLayer {
        translationY = dismissOffsetY.value.coerceAtLeast(0f)
        alpha = dismissAlpha
        scaleX = dismissScale
        scaleY = dismissScale
      }
      .background(bgBrush)
      .pointerInput(Unit) {
        detectDragGestures(
          onDragStart = {
            totalDragX = 0f
            totalDragY = 0f
            verticalDragLocked = false
          },
          onDragEnd = {
            if (verticalDragLocked && dismissOffsetY.value >= dismissThresholdPx) {
              onBack()
            } else {
              scope.launch {
                dismissOffsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
              }
            }
            verticalDragLocked = false
          },
          onDragCancel = {
            verticalDragLocked = false
            scope.launch {
              dismissOffsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
            }
          },
          onDrag = { change, dragAmount ->
            totalDragX += dragAmount.x
            totalDragY += dragAmount.y
            if (!verticalDragLocked && totalDragY > 18f && abs(totalDragY) > abs(totalDragX) * 1.4f) {
              verticalDragLocked = true
            }
            if (verticalDragLocked) {
              change.consume()
              val nextY = (dismissOffsetY.value + dragAmount.y).coerceAtLeast(0f)
              scope.launch { dismissOffsetY.snapTo(nextY) }
            }
          }
        )
      }
      .statusBarsPadding()
      .navigationBarsPadding()
  ) {
    GlassAmbientBackdrop(
      spec = spec,
      liquidGlass = liquidGlass && !isDynamic,
      albumTint = albumTint,
      modifier = Modifier.fillMaxSize()
    )

    if (spec.id == AppThemeId.TEAL_YELLOW) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          Color(0xFFD9ECEB).copy(alpha = if (liquidGlass) 0.55f else 1f),
          radius = size.width * 0.44f,
          center = Offset(size.width * 0.25f, size.height * 0.27f)
        )
        drawCircle(
          Color(0xFFFFC629).copy(alpha = if (liquidGlass) 0.45f else 0.92f),
          radius = size.width * 0.28f,
          center = Offset(size.width * 0.78f, size.height * 0.24f)
        )
      }
    } else if (spec.id == AppThemeId.NAVY_CORAL) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
          Color(0xFF0E2148).copy(alpha = if (liquidGlass) 0.14f else 1f),
          radius = size.width * 0.16f,
          center = Offset(size.width * 0.04f, size.height * 0.05f)
        )
        drawCircle(
          Color(0xFFFF6B4A).copy(alpha = 0.18f),
          radius = size.width * 0.10f,
          center = Offset(size.width * 0.96f, size.height * 0.18f)
        )
      }
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 20.dp, vertical = 6.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween
    ) {
      // HEADER
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .then(
              if (liquidGlass || spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.WARM_TERRACOTTA, AppThemeId.NAVY_CORAL)) {
                Modifier.beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = spec.surface.copy(alpha = 0.9f),
                  darkAlpha = 0.16f,
                  lightAlpha = 0.72f
                )
              } else Modifier
            )
            .testTag("full_player_back_button")
        ) {
          Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_back), tint = fg)
        }

        Row(
          modifier = Modifier
            .beeSurface(
              spec = spec,
              liquidGlass = liquidGlass,
              shape = CircleShape,
              solidColor = when {
                isDynamic -> Color.White.copy(alpha = 0.12f)
                spec.id == AppThemeId.WARM_TERRACOTTA || spec.id == AppThemeId.TEAL_YELLOW -> spec.secondary
                else -> spec.surface
              },
              darkAlpha = 0.18f,
              lightAlpha = 0.74f
            )
            .clickable { onOpenOutputPicker() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .testTag("player_output_pill"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            Icons.Rounded.Speaker,
            contentDescription = null,
            tint = if (spec.id == AppThemeId.TEAL_YELLOW) spec.primary else fg,
            modifier = Modifier.size(16.dp)
          )
          Spacer(Modifier.width(6.dp))
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (spec.id == AppThemeId.TEAL_YELLOW) {
              Text("NOW PLAYING", style = BadgeEyebrowStyle, color = spec.primary, maxLines = 1)
            }
            Text("Phone speaker", style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (isDynamic) {
            IconButton(onClick = onOpenOutputPicker) {
              Icon(Icons.Rounded.Cast, contentDescription = "Cast audio", tint = fg, modifier = Modifier.size(20.dp))
            }
          }
          IconButton(
            onClick = { onOverflow(song) },
            modifier = Modifier.then(
              if (!isDynamic && (liquidGlass || spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.WARM_TERRACOTTA, AppThemeId.NAVY_CORAL))) {
                Modifier.beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = spec.surface.copy(alpha = 0.9f),
                  lightAlpha = 0.72f
                )
              } else Modifier
            )
          ) {
            Icon(
              imageVector = if (isDynamic) Icons.Rounded.MoreVert else Icons.Rounded.MoreHoriz,
              contentDescription = stringResource(R.string.cd_more_options),
              tint = fg
            )
          }
        }
      }

      // HERO ARTWORK + horizontal swipe for Next/Prev
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f, fill = false)
          .padding(vertical = 8.dp)
          .pointerInput(song.id) {
            detectHorizontalDragGestures(
              onDragEnd = {
                val dx = artOffsetX.value
                when {
                  dx <= -swipeTrackThresholdPx -> onNext()
                  dx >= swipeTrackThresholdPx -> onPrevious()
                }
                scope.launch {
                  artOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                }
              },
              onDragCancel = {
                scope.launch {
                  artOffsetX.animateTo(0f, spring(stiffness = Spring.StiffnessMediumLow))
                }
              },
              onHorizontalDrag = { change, dragAmount ->
                change.consume()
                val next = (artOffsetX.value + dragAmount).coerceIn(-swipeTrackThresholdPx * 2f, swipeTrackThresholdPx * 2f)
                scope.launch { artOffsetX.snapTo(next) }
              }
            )
          }
          .graphicsLayer {
            translationX = artOffsetX.value
            rotationZ = (artOffsetX.value / swipeTrackThresholdPx) * 3.5f
          }
          .testTag("player_album_art"),
        contentAlignment = Alignment.Center
      ) {
        when (spec.artworkShape) {
          ArtworkShapeStyle.ROUNDED_SQUARE -> {
            val artShape = RoundedCornerShape(28.dp)
            AlbumArtwork(
              model = song.albumArtUri,
              shape = artShape,
              modifier = Modifier
                .fillMaxWidth(0.95f)
                .aspectRatio(1f)
                .shadow(18.dp, artShape)
                .border(
                  width = if (liquidGlass) 1.5.dp else 0.dp,
                  brush = Brush.linearGradient(
                    listOf(
                      Color.White.copy(alpha = if (liquidGlass) 0.85f else 0f),
                      Color.White.copy(alpha = if (liquidGlass) 0.25f else 0f),
                      Color.White.copy(alpha = if (liquidGlass) 0.65f else 0f)
                    )
                  ),
                  shape = artShape
                )
            )
          }
          ArtworkShapeStyle.CRISP_SQUARE -> {
            val artShape = RoundedCornerShape(18.dp)
            AlbumArtwork(
              model = song.albumArtUri,
              shape = artShape,
              modifier = Modifier
                .fillMaxWidth(0.90f)
                .aspectRatio(1f)
                .shadow(14.dp, artShape)
            )
          }
          ArtworkShapeStyle.CIRCULAR, ArtworkShapeStyle.CIRCULAR_HALO, ArtworkShapeStyle.CIRCULAR_ORBIT -> {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth(0.76f).aspectRatio(1f)) {
              if (spec.artworkShape == ArtworkShapeStyle.CIRCULAR_ORBIT) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                  val r = size.minDimension * 0.50f
                  drawCircle(color = spec.accent.copy(alpha = 0.35f), radius = r, style = Stroke(width = 1.5.dp.toPx()))
                  drawCircle(color = spec.primary, radius = 5.dp.toPx(), center = Offset(center.x + r * 0.6f, center.y - r * 0.8f))
                  drawCircle(color = spec.accent, radius = 7.dp.toPx(), center = Offset(center.x + r * 0.85f, center.y - r * 0.5f))
                  drawCircle(color = spec.primary, radius = 5.dp.toPx(), center = Offset(center.x - r * 0.8f, center.y + r * 0.6f))
                  drawCircle(color = spec.accent, radius = 4.dp.toPx(), center = Offset(center.x - r * 0.72f, center.y - r * 0.7f))
                }
              } else if (liquidGlass || spec.artworkShape == ArtworkShapeStyle.CIRCULAR_HALO) {
                Box(
                  modifier = Modifier
                    .fillMaxSize(0.96f)
                    .clip(CircleShape)
                    .background(if (liquidGlass) Color.White.copy(alpha = 0.36f) else spec.primary.copy(alpha = 0.14f))
                    .border(
                      width = if (liquidGlass) 2.dp else 0.dp,
                      brush = Brush.linearGradient(
                        listOf(Color.White.copy(0.95f), Color.White.copy(0.28f), Color.White.copy(0.80f))
                      ),
                      shape = CircleShape
                    )
                )
              }
              AlbumArtwork(
                model = song.albumArtUri,
                shape = CircleShape,
                modifier = Modifier
                  .fillMaxSize(if (spec.artworkShape == ArtworkShapeStyle.CIRCULAR_ORBIT) 0.84f else 0.88f)
                  .border(4.dp, Color.White.copy(alpha = if (liquidGlass) 0.90f else 1f), CircleShape)
                  .shadow(16.dp, CircleShape)
              )
            }
          }
        }
      }

      // METADATA BLOCK
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = when (spec.id) {
          AppThemeId.WARM_TERRACOTTA, AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL -> Alignment.CenterHorizontally
          else -> Alignment.Start
        }
      ) {
        if (spec.id == AppThemeId.NEON_LIME) {
          Box(
            modifier = Modifier
              .padding(bottom = 6.dp)
              .clip(CircleShape)
              .background(spec.surface)
              .border(1.dp, spec.border, CircleShape)
              .padding(horizontal = 10.dp, vertical = 3.dp)
          ) {
            Text("NOW PLAYING", style = BadgeEyebrowStyle, color = spec.ink)
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = if (spec.id in listOf(AppThemeId.WARM_TERRACOTTA, AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL)) {
              Alignment.CenterHorizontally
            } else Alignment.Start
          ) {
            TwoToneTitleText(
              title = song.title,
              primaryColor = fg,
              accentColor = spec.accent,
              useTwoTone = spec.useTwoToneTitle,
              style = MaterialTheme.typography.headlineMedium,
              maxLines = 1,
              textAlign = if (spec.id in listOf(AppThemeId.WARM_TERRACOTTA, AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL)) {
                TextAlign.Center
              } else {
                TextAlign.Start
              }
            )
            val metaLine = buildString {
              append(song.artist)
              append(" · ")
              append(song.album.uppercase(Locale.getDefault()).take(18))
              if (song.year > 0) append(" · ${song.year}") else append(" · ${song.folderName.uppercase(Locale.getDefault())}")
            }
            Text(
              text = metaLine,
              style = MaterialTheme.typography.bodySmall,
              color = mutedFg,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          if (spec.id == AppThemeId.MINIMAL_WHITE) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
              IconButton(
                onClick = { onAddToPlaylist(song) },
                modifier = Modifier.beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = Color.Transparent,
                  borderWidth = if (liquidGlass) 1.dp else 0.dp
                )
              ) {
                Icon(Icons.Rounded.AddCircleOutline, contentDescription = "Add to playlist", tint = fg)
              }
              IconButton(
                onClick = { onShareSong(song) },
                modifier = Modifier.beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = Color.Transparent,
                  borderWidth = if (liquidGlass) 1.dp else 0.dp
                )
              ) {
                Icon(Icons.Outlined.Share, contentDescription = "Share track", tint = fg)
              }
            }
          } else if (isDynamic) {
            IconButton(
              onClick = { onOverflow(song) },
              modifier = Modifier
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = Color.White.copy(alpha = 0.12f),
                  darkAlpha = 0.18f
                )
                .testTag("player_meta_overflow_button")
            ) {
              Icon(Icons.Rounded.MoreHoriz, contentDescription = stringResource(R.string.cd_more_options), tint = fg)
            }
          } else {
            IconButton(
              onClick = { onToggleFavorite(song.id) },
              modifier = Modifier
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = if (spec.id == AppThemeId.WARM_TERRACOTTA) spec.secondary else spec.surface,
                  lightAlpha = 0.72f
                )
                .testTag("player_favorite_button")
            ) {
              val heartColor = when {
                !isFav -> mutedFg
                spec.id == AppThemeId.NAVY_CORAL -> spec.accent
                spec.id == AppThemeId.NEON_LIME -> spec.ink
                else -> spec.primary
              }
              Icon(
                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(R.string.cd_favorite),
                tint = heartColor
              )
            }
          }
        }
        if (spec.id == AppThemeId.TEAL_YELLOW) {
          Spacer(Modifier.height(6.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.clip(CircleShape).background(spec.primary).padding(horizontal = 10.dp, vertical = 3.dp)) {
              Text(song.folderName.take(12), style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
            Box(Modifier.clip(CircleShape).background(spec.secondary).padding(horizontal = 10.dp, vertical = 3.dp)) {
              Text(formatDuration(song.durationMs), style = MaterialTheme.typography.labelSmall, color = spec.ink)
            }
          }
        }
      }

      Spacer(Modifier.height(8.dp))

      // SCRUBBER
      TrackScrubber(
        positionMs = playback.positionMs,
        durationMs = playback.durationMs,
        waveform = waveform,
        spec = spec,
        onSeekTo = onSeekTo
      )

      // VOLUME ABOVE TRANSPORT
      if (spec.volumePlacement == VolumePlacement.ABOVE_TRANSPORT) {
        VolumeRow(
          volume = state.volumeFraction,
          onVolumeChange = onVolumeChange,
          activeColor = if (spec.id == AppThemeId.NAVY_CORAL) spec.accent else spec.primary,
          inactiveColor = spec.ink.copy(alpha = 0.14f),
          iconColor = spec.ink,
          modifier = Modifier.padding(vertical = 4.dp)
        )
      }

      // TRANSPORT ROW
      PlayerTransportRow(
        spec = spec,
        liquidGlass = liquidGlass,
        isPlaying = playback.isPlaying,
        shuffleEnabled = playback.shuffleEnabled,
        repeatMode = playback.repeatMode,
        onTogglePlayPause = onTogglePlayPause,
        onPrevious = onPrevious,
        onNext = onNext,
        onToggleShuffle = onToggleShuffle,
        onCycleRepeat = onCycleRepeat
      )

      // VOLUME BELOW TRANSPORT OR COMBINED CAPSULE
      when (spec.volumePlacement) {
        VolumePlacement.COMBINED_CAPSULE -> {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = Color.White.copy(alpha = 0.12f),
                  darkAlpha = 0.16f
                )
                .padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              ThinVolumeSlider(
                value = state.volumeFraction,
                onValueChange = onVolumeChange,
                activeColor = Color.White,
                inactiveColor = Color.White.copy(alpha = 0.25f),
                thumbColor = Color.White,
                thumbRingColor = Color.White.copy(alpha = 0.32f),
                verticalBarThumb = false,
                modifier = Modifier.weight(1f)
              )
              Spacer(Modifier.width(8.dp))
              Icon(
                Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = null,
                tint = Color.White.copy(0.88f),
                modifier = Modifier.size(18.dp)
              )
            }
            IconButton(
              onClick = onToggleShuffle,
              modifier = Modifier
                .size(48.dp)
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = if (playback.shuffleEnabled) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f),
                  glassTint = if (playback.shuffleEnabled) Color.White.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.14f)
                )
                .testTag("player_shuffle_button")
            ) {
              Icon(Icons.Rounded.Shuffle, contentDescription = stringResource(R.string.cd_shuffle), tint = Color.White, modifier = Modifier.size(19.dp))
            }
            IconButton(
              onClick = onCycleRepeat,
              modifier = Modifier
                .size(48.dp)
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = if (playback.repeatMode != Player.REPEAT_MODE_OFF) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f),
                  glassTint = if (playback.repeatMode != Player.REPEAT_MODE_OFF) Color.White.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.14f)
                )
                .testTag("player_repeat_button")
            ) {
              Icon(
                imageVector = if (playback.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                contentDescription = stringResource(R.string.cd_repeat),
                tint = Color.White,
                modifier = Modifier.size(19.dp)
              )
            }
            IconButton(
              onClick = { onToggleFavorite(song.id) },
              modifier = Modifier
                .size(48.dp)
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = if (isFav) Color.White.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.12f),
                  glassTint = if (isFav) Color.White.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.14f)
                )
                .testTag("player_favorite_button")
            ) {
              Icon(
                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(R.string.cd_favorite),
                tint = Color.White,
                modifier = Modifier.size(19.dp)
              )
            }
          }
        }
        VolumePlacement.BELOW_TRANSPORT -> {
          VolumeRow(
            volume = state.volumeFraction,
            onVolumeChange = onVolumeChange,
            activeColor = when (spec.id) {
              AppThemeId.NEON_LIME, AppThemeId.TEAL_YELLOW -> spec.primary
              AppThemeId.MINIMAL_WHITE -> spec.ink
              else -> spec.border
            },
            inactiveColor = spec.ink.copy(alpha = 0.14f),
            iconColor = spec.ink,
            modifier = Modifier.padding(vertical = 2.dp)
          )
        }
        VolumePlacement.ABOVE_TRANSPORT -> Unit
      }

      // BOTTOM ACTION CHIPS / CARDS
      PlayerBottomActions(
        spec = spec,
        liquidGlass = liquidGlass,
        sleepActive = playback.sleepTimerRemainingMs > 0L || playback.sleepAfterCurrentTrack,
        eqEnabled = state.settings.eq.enabled,
        queueCount = playback.queue.size,
        onOpenQueue = onOpenQueue,
        onOpenLyrics = onOpenLyrics,
        onOpenSleep = onOpenSleepTimer,
        onOpenEq = onOpenEqualizer,
        onShare = { onShareSong(song) }
      )

      if (spec.showsUpNextStrip) {
        val nextSong = playback.queue.getOrNull(playback.currentIndex + 1)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .beeSurface(
              spec = spec,
              liquidGlass = liquidGlass,
              shape = RoundedCornerShape(18.dp),
              solidColor = spec.secondary,
              lightAlpha = 0.65f
            )
            .clickable { onOpenQueue() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Up Next", style = MaterialTheme.typography.labelLarge, color = spec.ink)
            Text(
              text = nextSong?.title ?: "End of queue",
              style = MaterialTheme.typography.bodySmall,
              color = spec.mutedInk,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            playback.queue.drop((playback.currentIndex + 1).coerceAtLeast(0)).take(3).forEach { qSong ->
              AlbumArtwork(qSong.albumArtUri, modifier = Modifier.size(30.dp), shape = RoundedCornerShape(8.dp))
            }
          }
          Icon(Icons.Rounded.ChevronRight, contentDescription = "Open queue", tint = spec.mutedInk)
        }
      } else if (spec.showsLyricsPreviewStrip) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .beeSurface(
              spec = spec,
              liquidGlass = liquidGlass,
              shape = RoundedCornerShape(18.dp),
              solidColor = spec.secondary,
              lightAlpha = 0.65f
            )
            .clickable { onOpenLyrics() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = spec.primary, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text("Lyrics", style = MaterialTheme.typography.labelLarge, color = spec.ink)
            Text(activeLyric, style = MaterialTheme.typography.bodySmall, color = spec.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          Icon(Icons.Rounded.ChevronRight, contentDescription = "Open lyrics", tint = spec.primary)
        }
      } else if (spec.showsCenteredLyricsPill) {
        Row(
          modifier = Modifier
            .padding(top = 6.dp)
            .beeSurface(
              spec = spec,
              liquidGlass = liquidGlass,
              shape = CircleShape,
              solidColor = spec.secondary,
              lightAlpha = 0.72f
            )
            .clickable { onOpenLyrics() }
            .padding(horizontal = 18.dp, vertical = 7.dp)
            .testTag("player_lyrics_pill"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = spec.primary, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text("Lyrics", style = MaterialTheme.typography.labelLarge, color = spec.primary)
          Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = spec.accent, modifier = Modifier.size(18.dp))
        }
      }

      // Attached frosted MiniPlayer strip
      val progress = (playback.positionMs.toFloat() / playback.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
      Spacer(Modifier.height(6.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .beeSurface(
            spec = spec,
            liquidGlass = liquidGlass,
            shape = CircleShape,
            solidColor = if (isDynamic) Color.White.copy(alpha = 0.14f) else spec.surface,
            darkAlpha = 0.16f,
            lightAlpha = 0.68f
          )
          .clickable { onBack() }
          .padding(start = 8.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
          .testTag("full_player_attached_mini"),
        verticalAlignment = Alignment.CenterVertically
      ) {
        AlbumArtwork(
          model = song.albumArtUri,
          shape = if (spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.WARM_TERRACOTTA, AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL)) {
            CircleShape
          } else {
            RoundedCornerShape(10.dp)
          },
          modifier = Modifier.size(38.dp)
        )
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = song.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = song.artist,
            style = MaterialTheme.typography.bodySmall,
            color = mutedFg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        if (spec.id == AppThemeId.DYNAMIC || spec.id == AppThemeId.TEAL_YELLOW) {
          MiniInlineWaveform(
            color = if (isDynamic) Color.White else spec.primary,
            progress = progress,
            bars = 16,
            modifier = Modifier.width(64.dp).padding(end = 8.dp)
          )
        }
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(
              when (spec.id) {
                AppThemeId.DYNAMIC -> Color.White.copy(alpha = 0.24f)
                AppThemeId.NAVY_CORAL -> spec.primary
                AppThemeId.MINIMAL_WHITE, AppThemeId.NEON_LIME -> spec.ink
                AppThemeId.WARM_TERRACOTTA -> spec.primary.copy(alpha = 0.16f)
                else -> Color.Transparent
              }
            )
            .border(if (spec.id == AppThemeId.TEAL_YELLOW) 1.2.dp else 0.dp, spec.ink, CircleShape)
            .clickable { onTogglePlayPause() },
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = stringResource(if (playback.isPlaying) R.string.cd_pause else R.string.cd_play),
            tint = when (spec.id) {
              AppThemeId.DYNAMIC, AppThemeId.MINIMAL_WHITE, AppThemeId.NEON_LIME, AppThemeId.NAVY_CORAL -> Color.White
              else -> spec.ink
            },
            modifier = Modifier.size(18.dp)
          )
        }
        IconButton(onClick = onNext, modifier = Modifier.size(48.dp)) {
          Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = fg, modifier = Modifier.size(20.dp))
        }
      }
    }
  }
}

@Composable
private fun PlayerTransportRow(
  spec: BeeThemeSpec,
  liquidGlass: Boolean,
  isPlaying: Boolean,
  shuffleEnabled: Boolean,
  repeatMode: Int,
  onTogglePlayPause: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeat: () -> Unit
) {
  if (spec.transportStyle == PlayerTransportStyle.SQUIRCLE_THREE) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .weight(1f)
          .height(82.dp)
          .beeSurface(
            spec = spec,
            liquidGlass = liquidGlass,
            shape = CircleShape,
            solidColor = Color.White.copy(alpha = 0.14f),
            darkAlpha = 0.18f
          )
          .clickable { onPrevious() }
          .testTag("player_prev_button"),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = Color.White, modifier = Modifier.size(34.dp))
      }
      Box(
        modifier = Modifier
          .weight(1.10f)
          .height(82.dp)
          .shadow(
            if (liquidGlass) 18.dp else 6.dp,
            RoundedCornerShape(28.dp),
            ambientColor = Color.White.copy(0.4f),
            spotColor = Color.White.copy(0.4f)
          )
          .clip(RoundedCornerShape(28.dp))
          .background(
            Brush.verticalGradient(
              listOf(Color(0xFFFFFFFF), Color(0xFFDCEAE4))
            )
          )
          .border(if (liquidGlass) 1.5.dp else 0.dp, Color.White, RoundedCornerShape(28.dp))
          .clickable { onTogglePlayPause() }
          .testTag("player_play_pause_button"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
          tint = Color(0xFF0E1714),
          modifier = Modifier.size(38.dp)
        )
      }
      Box(
        modifier = Modifier
          .weight(1f)
          .height(82.dp)
          .beeSurface(
            spec = spec,
            liquidGlass = liquidGlass,
            shape = CircleShape,
            solidColor = Color.White.copy(alpha = 0.14f),
            darkAlpha = 0.18f
          )
          .clickable { onNext() }
          .testTag("player_next_button"),
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = Color.White, modifier = Modifier.size(34.dp))
      }
    }
    return
  }

  Row(
    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      IconButton(onClick = onToggleShuffle) {
        Icon(
          imageVector = Icons.Rounded.Shuffle,
          contentDescription = stringResource(R.string.cd_shuffle),
          tint = if (shuffleEnabled) (if (spec.id == AppThemeId.NAVY_CORAL) spec.accent else spec.primary) else spec.ink
        )
      }
      if (spec.id == AppThemeId.NAVY_CORAL && shuffleEnabled) {
        Box(Modifier.size(4.dp).clip(CircleShape).background(spec.accent))
      }
    }

    val sideShape = when (spec.transportStyle) {
      PlayerTransportStyle.FIVE_OVAL_PEACH -> RoundedCornerShape(50)
      PlayerTransportStyle.FIVE_SQUIRCLE_MINT, PlayerTransportStyle.FIVE_ELEVATED_WHITE -> RoundedCornerShape(18.dp)
      else -> CircleShape
    }
    val sideBg = when (spec.transportStyle) {
      PlayerTransportStyle.FIVE_GLOW_HALO -> Color(0xFF2B3137)
      PlayerTransportStyle.FIVE_MONO -> spec.surfaceAlt
      PlayerTransportStyle.FIVE_OVAL_PEACH -> spec.secondary
      PlayerTransportStyle.FIVE_SQUIRCLE_MINT -> spec.secondary
      PlayerTransportStyle.FIVE_ELEVATED_WHITE -> spec.surface
      else -> spec.surfaceAlt
    }
    val sideFg = if (spec.transportStyle == PlayerTransportStyle.FIVE_GLOW_HALO) Color.White else spec.ink
    val sideWidth = if (spec.transportStyle == PlayerTransportStyle.FIVE_OVAL_PEACH) 64.dp else 54.dp

    Box(
      modifier = Modifier
        .width(sideWidth)
        .height(54.dp)
        .shadow(if (liquidGlass || spec.transportStyle == PlayerTransportStyle.FIVE_ELEVATED_WHITE) 6.dp else 0.dp, sideShape)
        .then(
          if (spec.transportStyle == PlayerTransportStyle.FIVE_GLOW_HALO) {
            Modifier
              .clip(sideShape)
              .background(sideBg)
              .border(if (liquidGlass) 1.dp else 0.dp, Color.White.copy(0.28f), sideShape)
          } else {
            Modifier.beeSurface(spec = spec, liquidGlass = liquidGlass, shape = sideShape, solidColor = sideBg, lightAlpha = 0.72f)
          }
        )
        .clickable { onPrevious() }
        .testTag("player_prev_button"),
      contentAlignment = Alignment.Center
    ) {
      Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = sideFg, modifier = Modifier.size(28.dp))
    }

    val playShape = if (spec.id == AppThemeId.TEAL_YELLOW) RoundedCornerShape(22.dp) else CircleShape
    Box(contentAlignment = Alignment.Center) {
      if (spec.transportStyle == PlayerTransportStyle.FIVE_GLOW_HALO) {
        Box(Modifier.size(82.dp).clip(CircleShape).background(spec.primary.copy(alpha = 0.55f)))
      } else if (spec.id in listOf(AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL)) {
        Box(Modifier.size(82.dp).clip(playShape).background(spec.accent.copy(alpha = 0.32f)))
      }
      Box(
        modifier = Modifier
          .size(70.dp)
          .shadow(
            if (liquidGlass) 14.dp else 6.dp,
            playShape,
            ambientColor = spec.playButtonBg.copy(0.4f),
            spotColor = spec.playButtonBg.copy(0.4f)
          )
          .beeGlassAccentPill(accentColor = spec.playButtonBg, liquidGlass = liquidGlass, shape = playShape)
          .clickable { onTogglePlayPause() }
          .testTag("player_play_pause_button"),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = stringResource(if (isPlaying) R.string.cd_pause else R.string.cd_play),
          tint = spec.playButtonIcon,
          modifier = Modifier.size(34.dp)
        )
      }
    }

    Box(
      modifier = Modifier
        .width(sideWidth)
        .height(54.dp)
        .shadow(if (liquidGlass || spec.transportStyle == PlayerTransportStyle.FIVE_ELEVATED_WHITE) 6.dp else 0.dp, sideShape)
        .then(
          if (spec.transportStyle == PlayerTransportStyle.FIVE_GLOW_HALO) {
            Modifier
              .clip(sideShape)
              .background(sideBg)
              .border(if (liquidGlass) 1.dp else 0.dp, Color.White.copy(0.28f), sideShape)
          } else {
            Modifier.beeSurface(spec = spec, liquidGlass = liquidGlass, shape = sideShape, solidColor = sideBg, lightAlpha = 0.72f)
          }
        )
        .clickable { onNext() }
        .testTag("player_next_button"),
      contentAlignment = Alignment.Center
    ) {
      Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = sideFg, modifier = Modifier.size(28.dp))
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      IconButton(onClick = onCycleRepeat) {
        Icon(
          imageVector = if (repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
          contentDescription = stringResource(R.string.cd_repeat),
          tint = if (repeatMode != Player.REPEAT_MODE_OFF) (if (spec.id == AppThemeId.NAVY_CORAL) spec.accent else spec.primary) else spec.ink
        )
      }
      if (spec.id == AppThemeId.NAVY_CORAL && repeatMode != Player.REPEAT_MODE_OFF) {
        Box(Modifier.size(4.dp).clip(CircleShape).background(spec.accent))
      }
    }
  }
}

@Composable
private fun VolumeRow(
  volume: Float,
  onVolumeChange: (Float) -> Unit,
  activeColor: Color,
  inactiveColor: Color,
  iconColor: Color,
  modifier: Modifier = Modifier
) {
  Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Icon(Icons.AutoMirrored.Rounded.VolumeDown, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
    Spacer(Modifier.width(8.dp))
    ThinVolumeSlider(
      value = volume,
      onValueChange = onVolumeChange,
      activeColor = activeColor,
      inactiveColor = inactiveColor,
      thumbRingColor = Color.White,
      modifier = Modifier.weight(1f)
    )
    Spacer(Modifier.width(8.dp))
    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
  }
}

@Composable
private fun PlayerBottomActions(
  spec: BeeThemeSpec,
  liquidGlass: Boolean,
  sleepActive: Boolean,
  eqEnabled: Boolean,
  queueCount: Int,
  onOpenQueue: () -> Unit,
  onOpenLyrics: () -> Unit,
  onOpenSleep: () -> Unit,
  onOpenEq: () -> Unit,
  onShare: () -> Unit
) {
  when (spec.bottomActionStyle) {
    BottomActionStyle.HORIZONTAL_PILLS -> {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .padding(top = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        PillActionChip(Icons.AutoMirrored.Rounded.QueueMusic, "Playing queue", liquidGlass, onOpenQueue)
        PillActionChip(Icons.Rounded.Lyrics, "Lyrics", liquidGlass, onOpenLyrics)
        PillActionChip(Icons.Rounded.NightsStay, "Sleep timer", liquidGlass, onOpenSleep)
        PillActionChip(Icons.Rounded.Equalizer, "EQ", liquidGlass, onOpenEq)
      }
    }
    BottomActionStyle.FRAMELESS_MINIMAL -> {
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        FramelessAction(Icons.Rounded.NightsStay, "Sleep", spec, onOpenSleep)
        FramelessAction(Icons.Rounded.Tune, "Equalizer", spec, onOpenEq)
        FramelessAction(Icons.Rounded.Lyrics, "Lyrics", spec, onOpenLyrics)
        FramelessAction(Icons.AutoMirrored.Rounded.QueueMusic, "Queue", spec, onOpenQueue)
      }
    }
    BottomActionStyle.FOUR_BORDERED_CARDS, BottomActionStyle.FOUR_STATUS_CARDS -> {
      val showStatus = spec.bottomActionStyle == BottomActionStyle.FOUR_STATUS_CARDS
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        CardAction(Icons.Rounded.NightsStay, "Sleep", if (showStatus) (if (sleepActive) "On" else "Off") else null, spec, liquidGlass, Modifier.weight(1f), onOpenSleep)
        CardAction(Icons.Rounded.Tune, "Equalizer", if (showStatus) (if (eqEnabled) "On" else "Off") else null, spec, liquidGlass, Modifier.weight(1f), onOpenEq)
        if (spec.id in listOf(AppThemeId.WARM_TERRACOTTA, AppThemeId.TEAL_YELLOW, AppThemeId.NAVY_CORAL)) {
          CardAction(Icons.Rounded.Share, "Share", if (showStatus) "Send" else null, spec, liquidGlass, Modifier.weight(1f), onShare)
          CardAction(Icons.AutoMirrored.Rounded.QueueMusic, "Queue", if (showStatus) "$queueCount" else null, spec, liquidGlass, Modifier.weight(1f), onOpenQueue)
        } else {
          CardAction(Icons.Rounded.Lyrics, "Lyrics", null, spec, liquidGlass, Modifier.weight(1f), onOpenLyrics)
          CardAction(Icons.AutoMirrored.Rounded.QueueMusic, "Queue", null, spec, liquidGlass, Modifier.weight(1f), onOpenQueue)
        }
      }
    }
  }
}

@Composable
private fun PillActionChip(icon: ImageVector, label: String, liquidGlass: Boolean, onClick: () -> Unit) {
  val spec = LocalBeeThemeSpec.current
  Row(
    modifier = Modifier
      .height(48.dp)
      .beeSurface(
        spec = spec,
        liquidGlass = liquidGlass,
        shape = CircleShape,
        solidColor = Color.White.copy(alpha = 0.12f),
        darkAlpha = 0.16f
      )
      .clickable { onClick() }
      .padding(horizontal = 14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
    Spacer(Modifier.width(6.dp))
    Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1)
  }
}

@Composable
private fun FramelessAction(icon: ImageVector, label: String, spec: BeeThemeSpec, onClick: () -> Unit) {
  Column(
    modifier = Modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable { onClick() }
      .padding(horizontal = 12.dp, vertical = 8.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Icon(icon, contentDescription = label, tint = spec.ink, modifier = Modifier.size(22.dp))
    Spacer(Modifier.height(4.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = spec.ink)
  }
}

@Composable
private fun CardAction(
  icon: ImageVector,
  label: String,
  subLabel: String?,
  spec: BeeThemeSpec,
  liquidGlass: Boolean,
  modifier: Modifier,
  onClick: () -> Unit
) {
  Column(
    modifier = modifier
      .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = RoundedCornerShape(16.dp), solidColor = spec.surface)
      .clickable { onClick() }
      .padding(vertical = 10.dp),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Icon(
      icon,
      contentDescription = label,
      tint = if (spec.id == AppThemeId.WARM_TERRACOTTA) spec.primary else spec.ink,
      modifier = Modifier.size(20.dp)
    )
    Spacer(Modifier.height(3.dp))
    Text(
      label,
      style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
      color = spec.ink,
      maxLines = 1
    )
    if (subLabel != null) {
      Text(
        subLabel,
        style = MaterialTheme.typography.labelSmall,
        color = if (subLabel == "Off") spec.accent else spec.mutedInk,
        maxLines = 1
      )
    }
  }
}
