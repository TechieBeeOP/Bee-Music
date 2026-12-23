package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PlaylistAdd
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomPlaylist
import com.example.data.model.Song
import com.example.data.model.formatDuration
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.beeSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayingQueueSheet(
  queue: List<Song>,
  currentIndex: Int,
  isPlaying: Boolean,
  onDismiss: () -> Unit,
  onSelectIndex: (Int) -> Unit,
  onRemoveIndex: (Int) -> Unit,
  onMoveItem: (Int, Int) -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    containerColor = if (liquidGlass) spec.surface.copy(alpha = 0.94f) else spec.surface,
    contentColor = spec.ink
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("Playing queue", style = MaterialTheme.typography.titleLarge, color = spec.ink)
          Text("${queue.size} songs in queue", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
        }
        IconButton(onClick = onDismiss) {
          Icon(Icons.Outlined.Close, contentDescription = "Close queue", tint = spec.mutedInk)
        }
      }
      if (queue.isEmpty()) {
        EmptyLibraryCard(
          icon = Icons.Outlined.QueueMusic,
          title = "Queue is empty",
          message = "Pick any song, folder, or playlist to start playing."
        )
      } else {
        LazyColumn(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          itemsIndexed(queue, key = { idx, s -> "${s.id}_$idx" }) { idx, song ->
            val isCurrent = idx == currentIndex
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = RoundedCornerShape(16.dp),
                  solidColor = if (isCurrent) spec.secondary.copy(alpha = 0.75f) else spec.surface,
                  glassTint = if (isCurrent) spec.primary.copy(alpha = 0.16f) else null,
                  lightAlpha = 0.72f,
                  darkAlpha = 0.16f
                )
                .clickable { onSelectIndex(idx) }
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              AlbumArtwork(song.albumArtUri, modifier = Modifier.size(44.dp), shape = RoundedCornerShape(10.dp))
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = song.title,
                  style = MaterialTheme.typography.titleSmall,
                  color = if (isCurrent) spec.primary else spec.ink,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Text(
                  text = "${song.artist} • ${formatDuration(song.durationMs)}",
                  style = MaterialTheme.typography.bodySmall,
                  color = spec.mutedInk,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              if (isCurrent) {
                AnimatedEqBars(isPlaying = isPlaying, color = spec.primary, modifier = Modifier.padding(end = 6.dp))
              }
              if (idx > 0) {
                IconButton(onClick = { onMoveItem(idx, idx - 1) }) {
                  Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", tint = spec.mutedInk, modifier = Modifier.size(18.dp))
                }
              }
              if (idx < queue.lastIndex) {
                IconButton(onClick = { onMoveItem(idx, idx + 1) }) {
                  Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", tint = spec.mutedInk, modifier = Modifier.size(18.dp))
                }
              }
              IconButton(onClick = { onRemoveIndex(idx) }) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove from queue", tint = spec.mutedInk, modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerSheet(
  remainingMs: Long,
  sleepAfterTrack: Boolean,
  onSelectMinutes: (Int) -> Unit,
  onToggleAfterTrack: () -> Unit,
  onDismiss: () -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  val presets = listOf(10, 15, 30, 45, 60, 90)
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = if (liquidGlass) spec.surface.copy(alpha = 0.94f) else spec.surface,
    contentColor = spec.ink
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.NightsStay, contentDescription = null, tint = spec.primary)
        Spacer(Modifier.width(10.dp))
        Text("Sleep timer", style = MaterialTheme.typography.titleLarge, color = spec.ink)
      }
      Spacer(Modifier.height(6.dp))
      val status = when {
        sleepAfterTrack -> "Playback stops after the current track"
        remainingMs > 0L -> "Stopping in ${formatDuration(remainingMs)}"
        else -> "Timer is off"
      }
      Text(status, style = MaterialTheme.typography.bodyMedium, color = spec.mutedInk)
      Spacer(Modifier.height(16.dp))
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        presets.chunked(3).forEach { rowItems ->
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            rowItems.forEach { mins ->
              OutlinedButton(
                onClick = {
                  onSelectMinutes(mins)
                  onDismiss()
                },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .beeSurface(
                    spec = spec,
                    liquidGlass = liquidGlass,
                    shape = RoundedCornerShape(14.dp),
                    solidColor = spec.surface,
                    lightAlpha = 0.72f,
                    darkAlpha = 0.14f
                  ),
                shape = RoundedCornerShape(14.dp)
              ) {
                Text("${mins} min", fontWeight = FontWeight.SemiBold, color = spec.ink)
              }
            }
          }
        }
      }
      Spacer(Modifier.height(12.dp))
      Button(
        onClick = {
          onToggleAfterTrack()
          onDismiss()
        },
        colors = ButtonDefaults.buttonColors(
          containerColor = if (sleepAfterTrack) spec.primary else spec.surfaceAlt,
          contentColor = if (sleepAfterTrack) spec.onPrimary else spec.ink
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(48.dp)
      ) {
        Text(if (sleepAfterTrack) "Cancel end-of-track stop" else "Stop after current track")
      }
      if (remainingMs > 0L || sleepAfterTrack) {
        Spacer(Modifier.height(8.dp))
        TextButton(
          onClick = {
            onSelectMinutes(0)
            onDismiss()
          },
          modifier = Modifier.fillMaxWidth()
        ) {
          Text("Turn off timer", color = spec.mutedInk)
        }
      }
      Spacer(Modifier.height(20.dp))
    }
  }
}

@Composable
fun CreatePlaylistDialog(
  onDismiss: () -> Unit,
  onCreate: (String) -> Unit
) {
  var name by remember { mutableStateOf("") }
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = if (liquidGlass) spec.surface.copy(alpha = 0.96f) else spec.surface,
    titleContentColor = spec.ink,
    textContentColor = spec.ink,
    title = { Text("New playlist") },
    text = {
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        placeholder = { Text("Playlist name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("create_playlist_input")
      )
    },
    confirmButton = {
      Button(
        onClick = {
          if (name.isNotBlank()) {
            onCreate(name.trim())
            onDismiss()
          }
        },
        colors = ButtonDefaults.buttonColors(containerColor = spec.primary, contentColor = spec.onPrimary),
        modifier = Modifier.testTag("create_playlist_confirm")
      ) { Text("Create") }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Cancel", color = spec.mutedInk) }
    }
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddToPlaylistSheet(
  song: Song,
  playlists: List<CustomPlaylist>,
  onAddToPlaylist: (Long) -> Unit,
  onCreateNew: () -> Unit,
  onDismiss: () -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = if (liquidGlass) spec.surface.copy(alpha = 0.94f) else spec.surface,
    contentColor = spec.ink
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Text(
        text = "Add to playlist",
        style = MaterialTheme.typography.titleLarge,
        color = spec.ink,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
      )
      Text(
        text = song.title,
        style = MaterialTheme.typography.bodySmall,
        color = spec.mutedInk,
        modifier = Modifier.padding(horizontal = 20.dp)
      )
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp)
          .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = RoundedCornerShape(14.dp), solidColor = spec.surface, lightAlpha = 0.72f)
          .clickable {
            onDismiss()
            onCreateNew()
          }
          .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Box(
          modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(spec.secondary),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Outlined.PlaylistAdd, contentDescription = null, tint = spec.primary)
        }
        Spacer(Modifier.width(12.dp))
        Text("Create new playlist", style = MaterialTheme.typography.titleSmall, color = spec.primary)
      }
      playlists.forEach { pl ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = RoundedCornerShape(14.dp), solidColor = spec.surface, lightAlpha = 0.68f)
            .clickable {
              onAddToPlaylist(pl.id)
              onDismiss()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(spec.surfaceAlt),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = spec.ink)
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(pl.name, style = MaterialTheme.typography.titleSmall, color = spec.ink)
            Text("${pl.songIds.size} songs", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongOverflowSheet(
  song: Song,
  isFavorite: Boolean,
  onPlayNext: () -> Unit,
  onAddToQueue: () -> Unit,
  onToggleFavorite: () -> Unit,
  onAddToPlaylist: () -> Unit,
  onShare: (Context) -> Unit,
  onDismiss: () -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  val context = LocalContext.current
  var showInfo by remember { mutableStateOf(false) }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = if (liquidGlass) spec.surface.copy(alpha = 0.94f) else spec.surface,
    contentColor = spec.ink
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 6.dp)
          .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = RoundedCornerShape(16.dp), solidColor = spec.surface, lightAlpha = 0.74f)
          .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        AlbumArtwork(song.albumArtUri, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(song.title, style = MaterialTheme.typography.titleMedium, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
          Text("${song.artist} • ${song.album}", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
      }
      Spacer(Modifier.height(6.dp))
      SheetActionRow(Icons.Rounded.PlaylistPlay, "Play next") { onPlayNext(); onDismiss() }
      SheetActionRow(Icons.Outlined.QueueMusic, "Add to queue") { onAddToQueue(); onDismiss() }
      SheetActionRow(
        if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
        if (isFavorite) "Remove from favorites" else "Add to favorites"
      ) { onToggleFavorite(); onDismiss() }
      SheetActionRow(Icons.Outlined.PlaylistAdd, "Add to playlist") { onDismiss(); onAddToPlaylist() }
      SheetActionRow(Icons.Outlined.Share, "Share track info") { onShare(context); onDismiss() }
      SheetActionRow(Icons.Outlined.Info, "Track details") { showInfo = !showInfo }

      if (showInfo) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = RoundedCornerShape(14.dp), solidColor = spec.surfaceAlt, lightAlpha = 0.72f)
            .padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text("Folder: ${song.folderName}", style = MaterialTheme.typography.bodySmall, color = spec.ink)
          Text("Duration: ${formatDuration(song.durationMs)}", style = MaterialTheme.typography.bodySmall, color = spec.ink)
          Text("Format: ${song.mimeType}", style = MaterialTheme.typography.bodySmall, color = spec.ink)
          if (song.sizeBytes > 0L) {
            val mb = song.sizeBytes / (1024f * 1024f)
            Text("Size: ${"%.2f".format(mb)} MB", style = MaterialTheme.typography.bodySmall, color = spec.ink)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioOutputSheet(onDismiss: () -> Unit) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  val context = LocalContext.current
  ModalBottomSheet(
    onDismissRequest = onDismiss,
    containerColor = if (liquidGlass) spec.surface.copy(alpha = 0.94f) else spec.surface,
    contentColor = spec.ink
  ) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
      Text(
        "Audio output",
        style = MaterialTheme.typography.titleLarge,
        color = spec.ink,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
      )
      SheetActionRow(Icons.Rounded.Speaker, "Phone speaker (default)") { onDismiss() }
      SheetActionRow(Icons.Rounded.BluetoothAudio, "Open Bluetooth devices") {
        runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        onDismiss()
      }
      SheetActionRow(Icons.Rounded.Speaker, "System sound settings") {
        runCatching { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        onDismiss()
      }
    }
  }
}

@Composable
private fun SheetActionRow(
  icon: ImageVector,
  label: String,
  onClick: () -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 3.dp)
      .height(50.dp)
      .beeSurface(
        spec = spec,
        liquidGlass = liquidGlass,
        shape = RoundedCornerShape(14.dp),
        solidColor = Color.Transparent,
        lightAlpha = 0.62f,
        darkAlpha = 0.12f
      )
      .clickable { onClick() }
      .padding(horizontal = 12.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Box(
      modifier = Modifier.size(34.dp).clip(CircleShape).background(spec.surfaceAlt),
      contentAlignment = Alignment.Center
    ) {
      Icon(icon, contentDescription = null, tint = spec.ink, modifier = Modifier.size(18.dp))
    }
    Spacer(Modifier.width(14.dp))
    Text(label, style = MaterialTheme.typography.bodyLarge, color = spec.ink)
  }
}
