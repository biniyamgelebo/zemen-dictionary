package com.zemen.lexicon.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.ui.components.AccentButton
import com.zemen.lexicon.ui.components.GlassCard
import com.zemen.lexicon.ui.components.GlassChip
import com.zemen.lexicon.ui.components.formatCount
import com.zemen.lexicon.ui.theme.AmharicDisplay
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

@Composable
fun LoadingScreen(error: String? = null, onRetry: (() -> Unit)? = null) {
    val transition = rememberInfiniteTransition(label = "loader")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "rotate",
    )
    Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(150.dp)
                        .rotate(rotation)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(
                                    ZemenColors.Mint.copy(alpha = 0.0f),
                                    ZemenColors.Mint.copy(alpha = 0.55f),
                                    ZemenColors.Lavender.copy(alpha = 0.35f),
                                    Color.Transparent,
                                )
                            )
                        )
                )
                Box(
                    Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(ZemenColors.DeepInk, ZemenColors.Ink)))
                        .padding(1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "ዘ",
                        style = AmharicDisplay.copy(fontSize = 62.sp, lineHeight = 74.sp),
                        color = ZemenColors.TextPrimary,
                    )
                }
            }
            Spacer(Modifier.height(30.dp))
            Text("Zemen", style = MaterialTheme.typography.displayMedium)
            Text(
                "ዘመናዊ የአማርኛ–እንግሊዝኛ መዝገበ ቃላት",
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = Ethiopic, fontSize = 14.sp),
                color = ZemenColors.TextSecondary,
            )
            Spacer(Modifier.height(36.dp))
            if (error != null) {
                GlassCard(alpha = 0.06f) {
                    Text("The dictionary could not be opened", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(error, style = MaterialTheme.typography.bodySmall, color = ZemenColors.Danger)
                    Spacer(Modifier.height(14.dp))
                    if (onRetry != null) AccentButton("Try again", onRetry)
                }
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = ZemenColors.Mint,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Opening the lexicon…",
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
                    color = ZemenColors.TextTertiary,
                )
            }
        }
    }
}

@Composable
fun WelcomeScreen(totalEntries: Int, onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(ZemenColors.Mint.copy(alpha = 0.9f), ZemenColors.Aqua.copy(alpha = 0.7f))
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text("ዘ", style = MaterialTheme.typography.titleMedium.copy(fontFamily = Ethiopic, fontWeight = FontWeight.Bold), color = ZemenColors.OnAccent)
            }
            Spacer(Modifier.width(10.dp))
            Text("ZEMEN", style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.8.sp), color = ZemenColors.TextSecondary)
            Spacer(Modifier.weight(1f))
            GlassChip("OFFLINE · 24/7")
        }
        Spacer(Modifier.height(40.dp))
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(190.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(ZemenColors.Mint.copy(alpha = 0.22f), ZemenColors.Lavender.copy(alpha = 0.07f), Color.Transparent)
                        )
                    )
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "ሰላም",
                    style = AmharicDisplay.copy(fontSize = 54.sp, lineHeight = 68.sp, fontWeight = FontWeight.Medium),
                )
                Text(
                    "the word for peace",
                    style = MaterialTheme.typography.bodySmall,
                    color = ZemenColors.TextTertiary,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Every word,\ncarried with care.",
            style = MaterialTheme.typography.displayMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "A living Amharic–English dictionary with a glass-clear interface, deep cultural notes, pronunciation, and learning tools — all offline.",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = ZemenColors.TextSecondary,
        )
        Spacer(Modifier.height(28.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WelcomeFeature(Icons.Outlined.Search, "Search both ways", Modifier.weight(1f))
            WelcomeFeature(Icons.Outlined.CloudOff, "Fully offline", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            WelcomeFeature(Icons.Outlined.Translate, "Transliteration", Modifier.weight(1f))
            WelcomeFeature(Icons.Outlined.GraphicEq, "Amharic audio", Modifier.weight(1f))
        }
        Spacer(Modifier.height(26.dp))
        GlassCard(Modifier.fillMaxWidth(), alpha = 0.06f) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "${formatCount(totalEntries)} words",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        "Curated and sourced from open lexicography",
                        style = MaterialTheme.typography.bodySmall,
                        color = ZemenColors.TextTertiary,
                    )
                }
                Icon(Icons.Outlined.AutoStories, contentDescription = null, tint = ZemenColors.Amber)
            }
        }
        Spacer(Modifier.height(26.dp))
        AccentButton(
            text = "Step inside",
            onClick = onStart,
            icon = Icons.Outlined.ArrowForward,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            "No account. No ads. Your words stay on your device.",
            style = MaterialTheme.typography.labelSmall,
            color = ZemenColors.TextTertiary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun WelcomeFeature(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, modifier: Modifier = Modifier) {
    GlassCard(modifier, shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp), alpha = 0.055f) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = ZemenColors.Mint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), maxLines = 1)
        }
    }
}
