package com.zemen.lexicon.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.zemen.lexicon.ui.components.SectionHeader
import com.zemen.lexicon.ui.theme.AmharicBody
import com.zemen.lexicon.ui.theme.AmharicDisplay
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.ZemenColors

@Composable
fun LearnScreen(vm: AppViewModel, onOpenEntry: (Entry) -> Unit) {
    var mode by rememberSaveable { mutableIntStateOf(0) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Practice", style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp, lineHeight = 38.sp))
                Text("ትምህርት · make the words yours", style = MaterialTheme.typography.bodySmall.copy(fontFamily = Ethiopic, fontSize = 12.sp), color = ZemenColors.TextTertiary)
            }
            GlassIconButton(
                Icons.Outlined.Shuffle,
                "Shuffle",
                {
                    if (mode == 0) vm.nextQuiz() else vm.refreshFlashcards()
                },
            )
        }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GlassChip(
                "Quiz · ፈተና",
                selected = mode == 0,
                leading = Icons.Outlined.Lightbulb,
                onClick = { mode = 0 },
            )
            GlassChip(
                "Cards · ካርዶች",
                selected = mode == 1,
                onClick = { mode = 1 },
            )
            Spacer(Modifier.weight(1f))
            Text(
                if (mode == 0) "meaning check" else "${vm.flashcards.size} cards",
                style = MaterialTheme.typography.labelSmall,
                color = ZemenColors.TextTertiary,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
        Spacer(Modifier.height(18.dp))
        if (mode == 0) {
            QuizPanel(vm, onOpenEntry)
        } else {
            FlashcardPanel(vm, onOpenEntry)
        }
        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun QuizPanel(vm: AppViewModel, onOpenEntry: (Entry) -> Unit) {
    val quiz = vm.quiz
    LaunchedEffect(quiz) {
        if (quiz == null) vm.nextQuiz()
    }
    if (quiz == null) {
        EmptyPractice("No quiz is ready yet", "The dictionary is still opening. Try again in a moment.")
        return
    }
    val entry = quiz.entry
    val accent = categoryColor(entry.category)
    var selected by remember(entry.id) { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableIntStateOf(0) }
    val isCorrect = selected == quiz.correct
    val haptics = LocalHapticFeedback.current

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("TRANSLATE THIS WORD", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp), color = accent)
        Spacer(Modifier.weight(1f))
        Text("$score / $answered correct", style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary)
    }
    Spacer(Modifier.height(10.dp))
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = accent,
        alpha = 0.07f,
        contentPadding = PaddingValues(22.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlassChip(categoryLabel(entry.category), leading = categoryIcon(entry.category), accent = accent, selected = true)
        }
        Spacer(Modifier.height(20.dp))
        Text(entry.am, style = AmharicDisplay.copy(fontSize = 42.sp, lineHeight = 54.sp), textAlign = TextAlign.Start)
        Spacer(Modifier.height(18.dp))
        Text(
            "What does it mean?",
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
            color = ZemenColors.TextSecondary,
        )
        Spacer(Modifier.height(12.dp))

        quiz.options.forEachIndexed { index, option ->
            val selectedThis = selected == index
            val correctOption = index == quiz.correct
            val borderColor = when {
                selected == null -> ZemenColors.GlassBorder
                correctOption -> ZemenColors.Success.copy(alpha = 0.75f)
                selectedThis -> ZemenColors.Danger.copy(alpha = 0.65f)
                else -> ZemenColors.GlassFill
            }
            val background = when {
                selected == null -> ZemenColors.GlassFill
                correctOption -> ZemenColors.Success.copy(alpha = 0.13f)
                selectedThis -> ZemenColors.Danger.copy(alpha = 0.11f)
                else -> ZemenColors.GlassFill.copy(alpha = 0.4f)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(15.dp))
                    .background(background)
                    .border(1.dp, borderColor, RoundedCornerShape(15.dp))
                    .clickable(enabled = selected == null) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        selected = index
                        answered++
                        if (index == quiz.correct) score++
                    }
                    .padding(horizontal = 13.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(if (selected != null && correctOption) ZemenColors.Success.copy(alpha = 0.25f) else ZemenColors.GlassFill),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        selected != null && correctOption -> Icon(Icons.Outlined.Check, contentDescription = null, tint = ZemenColors.Success, modifier = Modifier.size(14.dp))
                        selected != null && selectedThis -> Icon(Icons.Outlined.Close, contentDescription = null, tint = ZemenColors.Danger, modifier = Modifier.size(14.dp))
                        else -> Text(
                            ('A' + index).toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = ZemenColors.TextSecondary,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    option,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = ZemenColors.TextPrimary,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
        }

        AnimatedVisibility(
            visible = selected != null,
            enter = fadeIn() + slideInVertically { it / 3 },
            exit = fadeOut() + slideOutVertically { it / 3 },
        ) {
            Column {
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isCorrect) ZemenColors.Success.copy(alpha = 0.10f) else ZemenColors.Amber.copy(alpha = 0.09f))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            if (isCorrect) "Exactly right · ትክክል" else "Not quite · እንደገና ሞክር",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = if (isCorrect) ZemenColors.Success else ZemenColors.Amber,
                        )
                        if (!isCorrect) {
                            Spacer(Modifier.height(3.dp))
                            Text(
                                "The answer is “${quiz.options[quiz.correct]}”.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ZemenColors.TextSecondary,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    GlassChip(
                        "Open entry",
                        onClick = { onOpenEntry(entry) },
                        accent = accent,
                    )
                    Spacer(Modifier.weight(1f))
                    AccentButton(
                        "Next word",
                        onClick = {
                            vm.nextQuiz()
                            selected = null
                        },
                        icon = Icons.Outlined.ArrowForward,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(22.dp))
    GlassCard(
        Modifier.fillMaxWidth(),
        tint = ZemenColors.Lavender,
        alpha = 0.04f,
        contentPadding = PaddingValues(17.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = ZemenColors.Lavender, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(9.dp))
            Text("Learning tip", style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = ZemenColors.Lavender)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Say each word aloud, then use it in one sentence of your own. Recognition becomes recall much faster that way.",
            style = MaterialTheme.typography.bodySmall,
            color = ZemenColors.TextSecondary,
        )
    }
}

@Composable
private fun FlashcardPanel(vm: AppViewModel, onOpenEntry: (Entry) -> Unit) {
    val deck = vm.flashcards
    LaunchedEffect(Unit) {
        if (deck.isEmpty()) vm.refreshFlashcards()
    }
    if (deck.isEmpty()) {
        EmptyPractice("No cards yet", "A fresh deck is being shuffled.")
        return
    }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var revealed by rememberSaveable { mutableStateOf(false) }
    val safeIndex = index % deck.size
    val entry = deck[safeIndex]
    val accent = categoryColor(entry.category)
    val favorite = vm.isFavorite(entry.id)
    val progress = (safeIndex + 1f) / deck.size

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("CARD ${safeIndex + 1} OF ${deck.size}", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.3.sp), color = accent)
        Spacer(Modifier.weight(1f))
        Icon(
            if (favorite) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (favorite) "Remove saved word" else "Save word",
            tint = if (favorite) ZemenColors.Mint else ZemenColors.TextSecondary,
            modifier = Modifier.clip(CircleShape).clickable { vm.toggleFavorite(entry.id) }.padding(8.dp).size(18.dp),
        )
    }
    Spacer(Modifier.height(8.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(CircleShape)
            .background(ZemenColors.GlassFill)
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.85f), ZemenColors.Mint.copy(alpha = 0.7f))))
        )
    }
    Spacer(Modifier.height(16.dp))

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        tint = accent,
        alpha = 0.07f,
        contentPadding = PaddingValues(24.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GlassChip(categoryLabel(entry.category), leading = categoryIcon(entry.category), accent = accent, selected = true)
        }
        Spacer(Modifier.height(30.dp))
        Text(entry.am, style = AmharicDisplay.copy(fontSize = 46.sp, lineHeight = 60.sp))
        Spacer(Modifier.height(24.dp))
        AnimatedVisibility(visible = revealed, enter = fadeIn() + slideInVertically { it / 4 }) {
            Column {
                Box(Modifier.fillMaxWidth().height(1.dp).background(ZemenColors.Divider))
                Spacer(Modifier.height(16.dp))
                Text(
                    "MEANING",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                    color = ZemenColors.TextTertiary,
                )
                Spacer(Modifier.height(5.dp))
                Text(entry.english, style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp))
                Spacer(Modifier.height(6.dp))
                entry.primary?.let { sense ->
                    Text(sense.pos, style = MaterialTheme.typography.labelSmall, color = accent)
                    if (sense.examples.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ZemenColors.Inset)
                                .padding(12.dp)
                        ) {
                            Column {
                                Text(sense.examples.first().am, style = AmharicBody.copy(fontSize = 15.sp, lineHeight = 23.sp))
                                Spacer(Modifier.height(3.dp))
                                Text(sense.examples.first().en, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassChip("Open entry", onClick = { onOpenEntry(entry) }, accent = accent)
            Spacer(Modifier.weight(1f))
            if (!revealed) {
                AccentButton("Reveal", onClick = { revealed = true })
            } else {
                AccentButton(
                    "Next card",
                    onClick = {
                        revealed = false
                        index = (safeIndex + 1) % deck.size
                    },
                    icon = Icons.Outlined.ArrowForward,
                )
            }
        }
        if (revealed) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Was that easy or hard?", style = MaterialTheme.typography.labelSmall, color = ZemenColors.TextTertiary)
                Spacer(Modifier.weight(1f))
                Text(
                    "Shuffle deck",
                    style = MaterialTheme.typography.labelSmall,
                    color = ZemenColors.Mint,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            vm.refreshFlashcards()
                            index = 0
                            revealed = false
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    GlassCard(
        Modifier.fillMaxWidth(),
        tint = ZemenColors.Mint,
        alpha = 0.035f,
        contentPadding = PaddingValues(16.dp),
    ) {
        Text(
            "Tip · ምክር",
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.8.sp),
            color = ZemenColors.Mint,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Try to recall the meaning before revealing. The effort — even when you miss — is what builds memory.",
            style = MaterialTheme.typography.bodySmall,
            color = ZemenColors.TextSecondary,
        )
    }
}

@Composable
private fun EmptyPractice(title: String, subtitle: String) {
    GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ZemenColors.TextSecondary)
    }
}
