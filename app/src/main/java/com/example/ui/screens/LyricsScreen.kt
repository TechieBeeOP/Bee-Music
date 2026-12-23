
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import com.example.R
import com.example.data.model.buildDeterministicWaveform
import com.example.ui.components.AlbumArtwork
import com.example.ui.components.TrackScrubber
import com.example.ui.theme.LocalAlbumTint
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeUiState

private val LyricsGlassBackground = Color(0xFFF1F8F8)
private val LyricsGlassSurface = Color(0xDFFFFFFF)
private val LyricsGlassHighlight = Color(0xF5FFFFFF)
private val LyricsGlassBorder = Color(0xBFFFFFFF)
private val LyricsGlassInk = Color(0xFF17282D)
private val LyricsGlassMuted = Color(0xFF60757A)
private val LyricsGlassTrack = Color(0xFFE0EAEA)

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
    val accent = if (spec.id == com.example.data.model.AppThemeId.DYNAMIC) {
        albumTint ?: spec.primary
    } else {
        spec.primary
    }

    var showPasteDialog by remember { mutableStateOf(false) }

    val lrcPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && song != null) {
            onImportLyricsUri(song.id, uri)
        }
    }

    val activeLineIndex = remember(state.currentLyrics, playback.positionMs) {
        val index = state.currentLyrics.indexOfLast {
            it.timeMs <= playback.positionMs
        }
        index.coerceAtLeast(0)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF9FFFF),
                        LyricsGlassBackground,
                        Color(0xFFEAF3F3)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    onClick = onBack,
                    testTag = "lyrics_back_button"
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = LyricsGlassInk
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (song != null) {
                        GlassIconButton(
                            onClick = { lrcPicker.launch(arrayOf("*/*")) }
                        ) {
                            Icon(
                                Icons.Outlined.FileUpload,
                                contentDescription = "Import .lrc file",
                                tint = LyricsGlassInk
                            )
                        }

                        GlassIconButton(
                            onClick = { showPasteDialog = true }
                        ) {
                            Icon(
                                Icons.Outlined.EditNote,
                                contentDescription = "Paste lyrics",
                                tint = LyricsGlassInk
                            )
                        }
                    }
                }
            }

            if (state.currentLyrics.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(LyricsGlassSurface)
                            .border(
                                1.dp,
                                LyricsGlassBorder,
                                RoundedCornerShape(28.dp)
                            )
                            .padding(24.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Lyrics,
                            contentDescription = null,
                            tint = LyricsGlassMuted,
                            modifier = Modifier.size(48.dp)
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "No lyrics saved for this track",
                            style = MaterialTheme.typography.titleMedium,
                            color = LyricsGlassInk
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            "Import a synced .lrc file or paste lyrics to follow along.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LyricsGlassMuted
                        )

                        if (song != null) {
                            Spacer(Modifier.height(18.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        lrcPicker.launch(arrayOf("*/*"))
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = accent,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text("Import .lrc")
                                }

                                OutlinedButton(
                                    onClick = { showPasteDialog = true },
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        "Paste",
                                        color = LyricsGlassInk
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    itemsIndexed(state.currentLyrics) { index, line ->
                        val isActive = index == activeLineIndex

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (isActive) {
                                        LyricsGlassHighlight
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (isActive) 1.dp else 0.dp,
                                    color = if (isActive) {
                                        LyricsGlassBorder
                                    } else {
                                        Color.Transparent
                                    },
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    onSeekTo(line.timeMs)
                                }
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = if (isActive) 16.dp else 10.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(accent)
                                )

                                Spacer(Modifier.width(12.dp))
                            }

                            Text(
                                text = line.text,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isActive) {
                                    LyricsGlassInk
                                } else {
                                    LyricsGlassMuted.copy(alpha = 0.72f)
                                }
                            )
                        }
                    }
                }
            }

            if (song != null) {
                val isFav = state.isFavorite(song.id)
                val waveform = remember(song.id) {
                    buildDeterministicWaveform(song.id, 44)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(LyricsGlassSurface)
                        .border(
                            1.dp,
                            LyricsGlassBorder,
                            RoundedCornerShape(28.dp)
                        )
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AlbumArtwork(
                            song.albumArtUri,
                            modifier = Modifier.size(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                song.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = LyricsGlassInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                "${song.artist} · ${song.album}",
                                style = MaterialTheme.typography.bodySmall,
                                color = LyricsGlassMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        GlassIconButton(
                            onClick = { onToggleFavorite(song.id) },
                            selected = isFav,
                            selectedColor = accent
                        ) {
                            Icon(
                                imageVector = if (isFav) {
                                    Icons.Rounded.Favorite
                                } else {
                                    Icons.Outlined.FavoriteBorder
                                },
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (isFav) accent else LyricsGlassInk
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

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassIconButton(
                            onClick = onToggleShuffle,
                            selected = playback.shuffleEnabled,
                            selectedColor = accent
                        ) {
                            Icon(
                                Icons.Rounded.Shuffle,
                                contentDescription = stringResource(R.string.cd_shuffle),
                                tint = if (playback.shuffleEnabled) {
                                    accent
                                } else {
                                    LyricsGlassInk
                                }
                            )
                        }

                        GlassIconButton(
                            onClick = onPrevious,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Rounded.SkipPrevious,
                                contentDescription = stringResource(R.string.cd_previous),
                                tint = LyricsGlassInk,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            accent,
                                            accent.copy(alpha = 0.78f)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.8f),
                                    CircleShape
                                )
                                .clickable {
                                    onTogglePlayPause()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playback.isPlaying) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = stringResource(R.string.cd_play),
                                tint = Color.White,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        GlassIconButton(
                            onClick = onNext,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                Icons.Rounded.SkipNext,
                                contentDescription = stringResource(R.string.cd_next),
                                tint = LyricsGlassInk,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        GlassIconButton(
                            onClick = onCycleRepeat,
                            selected = playback.repeatMode != Player.REPEAT_MODE_OFF,
                            selectedColor = accent
                        ) {
                            Icon(
                                imageVector = if (
                                    playback.repeatMode == Player.REPEAT_MODE_ONE
                                ) {
                                    Icons.Rounded.RepeatOne
                                } else {
                                    Icons.Rounded.Repeat
                                },
                                contentDescription = stringResource(R.string.cd_repeat),
                                tint = if (
                                    playback.repeatMode != Player.REPEAT_MODE_OFF
                                ) {
                                    accent
                                } else {
                                    LyricsGlassInk
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LyricsChip(
                            icon = Icons.Rounded.NightsStay,
                            label = "Sleep",
                            active = false,
                            accent = accent,
                            onClick = onOpenSleep
                        )

                        LyricsChip(
                            icon = Icons.Rounded.Tune,
                            label = "Equalizer",
                            active = false,
                            accent = accent,
                            onClick = onOpenEq
                        )

                        LyricsChip(
                            icon = Icons.Rounded.Lyrics,
                            label = "Lyrics",
                            active = true,
                            accent = accent,
                            onClick = onBack
                        )

                        LyricsChip(
                            icon = Icons.AutoMirrored.Rounded.QueueMusic,
                            label = "Queue",
                            active = false,
                            accent = accent,
                            onClick = onOpenQueue
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    if (showPasteDialog && song != null) {
        var draft by remember {
            mutableStateOf(
                state.songMetaMap[song.id]?.rawLyrics.orEmpty()
            )
        }

        AlertDialog(
            onDismissRequest = {
                showPasteDialog = false
            },
            containerColor = LyricsGlassHighlight,
            titleContentColor = LyricsGlassInk,
            textContentColor = LyricsGlassMuted,
            title = {
                Text("Paste lyrics")
            },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = {
                        Text("[00:12.00] Paste .lrc or plain lyrics...")
                    },
                    minLines = 5,
                    maxLines = 9,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveLyrics(song.id, draft)
                        showPasteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color.White
                    )
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPasteDialog = false
                    }
                ) {
                    Text(
                        "Cancel",
                        color = LyricsGlassMuted
                    )
                }
            }
        )
    }
}

@Composable
private fun GlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    selected: Boolean = false,
    selectedColor: Color = LyricsGlassInk,
    content: @Composable () -> Unit
) {
    val buttonModifier = modifier
        .size(44.dp)
        .clip(RoundedCornerShape(15.dp))
        .background(
            if (selected) {
                selectedColor.copy(alpha = 0.10f)
            } else {
                LyricsGlassSurface
            }
        )
        .border(
            1.dp,
            if (selected) {
                selectedColor.copy(alpha = 0.24f)
            } else {
                LyricsGlassBorder
            },
            RoundedCornerShape(15.dp)
        )
        .clickable(onClick = onClick)
        .then(
            if (testTag != null) {
                Modifier.testTag(testTag)
            } else {
                Modifier
            }
        )

    Box(
        modifier = buttonModifier,
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun LyricsChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val background = if (active) {
        accent.copy(alpha = 0.14f)
    } else {
        LyricsGlassSurface
    }

    val foreground = if (active) {
        accent
    } else {
        LyricsGlassInk
    }

    Row(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .border(
                1.dp,
                if (active) {
                    accent.copy(alpha = 0.28f)
                } else {
                    LyricsGlassBorder
                },
                RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = foreground,
            modifier = Modifier.size(16.dp)
        )

        Spacer(Modifier.width(6.dp))

        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = foreground,
            maxLines = 1
        )
    }
}
