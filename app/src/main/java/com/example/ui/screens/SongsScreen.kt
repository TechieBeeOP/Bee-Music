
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
import androidx.compose.ui.draw.shadow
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
    val sorted = remember(state.songs, state.settings.songSort) {
        state.sortedSongs(state.songs)
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var showSortMenu by remember { mutableStateOf(false) }
    var activeLetter by remember { mutableStateOf<String?>(null) }
    var scrollerHeightPx by remember { mutableStateOf(1) }

    val alphabet = remember {
        listOf("#") + ('A'..'Z').map { it.toString() }
    }

    val letterIndexMap = remember(sorted) {
        val map = mutableMapOf<String, Int>()
        sorted.forEachIndexed { idx, song ->
            val first = song.title.trim().firstOrNull()?.uppercaseChar()
            val key = if (first != null && first in 'A'..'Z') {
                first.toString()
            } else {
                "#"
            }
            if (!map.containsKey(key)) map[key] = idx
        }
        map
    }

    val accent = spec.primary
    val ink = spec.ink
    val mutedInk = spec.mutedInk
    val glassShape = RoundedCornerShape(22.dp)

    val glassBackground = androidx.compose.ui.graphics.Brush.verticalGradient(
        colors = listOf(
            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.96f),
            spec.surface.copy(alpha = 0.91f),
            accent.copy(alpha = 0.07f)
        )
    )

    val glassBorder = androidx.compose.ui.graphics.Brush.linearGradient(
        colors = listOf(
            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.98f),
            accent.copy(alpha = 0.30f),
            androidx.compose.ui.graphics.Color.White.copy(alpha = 0.78f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(spec.background)
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Header.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Songs",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = ink
                    )
                    Text(
                        text = "${sorted.size} tracks",
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedInk
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        IconButton(
                            onClick = { showSortMenu = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    androidx.compose.ui.graphics.Color.White.copy(alpha = 0.72f)
                                )
                                .border(1.dp, glassBorder, CircleShape)
                                .testTag("songs_sort_button")
                        ) {
                            Icon(
                                Icons.Rounded.Sort,
                                contentDescription = "Sort songs",
                                tint = ink
                            )
                        }

                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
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

                    Spacer(Modifier.width(8.dp))

                    IconButton(
                        onClick = onShuffleAll,
                        modifier = Modifier
                            .size(46.dp)
                            .shadow(
                                elevation = 5.dp,
                                shape = CircleShape,
                                ambientColor = accent.copy(alpha = 0.16f)
                            )
                            .clip(CircleShape)
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        androidx.compose.ui.graphics.Color.White,
                                        accent.copy(alpha = 0.18f)
                                    )
                                )
                            )
                            .border(1.dp, glassBorder, CircleShape)
                            .testTag("songs_shuffle_button")
                    ) {
                        Icon(
                            Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle songs",
                            tint = ink
                        )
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
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 34.dp,
                        bottom = 148.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    itemsIndexed(
                        sorted,
                        key = { _, song -> song.id }
                    ) { _, song ->
                        val isCurrent = state.playback.currentSong?.id == song.id

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = if (isCurrent) 5.dp else 2.dp,
                                    shape = RoundedCornerShape(18.dp),
                                    ambientColor = accent.copy(alpha = 0.10f)
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    brush = if (isCurrent) {
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            listOf(
                                                androidx.compose.ui.graphics.Color.White,
                                                accent.copy(alpha = 0.13f)
                                            )
                                        )
                                    } else {
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            listOf(
                                                androidx.compose.ui.graphics.Color.White.copy(alpha = 0.91f),
                                                spec.surface.copy(alpha = 0.78f)
                                            )
                                        )
                                    }
                                )
                                .border(
                                    width = if (isCurrent) 1.25.dp else 0.8.dp,
                                    brush = glassBorder,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    onPlaySong(song, sorted)
                                }
                                .padding(horizontal = 9.dp, vertical = 9.dp)
                                .testTag("song_row_${song.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .shadow(
                                        elevation = 3.dp,
                                        shape = RoundedCornerShape(13.dp),
                                        ambientColor = accent.copy(alpha = 0.16f)
                                    )
                                    .clip(RoundedCornerShape(13.dp))
                                    .border(
                                        1.dp,
                                        androidx.compose.ui.graphics.Color.White.copy(alpha = 0.90f),
                                        RoundedCornerShape(13.dp)
                                    )
                            ) {
                                AlbumArtwork(
                                    model = song.albumArtUri,
                                    modifier = Modifier.matchParentSize(),
                                    shape = RoundedCornerShape(13.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = song.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (isCurrent) accent else ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Text(
                                    text = "${song.artist} • ${formatDuration(song.durationMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = mutedInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (isCurrent) {
                                AnimatedEqBars(
                                    isPlaying = state.playback.isPlaying,
                                    color = accent,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                            }

                            IconButton(
                                onClick = { onSongOverflow(song) }
                            ) {
                                Icon(
                                    Icons.Outlined.MoreVert,
                                    contentDescription = stringResource(R.string.cd_more_options),
                                    tint = mutedInk,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Draggable right-edge # / A-Z fast scroller.
        if (sorted.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(
                        top = 84.dp,
                        bottom = 148.dp,
                        end = 2.dp
                    )
                    .width(24.dp)
                    .fillMaxHeight()
                    .onSizeChanged {
                        scrollerHeightPx = it.height.coerceAtLeast(1)
                    }
                    .pointerInput(letterIndexMap) {
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                val idx = (
                                    (offset.y / scrollerHeightPx.toFloat()) *
                                        alphabet.size
                                    ).toInt().coerceIn(0, alphabet.lastIndex)

                                val letter = alphabet[idx]
                                activeLetter = letter

                                letterIndexMap[letter]?.let { target ->
                                    scope.launch {
                                        listState.scrollToItem(target)
                                    }
                                }
                            },
                            onDragEnd = {
                                activeLetter = null
                            },
                            onDragCancel = {
                                activeLetter = null
                            },
                            onVerticalDrag = { change, _ ->
                                change.consume()

                                val idx = (
                                    (change.position.y / scrollerHeightPx.toFloat()) *
                                        alphabet.size
                                    ).toInt().coerceIn(0, alphabet.lastIndex)

                                val letter = alphabet[idx]
                                activeLetter = letter

                                letterIndexMap[letter]?.let { target ->
                                    scope.launch {
                                        listState.scrollToItem(target)
                                    }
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
                            fontWeight = if (highlighted) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            }
                        ),
                        color = if (highlighted) accent else mutedInk.copy(alpha = 0.82f),
                        modifier = Modifier.clickable {
                            activeLetter = letter
                            letterIndexMap[letter]?.let { target ->
                                scope.launch {
                                    listState.scrollToItem(target)
                                }
                            }
                        }
                    )
                }
            }

            // Floating letter bubble while dragging.
            activeLetter?.let { letter ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(72.dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = accent.copy(alpha = 0.25f)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.White,
                                    accent.copy(alpha = 0.24f)
                                )
                            )
                        )
                        .border(
                            1.5.dp,
                            glassBorder,
                            RoundedCornerShape(24.dp)
                        )
                        .testTag("fast_scroller_bubble"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = ink
                    )
                }
            }
        }
    }
}
