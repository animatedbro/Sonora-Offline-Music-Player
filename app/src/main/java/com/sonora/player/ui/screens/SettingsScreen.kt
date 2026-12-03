package com.sonora.player.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import com.sonora.player.data.preferences.ArtworkCornerStyle
import com.sonora.player.data.preferences.ArtworkMotionStyle
import com.sonora.player.data.preferences.HoldToBrowseStyle
import com.sonora.player.data.preferences.NowPlayingStyle
import com.sonora.player.data.preferences.ProgressBarStyle
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.theme.AppColorScheme
import com.sonora.player.ui.theme.ThemeMode
import java.time.LocalDate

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

    var showHiddenDialog by remember { mutableStateOf(false) }
    var showGenreMergeDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportBackup(it) } }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importBackup(it) } }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineLarge) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            }
        )

        statusMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(20.dp, 8.dp, 20.dp, 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Text("Personalization", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                Text("Theme", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = prefs.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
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
                Spacer(Modifier.height(10.dp))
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
                SettingToggleRow(
                    title = "Compact song rows",
                    subtitle = "Show more tracks on screen at once",
                    checked = prefs.compactSongRows,
                    onCheckedChange = { viewModel.setCompactSongRows(it) }
                )
            }

            item {
                Text("Library & Playback", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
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
                SettingToggleRow(
                    title = "Daily Five card pack opening",
                    subtitle = "Open a 5-song card pack once a day at midnight",
                    checked = prefs.dailyPackEnabled,
                    onCheckedChange = { viewModel.setDailyPackEnabled(it) }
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
                    title = "Volume normalization (ReplayGain)",
                    subtitle = "Apply gentle loudness balancing",
                    checked = prefs.replayGainEnabled,
                    onCheckedChange = { viewModel.setReplayGain(it) }
                )
            }

            item {
                Text("Curation & Data", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                SettingRow("Hidden songs (${hiddenSongs.size})", "Restore tracks you hid") { showHiddenDialog = true }
                SettingRow("Merge or rename genres", "Combine duplicate genre tags") { showGenreMergeDialog = true }
                SettingRow("Export local JSON backup", "Save playlists, likes, and listening history") {
                    exportLauncher.launch("sonora_backup_${LocalDate.now()}.json")
                }
                SettingRow("Import local JSON backup", "Restore from a previous Sonora JSON file") {
                    importLauncher.launch(arrayOf("application/json"))
                }
                SettingRow("Clear listening history", "Reset Insights and play_events") {
                    viewModel.clearListeningHistory()
                }
            }

            item {
                Text("Wrapped", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                SettingRow("Preview Wrapped now", "Test and replay ${LocalDate.now().year} Wrapped anytime") {
                    onPreviewWrapped(LocalDate.now().year)
                }
                archivedYears.forEach { yr ->
                    SettingRow("Replay $yr Wrapped", "Saved in your offline archive") {
                        onPreviewWrapped(yr)
                    }
                }
            }

            item {
                SettingRow("About Sonora", "100% offline · zero internet permission") {
                    showAboutDialog = true
                }
            }
        }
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
