package com.zemen.lexicon.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WavingHand
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import com.zemen.lexicon.ui.theme.ZemenColors

/**
 * The dark theme can use airy pastels, but on pale glass those same tints lose
 * contrast. In the light theme each pastel is pulled toward deep ink so labels,
 * icons and chips stay readable.
 */
private fun themedAccent(base: Color): Color =
    if (ZemenColors.isDark) base else lerp(base, Color(0xFF06121A), 0.62f)

fun categoryColor(key: String): Color = when (key) {
    "technology" -> ZemenColors.Aqua
    "health" -> themedAccent(Color(0xFFFFA8B8))
    "business" -> ZemenColors.Amber
    "culture" -> ZemenColors.Lavender
    "nature" -> themedAccent(Color(0xFF9BE7A6))
    "food" -> themedAccent(Color(0xFFFFC38D))
    "education" -> themedAccent(Color(0xFFA9C4FF))
    "travel" -> themedAccent(Color(0xFF8CE5D8))
    "law" -> themedAccent(Color(0xFFE2B8FF))
    "family" -> themedAccent(Color(0xFFFFB7DC))
    "sports" -> themedAccent(Color(0xFFB7F08E))
    "language" -> themedAccent(Color(0xFF8DD8FF))
    "science" -> themedAccent(Color(0xFF9ED8FF))
    "greetings" -> themedAccent(Color(0xFFFFD08A))
    "body" -> themedAccent(Color(0xFFFFAF9E))
    "time" -> themedAccent(Color(0xFFC6B8FF))
    "agriculture" -> themedAccent(Color(0xFFC0E88A))
    "media" -> themedAccent(Color(0xFFA0C8FF))
    "emotions" -> themedAccent(Color(0xFFFFA3C7))
    "core" -> ZemenColors.Mint
    "grammar" -> themedAccent(Color(0xFF9FD0FF))
    "everyday" -> themedAccent(Color(0xFF7EDDBF))
    "slang" -> themedAccent(Color(0xFFB0B8FF))
    else -> ZemenColors.TextSecondary
}

fun categoryIcon(key: String): ImageVector = when (key) {
    "technology" -> Icons.Outlined.Memory
    "health" -> Icons.Outlined.FavoriteBorder
    "business" -> Icons.Outlined.Payments
    "culture" -> Icons.Outlined.AutoStories
    "nature" -> Icons.Outlined.Park
    "food" -> Icons.Outlined.Restaurant
    "education" -> Icons.Outlined.School
    "travel" -> Icons.Outlined.FlightTakeoff
    "law" -> Icons.Outlined.Gavel
    "family" -> Icons.Outlined.Groups
    "sports" -> Icons.Outlined.SportsSoccer
    "language" -> Icons.Outlined.Translate
    "science" -> Icons.Outlined.Science
    "greetings" -> Icons.Outlined.WavingHand
    "body" -> Icons.Outlined.Accessibility
    "time" -> Icons.Outlined.Schedule
    "agriculture" -> Icons.Outlined.Agriculture
    "media" -> Icons.Outlined.Newspaper
    "emotions" -> Icons.Outlined.Favorite
    "core" -> Icons.Outlined.Bolt
    "grammar" -> Icons.Outlined.Functions
    "slang" -> Icons.Outlined.ChatBubbleOutline
    "everyday" -> Icons.Outlined.Forum
    else -> Icons.Outlined.WbSunny
}

fun categoryLabel(key: String): String = when (key) {
    "everyday" -> "Everyday"
    "science" -> "Science"
    else -> key.replaceFirstChar { it.uppercase() }
}
