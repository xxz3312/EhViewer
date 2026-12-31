package com.hippo.ehviewer.ui.settings

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ehviewer.core.i18n.R
import com.ehviewer.core.ui.icons.EhIcons
import com.ehviewer.core.ui.icons.filled.SadPanda
import com.hippo.ehviewer.ui.Screen
import com.hippo.ehviewer.ui.SettingsBottomNavigation
import com.hippo.ehviewer.ui.destinations.AboutScreenDestination
import com.hippo.ehviewer.ui.destinations.AdvancedScreenDestination
import com.hippo.ehviewer.ui.destinations.DownloadScreenDestination
import com.hippo.ehviewer.ui.destinations.EhScreenDestination
import com.hippo.ehviewer.ui.destinations.PrivacyScreenDestination
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.navigation.DestinationsNavigator
import com.ramcosta.composedestinations.spec.DirectionDestinationSpec

private enum class SettingsCategory(
    val icon: ImageVector,
    val title: Int,
    val destination: DirectionDestinationSpec,
) {
    EH(EhIcons.Default.SadPanda, R.string.settings_eh, EhScreenDestination),
    DOWNLOAD(Icons.Default.Download, R.string.settings_download, DownloadScreenDestination),
    PRIVACY(Icons.Default.Security, R.string.settings_privacy, PrivacyScreenDestination),
    ADVANCED(Icons.Default.Adb, R.string.settings_advanced, AdvancedScreenDestination),
    ABOUT(Icons.Default.Info, R.string.settings_about, AboutScreenDestination),
}

private fun Modifier.settingsArtwork(artwork: Painter, reservedHeight: Dp = 0.dp) = drawWithCache {
    val intrinsic = artwork.intrinsicSize
    if (intrinsic == Size.Unspecified || intrinsic.width <= 0f || intrinsic.height <= 0f) {
        onDrawBehind {}
    } else {
        val horizontalSpace = (size.width - 32.dp.toPx()).coerceAtLeast(0f)
        val verticalSpace = minOf(size.height * 0.48f, size.height - reservedHeight.toPx())
            .minus(8.dp.toPx()).coerceAtLeast(0f)
        val scale = minOf(
            horizontalSpace.coerceAtMost(420.dp.toPx()) / intrinsic.width,
            verticalSpace / intrinsic.height,
        )
        val drawnSize = Size(intrinsic.width * scale, intrinsic.height * scale)
        val left = (size.width - drawnSize.width) / 2f
        val top = (size.height - drawnSize.height - 8.dp.toPx()).coerceAtLeast(0f)
        onDrawBehind {
            if (drawnSize.width > 0f && drawnSize.height > 0f) {
                translate(left = left, top = top) {
                    with(artwork) { draw(size = drawnSize) }
                }
            }
        }
    }
}

@Destination<RootGraph>
@Composable
fun AnimatedVisibilityScope.SettingsScreen(navigator: DestinationsNavigator) = Screen(navigator) {
    val artwork = painterResource(com.hippo.ehviewer.R.drawable.sadpanda_low_poly)
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val categoryStates = rememberSaveableStateHolder()
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(text = stringResource(id = R.string.settings)) })
        },
        bottomBar = { SettingsBottomNavigation() },
    ) { paddingValues ->
        BoxWithConstraints(
            Modifier.padding(paddingValues).consumeWindowInsets(paddingValues).fillMaxSize(),
        ) {
            // Measure the destination itself, excluding the persistent primary navigation rail.
            if (maxWidth >= 640.dp && maxHeight >= 340.dp) {
                val categoryWidth = (maxWidth * 0.32f).coerceIn(216.dp, 320.dp)
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        Modifier.width(categoryWidth).fillMaxHeight()
                            .settingsArtwork(artwork, reservedHeight = 336.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        SettingsCategory.entries.forEachIndexed { index, category ->
                            val selected = index == selectedIndex
                            Surface(
                                selected = selected,
                                onClick = { selectedIndex = index },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(28.dp),
                                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                                contentColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                            ) {
                                Row(
                                    Modifier.heightIn(min = 56.dp).padding(horizontal = 18.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(category.icon, contentDescription = null)
                                    Text(
                                        stringResource(category.title),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                    VerticalDivider(Modifier.fillMaxHeight(), color = MaterialTheme.colorScheme.outlineVariant)
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Text(
                            text = stringResource(SettingsCategory.entries[selectedIndex].title),
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        )
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            categoryStates.SaveableStateProvider(selectedIndex) {
                                when (SettingsCategory.entries[selectedIndex]) {
                                    SettingsCategory.EH -> EhSettingsPane(embedded = true)
                                    SettingsCategory.DOWNLOAD -> DownloadSettingsPane(embedded = true)
                                    SettingsCategory.PRIVACY -> PrivacySettingsPane(embedded = true)
                                    SettingsCategory.ADVANCED -> AdvancedSettingsPane(embedded = true)
                                    SettingsCategory.ABOUT -> AboutSettingsPane(embedded = true)
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().settingsArtwork(artwork)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    SettingsCategory.entries.forEachIndexed { index, category ->
                        PreferenceHeader(
                            icon = category.icon,
                            title = category.title,
                            childRoute = category.destination,
                            shape = when (index) {
                                0 -> RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
                                SettingsCategory.entries.lastIndex -> RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 28.dp, bottomEnd = 28.dp)
                                else -> RoundedCornerShape(6.dp)
                            },
                            navigator = navigator,
                        )
                    }
                }
            }
        }
    }
}
