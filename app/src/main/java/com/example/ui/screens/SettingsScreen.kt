package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.BeeBrandMark
import com.example.ui.components.SlimSearchBar
import com.example.ui.theme.GlassAmbientBackdrop
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.beeSurface
import com.example.ui.viewmodel.BeeUiState

private data class SettingsEntry(
  val section: String,
  val key: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector
)

@Composable
fun SettingsScreen(
  state: BeeUiState,
  onBack: () -> Unit,
  onOpenThemesColors: () -> Unit,
  onRescanMedia: () -> Unit,
  onExportBackup: (android.net.Uri) -> Unit,
  onImportBackup: (android.net.Uri) -> Unit,
  onSetMinDuration: (Int) -> Unit,
  onSetGapless: (Boolean) -> Unit,
  onSetFadeOnPause: (Boolean) -> Unit,
  onSetReplayGain: (Boolean) -> Unit,
  onSetShowAlbumArt: (Boolean) -> Unit,
  onToggleLiquidGlass: (Boolean) -> Unit,
  modifier: Modifier = Modifier
) {
  val spec = LocalBeeThemeSpec.current
  val liquidGlass = LocalLiquidGlass.current
  var query by remember { mutableStateOf("") }
  var activeSubPanel by remember { mutableStateOf<String?>(null) }

  val backupExportLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.CreateDocument("application/json")
  ) { uri -> if (uri != null) onExportBackup(uri) }

  val backupImportLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.OpenDocument()
  ) { uri -> if (uri != null) onImportBackup(uri) }

  // STRICT Step 1 confirmation: NO "Now playing" row under LOOK & FEEL!
  val entries = remember {
    listOf(
      SettingsEntry("LOOK & FEEL", "themes", "Themes & Colors", "Change theme, accent color and highlight color", Icons.Outlined.Palette),
      SettingsEntry("LOOK & FEEL", "customization", "Customization", "Home tabs, details page", Icons.Outlined.Tune),
      SettingsEntry("CONTENT", "scan", "Scan media", "Rescan internal storage & folders for new songs", Icons.Outlined.Radar),
      SettingsEntry("CONTENT", "library", "Library", "Multiple artists, genres, filters, navigation", Icons.Outlined.LibraryMusic),
      SettingsEntry("CONTENT", "playlists", "Playlists", "Duration, import and export", Icons.Outlined.QueueMusic),
      SettingsEntry("CONTENT", "images", "Images", "Album art caching, metadata", Icons.Outlined.Image),
      SettingsEntry("PLAYBACK", "audio", "Audio", "Fade audio, replay gain, gapless playback", Icons.Outlined.GraphicEq),
      SettingsEntry("APP", "backup", "Backup & restore", "Save playlists, settings and history to a file", Icons.Outlined.CloudUpload),
      SettingsEntry("APP", "about", "About", "App version, licenses and credits", Icons.Outlined.Info)
    )
  }

  val filtered = remember(query) {
    if (query.isBlank()) entries
    else {
      val q = query.trim().lowercase()
      entries.filter { it.title.lowercase().contains(q) || it.subtitle.lowercase().contains(q) }
    }
  }
  val grouped = remember(filtered) { filtered.groupBy { it.section } }

  if (activeSubPanel != null) {
    SettingsDetailSubScreen(
      panelKey = activeSubPanel!!,
      state = state,
      onBack = { activeSubPanel = null },
      onRescanMedia = onRescanMedia,
      onExport = { backupExportLauncher.launch("bee_music_backup.json") },
      onImport = { backupImportLauncher.launch(arrayOf("application/json", "*/*")) },
      onSetMinDuration = onSetMinDuration,
      onSetGapless = onSetGapless,
      onSetFadeOnPause = onSetFadeOnPause,
      onSetReplayGain = onSetReplayGain,
      onSetShowAlbumArt = onSetShowAlbumArt
    )
    return
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(spec.background)
  ) {
    GlassAmbientBackdrop(spec = spec, liquidGlass = liquidGlass, modifier = Modifier.fillMaxSize())
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = spec.ink)
          }
          Spacer(Modifier.width(4.dp))
          Text("Settings", style = MaterialTheme.typography.displaySmall, color = spec.ink)
        }
        Spacer(Modifier.height(10.dp))
        SlimSearchBar(
          query = query,
          onQueryChange = { query = it },
          placeholder = "Find a setting",
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(14.dp))

        // Direct persistent Liquid Glass toggle in Settings (DataStore backed)
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .beeSurface(
              spec = spec,
              liquidGlass = liquidGlass,
              shape = RoundedCornerShape(22.dp),
              solidColor = spec.surface
            )
            .clickable { onToggleLiquidGlass(!state.settings.liquidGlassEnabled) }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("settings_liquid_glass_row"),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(if (liquidGlass) spec.primary.copy(alpha = 0.22f) else spec.surfaceAlt),
            contentAlignment = Alignment.Center
          ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = if (liquidGlass) spec.primary else spec.ink, modifier = Modifier.size(20.dp))
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text("Liquid Glass", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = spec.ink)
            Text("Frosted translucent surfaces & specular borders", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
          }
          Switch(
            checked = state.settings.liquidGlassEnabled,
            onCheckedChange = onToggleLiquidGlass,
            modifier = Modifier.testTag("settings_liquid_glass_switch")
          )
        }
        Spacer(Modifier.height(12.dp))
      }

      grouped.forEach { (sectionTitle, sectionItems) ->
        item {
          Text(
            text = sectionTitle,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = spec.mutedInk,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp, top = 6.dp)
          )
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .beeSurface(
                spec = spec,
                liquidGlass = liquidGlass,
                shape = RoundedCornerShape(22.dp),
                solidColor = spec.surface
              )
          ) {
          sectionItems.forEachIndexed { idx, entry ->
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clickable {
                  when (entry.key) {
                    "themes" -> onOpenThemesColors()
                    "scan" -> onRescanMedia()
                    else -> activeSubPanel = entry.key
                  }
                }
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .testTag("settings_row_${entry.key}"),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(40.dp)
                  .clip(RoundedCornerShape(12.dp))
                  .background(spec.surfaceAlt),
                contentAlignment = Alignment.Center
              ) {
                Icon(entry.icon, contentDescription = null, tint = spec.ink, modifier = Modifier.size(20.dp))
              }
              Spacer(Modifier.width(14.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(entry.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = spec.ink)
                Text(entry.subtitle, style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
              }
              Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = spec.mutedInk, modifier = Modifier.size(20.dp))
            }
            if (idx < sectionItems.lastIndex) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(start = 68.dp, end = 14.dp)
                  .height(0.8.dp)
                  .background(spec.border)
              )
            }
          }
        }
        Spacer(Modifier.height(14.dp))
      }
    }

      item { Spacer(Modifier.height(120.dp)) }
    }
  }
}

@Composable
private fun SettingsDetailSubScreen(
  panelKey: String,
  state: BeeUiState,
  onBack: () -> Unit,
  onRescanMedia: () -> Unit,
  onExport: () -> Unit,
  onImport: () -> Unit,
  onSetMinDuration: (Int) -> Unit,
  onSetGapless: (Boolean) -> Unit,
  onSetFadeOnPause: (Boolean) -> Unit,
  onSetReplayGain: (Boolean) -> Unit,
  onSetShowAlbumArt: (Boolean) -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  val title = when (panelKey) {
    "customization" -> "Customization"
    "library" -> "Library"
    "playlists" -> "Playlists"
    "images" -> "Images"
    "audio" -> "Audio"
    "backup" -> "Backup & restore"
    else -> "About"
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(spec.background)
      .statusBarsPadding()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = spec.ink)
      }
      Spacer(Modifier.width(4.dp))
      Text(title, style = MaterialTheme.typography.headlineSmall, color = spec.ink)
    }

    when (panelKey) {
      "audio" -> {
        SettingSwitchCard("Gapless playback", "Transition smoothly between tracks", state.settings.gaplessPlayback, onSetGapless)
        SettingSwitchCard("Fade on pause / play", "Soft volume ramp when pausing or resuming", state.settings.fadeOnPause, onSetFadeOnPause)
        SettingSwitchCard("ReplayGain preference", "Normalize relative loudness where tags exist", state.settings.replayGainEnabled, onSetReplayGain)
      }
      "library", "customization", "playlists" -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(spec.surface)
            .border(1.dp, spec.border, RoundedCornerShape(20.dp))
            .padding(16.dp)
        ) {
          Text("Minimum track duration: ${state.settings.minDurationSec}s", style = MaterialTheme.typography.titleSmall, color = spec.ink)
          Text("Skip short notifications and ringtones while scanning.", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
          Slider(
            value = state.settings.minDurationSec.toFloat(),
            onValueChange = { onSetMinDuration(it.toInt()) },
            valueRange = 0f..120f
          )
        }
        Button(
          onClick = onRescanMedia,
          colors = ButtonDefaults.buttonColors(containerColor = spec.primary, contentColor = spec.onPrimary),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
          Text(if (state.isScanning) "Scanning..." else "Rescan storage now")
        }
      }
      "images" -> {
        SettingSwitchCard("Show embedded album art", "Display artwork on cards, lists, and players", state.settings.showAlbumArt, onSetShowAlbumArt)
      }
      "backup" -> {
        Text("Export playlists, favorites, play history, and saved lyrics to a local JSON file.", style = MaterialTheme.typography.bodyMedium, color = spec.mutedInk)
        Button(
          onClick = onExport,
          colors = ButtonDefaults.buttonColors(containerColor = spec.primary, contentColor = spec.onPrimary),
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
          Icon(Icons.Outlined.CloudUpload, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("Export backup JSON")
        }
        OutlinedButton(
          onClick = onImport,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
          Icon(Icons.Outlined.Restore, contentDescription = null, tint = spec.ink)
          Spacer(Modifier.width(8.dp))
          Text("Restore from JSON", color = spec.ink)
        }
      }
      else -> {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(spec.surface)
            .border(1.dp, spec.border, RoundedCornerShape(22.dp))
            .padding(24.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          BeeBrandMark(size = 76.dp)
          Spacer(Modifier.height(14.dp))
          Text("Bee Music", style = MaterialTheme.typography.headlineSmall, color = spec.ink)
          Text("Version 1.0 • com.bee.music", style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
          Spacer(Modifier.height(10.dp))
          Text(
            "Offline-first Android music player built with Jetpack Compose, Media3 ExoPlayer, Room, DataStore, and Coil.",
            style = MaterialTheme.typography.bodyMedium,
            color = spec.mutedInk
          )
        }
      }
    }
  }
}

@Composable
private fun SettingSwitchCard(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit
) {
  val spec = LocalBeeThemeSpec.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .background(spec.surface)
      .border(1.dp, spec.border, RoundedCornerShape(20.dp))
      .padding(horizontal = 16.dp, vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, color = spec.ink)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = spec.mutedInk)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
