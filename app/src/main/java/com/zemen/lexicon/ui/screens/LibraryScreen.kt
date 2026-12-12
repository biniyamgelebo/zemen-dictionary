package com.zemen.lexicon.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.AppViewModel
import com.zemen.lexicon.data.Entry
import com.zemen.lexicon.ui.components.AccentButton
import com.zemen.lexicon.ui.components.GlassCard
import com.zemen.lexicon.ui.components.GlassChip
import com.zemen.lexicon.ui.components.GlassIconButton
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

@Composable
fun LibraryScreen(
    vm: AppViewModel,
    onOpenEntry: (Entry) -> Unit,
    onExplore: () -> Unit = {},
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val saved = vm.savedEntries()
    val history = vm.historyEntries()
    val entries = if (tab == 0) saved else history

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("My words", style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp, lineHeight = 38.sp))
                Text(
                    "የእኔ ቃላት · kept on this device",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 12.sp),
                    color = ZemenColors.TextTertiary,
                )
            }
            GlassIconButton(
                if (tab == 0) Icons.Outlined.Bookmarks else Icons.Outlined.History,
                "View mode",
                { tab = 1 - tab },
            )
        }
        Spacer(Modifier.height(18.dp))

        GlassCard(
            Modifier.fillMaxWidth(),
            tint = ZemenColors.Mint,
            alpha = 0.055f,
            contentPadding = PaddingValues(18.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (saved.isEmpty()) "Your collection starts here" else "${saved.size} saved ${if (saved.size == 1) "word" else "words"}",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "Save words while you browse, then return whenever you like.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZemenColors.TextSecondary,
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ZemenColors.Mint.copy(alpha = 0.3f), ZemenColors.Aqua.copy(alpha = 0.12f)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${saved.size}", style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp), color = ZemenColors.TextPrimary)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassChip(
                "የተቀመጡ · ${saved.size}",
                selected = tab == 0,
                leading = Icons.Outlined.Bookmarks,
                onClick = { tab = 0 },
            )
            GlassChip(
                "ታሪክ · ${history.size}",
                selected = tab == 1,
                leading = Icons.Outlined.History,
                accent = ZemenColors.Lavender,
                onClick = { tab = 1 },
            )
            Spacer(Modifier.weight(1f))
            if (tab == 1 && history.isNotEmpty()) {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            vm.clearHistory()
                        }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = ZemenColors.Danger, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Clear", style = MaterialTheme.typography.labelSmall, color = ZemenColors.Danger)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (entries.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.padding(top = 46.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(ZemenColors.GlassFill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            if (tab == 0) Icons.Outlined.Bookmarks else Icons.Outlined.History,
                            contentDescription = null,
                            tint = ZemenColors.TextTertiary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        if (tab == 0) "Nothing saved yet" else "No history yet",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (tab == 0) "Tap the bookmark on any entry to keep it here." else "Words you open will appear here, newest first.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ZemenColors.TextSecondary,
                    )
                    Spacer(Modifier.height(20.dp))
                    AccentButton("Find a word", onExplore, icon = Icons.Outlined.Search)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 110.dp)) {
                items(entries, key = { it.id }) { entry ->
                    SearchResultRow(entry, vm, onOpenEntry)
                    Spacer(Modifier.height(9.dp))
                }
                item {
                    if (tab == 1) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "History is stored only on this device.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZemenColors.TextTertiary,
                        )
                    }
                }
            }
        }
    }
}
