package com.zemen.lexicon.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.AppViewModel
import com.zemen.lexicon.data.Entry
import com.zemen.lexicon.data.EthiopianDate
import com.zemen.lexicon.ui.categoryColor
import com.zemen.lexicon.ui.categoryIcon
import com.zemen.lexicon.ui.categoryLabel
import com.zemen.lexicon.ui.components.AccentButton
import com.zemen.lexicon.ui.components.GlassCard
import com.zemen.lexicon.ui.components.GlassChip
import com.zemen.lexicon.ui.components.GlassIconButton
import com.zemen.lexicon.ui.components.SectionHeader
import com.zemen.lexicon.ui.components.formatCount
import com.zemen.lexicon.ui.theme.AmharicBody
import com.zemen.lexicon.ui.theme.AmharicDisplay
import com.zemen.lexicon.ui.theme.AmharicMedium
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onSearchFocus: () -> Unit,
    onOpenEntry: (Entry) -> Unit,
    onCategory: (String) -> Unit,
    onOpenLearn: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val word = vm.wordOfDay
    val categories = remember(vm.ui.totalEntries) { vm.categories }
    val recent = vm.historyEntries().take(8)
    val dayNames = remember {
        mapOf(
            Calendar.MONDAY to "ሰኞ", Calendar.TUESDAY to "ማክሰኞ", Calendar.WEDNESDAY to "ረቡዕ",
            Calendar.THURSDAY to "ሐሙስ", Calendar.FRIDAY to "ዓርብ", Calendar.SATURDAY to "ቅዳሜ",
            Calendar.SUNDAY to "እሁድ",
        )
    }
    val calendar = remember { Calendar.getInstance() }
    val dateLabel = SimpleDateFormat("MMM d", Locale.ENGLISH).format(calendar.time).uppercase(Locale.ENGLISH)
    val amharicDay = dayNames[calendar.get(Calendar.DAY_OF_WEEK)] ?: ""
    val (ethYear, ethMonth, ethDay) = remember { EthiopianDate.today(calendar) }
    val greeting = remember {
        when (calendar.get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "እንደምን አደሩ" to "Good morning"
            in 12..16 -> "እንደምን ዋሉ" to "Good afternoon"
            else -> "እንደምን አመሹ" to "Good evening"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(ZemenColors.Mint.copy(alpha = 0.95f), ZemenColors.Aqua.copy(alpha = 0.75f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "ዘ",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = Ethiopic, fontWeight = FontWeight.Bold),
                    color = ZemenColors.OnAccent,
                )
            }
            Spacer(Modifier.width(11.dp))
            Column {
                Text("ZEMEN", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp), color = ZemenColors.TextPrimary)
                Text("Amharic · English", style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary)
            }
            Spacer(Modifier.weight(1f))
            GlassIconButton(Icons.Outlined.Settings, "Settings", onOpenSettings)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            greeting.first,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = Ethiopic, fontSize = 18.sp),
            color = ZemenColors.TextPrimary,
        )
        Text(
            "${greeting.second} · $amharicDay · $dateLabel · $ethMonth $ethDay, $ethYear ዓ.ም",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
            color = ZemenColors.Mint.copy(alpha = 0.9f),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Find the word",
            style = MaterialTheme.typography.displayMedium,
        )
        Text(
            "that fits.",
            style = MaterialTheme.typography.displayMedium.copy(
                brush = Brush.linearGradient(listOf(ZemenColors.Mint, ZemenColors.Aqua)),
            ),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Two languages. One living lexicon.",
            style = MaterialTheme.typography.bodyMedium,
            color = ZemenColors.TextSecondary,
        )
        Text(
            "ሁለት ቋንቋ፣ አንድ ሕያው መዝገበ ቃላት።",
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 13.sp),
            color = ZemenColors.TextTertiary,
        )
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(
                    if (ZemenColors.isDark) {
                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.04f)))
                    } else {
                        Brush.linearGradient(listOf(Color.White, Color.White))
                    }
                )
                .border(
                    1.dp,
                    ZemenColors.GlassBorder,
                    RoundedCornerShape(21.dp),
                )
                .clip(RoundedCornerShape(21.dp))
                .clickable(onClick = onSearchFocus),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(16.dp))
            Icon(Icons.Outlined.Search, contentDescription = null, tint = ZemenColors.Mint, modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                "Search Amharic or English…",
                style = MaterialTheme.typography.bodyMedium,
                color = ZemenColors.TextTertiary,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .padding(end = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ZemenColors.GlassFill)
                    .padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                Text("በ", style = MaterialTheme.typography.labelMedium.copy(fontFamily = Ethiopic), color = ZemenColors.TextTertiary)
            }
        }

        Spacer(Modifier.height(18.dp))

        if (word != null) {
            WordOfTheDayCard(
                entry = word,
                onOpen = { onOpenEntry(word) },
            )
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction(
                icon = Icons.Outlined.School,
                label = "Practice",
                detail = "Quiz & cards",
                accent = ZemenColors.Amber,
                onClick = onOpenLearn,
                modifier = Modifier.weight(1f),
            )
            QuickAction(
                icon = Icons.Outlined.AutoAwesome,
                label = "Surprise me",
                detail = "A random word",
                accent = ZemenColors.Lavender,
                onClick = {
                    vm.repository.randomEntries(1).firstOrNull()?.let { onOpenEntry(it) }
                },
                modifier = Modifier.weight(1f),
            )
            QuickAction(
                icon = Icons.Outlined.History,
                label = "My words",
                detail = "${vm.favoriteIds.size} saved",
                accent = ZemenColors.Mint,
                onClick = onOpenLibrary,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(30.dp))
        SectionHeader(
            title = "Explore topics",
            overline = "በርዕስ ያስሱ",
            actionLabel = "All words",
            onAction = onSearchFocus,
        )
        Spacer(Modifier.height(14.dp))
        val shown = categories.take(6)
        shown.chunked(2).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { category ->
                    val color = categoryColor(category.key)
                    GlassCard(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(15.dp),
                        tint = color,
                        alpha = 0.07f,
                        onClick = { onCategory(category.key) },
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (ZemenColors.isDark) color.copy(alpha = 0.15f) else Color.White)
                                    .border(1.dp, color.copy(alpha = 0.28f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(categoryIcon(category.key), contentDescription = null, tint = color, modifier = Modifier.size(17.dp))
                            }
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = ZemenColors.TextTertiary, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(category.title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp))
                        Text(category.subtitle, style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic), color = ZemenColors.TextTertiary)
                        Spacer(Modifier.height(6.dp))
                        Text("${formatCount(category.count)} words", style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.9f))
                    }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
        }

        if (recent.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
            SectionHeader(
                title = "Recently opened",
                overline = "በቅርቡ የተከፈቱ",
                actionLabel = "History",
                onAction = onOpenLibrary,
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(recent, key = { it.id }) { entry ->
                    GlassCard(
                        modifier = Modifier.width(180.dp),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(15.dp),
                        onClick = { onOpenEntry(entry) },
                    ) {
                        Text(entry.am, style = AmharicMedium.copy(fontSize = 20.sp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(5.dp))
                        Text(entry.english, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            tint = ZemenColors.Amber,
            alpha = 0.07f,
            contentPadding = PaddingValues(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("A little every day", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Five minutes with a new word goes further than an hour of scrolling.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZemenColors.TextSecondary,
                    )
                    Spacer(Modifier.height(14.dp))
                    AccentButton("Start practising", onOpenLearn, icon = Icons.Outlined.ArrowForward)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    "ትምህርት",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = Ethiopic, fontSize = 23.sp),
                    color = ZemenColors.Amber.copy(alpha = 0.55f),
                    modifier = Modifier.rotate(-4f),
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StatPill("${formatCount(vm.ui.totalEntries)} words")
            StatPill("${formatCount(vm.ui.totalSenses)} meanings")
            StatPill("Offline · ኦፍላይን")
        }
        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun StatPill(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall,
        color = ZemenColors.TextSecondary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(ZemenColors.GlassFill)
            .border(1.dp, ZemenColors.GlassBorder, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}

@Composable
private fun WordOfTheDayCard(entry: Entry, onOpen: () -> Unit) {
    val accent = categoryColor(entry.category)
    val example = entry.senses.firstNotNullOfOrNull { it.examples.firstOrNull() }
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = accent,
        alpha = 0.075f,
        contentPadding = PaddingValues(22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "የዕለቱ ቃል · Word of the day",
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.2.sp),
                color = accent,
            )
            Spacer(Modifier.weight(1f))
            GlassChip(categoryLabel(entry.category), leading = categoryIcon(entry.category), accent = accent)
        }
        Spacer(Modifier.height(16.dp))
        Text(entry.am, style = AmharicDisplay.copy(fontSize = 46.sp, lineHeight = 58.sp))
        Spacer(Modifier.height(6.dp))
        Text(entry.english, style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp), color = ZemenColors.TextPrimary)
        if (example != null) {
            Spacer(Modifier.height(14.dp))
            Row(Modifier.height(IntrinsicSize.Min)) {
                Box(
                    Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(accent.copy(alpha = 0.45f))
                )
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(example.am, style = AmharicBody.copy(fontSize = 15.sp, lineHeight = 24.sp))
                    Spacer(Modifier.height(3.dp))
                    Text(example.en, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
                }
            }
        }
        if (entry.note.isNotBlank()) {
            Spacer(Modifier.height(12.dp))
            Text(
                entry.note,
                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                color = ZemenColors.TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpen)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("ክፈት · Open", style = MaterialTheme.typography.labelLarge, color = accent)
                Icon(Icons.Outlined.ArrowForward, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            }
        }
    }
}

@Composable
private fun QuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    detail: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(14.dp),
        tint = accent,
        alpha = 0.055f,
        onClick = onClick,
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(12.dp))
        Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), maxLines = 1)
        Spacer(Modifier.height(2.dp))
        Text(detail, style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary, maxLines = 1)
    }
}
