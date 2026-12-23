package com.example.ui.navigation

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.SmartPlaylistType
import com.example.data.model.Song
import com.example.ui.components.AddToPlaylistSheet
import com.example.ui.components.AudioOutputSheet
import com.example.ui.components.BeeBottomNavBar
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.MainTab
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.PlayingQueueSheet
import com.example.ui.components.SleepTimerSheet
import com.example.ui.components.SongOverflowSheet
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.FolderDetailScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.FullPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LyricsScreen
import com.example.ui.screens.PlaylistDetailScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.screens.ThemesColorsScreen
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.viewmodel.BeeMusicViewModel

private object Routes {
  const val HOME = "home"
  const val SONGS = "songs"
  const val FOLDERS = "folders"
  const val PLAYLISTS = "playlists"
  const val FOLDER_DETAIL = "folder_detail/{folderPath}/{folderName}"
  const val SMART_PLAYLIST = "smart_playlist/{type}"
  const val CUSTOM_PLAYLIST = "custom_playlist/{playlistId}"
  const val FULL_PLAYER = "full_player"
  const val LYRICS = "lyrics"
  const val EQUALIZER = "equalizer"
  const val SETTINGS = "settings"
  const val THEMES_COLORS = "themes_colors"
}

@Composable
fun BeeMusicApp(
  viewModel: BeeMusicViewModel,
  onRequestAudioPermission: () -> Unit
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route ?: Routes.HOME
  val context = LocalContext.current
  val spec = LocalBeeThemeSpec.current
  val snackbarHostState = remember { SnackbarHostState() }

  var showQueueSheet by remember { mutableStateOf(false) }
  var showSleepSheet by remember { mutableStateOf(false) }
  var showOutputSheet by remember { mutableStateOf(false) }
  var showCreatePlaylistDialog by remember { mutableStateOf(false) }
  var pendingAddSong by remember { mutableStateOf<Song?>(null) }
  var overflowSong by remember { mutableStateOf<Song?>(null) }

  LaunchedEffect(state.statusMessage) {
    state.statusMessage?.let { msg ->
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  val showChrome = currentRoute in listOf(
    Routes.HOME,
    Routes.SONGS,
    Routes.FOLDERS,
    Routes.PLAYLISTS,
    Routes.FOLDER_DETAIL,
    Routes.SMART_PLAYLIST,
    Routes.CUSTOM_PLAYLIST,
    Routes.SETTINGS,
    Routes.THEMES_COLORS
  )

  val showBottomNav = currentRoute in listOf(Routes.HOME, Routes.SONGS, Routes.FOLDERS, Routes.PLAYLISTS)
  val activeTab = when (currentRoute) {
    Routes.SONGS -> MainTab.SONGS
    Routes.FOLDERS -> MainTab.FOLDERS
    Routes.PLAYLISTS -> MainTab.PLAYLISTS
    else -> MainTab.HOME
  }

  Scaffold(
    containerColor = spec.background,
    snackbarHost = { SnackbarHost(snackbarHostState) }
  ) { _ ->
    Box(modifier = Modifier.fillMaxSize()) {
      NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = Modifier.fillMaxSize()
      ) {
        composable(Routes.HOME) {
          HomeScreen(
            state = state,
            searchQuery = searchQuery,
            onSearchQueryChange = viewModel::updateSearchQuery,
            onRequestPermission = onRequestAudioPermission,
            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
            onOpenFolder = { folder ->
              val encodedPath = Uri.encode(folder.path)
              val encodedName = Uri.encode(folder.name)
              navController.navigate("folder_detail/$encodedPath/$encodedName")
            },
            onOpenSmartPlaylist = { type -> navController.navigate("smart_playlist/${type.name}") },
            onOpenCustomPlaylist = { id -> navController.navigate("custom_playlist/$id") },
            onPlaySong = { song, list -> viewModel.playSongFromList(song, list) },
            onShuffleAll = { viewModel.playSongs(state.songs.shuffled(), 0, shuffle = true) },
            onSongOverflow = { overflowSong = it },
            onChangeSort = viewModel::setSongSort,
            onSeeAllSongs = { navController.navigate(Routes.SONGS) },
            onSeeAllPlaylists = { navController.navigate(Routes.PLAYLISTS) }
          )
        }

        composable(Routes.SONGS) {
          SongsScreen(
            state = state,
            onPlaySong = { song, list -> viewModel.playSongFromList(song, list) },
            onShuffleAll = { viewModel.playSongs(state.songs.shuffled(), 0, shuffle = true) },
            onSongOverflow = { overflowSong = it },
            onChangeSort = viewModel::setSongSort,
            onRequestPermission = onRequestAudioPermission
          )
        }

        composable(Routes.FOLDERS) {
          FoldersScreen(
            state = state,
            onOpenFolder = { folder ->
              val encodedPath = Uri.encode(folder.path)
              val encodedName = Uri.encode(folder.name)
              navController.navigate("folder_detail/$encodedPath/$encodedName")
            },
            onRequestPermission = onRequestAudioPermission
          )
        }

        composable(
          route = Routes.FOLDER_DETAIL,
          arguments = listOf(
            navArgument("folderPath") { type = NavType.StringType },
            navArgument("folderName") { type = NavType.StringType }
          )
        ) { entry ->
          val folderPath = Uri.decode(entry.arguments?.getString("folderPath").orEmpty())
          val folderName = Uri.decode(entry.arguments?.getString("folderName").orEmpty())
          val songs = remember(state.songs, folderPath) { state.songsForFolder(folderPath) }
          FolderDetailScreen(
            folderName = folderName,
            songs = songs,
            state = state,
            onBack = { navController.popBackStack() },
            onPlaySong = { song, list -> viewModel.playSongFromList(song, list) },
            onPlayAll = { viewModel.playSongs(songs, 0, false) },
            onShuffle = { viewModel.playSongs(songs.shuffled(), 0, true) },
            onSongOverflow = { overflowSong = it }
          )
        }

        composable(Routes.PLAYLISTS) {
          PlaylistsScreen(
            state = state,
            onOpenSmartPlaylist = { type -> navController.navigate("smart_playlist/${type.name}") },
            onOpenCustomPlaylist = { id -> navController.navigate("custom_playlist/$id") },
            onCreatePlaylistClick = { showCreatePlaylistDialog = true },
            onDeletePlaylist = viewModel::deletePlaylist,
            onToggleGridMode = viewModel::setPlaylistGridMode,
            onChangeSort = viewModel::setPlaylistSort,
            onPlayPlaylist = { list -> viewModel.playSongs(list, 0, false) }
          )
        }

        composable(
          route = Routes.SMART_PLAYLIST,
          arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { entry ->
          val typeName = entry.arguments?.getString("type").orEmpty()
          val type = SmartPlaylistType.entries.firstOrNull { it.name == typeName } ?: SmartPlaylistType.FAVORITES
          val songs = state.songsForSmartPlaylist(type)
          PlaylistDetailScreen(
            title = type.title,
            songs = songs,
            isCustom = false,
            isPinned = false,
            state = state,
            onBack = { navController.popBackStack() },
            onPlaySong = { song, list -> viewModel.playSongFromList(song, list) },
            onPlayAll = { viewModel.playSongs(songs, 0, false) },
            onShuffle = { viewModel.playSongs(songs.shuffled(), 0, true) },
            onTogglePin = null,
            onRemoveSong = null,
            onSongOverflow = { overflowSong = it }
          )
        }

        composable(
          route = Routes.CUSTOM_PLAYLIST,
          arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
        ) { entry ->
          val plId = entry.arguments?.getLong("playlistId") ?: -1L
          val pl = state.customPlaylists.firstOrNull { it.id == plId }
          val songs = state.songsForCustomPlaylist(plId)
          PlaylistDetailScreen(
            title = pl?.name ?: "Playlist",
            songs = songs,
            isCustom = true,
            isPinned = pl?.isPinned == true,
            state = state,
            onBack = { navController.popBackStack() },
            onPlaySong = { song, list -> viewModel.playSongFromList(song, list) },
            onPlayAll = { viewModel.playSongs(songs, 0, false) },
            onShuffle = { viewModel.playSongs(songs.shuffled(), 0, true) },
            onTogglePin = { if (pl != null) viewModel.togglePinPlaylist(pl.id, pl.isPinned) },
            onRemoveSong = { songId -> viewModel.removeSongFromPlaylist(plId, songId) },
            onSongOverflow = { overflowSong = it }
          )
        }

        composable(Routes.FULL_PLAYER) {
          FullPlayerScreen(
            state = state,
            onBack = { navController.popBackStack() },
            onTogglePlayPause = viewModel::togglePlayPause,
            onNext = viewModel::next,
            onPrevious = viewModel::previous,
            onSeekTo = viewModel::seekTo,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onToggleFavorite = viewModel::toggleFavorite,
            onVolumeChange = viewModel::setVolumeFraction,
            onOpenQueue = { showQueueSheet = true },
            onOpenLyrics = { navController.navigate(Routes.LYRICS) },
            onOpenSleepTimer = { showSleepSheet = true },
            onOpenEqualizer = { navController.navigate(Routes.EQUALIZER) },
            onOpenOutputPicker = { showOutputSheet = true },
            onAddToPlaylist = { pendingAddSong = it },
            onShareSong = { viewModel.shareSong(context, it) },
            onOverflow = { overflowSong = it }
          )
        }

        composable(Routes.LYRICS) {
          LyricsScreen(
            state = state,
            onBack = { navController.popBackStack() },
            onTogglePlayPause = viewModel::togglePlayPause,
            onNext = viewModel::next,
            onPrevious = viewModel::previous,
            onSeekTo = viewModel::seekTo,
            onToggleShuffle = viewModel::toggleShuffle,
            onCycleRepeat = viewModel::cycleRepeatMode,
            onToggleFavorite = viewModel::toggleFavorite,
            onOpenQueue = { showQueueSheet = true },
            onOpenSleep = { showSleepSheet = true },
            onOpenEq = { navController.navigate(Routes.EQUALIZER) },
            onSaveLyrics = viewModel::saveLyrics,
            onImportLyricsUri = viewModel::importLyricsFromUri
          )
        }

        composable(Routes.EQUALIZER) {
          EqualizerScreen(
            state = state,
            onBack = { navController.popBackStack() },
            onToggleEnabled = viewModel::setEqEnabled,
            onSelectPreset = viewModel::selectEqPreset,
            onUpdateBand = viewModel::updateEqBand,
            onBassBoostChange = viewModel::setBassBoost,
            onVirtualizerChange = viewModel::setVirtualizer,
            onSelectReverb = viewModel::setReverb,
            onReset = viewModel::resetEq,
            onOpenSystemEq = { viewModel.openSystemEqualizer(context) },
            onTogglePlayPause = viewModel::togglePlayPause
          )
        }

        composable(Routes.SETTINGS) {
          SettingsScreen(
            state = state,
            onBack = { navController.popBackStack() },
            onOpenThemesColors = { navController.navigate(Routes.THEMES_COLORS) },
            onRescanMedia = viewModel::rescanLibrary,
            onExportBackup = viewModel::exportBackup,
            onImportBackup = viewModel::importBackup,
            onSetMinDuration = viewModel::setMinDurationSec,
            onSetGapless = viewModel::setGapless,
            onSetFadeOnPause = viewModel::setFadeOnPause,
            onSetReplayGain = viewModel::setReplayGain,
            onSetShowAlbumArt = viewModel::setShowAlbumArt,
            onToggleLiquidGlass = viewModel::setLiquidGlass
          )
        }

        composable(Routes.THEMES_COLORS) {
          ThemesColorsScreen(
            state = state,
            onBack = { navController.popBackStack() },
            onSelectTheme = viewModel::setTheme,
            onSelectBrightness = viewModel::setBrightnessMode,
            onToggleMaterialYou = viewModel::setMaterialYou,
            onToggleAmoled = viewModel::setExtraDarkAmoled,
            onToggleLiquidGlass = viewModel::setLiquidGlass
          )
        }
      }

      // Floating MiniPlayer + Bottom Nav chrome
      if (showChrome) {
        if (state.settings.liquidGlassEnabled && spec.isLight) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .height(if (showBottomNav) 186.dp else 112.dp)
              .background(
                Brush.verticalGradient(
                  colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.35f to spec.background.copy(alpha = 0.62f),
                    0.72f to spec.background.copy(alpha = 0.88f),
                    1.0f to spec.background.copy(alpha = 0.96f)
                  )
                )
              )
          )
        }
        Column(
          modifier = Modifier.align(Alignment.BottomCenter)
        ) {
          state.playback.currentSong?.let { current ->
            MiniPlayerBar(
              playback = state.playback,
              isFavorite = state.isFavorite(current.id),
              onClick = { navController.navigate(Routes.FULL_PLAYER) },
              onPlayPause = viewModel::togglePlayPause,
              onPrevious = viewModel::previous,
              onNext = viewModel::next,
              onToggleFavorite = { viewModel.toggleFavorite(current.id) }
            )
          }
          if (showBottomNav) {
            BeeBottomNavBar(
              currentTab = activeTab,
              onSelectTab = { tab ->
                navController.navigate(tab.route) {
                  popUpTo(Routes.HOME) { saveState = true }
                  launchSingleTop = true
                  restoreState = true
                }
              }
            )
          }
        }
      }
    }
  }

  // Modal Sheets & Dialogs
  if (showQueueSheet) {
    PlayingQueueSheet(
      queue = state.playback.queue,
      currentIndex = state.playback.currentIndex,
      isPlaying = state.playback.isPlaying,
      onDismiss = { showQueueSheet = false },
      onSelectIndex = { viewModel.jumpToQueueIndex(it) },
      onRemoveIndex = { viewModel.removeFromQueue(it) },
      onMoveItem = { from, to -> viewModel.moveQueueItem(from, to) }
    )
  }

  if (showSleepSheet) {
    SleepTimerSheet(
      remainingMs = state.playback.sleepTimerRemainingMs,
      sleepAfterTrack = state.playback.sleepAfterCurrentTrack,
      onSelectMinutes = viewModel::setSleepTimerMinutes,
      onToggleAfterTrack = viewModel::toggleSleepAfterTrack,
      onDismiss = { showSleepSheet = false }
    )
  }

  if (showOutputSheet) {
    AudioOutputSheet(onDismiss = { showOutputSheet = false })
  }

  if (showCreatePlaylistDialog) {
    CreatePlaylistDialog(
      onDismiss = { showCreatePlaylistDialog = false },
      onCreate = { name ->
        val seedSong = pendingAddSong?.let { listOf(it.id) } ?: emptyList()
        viewModel.createPlaylist(name, seedSong)
        pendingAddSong = null
      }
    )
  }

  pendingAddSong?.let { song ->
    AddToPlaylistSheet(
      song = song,
      playlists = state.customPlaylists,
      onAddToPlaylist = { plId -> viewModel.addSongToPlaylist(plId, song.id) },
      onCreateNew = { showCreatePlaylistDialog = true },
      onDismiss = { pendingAddSong = null }
    )
  }

  overflowSong?.let { song ->
    SongOverflowSheet(
      song = song,
      isFavorite = state.isFavorite(song.id),
      onPlayNext = { viewModel.playNext(song) },
      onAddToQueue = { viewModel.addToQueue(song) },
      onToggleFavorite = { viewModel.toggleFavorite(song.id) },
      onAddToPlaylist = { pendingAddSong = song },
      onShare = { ctx -> viewModel.shareSong(ctx, song) },
      onDismiss = { overflowSong = null }
    )
  }
}
