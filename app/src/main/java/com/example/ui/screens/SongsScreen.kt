package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Song
import com.example.data.model.SongSortOption
import com.example.data.model.formatDuration
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.AnimatedEqBars
import com.example.ui.components.EmptyLibraryCard
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeUiState
import kotlinx.coroutines.launch

@Composable
fun SongsScreen(
  state: BeeUiState,
  onPlaySong: (Song, List<Song>) -> Unit,
  onShuffleAll: () -> Unit,
  onSongOverflow: (Song) -> Unit,
  onChangeSort: (SongSortOption) -> Unit,
  onRequestPermission: () -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val sorted = remember(state.songs, state.settings.songSort) { state.sortedSongs(state.songs) }
  val listState = rememberLazyListState()
  val scope = rememberCoroutineScope()
  var showSortMenu by remember { mutableStateOf(false) }

  val alphabet = remember { listOf("#") + ('A'..'Z').map { it.toString() } }
  val letterIndexMap = remember(sorted) {
    val map = mutableMapOf<String, Int>()
    sorted.forEachIndexed { idx, song ->
      val first = song.title.trim().firstOrNull()?.uppercaseChar()
      val key = if (first != null && first in 'A'..'Z') first.toString() else "#"
      if (!map.containsKey(key)) map[key] = idx
    }
    map
  }

  var activeLetter by remember { mutableStateOf<String?>(null) }
  var scrollerHeightPx by remember { mutableStateOf(1) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
      .statusBarsPadding()
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text("Songs", style = MaterialTheme.typography.headlineMedium, color = spec.ink)
          Text("${sorted.size} tracks", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box {
            IconButton(onClick = { showSortMenu = true }, modifier = Modifier.testTag("songs_sort_button")) {
              Icon(Icons.Rounded.Sort, contentDescription = "Sort songs", tint = spec.ink)
            }
            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
              SongSortOption.entries.forEach { opt ->
                DropdownMenuItem(
                  text = { Text(opt.label) },
                  onClick = { onChangeSort(opt); showSortMenu = false }
                )
              }
            }
          }
          IconButton(
            onClick = onShuffleAll,
            modifier = Modifier.clip(CircleShape).background(spec.secondary).testTag("songs_shuffle_button")
          ) {
            Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle songs", tint = spec.ink)
          }
        }
      }

      if (!state.hasAudioPermission) {
        EmptyLibraryCard(
          icon = Icons.Outlined.MusicNote,
          title = "Audio permission needed",
          message = "Allow Bee Music to read audio files on your device.",
          actionLabel = "Grant access",
          onAction = onRequestPermission
        )
      } else if (sorted.isEmpty()) {
        EmptyLibraryCard(
          icon = Icons.Outlined.MusicNote,
          title = "No songs found",
          message = "Copy music files to your device and rescan from Settings."
        )
      } else {
        LazyColumn(
          state = listState,
          contentPadding = PaddingValues(start = 16.dp, end = 34.dp, bottom = 148.dp)
        ) {
          itemsIndexed(sorted, key = { _, song -> song.id }) { _, song ->
            val isCurrent = state.playback.currentSong?.id == song.id
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (isCurrent) spec.secondary.copy(alpha = 0.55f) else spec.background)
                .clickable { onPlaySong(song, sorted) }
                .padding(horizontal = 8.dp, vertical = 9.dp)
                .testTag("song_row_${song.id}"),
              verticalAlignment = Alignment.CenterVertically
            ) {
              AlbumArtwork(song.albumArtUri, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = song.title,
                  style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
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
                AnimatedEqBars(isPlaying = state.playback.isPlaying, color = spec.primary, modifier = Modifier.padding(end = 4.dp))
              }
              IconButton(onClick = { onSongOverflow(song) }) {
                Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = spec.mutedInk, modifier = Modifier.size(20.dp))
              }
            }
          }
        }
      }
    }

    // Draggable right-edge # / A-Z fast scroller
    if (sorted.isNotEmpty()) {
      Column(
        modifier = Modifier
          .align(Alignment.CenterEnd)
          .padding(top = 84.dp, bottom = 148.dp, end = 2.dp)
          .width(24.dp)
          .fillMaxHeight()
          .onSizeChanged { scrollerHeightPx = it.height.coerceAtLeast(1) }
          .pointerInput(letterIndexMap) {
            detectVerticalDragGestures(
              onDragStart = { offset ->
                val idx = ((offset.y / scrollerHeightPx.toFloat()) * alphabet.size)
                  .toInt()
                  .coerceIn(0, alphabet.lastIndex)
                val letter = alphabet[idx]
                activeLetter = letter
                letterIndexMap[letter]?.let { target ->
                  scope.launch { listState.scrollToItem(target) }
                }
              },
              onDragEnd = { activeLetter = null },
              onDragCancel = { activeLetter = null },
              onVerticalDrag = { change, _ ->
                change.consume()
                val idx = ((change.position.y / scrollerHeightPx.toFloat()) * alphabet.size)
                  .toInt()
                  .coerceIn(0, alphabet.lastIndex)
                val letter = alphabet[idx]
                activeLetter = letter
                letterIndexMap[letter]?.let { target ->
                  scope.launch { listState.scrollToItem(target) }
                }
              }
            )
          }
          .testTag("songs_fast_scroller"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
      ) {
        alphabet.forEach { letter ->
          val highlighted = activeLetter == letter
          Text(
            text = letter,
            style = MaterialTheme.typography.labelSmall.copy(
              fontWeight = if (highlighted) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (highlighted) spec.primary else spec.mutedInk.copy(alpha = 0.72f),
            modifier = Modifier.clickable {
              activeLetter = letter
              letterIndexMap[letter]?.let { target ->
                scope.launch { listState.scrollToItem(target) }
              }
            }
          )
        }
      }

      // Floating letter bubble while dragging
      activeLetter?.let { letter ->
        Box(
          modifier = Modifier
            .align(Alignment.Center)
            .size(72.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(spec.primary)
            .border(1.5.dp, spec.surface, RoundedCornerShape(24.dp))
            .testTag("fast_scroller_bubble"),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = letter,
            style = MaterialTheme.typography.displaySmall,
            color = spec.onPrimary
          )
        }
      }
    }
  }
}
