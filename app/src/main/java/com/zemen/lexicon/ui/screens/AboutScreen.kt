package com.zemen.lexicon.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.AppViewModel
import com.zemen.lexicon.BuildConfig
import com.zemen.lexicon.ui.components.GlassCard
import com.zemen.lexicon.ui.components.GlassChip
import com.zemen.lexicon.ui.components.GlassIconButton
import com.zemen.lexicon.ui.components.formatCount
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

@Composable
fun AboutScreen(vm: AppViewModel, onBack: () -> Unit) {
    val repo = vm.repository
    val sourceLabels = mapOf(
        "Zemen Editorial" to Triple(
            "Original Zemen entries",
            "Meanings, examples, cultural notes and modern vocabulary written and edited for this dictionary.",
            "Original work",
        ),
        "Wiktionary" to Triple(
            "Wiktionary · kaikki.org",
            "Lexical data, inflected forms, etymology, IPA and audio references from English Wiktionary's Amharic entries.",
            "CC BY-SA 4.0 / GFDL",
        ),
        "Academy of Ethiopian Languages (CC0)" to Triple(
            "Academy of Ethiopian Languages",
            "Science and technology terminology from the Academy's published glossary, distributed by the admas-net dictionaries project.",
            "CC0 1.0",
        ),
        "Admas Amharic–English (CC0)" to Triple(
            "Admas Amharic–English",
            "General vocabulary from the Admas dictionaries project, released into the public domain.",
            "CC0 1.0",
        ),
        "Admas Professional Terms (CC0)" to Triple(
            "Admas professional terminology",
            "Professional and technical terms from the Admas dictionaries project.",
            "CC0 1.0",
        ),
    )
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
                Text("About Zemen", style = MaterialTheme.typography.headlineMedium.copy(fontSize = 23.sp))
                Text("ስለ ዘመን", style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 12.sp), color = ZemenColors.TextTertiary)
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
        ) {
            GlassCard(
                Modifier.fillMaxWidth(),
                tint = ZemenColors.Mint,
                alpha = 0.07f,
                contentPadding = PaddingValues(22.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.linearGradient(listOf(ZemenColors.Mint.copy(alpha = 0.95f), ZemenColors.Aqua.copy(alpha = 0.7f)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "ዘ",
                            style = MaterialTheme.typography.headlineLarge.copy(fontFamily = Ethiopic, fontWeight = FontWeight.Bold),
                            color = ZemenColors.OnAccent,
                        )
                    }
                    Spacer(Modifier.width(15.dp))
                    Column {
                        Text("Zemen", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 28.sp))
                        Text(
                            "ዘመን · a dictionary for our time",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 12.sp),
                            color = ZemenColors.TextSecondary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "Amharic and English, held in one clear light.",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Zemen is an offline, editorially shaped lexicon. It brings together open dictionary data, the Academy's technical vocabulary, and original entries written to show how words are actually used in Ethiopia today.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ZemenColors.TextSecondary,
                )
                Spacer(Modifier.height(13.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassChip("Offline first", selected = true)
                    GlassChip("No tracking")
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassChip("Editorially shaped")
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(Modifier.weight(1f), formatCount(repo.totalEntries), "entries · ቃላት")
                StatTile(Modifier.weight(1f), formatCount(repo.totalSenses), "meanings · ትርጉሞች")
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(Modifier.weight(1f), "${repo.categoryCounts.size}", "topics · ርዕሶች")
                StatTile(Modifier.weight(1f), "${repo.sourceCounts.size}", "source corpora")
            }

            Spacer(Modifier.height(26.dp))
            Caption("What's inside · ይዘት")
            Spacer(Modifier.height(10.dp))
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(vertical = 4.dp)) {
                AboutFeature(Icons.Outlined.Translate, "Forgiving bilingual search", "Fidel homophones, variant spellings, Latin transliteration, inflected forms and fuzzy matching all resolve to the right entry.")
                AboutDivider()
                AboutFeature(Icons.Outlined.MenuBook, "Beyond glosses", "Senses with parts of speech, examples, idioms, derived forms, etymology, usage labels and cultural notes.")
                AboutDivider()
                AboutFeature(Icons.Outlined.GraphicEq, "Voice where available", "Android text-to-speech reads Amharic headwords and English examples using the voices installed on your device.")
                AboutDivider()
                AboutFeature(Icons.Outlined.CloudOff, "Quiet by design", "The entire dictionary is bundled. Nothing is uploaded, no account is needed, and saved words stay on this phone.")
            }

            Spacer(Modifier.height(26.dp))
            Caption("Sources & licences · ምንጮች")
            Spacer(Modifier.height(10.dp))
            repo.sourceCounts.forEach { (key, count) ->
                val meta = sourceLabels[key] ?: Triple(key, "Imported lexical data.", "See project documentation")
                GlassCard(
                    Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(meta.first, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp), modifier = Modifier.weight(1f))
                        Text(formatCount(count), style = MaterialTheme.typography.labelSmall, color = ZemenColors.Mint)
                    }
                    Spacer(Modifier.height(5.dp))
                    Text(meta.second, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    GlassChip(meta.third, selected = true, accent = ZemenColors.Lavender)
                }
                Spacer(Modifier.height(9.dp))
            }

            Spacer(Modifier.height(18.dp))
            GlassCard(
                Modifier.fillMaxWidth(),
                tint = ZemenColors.Amber,
                alpha = 0.05f,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Description, contentDescription = null, tint = ZemenColors.Amber, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Licensing in plain language", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    "Wiktionary-derived content is available under CC BY-SA 4.0 and the GFDL; adaptations remain share-alike. Academy and Admas data are CC0 (public domain). Zemen does not claim ownership of imported lexical material. Attribution does not imply endorsement by the source projects.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZemenColors.TextSecondary,
                )
            }

            Spacer(Modifier.height(12.dp))
            GlassCard(
                Modifier.fillMaxWidth(),
                tint = ZemenColors.Lavender,
                alpha = 0.04f,
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = ZemenColors.Lavender, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("On accuracy", style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    "A dictionary is a living argument about language. Imported data has been cleaned, merged and ranked, but may still contain gaps or errors. Corrections and regional usage notes are welcome — this is a lexicon made to grow.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZemenColors.TextSecondary,
                )
            }

            Spacer(Modifier.height(26.dp))
            Caption("Developer · አዘጋጅ")
            Spacer(Modifier.height(10.dp))
            GlassCard(
                Modifier.fillMaxWidth(),
                tint = ZemenColors.Mint,
                alpha = 0.05f,
                contentPadding = PaddingValues(18.dp),
            ) {
                val context = LocalContext.current
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ZemenColors.Mint.copy(alpha = 0.95f), ZemenColors.Aqua.copy(alpha = 0.7f)))),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "ቢ",
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = Ethiopic, fontWeight = FontWeight.Bold),
                            color = ZemenColors.OnAccent,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Binyiam Gelebo", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Developer · Zemen Dictionary",
                            style = MaterialTheme.typography.bodySmall,
                            color = ZemenColors.TextTertiary,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                ContactRow(Icons.Outlined.MailOutline, "biniamgelebo@gmail.com") {
                    try {
                        context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:biniamgelebo@gmail.com")))
                    } catch (_: Throwable) {
                    }
                }
                ContactRow(Icons.Outlined.Phone, "0963132597") {
                    try {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:0963132597")))
                    } catch (_: Throwable) {
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Caption("Craft · ጥበብ")
            Spacer(Modifier.height(9.dp))
            Text(
                "Built with Kotlin and Jetpack Compose. Typefaces: Manrope by the Manrope project and Noto Sans Ethiopic by Google, both under the SIL Open Font License 1.1. Design language: liquid glass, deep ink, and Ethiopian light.",
                style = MaterialTheme.typography.bodySmall,
                color = ZemenColors.TextTertiary,
            )
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Public, contentDescription = null, tint = ZemenColors.TextTertiary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Data snapshot: ${repo.generated.ifBlank { "2026" }} · schema ${repo.version}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZemenColors.TextTertiary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Security, contentDescription = null, tint = ZemenColors.TextTertiary, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "No analytics · no network permission · no account",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZemenColors.TextTertiary,
                )
            }
            Spacer(Modifier.height(28.dp))
            Text(
                "ለአማርኛ ቋንቋ ፍቅር።",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = Ethiopic),
                color = ZemenColors.Mint,
            )
            Text(
                "For the love of Amharic.",
                style = MaterialTheme.typography.labelSmall,
                color = ZemenColors.TextTertiary,
            )
            Spacer(Modifier.height(36.dp))
        }
    }
}

@Composable
private fun ContactRow(icon: ImageVector, value: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = ZemenColors.Mint, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(10.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
    }
}

@Composable
private fun StatTile(modifier: Modifier, value: String, label: String) {
    GlassCard(modifier, shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(15.dp), alpha = 0.06f) {
        Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp), color = ZemenColors.Mint)
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary)
    }
}

@Composable
private fun Caption(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp),
        color = ZemenColors.TextTertiary,
    )
}

@Composable
private fun AboutFeature(icon: ImageVector, title: String, body: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(ZemenColors.Mint.copy(alpha = 0.09f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = ZemenColors.Mint, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp))
            Spacer(Modifier.height(3.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
        }
    }
}

@Composable
private fun AboutDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(ZemenColors.Divider)
    )
}
