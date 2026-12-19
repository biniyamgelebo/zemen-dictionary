package com.zemen.lexicon.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.AppViewModel
import com.zemen.lexicon.BuildConfig
import com.zemen.lexicon.data.DictionaryUpdater
import com.zemen.lexicon.data.ThemeMode
import com.zemen.lexicon.ui.components.GlassCard
import com.zemen.lexicon.ui.components.GlassChip
import com.zemen.lexicon.ui.components.GlassIconButton
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit, onAbout: () -> Unit) {
    val context = LocalContext.current
    var showClearDialog by remember { mutableStateOf(false) }
    val ttsReady = vm.speaker.ready

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onBack)
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Settings", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 23.sp))
                Text("ቅንብሮች", style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 12.sp), color = ZemenColors.TextTertiary)
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
        ) {
            SectionCaption("Appearance · መልክ", Icons.Outlined.Tune)
            GlassCard(Modifier.fillMaxWidth(), tint = ZemenColors.Lavender, alpha = 0.045f) {
                Text("Theme", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                Spacer(Modifier.height(3.dp))
                Text(
                    "Match your phone automatically, or keep Zemen light or dark.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZemenColors.TextTertiary,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeChip("System · ሲስተም", ThemeMode.System, vm)
                    ThemeChip("Light · ብርሃን", ThemeMode.Light, vm)
                    ThemeChip("Dark · ጨለማ", ThemeMode.Dark, vm)
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionCaption("Dictionary · GitHub", Icons.Outlined.CloudDownload)
            GlassCard(Modifier.fillMaxWidth(), tint = ZemenColors.Aqua, alpha = 0.045f) {
                Text("Updates from GitHub", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                Spacer(Modifier.height(3.dp))
                Text(
                    "When online, Zemen downloads a newer dictionary from your repository automatically.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZemenColors.TextTertiary,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "${vm.ui.totalEntries} words · version ${vm.repository.version}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZemenColors.Aqua,
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    GlassChip(
                        if (vm.updatingDictionary) "Checking…" else "Check for updates",
                        leading = Icons.Outlined.CloudDownload,
                        accent = ZemenColors.Aqua,
                        onClick = { if (!vm.updatingDictionary) vm.checkForUpdates() },
                    )
                    GlassChip(
                        "Open GitHub",
                        leading = Icons.Outlined.OpenInNew,
                        accent = ZemenColors.Aqua,
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(DictionaryUpdater.REPO_URL)))
                        },
                    )
                }
                vm.updateStatus?.let { status ->
                    Spacer(Modifier.height(10.dp))
                    Text(status, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionCaption("Reading · ንባብ", Icons.Outlined.TextFields)
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
                SettingsToggle(
                    icon = Icons.Outlined.VolumeUp,
                    title = "Speak English meanings automatically",
                    subtitle = "Read the English meaning aloud when an entry opens.",
                    checked = vm.autoSpeak,
                    onChange = vm::updateAutoSpeak,
                )
                SettingsDivider()
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Tune, contentDescription = null, tint = ZemenColors.Mint, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(11.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Reading size", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                            Text("Scale text across the whole app.", style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextTertiary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        TextSizeChip("Compact · ጠባብ", 0.9f, vm)
                        TextSizeChip("Standard · መደበኛ", 1.0f, vm)
                        TextSizeChip("Large · ትልቅ", 1.15f, vm)
                        TextSizeChip("XL · በጣም ትልቅ", 1.3f, vm)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionCaption("Voice · ድምፅ", Icons.Outlined.RecordVoiceOver)
            GlassCard(Modifier.fillMaxWidth(), tint = ZemenColors.Aqua, alpha = 0.045f, contentPadding = PaddingValues(vertical = 4.dp)) {
                val englishAvailable = vm.speaker.englishAvailable
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { openTtsSettings(context) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (englishAvailable) ZemenColors.Success.copy(alpha = 0.14f) else ZemenColors.Amber.copy(alpha = 0.13f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.VolumeUp,
                            contentDescription = null,
                            tint = if (englishAvailable) ZemenColors.Success else ZemenColors.Amber,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("English voice", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                        Text(
                            when {
                                !ttsReady -> "Checking this device…"
                                englishAvailable -> "Voice installed"
                                else -> "Not installed — tap to open voice settings"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (englishAvailable) ZemenColors.Success else ZemenColors.TextTertiary,
                        )
                    }
                    Icon(
                        Icons.Outlined.OpenInNew,
                        contentDescription = null,
                        tint = ZemenColors.TextTertiary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                SettingsDivider()
                Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Text("Speech speed", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Used for English meanings and example sentences.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZemenColors.TextTertiary,
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        SpeedChip("Slow · ቀስ", 0.72f, vm)
                        SpeedChip("Natural · ተፈጥሯዊ", 0.92f, vm)
                        SpeedChip("Brisk · ፈጣን", 1.12f, vm)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Zemen uses your device's text-to-speech engine for English audio only.",
                style = MaterialTheme.typography.labelSmall,
                color = ZemenColors.TextTertiary,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            Spacer(Modifier.height(22.dp))
            SectionCaption("Data · ውሂብ", Icons.Outlined.Storage)
            GlassCard(Modifier.fillMaxWidth(), tint = ZemenColors.Lavender, alpha = 0.045f, contentPadding = PaddingValues(vertical = 4.dp)) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("${vm.favoriteIds.size} saved words", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                        Spacer(Modifier.height(2.dp))
                        Text("${vm.historyIds.size} words in history", style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextTertiary)
                    }
                    Text(
                        "${vm.ui.totalEntries} entries",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZemenColors.Lavender,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }
                SettingsDivider()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { showClearDialog = true }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ZemenColors.Danger, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Clear saved words & history", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), color = ZemenColors.Danger)
                        Text("This cannot be undone. The dictionary itself is untouched.", style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextTertiary)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionCaption("Zemen · ዘመን", Icons.Outlined.Info)
            GlassCard(
                Modifier.fillMaxWidth(),
                tint = ZemenColors.Amber,
                alpha = 0.045f,
                contentPadding = PaddingValues(0.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onAbout)
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ZemenColors.Mint.copy(alpha = 0.9f), ZemenColors.Aqua.copy(alpha = 0.7f)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("ዘ", style = MaterialTheme.typography.titleMedium.copy(fontFamily = Ethiopic, fontWeight = FontWeight.Bold), color = ZemenColors.OnAccent)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("About Zemen Dictionary", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                        Text("Sources, licences & editorial policy", style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextTertiary)
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = ZemenColors.TextTertiary, modifier = Modifier.size(17.dp))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "Version ${BuildConfig.VERSION_NAME} · offline lexicon · no tracking",
                style = MaterialTheme.typography.labelSmall,
                color = ZemenColors.TextTertiary,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(28.dp))
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = ZemenColors.SurfaceElevated,
            titleContentColor = ZemenColors.TextPrimary,
            textContentColor = ZemenColors.TextSecondary,
            title = { Text("Clear your words?") },
            text = { Text("This removes every saved word, your full history, and recent searches from this device.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.clearLearningData()
                    showClearDialog = false
                }) {
                    Text("Clear everything", color = ZemenColors.Danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Keep my words", color = ZemenColors.Mint)
                }
            },
        )
    }
}

@Composable
private fun SectionCaption(text: String, icon: ImageVector) {
    Row(
        Modifier.padding(start = 4.dp, bottom = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = ZemenColors.TextTertiary, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp), color = ZemenColors.TextTertiary)
    }
}

@Composable
private fun SettingsToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onChange,
            )
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = ZemenColors.Mint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextTertiary)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ZemenColors.OnAccent,
                checkedTrackColor = ZemenColors.Mint,
                uncheckedThumbColor = ZemenColors.TextSecondary,
                uncheckedTrackColor = ZemenColors.GlassFill,
                uncheckedBorderColor = ZemenColors.GlassBorder,
            ),
        )
    }
}

@Composable
private fun SettingsDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(ZemenColors.Divider)
    )
}

@Composable
private fun ThemeChip(label: String, mode: ThemeMode, vm: AppViewModel) {
    GlassChip(
        label,
        selected = vm.themeMode == mode,
        onClick = { vm.updateThemeMode(mode) },
    )
}

@Composable
private fun TextSizeChip(label: String, value: Float, vm: AppViewModel) {
    GlassChip(
        label,
        selected = kotlin.math.abs(vm.displayScale - value) < 0.01f,
        onClick = { vm.updateDisplayScale(value) },
    )
}

@Composable
private fun SpeedChip(label: String, value: Float, vm: AppViewModel) {
    GlassChip(
        label,
        selected = kotlin.math.abs(vm.speechRate - value) < 0.03f,
        onClick = { vm.updateSpeechRate(value) },
    )
}
