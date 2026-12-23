package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.R
import com.example.data.model.AppThemeId
import com.example.data.model.buildDeterministicWaveform
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.TrackScrubber
import com.example.ui.theme.LocalAlbumTint
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeUiState

@Composable
fun LyricsScreen(
  state: BeeUiState,
  onBack: () -> Unit,
  onTogglePlayPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onSeekTo: (Long) -> Unit,
  onToggleShuffle: () -> Unit,
  onCycleRepeat: () -> Unit,
  onToggleFavorite: (Long) -> Unit,
  onOpenQueue: () -> Unit,
  onOpenSleep: () -> Unit,
  onOpenEq: () -> Unit,
  onSaveLyrics: (Long, String) -> Unit,
  onImportLyricsUri: (Long, android.net.Uri) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val albumTint = LocalAlbumTint.current
  val playback = state.playback
  val song = playback.currentSong
  var showPasteDialog by remember { mutableStateOf(false) }

  val lrcPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
    if (uri != null && song != null) {
      onImportLyricsUri(song.id, uri)
    }
  }

  val isDynamic = spec.id == AppThemeId.DYNAMIC
  val bgBrush = when (spec.id) {
    AppThemeId.DYNAMIC -> {
      val base = albumTint ?: Color(0xFF6B6A12)
      Brush.verticalGradient(listOf(base.copy(alpha = 0.94f), Color(0xFF3E3508).copy(alpha = 0.98f)))
    }
    AppThemeId.NEON_LIME -> Brush.verticalGradient(listOf(Color(0xFFFAFDF4), Color(0xFFF3FAE4)))
    AppThemeId.WARM_TERRACOTTA -> Brush.verticalGradient(listOf(Color(0xFFFDF3E9), Color(0xFFF7E2CE)))
    AppThemeId.TEAL_YELLOW -> Brush.verticalGradient(listOf(Color(0xFFFBF9EE), Color(0xFFE7F2F0)))
    AppThemeId.NAVY_CORAL -> Brush.verticalGradient(listOf(Color(0xFFFCF7F2), Color(0xFFFCEEE6)))
    AppThemeId.MINIMAL_WHITE -> Brush.verticalGradient(listOf(Color.White, Color.White))
  }

  val activeInk = if (isDynamic) Color.White else spec.ink
  val inactiveInk = if (isDynamic) Color.White.copy(alpha = 0.42f) else spec.ink.copy(alpha = 0.36f)
  val barColor = when (spec.id) {
    AppThemeId.DYNAMIC -> Color.White
    AppThemeId.NEON_LIME -> spec.primary
    AppThemeId.MINIMAL_WHITE -> spec.ink
    AppThemeId.WARM_TERRACOTTA -> spec.primary
    AppThemeId.TEAL_YELLOW -> spec.accent
    AppThemeId.NAVY_CORAL -> spec.accent
  }

  val activeLineIndex = remember(state.currentLyrics, playback.positionMs) {
    val idx = state.currentLyrics.indexOfLast { it.timeMs <= playback.positionMs }
    idx.coerceAtLeast(0)
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(bgBrush)
      .statusBarsPadding()
      .navigationBarsPadding()
  ) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("lyrics_back_button")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = activeInk)
        }
        Row {
          if (song != null) {
            IconButton(onClick = { lrcPicker.launch(arrayOf("*/*")) }) {
              Icon(Icons.Outlined.FileUpload, contentDescription = "Import .lrc file", tint = activeInk)
            }
            IconButton(onClick = { showPasteDialog = true }) {
              Icon(Icons.Outlined.EditNote, contentDescription = "Paste lyrics", tint = activeInk)
            }
          }
        }
      }

      // Synced lyric lines area
      if (state.currentLyrics.isEmpty()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = inactiveInk, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(12.dp))
            Text("No lyrics saved for this track", style = MaterialTheme.typography.titleMedium, color = activeInk)
            Spacer(Modifier.height(6.dp))
            Text(
              "Import a synced .lrc file or paste lyrics to follow along.",
              style = MaterialTheme.typography.bodyMedium,
              color = inactiveInk
            )
            if (song != null) {
              Spacer(Modifier.height(16.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                  onClick = { lrcPicker.launch(arrayOf("*/*")) },
                  colors = ButtonDefaults.buttonColors(containerColor = barColor, contentColor = if (isDynamic || spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.TEAL_YELLOW)) Color(0xFF141714) else Color.White)
                ) { Text("Import .lrc") }
                OutlinedButton(onClick = { showPasteDialog = true }) {
                  Text("Paste", color = activeInk)
                }
              }
            }
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier.weight(1f).fillMaxWidth(),
          contentPadding = PaddingValues(vertical = 20.dp),
          verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
          itemsIndexed(state.currentLyrics) { idx, line ->
            val isActive = idx == activeLineIndex
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onSeekTo(line.timeMs) },
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (isActive) {
                Box(
                  modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(barColor)
                )
                Spacer(Modifier.width(12.dp))
              }
              Text(
                text = line.text,
                style = MaterialTheme.typography.displaySmall.copy(
                  fontWeight = FontWeight.Bold
                ),
                color = if (isActive) activeInk else inactiveInk
              )
            }
          }
        }
      }

      // Compact track row + scrubber + transport + bottom chips
      if (song != null) {
        val isFav = state.isFavorite(song.id)
        val waveform = remember(song.id) { buildDeterministicWaveform(song.id, 44) }
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          AlbumArtwork(song.albumArtUri, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.titleLarge, color = activeInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${song.artist} · ${song.album}", style = MaterialTheme.typography.bodySmall, color = inactiveInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          IconButton(onClick = { onToggleFavorite(song.id) }) {
            Icon(
              imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = stringResource(R.string.cd_favorite),
              tint = activeInk
            )
          }
        }

        TrackScrubber(
          positionMs = playback.positionMs,
          durationMs = playback.durationMs,
          waveform = waveform,
          spec = spec,
          onSeekTo = onSeekTo
        )

        Spacer(Modifier.height(6.dp))

        if (isDynamic) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(0.16f)).clickable { onPrevious() }, contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Box(Modifier.weight(1.1f).height(64.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFFE7EFEA)).clickable { onTogglePlayPause() }, contentAlignment = Alignment.Center) {
              Icon(if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = Color(0xFF141815), modifier = Modifier.size(32.dp))
            }
            Box(Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(22.dp)).background(Color.White.copy(0.16f)).clickable { onNext() }, contentAlignment = Alignment.Center) {
              Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = Color.White, modifier = Modifier.size(30.dp))
            }
          }
        } else {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onToggleShuffle) {
              Icon(Icons.Rounded.Shuffle, contentDescription = stringResource(R.string.cd_shuffle), tint = if (playback.shuffleEnabled) barColor else activeInk)
            }
            IconButton(onClick = onPrevious, modifier = Modifier.size(48.dp).clip(CircleShape).background(spec.surfaceAlt)) {
              Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = activeInk)
            }
            Box(
              modifier = Modifier.size(62.dp).clip(CircleShape).background(spec.playButtonBg).clickable { onTogglePlayPause() },
              contentAlignment = Alignment.Center
            ) {
              Icon(if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = spec.playButtonIcon, modifier = Modifier.size(30.dp))
            }
            IconButton(onClick = onNext, modifier = Modifier.size(48.dp).clip(CircleShape).background(spec.surfaceAlt)) {
              Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = activeInk)
            }
            IconButton(onClick = onCycleRepeat) {
              Icon(if (playback.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = stringResource(R.string.cd_repeat), tint = if (playback.repeatMode != Player.REPEAT_MODE_OFF) barColor else activeInk)
            }
          }
        }

        Spacer(Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          LyricsChip(Icons.Rounded.NightsStay, "Sleep", false, isDynamic, barColor, activeInk, onOpenSleep)
          LyricsChip(Icons.Rounded.Tune, "Equalizer", false, isDynamic, barColor, activeInk, onOpenEq)
          LyricsChip(Icons.Rounded.Lyrics, "Lyrics", true, isDynamic, barColor, activeInk, onBack)
          LyricsChip(Icons.AutoMirrored.Rounded.QueueMusic, "Queue", false, isDynamic, barColor, activeInk, onOpenQueue)
        }
      }
    }
  }

  if (showPasteDialog && song != null) {
    var draft by remember { mutableStateOf(state.songMetaMap[song.id]?.rawLyrics.orEmpty()) }
    AlertDialog(
      onDismissRequest = { showPasteDialog = false },
      title = { Text("Paste lyrics") },
      text = {
        OutlinedTextField(
          value = draft,
          onValueChange = { draft = it },
          placeholder = { Text("[00:12.00] Paste .lrc or plain lyrics...") },
          minLines = 5,
          maxLines = 9,
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        Button(onClick = { onSaveLyrics(song.id, draft); showPasteDialog = false }) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showPasteDialog = false }) { Text("Cancel") }
      }
    )
  }
}

@Composable
private fun LyricsChip(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  label: String,
  active: Boolean,
  isDynamic: Boolean,
  accent: Color,
  ink: Color,
  onClick: () -> Unit
) {
  val bg = when {
    active && !isDynamic -> accent
    isDynamic -> Color.White.copy(alpha = if (active) 0.26f else 0.14f)
    else -> Color.White.copy(alpha = 0.72f)
  }
  val fg = when {
    active && isDynamic -> Color.White
    active && (accent == Color(0xFFC2F500) || accent == Color(0xFFFFC629)) -> Color(0xFF141714)
    active -> Color.White
    else -> ink
  }
  Row(
    modifier = Modifier
      .height(40.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(bg)
      .border(1.dp, if (isDynamic) Color.White.copy(0.24f) else Color.Black.copy(0.08f), RoundedCornerShape(14.dp))
      .clickable { onClick() }
      .padding(horizontal = 14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
    Spacer(Modifier.width(6.dp))
    Text(label, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
  }
}
