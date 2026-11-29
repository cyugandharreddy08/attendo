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

object AttendoColors {
    val ObsidianCanvas = Color(0xFF080A10)
    val DeepSurface = Color(0xFF101420)
    val ElevatedSurface = Color(0xFF171C2E)

    // True multi-stop glassmorphism tokens (from Figma Midnight Editorial Glass)
    val GlassTop = Color(0x22171C2E)
    val GlassMid = Color(0xB8171C2E)
    val GlassBottom = Color(0x9E101420)
    val GlassBorderTop = Color(0x38F8FAFC)
    val GlassBorderBottom = Color(0x10F8FAFC)

    // Refined Figma Midnight Editorial Palette
    val Indigo = Color(0xFF6D5DF6)
    val IndigoLight = Color(0xFF8B7FF9)
    val Violet = Color(0xFFA855F7)
    val Cyan = Color(0xFF22D3EE)
    val Emerald = Color(0xFF10B981)
    val Amber = Color(0xFFF59E0B)
    val Rose = Color(0xFFF43F5E)

    // Typography
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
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
    outline = AttendoColors.GlassBorderTop
)

val AttendoTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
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
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 0.4.sp,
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
