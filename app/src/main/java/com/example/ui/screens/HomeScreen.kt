package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.model.FolderItem
import com.example.data.model.SmartPlaylistType
import com.example.data.model.Song
import com.example.data.model.SongSortOption
import com.example.data.model.formatDuration
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.BeeBrandMark
import com.example.ui.components.EmptyLibraryCard
import com.example.ui.components.SlimSearchBar
import com.example.ui.theme.BadgeEyebrowStyle
import com.example.ui.theme.BeeThemeSpec
import com.example.ui.theme.GlassAmbientBackdrop
import com.example.ui.theme.LocalAlbumTint
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.beeGlassAccentPill
import com.example.ui.theme.beeSurface
import com.example.ui.viewmodel.BeeUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HomeChip(val label: String) {
    ALL("All"),
    FOLDERS("Folders"),
    ALBUMS("Albums"),
    ARTISTS("Artists")
}

@Composable
fun HomeScreen(
    state: BeeUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFolder: (FolderItem) -> Unit,
    onOpenSmartPlaylist: (SmartPlaylistType) -> Unit,
    onOpenCustomPlaylist: (Long) -> Unit,
    onPlaySong: (Song, List<Song>) -> Unit,
    onShuffleAll: () -> Unit,
    onSongOverflow: (Song) -> Unit,
    onChangeSort: (SongSortOption) -> Unit,
    onSeeAllSongs: () -> Unit,
    onSeeAllPlaylists: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalBeeThemeSpec.current
    val liquidGlass = LocalLiquidGlass.current
    val albumTint = LocalAlbumTint.current

    var activeChip by remember { mutableStateOf(HomeChip.ALL) }
    var showSearchForMinimal by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filteredSongs = remember(state.songs, searchQuery, state.settings.songSort) {
        if (searchQuery.isBlank()) {
            state.sortedSongs(state.songs)
        } else {
            val q = searchQuery.trim().lowercase()
            state.songs.filter {
                it.title.lowercase().contains(q) ||
                    it.artist.lowercase().contains(q) ||
                    it.album.lowercase().contains(q) ||
                    it.folderName.lowercase().contains(q)
            }
        }
    }

    val filteredFolders = remember(state.folders, searchQuery) {
        if (searchQuery.isBlank()) state.folders
        else {
            val q = searchQuery.trim().lowercase()
            state.folders.filter { it.name.lowercase().contains(q) }
        }
    }

    val dateLabel = remember {
        SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(spec.background)
    ) {
        GlassAmbientBackdrop(
            spec = spec,
            liquidGlass = liquidGlass,
            albumTint = albumTint,
            modifier = Modifier.fillMaxSize()
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(bottom = 160.dp)
        ) {

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    when (spec.id) {

                        AppThemeId.DYNAMIC -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SlimSearchBar(
                                    query = searchQuery,
                                    onQueryChange = onSearchQueryChange,
                                    placeholder = "Search music, folders...",
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(Modifier.width(10.dp))

                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .beeSurface(
                                            spec = spec,
                                            liquidGlass = liquidGlass,
                                            shape = CircleShape,
                                            solidColor = spec.surface,
                                            darkAlpha = 0.18f
                                        )
                                        .testTag("home_settings_button")
                                ) {
                                    Icon(
                                        Icons.Outlined.Settings,
                                        contentDescription = stringResource(R.string.cd_settings),
                                        tint = spec.ink
                                    )
                                }
                            }
                        }

                        AppThemeId.MINIMAL_WHITE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        dateLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = spec.mutedInk
                                    )

                                    Text(
                                        "Good morning",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = spec.ink
                                    )

                                    Text(
                                        "Bee Music • Your Library",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = spec.mutedInk
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconButton(
                                        onClick = {
                                            showSearchForMinimal = !showSearchForMinimal
                                        },
                                        modifier = Modifier
                                            .beeSurface(
                                                spec = spec,
                                                liquidGlass = liquidGlass,
                                                shape = CircleShape,
                                                solidColor = spec.surfaceAlt
                                            )
                                            .testTag("home_search_toggle")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Search,
                                            contentDescription = stringResource(R.string.cd_search),
                                            tint = spec.ink
                                        )
                                    }

                                    IconButton(
                                        onClick = onOpenSettings,
                                        modifier = Modifier
                                            .beeSurface(
                                                spec = spec,
                                                liquidGlass = liquidGlass,
                                                shape = CircleShape,
                                                solidColor = spec.surfaceAlt
                                            )
                                            .testTag("home_settings_button")
                                    ) {
                                        Icon(
                                            Icons.Outlined.Settings,
                                            contentDescription = stringResource(R.string.cd_settings),
                                            tint = spec.ink
                                        )
                                    }
                                }
                            }

                            if (showSearchForMinimal || searchQuery.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))

                                SlimSearchBar(
                                    query = searchQuery,
                                    onQueryChange = onSearchQueryChange,
                                    placeholder = "Search songs, folders...",
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BeeBrandMark(size = 36.dp)
                                    Spacer(Modifier.width(10.dp))

                                    Column {
                                        Text(
                                            text = if (spec.id == AppThemeId.NAVY_CORAL) {
                                                "Bee Music."
                                            } else {
                                                "Bee"
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            color = spec.ink
                                        )

                                        if (spec.id != AppThemeId.NAVY_CORAL) {
                                            Text(
                                                text = "MUSIC",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = spec.primary
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .beeSurface(
                                            spec = spec,
                                            liquidGlass = liquidGlass,
                                            shape = CircleShape,
                                            solidColor = spec.surface
                                        )
                                        .testTag("home_settings_button")
                                ) {
                                    Icon(
                                        Icons.Outlined.Settings,
                                        contentDescription = stringResource(R.string.cd_settings),
                                        tint = spec.ink
                                    )
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (spec.id == AppThemeId.NAVY_CORAL) {
                                            dateLabel.uppercase(Locale.getDefault())
                                        } else {
                                            "Good evening,"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (spec.id == AppThemeId.NAVY_CORAL) {
                                            spec.accent
                                        } else {
                                            spec.mutedInk
                                        }
                                    )

                                    val greetingText = when (spec.id) {
                                        AppThemeId.NEON_LIME -> "What do you want to hear?"
                                        AppThemeId.WARM_TERRACOTTA -> "Feel the music, every day."
                                        AppThemeId.TEAL_YELLOW -> "What will you listen to today?"
                                        else -> "Let's listen."
                                    }

                                    Text(
                                        text = greetingText,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = spec.ink
                                    )

                                    if (spec.id == AppThemeId.TEAL_YELLOW) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 3.dp)
                                                .width(72.dp)
                                                .height(3.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(spec.accent)
                                        )
                                    }
                                }

                                if (spec.id == AppThemeId.WARM_TERRACOTTA) {
                                    Row(
                                        modifier = Modifier
                                            .beeGlassAccentPill(
                                                accentColor = spec.primary,
                                                liquidGlass = liquidGlass,
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                            .clickable {
                                                onOpenSmartPlaylist(SmartPlaylistType.FAVORITES)
                                            }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )

                                        Spacer(Modifier.width(6.dp))

                                        Column {
                                            Text(
                                                text = "${state.favoritesCount}",
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White
                                            )

                                            Text(
                                                "Liked",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(0.85f)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SlimSearchBar(
                                    query = searchQuery,
                                    onQueryChange = onSearchQueryChange,
                                    placeholder = "Search songs, folders...",
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )

                                Spacer(Modifier.width(8.dp))

                                val filterBtnBg = when (spec.id) {
                                    AppThemeId.NEON_LIME -> spec.primary
                                    AppThemeId.WARM_TERRACOTTA -> spec.primary
                                    AppThemeId.TEAL_YELLOW -> spec.accent
                                    AppThemeId.NAVY_CORAL -> spec.primary
                                    else -> spec.surfaceAlt
                                }

                                val filterBtnTint = when (spec.id) {
                                    AppThemeId.NEON_LIME -> spec.ink
                                    AppThemeId.TEAL_YELLOW -> spec.ink
                                    else -> Color.White
                                }

                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .beeGlassAccentPill(
                                            accentColor = filterBtnBg,
                                            liquidGlass = liquidGlass,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .testTag("home_filter_button")
                                ) {
                                    Icon(
                                        Icons.Outlined.Tune,
                                        contentDescription = "Theme & settings",
                                        tint = filterBtnTint
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(HomeChip.entries) { chip ->
                        val selected = chip == activeChip

                        val chipModifier = if (selected) {
                            val activeBg = if (spec.id == AppThemeId.DYNAMIC) {
                                if (liquidGlass) Color(0xFF1F8E65) else spec.secondary
                            } else {
                                spec.primary
                            }

                            Modifier.beeGlassAccentPill(
                                accentColor = activeBg,
                                liquidGlass = liquidGlass,
                                shape = CircleShape
                            )
                        } else {
                            Modifier.beeSurface(
                                spec = spec,
                                liquidGlass = liquidGlass,
                                shape = CircleShape,
                                solidColor = spec.surface,
                                darkAlpha = 0.16f
                            )
                        }

                        val textColor = when {
                            !selected -> {
                                if (spec.id == AppThemeId.DYNAMIC && !spec.isLight) {
                                    Color.White.copy(alpha = 0.88f)
                                } else {
                                    spec.mutedInk
                                }
                            }

                            spec.id == AppThemeId.DYNAMIC -> {
                                if (liquidGlass) Color.White else spec.ink
                            }

                            else -> spec.onPrimary
                        }

                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .then(chipModifier)
                                .clickable { activeChip = chip }
                                .padding(horizontal = 16.dp)
                                .testTag("home_chip_${chip.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (selected && spec.id != AppThemeId.DYNAMIC) {
                                    "• ${chip.label}"
                                } else {
                                    chip.label
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = textColor
                            )
                        }
                    }
                }
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        val shuffleBg = when (spec.id) {
                            AppThemeId.DYNAMIC -> {
                                if (liquidGlass) Color(0xFF1E875F) else spec.secondary
                            }

                            AppThemeId.TEAL_YELLOW -> spec.accent
                            AppThemeId.NAVY_CORAL -> spec.accent
                            else -> spec.primary
                        }

                        val shuffleFg = when (spec.id) {
                            AppThemeId.DYNAMIC -> {
                                if (liquidGlass) Color.White else spec.ink
                            }

                            AppThemeId.NEON_LIME -> spec.ink
                            AppThemeId.TEAL_YELLOW -> spec.ink
                            else -> Color.White
                        }

                        Row(
                            modifier = Modifier
                                .height(42.dp)
                                .beeGlassAccentPill(
                                    accentColor = shuffleBg,
                                    liquidGlass = liquidGlass,
                                    shape = CircleShape
                                )
                                .clickable { onShuffleAll() }
                                .padding(horizontal = 16.dp)
                                .testTag("home_shuffle_all_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = null,
                                tint = shuffleFg,
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                "Shuffle All",
                                style = MaterialTheme.typography.labelLarge,
                                color = shuffleFg
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .height(42.dp)
                                .beeSurface(
                                    spec = spec,
                                    liquidGlass = liquidGlass,
                                    shape = CircleShape,
                                    solidColor = spec.surface,
                                    darkAlpha = 0.16f
                                )
                                .clickable {
                                    onOpenSmartPlaylist(SmartPlaylistType.MOST_PLAYED)
                                }
                                .padding(horizontal = 16.dp)
                                .testTag("home_most_played_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = spec.ink,
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                "Most Played",
                                style = MaterialTheme.typography.labelLarge,
                                color = spec.ink
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .height(42.dp)
                                .beeSurface(
                                    spec = spec,
                                    liquidGlass = liquidGlass,
                                    shape = CircleShape,
                                    solidColor = spec.surface,
                                    darkAlpha = 0.16f
                                )
                                .clickable {
                                    onOpenSmartPlaylist(SmartPlaylistType.HISTORY)
                                }
                                .padding(horizontal = 16.dp)
                                .testTag("home_history_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = null,
                                tint = spec.ink,
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(Modifier.width(6.dp))

                            Text(
                                "History",
                                style = MaterialTheme.typography.labelLarge,
                                color = spec.ink
                            )
                        }
                    }
                }
            }

            if (!state.hasAudioPermission) {
                item {
                    EmptyLibraryCard(
                        icon = Icons.Outlined.LibraryMusic,
                        title = "Allow audio access",
                        message = "Grant permission so Bee Music can scan songs, albums, and folders stored on your device.",
                        actionLabel = "Grant access",
                        onAction = onRequestPermission
                    )
                }
            } else if (state.songs.isEmpty()) {
                item {
                    EmptyLibraryCard(
                        icon = Icons.Outlined.LibraryMusic,
                        title = "No songs found yet",
                        message = "Add audio files to your Music or Download folders and rescan your device storage."
                    )
                }
            } else if (searchQuery.isNotBlank()) {
                item {
                    SectionTitle("Matching Songs (${filteredSongs.size})", spec)
                }

                items(filteredSongs.take(20), key = { "sr_${it.id}" }) { song ->
                    HomeSongRow(
                        song = song,
                        state = state,
                        spec = spec,
                        liquidGlass = liquidGlass,
                        onPlay = { onPlaySong(song, filteredSongs) },
                        onOverflow = { onSongOverflow(song) }
                    )
                }

                if (filteredFolders.isNotEmpty()) {
                    item {
                        SectionTitle("Matching Folders (${filteredFolders.size})", spec)
                    }

                    items(filteredFolders, key = { "sf_${it.path}" }) { folder ->
                        HomeFolderCard(
                            folder,
                            spec,
                            liquidGlass,
                            onClick = { onOpenFolder(folder) }
                        )
                    }
                }
            } else {
                when (activeChip) {

                    HomeChip.FOLDERS -> {
                        item { SectionTitle("Folders", spec) }

                        items(state.folders, key = { "hf_${it.path}" }) { folder ->
                            HomeFolderCard(
                                folder,
                                spec,
                                liquidGlass,
                                onClick = { onOpenFolder(folder) }
                            )
                        }
                    }

                    HomeChip.ALBUMS -> {
                        item { SectionTitle("Albums", spec) }

                        items(state.albums, key = { "ha_${it.id}" }) { album ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .beeSurface(
                                        spec = spec,
                                        liquidGlass = liquidGlass,
                                        shape = RoundedCornerShape(16.dp),
                                        solidColor = spec.surface,
                                        lightAlpha = 0.70f,
                                        darkAlpha = 0.14f
                                    )
                                    .clickable {
                                        val albumSongs = state.songs.filter {
                                            it.albumId == album.id
                                        }

                                        if (albumSongs.isNotEmpty()) {
                                            onPlaySong(albumSongs.first(), albumSongs)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtwork(
                                    album.coverArtUri,
                                    modifier = Modifier.size(54.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        album.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = spec.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        "${album.artist} • ${album.songCount} songs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = spec.mutedInk
                                    )
                                }

                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play),
                                    tint = spec.primary
                                )
                            }
                        }
                    }

                    HomeChip.ARTISTS -> {
                        item { SectionTitle("Artists", spec) }

                        items(state.artists, key = { "hr_${it.name}" }) { artist ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp)
                                    .beeSurface(
                                        spec = spec,
                                        liquidGlass = liquidGlass,
                                        shape = RoundedCornerShape(16.dp),
                                        solidColor = spec.surface,
                                        lightAlpha = 0.70f,
                                        darkAlpha = 0.14f
                                    )
                                    .clickable {
                                        val artistSongs = state.songs.filter {
                                            it.artist == artist.name
                                        }

                                        if (artistSongs.isNotEmpty()) {
                                            onPlaySong(artistSongs.first(), artistSongs)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AlbumArtwork(
                                    artist.coverArtUri,
                                    modifier = Modifier.size(50.dp),
                                    shape = CircleShape
                                )

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        artist.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = spec.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        "${artist.songCount} songs • ${artist.albumCount} albums",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = spec.mutedInk
                                    )
                                }

                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play),
                                    tint = spec.primary
                                )
                            }
                        }
                    }

                    HomeChip.ALL -> {

                        if (
                            spec.id in listOf(
                                AppThemeId.NEON_LIME,
                                AppThemeId.WARM_TERRACOTTA,
                                AppThemeId.TEAL_YELLOW,
                                AppThemeId.NAVY_CORAL
                            )
                        ) {
                            item {
                                FeaturedBannerCard(
                                    spec = spec,
                                    liquidGlass = liquidGlass,
                                    songs = state.songs,
                                    totalDurationMs = state.songs.sumOf {
                                        it.durationMs
                                    },
                                    onPlay = onShuffleAll
                                )
                            }
                        }

                        if (spec.id == AppThemeId.DYNAMIC) {
                            item { SectionTitle("Quick Picks", spec) }

                            val picks = state.songs.take(4)

                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    picks.chunked(2).forEach { row ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            row.forEach { song ->
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .beeSurface(
                                                            spec = spec,
                                                            liquidGlass = liquidGlass,
                                                            shape = RoundedCornerShape(14.dp),
                                                            solidColor = spec.surface,
                                                            darkAlpha = 0.16f
                                                        )
                                                        .clickable {
                                                            onPlaySong(song, state.songs)
                                                        }
                                                        .padding(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    AlbumArtwork(
                                                        song.albumArtUri,
                                                        modifier = Modifier.size(46.dp),
                                                        shape = RoundedCornerShape(10.dp)
                                                    )

                                                    Spacer(Modifier.width(8.dp))

                                                    Text(
                                                        text = song.title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = spec.ink,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }

                                            if (row.size == 1) {
                                                Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            item { SectionTitle("Folders", spec) }

                            items(state.folders.take(4), key = { "df_${it.path}" }) { folder ->
                                HomeFolderCard(
                                    folder,
                                    spec,
                                    liquidGlass,
                                    onClick = { onOpenFolder(folder) }
                                )
                            }

                            item {
                                SectionTitle(
                                    "Recent Albums",
                                    spec,
                                    trailing = {
                                        IconButton(onClick = onSeeAllSongs) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = "See all albums",
                                                tint = spec.mutedInk
                                            )
                                        }
                                    }
                                )
                            }

                            item {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(state.albums.take(10), key = { "da_${it.id}" }) { album ->
                                        Column(
                                            modifier = Modifier
                                                .width(136.dp)
                                                .beeSurface(
                                                    spec = spec,
                                                    liquidGlass = liquidGlass,
                                                    shape = RoundedCornerShape(18.dp),
                                                    solidColor = spec.surface,
                                                    darkAlpha = 0.14f
                                                )
                                                .clickable {
                                                    val list = state.songs.filter {
                                                        it.albumId == album.id
                                                    }

                                                    if (list.isNotEmpty()) {
                                                        onPlaySong(list.first(), list)
                                                    }
                                                }
                                                .padding(6.dp)
                                        ) {
                                            AlbumArtwork(
                                                album.coverArtUri,
                                                modifier = Modifier.size(124.dp),
                                                shape = RoundedCornerShape(14.dp)
                                            )

                                            Spacer(Modifier.height(6.dp))

                                            Text(
                                                album.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = spec.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                album.artist,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = spec.mutedInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        } else {

                            item {
                                SectionTitle(
                                    title = when (spec.id) {
                                        AppThemeId.NEON_LIME -> "Top Songs"
                                        AppThemeId.NAVY_CORAL -> "Popular Songs"
                                        AppThemeId.WARM_TERRACOTTA -> "Songs"
                                        else -> "Recently Played"
                                    },
                                    spec = spec,
                                    trailing = {
                                        if (spec.id == AppThemeId.NAVY_CORAL) {
                                            Box {
                                                Row(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable {
                                                            showSortMenu = true
                                                        }
                                                        .padding(
                                                            horizontal = 8.dp,
                                                            vertical = 6.dp
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        state.settings.songSort.label,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = spec.ink
                                                    )

                                                    Icon(
                                                        Icons.Rounded.KeyboardArrowDown,
                                                        contentDescription = "Sort songs",
                                                        tint = spec.ink,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }

                                                DropdownMenu(
                                                    expanded = showSortMenu,
                                                    onDismissRequest = {
                                                        showSortMenu = false
                                                    }
                                                ) {
                                                    SongSortOption.entries.forEach { opt ->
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
                                        } else {
                                            Text(
                                                text = "See all →",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (
                                                    spec.id == AppThemeId.MINIMAL_WHITE
                                                ) {
                                                    spec.mutedInk
                                                } else {
                                                    spec.primary
                                                },
                                                modifier = Modifier
                                                    .clickable { onSeeAllSongs() }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                )
                            }

                            items(filteredSongs.take(5), key = { "es_${it.id}" }) { song ->
                                HomeSongRow(
                                    song = song,
                                    state = state,
                                    spec = spec,
                                    liquidGlass = liquidGlass,
                                    onPlay = {
                                        onPlaySong(song, filteredSongs)
                                    },
                                    onOverflow = {
                                        onSongOverflow(song)
                                    }
                                )
                            }

                            item {
                                SectionTitle(
                                    title = if (
                                        spec.id == AppThemeId.TEAL_YELLOW
                                    ) {
                                        "Playlists For You"
                                    } else {
                                        "Your Playlists"
                                    },
                                    spec = spec,
                                    trailing = {
                                        Text(
                                            text = "See all →",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (
                                                spec.id == AppThemeId.MINIMAL_WHITE
                                            ) {
                                                spec.mutedInk
                                            } else {
                                                spec.primary
                                            },
                                            modifier = Modifier
                                                .clickable { onSeeAllPlaylists() }
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        )
                                    }
                                )
                            }

                            item {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(SmartPlaylistType.entries.take(3)) { smart ->
                                        val count = state.songsForSmartPlaylist(smart).size

                                        Column(
                                            modifier = Modifier
                                                .width(142.dp)
                                                .beeSurface(
                                                    spec = spec,
                                                    liquidGlass = liquidGlass,
                                                    shape = RoundedCornerShape(18.dp),
                                                    solidColor = spec.surface,
                                                    lightAlpha = 0.74f
                                                )
                                                .clickable {
                                                    onOpenSmartPlaylist(smart)
                                                }
                                                .padding(14.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(
                                                        if (
                                                            smart == SmartPlaylistType.FAVORITES
                                                        ) {
                                                            spec.secondary
                                                        } else {
                                                            spec.primary.copy(0.14f)
                                                        }
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = when (smart) {
                                                        SmartPlaylistType.FAVORITES ->
                                                            Icons.Rounded.Favorite

                                                        SmartPlaylistType.RECENTLY_PLAYED ->
                                                            Icons.Outlined.History

                                                        else -> Icons.Rounded.PlayArrow
                                                    },
                                                    contentDescription = null,
                                                    tint = if (
                                                        spec.id == AppThemeId.NEON_LIME
                                                    ) {
                                                        spec.ink
                                                    } else {
                                                        spec.primary
                                                    }
                                                )
                                            }

                                            Spacer(Modifier.height(10.dp))

                                            Text(
                                                smart.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = spec.ink,
                                                maxLines = 1
                                            )

                                            Text(
                                                "$count songs",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = spec.mutedInk
                                            )
                                        }
                                    }

                                    items(
                                        state.customPlaylists.take(4),
                                        key = { "hp_${it.id}" }
                                    ) { pl ->
                                        Column(
                                            modifier = Modifier
                                                .width(142.dp)
                                                .beeSurface(
                                                    spec = spec,
                                                    liquidGlass = liquidGlass,
                                                    shape = RoundedCornerShape(18.dp),
                                                    solidColor = spec.surface,
                                                    lightAlpha = 0.74f
                                                )
                                                .clickable {
                                                    onOpenCustomPlaylist(pl.id)
                                                }
                                                .padding(14.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(spec.surfaceAlt),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    Icons.Outlined.LibraryMusic,
                                                    contentDescription = null,
                                                    tint = spec.ink
                                                )
                                            }

                                            Spacer(Modifier.height(10.dp))

                                            Text(
                                                pl.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = spec.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Text(
                                                "${pl.songIds.size} songs",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = spec.mutedInk
                                            )
                                        }
                                    }
                                }
                            }

                            if (state.folders.isNotEmpty()) {
                                item { SectionTitle("Folders", spec) }

                                items(state.folders.take(3), key = { "ef_${it.path}" }) { folder ->
                                    HomeFolderCard(
                                        folder,
                                        spec,
                                        liquidGlass,
                                        onClick = { onOpenFolder(folder) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBannerCard(
    spec: BeeThemeSpec,
    liquidGlass: Boolean,
    songs: List<Song>,
    totalDurationMs: Long,
    onPlay: () -> Unit
) {
    val accentColor = when (spec.id) {
        AppThemeId.NEON_LIME -> Color(0xFFB7FF35)
        AppThemeId.TEAL_YELLOW -> Color(0xFFFFD84D)
        AppThemeId.NAVY_CORAL -> spec.accent
        else -> Color.White
    }

    val brush = when (spec.id) {
        AppThemeId.NEON_LIME -> {
            Brush.linearGradient(
                listOf(
                    Color(0xFF080D0A),
                    Color(0xFF111C15),
                    Color(0xFF1B2B20)
                )
            )
        }

        AppThemeId.TEAL_YELLOW -> {
            Brush.linearGradient(
                listOf(
                    Color(0xFF004C50),
                    Color(0xFF006C70),
                    Color(0xFF078B89)
                )
            )
        }

        AppThemeId.WARM_TERRACOTTA -> {
            Brush.horizontalGradient(
                listOf(
                    Color(0xFF9E3F1E),
                    Color(0xFFD06A3D)
                )
            )
        }

        AppThemeId.NAVY_CORAL -> {
            Brush.horizontalGradient(
                listOf(
                    Color(0xFF0E2148),
                    Color(0xFF1E3A6E)
                )
            )
        }

        else -> {
            Brush.horizontalGradient(
                listOf(
                    Color(0xFF14171A),
                    Color(0xFF23282D)
                )
            )
        }
    }

    val bannerBorder = if (liquidGlass) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.78f),
                accentColor.copy(alpha = 0.48f),
                Color.White.copy(alpha = 0.12f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color.Transparent,
                Color.Transparent
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
            .border(
                width = if (liquidGlass) 1.3.dp else 0.dp,
                brush = bannerBorder,
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { onPlay() }
            .padding(18.dp)
            .testTag("home_featured_banner")
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = accentColor.copy(alpha = 0.16f),
                radius = size.height * 0.85f,
                center = Offset(
                    size.width * 0.96f,
                    size.height * 0.12f
                )
            )

            drawCircle(
                color = accentColor.copy(alpha = 0.10f),
                radius = size.height * 0.48f,
                center = Offset(
                    size.width * 0.88f,
                    size.height * 0.85f
                )
            )

            if (spec.id == AppThemeId.NEON_LIME) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.08f),
                    radius = size.height * 1.1f,
                    center = Offset(
                        size.width * 1.04f,
                        size.height * 0.42f
                    )
                )
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        accentColor.copy(
                            alpha = if (
                                spec.id == AppThemeId.WARM_TERRACOTTA
                            ) {
                                0.28f
                            } else {
                                1f
                            }
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "FEATURED • LOCAL MIX",
                    style = BadgeEyebrowStyle,
                    color = when (spec.id) {
                        AppThemeId.NEON_LIME -> Color(0xFF101810)
                        AppThemeId.TEAL_YELLOW -> Color(0xFF173D37)
                        else -> Color.White
                    }
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = when (spec.id) {
                    AppThemeId.NEON_LIME -> "Feel the Beat\nAll Day Long"
                    AppThemeId.WARM_TERRACOTTA -> "Evening Chill Mix"
                    AppThemeId.TEAL_YELLOW -> "Golden Hour Vibes"
                    else -> "Your Top Rotation"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "${songs.size} songs • ${formatDuration(totalDurationMs)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.82f)
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.cd_play),
                        tint = when (spec.id) {
                            AppThemeId.NEON_LIME -> Color(0xFF101810)
                            AppThemeId.TEAL_YELLOW -> Color(0xFF173D37)
                            AppThemeId.WARM_TERRACOTTA -> Color(0xFF1A1412)
                            else -> Color.White
                        }
                    )
                }

                Spacer(Modifier.width(10.dp))

                Text(
                    "Play now",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun HomeSongRow(
    song: Song,
    state: BeeUiState,
    spec: BeeThemeSpec,
    liquidGlass: Boolean,
    onPlay: () -> Unit,
    onOverflow: () -> Unit
) {
    val isCurrent = state.playback.currentSong?.id == song.id

    val useGlassCard = spec.id in listOf(
        AppThemeId.MINIMAL_WHITE,
        AppThemeId.WARM_TERRACOTTA,
        AppThemeId.TEAL_YELLOW,
        AppThemeId.NAVY_CORAL
    ) && liquidGlass

    val rowModifier = when {
        useGlassCard -> Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .beeSurface(
                spec = spec,
                liquidGlass = true,
                shape = RoundedCornerShape(18.dp),
                solidColor = if (isCurrent) spec.secondary else spec.surface,
                lightAlpha = if (isCurrent) 0.82f else 0.70f
            )
            .clickable { onPlay() }
            .padding(horizontal = 12.dp, vertical = 10.dp)

        spec.id == AppThemeId.WARM_TERRACOTTA -> Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isCurrent) spec.secondary else spec.surface)
            .border(1.dp, spec.border, RoundedCornerShape(16.dp))
            .clickable { onPlay() }
            .padding(horizontal = 12.dp, vertical = 10.dp)

        else -> Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtwork(
                song.albumArtUri,
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(
                    if (spec.id == AppThemeId.MINIMAL_WHITE) 10.dp else 14.dp
                )
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                if (spec.id == AppThemeId.MINIMAL_WHITE) {
                    Text(
                        text = song.album.uppercase(Locale.getDefault()),
                        style = BadgeEyebrowStyle,
                        color = spec.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (isCurrent) spec.primary else spec.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (spec.id == AppThemeId.TEAL_YELLOW) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    if (isCurrent) {
                                        spec.primary
                                    } else {
                                        spec.accent.copy(0.35f)
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = formatDuration(song.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isCurrent) Color.White else spec.ink
                            )
                        }

                        Spacer(Modifier.width(6.dp))
                    }

                    Text(
                        text = if (spec.id == AppThemeId.TEAL_YELLOW) {
                            song.artist
                        } else {
                            "${song.artist} • ${formatDuration(song.durationMs)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = spec.mutedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (spec.id == AppThemeId.TEAL_YELLOW && isCurrent) {
                    Spacer(Modifier.height(4.dp))

                    val prog = (
                        state.playback.positionMs.toFloat() /
                            state.playback.durationMs.coerceAtLeast(1L)
                        ).coerceIn(0f, 1f)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                    ) {
                        drawLine(
                            spec.border,
                            Offset(0f, 1.5f),
                            Offset(size.width, 1.5f),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )

                        drawLine(
                            spec.primary,
                            Offset(0f, 1.5f),
                            Offset(size.width * prog, 1.5f),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            val playBg = when {
                isCurrent && spec.id == AppThemeId.NEON_LIME -> spec.primary
                isCurrent -> spec.primary
                else -> spec.surface
            }

            val playFg = when {
                isCurrent && spec.id == AppThemeId.NEON_LIME -> spec.ink
                isCurrent -> Color.White
                else -> spec.ink
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(playBg)
                    .border(
                        1.dp,
                        if (isCurrent) Color.Transparent else spec.border,
                        CircleShape
                    )
                    .clickable { onPlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (
                        isCurrent && state.playback.isPlaying
                    ) {
                        Icons.Rounded.Pause
                    } else {
                        Icons.Rounded.PlayArrow
                    },
                    contentDescription = stringResource(R.string.cd_play),
                    tint = playFg,
                    modifier = Modifier.size(18.dp)
                )
            }

            IconButton(onClick = onOverflow) {
                Icon(
                    imageVector = if (
                        spec.id == AppThemeId.NEON_LIME
                    ) {
                        Icons.Outlined.MoreHoriz
                    } else {
                        Icons.Outlined.MoreVert
                    },
                    contentDescription = stringResource(R.string.cd_more_options),
                    tint = spec.mutedInk,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        if (spec.id == AppThemeId.MINIMAL_WHITE && !liquidGlass) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 78.dp, end = 16.dp)
                    .height(0.7.dp)
                    .background(spec.border)
            )
        }
    }
}

@Composable
private fun HomeFolderCard(
    folder: FolderItem,
    spec: BeeThemeSpec,
    liquidGlass: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .beeSurface(
                spec = spec,
                liquidGlass = liquidGlass,
                shape = RoundedCornerShape(18.dp),
                solidColor = spec.surface,
                lightAlpha = 0.72f,
                darkAlpha = 0.16f
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("home_folder_card_${folder.name}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Outlined.Folder,
            contentDescription = null,
            tint = if (
                spec.id == AppThemeId.DYNAMIC && !spec.isLight
            ) {
                Color.White.copy(0.82f)
            } else {
                spec.mutedInk
            },
            modifier = Modifier.size(24.dp)
        )

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                folder.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold
                ),
                color = spec.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                "${folder.songCount} songs",
                style = MaterialTheme.typography.bodySmall,
                color = spec.mutedInk
            )
        }

        Icon(
            Icons.Rounded.ChevronRight,
            contentDescription = "Open folder",
            tint = spec.mutedInk
        )
    }
}

@Composable
private fun SectionTitle(
    title: String,
    spec: BeeThemeSpec,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 12.dp,
                top = 16.dp,
                bottom = 8.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = spec.ink
        )

        trailing?.invoke()
    }
}
