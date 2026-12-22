package com.bee.music.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bee.music.data.FolderGroup
import com.bee.music.data.Song
import com.bee.music.ui.components.liquidGlass
import com.bee.music.ui.theme.BeeThemeType
import com.bee.music.ui.theme.LocalBeeTheme

@Composable
fun HomeScreen(
    songs: List<Song>,
    folders: List<FolderGroup>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onShuffleAll: () -> Unit,
    onOpenMostPlayed: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenFolder: (FolderGroup) -> Unit,
    onPlaySong: (Song) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEqualizer: () -> Unit
) {
    val theme = LocalBeeTheme.current
    var selectedChip by remember { mutableStateOf("All") }
    val chips = listOf("All", "Folders", "Albums", "Artists")

    val cardShape: Shape = when (theme) {
        BeeThemeType.NEON_LIME -> RoundedCornerShape(6.dp)
        BeeThemeType.MINIMAL_WHITE -> RoundedCornerShape(12.dp)
        BeeThemeType.WARM_TERRACOTTA -> RoundedCornerShape(24.dp)
        BeeThemeType.TEAL_YELLOW -> RoundedCornerShape(16.dp)
        BeeThemeType.NAVY_CORAL -> RoundedCornerShape(22.dp)
        BeeThemeType.DYNAMIC -> RoundedCornerShape(18.dp)
    }

    val badgeShape: Shape = when (theme) {
        BeeThemeType.NEON_LIME -> RoundedCornerShape(4.dp)
        BeeThemeType.NAVY_CORAL, BeeThemeType.MINIMAL_WHITE -> CircleShape
        BeeThemeType.WARM_TERRACOTTA -> RoundedCornerShape(14.dp)
        else -> RoundedCornerShape(10.dp)
    }

    val chipShape: Shape = when (theme) {
        BeeThemeType.NEON_LIME -> RoundedCornerShape(4.dp)
        BeeThemeType.MINIMAL_WHITE -> RoundedCornerShape(8.dp)
        else -> RoundedCornerShape(20.dp)
    }

    val isSearching = searchQuery.isNotBlank()
    val filteredSongs = remember(songs, searchQuery) {
        if (!isSearching) emptyList()
        else songs.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true) ||
                it.album.contains(searchQuery, ignoreCase = true) ||
                it.folderName.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredFolders = remember(folders, searchQuery) {
        if (!isSearching) emptyList()
        else folders.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val visibleFolders = remember(folders, selectedChip) {
        when (selectedChip) {
            "Folders" -> folders
            "Albums", "Artists" -> emptyList()
            else -> folders.take(4)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Round/Pill Search Bar + Equalizer + Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    placeholder = {
                        Text(
                            text = "Search music...",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (isSearching) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier.liquidGlass(
                        shape = CircleShape,
                        baseColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    IconButton(onClick = onOpenEqualizer) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = "Dolby Atmos",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier.liquidGlass(
                        shape = CircleShape,
                        baseColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (isSearching) {
            item {
                Text(
                    text = "Search Results (${filteredSongs.size + filteredFolders.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (filteredSongs.isEmpty() && filteredFolders.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().liquidGlass(shape = cardShape)) {
                        Text(
                            text = "No results found for \"$searchQuery\"",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredFolders, key = { "folder_${it.path}" }) { folder ->
                    ThemeFolderRow(
                        folder = folder,
                        theme = theme,
                        cardShape = cardShape,
                        onClick = { onOpenFolder(folder) }
                    )
                }
                items(filteredSongs, key = { "song_${it.id}" }) { song ->
                    SongListItemCard(
                        song = song,
                        shape = cardShape,
                        artShape = badgeShape,
                        onClick = { onPlaySong(song) }
                    )
                }
            }
        } else {
            // Category Chips (Theme-distinct shapes)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(chips) { chip ->
                        val selected = selectedChip == chip
                        FilterChip(
                            selected = selected,
                            onClick = { selectedChip = chip },
                            label = {
                                Text(
                                    text = chip,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = chipShape,
                            border = if (theme == BeeThemeType.NEON_LIME && selected) {
                                FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = true,
                                    borderColor = MaterialTheme.colorScheme.primary,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary,
                                    borderWidth = 1.5.dp,
                                    selectedBorderWidth = 1.5.dp
                                )
                            } else {
                                FilterChipDefaults.filterChipBorder(enabled = true, selected = selected)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            // Action Row: Shuffle All, Most Played, History
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        Surface(
                            shape = if (theme == BeeThemeType.NEON_LIME) RoundedCornerShape(6.dp) else RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .then(
                                    if (theme == BeeThemeType.NEON_LIME) {
                                        Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(6.dp))
                                    } else Modifier
                                )
                                .clickable { onShuffleAll() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Shuffle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Shuffle All",
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    shape = if (theme == BeeThemeType.NEON_LIME) RoundedCornerShape(6.dp) else RoundedCornerShape(24.dp),
                                    baseColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { onOpenMostPlayed() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Most Played", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier
                                .liquidGlass(
                                    shape = if (theme == BeeThemeType.NEON_LIME) RoundedCornerShape(6.dp) else RoundedCornerShape(24.dp),
                                    baseColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { onOpenHistory() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("History", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Quick Picks (Layout adapts per theme)
            if (selectedChip == "All" || selectedChip == "Albums" || selectedChip == "Artists") {
                item {
                    val sectionTitle = when (selectedChip) {
                        "Albums" -> "Albums"
                        "Artists" -> "Artists"
                        else -> "Quick Picks"
                    }
                    Text(
                        text = sectionTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (songs.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().liquidGlass(shape = cardShape)) {
                            Text(
                                text = "No songs found yet. Grant audio permission or tap Settings > Scan media.",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (theme == BeeThemeType.MINIMAL_WHITE) {
                        // Editorial clean vertical stack with hairline dividers
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cardShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
                        ) {
                            songs.take(4).forEachIndexed { idx, song ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onPlaySong(song) }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (song.albumArtUri != null) {
                                            AsyncImage(model = song.albumArtUri, contentDescription = song.title, modifier = Modifier.size(42.dp))
                                        } else {
                                            Icon(Icons.Rounded.MusicNote, contentDescription = null)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(song.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                                        Text(song.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (idx < 3) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            songs.take(4).chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { song ->
                                        val tileMod = when (theme) {
                                            BeeThemeType.NEON_LIME -> Modifier
                                                .weight(1f)
                                                .liquidGlass(shape = cardShape, baseColor = MaterialTheme.colorScheme.primaryContainer, alpha = 0.45f)
                                                .border(1.5.dp, MaterialTheme.colorScheme.primary, cardShape)
                                            BeeThemeType.TEAL_YELLOW -> Modifier
                                                .weight(1f)
                                                .liquidGlass(shape = cardShape, baseColor = MaterialTheme.colorScheme.secondaryContainer, alpha = 0.42f)
                                            BeeThemeType.WARM_TERRACOTTA -> Modifier
                                                .weight(1f)
                                                .liquidGlass(shape = cardShape, baseColor = MaterialTheme.colorScheme.surfaceContainer)
                                            else -> Modifier
                                                .weight(1f)
                                                .liquidGlass(shape = cardShape)
                                        }
                                        Box(
                                            modifier = tileMod.clickable { onPlaySong(song) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(badgeShape)
                                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (song.albumArtUri != null) {
                                                        AsyncImage(model = song.albumArtUri, contentDescription = song.title, modifier = Modifier.size(44.dp))
                                                    } else {
                                                        Icon(Icons.Rounded.MusicNote, contentDescription = null)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = song.title,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Folders Section
            if (visibleFolders.isNotEmpty()) {
                item {
                    Text(
                        text = "Folders",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(visibleFolders, key = { it.path }) { folder ->
                    ThemeFolderRow(
                        folder = folder,
                        theme = theme,
                        cardShape = cardShape,
                        onClick = { onOpenFolder(folder) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeFolderRow(
    folder: FolderGroup,
    theme: BeeThemeType,
    cardShape: Shape,
    onClick: () -> Unit
) {
    val rowMod = when (theme) {
        BeeThemeType.NEON_LIME -> Modifier
            .fillMaxWidth()
            .liquidGlass(shape = cardShape)
            .border(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), cardShape)
            .clickable { onClick() }
        BeeThemeType.MINIMAL_WHITE -> Modifier
            .fillMaxWidth()
            .liquidGlass(shape = cardShape)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, cardShape)
            .clickable { onClick() }
        else -> Modifier
            .fillMaxWidth()
            .liquidGlass(shape = cardShape)
            .clickable { onClick() }
    }

    Box(modifier = rowMod) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = if (theme == BeeThemeType.NAVY_CORAL) CircleShape else RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = folder.name,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                )
                Text(
                    text = "${folder.songCount} songs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null)
        }
    }
}
