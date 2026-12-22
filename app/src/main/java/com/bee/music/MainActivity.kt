package com.bee.music

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.bee.music.data.FolderGroup
import com.bee.music.ui.BeeMusicViewModel
import com.bee.music.ui.components.MiniPlayerBar
import com.bee.music.ui.screens.FoldersScreen
import com.bee.music.ui.screens.FullPlayerScreen
import com.bee.music.ui.screens.HomeScreen
import com.bee.music.ui.screens.PlaylistsScreen
import com.bee.music.ui.screens.SettingsScreen
import com.bee.music.ui.screens.SongListDetailScreen
import com.bee.music.ui.screens.SongsScreen
import com.bee.music.ui.screens.ThemesColorsScreen
import com.bee.music.ui.theme.BeeMusicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BeeMusicApp()
        }
    }
}

@Composable
fun BeeMusicApp(viewModel: BeeMusicViewModel = viewModel()) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val songs by viewModel.songs.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val positionMs by viewModel.positionMs.collectAsState()
    val durationMs by viewModel.durationMs.collectAsState()
    val isShuffle by viewModel.isShuffle.collectAsState()
    val isRepeat by viewModel.isRepeat.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val playCounts by viewModel.playCounts.collectAsState()
    val recentlyPlayedIds by viewModel.recentlyPlayedIds.collectAsState()
    val customPlaylists by viewModel.customPlaylists.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var selectedFolder by remember { mutableStateOf<FolderGroup?>(null) }
    var selectedPlaylistKey by remember { mutableStateOf("favorites") }

    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.scanLibrary()
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
            viewModel.scanLibrary()
        } else {
            permissionLauncher.launch(permission)
        }
    }

    BeeMusicTheme(
        selectedTheme = settings.selectedTheme,
        brightnessMode = settings.brightnessMode,
        useMaterialYou = settings.useMaterialYou,
        useExtraDark = settings.useExtraDark,
        useLiquidGlass = settings.useLiquidGlass
    ) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: "home"
        val showBottomNav = currentRoute in listOf("home", "songs", "folders", "playlists")
        val showMiniPlayer = currentSong != null && currentRoute != "player"

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            bottomBar = {
                Column {
                    if (showMiniPlayer) {
                        currentSong?.let { song ->
                            MiniPlayerBar(
                                song = song,
                                isPlaying = isPlaying,
                                onPlayPause = { viewModel.togglePlayPause() },
                                onNext = { viewModel.skipNext() },
                                onClick = { navController.navigate("player") }
                            )
                        }
                    }
                    if (showBottomNav) {
                        val navContainerColor = if (settings.useLiquidGlass) {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                        val itemColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        NavigationBar(containerColor = navContainerColor) {
                            NavigationBarItem(selected = currentRoute == "home", onClick = { navController.navigate("home") { launchSingleTop = true } }, icon = { Icon(Icons.Rounded.Home, null) }, label = { Text("Home") }, colors = itemColors)
                            NavigationBarItem(selected = currentRoute == "songs", onClick = { navController.navigate("songs") { launchSingleTop = true } }, icon = { Icon(Icons.Rounded.MusicNote, null) }, label = { Text("Songs") }, colors = itemColors)
                            NavigationBarItem(selected = currentRoute == "folders", onClick = { navController.navigate("folders") { launchSingleTop = true } }, icon = { Icon(Icons.Rounded.Folder, null) }, label = { Text("Folders") }, colors = itemColors)
                            NavigationBarItem(selected = currentRoute == "playlists", onClick = { navController.navigate("playlists") { launchSingleTop = true } }, icon = { Icon(Icons.Rounded.QueueMusic, null) }, label = { Text("Playlists") }, colors = itemColors)
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(navController = navController, startDestination = "home", modifier = Modifier.padding(innerPadding)) {
                composable("home") {
                    HomeScreen(
                        songs = songs,
                        folders = folders,
                        searchQuery = searchQuery,
                        onSearchChange = { viewModel.updateSearch(it) },
                        onShuffleAll = { viewModel.shuffleAll() },
                        onOpenMostPlayed = { navController.navigate("most_played") },
                        onOpenHistory = { navController.navigate("history") },
                        onOpenFolder = { folder ->
                            selectedFolder = folder
                            navController.navigate("folder_detail")
                        },
                        onPlaySong = { viewModel.playSong(it) },
                        onOpenSettings = { navController.navigate("settings") },
                        onOpenEqualizer = { viewModel.openSystemEqualizer(context) }
                    )
                }
                composable("songs") {
                    SongsScreen(songs = songs, onPlaySong = { viewModel.playSong(it) })
                }
                composable("folders") {
                    FoldersScreen(
                        folders = folders,
                        onOpenFolder = { folder ->
                            selectedFolder = folder
                            navController.navigate("folder_detail")
                        }
                    )
                }
                composable("folder_detail") {
                    val folder = selectedFolder
                    SongListDetailScreen(
                        title = folder?.name ?: "Folder",
                        songs = if (folder != null) viewModel.getSongsInFolder(folder.path) else emptyList(),
                        emptyMessage = "No songs in this folder.",
                        onBack = { navController.popBackStack() },
                        onPlaySong = { viewModel.playSong(it) }
                    )
                }
                composable("most_played") {
                    SongListDetailScreen(
                        title = "Most Played",
                        songs = viewModel.getMostPlayedSongs(),
                        emptyMessage = "Play some songs to see your Most Played list.",
                        onBack = { navController.popBackStack() },
                        onPlaySong = { viewModel.playSong(it) }
                    )
                }
                composable("history") {
                    SongListDetailScreen(
                        title = "History (Recently Added)",
                        songs = viewModel.getRecentlyAddedSongs(),
                        emptyMessage = "No recently added songs found.",
                        onBack = { navController.popBackStack() },
                        onPlaySong = { viewModel.playSong(it) }
                    )
                }
                composable("playlists") {
                    PlaylistsScreen(
                        favoritesCount = favorites.size,
                        recentCount = recentlyPlayedIds.size,
                        lastAddedCount = songs.size,
                        mostPlayedCount = playCounts.values.count { it > 0 },
                        customPlaylists = customPlaylists,
                        onOpenPlaylist = { key ->
                            selectedPlaylistKey = key
                            navController.navigate("playlist_detail")
                        },
                        onCreatePlaylist = { name -> viewModel.createPlaylist(name) }
                    )
                }
                composable("playlist_detail") {
                    val (title, list, emptyMsg) = when {
                        selectedPlaylistKey == "favorites" -> Triple("Favorites", viewModel.getFavoriteSongs(), "Tap the heart icon on the player to add favorites.")
                        selectedPlaylistKey == "recently_played" -> Triple("Recently Played", viewModel.getRecentlyPlayedSongs(), "No recently played songs yet.")
                        selectedPlaylistKey == "last_added" -> Triple("Last Added", viewModel.getRecentlyAddedSongs(), "No songs found.")
                        selectedPlaylistKey == "most_played" -> Triple("Most Played", viewModel.getMostPlayedSongs(), "Play songs to populate Most Played.")
                        selectedPlaylistKey.startsWith("custom:") -> {
                            val name = selectedPlaylistKey.removePrefix("custom:")
                            Triple(name, viewModel.getSongsInCustomPlaylist(name), "No songs in $name yet.")
                        }
                        else -> Triple("Playlist", emptyList(), "Empty playlist.")
                    }
                    SongListDetailScreen(
                        title = title,
                        songs = list,
                        emptyMessage = emptyMsg,
                        onBack = { navController.popBackStack() },
                        onPlaySong = { viewModel.playSong(it) }
                    )
                }
                composable("player") {
                    currentSong?.let { song ->
                        FullPlayerScreen(
                            song = song,
                            isPlaying = isPlaying,
                            positionMs = positionMs,
                            durationMs = durationMs,
                            isShuffle = isShuffle,
                            isRepeat = isRepeat,
                            isFavorite = song.id in favorites,
                            onSeek = { viewModel.seekTo(it) },
                            onPlayPause = { viewModel.togglePlayPause() },
                            onNext = { viewModel.skipNext() },
                            onPrevious = { viewModel.skipPrevious() },
                            onToggleShuffle = { viewModel.toggleShuffle() },
                            onToggleRepeat = { viewModel.toggleRepeat() },
                            onToggleFavorite = { viewModel.toggleFavorite(song.id) },
                            onOpenEqualizer = { viewModel.openSystemEqualizer(context) },
                            onCollapse = { navController.popBackStack() }
                        )
                    }
                }
                composable("settings") {
                    SettingsScreen(
                        onBack = { navController.popBackStack() },
                        onOpenThemes = { navController.navigate("themes") },
                        onScanMedia = {
                            viewModel.scanLibrary()
                            Toast.makeText(context, "Scanning media...", Toast.LENGTH_SHORT).show()
                        },
                        onOpenEqualizer = { viewModel.openSystemEqualizer(context) }
                    )
                }
                composable("themes") {
                    ThemesColorsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onSelectTheme = { viewModel.setTheme(it) },
                        onSelectBrightness = { viewModel.setBrightness(it) },
                        onToggleMaterialYou = { viewModel.setMaterialYou(it) },
                        onToggleExtraDark = { viewModel.setExtraDark(it) },
                        onToggleLiquidGlass = { viewModel.setLiquidGlass(it) }
                    )
                }
            }
        }
    }
}
