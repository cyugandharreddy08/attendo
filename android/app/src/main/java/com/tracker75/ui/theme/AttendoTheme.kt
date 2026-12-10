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
 * Obsidian Electric — High-contrast strategic color system (v13.0.0)
 */
object AttendoColors {
    val ObsidianCanvas = Color(0xFF06080F)
    val TopWash = Color(0xFF1E1B4B)       // Deep electric indigo wash
    val CyanWash = Color(0xFF083344)      // Deep ocean cyan wash
    val BottomWash = Color(0xFF06080F)

    val DeepSurface = Color(0xFF0F1422)   // Rich slate-navy
    val ElevatedSurface = Color(0xFF161E33)
    val Line = Color(0xFF263252)

    // High-Contrast Ink
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    // Electric Accents & Semantic Jewels
    val Indigo = Color(0xFF6366F1)
    val IndigoLight = Color(0xFF818CF8)
    val AccentSoft = Color(0xFF1E1B4B)
    val AccentLine = Color(0xFF4F46E5)
    val Selected = Color(0xFF4F46E5)

    val Cyan = Color(0xFF22D3EE)
    val Emerald = Color(0xFF10B981)
    val MintSoft = Color(0xFF0D2B24)
    val Amber = Color(0xFFF59E0B)
    val AmberSoft = Color(0xFF2B200B)
    val Rose = Color(0xFFF43F5E)
    val RoseSoft = Color(0xFF2D111C)
    val Violet = Color(0xFFA855F7)

    // Surface Tokens
    val GlassTop = Color(0xFF161E33)
    val GlassMid = Color(0xFF0F1422)
    val GlassBottom = Color(0xFF0B0F1A)
    val GlassBorderTop = Color(0xFF334166)
    val GlassBorderBottom = Color(0xFF1E2942)
}

private val AttendoDarkScheme = darkColorScheme(
    primary = AttendoColors.IndigoLight,
    onPrimary = Color.White,
    secondary = AttendoColors.Cyan,
    onSecondary = AttendoColors.ObsidianCanvas,
    tertiary = AttendoColors.Emerald,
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
