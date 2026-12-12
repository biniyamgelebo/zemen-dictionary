package com.zemen.lexicon.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.AppViewModel
import com.zemen.lexicon.data.Entry
import com.zemen.lexicon.data.Sense
import com.zemen.lexicon.ui.categoryColor
import com.zemen.lexicon.ui.categoryIcon
import com.zemen.lexicon.ui.categoryLabel
import com.zemen.lexicon.ui.components.AccentButton
import com.zemen.lexicon.ui.components.GlassCard
import com.zemen.lexicon.ui.components.GlassChip
import com.zemen.lexicon.ui.components.GlassIconButton
import com.zemen.lexicon.ui.components.Tag
import com.zemen.lexicon.ui.theme.AmharicBody
import com.zemen.lexicon.ui.theme.AmharicDisplay
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

@Composable
fun EntryDetailScreen(
    vm: AppViewModel,
    entry: Entry,
    onBack: () -> Unit,
    onOpenEntry: (Entry) -> Unit,
    onSearch: (String) -> Unit = {},
) {
    val favorite = vm.isFavorite(entry.id)
    val accent = categoryColor(entry.category)

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onBack)
            Spacer(Modifier.weight(1f))
            GlassIconButton(
                Icons.Outlined.Search,
                "Search",
                { onSearch(entry.am) },
            )
            Spacer(Modifier.width(8.dp))
            GlassIconButton(
                if (favorite) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                if (favorite) "Remove from saved" else "Save word",
                { vm.toggleFavorite(entry.id) },
                active = favorite,
                tint = if (favorite) ZemenColors.Mint else ZemenColors.TextPrimary,
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 42.dp),
        ) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassChip(
                        categoryLabel(entry.category),
                        leading = categoryIcon(entry.category),
                        accent = accent,
                        selected = true,
                    )
                    Spacer(Modifier.width(7.dp))
                    if (entry.curated) Tag("Zemen editorial", color = ZemenColors.Amber)
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    entry.am,
                    style = AmharicDisplay.copy(
                        fontSize = if (entry.am.length > 16) 38.sp else 50.sp,
                        lineHeight = if (entry.am.length > 16) 52.sp else 64.sp,
                    ),
                )
                if (entry.labels.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    LazyChips(entry.labels.take(6), accent)
                }

                Spacer(Modifier.height(26.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Brush.horizontalGradient(listOf(Color.Transparent, ZemenColors.Highlight.copy(alpha = if (ZemenColors.isDark) 0.16f else 0.07f), Color.Transparent)))
                )
                Spacer(Modifier.height(24.dp))
                SectionLabel("Meaning", "ትርጉም", accent)
                Spacer(Modifier.height(12.dp))
            }

            items(entry.senses.size) { index ->
                val sense = entry.senses[index]
                SenseCard(index + 1, sense, accent, vm)
                Spacer(Modifier.height(10.dp))
            }

            if (entry.note.isNotBlank()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    GlassCard(
                        Modifier.fillMaxWidth(),
                        tint = ZemenColors.Amber,
                        alpha = 0.06f,
                        contentPadding = PaddingValues(18.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = ZemenColors.Amber, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("A note from the editors", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.4.sp), color = ZemenColors.Amber)
                        }
                        Spacer(Modifier.height(9.dp))
                        Text(entry.note, style = MaterialTheme.typography.bodyMedium, color = ZemenColors.TextPrimary)
                    }
                }
            }

            if (entry.variants.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("Variants", "ተለዋጭ ቅርጾች", ZemenColors.Lavender)
                    Spacer(Modifier.height(11.dp))
                    ChipFlow(entry.variants, ZemenColors.Lavender, onSearch)
                }
            }

            if (entry.forms.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("Inflected forms", "ቅርጾች", ZemenColors.Aqua)
                    Spacer(Modifier.height(6.dp))
                    Text("Tap a form to look it up.", style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary)
                    Spacer(Modifier.height(10.dp))
                    ChipFlow(entry.forms.take(24), ZemenColors.Aqua, onSearch)
                }
            }

            if (entry.idioms.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("Idioms", "አባባሎች", ZemenColors.Blush)
                    Spacer(Modifier.height(11.dp))
                    GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(17.dp)) {
                        entry.idioms.forEachIndexed { index, idiom ->
                            if (index > 0) {
                                Spacer(Modifier.height(10.dp))
                                Box(Modifier.fillMaxWidth().height(1.dp).background(ZemenColors.Divider))
                                Spacer(Modifier.height(10.dp))
                            }
                            Text(idiom, style = AmharicBody.copy(fontSize = 16.sp))
                        }
                    }
                }
            }

            if (entry.derived.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("Derived forms", "የተገኙ ቅርጾች", ZemenColors.Success)
                    Spacer(Modifier.height(11.dp))
                    ChipFlow(entry.derived, ZemenColors.Success, onSearch)
                }
            }

            if (entry.seeAlso.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("See also", "ተመልከት", ZemenColors.Mint)
                    Spacer(Modifier.height(11.dp))
                    ChipFlow(entry.seeAlso, ZemenColors.Mint) { word ->
                        val target = vm.repository.search(word).firstOrNull()
                        if (target != null) {
                            onOpenEntry(target)
                        } else {
                            onSearch(word)
                        }
                    }
                }
            }

            if (entry.etymology.isNotBlank()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("Etymology", "ስር ቃል", ZemenColors.TextSecondary)
                    Spacer(Modifier.height(11.dp))
                    Text(
                        entry.etymology,
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = ZemenColors.TextSecondary,
                    )
                }
            }

            item {
                Spacer(Modifier.height(28.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(ZemenColors.Divider)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Sources · ምንጮች",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
                    color = ZemenColors.TextTertiary,
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    entry.sources.joinToString("  ·  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = ZemenColors.TextTertiary,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Zemen edits, harmonises, and corrects imported data. See Settings → About for full licensing.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZemenColors.TextTertiary.copy(alpha = 0.8f),
                )
            }
        }
    }
}

@Composable
private fun SenseCard(number: Int, sense: Sense, accent: Color, vm: AppViewModel) {
    GlassCard(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(17.dp),
        tint = accent,
        alpha = 0.045f,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("$number", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = accent)
            }
            Spacer(Modifier.width(9.dp))
            Text(
                sense.pos.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold),
                color = accent,
            )
            if (sense.labels.isNotEmpty()) {
                Spacer(Modifier.width(7.dp))
                Text(
                    sense.labels.take(3).joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = ZemenColors.TextTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(sense.en, style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp, lineHeight = 24.sp))
        if (sense.gloss.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(sense.gloss, style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic), color = ZemenColors.TextSecondary)
        }
        if (sense.translations.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            sense.translations.forEach { (code, value) ->
                TranslationRow(code, value, accent)
            }
        }
        sense.examples.forEach { example ->
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ZemenColors.Inset)
                    .padding(12.dp),
            ) {
                Column {
                    Text(example.am, style = AmharicBody.copy(fontSize = 15.sp, lineHeight = 23.sp))
                    Spacer(Modifier.height(3.dp))
                    Text(example.en, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Tap to hear · ለማዳመጥ ይንኩ",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = accent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { vm.speakEnglish(example.en) }
                            .padding(vertical = 7.dp, horizontal = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TranslationRow(code: String, value: String, accent: Color) {
    val name = when (code) {
        "ti" -> "ትግርኛ"
        "om" -> "Afaan Oromoo"
        else -> code.uppercase()
    }
    Row(Modifier.padding(top = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            name,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
            color = accent,
            modifier = Modifier.width(82.dp),
        )
        Text(
            value,
            style = if (code == "ti") {
                AmharicBody.copy(fontSize = 16.sp, lineHeight = 25.sp)
            } else {
                MaterialTheme.typography.bodyMedium
            },
            color = ZemenColors.TextPrimary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SectionLabel(title: String, amharic: String, accent: Color) {
    Row(verticalAlignment = Alignment.Bottom) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.width(8.dp))
        Text(amharic, style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 13.sp), color = accent)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipFlow(words: List<String>, accent: Color, onClick: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        words.forEach { word ->
            GlassChip(word, accent = accent, onClick = { onClick(word) })
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LazyChips(labels: List<String>, accent: Color) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        labels.forEach { label ->
            Tag(label, color = accent.copy(alpha = 0.9f))
        }
    }
}

fun openTtsSettings(context: Context) {
    try {
        context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Throwable) {
        try {
            context.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Throwable) {
        }
    }
}

