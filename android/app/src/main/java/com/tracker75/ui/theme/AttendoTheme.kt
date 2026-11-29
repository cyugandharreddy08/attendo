package com.tracker75.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Exact color & typography tokens exported from Figma Make (src.zip -> styles.css)
 */
object AttendoColors {
    val ObsidianCanvas = Color(0xFF101017)
    val TopWash = Color(0xFF261D39)
    val BottomWash = Color(0xFF0B0B11)

    val DeepSurface = Color(0xFF191A24)
    val ElevatedSurface = Color(0xFF202131)
    val Line = Color(0xFF303143)

    // Ink
    val TextPrimary = Color(0xFFF1EEF9)
    val TextSecondary = Color(0xFFABACC1)
    val TextMuted = Color(0xFF7B7D94)

    // Lavender Accent & Semantic Pastels
    val Indigo = Color(0xFFC5B2FF)        // --accent
    val IndigoLight = Color(0xFFC5B2FF)
    val AccentSoft = Color(0xFF33294B)    // --accent-soft
    val AccentLine = Color(0xFF574477)    // --accent-line
    val Selected = Color(0xFF58428C)      // --selected

    val Cyan = Color(0xFFC5B2FF)
    val Emerald = Color(0xFF92E2BD)       // --mint
    val MintSoft = Color(0xFF1D342E)      // --mint-soft
    val Amber = Color(0xFFEFCC94)         // --amber
    val AmberSoft = Color(0xFF342B24)     // --amber-soft
    val Rose = Color(0xFFF5ABBC)          // --rose
    val RoseSoft = Color(0xFF38252F)      // --rose-soft
    val Violet = Color(0xFFC5B2FF)

    // Compatibility tokens
    val GlassTop = Color(0xFF202131)
    val GlassMid = Color(0xFF191A24)
    val GlassBottom = Color(0xFF191A24)
    val GlassBorderTop = Color(0xFF303143)
    val GlassBorderBottom = Color(0xFF303143)
}

private val AttendoDarkScheme = darkColorScheme(
    primary = AttendoColors.Indigo,
    onPrimary = AttendoColors.ObsidianCanvas,
    secondary = AttendoColors.Emerald,
    onSecondary = AttendoColors.ObsidianCanvas,
    tertiary = AttendoColors.Amber,
    background = AttendoColors.ObsidianCanvas,
    surface = AttendoColors.DeepSurface,
    surfaceVariant = AttendoColors.ElevatedSurface,
    onBackground = AttendoColors.TextPrimary,
    onSurface = AttendoColors.TextPrimary,
    onSurfaceVariant = AttendoColors.TextSecondary,
    error = AttendoColors.Rose,
    outline = AttendoColors.Line
)

val AttendoTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        letterSpacing = (-0.2).sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.8.sp,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun AttendoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AttendoDarkScheme,
        typography = AttendoTypography,
        content = content
    )
}
