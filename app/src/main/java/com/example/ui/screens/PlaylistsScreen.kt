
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

private val PlaylistGlassBackground = Color(0xFFF1F8F8)
private val PlaylistGlassSurface = Color(0xDFFFFFFF)
private val PlaylistGlassHighlight = Color(0xF2FFFFFF)
private val PlaylistGlassBorder = Color(0xBFFFFFFF)
private val PlaylistGlassInk = Color(0xFF17282D)
private val PlaylistGlassMuted = Color(0xFF60757A)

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
    val accent = spec.primary
    var showSortMenu by remember { mutableStateOf(false) }
    val playlists = remember(state.customPlaylists, state.settings.playlistSort) {
        state.sortedCustomPlaylists()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PlaylistGlassBackground)
            .statusBarsPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
        ) {
            item {
                Text(
                    "Playlists",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PlaylistGlassInk
                )
                Spacer(Modifier.height(12.dp))
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmartPlaylistTile(
                            title = "Favorites",
                            count = state.songsForSmartPlaylist(SmartPlaylistType.FAVORITES).size,
                            icon = Icons.Rounded.Favorite,
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onOpenSmartPlaylist(SmartPlaylistType.FAVORITES)
                            }
                        )
                        SmartPlaylistTile(
                            title = "History",
                            count = state.songsForSmartPlaylist(SmartPlaylistType.HISTORY).size,
                            icon = Icons.Outlined.History,
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onOpenSmartPlaylist(SmartPlaylistType.HISTORY)
                            }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmartPlaylistTile(
                            title = "Recently Played",
                            count = state.songsForSmartPlaylist(
                                SmartPlaylistType.RECENTLY_PLAYED
                            ).size,
                            icon = Icons.Outlined.History,
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onOpenSmartPlaylist(SmartPlaylistType.RECENTLY_PLAYED)
                            }
                        )
                        SmartPlaylistTile(
                            title = "Last Added",
                            count = state.songsForSmartPlaylist(
                                SmartPlaylistType.LAST_ADDED
                            ).size,
                            icon = Icons.Rounded.NewReleases,
                            accent = accent,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onOpenSmartPlaylist(SmartPlaylistType.LAST_ADDED)
                            }
                        )
                    }

                    SmartPlaylistTile(
                        title = "Most Played",
                        count = state.songsForSmartPlaylist(
                            SmartPlaylistType.MOST_PLAYED
                        ).size,
                        icon = Icons.AutoMirrored.Rounded.TrendingUp,
                        accent = accent,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onOpenSmartPlaylist(SmartPlaylistType.MOST_PLAYED)
                        }
                    )
                }

                Spacer(Modifier.height(18.dp))
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            PlaylistGlassHighlight,
                                            PlaylistGlassSurface
                                        )
                                    )
                                )
                                .border(1.dp, PlaylistGlassBorder, CircleShape)
                                .clickable { showSortMenu = true }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag("playlists_sort_pill"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                state.settings.playlistSort.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = PlaylistGlassInk
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            PlaylistSortOption.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.label) },
                                    onClick = {
                                        onChangeSort(opt)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        PlaylistGlassHighlight,
                                        PlaylistGlassSurface
                                    )
                                )
                            )
                            .border(1.dp, PlaylistGlassBorder, CircleShape)
                            .padding(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onToggleGridMode(false) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (!state.settings.playlistGridMode) {
                                        accent.copy(alpha = 0.16f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                        ) {
                            Icon(
                                Icons.Rounded.ViewAgenda,
                                contentDescription = "List view",
                                tint = PlaylistGlassInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { onToggleGridMode(true) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (state.settings.playlistGridMode) {
                                        accent.copy(alpha = 0.16f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                        ) {
                            Icon(
                                Icons.Rounded.GridView,
                                contentDescription = "Grid view",
                                tint = PlaylistGlassInk,
                                modifier = Modifier.size(18.dp)
                            )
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { pl ->
                            CustomPlaylistGridCard(
                                playlist = pl,
                                songs = state.songsForCustomPlaylist(pl.id),
                                onOpen = { onOpenCustomPlaylist(pl.id) },
                                onPlay = {
                                    onPlayPlaylist(state.songsForCustomPlaylist(pl.id))
                                },
                                onDelete = { onDeletePlaylist(pl.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (row.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(playlists, key = { it.id }) { pl ->
                    val plSongs = state.songsForCustomPlaylist(pl.id)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        PlaylistGlassHighlight,
                                        PlaylistGlassSurface
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                PlaylistGlassBorder,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { onOpenCustomPlaylist(pl.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArtwork(
                            plSongs.firstOrNull()?.albumArtUri,
                            modifier = Modifier.size(52.dp),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                pl.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = PlaylistGlassInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${plSongs.size} songs",
                                style = MaterialTheme.typography.bodySmall,
                                color = PlaylistGlassMuted
                            )
                        }

                        IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete playlist",
                                tint = PlaylistGlassMuted
                            )
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(170.dp))
            }
        }

        FloatingActionButton(
            onClick = onCreatePlaylistClick,
            containerColor = accent,
            contentColor = spec.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 156.dp)
                .testTag("create_playlist_fab")
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = stringResource(R.string.cd_add_playlist)
            )
        }
    }
}

@Composable
private fun SmartPlaylistTile(
    title: String,
    count: Int,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(96.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        PlaylistGlassHighlight,
                        PlaylistGlassSurface,
                        Color(0xD9EDF5F5)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White,
                        PlaylistGlassBorder,
                        Color(0xFFDCE9E9)
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            )
            .clickable { onClick() }
            .padding(14.dp)
            .testTag("smart_playlist_${title.lowercase().replace(' ', '_')}")
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent.copy(alpha = 0.10f),
            modifier = Modifier
                .size(68.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 10.dp, y = 12.dp)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }

            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = PlaylistGlassInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "$count songs",
                    style = MaterialTheme.typography.labelSmall,
                    color = PlaylistGlassMuted
                )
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

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(PlaylistGlassSurface)
            .border(
                1.dp,
                PlaylistGlassBorder,
                RoundedCornerShape(20.dp)
            )
            .clickable { onOpen() }
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
        ) {
            AlbumArtwork(
                model = songs.firstOrNull()?.albumArtUri,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.62f))
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.cd_play),
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }

            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                IconButton(onClick = { showMenu = true }) {
                    Icon(
                        Icons.Outlined.MoreVert,
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = Color.White
                    )
                }

                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Delete playlist") },
                        onClick = {
                            showMenu = false
                            onDelete()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            playlist.name,
            style = MaterialTheme.typography.titleSmall,
            color = PlaylistGlassInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            "${songs.size} songs",
            style = MaterialTheme.typography.bodySmall,
            color = PlaylistGlassMuted
        )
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
    val accent = spec.primary
    val collageArts = remember(songs) {
        songs.map { it.albumArtUri }.distinct().take(4)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PlaylistGlassBackground)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(
                        RoundedCornerShape(
                            bottomStart = 24.dp,
                            bottomEnd = 24.dp
                        )
                    )
                    .background(PlaylistGlassSurface)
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
                                    val art = collageArts[
                                        (col * 2 + row) % collageArts.size
                                    ]

                                    AlbumArtwork(
                                        model = art,
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.22f),
                                    Color.Transparent,
                                    PlaylistGlassBackground.copy(alpha = 0.94f),
                                    PlaylistGlassBackground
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
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.76f))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.85f),
                            CircleShape
                        )
                        .testTag("playlist_detail_back")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PlaylistGlassInk
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        title,
                        style = MaterialTheme.typography.displaySmall,
                        color = PlaylistGlassInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${songs.size} songs • ${
                            formatDuration(songs.sumOf { it.durationMs })
                        }",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PlaylistGlassMuted
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = spec.onPrimary
                    ),
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("playlist_play_all_button")
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Play all", fontWeight = FontWeight.Bold)
                }

                IconButton(
                    onClick = onShuffle,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(PlaylistGlassSurface)
                        .border(
                            1.dp,
                            PlaylistGlassBorder,
                            RoundedCornerShape(18.dp)
                        )
                ) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Shuffle playlist",
                        tint = PlaylistGlassInk
                    )
                }

                if (isCustom && onTogglePin != null) {
                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(PlaylistGlassSurface)
                            .border(
                                1.dp,
                                PlaylistGlassBorder,
                                RoundedCornerShape(18.dp)
                            )
                    ) {
                        Icon(
                            imageVector = if (isPinned) {
                                Icons.Rounded.PushPin
                            } else {
                                Icons.Outlined.PushPin
                            },
                            contentDescription = "Pin playlist",
                            tint = if (isPinned) accent else PlaylistGlassInk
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
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isCurrent) {
                                accent.copy(alpha = 0.10f)
                            } else {
                                PlaylistGlassSurface
                            }
                        )
                        .border(
                            1.dp,
                            if (isCurrent) {
                                accent.copy(alpha = 0.24f)
                            } else {
                                PlaylistGlassBorder
                            },
                            RoundedCornerShape(18.dp)
                        )
                        .clickable {
                            onPlaySong(song, songs)
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AlbumArtwork(
                        song.albumArtUri,
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            song.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isCurrent) accent else PlaylistGlassInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            "${song.artist} • ${formatDuration(song.durationMs)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = PlaylistGlassMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isCurrent) {
                        AnimatedEqBars(
                            isPlaying = state.playback.isPlaying,
                            color = accent,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }

                    if (isCustom && onRemoveSong != null) {
                        IconButton(
                            onClick = { onRemoveSong(song.id) }
                        ) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = "Remove from playlist",
                                tint = PlaylistGlassMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { onSongOverflow(song) }
                    ) {
                        Icon(
                            Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.cd_more_options),
                            tint = PlaylistGlassMuted
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(148.dp))
        }
    }
}
