package com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** The two colours of the original logo. Both read the same in light and dark. */
val Ink = Color(0xFF1B282F)
val Gold = Color(0xFFE3BE4A)

private val LightColors = lightColorScheme(
    primary = Color(0xFF263238),
    onPrimary = Color.White,
    secondary = Color(0xFF765900),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF5E6B8),
    onSecondaryContainer = Color(0xFF3B2C00),
    background = Color(0xFFF7F8F9),
    onBackground = Color(0xFF172127),
    surface = Color(0xFFF7F8F9),
    onSurface = Color(0xFF172127),
    surfaceVariant = Color(0xFFDFE5E8),
    onSurfaceVariant = Color(0xFF4F5B62),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F3F5),
    surfaceContainer = Color(0xFFEBEEF1),
    surfaceContainerHigh = Color(0xFFE5E9EC),
    surfaceContainerHighest = Color(0xFFDFE4E8),
    outline = Color(0xFF75828A),
    outlineVariant = Color(0xFFD3DADE),
)

private val DarkColors = darkColorScheme(
    primary = Gold,
    onPrimary = Color(0xFF2B2000),
    secondary = Gold,
    onSecondary = Color(0xFF2B2000),
    secondaryContainer = Color(0xFF473A12),
    onSecondaryContainer = Color(0xFFF7E3A4),
    background = Color(0xFF10181D),
    onBackground = Color(0xFFE2E8EB),
    surface = Color(0xFF10181D),
    onSurface = Color(0xFFE2E8EB),
    surfaceVariant = Color(0xFF34424A),
    onSurfaceVariant = Color(0xFFA9B6BD),
    surfaceContainerLowest = Color(0xFF0B1115),
    surfaceContainerLow = Color(0xFF151F25),
    surfaceContainer = Color(0xFF19242A),
    surfaceContainerHigh = Color(0xFF212D34),
    surfaceContainerHighest = Color(0xFF2B383F),
    outline = Color(0xFF7F8D95),
    outlineVariant = Color(0xFF2E3B43),
)

/** Serif carries the literature; the default sans carries the interface. */
private val AppTypography = Typography().run {
    fun TextStyle.serif(weight: FontWeight = FontWeight.Normal) =
        copy(fontFamily = FontFamily.Serif, fontWeight = weight, letterSpacing = 0.sp)
    copy(
        displaySmall = displaySmall.serif().copy(letterSpacing = (-0.01).em),
        headlineLarge = headlineLarge.serif().copy(letterSpacing = (-0.01).em),
        headlineMedium = headlineMedium.serif(),
        headlineSmall = headlineSmall.serif(),
        titleLarge = titleLarge.serif(),
        titleMedium = titleMedium.serif().copy(fontSize = 17.sp),
    )
}

/**
 * Verse. Size and leading scale together with the reader's text size setting. Leading stays
 * untrimmed because each line is laid out on its own; add [VerseSpacing] between them so that
 * lines of verse sit further apart than the wrapped halves of a single one.
 */
fun poemTextStyle(scale: Float) = TextStyle(
    fontFamily = FontFamily.Serif,
    fontSize = 18.sp * scale,
    lineHeight = 25.sp * scale,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
)

val VerseSpacing = 5.dp

@Composable
fun JustPoetryTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
