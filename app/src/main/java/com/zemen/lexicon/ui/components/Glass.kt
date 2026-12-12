package com.zemen.lexicon.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zemen.lexicon.ui.theme.Ethiopic
import com.zemen.lexicon.ui.theme.Manrope
import com.zemen.lexicon.ui.theme.ZemenColors
import java.util.Locale

@Composable
fun LiquidBackground(
    modifier: Modifier = Modifier,
    animated: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "ambient")
    val t1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(22000, easing = LinearEasing), RepeatMode.Reverse),
        label = "blob1",
    )
    val t2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(28000, easing = LinearEasing), RepeatMode.Reverse),
        label = "blob2",
    )
    val t3 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(17000, easing = LinearEasing), RepeatMode.Reverse),
        label = "blob3",
    )
    // Respect the system "remove animations" accessibility setting.
    val context = LocalContext.current
    val motionScale = remember(context) {
        android.provider.Settings.Global.getFloat(
            context.contentResolver,
            android.provider.Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
    }
    val animate = if (animated && motionScale > 0f) 1f else 0f
    val mintAlpha = ZemenColors.BlobMintAlpha
    val lavenderAlpha = ZemenColors.BlobLavenderAlpha
    val aquaAlpha = ZemenColors.BlobAquaAlpha

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(
                Brush.linearGradient(
                    colors = listOf(
                        ZemenColors.BgTop,
                        ZemenColors.BgMid,
                        ZemenColors.BgBottom,
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
            )
            val tealCenter = Offset(size.width * (0.12f + 0.18f * t1 * animate), size.height * (0.12f + 0.06f * t2 * animate))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ZemenColors.Mint.copy(alpha = mintAlpha), ZemenColors.Mint.copy(alpha = mintAlpha * 0.2f), Color.Transparent),
                    center = tealCenter,
                    radius = size.minDimension * 0.75f,
                ),
                radius = size.minDimension * 0.75f,
                center = tealCenter,
            )
            val purpleCenter = Offset(size.width * (0.92f - 0.16f * t2 * animate), size.height * (0.28f + 0.10f * t3 * animate))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ZemenColors.Lavender.copy(alpha = lavenderAlpha), ZemenColors.Lavender.copy(alpha = lavenderAlpha * 0.17f), Color.Transparent),
                    center = purpleCenter,
                    radius = size.minDimension * 0.70f,
                ),
                radius = size.minDimension * 0.70f,
                center = purpleCenter,
            )
            val blueCenter = Offset(size.width * (0.66f + 0.10f * t3 * animate), size.height * (0.94f - 0.08f * t1 * animate))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ZemenColors.Aqua.copy(alpha = aquaAlpha), ZemenColors.Aqua.copy(alpha = aquaAlpha * 0.15f), Color.Transparent),
                    center = blueCenter,
                    radius = size.minDimension * 0.72f,
                ),
                radius = size.minDimension * 0.72f,
                center = blueCenter,
            )
            drawRect(
                Brush.radialGradient(
                    colors = listOf(Color.Transparent, ZemenColors.Vignette),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.maxDimension * 0.85f,
                )
            )
        }
        CompositionLocalProvider(LocalContentColor provides ZemenColors.TextPrimary) {
            content()
        }
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(28.dp),
    contentPadding: androidx.compose.foundation.layout.PaddingValues = androidx.compose.foundation.layout.PaddingValues(20.dp),
    tint: Color = Color.White,
    alpha: Float = 0.085f,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else Modifier
    val dark = ZemenColors.isDark
    val fillColors = if (dark) {
        listOf(
            tint.copy(alpha = alpha + 0.06f),
            tint.copy(alpha = alpha * 0.55f),
            tint.copy(alpha = alpha + 0.02f),
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.88f),
            tint.copy(alpha = (alpha * 0.55f).coerceAtLeast(0.025f)),
            Color.White.copy(alpha = 0.80f),
        )
    }
    val borderColors = if (dark) {
        listOf(
            Color.White.copy(alpha = 0.50f),
            Color.White.copy(alpha = 0.08f),
            Color.White.copy(alpha = 0.26f),
        )
    } else {
        listOf(
            ZemenColors.Highlight.copy(alpha = 0.18f),
            ZemenColors.GlassBorder,
            ZemenColors.Highlight.copy(alpha = 0.12f),
        )
    }
    Box(
        modifier = modifier
            .shadow(
                elevation = if (dark) 22.dp else 10.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = if (dark) 0.35f else 0.10f),
                spotColor = Color.Black.copy(alpha = if (dark) 0.42f else 0.12f),
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = fillColors,
                    start = Offset.Zero,
                    end = Offset(900f, 1400f),
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = borderColors,
                    start = Offset.Zero,
                    end = Offset(1200f, 900f),
                ),
                shape = shape,
            )
            .then(clickModifier)
    ) {
        // Specular sheen: a diagonal light sweep across the glass.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = if (dark) 0.04f else 0.10f),
                            Color.Transparent,
                            Color.White.copy(alpha = if (dark) 0.01f else 0.03f),
                        ),
                        start = Offset.Zero,
                        end = Offset(900f, 1600f),
                    )
                )
        )
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 1.dp)
                .fillMaxWidth(0.72f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            ZemenColors.Highlight.copy(alpha = if (dark) 0.55f else 0.14f),
                            Color.Transparent,
                        )
                    )
                )
        )
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    tint: Color = ZemenColors.TextPrimary,
    active: Boolean = false,
    iconSize: Dp = 20.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                if (active) {
                    Brush.linearGradient(listOf(ZemenColors.Mint.copy(alpha = 0.32f), ZemenColors.Aqua.copy(alpha = 0.16f)))
                } else if (ZemenColors.isDark) {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.035f)))
                } else {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.76f), ZemenColors.GlassFill))
                }
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        if (ZemenColors.isDark) Color.White.copy(alpha = if (active) 0.55f else 0.26f) else ZemenColors.GlassBorder,
                        if (ZemenColors.isDark) Color.White.copy(alpha = 0.04f) else ZemenColors.GlassBorder.copy(alpha = 0.03f),
                    )
                ),
                CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription, tint = if (active) ZemenColors.Mint else tint, modifier = Modifier.size(iconSize))
    }
}

@Composable
fun AccentButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(ZemenColors.Mint, ZemenColors.Aqua)))
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = ZemenColors.OnAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = ZemenColors.OnAccent,
        )
    }
}

@Composable
fun GlassChip(
    text: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    leading: ImageVector? = null,
    accent: Color = ZemenColors.Mint,
    onClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) {
                    accent.copy(alpha = if (ZemenColors.isDark) 0.22f else 0.12f)
                } else {
                    ZemenColors.GlassFill
                }
            )
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.55f) else ZemenColors.GlassBorder,
                RoundedCornerShape(50),
            )
            .semantics { this.selected = selected }
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Icon(
                leading,
                contentDescription = null,
                tint = if (selected) accent else ZemenColors.TextSecondary,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text,
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.2.sp),
            color = if (selected) accent else ZemenColors.TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    overline: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            if (overline != null) {
                Text(
                    overline,
                    style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.2.sp),
                    color = ZemenColors.Mint.copy(alpha = 0.9f),
                )
                Spacer(Modifier.height(3.dp))
            }
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
        if (actionLabel != null && onAction != null) {
            Text(
                actionLabel,
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.2.sp),
                color = ZemenColors.Mint,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun GlassSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onClear: () -> Unit = { onValueChange("") },
    onSearch: () -> Unit = {},
) {
    val hasAmharic = value.any { it in '\u1200'..'\u137F' }
    val dark = ZemenColors.isDark
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (dark) {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.13f), Color.White.copy(alpha = 0.04f)))
                } else {
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.88f), Color.White.copy(alpha = 0.62f)))
                }
            )
            .border(1.dp, if (dark) Color.White.copy(alpha = 0.22f) else ZemenColors.GlassBorder, RoundedCornerShape(22.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Outlined.Search,
            contentDescription = null,
            tint = ZemenColors.Mint.copy(alpha = 0.9f),
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = if (hasAmharic) Ethiopic else Manrope,
                    fontSize = if (hasAmharic) 18.sp else 16.sp,
                    color = ZemenColors.TextPrimary,
                ),
                cursorBrush = SolidColor(ZemenColors.Mint),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
                decorationBox = { inner ->
                    if (value.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ZemenColors.TextTertiary,
                        )
                    }
                    inner()
                },
            )
        }
        if (value.isNotEmpty()) {
            Icon(
                Icons.Outlined.Close,
                contentDescription = "Clear search",
                tint = ZemenColors.TextSecondary,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClear)
                    .padding(11.dp),
            )
        }
    }
}

@Composable
fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = ZemenColors.TextSecondary,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(ZemenColors.GlassFill)
            .border(1.dp, ZemenColors.GlassBorder, RoundedCornerShape(50))
            .padding(horizontal = 9.dp, vertical = 4.dp),
    ) {
        Text(text.uppercase(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.5.sp), color = color)
    }
}

fun formatCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000f)
    count >= 10_000 -> String.format(Locale.US, "%.0fk", count / 1_000f)
    count >= 1_000 -> String.format(Locale.US, "%.1fk", count / 1_000f)
    else -> count.toString()
}
