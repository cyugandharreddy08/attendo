package com.tracker75.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker75.ui.theme.AttendoColors

object GlassMotion {
    // Matches motion.js spring physics
    val BouncySpring = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 380f
    )
    val SnappySpring = spring<Float>(
        dampingRatio = 0.80f,
        stiffness = 460f
    )
}

val SUBJECT_COLOR_PALETTE = listOf(
    "#6366F1", // Electric Indigo
    "#06B6D4", // Glacier Cyan
    "#10B981", // Emerald Mint
    "#F59E0B", // Solar Gold
    "#F43F5E", // Vivid Rose
    "#A855F7", // Royal Violet
    "#3B82F6", // Cobalt Blue
    "#EC4899"  // Magenta Pink
)

fun parseSubjectColor(hex: String?, fallback: Color = AttendoColors.Indigo): Color {
    if (hex.isNullOrBlank() || hex == "null") return fallback
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}

fun org.json.JSONObject.optCleanString(key: String, fallback: String = ""): String {
    if (isNull(key)) return fallback
    val v = optString(key, fallback)
    return if (v == "null" || v.isBlank()) fallback else v
}

fun Modifier.physicsPressable(
    enabled: Boolean = true,
    scaleDown: Float = 0.965f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) scaleDown else 1f,
        animationSpec = GlassMotion.BouncySpring,
        label = "physicsScale"
    )
    val haptic = LocalHapticFeedback.current

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled
        ) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        }
}

@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(AttendoColors.BottomWash)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AttendoColors.TopWash.copy(alpha = 0.75f), Color.Transparent),
                center = Offset(size.width * 0.25f, 0f),
                radius = size.height * 0.55f
            ),
            radius = size.height * 0.55f,
            center = Offset(size.width * 0.25f, 0f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(AttendoColors.CyanWash.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(size.width * 0.85f, size.height * 0.25f),
                radius = size.height * 0.45f
            ),
            radius = size.height * 0.45f,
            center = Offset(size.width * 0.85f, size.height * 0.25f)
        )
    }
}

@Composable
fun PageHeading(
    label: String,
    title: String,
    detail: String,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(),
                color = AttendoColors.Indigo,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.0.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                color = AttendoColors.TextPrimary,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.6).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                color = AttendoColors.TextSecondary,
                fontSize = 13.sp
            )
        }
        if (action != null) {
            Spacer(modifier = Modifier.width(12.dp))
            action()
        }
    }
}

@Composable
fun TileIcon(
    icon: ImageVector,
    tint: Color = AttendoColors.Indigo,
    bg: Color = AttendoColors.AccentSoft,
    size: Dp = 40.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(0.8.dp, tint.copy(alpha = 0.28f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    fg: Color,
    bg: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(0.8.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(fg))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    accentColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgBrush = Brush.verticalGradient(
        colors = listOf(
            accentColor?.copy(alpha = 0.16f) ?: Color(0xFF1A233A),
            AttendoColors.DeepSurface,
            Color(0xFF0A0E18)
        )
    )
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            accentColor?.copy(alpha = 0.68f) ?: Color(0x3CFFFFFF),
            accentColor?.copy(alpha = 0.16f) ?: AttendoColors.Line
        )
    )

    val baseModifier = modifier
        .then(if (onClick != null) Modifier.physicsPressable(onClick = onClick) else Modifier)
        .clip(shape)
        .background(bgBrush, shape)
        .border(1.dp, borderBrush, shape)
        .padding(contentPadding)

    Column(modifier = baseModifier, content = content)
}

@Composable
fun StaggeredEntrance(
    index: Int,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay((index.coerceAtMost(8) * 28).toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(220)) + slideInVertically(
            animationSpec = spring(dampingRatio = 0.80f, stiffness = 340f),
            initialOffsetY = { it / 6 }
        )
    ) {
        content()
    }
}

@Composable
fun AnimatedLiquidRing(
    percent: Int,
    targetPercent: Int = 75,
    size: Dp = 84.dp,
    strokeWidth: Dp = 7.dp,
    label: String? = null
) {
    val clamped = percent.coerceIn(0, 100)
    val animProgress = remember { Animatable(0f) }
    LaunchedEffect(clamped) {
        animProgress.animateTo(
            targetValue = clamped / 100f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = 200f)
        )
    }

    val ringColor = if (clamped >= targetPercent) AttendoColors.Emerald else AttendoColors.Rose

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)

            drawArc(
                color = AttendoColors.Line,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animProgress.value,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(animProgress.value * 100).toInt()}%",
                color = AttendoColors.TextPrimary,
                fontSize = if (size >= 80.dp) 19.sp else 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (label != null) {
                Text(
                    text = label,
                    color = AttendoColors.TextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
fun GlassActionPill(
    text: String,
    selected: Boolean,
    activeColor: Color,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    val bg = if (selected) activeColor.copy(alpha = 0.22f) else AttendoColors.ElevatedSurface
    val border = if (selected) activeColor.copy(alpha = 0.7f) else AttendoColors.Line
    val fg = if (selected) activeColor else AttendoColors.TextSecondary

    Row(
        modifier = modifier
            .physicsPressable(scaleDown = 0.94f, onClick = onClick)
            .clip(shape)
            .background(bg, shape)
            .border(0.9.dp, border, shape)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            if (text.isNotEmpty()) {
                Spacer(modifier = Modifier.width(5.dp))
            }
        }
        if (text.isNotEmpty()) {
            Text(
                text = text,
                color = fg,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ShieldALogo(size: Dp = 64.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val shield = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            lineTo(w * 0.90f, h * 0.20f)
            lineTo(w * 0.84f, h * 0.62f)
            quadraticBezierTo(w * 0.75f, h * 0.85f, w * 0.5f, h * 0.96f)
            quadraticBezierTo(w * 0.25f, h * 0.85f, w * 0.16f, h * 0.62f)
            lineTo(w * 0.10f, h * 0.20f)
            close()
        }

        drawPath(
            path = shield,
            brush = Brush.linearGradient(
                colors = listOf(AttendoColors.Selected, AttendoColors.Indigo)
            )
        )
        drawPath(
            path = shield,
            color = AttendoColors.Indigo.copy(alpha = 0.65f),
            style = Stroke(width = w * 0.035f, join = StrokeJoin.Round)
        )

        val letterA = Path().apply {
            moveTo(w * 0.50f, h * 0.26f)
            lineTo(w * 0.30f, h * 0.72f)
            lineTo(w * 0.39f, h * 0.72f)
            lineTo(w * 0.44f, h * 0.59f)
            lineTo(w * 0.56f, h * 0.59f)
            lineTo(w * 0.61f, h * 0.72f)
            lineTo(w * 0.70f, h * 0.72f)
            close()
        }
        drawPath(path = letterA, color = AttendoColors.TextPrimary)
        drawLine(
            color = AttendoColors.Selected,
            start = Offset(w * 0.45f, h * 0.52f),
            end = Offset(w * 0.55f, h * 0.52f),
            strokeWidth = w * 0.05f
        )
    }
}
