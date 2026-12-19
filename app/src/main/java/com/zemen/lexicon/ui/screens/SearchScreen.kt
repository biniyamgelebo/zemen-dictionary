package com.zemen.lexicon.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.AppViewModel
import com.zemen.lexicon.data.Entry
import com.zemen.lexicon.ui.categoryColor
import com.zemen.lexicon.ui.categoryIcon
import com.zemen.lexicon.ui.categoryLabel
import com.zemen.lexicon.ui.components.AccentButton
import com.zemen.lexicon.ui.components.GlassCard
import com.zemen.lexicon.ui.components.GlassChip
import com.zemen.lexicon.ui.components.GlassIconButton
import com.zemen.lexicon.ui.components.GlassSearchField
import com.zemen.lexicon.ui.components.Tag
import com.zemen.lexicon.ui.components.formatCount
import com.zemen.lexicon.ui.theme.AmharicMedium
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

@Composable
fun SearchScreen(
    vm: AppViewModel,
    focusSignal: Int,
    onOpenEntry: (Entry) -> Unit,
) {
    val ui = vm.ui
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var showFilters by remember { mutableStateOf(false) }

    LaunchedEffect(focusSignal) {
        if (focusSignal > 0) {
            focusRequester.requestFocus()
        }
    }

    val trending = remember(vm.ui.totalEntries) {
        vm.repository.allEntries().filter { it.curated && it.frequency >= 1200 }.take(12)
    }
    val categories = remember(vm.ui.totalEntries) { vm.categories }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Search", style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp, lineHeight = 38.sp))
                Text(
                    "አማርኛ ወይም English · type in either script",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 12.sp),
                    color = ZemenColors.TextTertiary,
                )
            }
            GlassIconButton(
                Icons.Outlined.Tune,
                if (showFilters) "Hide topics" else "Browse topics",
                { showFilters = !showFilters },
                active = showFilters,
            )
            Spacer(Modifier.width(8.dp))
            GlassIconButton(Icons.Outlined.Search, "Focus search", { focusRequester.requestFocus() })
        }
        Spacer(Modifier.height(16.dp))
        GlassSearchField(
            value = ui.query,
            onValueChange = vm::setQuery,
            placeholder = "Search a word, meaning, or sound…",
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp),
            focusRequester = focusRequester,
            onClear = vm::clearQuery,
            onSearch = {
                if (ui.query.isNotBlank()) vm.rememberSearch(ui.query)
                focusManager.clearFocus()
            },
        )
        Spacer(Modifier.height(12.dp))

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val activeCategory = ui.activeCategory
            if (activeCategory != null) {
                GlassChip(
                    categoryLabel(activeCategory),
                    selected = true,
                    leading = categoryIcon(activeCategory),
                    accent = categoryColor(activeCategory),
                    onClick = vm::clearCategory,
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                when {
                    ui.searching -> "searching…"
                    ui.query.isNotBlank() || ui.activeCategory != null -> "${ui.results.size} matches"
                    else -> "offline index"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ZemenColors.TextTertiary,
            )
        }

        if (showFilters && ui.query.isBlank()) {
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.key }) { category ->
                    GlassChip(
                        "${category.title} · ${category.subtitle}",
                        selected = ui.activeCategory == category.key,
                        leading = categoryIcon(category.key),
                        accent = categoryColor(category.key),
                        onClick = {
                            if (ui.activeCategory == category.key) vm.clearCategory()
                            else vm.browseCategory(category.key)
                        },
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (ui.query.isBlank() && ui.activeCategory == null) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 110.dp),
            ) {
                if (ui.recentSearches.isNotEmpty()) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("RECENT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp), color = ZemenColors.TextTertiary)
                            Spacer(Modifier.weight(1f))
                            Text(
                                "clear",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZemenColors.Mint,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { ui.recentSearches.forEach(vm::removeRecentSearch) }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ui.recentSearches) { query ->
                                GlassChip(
                                    query,
                                    leading = Icons.Outlined.History,
                                    onClick = {
                                        vm.setQuery(query)
                                        focusManager.clearFocus()
                                    },
                                )
                            }
                        }
                        Spacer(Modifier.height(26.dp))
                    }
                }
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.TrendingUp, contentDescription = null, tint = ZemenColors.Mint, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Trending now", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.weight(1f))
                        Text("common words", style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary)
                    }
                    Spacer(Modifier.height(12.dp))
                }
                items(trending, key = { it.id }) { entry ->
                    SearchResultRow(entry, vm, onOpenEntry)
                    Spacer(Modifier.height(9.dp))
                }
                item {
                    Spacer(Modifier.height(16.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        tint = ZemenColors.Lavender,
                        alpha = 0.05f,
                        contentPadding = PaddingValues(18.dp),
                    ) {
                        Text("Try a sound, not a spelling", style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp))
                        Spacer(Modifier.height(5.dp))
                        Text(
                            "Type “selam”, “bet”, or “tena” — Zemen bridges Latin letters to Fidel and forgives common spelling variants.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZemenColors.TextSecondary,
                        )
                    }
                }
            }
        } else {
            if (ui.results.isEmpty() && !ui.searching) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        Modifier.padding(top = 54.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(ZemenColors.Mint.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = null, tint = ZemenColors.Mint.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("No word found", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (ui.activeCategory != null) "This topic is still growing. Try another category."
                            else "Check the spelling, try Latin letters, or search the English meaning.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZemenColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 32.dp),
                        )
                        if (ui.activeCategory != null) {
                            Spacer(Modifier.height(18.dp))
                            GlassChip("Clear topic", selected = true, onClick = vm::clearCategory)
                        }
                        if (ui.suggestions.isNotEmpty()) {
                            Spacer(Modifier.height(20.dp))
                            Text(
                                "ይህን ማለትዎ ነው? · Did you mean",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZemenColors.TextTertiary,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ui.suggestions.take(3).forEach { suggestion ->
                                    GlassChip(
                                        suggestion,
                                        selected = true,
                                        modifier = Modifier.weight(1f, fill = false),
                                        onClick = { vm.setQuery(suggestion) },
                                    )
                                }
                            }
                        }
                        if (vm.isOnline()) {
                            Spacer(Modifier.height(22.dp))
                            AccentButton(
                                text = if (ui.onlineSearching) "Searching Wiktionary…" else "Search Wiktionary online",
                                onClick = { if (!ui.onlineSearching) vm.searchOnline() },
                                icon = Icons.Outlined.CloudDownload,
                            )
                        }
                        ui.onlineMessage?.let { message ->
                            Spacer(Modifier.height(10.dp))
                            Text(
                                message,
                                style = MaterialTheme.typography.bodySmall,
                                color = ZemenColors.TextSecondary,
                                modifier = Modifier.padding(horizontal = 32.dp),
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 110.dp),
                ) {
                    if (ui.activeCategory != null) {
                        item {
                            Text(
                                categoryLabel(ui.activeCategory).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                                color = categoryColor(ui.activeCategory),
                                modifier = Modifier.padding(bottom = 10.dp),
                            )
                        }
                    }
                    items(ui.results, key = { it.id }) { entry ->
                        SearchResultRow(entry, vm, onOpenEntry, query = ui.query, modifier = Modifier.animateItem())
                        Spacer(Modifier.height(9.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultRow(entry: Entry, vm: AppViewModel, onOpenEntry: (Entry) -> Unit, query: String = "", modifier: Modifier = Modifier) {
    val accent = categoryColor(entry.category)
    val favorite = vm.isFavorite(entry.id)
    // Show the sense that actually matched the query, not just the first sense:
    // searching "peace" must show ሰላም · peace, not ሰላም · hello; hi.
    val shown = remember(entry.id, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            entry.primary
        } else {
            fun meanings(en: String) = en.lowercase()
                .replace(Regex("\\([^)]*\\)"), " ")
                .split(';', ',')
                .map { it.trim().replace(Regex("\\s+"), " ") }
                .filter { it.isNotEmpty() }
            val words = q.split(' ').filter { it.length > 1 }
            // Prefer a sense that contains the query as a whole meaning
            // ("house" inside "house; home"), then fall back to a substring.
            entry.senses.firstOrNull { sense ->
                meanings(sense.en).any { it == q || it.removePrefix("to ") == q }
            } ?: entry.senses.firstOrNull { sense ->
                val en = sense.en.lowercase()
                en.contains(q) || (words.isNotEmpty() && words.all { en.contains(it) })
            } ?: entry.primary
        }
    }
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(16.dp),
        onClick = { onOpenEntry(entry) },
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .padding(top = 6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        entry.am,
                        style = AmharicMedium.copy(fontSize = 22.sp, lineHeight = 29.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (entry.labels.contains("core")) {
                        Spacer(Modifier.width(7.dp))
                        Tag("core", color = ZemenColors.Mint)
                    }
                    if (entry.sources.any { it.contains("online", ignoreCase = true) }) {
                        Spacer(Modifier.width(7.dp))
                        Tag("online", color = ZemenColors.Aqua)
                    }
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        shown?.pos ?: entry.pos,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = accent,
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        shown?.en ?: entry.english,
                        style = MaterialTheme.typography.bodyMedium.copy(color = ZemenColors.TextPrimary, fontSize = 14.sp),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val haptics = LocalHapticFeedback.current
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            vm.toggleFavorite(entry.id)
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (favorite) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (favorite) "Remove saved word" else "Save word",
                        tint = if (favorite) ZemenColors.Mint else ZemenColors.TextTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
