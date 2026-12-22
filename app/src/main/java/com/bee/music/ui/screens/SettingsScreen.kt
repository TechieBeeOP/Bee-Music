package com.bee.music.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bee.music.ui.components.liquidGlass

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenThemes: () -> Unit,
    onScanMedia: () -> Unit
) {
    var query by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Find a setting") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        }

        // LOOK & FEEL (Now playing intentionally removed)
        item {
            SettingsSectionLabel("LOOK & FEEL")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = "Themes & Colors",
                    subtitle = "Change theme, Liquid Glass, accent & highlight",
                    onClick = onOpenThemes
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                SettingsRow(
                    icon = Icons.Rounded.Tune,
                    title = "Customization",
                    subtitle = "Home tabs, details page",
                    onClick = {}
                )
            }
        }

        // CONTENT
        item {
            SettingsSectionLabel("CONTENT")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Radar,
                    title = "Scan media",
                    subtitle = "Rescan internal storage & folders for new songs",
                    onClick = onScanMedia
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                SettingsRow(
                    icon = Icons.Rounded.Category,
                    title = "Library",
                    subtitle = "Multiple artists, genres, filters, navigation",
                    onClick = {}
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                SettingsRow(
                    icon = Icons.Rounded.QueueMusic,
                    title = "Playlists",
                    subtitle = "Duration, import and export",
                    onClick = {}
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                SettingsRow(
                    icon = Icons.Rounded.Image,
                    title = "Images",
                    subtitle = "Album art caching, metadata",
                    onClick = {}
                )
            }
        }

        // PLAYBACK
        item {
            SettingsSectionLabel("PLAYBACK")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.GraphicEq,
                    title = "Audio",
                    subtitle = "Fade audio, replay gain, gapless playback",
                    onClick = {}
                )
            }
        }

        // APP
        item {
            SettingsSectionLabel("APP")
            SettingsCard {
                SettingsRow(
                    icon = Icons.Rounded.Backup,
                    title = "Backup & restore",
                    subtitle = "Save playlists, settings and history to a file",
                    onClick = {}
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = "About",
                    subtitle = "App version 1.1.0, Bee Music",
                    onClick = {}
                )
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlass(shape = RoundedCornerShape(20.dp))
    ) {
        Column(content = { content() })
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
