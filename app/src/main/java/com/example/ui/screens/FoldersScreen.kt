package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.FolderItem
import com.example.data.model.Song
import com.example.data.model.formatDuration
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.AnimatedEqBars
import com.example.ui.components.EmptyLibraryCard
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeUiState

@Composable
fun FoldersScreen(
  state: BeeUiState,
  onOpenFolder: (FolderItem) -> Unit,
  onRequestPermission: () -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
      .statusBarsPadding()
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Text("Folders", style = MaterialTheme.typography.headlineMedium, color = spec.ink)
      Text("${state.folders.size} audio folders", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
    }

    if (!state.hasAudioPermission) {
      EmptyLibraryCard(
        icon = Icons.Outlined.Folder,
        title = "Audio permission needed",
        message = "Grant permission to browse your Music and Download folders.",
        actionLabel = "Grant access",
        onAction = onRequestPermission
      )
    } else if (state.folders.isEmpty()) {
      EmptyLibraryCard(
        icon = Icons.Outlined.Folder,
        title = "No folders found",
        message = "Place audio files into device folders and rescan from Settings."
      )
    } else {
      LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
        items(state.folders, key = { it.path }) { folder ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 5.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(spec.surface)
              .border(1.dp, spec.border, RoundedCornerShape(18.dp))
              .clickable { onOpenFolder(folder) }
              .padding(14.dp)
              .testTag("folder_item_${folder.name}"),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(spec.secondary),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Outlined.Folder, contentDescription = null, tint = spec.primary, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(folder.name, style = MaterialTheme.typography.titleMedium, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text(
                text = "${folder.songCount} songs • ${formatDuration(folder.totalDurationMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = spec.mutedInk
              )
              Text(
                text = folder.path,
                style = MaterialTheme.typography.labelSmall,
                color = spec.mutedInk.copy(alpha = 0.72f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = "Open folder", tint = spec.mutedInk)
          }
        }
        item { Spacer(Modifier.height(148.dp)) }
      }
    }
  }
}

@Composable
fun FolderDetailScreen(
  folderName: String,
  songs: List<Song>,
  state: BeeUiState,
  onBack: () -> Unit,
  onPlaySong: (Song, List<Song>) -> Unit,
  onPlayAll: () -> Unit,
  onShuffle: () -> Unit,
  onSongOverflow: (Song) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  Column(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
      .statusBarsPadding()
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("folder_detail_back")) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = spec.ink)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(folderName, style = MaterialTheme.typography.titleLarge, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${songs.size} songs • ${formatDuration(songs.sumOf { it.durationMs })}", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Button(
        onClick = onPlayAll,
        colors = ButtonDefaults.buttonColors(containerColor = spec.primary, contentColor = spec.onPrimary),
        shape = CircleShape,
        modifier = Modifier.weight(1f).height(48.dp)
      ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text("Play all", fontWeight = FontWeight.SemiBold)
      }
      IconButton(
        onClick = onShuffle,
        modifier = Modifier
          .size(48.dp)
          .clip(CircleShape)
          .background(spec.surface)
          .border(1.dp, spec.border, CircleShape)
      ) {
        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle folder", tint = spec.ink)
      }
    }

    LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
      items(songs, key = { it.id }) { song ->
        val isCurrent = state.playback.currentSong?.id == song.id
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isCurrent) spec.secondary.copy(0.5f) else spec.background)
            .clickable { onPlaySong(song, songs) }
            .padding(horizontal = 8.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          AlbumArtwork(song.albumArtUri, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.titleSmall, color = if (isCurrent) spec.primary else spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${song.artist} • ${formatDuration(song.durationMs)}", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          if (isCurrent) AnimatedEqBars(isPlaying = state.playback.isPlaying, color = spec.primary)
          IconButton(onClick = { onSongOverflow(song) }) {
            Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = spec.mutedInk)
          }
        }
      }
      item { Spacer(Modifier.height(148.dp)) }
    }
  }
}
