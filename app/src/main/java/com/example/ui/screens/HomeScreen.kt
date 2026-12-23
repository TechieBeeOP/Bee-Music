package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PlayCircleOutline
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.ui.theme.TabularLabelStyle
import com.example.ui.theme.beeGlassAccentPill
import com.example.ui.theme.beeSurface
import com.example.ui.theme.wateryAccentGlass
import com.example.ui.theme.wateryGlass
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
    val base = if (searchQuery.isBlank()) {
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
    base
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
      // Theme-specific top header + search row
      item {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
          when (spec.id) {
            AppThemeId.DYNAMIC -> {
              Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                    .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = CircleShape, solidColor = spec.surface, darkAlpha = 0.16f)
                    .testTag("home_settings_button")
                ) {
                  Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_settings), tint = spec.ink)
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
                Text(dateLabel, style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
                Text("Good morning", style = MaterialTheme.typography.displaySmall, color = spec.ink)
                Text("Bee Music • Your Library", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
              }
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                  onClick = { showSearchForMinimal = !showSearchForMinimal },
                  modifier = Modifier
                    .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = CircleShape, solidColor = spec.surfaceAlt)
                    .testTag("home_search_toggle")
                ) {
                  Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.cd_search), tint = spec.ink)
                }
                IconButton(
                  onClick = onOpenSettings,
                  modifier = Modifier
                    .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = CircleShape, solidColor = spec.surfaceAlt)
                    .testTag("home_settings_button")
                ) {
                  Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_settings), tint = spec.ink)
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
            // Branded editorial headers for Neon Lime, Warm Terracotta, Teal Yellow, Navy Coral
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
                    text = if (spec.id == AppThemeId.NAVY_CORAL) "Bee Music." else "Bee",
                    style = MaterialTheme.typography.titleLarge,
                    color = spec.ink
                  )
                  if (spec.id != AppThemeId.NAVY_CORAL) {
                    Text(
                      text = "MUSIC",
                      style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.6.sp
                      ),
                      color = if (spec.id == AppThemeId.NEON_LIME) Color(0xFF9AC800) else spec.primary
                    )
                  }
                }
              }
              IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                  .then(
                    if (spec.id == AppThemeId.TEAL_YELLOW && liquidGlass) {
                      Modifier.wateryGlass(
                        liquidGlass = true,
                        shape = CircleShape,
                        isPill = true,
                        tintColor = Color(0xFFE7F5F4),
                        tintAlpha = 0.62f,
                        shadowElevation = 8.dp
                      )
                    } else {
                      Modifier
                        .shadow(if (spec.id == AppThemeId.NEON_LIME && liquidGlass) 8.dp else 0.dp, CircleShape, ambientColor = Color.Black.copy(0.08f), spotColor = Color.Black.copy(0.12f))
                        .beeSurface(
                          spec = spec,
                          liquidGlass = liquidGlass,
                          shape = CircleShape,
                          solidColor = spec.surface,
                          lightAlpha = if (spec.id == AppThemeId.NEON_LIME) 0.90f else 0.84f
                        )
                    }
                  )
                  .testTag("home_settings_button")
              ) {
                Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.cd_settings), tint = spec.ink)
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
                  text = when (spec.id) {
                    AppThemeId.NAVY_CORAL -> dateLabel.uppercase(Locale.getDefault())
                    AppThemeId.TEAL_YELLOW -> "Good morning,"
                    else -> "Good evening,"
                  },
                  style = MaterialTheme.typography.labelMedium,
                  color = if (spec.id == AppThemeId.NAVY_CORAL) spec.accent else spec.mutedInk
                )
                val greetingText = when (spec.id) {
                  AppThemeId.NEON_LIME -> "What do you want to hear?"
                  AppThemeId.WARM_TERRACOTTA -> "Feel the music, every day."
                  AppThemeId.TEAL_YELLOW -> "What will you listen to today?"
                  else -> "Let's listen."
                }
                if (spec.id == AppThemeId.TEAL_YELLOW) {
                  var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
                  Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = spec.ink,
                    onTextLayout = { layoutResult = it },
                    modifier = Modifier.drawBehind {
                      val res = layoutResult ?: return@drawBehind
                      val startIdx = greetingText.indexOf("listen")
                      if (startIdx >= 0) {
                        val endIdx = startIdx + "listen".length - 1
                        val startBox = res.getBoundingBox(startIdx)
                        val endBox = res.getBoundingBox(endIdx)
                        val y = startBox.bottom - 1.dp.toPx()
                        val path = Path().apply {
                          moveTo(startBox.left, y)
                          quadraticTo(
                            (startBox.left + endBox.right) / 2f,
                            y - 3.dp.toPx(),
                            endBox.right,
                            y + 1.dp.toPx()
                          )
                        }
                        drawPath(
                          path = path,
                          color = Color(0xFFFFC629),
                          style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 3.5.dp.toPx(),
                            cap = StrokeCap.Round
                          )
                        )
                      }
                    }
                  )
                } else {
                  Text(
                    text = greetingText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = spec.ink
                  )
                }
              }
              if (spec.id == AppThemeId.WARM_TERRACOTTA) {
                Row(
                  modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(spec.primary)
                    .clickable { onOpenSmartPlaylist(SmartPlaylistType.FAVORITES) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Column {
                    Text(
                      text = "${state.favoritesCount}",
                      style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                      color = Color.White
                    )
                    Text("Liked", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.85f))
                  }
                }
              }
            }

            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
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
                  .then(
                    if (spec.id == AppThemeId.TEAL_YELLOW && liquidGlass) {
                      Modifier.wateryAccentGlass(
                        liquidGlass = true,
                        topColor = Color(0xFFFFE561),
                        bottomColor = Color(0xFFFFB703),
                        shape = RoundedCornerShape(14.dp),
                        cornerRadius = 14.dp,
                        isPill = false,
                        glowColor = Color(0xFFFFC107),
                        shadowElevation = 9.dp
                      )
                    } else {
                      Modifier
                        .shadow(
                          elevation = if (spec.id == AppThemeId.NEON_LIME && liquidGlass) 8.dp else 0.dp,
                          shape = RoundedCornerShape(14.dp),
                          ambientColor = Color(0xFF8DB800).copy(0.45f),
                          spotColor = Color(0xFF7FA600).copy(0.45f)
                        )
                        .beeGlassAccentPill(accentColor = filterBtnBg, liquidGlass = liquidGlass, shape = RoundedCornerShape(14.dp))
                    }
                  )
                  .testTag("home_filter_button")
              ) {
                Icon(Icons.Outlined.Tune, contentDescription = "Theme & settings", tint = filterBtnTint)
              }
            }
          }
        }
      }
    }

    // Category filter chips
    item {
      val isNeonLime = spec.id == AppThemeId.NEON_LIME
      val isTealYellow = spec.id == AppThemeId.TEAL_YELLOW
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        items(HomeChip.entries) { chip ->
          val selected = chip == activeChip
          val chipModifier = when {
            isTealYellow && selected -> Modifier.wateryAccentGlass(
              liquidGlass = liquidGlass,
              topColor = Color(0xFF1BB3B0),
              bottomColor = Color(0xFF007679),
              shape = CircleShape,
              isPill = true,
              glowColor = Color(0xFF009B9E),
              shadowElevation = 8.dp
            )
            isTealYellow -> Modifier.wateryGlass(
              liquidGlass = liquidGlass,
              shape = CircleShape,
              isPill = true,
              tintColor = Color(0xFFEAF6F5),
              tintAlpha = 0.62f,
              shadowElevation = 5.dp
            )
            selected -> {
              val activeBg = if (spec.id == AppThemeId.DYNAMIC) {
                if (liquidGlass) Color(0xFF1F8E65) else spec.secondary
              } else spec.primary
              Modifier
                .shadow(
                  elevation = if (isNeonLime && liquidGlass) 7.dp else 0.dp,
                  shape = CircleShape,
                  ambientColor = Color(0xFF8DB800).copy(0.45f),
                  spotColor = Color(0xFF7AA000).copy(0.45f)
                )
                .beeGlassAccentPill(accentColor = activeBg, liquidGlass = liquidGlass, shape = CircleShape)
            }
            else -> {
              Modifier
                .shadow(
                  elevation = if (isNeonLime && liquidGlass) 4.dp else 0.dp,
                  shape = CircleShape,
                  ambientColor = Color.Black.copy(0.06f),
                  spotColor = Color.Black.copy(0.08f)
                )
                .beeSurface(
                  spec = spec,
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  solidColor = spec.surface,
                  lightAlpha = if (isNeonLime) 0.88f else 0.84f,
                  darkAlpha = 0.14f
                )
            }
          }
          val textColor = when {
            !selected -> if (spec.id == AppThemeId.DYNAMIC && !spec.isLight) Color.White.copy(alpha = 0.88f) else if (isNeonLime) Color(0xFF1A1F18) else if (isTealYellow) Color(0xFF1A3A3F) else spec.mutedInk
            spec.id == AppThemeId.DYNAMIC -> if (liquidGlass) Color.White else spec.ink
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
              text = if (selected && spec.id != AppThemeId.DYNAMIC) "• ${chip.label}" else chip.label,
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold),
              color = textColor
            )
          }
        }
      }
    }

    // Action Pills: Shuffle All, Most Played, History (NO redundant top Shuffle banner!)
    item {
      val isNeonLime = spec.id == AppThemeId.NEON_LIME
      val isTealYellow = spec.id == AppThemeId.TEAL_YELLOW
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        item {
          val shuffleBg = when (spec.id) {
            AppThemeId.DYNAMIC -> if (liquidGlass) Color(0xFF1E875F) else spec.secondary
            AppThemeId.TEAL_YELLOW -> spec.accent
            AppThemeId.NAVY_CORAL -> spec.accent
            else -> spec.primary
          }
          val shuffleFg = when (spec.id) {
            AppThemeId.DYNAMIC -> if (liquidGlass) Color.White else spec.ink
            AppThemeId.NEON_LIME -> spec.ink
            AppThemeId.TEAL_YELLOW -> Color(0xFF1A2210)
            else -> Color.White
          }
          val shuffleModifier = if (isTealYellow) {
            Modifier
              .height(44.dp)
              .wateryAccentGlass(
                liquidGlass = liquidGlass,
                topColor = Color(0xFFFFEA6A),
                bottomColor = Color(0xFFFFBD0D),
                shape = CircleShape,
                isPill = true,
                glowColor = Color(0xFFFFC107),
                shadowElevation = 10.dp
              )
          } else {
            Modifier
              .height(42.dp)
              .shadow(
                elevation = if (isNeonLime && liquidGlass) 8.dp else 0.dp,
                shape = CircleShape,
                ambientColor = Color(0xFF8DB800).copy(0.45f),
                spotColor = Color(0xFF7AA000).copy(0.45f)
              )
              .beeGlassAccentPill(accentColor = shuffleBg, liquidGlass = liquidGlass, shape = CircleShape)
          }
          Row(
            modifier = shuffleModifier
              .clickable { onShuffleAll() }
              .padding(horizontal = 18.dp)
              .testTag("home_shuffle_all_button"),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = shuffleFg, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Shuffle All", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = shuffleFg)
          }
        }
        item {
          val pillMod = if (isTealYellow) {
            Modifier
              .height(44.dp)
              .wateryGlass(
                liquidGlass = liquidGlass,
                shape = CircleShape,
                isPill = true,
                tintColor = Color(0xFFDFF3F1),
                tintAlpha = 0.62f,
                shadowElevation = 8.dp
              )
          } else {
            Modifier
              .height(42.dp)
              .shadow(if (isNeonLime && liquidGlass) 5.dp else 0.dp, CircleShape, ambientColor = Color.Black.copy(0.06f), spotColor = Color.Black.copy(0.09f))
              .beeSurface(
                spec = spec,
                liquidGlass = liquidGlass,
                shape = CircleShape,
                solidColor = spec.surface,
                lightAlpha = if (isNeonLime) 0.90f else 0.84f,
                darkAlpha = 0.14f
              )
          }
          Row(
            modifier = pillMod
              .clickable { onOpenSmartPlaylist(SmartPlaylistType.MOST_PLAYED) }
              .padding(horizontal = 18.dp)
              .testTag("home_most_played_button"),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = spec.ink, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Most Played", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = spec.ink)
          }
        }
        item {
          val pillMod = if (isTealYellow) {
            Modifier
              .height(44.dp)
              .wateryGlass(
                liquidGlass = liquidGlass,
                shape = CircleShape,
                isPill = true,
                tintColor = Color(0xFFE7F5F4),
                tintAlpha = 0.60f,
                shadowElevation = 8.dp
              )
          } else {
            Modifier
              .height(42.dp)
              .shadow(if (isNeonLime && liquidGlass) 5.dp else 0.dp, CircleShape, ambientColor = Color.Black.copy(0.06f), spotColor = Color.Black.copy(0.09f))
              .beeSurface(
                spec = spec,
                liquidGlass = liquidGlass,
                shape = CircleShape,
                solidColor = spec.surface,
                lightAlpha = if (isNeonLime) 0.90f else 0.84f,
                darkAlpha = 0.14f
              )
          }
          Row(
            modifier = pillMod
              .clickable { onOpenSmartPlaylist(SmartPlaylistType.HISTORY) }
              .padding(horizontal = 18.dp)
              .testTag("home_history_button"),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Outlined.History, contentDescription = null, tint = spec.ink, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("History", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = spec.ink)
          }
        }
      }
    }

    // Permission / Empty library gate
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
      // Live Search Results (Songs + Folders)
      item {
        SectionTitle("Matching Songs (${filteredSongs.size})", spec)
      }
      items(filteredSongs.take(20), key = { "sr_${it.id}" }) { song ->
        HomeSongRow(song = song, state = state, spec = spec, liquidGlass = liquidGlass, onPlay = { onPlaySong(song, filteredSongs) }, onOverflow = { onSongOverflow(song) })
      }
      if (filteredFolders.isNotEmpty()) {
        item { SectionTitle("Matching Folders (${filteredFolders.size})", spec) }
        items(filteredFolders, key = { "sf_${it.path}" }) { folder ->
          HomeFolderCard(folder, spec, liquidGlass, onClick = { onOpenFolder(folder) })
        }
      }
    } else {
      when (activeChip) {
        HomeChip.FOLDERS -> {
          item { SectionTitle("Folders", spec) }
          items(state.folders, key = { "hf_${it.path}" }) { folder ->
            HomeFolderCard(folder, spec, liquidGlass, onClick = { onOpenFolder(folder) })
          }
        }

        HomeChip.ALBUMS -> {
          item { SectionTitle("Albums", spec) }
          items(state.albums, key = { "ha_${it.id}" }) { album ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  val albumSongs = state.songs.filter { it.albumId == album.id }
                  if (albumSongs.isNotEmpty()) onPlaySong(albumSongs.first(), albumSongs)
                }
                .padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              AlbumArtwork(album.coverArtUri, modifier = Modifier.size(54.dp), shape = RoundedCornerShape(12.dp))
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(album.title, style = MaterialTheme.typography.titleSmall, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${album.artist} • ${album.songCount} songs", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
              }
              Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = spec.primary)
            }
          }
        }

        HomeChip.ARTISTS -> {
          item { SectionTitle("Artists", spec) }
          items(state.artists, key = { "hr_${it.name}" }) { artist ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  val artistSongs = state.songs.filter { it.artist == artist.name }
                  if (artistSongs.isNotEmpty()) onPlaySong(artistSongs.first(), artistSongs)
                }
                .padding(horizontal = 16.dp, vertical = 8.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              AlbumArtwork(artist.coverArtUri, modifier = Modifier.size(50.dp), shape = CircleShape)
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(artist.name, style = MaterialTheme.typography.titleSmall, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${artist.songCount} songs • ${artist.albumCount} albums", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
              }
              Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play), tint = spec.primary)
            }
          }
        }

        HomeChip.ALL -> {
          // Featured banner for Neon Lime, Warm Terracotta, Teal Yellow, Navy Coral
          if (spec.id in listOf(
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
                totalDurationMs = state.songs.sumOf { it.durationMs },
                onPlay = onShuffleAll
              )
            }
          }

          if (spec.id == AppThemeId.DYNAMIC) {
            // Dynamic Home: 2x2 Quick Picks + Folders cards + Recent Albums carousel
            item { SectionTitle("Quick Picks", spec) }
            val picks = state.songs.take(4)
            item {
              Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                picks.chunked(2).forEach { row ->
                  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { song ->
                      Row(
                        modifier = Modifier
                          .weight(1f)
                          .clip(RoundedCornerShape(12.dp))
                          .clickable { onPlaySong(song, state.songs) }
                          .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        AlbumArtwork(song.albumArtUri, modifier = Modifier.size(52.dp), shape = RoundedCornerShape(10.dp))
                        Spacer(Modifier.width(10.dp))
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
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                  }
                }
              }
            }

            item { SectionTitle("Folders", spec) }
            items(state.folders.take(4), key = { "df_${it.path}" }) { folder ->
              HomeFolderCard(folder, spec, liquidGlass, onClick = { onOpenFolder(folder) })
            }

            item {
              SectionTitle("Recent Albums", spec, trailing = {
                IconButton(onClick = onSeeAllSongs) {
                  Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "See all albums", tint = spec.mutedInk)
                }
              })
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
                      .clickable {
                        val list = state.songs.filter { it.albumId == album.id }
                        if (list.isNotEmpty()) onPlaySong(list.first(), list)
                      }
                  ) {
                    AlbumArtwork(album.coverArtUri, modifier = Modifier.size(136.dp), shape = RoundedCornerShape(16.dp))
                    Spacer(Modifier.height(6.dp))
                    Text(album.title, style = MaterialTheme.typography.labelLarge, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(album.artist, style = MaterialTheme.typography.bodySmall, color = spec.mutedInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                  }
                }
              }
            }
          } else {
            // Editorial themes: Songs section (with Navy Coral sort dropdown!) + Smart/Custom Playlists row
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
                          .clickable { showSortMenu = true }
                          .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                      ) {
                        Text(state.settings.songSort.label, style = MaterialTheme.typography.labelLarge, color = spec.ink)
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Sort songs", tint = spec.ink, modifier = Modifier.size(18.dp))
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
                  } else {
                    Text(
                      text = "See all →",
                      style = MaterialTheme.typography.labelLarge,
                      color = if (spec.id == AppThemeId.MINIMAL_WHITE) spec.mutedInk else spec.primary,
                      modifier = Modifier.clickable { onSeeAllSongs() }.padding(horizontal = 8.dp, vertical = 6.dp)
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
                onPlay = { onPlaySong(song, filteredSongs) },
                onOverflow = { onSongOverflow(song) }
              )
            }

            item {
              SectionTitle(
                title = when (spec.id) {
                  AppThemeId.NEON_LIME -> "Popular Playlists"
                  AppThemeId.TEAL_YELLOW -> "Playlists For You"
                  else -> "Your Playlists"
                },
                spec = spec,
                trailing = {
                  Text(
                    text = "See all →",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = when (spec.id) {
                      AppThemeId.MINIMAL_WHITE -> spec.mutedInk
                      AppThemeId.NEON_LIME -> spec.ink
                      else -> spec.primary
                    },
                    modifier = Modifier.clickable { onSeeAllPlaylists() }.padding(horizontal = 8.dp, vertical = 6.dp)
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
                  val idx = SmartPlaylistType.entries.indexOf(smart)
                  if (spec.id == AppThemeId.NEON_LIME) {
                    val cardStyle = idx % 3
                    Column(
                      modifier = Modifier
                        .width(136.dp)
                        .clickable { onOpenSmartPlaylist(smart) }
                    ) {
                      Box(
                        modifier = Modifier
                          .fillMaxWidth()
                          .height(92.dp)
                          .shadow(10.dp, RoundedCornerShape(20.dp), ambientColor = Color.Black.copy(0.14f), spotColor = Color.Black.copy(0.18f))
                          .clip(RoundedCornerShape(20.dp))
                          .background(
                            when (cardStyle) {
                              0 -> Brush.linearGradient(listOf(Color(0xFF1F2420), Color(0xFF121512)))
                              1 -> Brush.linearGradient(listOf(Color(0xFFD6FF47), Color(0xFFA8E00E)))
                              else -> Brush.linearGradient(listOf(Color.White.copy(0.95f), Color(0xFFEDF5DB)))
                            }
                          )
                          .border(
                            width = 1.4.dp,
                            brush = Brush.linearGradient(
                              listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.25f), spec.primary.copy(alpha = 0.45f))
                            ),
                            shape = RoundedCornerShape(20.dp)
                          ),
                        contentAlignment = Alignment.Center
                      ) {
                        Box(
                          modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                              when (cardStyle) {
                                0 -> spec.primary
                                1 -> Color(0xFF141814)
                                else -> spec.primary
                              }
                            ),
                          contentAlignment = Alignment.Center
                        ) {
                          Icon(
                            imageVector = when (smart) {
                              SmartPlaylistType.FAVORITES -> Icons.Rounded.Favorite
                              SmartPlaylistType.RECENTLY_PLAYED -> Icons.Outlined.History
                              else -> Icons.Rounded.PlayArrow
                            },
                            contentDescription = null,
                            tint = if (cardStyle == 1) spec.primary else Color(0xFF121611),
                            modifier = Modifier.size(24.dp)
                          )
                        }
                      }
                      Spacer(Modifier.height(7.dp))
                      Text(smart.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text("$count songs", style = TabularLabelStyle, color = spec.mutedInk)
                    }
                  } else if (spec.id == AppThemeId.TEAL_YELLOW) {
                    val cardStyle = idx % 3
                    Column(
                      modifier = Modifier
                        .width(136.dp)
                        .wateryGlass(
                          liquidGlass = liquidGlass,
                          shape = RoundedCornerShape(20.dp),
                          cornerRadius = 20.dp,
                          tintColor = when (cardStyle) {
                            0 -> Color(0xFFD9F0EE)
                            1 -> Color(0xFFFFF5D3)
                            else -> Color(0xFFE4F4F3)
                          },
                          tintAlpha = 0.62f,
                          shadowElevation = 9.dp
                        )
                        .clickable { onOpenSmartPlaylist(smart) }
                        .padding(12.dp)
                    ) {
                      Box(
                        modifier = Modifier
                          .size(44.dp)
                          .wateryAccentGlass(
                            liquidGlass = liquidGlass,
                            topColor = when (cardStyle) {
                              0 -> Color(0xFF1BB5B2)
                              1 -> Color(0xFFFFE561)
                              else -> Color(0xFF5AD0CD)
                            },
                            bottomColor = when (cardStyle) {
                              0 -> Color(0xFF007679)
                              1 -> Color(0xFFFFB703)
                              else -> Color(0xFF0E9092)
                            },
                            shape = RoundedCornerShape(14.dp),
                            cornerRadius = 14.dp,
                            isPill = false,
                            shadowElevation = 6.dp
                          ),
                        contentAlignment = Alignment.Center
                      ) {
                        Icon(
                          imageVector = when (smart) {
                            SmartPlaylistType.FAVORITES -> Icons.Rounded.Favorite
                            SmartPlaylistType.RECENTLY_PLAYED -> Icons.Outlined.History
                            else -> Icons.Rounded.PlayArrow
                          },
                          contentDescription = null,
                          tint = if (cardStyle == 1) Color(0xFF14262A) else Color.White,
                          modifier = Modifier.size(22.dp)
                        )
                      }
                      Spacer(Modifier.height(10.dp))
                      Text(smart.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                      Text("$count songs", style = TabularLabelStyle, color = spec.mutedInk)
                    }
                  } else {
                    Column(
                      modifier = Modifier
                        .width(142.dp)
                        .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = RoundedCornerShape(18.dp), solidColor = spec.surface)
                        .clickable { onOpenSmartPlaylist(smart) }
                        .padding(14.dp)
                    ) {
                      Box(
                        modifier = Modifier
                          .size(44.dp)
                          .clip(RoundedCornerShape(12.dp))
                          .background(if (smart == SmartPlaylistType.FAVORITES) spec.secondary else spec.primary.copy(0.14f)),
                        contentAlignment = Alignment.Center
                      ) {
                        Icon(
                          imageVector = when (smart) {
                            SmartPlaylistType.FAVORITES -> Icons.Rounded.Favorite
                            SmartPlaylistType.RECENTLY_PLAYED -> Icons.Outlined.History
                            else -> Icons.Rounded.PlayArrow
                          },
                          contentDescription = null,
                          tint = spec.primary
                        )
                      }
                      Spacer(Modifier.height(10.dp))
                      Text(smart.title, style = MaterialTheme.typography.titleSmall, color = spec.ink, maxLines = 1)
                      Text("$count songs", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
                    }
                  }
                }
                items(state.customPlaylists.take(4), key = { "hp_${it.id}" }) { pl ->
                  Column(
                    modifier = Modifier
                      .width(142.dp)
                      .beeSurface(spec = spec, liquidGlass = liquidGlass, shape = RoundedCornerShape(18.dp), solidColor = spec.surface)
                      .clickable { onOpenCustomPlaylist(pl.id) }
                      .padding(14.dp)
                  ) {
                    Box(
                      modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(spec.surfaceAlt),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(Icons.Outlined.LibraryMusic, contentDescription = null, tint = spec.ink)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(pl.name, style = MaterialTheme.typography.titleSmall, color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${pl.songIds.size} songs", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
                  }
                }
              }
            }

            if (state.folders.isNotEmpty()) {
              item { SectionTitle("Folders", spec) }
              items(state.folders.take(3), key = { "ef_${it.path}" }) { folder ->
                HomeFolderCard(folder, spec, liquidGlass, onClick = { onOpenFolder(folder) })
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
  if (spec.id == AppThemeId.NEON_LIME) {
    val cardShape = RoundedCornerShape(24.dp)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(186.dp)
        .padding(horizontal = 16.dp, vertical = 6.dp)
        .shadow(
          elevation = if (liquidGlass) 14.dp else 6.dp,
          shape = cardShape,
          ambientColor = Color.Black.copy(alpha = 0.24f),
          spotColor = Color.Black.copy(alpha = 0.28f)
        )
        .clip(cardShape)
        .background(Color(0xFF151917))
        .border(
          width = if (liquidGlass) 1.4.dp else 0.dp,
          brush = Brush.linearGradient(
            listOf(
              Color.White.copy(alpha = 0.72f),
              Color.White.copy(alpha = 0.16f),
              spec.primary.copy(alpha = 0.55f)
            )
          ),
          shape = cardShape
        )
        .clickable { onPlay() }
        .testTag("home_featured_banner")
    ) {
      // Full-bleed headphones + vinyl + neon lime equalizer artwork
      Image(
        painter = painterResource(id = R.drawable.img_neon_lime_banner),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
      )
      // Seamless horizontal charcoal scrim smoothly hiding artwork transition around x=43%
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colorStops = arrayOf(
                0.00f to Color(0xFF141816).copy(alpha = 0.96f),
                0.38f to Color(0xFF141816).copy(alpha = 0.94f),
                0.46f to Color(0xFF141816).copy(alpha = 0.78f),
                0.56f to Color(0xFF141816).copy(alpha = 0.28f),
                0.68f to Color.Transparent
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.fillMaxWidth(0.62f)) {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(Brush.verticalGradient(listOf(Color(0xFFD6FF47), Color(0xFFB5EC16))))
              .padding(horizontal = 10.dp, vertical = 4.dp)
          ) {
            Text(
              text = "FEATURED • NEW RELEASE",
              style = BadgeEyebrowStyle.copy(fontWeight = FontWeight.ExtraBold),
              color = Color(0xFF121611),
              maxLines = 1
            )
          }
          Spacer(Modifier.height(10.dp))
          Text(
            text = "Feel the Beat",
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              lineHeight = 26.sp
            ),
            color = Color.White,
            maxLines = 1
          )
          Text(
            text = "All Day Long",
            style = MaterialTheme.typography.headlineSmall.copy(
              fontWeight = FontWeight.ExtraBold,
              lineHeight = 26.sp
            ),
            color = Color(0xFFC2F500),
            maxLines = 1
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = "Curated hits, fresh albums and top charts.",
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = Color(0xFFD8DFD4),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(contentAlignment = Alignment.Center) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .background(
                  Brush.radialGradient(
                    listOf(spec.primary.copy(alpha = 0.50f), spec.primary.copy(alpha = 0.14f), Color.Transparent)
                  ),
                  CircleShape
                )
            )
            Box(
              modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xFFD9FF4A), Color(0xFFAFE810))))
                .border(1.dp, Color.White.copy(0.75f), CircleShape),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = stringResource(R.string.cd_play),
                tint = Color(0xFF121611),
                modifier = Modifier.size(22.dp)
              )
            }
          }
          Spacer(Modifier.width(8.dp))
          Text(
            text = "${songs.size} Songs • ${formatDuration(totalDurationMs)}",
            style = TabularLabelStyle.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White.copy(alpha = 0.92f)
          )
          Spacer(Modifier.width(8.dp))
          Icon(
            imageVector = Icons.Outlined.Headphones,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(16.dp)
          )
        }
      }
    }
    return
  }

  if (spec.id == AppThemeId.TEAL_YELLOW) {
    val cardShape = RoundedCornerShape(24.dp)
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(178.dp)
        .padding(horizontal = 16.dp, vertical = 6.dp)
        .wateryGlass(
          liquidGlass = liquidGlass,
          shape = cardShape,
          cornerRadius = 24.dp,
          tintColor = Color(0xFF0A6D72),
          tintAlpha = 0.85f,
          darkBase = true,
          shadowElevation = 14.dp,
          shadowTint = Color(0xFF044448)
        )
        .clickable { onPlay() }
        .testTag("home_featured_banner")
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_teal_yellow_banner),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize()
      )
      // Subtle teal readability vignette on left/center so white text pops crisply
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.horizontalGradient(
              colorStops = arrayOf(
                0.0f to Color(0xFF04565B).copy(alpha = 0.48f),
                0.55f to Color(0xFF04565B).copy(alpha = 0.24f),
                1.0f to Color.Transparent
              )
            )
          )
      )
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        Box(
          modifier = Modifier
            .wateryAccentGlass(
              liquidGlass = liquidGlass,
              topColor = Color(0xFFFFEA6B),
              bottomColor = Color(0xFFFFBC0A),
              shape = CircleShape,
              isPill = true,
              shadowElevation = 4.dp
            )
            .padding(horizontal = 11.dp, vertical = 4.dp)
        ) {
          Text(
            text = "FEATURED PLAYLIST",
            style = BadgeEyebrowStyle.copy(fontWeight = FontWeight.ExtraBold),
            color = Color(0xFF1A2210),
            maxLines = 1
          )
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically
        ) {
          // 3D golden liquid-glass headphones badge matching mockup
          Box(
            modifier = Modifier
              .size(82.dp)
              .wateryAccentGlass(
                liquidGlass = liquidGlass,
                topColor = Color(0xFFFFEB70),
                bottomColor = Color(0xFFFFB703),
                shape = RoundedCornerShape(22.dp),
                cornerRadius = 22.dp,
                isPill = false,
                glowColor = Color(0xFFFFD036),
                shadowElevation = 10.dp
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Outlined.Headphones,
              contentDescription = null,
              tint = Color(0xFF0B3538),
              modifier = Modifier.size(44.dp)
            )
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Golden Hour Vibes",
              style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 21.sp),
              color = Color.White,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "Chill Beats for Your Day",
              style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
              color = Color(0xFFD8F0EF),
              maxLines = 1
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(Color(0xFFFFD84D)))
              Spacer(Modifier.width(6.dp))
              Text(
                text = "${songs.size} songs",
                style = TabularLabelStyle.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White
              )
              Spacer(Modifier.width(8.dp))
              Box(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.16f))
                  .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                  .padding(horizontal = 8.dp, vertical = 2.dp)
              ) {
                Text(
                  text = formatDuration(totalDurationMs),
                  style = TabularLabelStyle.copy(fontWeight = FontWeight.SemiBold),
                  color = Color.White
                )
              }
            }
          }
        }
      }
    }
    return
  }

  val accentColor = when (spec.id) {
    AppThemeId.NEON_LIME -> spec.primary
    AppThemeId.TEAL_YELLOW -> spec.accent
    AppThemeId.NAVY_CORAL -> spec.accent
    else -> Color.White
  }
  val brush = when (spec.id) {
    AppThemeId.WARM_TERRACOTTA -> Brush.horizontalGradient(listOf(Color(0xFF9E3F1E), Color(0xFFD06A3D)))
    AppThemeId.TEAL_YELLOW -> Brush.horizontalGradient(listOf(Color(0xFF006468), Color(0xFF0A9396)))
    AppThemeId.NAVY_CORAL -> Brush.horizontalGradient(listOf(Color(0xFF0E2148), Color(0xFF1E3A6E)))
    else -> Brush.horizontalGradient(listOf(Color(0xFF14171A), Color(0xFF23282D)))
  }

  val bannerBorder = if (liquidGlass) {
    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.14f), accentColor.copy(alpha = 0.45f)))
  } else {
    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
  }
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 6.dp)
      .clip(RoundedCornerShape(22.dp))
      .background(brush)
      .border(if (liquidGlass) 1.2.dp else 0.dp, bannerBorder, RoundedCornerShape(22.dp))
      .clickable { onPlay() }
      .padding(18.dp)
      .testTag("home_featured_banner")
  ) {
    // Decorative theme corner shape
    Canvas(modifier = Modifier.matchParentSize()) {
      drawCircle(
        color = accentColor.copy(alpha = 0.22f),
        radius = size.height * 0.65f,
        center = Offset(size.width * 0.92f, size.height * 0.15f)
      )
    }
    Column(modifier = Modifier.fillMaxWidth()) {
      Box(
        modifier = Modifier
          .clip(CircleShape)
          .background(accentColor.copy(alpha = if (spec.id == AppThemeId.WARM_TERRACOTTA) 0.26f else 1f))
          .padding(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Text(
          text = "FEATURED • LOCAL MIX",
          style = BadgeEyebrowStyle,
          color = if (spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.TEAL_YELLOW)) spec.ink else Color.White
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
        color = Color.White.copy(alpha = 0.80f)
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
            tint = if (spec.id in listOf(AppThemeId.NEON_LIME, AppThemeId.TEAL_YELLOW, AppThemeId.WARM_TERRACOTTA)) Color(0xFF1A1412) else Color.White
          )
        }
        Spacer(Modifier.width(10.dp))
        Text("Play now", style = MaterialTheme.typography.labelLarge, color = Color.White)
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
  val isNeonLime = spec.id == AppThemeId.NEON_LIME
  if (isNeonLime) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { onPlay() }
        .padding(start = 16.dp, end = 6.dp, top = 7.dp, bottom = 7.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(54.dp)
          .shadow(
            elevation = if (isCurrent) 8.dp else 4.dp,
            shape = RoundedCornerShape(14.dp),
            ambientColor = if (isCurrent) spec.primary.copy(0.45f) else Color.Black.copy(0.10f),
            spotColor = if (isCurrent) spec.primary.copy(0.45f) else Color.Black.copy(0.14f)
          )
          .clip(RoundedCornerShape(14.dp))
          .border(
            width = if (isCurrent) 2.dp else 1.2.dp,
            color = if (isCurrent) spec.primary else Color.White.copy(alpha = 0.90f),
            shape = RoundedCornerShape(14.dp)
          )
      ) {
        AlbumArtwork(
          song.albumArtUri,
          modifier = Modifier.fillMaxSize(),
          shape = RoundedCornerShape(14.dp)
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = song.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = spec.ink,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = song.artist,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
          color = spec.mutedInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Outlined.PlayCircleOutline,
            contentDescription = null,
            tint = spec.mutedInk,
            modifier = Modifier.size(13.dp)
          )
          Spacer(Modifier.width(4.dp))
          Text(
            text = formatDuration(song.durationMs),
            style = TabularLabelStyle.copy(fontWeight = FontWeight.Medium),
            color = spec.mutedInk
          )
        }
      }
      Spacer(Modifier.width(6.dp))
      Box(
        modifier = Modifier
          .clip(CircleShape)
          .background(
            Brush.verticalGradient(
              listOf(
                Color(0xFFE7FA9B).copy(alpha = 0.90f),
                Color(0xFFC9EE57).copy(alpha = 0.85f)
              )
            )
          )
          .border(1.dp, Color.White.copy(alpha = 0.72f), CircleShape)
          .padding(horizontal = 10.dp, vertical = 4.dp)
      ) {
        Text(
          text = song.folderName.take(8).ifBlank { "Track" },
          style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
          color = Color(0xFF1F2710),
          maxLines = 1
        )
      }
      Spacer(Modifier.width(8.dp))
      Box(contentAlignment = Alignment.Center) {
        if (isCurrent) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .background(
                Brush.radialGradient(
                  listOf(spec.primary.copy(alpha = 0.55f), spec.primary.copy(alpha = 0.14f), Color.Transparent)
                ),
                CircleShape
              )
          )
        }
        Box(
          modifier = Modifier
            .size(38.dp)
            .shadow(if (isCurrent) 6.dp else 4.dp, CircleShape, ambientColor = if (isCurrent) spec.primary.copy(0.45f) else Color.Black.copy(0.08f))
            .clip(CircleShape)
            .then(
              if (isCurrent) {
                Modifier
                  .background(Brush.verticalGradient(listOf(Color(0xFFD9FF4A), Color(0xFFAFE810))))
                  .border(1.dp, Color.White.copy(0.75f), CircleShape)
              } else {
                Modifier
                  .background(Brush.verticalGradient(listOf(Color.White.copy(0.94f), Color.White.copy(0.72f))))
                  .border(1.2.dp, Color.White, CircleShape)
              }
            )
            .clickable { onPlay() },
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isCurrent && state.playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = stringResource(R.string.cd_play),
            tint = Color(0xFF121611),
            modifier = Modifier.size(20.dp)
          )
        }
      }
      IconButton(onClick = onOverflow) {
        Icon(
          imageVector = Icons.Outlined.MoreHoriz,
          contentDescription = stringResource(R.string.cd_more_options),
          tint = Color(0xFF282E26),
          modifier = Modifier.size(20.dp)
        )
      }
    }
    return
  }

  if (spec.id == AppThemeId.TEAL_YELLOW) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 5.dp)
        .wateryGlass(
          liquidGlass = liquidGlass,
          shape = RoundedCornerShape(20.dp),
          cornerRadius = 20.dp,
          tintColor = if (isCurrent) Color(0xFFD9F2F0) else Color(0xFFEEF7F6),
          tintAlpha = if (isCurrent) 0.70f else 0.60f,
          shadowElevation = if (isCurrent) 10.dp else 6.dp
        )
        .clickable { onPlay() }
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(54.dp)
          .wateryAccentGlass(
            liquidGlass = liquidGlass,
            topColor = if (isCurrent) Color(0xFF28BAB7) else Color(0xFFFFE566),
            bottomColor = if (isCurrent) Color(0xFF007679) else Color(0xFFFFC107),
            shape = RoundedCornerShape(15.dp),
            cornerRadius = 15.dp,
            isPill = false,
            shadowElevation = 6.dp
          )
          .padding(2.dp)
      ) {
        AlbumArtwork(
          song.albumArtUri,
          modifier = Modifier.fillMaxSize(),
          shape = RoundedCornerShape(13.dp)
        )
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = song.title,
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
          color = spec.ink,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = song.artist,
          style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
          color = spec.mutedInk,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(if (isCurrent) Color(0xFF008F93) else Color(0xFFFFCF33))
              .padding(horizontal = 8.dp, vertical = 2.dp)
          ) {
            Text(
              text = formatDuration(song.durationMs),
              style = TabularLabelStyle.copy(fontWeight = FontWeight.Bold),
              color = if (isCurrent) Color.White else Color(0xFF1A2210)
            )
          }
          Spacer(Modifier.width(6.dp))
          Text(
            text = "• ${song.folderName.take(12)}",
            style = MaterialTheme.typography.bodySmall,
            color = spec.mutedInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        if (isCurrent) {
          Spacer(Modifier.height(6.dp))
          val prog = (state.playback.positionMs.toFloat() / state.playback.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
          Canvas(modifier = Modifier.fillMaxWidth().height(3.5.dp)) {
            val cy = size.height / 2f
            drawLine(Color(0xFFC8E0DF), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            if (prog > 0.005f) {
              drawLine(Color(0xFF009B9E), Offset(0f, cy), Offset(size.width * prog, cy), strokeWidth = 3.5.dp.toPx(), cap = StrokeCap.Round)
            }
          }
        }
      }
      Spacer(Modifier.width(8.dp))
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .then(
              if (isCurrent) {
                Modifier.wateryAccentGlass(
                  liquidGlass = liquidGlass,
                  topColor = Color(0xFF28BAB7),
                  bottomColor = Color(0xFF007679),
                  shape = CircleShape,
                  isPill = true,
                  glowColor = Color(0xFF009B9E),
                  shadowElevation = 7.dp
                )
              } else {
                Modifier.wateryGlass(
                  liquidGlass = liquidGlass,
                  shape = CircleShape,
                  isPill = true,
                  tintColor = Color(0xFFDCEFED),
                  tintAlpha = 0.65f,
                  shadowElevation = 5.dp
                )
              }
            )
            .clickable { onPlay() },
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isCurrent && state.playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = stringResource(R.string.cd_play),
            tint = if (isCurrent) Color.White else Color(0xFF112A30),
            modifier = Modifier.size(20.dp)
          )
        }
        IconButton(onClick = onOverflow) {
          Icon(
            imageVector = Icons.Outlined.MoreHoriz,
            contentDescription = stringResource(R.string.cd_more_options),
            tint = spec.mutedInk,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
    return
  }

  val useGlassCard = spec.id in listOf(
    AppThemeId.MINIMAL_WHITE,
    AppThemeId.WARM_TERRACOTTA,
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
        lightAlpha = if (isCurrent) 0.80f else 0.66f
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
    Row(modifier = rowModifier, verticalAlignment = Alignment.CenterVertically) {
      AlbumArtwork(
        song.albumArtUri,
        modifier = Modifier.size(52.dp),
        shape = RoundedCornerShape(if (spec.id == AppThemeId.MINIMAL_WHITE) 10.dp else 14.dp)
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
          style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
          color = if (isCurrent) spec.primary else spec.ink,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          if (spec.id == AppThemeId.TEAL_YELLOW) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (isCurrent) spec.primary else spec.accent.copy(0.35f))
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
            text = if (spec.id == AppThemeId.TEAL_YELLOW) song.artist else "${song.artist} • ${formatDuration(song.durationMs)}",
            style = MaterialTheme.typography.bodySmall,
            color = spec.mutedInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        if (spec.id == AppThemeId.TEAL_YELLOW && isCurrent) {
          Spacer(Modifier.height(4.dp))
          val prog = (state.playback.positionMs.toFloat() / state.playback.durationMs.coerceAtLeast(1L)).coerceIn(0f, 1f)
          Canvas(modifier = Modifier.fillMaxWidth().height(3.dp)) {
            drawLine(spec.border, Offset(0f, 1.5f), Offset(size.width, 1.5f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(spec.primary, Offset(0f, 1.5f), Offset(size.width * prog, 1.5f), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
          }
        }
      }
      Spacer(Modifier.width(8.dp))
      val playBg = if (isCurrent) spec.primary else spec.surface
      val playFg = if (isCurrent) Color.White else spec.ink
      Box(
        modifier = Modifier
          .size(36.dp)
          .clip(CircleShape)
          .background(playBg)
          .border(1.dp, if (isCurrent) Color.Transparent else spec.border, CircleShape)
          .clickable { onPlay() },
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = if (isCurrent && state.playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
          contentDescription = stringResource(R.string.cd_play),
          tint = playFg,
          modifier = Modifier.size(18.dp)
        )
      }
      IconButton(onClick = onOverflow) {
        Icon(
          imageVector = Icons.Outlined.MoreVert,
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
        lightAlpha = 0.68f,
        darkAlpha = 0.14f
      )
      .clickable { onClick() }
      .padding(horizontal = 14.dp, vertical = 14.dp)
      .testTag("home_folder_card_${folder.name}"),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Icon(Icons.Outlined.Folder, contentDescription = null, tint = if (spec.id == AppThemeId.DYNAMIC && !spec.isLight) Color.White.copy(0.82f) else spec.mutedInk, modifier = Modifier.size(24.dp))
    Spacer(Modifier.width(14.dp))
    Column(modifier = Modifier.weight(1f)) {
      Text(folder.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = spec.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
      Text("${folder.songCount} songs", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
    }
    Icon(Icons.Rounded.ChevronRight, contentDescription = "Open folder", tint = spec.mutedInk)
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
      .padding(start = 16.dp, end = 12.dp, top = 16.dp, bottom = 8.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(title, style = MaterialTheme.typography.titleLarge, color = spec.ink)
    trailing?.invoke()
  }
}
