@file:OptIn(ExperimentalTextApi::class)

package com.zemen.lexicon.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.R

// Both bundled typefaces are variable fonts. Requesting the real weight axis
// gives crisp letterforms instead of the smeared look of synthetic bold.
private fun variableWeight(weight: Int) =
    FontVariation.Settings(FontVariation.weight(weight))

val Manrope = FontFamily(
    Font(R.font.manrope, FontWeight.Light, variationSettings = variableWeight(300)),
    Font(R.font.manrope, FontWeight.Normal, variationSettings = variableWeight(400)),
    Font(R.font.manrope, FontWeight.Medium, variationSettings = variableWeight(500)),
    Font(R.font.manrope, FontWeight.SemiBold, variationSettings = variableWeight(600)),
    Font(R.font.manrope, FontWeight.Bold, variationSettings = variableWeight(700)),
    Font(R.font.manrope, FontWeight.ExtraBold, variationSettings = variableWeight(800)),
)

val Ethiopic = FontFamily(
    Font(R.font.noto_sans_ethiopic, FontWeight.Light, variationSettings = variableWeight(300)),
    Font(R.font.noto_sans_ethiopic, FontWeight.Normal, variationSettings = variableWeight(400)),
    Font(R.font.noto_sans_ethiopic, FontWeight.Medium, variationSettings = variableWeight(500)),
    Font(R.font.noto_sans_ethiopic, FontWeight.SemiBold, variationSettings = variableWeight(600)),
    Font(R.font.noto_sans_ethiopic, FontWeight.Bold, variationSettings = variableWeight(700)),
    Font(R.font.noto_sans_ethiopic, FontWeight.ExtraBold, variationSettings = variableWeight(800)),
)

/**
 * Every colour in the product is resolved through this palette. Components and
 * screens read [ZemenColors], so switching light/dark recomposes the whole tree
 * without any screen needing to know which theme is active.
 */
data class ZemenPalette(
    val dark: Boolean,
    val ink: Color,
    val deepInk: Color,
    val ocean: Color,
    val mint: Color,
    val aqua: Color,
    val lavender: Color,
    val blush: Color,
    val amber: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val success: Color,
    val danger: Color,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val blobMintAlpha: Float,
    val blobLavenderAlpha: Float,
    val blobAquaAlpha: Float,
    val vignette: Color,
    val navTop: Color,
    val navBottom: Color,
    val navBorder: Color,
    val onAccent: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val highlight: Color,
    val divider: Color,
    val inset: Color,
    val surfaceElevated: Color,
)

private val DarkPalette = ZemenPalette(
    dark = true,
    ink = Color(0xFF05080F),
    deepInk = Color(0xFF081222),
    ocean = Color(0xFF0A1B2A),
    mint = Color(0xFF8DF5E2),
    aqua = Color(0xFF63D8FF),
    lavender = Color(0xFFC7A9FF),
    blush = Color(0xFFFFB9D0),
    amber = Color(0xFFFFD193),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFC8C8C8),
    textTertiary = Color(0xFF949494),
    success = Color(0xFF8DF5C0),
    danger = Color(0xFFFF9E9E),
    bgTop = Color(0xFF030812),
    bgMid = Color(0xFF071427),
    bgBottom = Color(0xFF061F23),
    blobMintAlpha = 0.20f,
    blobLavenderAlpha = 0.18f,
    blobAquaAlpha = 0.16f,
    vignette = Color(0xFF03050B).copy(alpha = 0.62f),
    navTop = Color(0xE6152137),
    navBottom = Color(0xD20D1626),
    navBorder = Color.White.copy(alpha = 0.32f),
    onAccent = Color(0xFF03110F),
    glassFill = Color.White.copy(alpha = 0.085f),
    glassBorder = Color.White.copy(alpha = 0.14f),
    highlight = Color.White,
    divider = Color.White.copy(alpha = 0.06f),
    inset = Color.Black.copy(alpha = 0.18f),
    surfaceElevated = Color(0xFF142033),
)

private val LightPalette = ZemenPalette(
    dark = false,
    ink = Color(0xFFF2F3F4),
    deepInk = Color(0xFFE9EBED),
    ocean = Color(0xFFDFE2E4),
    // Accents are deepened so small labels keep AA contrast on pale glass.
    mint = Color(0xFF087A6B),
    aqua = Color(0xFF1266A8),
    lavender = Color(0xFF5B45B8),
    blush = Color(0xFFA92F60),
    amber = Color(0xFF8A5A00),
    textPrimary = Color(0xFF111111),
    textSecondary = Color(0xFF484848),
    textTertiary = Color(0xFF6B6B6B),
    success = Color(0xFF0B6E45),
    danger = Color(0xFFB3261E),
    bgTop = Color(0xFFF8F8F9),
    bgMid = Color(0xFFEDEEF0),
    bgBottom = Color(0xFFE3E5E7),
    blobMintAlpha = 0.16f,
    blobLavenderAlpha = 0.13f,
    blobAquaAlpha = 0.13f,
    vignette = Color.White.copy(alpha = 0.30f),
    navTop = Color(0xF5FFFFFF),
    navBottom = Color(0xE8F2F3F4),
    navBorder = Color(0xFF111111).copy(alpha = 0.10f),
    onAccent = Color.White,
    glassFill = Color(0xFF111111).copy(alpha = 0.05f),
    glassBorder = Color(0xFF111111).copy(alpha = 0.12f),
    highlight = Color(0xFF111111),
    divider = Color(0xFF111111).copy(alpha = 0.08f),
    inset = Color(0xFF111111).copy(alpha = 0.06f),
    surfaceElevated = Color(0xFFFFFFFF),
)

object ZemenColors {
    internal var palette by mutableStateOf(DarkPalette)

    val isDark: Boolean get() = palette.dark
    val Ink: Color get() = palette.ink
    val DeepInk: Color get() = palette.deepInk
    val Ocean: Color get() = palette.ocean
    val Mint: Color get() = palette.mint
    val Aqua: Color get() = palette.aqua
    val Lavender: Color get() = palette.lavender
    val Blush: Color get() = palette.blush
    val Amber: Color get() = palette.amber
    val TextPrimary: Color get() = palette.textPrimary
    val TextSecondary: Color get() = palette.textSecondary
    val TextTertiary: Color get() = palette.textTertiary
    val Success: Color get() = palette.success
    val Danger: Color get() = palette.danger

    val BgTop: Color get() = palette.bgTop
    val BgMid: Color get() = palette.bgMid
    val BgBottom: Color get() = palette.bgBottom
    val BlobMintAlpha: Float get() = palette.blobMintAlpha
    val BlobLavenderAlpha: Float get() = palette.blobLavenderAlpha
    val BlobAquaAlpha: Float get() = palette.blobAquaAlpha
    val Vignette: Color get() = palette.vignette

    val NavTop: Color get() = palette.navTop
    val NavBottom: Color get() = palette.navBottom
    val NavBorder: Color get() = palette.navBorder
    val OnAccent: Color get() = palette.onAccent

    val GlassFill: Color get() = palette.glassFill
    val GlassBorder: Color get() = palette.glassBorder
    val Highlight: Color get() = palette.highlight
    val Divider: Color get() = palette.divider
    val Inset: Color get() = palette.inset
    val SurfaceElevated: Color get() = palette.surfaceElevated
}

private fun zemenTypography(p: ZemenPalette): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 52.sp,
        lineHeight = 56.sp,
        letterSpacing = (-1.6).sp,
        color = p.textPrimary,
    ),
    displayMedium = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 38.sp,
        lineHeight = 42.sp,
        letterSpacing = (-1.0).sp,
        color = p.textPrimary,
    ),
    headlineLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
        color = p.textPrimary,
    ),
    headlineMedium = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
        color = p.textPrimary,
    ),
    titleLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
        color = p.textPrimary,
    ),
    titleMedium = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
        color = p.textPrimary,
    ),
    bodyLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 25.sp,
        color = p.textPrimary,
    ),
    bodyMedium = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = p.textSecondary,
    ),
    bodySmall = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        letterSpacing = 0.1.sp,
        color = p.textTertiary,
    ),
    labelLarge = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        color = p.textPrimary,
    ),
    labelMedium = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = p.textSecondary,
    ),
    labelSmall = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.1.sp,
        color = p.textTertiary,
    ),
)

// Colours are intentionally inherited from LocalContentColor so these styles
// follow the active theme.
val AmharicDisplay = TextStyle(
    fontFamily = Ethiopic,
    fontWeight = FontWeight.SemiBold,
    fontSize = 46.sp,
    lineHeight = 60.sp,
    color = Color.Unspecified,
)

val AmharicMedium = TextStyle(
    fontFamily = Ethiopic,
    fontWeight = FontWeight.Medium,
    fontSize = 23.sp,
    lineHeight = 34.sp,
    color = Color.Unspecified,
)

val AmharicBody = TextStyle(
    fontFamily = Ethiopic,
    fontWeight = FontWeight.Normal,
    fontSize = 17.sp,
    lineHeight = 29.sp,
    color = Color.Unspecified,
)

private fun darkScheme(p: ZemenPalette) = darkColorScheme(
    primary = p.mint,
    onPrimary = p.onAccent,
    secondary = p.aqua,
    onSecondary = p.onAccent,
    tertiary = p.lavender,
    background = p.ink,
    onBackground = p.textPrimary,
    surface = Color(0xFF0D1626),
    onSurface = p.textPrimary,
    surfaceVariant = Color(0xFF182235),
    onSurfaceVariant = p.textSecondary,
    outline = Color(0xFF2B374D),
    error = p.danger,
)

private fun lightScheme(p: ZemenPalette) = lightColorScheme(
    primary = p.mint,
    onPrimary = Color.White,
    secondary = p.aqua,
    onSecondary = Color.White,
    tertiary = p.lavender,
    background = p.ink,
    onBackground = p.textPrimary,
    surface = Color(0xFFFFFFFF),
    onSurface = p.textPrimary,
    surfaceVariant = Color(0xFFEFEFEF),
    onSurfaceVariant = p.textSecondary,
    outline = Color(0xFFC4C4C4),
    error = p.danger,
)

@Composable
fun ZemenTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    // The palette is read by design-system components through ZemenColors.
    // Assigning before content makes the very first frame use the right colours.
    ZemenColors.palette = palette
    val typography = remember(palette) { zemenTypography(palette) }
    val scheme = remember(palette) { if (darkTheme) darkScheme(palette) else lightScheme(palette) }
    MaterialTheme(
        colorScheme = scheme,
        typography = typography,
        content = content,
    )
}
