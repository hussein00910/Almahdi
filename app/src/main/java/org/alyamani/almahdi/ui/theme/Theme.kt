package org.alyamani.almahdi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF14281D)
private val Leaf = Color(0xFF1F6F4A)
private val LeafLight = Color(0xFF8FD3AE)
private val Sand = Color(0xFFFBF7EE)
private val SandDark = Color(0xFF12140F)

private val LightColors = lightColorScheme(
    primary = Leaf,
    onPrimary = Color.White,
    primaryContainer = LeafLight,
    onPrimaryContainer = Ink,
    background = Sand,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
)

private val DarkColors = darkColorScheme(
    primary = LeafLight,
    onPrimary = Ink,
    primaryContainer = Leaf,
    onPrimaryContainer = Color.White,
    background = SandDark,
    onBackground = Color(0xFFE6E3DA),
    surface = Color(0xFF1B1E18),
    onSurface = Color(0xFFE6E3DA),
)

/**
 * Arabic religious prose is long-form reading: the body styles get extra line
 * height so diacritics are not cramped, and text is trimmed at neither edge so
 * paragraphs keep an even rhythm.
 */
private val ReadableTypography: Typography = Typography().let { base ->
    fun TextStyle.readable(multiplier: Float) = copy(
        lineHeight = (fontSize.value * multiplier).sp,
        lineHeightStyle = LineHeightStyle(
            alignment = LineHeightStyle.Alignment.Center,
            trim = LineHeightStyle.Trim.None,
        ),
    )
    base.copy(
        bodyLarge = base.bodyLarge.readable(1.9f),
        bodyMedium = base.bodyMedium.readable(1.9f),
        titleMedium = base.titleMedium.readable(1.6f),
        titleLarge = base.titleLarge.readable(1.5f),
    )
}

@Composable
fun AlmahdiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ReadableTypography,
        content = content,
    )
}
