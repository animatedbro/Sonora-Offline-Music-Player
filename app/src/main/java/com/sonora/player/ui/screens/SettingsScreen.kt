package com.sonora.player.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.offset
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sonora.player.data.preferences.AppSkin
import com.sonora.player.data.preferences.ArtworkCornerStyle
import com.sonora.player.data.preferences.ArtworkMotionStyle
import com.sonora.player.data.preferences.HoldToBrowseStyle
import com.sonora.player.data.preferences.NowPlayingStyle
import com.sonora.player.data.preferences.BackgroundAtmosphere
import com.sonora.player.data.preferences.BottomNavStyle
import com.sonora.player.data.preferences.GridCardFrameStyle
import com.sonora.player.data.preferences.HomeHeaderStyle
import com.sonora.player.data.preferences.IconographyStyle
import com.sonora.player.data.preferences.MiniPlayerArch
import com.sonora.player.data.preferences.NowPlayingButtonStyle
import com.sonora.player.data.preferences.ProgressBarStyle
import com.sonora.player.data.preferences.ScreenTransitionStyle
import com.sonora.player.data.preferences.SongRowStyle
import com.sonora.player.data.preferences.VisualizerStyle
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.theme.AppColorScheme
import com.sonora.player.ui.theme.AppFontStyle
import com.sonora.player.ui.theme.ThemeMode
import java.time.LocalDate

private enum class SettingsFolder(val title: String, val subtitle: String) {
    HUB("Settings", "Customize every detail"),
    PERSONALIZATION("Personalization", "Themes, player styles, progress bars & motion"),
    LIBRARY_PLAYBACK("Library & Playback", "Rescan, pack opening, crossfade & ReplayGain"),
    QUALITY_OF_LIFE("Quality of Life", "10+ helpful everyday listening & UI conveniences"),
    CURATION_DATA("Curation & Data", "Hidden tracks, genre merges & local backups"),
    WRAPPED("Wrapped", "Preview & replay your annual music stories"),
    EXPERIMENTAL("Experimental", "PlayerUI loading tweaks, blur & shuffle flags")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SonoraMainViewModel,
    onBack: () -> Unit,
    onPreviewWrapped: (Int) -> Unit
) {
    val prefs by viewModel.preferences.collectAsState()
    val hiddenSongs by viewModel.hiddenSongs.collectAsState()
    val genres by viewModel.genres.collectAsState()
    val archivedYears by viewModel.archivedWrappedYears.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    var currentFolder by remember { mutableStateOf(SettingsFolder.HUB) }
    var showHiddenDialog by remember { mutableStateOf(false) }
    var showGenreMergeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showDuplicatesDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportBackup(it) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importBackup(it) } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Text(
                        text = if (currentFolder == SettingsFolder.HUB) stringResource(R.string.settings_title) else currentFolder.title,
                        style = MaterialTheme.typography.headlineLarge,
                        fontFamily = FontFamily.Serif
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (currentFolder == SettingsFolder.HUB) onBack()
                        else currentFolder = SettingsFolder.HUB
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            statusMessage?.let { msg ->
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            AnimatedContent(targetState = currentFolder, label = "settingsFolder") { folder ->
                when (folder) {
                    SettingsFolder.HUB -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                BubblyFolderCard(
                                    title = SettingsFolder.PERSONALIZATION.title,
                                    subtitle = SettingsFolder.PERSONALIZATION.subtitle,
                                    icon = Icons.Rounded.Palette,
                                    accent = MaterialTheme.colorScheme.primary,
                                    onClick = { currentFolder = SettingsFolder.PERSONALIZATION }
                                )
                            }
                            item {
                                BubblyFolderCard(
                                    title = SettingsFolder.LIBRARY_PLAYBACK.title,
                                    subtitle = SettingsFolder.LIBRARY_PLAYBACK.subtitle,
                                    icon = Icons.Rounded.LibraryMusic,
                                    accent = MaterialTheme.colorScheme.secondary,
                                    onClick = { currentFolder = SettingsFolder.LIBRARY_PLAYBACK }
                                )
                            }
                            item {
                                BubblyFolderCard(
                                    title = SettingsFolder.QUALITY_OF_LIFE.title,
                                    subtitle = SettingsFolder.QUALITY_OF_LIFE.subtitle,
                                    icon = Icons.Rounded.Tune,
                                    accent = MaterialTheme.colorScheme.primary,
                                    onClick = { currentFolder = SettingsFolder.QUALITY_OF_LIFE }
                                )
                            }
                            item {
                                BubblyFolderCard(
                                    title = SettingsFolder.CURATION_DATA.title,
                                    subtitle = SettingsFolder.CURATION_DATA.subtitle,
                                    icon = Icons.Rounded.FolderSpecial,
                                    accent = MaterialTheme.colorScheme.tertiary,
                                    onClick = { currentFolder = SettingsFolder.CURATION_DATA }
                                )
                            }
                            item {
                                BubblyFolderCard(
                                    title = SettingsFolder.WRAPPED.title,
                                    subtitle = SettingsFolder.WRAPPED.subtitle,
                                    icon = Icons.Rounded.AutoAwesome,
                                    accent = MaterialTheme.colorScheme.primary,
                                    onClick = { currentFolder = SettingsFolder.WRAPPED }
                                )
                            }
                            item {
                                BubblyFolderCard(
                                    title = SettingsFolder.EXPERIMENTAL.title,
                                    subtitle = SettingsFolder.EXPERIMENTAL.subtitle,
                                    icon = Icons.Rounded.Science,
                                    accent = MaterialTheme.colorScheme.tertiary,
                                    onClick = { currentFolder = SettingsFolder.EXPERIMENTAL }
                                )
                            }
                            item {
                                BubblyFolderCard(
                                    title = "About Sonora",
                                    subtitle = "100% offline · zero internet permission",
                                    icon = Icons.Rounded.Info,
                                    accent = MaterialTheme.colorScheme.secondary,
                                    onClick = { showAboutDialog = true }
                                )
                            }
                        }
                    }

                    SettingsFolder.PERSONALIZATION -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                BubblySettingCard {
                                    Text("Full App Skin", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        if (prefs.appSkin == AppSkin.DEFAULT)
                                            "Sonora Classic is active. Pick a total UI overhaul below or mix individual styles."
                                        else
                                            "${prefs.appSkin.label} is active across the entire app. Select Sonora Classic to restore custom mixes.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        AppSkin.entries.chunked(2).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                pair.forEach { skin ->
                                                    AppSkinPreviewCard(
                                                        skin = skin,
                                                        selected = prefs.appSkin == skin,
                                                        onClick = { viewModel.setAppSkin(skin) },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                BubblySettingCard {
                                    Text("Theme", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ThemeMode.entries.forEach { mode ->
                                            FilterChip(
                                                selected = prefs.themeMode == mode,
                                                onClick = { viewModel.setThemeMode(mode) },
                                                label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("App color scheme", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AppColorScheme.entries.forEach { scheme ->
                                            FilterChip(
                                                selected = prefs.appColorScheme == scheme,
                                                onClick = { viewModel.setAppColorScheme(scheme) },
                                                label = { Text(scheme.label) }
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                BubblySettingCard {
                                    Text("Now Playing screen style", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        NowPlayingStyle.entries.forEach { style ->
                                            FilterChip(
                                                selected = prefs.nowPlayingStyle == style,
                                                onClick = { viewModel.setNowPlayingStyle(style) },
                                                label = { Text(style.label) }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Hold to browse redesign", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HoldToBrowseStyle.entries.forEach { style ->
                                            FilterChip(
                                                selected = prefs.holdToBrowseStyle == style,
                                                onClick = { viewModel.setHoldToBrowseStyle(style) },
                                                label = { Text(style.label) }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Progress bar style", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ProgressBarStyle.entries.forEach { style ->
                                            FilterChip(
                                                selected = prefs.progressBarStyle == style,
                                                onClick = { viewModel.setProgressBarStyle(style) },
                                                label = { Text(style.label) }
                                            )
                                        }
                                    }
                                }
                            }
                            item {
                                BubblySettingCard {
                                    Text("Album art corners", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ArtworkCornerStyle.entries.forEach { corner ->
                                            FilterChip(
                                                selected = prefs.artworkCornerStyle == corner,
                                                onClick = { viewModel.setArtworkCornerStyle(corner) },
                                                label = { Text(corner.label) }
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Album art motion", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ArtworkMotionStyle.entries.forEach { motion ->
                                            FilterChip(
                                                selected = prefs.artworkMotionStyle == motion,
                                                onClick = { viewModel.setArtworkMotionStyle(motion) },
                                                label = { Text(motion.label) }
                                            )
                                        }
                                    }
                                    SettingToggleRow(
                                        title = "Haptic feedback",
                                        subtitle = "Subtle vibration on play, pause, and likes",
                                        checked = prefs.hapticsEnabled,
                                        onCheckedChange = { viewModel.setHapticsEnabled(it) }
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text("Typography style", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AppFontStyle.entries.forEach { font ->
                                            FilterChip(
                                                selected = prefs.appFontStyle == font,
                                                onClick = { viewModel.setAppFontStyle(font) },
                                                label = { Text(font.label) }
                                            )
                                        }
                                    }
                                    SettingToggleRow(
                                        title = "Show album art in song lists",
                                        subtitle = "Display cover thumbnails beside every track",
                                        checked = prefs.showRowArtwork,
                                        onCheckedChange = { viewModel.setShowRowArtwork(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Show track duration in lists",
                                        subtitle = "Display song length under track titles",
                                        checked = prefs.showTrackDuration,
                                        onCheckedChange = { viewModel.setShowTrackDuration(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Compact song rows",
                                        subtitle = "Show more tracks on screen at once",
                                        checked = prefs.compactSongRows,
                                        onCheckedChange = { viewModel.setCompactSongRows(it) }
                                    )
                                }
                            }
                            item {
                                BubblySettingCard {
                                    Text("Bottom Navigation Bar Style", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BottomNavStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.bottomNavStyle == v, onClick = { viewModel.setBottomNavStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Song List Row Art Direction", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        SongRowStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.songRowStyle == v, onClick = { viewModel.setSongRowStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Background Texture & Atmosphere", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        BackgroundAtmosphere.entries.forEach { v ->
                                            FilterChip(selected = prefs.backgroundAtmosphere == v, onClick = { viewModel.setBackgroundAtmosphere(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Mini-Player Architecture", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        MiniPlayerArch.entries.forEach { v ->
                                            FilterChip(selected = prefs.miniPlayerArch == v, onClick = { viewModel.setMiniPlayerArch(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Album & Grid Card Frames", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        GridCardFrameStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.gridCardFrameStyle == v, onClick = { viewModel.setGridCardFrameStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                }
                            }
                            item {
                                BubblySettingCard {
                                    Text("Home Greeting & Header Banner", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HomeHeaderStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.homeHeaderStyle == v, onClick = { viewModel.setHomeHeaderStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Visualizer Aesthetics", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        VisualizerStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.visualizerStyle == v, onClick = { viewModel.setVisualizerStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Now Playing Control Buttons", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        NowPlayingButtonStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.nowPlayingButtonStyle == v, onClick = { viewModel.setNowPlayingButtonStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Screen Transition Choreography", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        ScreenTransitionStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.screenTransitionStyle == v, onClick = { viewModel.setScreenTransitionStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Iconography & Stroke Personality", style = MaterialTheme.typography.titleMedium)
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconographyStyle.entries.forEach { v ->
                                            FilterChip(selected = prefs.iconographyStyle == v, onClick = { viewModel.setIconographyStyle(v) }, label = { Text(v.label) })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SettingsFolder.LIBRARY_PLAYBACK -> {
                        val folderContext = LocalContext.current
                        val isScanning by viewModel.isScanning.collectAsState()
                        val folderPickerLauncher = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.OpenDocumentTree()
                        ) { uri: Uri? ->
                            if (uri != null) {
                                runCatching {
                                    folderContext.contentResolver.takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    )
                                }
                                viewModel.addCustomMusicFolder(uri.toString())
                            }
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                BubblySettingCard {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Music Folders", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "Add folders if the initial scan missed any songs. Sonora scans every subfolder thoroughly.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (prefs.customMusicFolders.isNotEmpty()) {
                                        Spacer(Modifier.height(10.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            prefs.customMusicFolders.forEach { folderUri ->
                                                val displayPath = remember(folderUri) {
                                                    Uri.decode(folderUri).substringAfterLast("primary:", Uri.decode(folderUri).substringAfterLast(':')).ifBlank { folderUri }
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            displayPath,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            modifier = Modifier.weight(1f)
                                                        )
                                                        IconButton(onClick = { viewModel.removeCustomMusicFolder(folderUri) }) {
                                                            Icon(Icons.Rounded.Delete, contentDescription = "Remove folder", modifier = Modifier.size(18.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        FilledTonalButton(
                                            onClick = { folderPickerLauncher.launch(null) },
                                            shape = CircleShape,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add Folder")
                                        }
                                        FilledTonalButton(
                                            onClick = { viewModel.onPermissionGrantedAndScan(forceFull = true) },
                                            enabled = !isScanning,
                                            shape = CircleShape,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (isScanning) {
                                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                                Spacer(Modifier.width(6.dp))
                                                Text("Scanning…")
                                            } else {
                                                Text("Rescan All")
                                            }
                                        }
                                    }
                                }
                            }
                            item {
                                val lrcProgress by viewModel.lrcMassProgress.collectAsState()
                                val lrcDirPicker = rememberLauncherForActivityResult(
                                    contract = ActivityResultContracts.OpenDocumentTree()
                                ) { uri: Uri? ->
                                    if (uri != null) {
                                        viewModel.startMassLrcDownload(uri)
                                    }
                                }
                                BubblySettingCard {
                                    Text("Mass-Download Synced Lyrics (LRCLIB)", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "Pick a music folder to scan all songs and save matching .lrc files directly beside each track.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    if (lrcProgress.isRunning) {
                                        val frac = if (lrcProgress.total > 0) lrcProgress.scanned.toFloat() / lrcProgress.total else 0f
                                        LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth())
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            "${lrcProgress.scanned}/${lrcProgress.total} · ${lrcProgress.currentFile}",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                        Text(
                                            "Saved ${lrcProgress.downloaded} · Skipped ${lrcProgress.skipped} · Missed ${lrcProgress.failed}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        lrcProgress.summary?.let { msg ->
                                            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.height(8.dp))
                                        }
                                        FilledTonalButton(
                                            onClick = { lrcDirPicker.launch(null) },
                                            shape = CircleShape,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Choose Folder & Download .lrc Lyrics")
                                        }
                                    }
                                }
                            }
                            item {
                                BubblySettingCard {
                                    SettingRow("Rescan library", "Incremental MediaStore & metadata scan") {
                                        viewModel.onPermissionGrantedAndScan(forceFull = true)
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text("Ignore tracks shorter than ${prefs.minDurationSec}s", style = MaterialTheme.typography.titleMedium)
                                    Slider(
                                        value = prefs.minDurationSec.toFloat(),
                                        onValueChange = { viewModel.setMinDurationSec(it.toInt()) },
                                        valueRange = 0f..60f
                                    )
                                }
                            }
                            item {
                                BubblySettingCard {
                                    SettingToggleRow(
                                        title = "Daily Five card pack opening",
                                        subtitle = "Open a 5-song card pack once a day at midnight",
                                        checked = prefs.dailyPackEnabled,
                                        onCheckedChange = { viewModel.setDailyPackEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Time-of-day mood pills on Home",
                                        subtitle = "Show Late Night, Morning Focus, High Energy & Forgotten Gems",
                                        checked = prefs.showMoodPillsOnHome,
                                        onCheckedChange = { viewModel.setShowMoodPillsOnHome(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Mini-Wrapped monthly postcards",
                                        subtitle = "Show Last Month in 15 Seconds recap card on Home",
                                        checked = prefs.miniWrappedEnabled,
                                        onCheckedChange = { viewModel.setMiniWrappedEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Intro Roulette mini-game",
                                        subtitle = "Show the 4-second snippet guessing game on Home",
                                        checked = prefs.introRouletteEnabled,
                                        onCheckedChange = { viewModel.setIntroRouletteEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Playlist character reactions",
                                        subtitle = "Show a random character portrait & reaction when opening your playlists",
                                        checked = prefs.playlistPortraitReactionEnabled,
                                        onCheckedChange = { viewModel.setPlaylistPortraitReactionEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Reels: start from highlight",
                                        subtitle = "Skip the first 28% when autoplaying in Reels",
                                        checked = prefs.reelsStartFromHighlight,
                                        onCheckedChange = { viewModel.setReelsStartFromHighlight(it) }
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text("Crossfade: ${prefs.crossfadeSec}s", style = MaterialTheme.typography.titleMedium)
                                    Slider(
                                        value = prefs.crossfadeSec.toFloat(),
                                        onValueChange = { viewModel.setCrossfadeSec(it.toInt()) },
                                        valueRange = 0f..12f
                                    )
                                    SettingToggleRow(
                                        title = "Gapless playback",
                                        subtitle = "Play consecutive tracks seamlessly with zero silence",
                                        checked = prefs.gaplessPlayback,
                                        onCheckedChange = { viewModel.setGaplessPlayback(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Volume normalization (ReplayGain)",
                                        subtitle = "Apply gentle loudness balancing",
                                        checked = prefs.replayGainEnabled,
                                        onCheckedChange = { viewModel.setReplayGain(it) }
                                    )
                                }
                            }
                        }
                    }

                    SettingsFolder.QUALITY_OF_LIFE -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                BubblySettingCard {
                                    SettingToggleRow(
                                        title = "End-of-track sleep fade-out",
                                        subtitle = "Smoothly fade volume out over the final 10s of sleep timer",
                                        checked = prefs.sleepFadeOutEnabled,
                                        onCheckedChange = { viewModel.setSleepFadeOutEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Quick A–B loop on Now Playing",
                                        subtitle = "Mark and loop a favorite section of any track",
                                        checked = prefs.abLoopEnabled,
                                        onCheckedChange = { viewModel.setAbLoopEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Keep screen on in Now Playing",
                                        subtitle = "Prevent display sleep while viewing lyrics or artwork",
                                        checked = prefs.keepScreenOnNowPlaying,
                                        onCheckedChange = { viewModel.setKeepScreenOnNowPlaying(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Shake to skip track",
                                        subtitle = "Gently shake your phone to jump to the next song",
                                        checked = prefs.shakeToSkip,
                                        onCheckedChange = { viewModel.setShakeToSkip(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Resume playback on launch",
                                        subtitle = "Automatically continue your last track when opening Sonora",
                                        checked = prefs.autoResumeOnLaunch,
                                        onCheckedChange = { viewModel.setAutoResumeOnLaunch(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Smart Previous button",
                                        subtitle = "Restart current track if past 3 seconds before going back",
                                        checked = prefs.smartPreviousRestart,
                                        onCheckedChange = { viewModel.setSmartPreviousRestart(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Pause on volume zero",
                                        subtitle = "Automatically pause when media volume is muted",
                                        checked = prefs.pauseOnVolumeZero,
                                        onCheckedChange = { viewModel.setPauseOnVolumeZero(it) }
                                    )
                                }
                            }
                            item {
                                BubblySettingCard {
                                    SettingToggleRow(
                                        title = "Double-tap Reels to like",
                                        subtitle = "Quick-heart tracks with a double tap in Reels",
                                        checked = prefs.reelsDoubleTapLike,
                                        onCheckedChange = { viewModel.setReelsDoubleTapLike(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Show album art in song lists",
                                        subtitle = "Display cover thumbnails beside every track",
                                        checked = prefs.showRowArtwork,
                                        onCheckedChange = { viewModel.setShowRowArtwork(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Show track duration in lists",
                                        subtitle = "Display song length under track titles",
                                        checked = prefs.showTrackDuration,
                                        onCheckedChange = { viewModel.setShowTrackDuration(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Show genre tags on cards",
                                        subtitle = "Display genre labels across player & discovery cards",
                                        checked = prefs.showGenreTags,
                                        onCheckedChange = { viewModel.setShowGenreTags(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Show quality badges on player",
                                        subtitle = "Display codec, sample rate & Hi-Res / Atmos badge in Now Playing",
                                        checked = prefs.showQualityBadgesOnPlayer,
                                        onCheckedChange = { viewModel.setShowQualityBadgesOnPlayer(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Chromecast streaming",
                                        subtitle = "Show Cast button on Now Playing to stream to TV & speakers",
                                        checked = prefs.chromecastEnabled,
                                        onCheckedChange = { viewModel.setChromecastEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Confirm destructive actions",
                                        subtitle = "Ask before clearing listening history or deleting playlists",
                                        checked = prefs.confirmDestructiveActions,
                                        onCheckedChange = { viewModel.setConfirmDestructiveActions(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Auto-backup to Documents/Sonora",
                                        subtitle = "Mirror Wrapped, playlists, and play history locally",
                                        checked = prefs.autoBackupEnabled,
                                        onCheckedChange = { viewModel.setAutoBackupEnabled(it) }
                                    )
                                }
                            }
                        }
                    }

                    SettingsFolder.CURATION_DATA -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                BubblySettingCard {
                                    SettingRow("Duplicate & low-bitrate finder", "Inspect duplicate or tiny audio files") { showDuplicatesDialog = true }
                                    SettingRow("Hidden songs (${hiddenSongs.size})", "Restore tracks you hid") { showHiddenDialog = true }
                                    SettingRow("Merge or rename genres", "Combine duplicate genre tags") { showGenreMergeDialog = true }
                                }
                            }
                            item {
                                BubblySettingCard {
                                    SettingRow("Export local JSON backup", "Save playlists, likes, Wrapped, and listening history") {
                                        exportLauncher.launch("sonora_backup_${LocalDate.now()}.json")
                                    }
                                    SettingRow("Import local JSON backup", "Restore from a previous Sonora JSON file") {
                                        importLauncher.launch(arrayOf("application/json"))
                                    }
                                    SettingRow("Clear listening history", "Reset Insights and play_events") {
                                        viewModel.clearListeningHistory()
                                    }
                                }
                            }
                        }
                    }

                    SettingsFolder.EXPERIMENTAL -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                Text(
                                    "PlayerUI loading tweaks",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                            }
                            item {
                                BubblySettingCard {
                                    SettingToggleRow(
                                        title = "Animated Lyrics (High-end devices)",
                                        subtitle = "Uses spring animations and visual effects for lyrics. May cause frame drops on low-end devices.",
                                        checked = prefs.animatedLyricsEnabled,
                                        onCheckedChange = { viewModel.setAnimatedLyricsEnabled(it) }
                                    )
                                    SettingToggleRow(
                                        title = "Lyric Blur Effect",
                                        subtitle = "Applies a depth-of-field blur to inactive lyrics.",
                                        checked = prefs.lyricBlurEnabled,
                                        onCheckedChange = { viewModel.setLyricBlurEnabled(it) }
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("Blur Strength", style = MaterialTheme.typography.titleMedium)
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                        ) {
                                            Text(
                                                text = String.format("%.1fx", prefs.lyricBlurStrength),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        "Adjust the intensity of the blur effect.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Slider(
                                        value = prefs.lyricBlurStrength,
                                        onValueChange = { viewModel.setLyricBlurStrength(it) },
                                        valueRange = 0.5f..4.0f,
                                        steps = 6,
                                        enabled = prefs.lyricBlurEnabled
                                    )
                                }
                            }
                            item {
                                BubblySettingCard {
                                    SettingToggleRow(
                                        title = "Persistent Shuffle",
                                        subtitle = "Remember shuffle setting even after closing the app.",
                                        checked = prefs.persistentShuffleEnabled,
                                        onCheckedChange = { viewModel.setPersistentShuffleEnabled(it) }
                                    )
                                }
                            }
                        }
                    }

                    SettingsFolder.WRAPPED -> {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            item {
                                BubblySettingCard {
                                    SettingRow("Preview Wrapped now", "Test and replay ${LocalDate.now().year} Wrapped anytime") {
                                        onPreviewWrapped(LocalDate.now().year)
                                    }
                                    archivedYears.forEach { yr ->
                                        SettingRow("Replay $yr Wrapped", "Saved in your offline archive") {
                                            onPreviewWrapped(yr)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDuplicatesDialog) {
        val flagged = remember { viewModel.findDuplicateOrTinyTracks() }
        AlertDialog(
            onDismissRequest = { showDuplicatesDialog = false },
            title = { Text("Duplicate & Low-Bitrate Finder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (flagged.isEmpty()) {
                        Text("No duplicate or tiny audio files detected.")
                    } else {
                        flagged.take(15).forEach { (song, reason) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(song.title, style = MaterialTheme.typography.titleMedium)
                                    Text(reason, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TextButton(onClick = { viewModel.hideSong(song.id) }) { Text("Hide") }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showDuplicatesDialog = false }) { Text("Done") } }
        )
    }

    if (showHiddenDialog) {
        AlertDialog(
            onDismissRequest = { showHiddenDialog = false },
            title = { Text("Hidden Songs") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (hiddenSongs.isEmpty()) Text("No hidden songs.")
                    hiddenSongs.forEach { song ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(song.title, modifier = Modifier.weight(1f))
                            TextButton(onClick = { viewModel.unhideSong(song.id) }) { Text("Restore") }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHiddenDialog = false }) { Text("Done") } }
        )
    }

    if (showGenreMergeDialog) {
        var oldGenre by remember { mutableStateOf(genres.firstOrNull()?.name ?: "") }
        var newGenre by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showGenreMergeDialog = false },
            title = { Text("Merge / Rename Genre") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = oldGenre, onValueChange = { oldGenre = it }, label = { Text("Existing genre") })
                    OutlinedTextField(value = newGenre, onValueChange = { newGenre = it }, label = { Text("Target genre name") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (oldGenre.isNotBlank() && newGenre.isNotBlank()) {
                        viewModel.mergeGenres(oldGenre, newGenre)
                    }
                    showGenreMergeDialog = false
                }) { Text("Apply") }
            },
            dismissButton = { TextButton(onClick = { showGenreMergeDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Sonora") },
            text = { Text("A calm, gallery-like offline music player. All scanning, recommendations, Insights, and Wrapped stories run 100% on your device with zero internet access.") },
            confirmButton = { TextButton(onClick = { showAboutDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun BubblyFolderCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.42f)),
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.16f), Color.Transparent)
                    )
                )
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.25f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = accent)
        }
    }
}

@Composable
private fun BubblySettingCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            content()
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}


@Composable
private fun AppSkinPreviewCard(
    skin: AppSkin,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val anim = rememberInfiniteTransition(label = "skinPrev_${skin.name}")
    val phase by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.02f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "skinScale"
    )

    val (bgColor, accentColor, secondaryColor, cornerDp, textColor) = when (skin) {
        AppSkin.DEFAULT -> listOf(Color(0xFF17171F), Color(0xFFFF6B6B), Color(0xFFB39DDB), 18, Color(0xFFF6F6F8))
        AppSkin.LIQUID_GLASS_POP -> listOf(Color(0xFF101830), Color(0xFF6FFFE9), Color(0xFFFF7EB6), 22, Color(0xFFF2F6FF))
        AppSkin.PHANTOM_KINETIC -> listOf(Color(0xFF09090C), Color(0xFFFF1E42), Color(0xFFF6FF00), 4, Color(0xFFFAFAFA))
        AppSkin.TACTILE_HIFI -> listOf(Color(0xFFEAE6DC), Color(0xFFFF5500), Color(0xFF2CE59B), 6, Color(0xFF1B1C1E))
        AppSkin.Y2K_CHROME_AERO -> listOf(Color(0xFF0A243D), Color(0xFF00D4FF), Color(0xFF6BFF9E), 20, Color(0xFFEAF7FF))
        AppSkin.SWISS_MONOGRAPH -> listOf(Color(0xFFF7F4ED), Color(0xFFD9381E), Color(0xFF111111), 0, Color(0xFF111111))
    }
    val bg = bgColor as Color
    val accent = accentColor as Color
    val secondary = secondaryColor as Color
    val radius = (cornerDp as Int).dp
    val fg = textColor as Color

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(radius),
        color = bg,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else fg.copy(alpha = 0.22f)
        ),
        modifier = modifier.scale(scale)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Live miniature animated canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape((cornerDp - 4).coerceAtLeast(0).dp))
                    .background(
                        when (skin) {
                            AppSkin.LIQUID_GLASS_POP -> Brush.linearGradient(listOf(accent.copy(alpha = 0.24f), secondary.copy(alpha = 0.22f)))
                            AppSkin.Y2K_CHROME_AERO -> Brush.verticalGradient(listOf(accent.copy(alpha = 0.35f), Color(0xFF0D2F4F)))
                            else -> Brush.linearGradient(listOf(fg.copy(alpha = 0.06f), fg.copy(alpha = 0.03f)))
                        }
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    when (skin) {
                        AppSkin.DEFAULT -> {
                            repeat(6) { i ->
                                val h = size.height * (0.25f + 0.45f * kotlin.math.abs(kotlin.math.sin((phase * 6.28f + i * 0.9f).toDouble())).toFloat())
                                drawRoundRect(
                                    color = if (i % 2 == 0) accent else secondary,
                                    topLeft = Offset(18f + i * 18f, (size.height - h) / 2f),
                                    size = Size(10f, h),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f)
                                )
                            }
                        }
                        AppSkin.LIQUID_GLASS_POP -> {
                            val sweepX = size.width * phase
                            drawCircle(accent.copy(alpha = 0.45f), 26f, Offset(size.width * 0.25f, size.height * 0.5f))
                            drawCircle(secondary.copy(alpha = 0.4f), 22f, Offset(size.width * 0.72f, size.height * 0.45f))
                            drawLine(
                                color = Color.White.copy(alpha = 0.45f),
                                start = Offset(sweepX - 20f, 0f),
                                end = Offset(sweepX + 20f, size.height),
                                strokeWidth = 10f
                            )
                        }
                        AppSkin.PHANTOM_KINETIC -> {
                            drawRect(secondary, Offset(14f, 14f), Size(size.width * 0.48f, size.height * 0.52f))
                            drawRect(accent, Offset(10f + phase * 6f, 10f), Size(size.width * 0.48f, size.height * 0.52f))
                            drawLine(Color.White, Offset(size.width * 0.72f, 8f), Offset(size.width * 0.92f, size.height - 8f), strokeWidth = 5f)
                        }
                        AppSkin.TACTILE_HIFI -> {
                            val r = 16f
                            val c1 = Offset(size.width * 0.34f, size.height * 0.46f)
                            val c2 = Offset(size.width * 0.66f, size.height * 0.46f)
                            drawCircle(fg.copy(alpha = 0.2f), r, c1, style = Stroke(3f))
                            drawCircle(fg.copy(alpha = 0.2f), r, c2, style = Stroke(3f))
                            val ang = phase * 6.283f
                            drawLine(accent, c1, Offset(c1.x + r * kotlin.math.cos(ang), c1.y + r * kotlin.math.sin(ang)), 3f)
                            drawLine(accent, c2, Offset(c2.x + r * kotlin.math.cos(ang), c2.y + r * kotlin.math.sin(ang)), 3f)
                            repeat(5) { idx ->
                                drawRect(if (idx < 3) accent else secondary, Offset(14f + idx * 14f, size.height - 12f), Size(10f, 5f))
                            }
                        }
                        AppSkin.Y2K_CHROME_AERO -> {
                            drawCircle(accent.copy(alpha = 0.5f), 22f, Offset(size.width * (0.2f + phase * 0.5f), size.height * 0.5f))
                            drawCircle(Color.White.copy(alpha = 0.65f), 7f, Offset(size.width * (0.2f + phase * 0.5f) - 7f, size.height * 0.5f - 7f))
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.35f),
                                topLeft = Offset(size.width * 0.55f, 14f),
                                size = Size(size.width * 0.35f, size.height - 28f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f)
                            )
                        }
                        AppSkin.SWISS_MONOGRAPH -> {
                            drawLine(fg.copy(alpha = 0.25f), Offset(0f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 1.5f)
                            drawLine(fg.copy(alpha = 0.25f), Offset(size.width * 0.45f, 0f), Offset(size.width * 0.45f, size.height), 1.5f)
                            drawRect(accent, Offset(10f, 10f), Size(14f, 14f))
                        }
                    }
                }
                if (skin == AppSkin.SWISS_MONOGRAPH) {
                    Text(
                        "01",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = fg,
                        modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
                    )
                }
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(13.dp))
                        }
                    }
                }
            }

            Column {
                Text(
                    skin.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    fontFamily = when (skin) {
                        AppSkin.TACTILE_HIFI -> FontFamily.Monospace
                        AppSkin.SWISS_MONOGRAPH -> FontFamily.Serif
                        else -> FontFamily.SansSerif
                    },
                    color = fg,
                    maxLines = 1
                )
                Text(
                    skin.tagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.72f),
                    maxLines = 2
                )
            }
        }
    }
}
