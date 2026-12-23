
package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.model.AppThemeId
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.beeSurface

@Composable
fun AlbumArtwork(
    model: Any?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    placeholderBg: Color = LocalBeeThemeSpec.current.surfaceAlt,
    placeholderTint: Color = LocalBeeThemeSpec.current.primary
) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(placeholderBg),
        contentAlignment = Alignment.Center
    ) {
        SubcomposeAsyncImage(
            model = model,
            contentDescription = stringResource(R.string.cd_album_art),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(placeholderBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = placeholderTint.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxSize(0.46f)
                    )
                }
            },
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(placeholderBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = placeholderTint.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxSize(0.4f)
                    )
                }
            }
        )
    }
}

@Composable
fun BeeBrandMark(size: Dp = 36.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_bee_logo_source),
        contentDescription = stringResource(R.string.app_name),
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
    )
}

@Composable
fun TwoToneTitleText(
    title: String,
    primaryColor: Color,
    accentColor: Color,
    useTwoTone: Boolean,
    modifier: Modifier = Modifier,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.titleLarge,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Start
) {
    if (!useTwoTone || !title.contains(" ")) {
        Text(
            text = title,
            color = primaryColor,
            style = style,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            modifier = modifier
        )
        return
    }

    val splitIdx = title.lastIndexOf(' ')
    val firstPart = title.substring(0, splitIdx + 1)
    val lastWord = title.substring(splitIdx + 1)

    val annotated = buildAnnotatedString {
        withStyle(SpanStyle(color = primaryColor)) {
            append(firstPart)
        }
        withStyle(SpanStyle(color = accentColor)) {
            append(lastWord)
        }
    }

    Text(
        text = annotated,
        style = style,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        modifier = modifier
    )
}

@Composable
fun SlimSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape
) {
    val spec = LocalBeeThemeSpec.current
    val glass = LocalLiquidGlass.current

    Row(
        modifier = modifier
            .height(48.dp)
            .beeSurface(
                spec = spec,
                liquidGlass = glass,
                shape = shape,
                solidColor = if (spec.isLight) Color.White else spec.surface,
                lightAlpha = 0.72f,
                darkAlpha = 0.14f
            )
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = stringResource(R.string.cd_search),
            tint = spec.mutedInk,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(10.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = spec.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = spec.ink
                ),
                cursorBrush = SolidColor(spec.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }

        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("search_clear_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.cd_clear_search),
                    tint = spec.mutedInk,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun AnimatedEqBars(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "eqBars")

    val b1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            tween(420, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "bar1"
    )

    val b2 by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(
            tween(520, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "bar2"
    )

    val b3 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            tween(380, easing = LinearEasing),
            RepeatMode.Reverse
        ),
        label = "bar3"
    )

    val heights = if (isPlaying) {
        listOf(b1, b2, b3)
    } else {
        listOf(0.35f, 0.65f, 0.45f)
    }

    Row(
        modifier = modifier.height(18.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        heights.forEach { frac ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height((18f * frac).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun MiniInlineWaveform(
    color: Color,
    progress: Float,
    modifier: Modifier = Modifier,
    bars: Int = 20
) {
    Canvas(modifier = modifier.height(20.dp)) {
        val heights = floatArrayOf(
            0.28f, 0.45f, 0.72f, 0.42f, 0.88f,
            0.56f, 1.0f, 0.62f, 0.82f, 0.38f,
            0.75f, 0.94f, 0.52f, 0.68f, 0.40f,
            0.86f, 0.48f, 0.64f, 0.36f, 0.24f
        )

        val count = bars.coerceAtLeast(4)
        val step = size.width / count.toFloat()
        val barW = (step * 0.46f).coerceAtLeast(1.8.dp.toPx())
        val cy = size.height / 2f

        for (i in 0 until count) {
            val frac = heights[i % heights.size]
            val bh = (size.height * frac).coerceAtLeast(3.dp.toPx())
            val active = (i.toFloat() / count.toFloat()) <= progress

            drawRoundRect(
                color = if (active) color else color.copy(alpha = 0.35f),
                topLeft = androidx.compose.ui.geometry.Offset(
                    i * step + (step - barW) / 2f,
                    cy - bh / 2f
                ),
                size = androidx.compose.ui.geometry.Size(barW, bh),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                    barW / 2f,
                    barW / 2f
                )
            )
        }
    }
}

@Composable
fun EmptyLibraryCard(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val spec = LocalBeeThemeSpec.current
    val glass = LocalLiquidGlass.current
    val cardShape = RoundedCornerShape(24.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .beeSurface(
                spec = spec,
                liquidGlass = glass,
                shape = cardShape,
                solidColor = spec.surface,
                lightAlpha = 0.76f,
                darkAlpha = 0.16f
            )
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(spec.secondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (spec.id == AppThemeId.NEON_LIME) {
                    spec.ink
                } else {
                    spec.primary
                },
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = spec.ink,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(6.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = spec.mutedInk,
            textAlign = TextAlign.Center
        )

        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))

            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = spec.primary,
                    contentColor = spec.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("empty_state_action_button")
            ) {
                Text(
                    text = actionLabel,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    SONGS("songs", "Songs", Icons.Rounded.MusicNote, Icons.Outlined.MusicNote),
    FOLDERS("folders", "Folders", Icons.Rounded.Folder, Icons.Outlined.Folder),
    PLAYLISTS(
        "playlists",
        "Playlists",
        Icons.Rounded.QueueMusic,
        Icons.Outlined.LibraryMusic
    )
}

@Composable
fun BeeBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalBeeThemeSpec.current
    val liquidGlass = LocalLiquidGlass.current

    val solidBg = if (
        spec.id == AppThemeId.DYNAMIC && !spec.isLight
    ) {
        spec.background
    } else {
        spec.surface
    }

    if (liquidGlass) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .beeSurface(
                        spec = spec,
                        liquidGlass = true,
                        shape = CircleShape,
                        solidColor = solidBg,
                        lightAlpha = 0.72f,
                        darkAlpha = 0.16f
                    )
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == currentTab

                    val pillColor = when {
                        !selected -> Color.Transparent
                        spec.id == AppThemeId.DYNAMIC ->
                            spec.primary.copy(alpha = 0.28f)
                        spec.id == AppThemeId.NEON_LIME ->
                            spec.primary.copy(alpha = 0.85f)
                        spec.id == AppThemeId.MINIMAL_WHITE ->
                            spec.ink.copy(alpha = 0.10f)
                        spec.id == AppThemeId.WARM_TERRACOTTA ->
                            spec.primary.copy(alpha = 0.20f)
                        spec.id == AppThemeId.TEAL_YELLOW ->
                            spec.primary.copy(alpha = 0.18f)
                        spec.id == AppThemeId.NAVY_CORAL ->
                            spec.accent.copy(alpha = 0.22f)
                        else -> spec.primary.copy(alpha = 0.20f)
                    }

                    val activeTint = when (spec.id) {
                        AppThemeId.NEON_LIME -> spec.ink
                        AppThemeId.WARM_TERRACOTTA -> spec.primary
                        AppThemeId.MINIMAL_WHITE -> spec.ink
                        AppThemeId.TEAL_YELLOW -> spec.primary
                        AppThemeId.NAVY_CORAL -> spec.accent
                        else -> if (spec.isLight) {
                            spec.primary
                        } else {
                            Color(0xFF7BE8B8)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable { onSelectTab(tab) }
                            .testTag("nav_tab_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) {
                                tab.selectedIcon
                            } else {
                                tab.unselectedIcon
                            },
                            contentDescription = tab.label,
                            tint = if (selected) activeTint else spec.mutedInk,
                            modifier = Modifier.size(21.dp)
                        )

                        Spacer(Modifier.height(1.dp))

                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = DisplayFontFamily,
                                fontWeight = if (selected) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                }
                            ),
                            color = if (selected) activeTint else spec.mutedInk,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(solidBg)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.8.dp)
                .background(spec.border.copy(alpha = 0.7f))
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val selected = tab == currentTab

                val pillColor = when {
                    !selected -> Color.Transparent
                    spec.id == AppThemeId.NEON_LIME ->
                        spec.primary.copy(alpha = 0.35f)
                    spec.id == AppThemeId.WARM_TERRACOTTA ->
                        spec.primary
                    spec.id == AppThemeId.DYNAMIC ->
                        spec.primary.copy(alpha = 0.16f)
                    else -> Color.Transparent
                }

                val activeTint = when (spec.id) {
                    AppThemeId.WARM_TERRACOTTA -> Color.White
                    AppThemeId.NEON_LIME -> spec.ink
                    else -> spec.primary
                }

                val activeLabelColor = when (spec.id) {
                    AppThemeId.NEON_LIME -> spec.ink
                    AppThemeId.WARM_TERRACOTTA -> spec.primary
                    else -> spec.primary
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectTab(tab) }
                        .testTag("nav_tab_${tab.route}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(pillColor)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (selected) {
                                tab.selectedIcon
                            } else {
                                tab.unselectedIcon
                            },
                            contentDescription = tab.label,
                            tint = if (selected) activeTint else spec.mutedInk,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(Modifier.height(2.dp))

                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) {
                                FontWeight.Bold
                            } else {
                                FontWeight.Medium
                            }
                        ),
                        color = if (selected) {
                            activeLabelColor
                        } else {
                            spec.mutedInk
                        },
                        maxLines = 1
                    )

                    if (
                        selected &&
                        (
                            spec.id == AppThemeId.TEAL_YELLOW ||
                            spec.id == AppThemeId.NAVY_CORAL
                        )
                    ) {
                        Spacer(Modifier.height(2.dp))

                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(spec.accent)
                        )
                    }
                }
            }
        }
    }
}
