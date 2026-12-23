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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CustomPlaylist
import com.example.data.model.PlaylistSortOption
import com.example.data.model.SmartPlaylistType
import com.example.data.model.Song
import com.example.data.model.formatDuration
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.AnimatedEqBars
import com.example.ui.components.EmptyLibraryCard
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeUiState

@Composable
fun PlaylistsScreen(
  state: BeeUiState,
  onOpenSmartPlaylist: (SmartPlaylistType) -> Unit,
  onOpenCustomPlaylist: (Long) -> Unit,
  onCreatePlaylistClick: () -> Unit,
  onDeletePlaylist: (Long) -> Unit,
  onToggleGridMode: (Boolean) -> Unit,
  onChangeSort: (PlaylistSortOption) -> Unit,
  onPlayPlaylist: (List<Song>) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  var showSortMenu by remember { mutableStateOf(false) }
  val playlists = remember(state.customPlaylists, state.settings.playlistSort) { state.sortedCustomPlaylists() }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
      .statusBarsPadding()
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
    ) {
      item {
        Text("Playlists", style = MaterialTheme.typography.headlineMedium, color = spec.ink)
        Spacer(Modifier.height(12.dp))
      }

      // Smart playlists with watermark icons matching Step 3 reference
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmartPlaylistTile(
              title = "Favorites",
              count = state.songsForSmartPlaylist(SmartPlaylistType.FAVORITES).size,
              icon = Icons.Rounded.Favorite,
              bg = Color(0xFFCDEEE5),
              fg = Color(0xFF0F2D27),
              modifier = Modifier.weight(1f),
              onClick = { onOpenSmartPlaylist(SmartPlaylistType.FAVORITES) }
            )
            SmartPlaylistTile(
              title = "History",
              count = state.songsForSmartPlaylist(SmartPlaylistType.HISTORY).size,
              icon = Icons.Outlined.History,
              bg = Color(0xFF28483D),
              fg = Color(0xFFE7F5EF),
              modifier = Modifier.weight(1f),
              onClick = { onOpenSmartPlaylist(SmartPlaylistType.HISTORY) }
            )
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SmartPlaylistTile(
              title = "Recently Played",
              count = state.songsForSmartPlaylist(SmartPlaylistType.RECENTLY_PLAYED).size,
              icon = Icons.Outlined.History,
              bg = spec.surface,
              fg = spec.ink,
              modifier = Modifier.weight(1f),
              bordered = true,
              onClick = { onOpenSmartPlaylist(SmartPlaylistType.RECENTLY_PLAYED) }
            )
            SmartPlaylistTile(
              title = "Last Added",
              count = state.songsForSmartPlaylist(SmartPlaylistType.LAST_ADDED).size,
              icon = Icons.Rounded.NewReleases,
              bg = spec.surface,
              fg = spec.ink,
              modifier = Modifier.weight(1f),
              bordered = true,
              onClick = { onOpenSmartPlaylist(SmartPlaylistType.LAST_ADDED) }
            )
          }
          SmartPlaylistTile(
            title = "Most Played",
            count = state.songsForSmartPlaylist(SmartPlaylistType.MOST_PLAYED).size,
            icon = Icons.AutoMirrored.Rounded.TrendingUp,
            bg = spec.secondary,
            fg = spec.onSecondary,
            modifier = Modifier.fillMaxWidth(),
            onClick = { onOpenSmartPlaylist(SmartPlaylistType.MOST_PLAYED) }
          )
        }
        Spacer(Modifier.height(18.dp))
      }

      // Sort pill + List/Grid toggle capsule
      item {
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box {
            Row(
              modifier = Modifier
                .clip(CircleShape)
                .background(spec.surface)
                .border(1.dp, spec.border, CircleShape)
                .clickable { showSortMenu = true }
                .padding(horizontal = 14.dp, vertical = 9.dp)
                .testTag("playlists_sort_pill"),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(state.settings.playlistSort.label, style = MaterialTheme.typography.labelLarge, color = spec.ink)
            }
            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
              PlaylistSortOption.entries.forEach { opt ->
                DropdownMenuItem(text = { Text(opt.label) }, onClick = { onChangeSort(opt); showSortMenu = false })
              }
            }
          }
          Row(
            modifier = Modifier
              .clip(CircleShape)
              .background(spec.surface)
              .border(1.dp, spec.border, CircleShape)
              .padding(3.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            IconButton(
              onClick = { onToggleGridMode(false) },
              modifier = Modifier.clip(CircleShape).background(if (!state.settings.playlistGridMode) spec.secondary else Color.Transparent)
            ) {
              Icon(Icons.Rounded.ViewAgenda, contentDescription = "List view", tint = spec.ink, modifier = Modifier.size(18.dp))
            }
            IconButton(
              onClick = { onToggleGridMode(true) },
              modifier = Modifier.clip(CircleShape).background(if (state.settings.playlistGridMode) spec.secondary else Color.Transparent)
            ) {
              Icon(Icons.Rounded.GridView, contentDescription = "Grid view", tint = spec.ink, modifier = Modifier.size(18.dp))
            }
          }
        }
      }

      if (playlists.isEmpty()) {
        item {
          EmptyLibraryCard(
            icon = Icons.Outlined.LibraryMusic,
            title = "No custom playlists yet",
            message = "Tap the + button to build your first playlist.",
            actionLabel = "Create playlist",
            onAction = onCreatePlaylistClick
          )
        }
      } else if (state.settings.playlistGridMode) {
        items(playlists.chunked(2)) { row ->
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            row.forEach { pl ->
              CustomPlaylistGridCard(
                playlist = pl,
                songs = state.songsForCustomPlaylist(pl.id),
                onOpen = { onOpenCustomPlaylist(pl.id) },
                onPlay = { onPlayPlaylist(state.songsForCustomPlaylist(pl.id)) },
                onDelete = { onDeletePlaylist(pl.id) },
                modifier = Modifier.weight(1f)
              )
            }
            if (row.size == 1) Spacer(Modifier.weight(1f))
          }
        }
      } else {
        items(playlists, key = { it.id }) { pl ->
          val plSongs = state.songsForCustomPlaylist(pl.id)
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 4.dp)
              .clip(RoundedCornerShape(16.dp))
              .background(spec.surface)
              .border(1.dp, spec.border, RoundedCornerShape(16.dp))
              .clickable { onOpenCustomPlaylist(pl.id) }
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            AlbumArtwork(plSongs.firstOrNull()?.albumArtUri, modifier = Modifier.size(52.dp), shape = RoundedCornerShape(12.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(pl.name, style = MaterialTheme.typography.titleSmall, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text("${plSongs.size} songs", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
            }
            IconButton(onClick = { onDeletePlaylist(pl.id) }) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete playlist", tint = spec.mutedInk)
            }
          }
        }
      }

      item { Spacer(Modifier.height(170.dp)) }
    }

    FloatingActionButton(
      onClick = onCreatePlaylistClick,
      containerColor = spec.primary,
      contentColor = spec.onPrimary,
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 18.dp, bottom = 156.dp)
        .testTag("create_playlist_fab")
    ) {
      Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_add_playlist))
    }
  }
}

@Composable
private fun SmartPlaylistTile(
  title: String,
  count: Int,
  icon: ImageVector,
  bg: Color,
  fg: Color,
  modifier: Modifier = Modifier,
  bordered: Boolean = false,
  onClick: () -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  Box(
    modifier = modifier
      .height(92.dp)
      .clip(RoundedCornerShape(22.dp))
      .background(bg)
      .then(if (bordered) Modifier.border(1.dp, spec.border, RoundedCornerShape(22.dp)) else Modifier)
      .clickable { onClick() }
      .padding(14.dp)
      .testTag("smart_playlist_${title.lowercase().replace(' ', '_')}")
  ) {
    // Large watermark icon
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = fg.copy(alpha = 0.16f),
      modifier = Modifier
        .size(64.dp)
        .align(Alignment.BottomEnd)
        .offset(x = 10.dp, y = 12.dp)
    )
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
      Box(
        modifier = Modifier.size(32.dp).clip(CircleShape).background(fg.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(18.dp))
      }
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("$count songs", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.72f))
      }
    }
  }
}

@Composable
private fun CustomPlaylistGridCard(
  playlist: CustomPlaylist,
  songs: List<Song>,
  onOpen: () -> Unit,
  onPlay: () -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  var showMenu by remember { mutableStateOf(false) }
  Column(modifier = modifier.clickable { onOpen() }) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
      AlbumArtwork(
        model = songs.firstOrNull()?.albumArtUri,
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxSize()
      )
      Box(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .padding(10.dp)
          .size(36.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.65f))
          .clickable { onPlay() },
        contentAlignment = Alignment.Center
      ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = Color.White, modifier = Modifier.size(20.dp))
      }
      Box(modifier = Modifier.align(Alignment.TopEnd)) {
        IconButton(onClick = { showMenu = true }) {
          Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = Color.White)
        }
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
          DropdownMenuItem(text = { Text("Delete playlist") }, onClick = { showMenu = false; onDelete() })
        }
      }
    }
    Spacer(Modifier.height(6.dp))
    Text(playlist.name, style = MaterialTheme.typography.titleSmall, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
    Text("${songs.size} songs", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
  }
}

@Composable
fun PlaylistDetailScreen(
  title: String,
  songs: List<Song>,
  isCustom: Boolean,
  isPinned: Boolean,
  state: BeeUiState,
  onBack: () -> Unit,
  onPlaySong: (Song, List<Song>) -> Unit,
  onPlayAll: () -> Unit,
  onShuffle: () -> Unit,
  onTogglePin: (() -> Unit)?,
  onRemoveSong: ((Long) -> Unit)?,
  onSongOverflow: (Song) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val collageArts = remember(songs) { songs.map { it.albumArtUri }.distinct().take(4) }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
  ) {
    // Diagonal album-art collage header matching Step 3 screenshot
    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(290.dp)
          .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
          .background(spec.surfaceAlt)
      ) {
        if (collageArts.isNotEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .rotate(-14f)
              .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            for (col in 0 until 3) {
              Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                for (row in 0 until 2) {
                  val art = collageArts[(col * 2 + row) % collageArts.size]
                  AlbumArtwork(
                    model = art,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                  )
                }
              }
            }
          }
        }
        // Fade into theme background
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                listOf(
                  Color.Black.copy(alpha = 0.25f),
                  Color.Transparent,
                  spec.background.copy(alpha = 0.92f),
                  spec.background
                )
              )
            )
        )
        IconButton(
          onClick = onBack,
          modifier = Modifier
            .align(Alignment.TopStart)
            .statusBarsPadding()
            .padding(8.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.35f))
            .testTag("playlist_detail_back")
        ) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = Color.White)
        }
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
          Text(title, style = MaterialTheme.typography.displaySmall, color = spec.ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
          Text(
            text = "${songs.size} songs • ${formatDuration(songs.sumOf { it.durationMs })}",
            style = MaterialTheme.typography.bodyMedium,
            color = spec.mutedInk
          )
        }
      }
    }

    // Play all pill + Shuffle + Pin buttons
    item {
      Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onPlayAll,
          colors = ButtonDefaults.buttonColors(containerColor = spec.primary, contentColor = spec.onPrimary),
          shape = CircleShape,
          modifier = Modifier.weight(1f).height(52.dp).testTag("playlist_play_all_button")
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Play all", fontWeight = FontWeight.Bold)
        }
        IconButton(
          onClick = onShuffle,
          modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(spec.surfaceAlt)
        ) {
          Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle playlist", tint = spec.ink)
        }
        if (isCustom && onTogglePin != null) {
          IconButton(
            onClick = onTogglePin,
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(spec.surfaceAlt)
          ) {
            Icon(
              imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
              contentDescription = "Pin playlist",
              tint = if (isPinned) spec.primary else spec.ink
            )
          }
        }
      }
    }

    if (songs.isEmpty()) {
      item {
        EmptyLibraryCard(
          icon = Icons.Outlined.FavoriteBorder,
          title = "No songs in $title",
          message = "Songs you add or play will appear here automatically."
        )
      }
    } else {
      items(songs, key = { it.id }) { song ->
        val isCurrent = state.playback.currentSong?.id == song.id
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(if (isCurrent) spec.secondary.copy(0.45f) else spec.background)
            .clickable { onPlaySong(song, songs) }
            .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          AlbumArtwork(song.albumArtUri, modifier = Modifier.size(48.dp), shape = RoundedCornerShape(12.dp))
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(song.title, style = MaterialTheme.typography.titleSmall, color = if (isCurrent) spec.primary else spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${song.artist} • ${formatDuration(song.durationMs)}", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          if (isCurrent) AnimatedEqBars(isPlaying = state.playback.isPlaying, color = spec.primary, modifier = Modifier.padding(end = 6.dp))
          if (isCustom && onRemoveSong != null) {
            IconButton(onClick = { onRemoveSong(song.id) }) {
              Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove from playlist", tint = spec.mutedInk, modifier = Modifier.size(18.dp))
            }
          }
          IconButton(onClick = { onSongOverflow(song) }) {
            Icon(Icons.Outlined.MoreVert, contentDescription = stringResource(R.string.cd_more_options), tint = spec.mutedInk)
          }
        }
      }
    }

    item { Spacer(Modifier.height(148.dp)) }
  }
}
