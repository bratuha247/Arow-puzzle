package com.example.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.TactileButton
import com.example.ui.components.TactileCard
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.AppUiState

@Composable
fun SettingsScreen(
    uiState: AppUiState,
    onSfxToggle: (Boolean) -> Unit,
    onMusicToggle: (Boolean) -> Unit,
    onVibrationToggle: (Boolean) -> Unit,
    onSfxVolumeChange: (Float) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLanguageChange: (String) -> Unit,
    onPrivacyOptionsClick: (Activity?) -> Unit,
    onResetProgressConfirmed: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = LocalContext.current as? Activity
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showResetStep1 by remember { mutableStateOf(false) }
    var showResetStep2 by remember { mutableStateOf(false) }

    BackHandler { onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Audio & Haptics
            TactileCard(cornerRadius = 22.dp, bevelDepth = 4.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Audio & Feedback",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingSwitchRow(
                        title = "Sound Effects",
                        icon = Icons.Rounded.GraphicEq,
                        checked = uiState.prefs.sfxEnabled,
                        onCheckedChange = onSfxToggle,
                        testTag = "switch_sfx",
                    )
                    if (uiState.prefs.sfxEnabled) {
                        Slider(
                            value = uiState.prefs.sfxVolume,
                            onValueChange = onSfxVolumeChange,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    SettingSwitchRow(
                        title = "Ambient Music",
                        icon = Icons.Rounded.MusicNote,
                        checked = uiState.prefs.musicEnabled,
                        onCheckedChange = onMusicToggle,
                        testTag = "switch_music",
                    )
                    if (uiState.prefs.musicEnabled) {
                        Slider(
                            value = uiState.prefs.musicVolume,
                            onValueChange = onMusicVolumeChange,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    SettingSwitchRow(
                        title = "Vibration & Haptics",
                        icon = Icons.Rounded.Vibration,
                        checked = uiState.prefs.vibrationEnabled,
                        onCheckedChange = onVibrationToggle,
                        testTag = "switch_vibration",
                    )
                }
            }

            // Appearance & Language
            TactileCard(cornerRadius = 22.dp, bevelDepth = 4.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Appearance & Language",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = uiState.prefs.themeMode == mode
                            Surface(
                                onClick = { onThemeModeChange(mode) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) CobaltPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("theme_${mode.name.lowercase()}"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = CobaltPrimary,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Language",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = { onLanguageChange("en") },
                            shape = RoundedCornerShape(12.dp),
                            color = CobaltPrimary.copy(alpha = 0.14f),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp),
                            ) {
                                Text(
                                    text = "English",
                                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                    color = CobaltPrimary,
                                )
                            }
                        }
                    }
                }
            }

            // Privacy & Legal
            TactileCard(cornerRadius = 22.dp, bevelDepth = 4.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Privacy & Legal",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    SettingsLinkRow(
                        title = "Ad Privacy Options (UMP)",
                        icon = Icons.Rounded.PrivacyTip,
                        onClick = { onPrivacyOptionsClick(activity) },
                        testTag = "privacy_options_button",
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    SettingsLinkRow(
                        title = "Privacy Policy",
                        icon = Icons.Rounded.Description,
                        onClick = { showPrivacyDialog = true },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    SettingsLinkRow(
                        title = "Terms of Service",
                        icon = Icons.Rounded.Description,
                        onClick = { showTermsDialog = true },
                    )
                }
            }

            // Danger zone: Two-step Reset Progress
            TactileButton(
                text = "Reset Progress",
                icon = Icons.Rounded.DeleteForever,
                containerColor = CoralRose,
                onClick = { showResetStep1 = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "reset_progress_button",
            )

            Text(
                text = "ArrowMind: Puzzle Quest • Version 1.0 • Offline Engine Ready",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp),
            )
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy") },
            text = {
                Text(
                    "ArrowMind stores all game progress, level completions, coins, lives, achievements, and preferences strictly on your device. No personal account is required.\n\nOptional ads are served via Google AdMob using Google User Messaging Platform (UMP) consent where required.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            },
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            title = { Text("Terms of Service") },
            text = {
                Text(
                    "ArrowMind: Puzzle Quest is provided for personal entertainment. In-game coins, cosmetics, and lives are virtual items stored locally with no cash value. Use Ad Privacy Options in Settings anytime to update consent preferences.",
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) { Text("Close") }
            },
        )
    }

    if (showResetStep1) {
        AlertDialog(
            onDismissRequest = { showResetStep1 = false },
            title = { Text("Reset All Progress?") },
            text = { Text("This clears all 1,000 level records, coins, stars, shop cosmetics, achievements, and daily streaks.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetStep1 = false
                        showResetStep2 = true
                    },
                ) { Text("Continue", color = CoralRose) }
            },
            dismissButton = {
                TextButton(onClick = { showResetStep1 = false }) { Text("Cancel") }
            },
        )
    }

    if (showResetStep2) {
        AlertDialog(
            onDismissRequest = { showResetStep2 = false },
            title = { Text("Are You Absolutely Sure?") },
            text = { Text("This cannot be undone. You will restart at Level 1 with 5 lives and default cosmetics.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetStep2 = false
                        onResetProgressConfirmed()
                    },
                ) { Text("Reset Now", color = CoralRose) }
            },
            dismissButton = {
                TextButton(onClick = { showResetStep2 = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = CobaltPrimary)
        Spacer(Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun SettingsLinkRow(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = CobaltPrimary)
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
