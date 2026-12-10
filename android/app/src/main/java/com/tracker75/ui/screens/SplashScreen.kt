package com.tracker75.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

private data class LightStreak(
    val xNorm: Float,
    val widthPx: Float,
    val speed: Float,
    val delay: Float,
    val color: Color,
    val alpha: Float
)

@Composable
fun CyberSplashScreen(onFinished: () -> Unit) {
    var elapsedSec by remember { mutableStateOf(0f) }
    var dismissed by remember { mutableStateOf(false) }

    val streaks = remember {
        val palette = listOf(
            Color(0xFF7C5CFF),
            Color(0xFF2EE6A6),
            Color(0xFF2A47D6),
            Color(0xFFB49EFF),
            Color(0xFFF7F8FC)
        )
        val rng = Random(42)
        List(42) { i ->
            val bandRatio = (i / 41f) * 2f - 1f
            LightStreak(
                xNorm = 0.5f + bandRatio * 0.52f,
                widthPx = 6f + rng.nextFloat() * 34f,
                speed = 0.9f + rng.nextFloat() * 1.4f,
                delay = abs(bandRatio) * 0.16f + rng.nextFloat() * 0.1f,
                color = palette[i % palette.size],
                alpha = 0.35f + rng.nextFloat() * 0.55f
            )
        }
    }

    LaunchedEffect(Unit) {
        val startNs = withFrameNanos { it }
        while (!dismissed) {
            val nowNs = withFrameNanos { it }
            val sec = (nowNs - startNs) / 1_000_000_000f
            elapsedSec = sec
            if (sec >= 3.85f) {
                dismissed = true
                onFinished()
                break
            }
        }
    }

    fun clamp01(v: Float) = v.coerceIn(0f, 1f)
    fun easeOutCubic(t: Float) = 1f - (1f - t).pow(3)
    fun easeInExpo(t: Float) = if (t <= 0f) 0f else 2f.pow(10f * t - 10f)
    fun easeOutExpo(t: Float) = if (t >= 1f) 1f else 1f - 2f.pow(-10f * t)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020205))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!dismissed) {
                    dismissed = true
                    onFinished()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Fullscreen 120fps FX Canvas: Stage Radial + Volumetric + Flare + 3D 'A' + Light Streaks
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Stage radial backdrop
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0D0A1A), Color(0xFF040308), Color(0xFF010103)),
                    center = Offset(cx, cy),
                    radius = h * 0.65f
                )
            )

            // Volumetric Spotlight behind emblem
            val volAlpha = when {
                elapsedSec in 0.4f..1.55f -> easeOutExpo(clamp01((elapsedSec - 0.4f) / 1.0f)) * 0.40f
                elapsedSec in 1.55f..2.25f -> {
                    val zp = easeInExpo(clamp01((elapsedSec - 1.55f) / 0.62f))
                    0.40f * clamp01(1f - (zp - 0.35f) * 1.6f)
                }
                elapsedSec >= 2.2f -> easeOutExpo(clamp01((elapsedSec - 2.2f) / 0.85f)) * 0.28f
                else -> 0f
            }
            if (volAlpha > 0.005f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF7C5CFF).copy(alpha = volAlpha),
                            Color(0xFF2EE6A6).copy(alpha = volAlpha * 0.4f),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = w * 0.65f
                    ),
                    radius = w * 0.65f,
                    center = Offset(cx, cy)
                )
            }

            // BEAT 1 (0.0s - 1.1s): Anamorphic Horizontal Lens Flare Sweep
            if (elapsedSec < 1.1f) {
                val flareP = clamp01(elapsedSec / 0.75f)
                val fadeOut = if (elapsedSec > 0.7f) clamp01(1f - (elapsedSec - 0.7f) / 0.4f) else 1f
                val alpha = easeOutCubic(flareP) * fadeOut
                val flareW = w * (0.05f + easeOutExpo(flareP) * 0.90f)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF7C5CFF).copy(alpha = 0.55f * alpha),
                            Color.White.copy(alpha = 0.95f * alpha),
                            Color(0xFF2EE6A6).copy(alpha = 0.65f * alpha),
                            Color.Transparent
                        ),
                        startX = cx - flareW / 2f,
                        endX = cx + flareW / 2f
                    ),
                    topLeft = Offset(cx - flareW / 2f, cy - 2.5f),
                    size = Size(flareW, 5f)
                )
            }

            // BEAT 2 & 3 (0.4s - 2.25s): 3D Sculptural 'A' Monogram Rise + Zoom-Through
            if (elapsedSec in 0.4f..2.25f) {
                val scale: Float
                val alpha: Float
                if (elapsedSec < 1.55f) {
                    val p = easeOutExpo(clamp01((elapsedSec - 0.4f) / 1.0f))
                    scale = 0.55f + p * 0.45f
                    alpha = clamp01((elapsedSec - 0.4f) / 0.4f)
                } else {
                    val zp = easeInExpo(clamp01((elapsedSec - 1.55f) / 0.62f))
                    scale = 1f + zp * 14f
                    alpha = clamp01(1f - (zp - 0.35f) * 1.6f)
                }

                if (alpha > 0.01f) {
                    val monoSize = 196.dp.toPx()
                    withTransform({
                        translate(left = cx - monoSize / 2f, top = cy - monoSize / 2f)
                        scale(scaleX = scale, scaleY = scale, pivot = Offset(monoSize / 2f, monoSize / 2f))
                    }) {
                        drawSculpturalA(monoSize, alpha)
                    }
                }
            }

            // BEAT 3B (1.62s - 2.75s): Prismatic Light-Curtain Streaks
            if (elapsedSec in 1.62f..2.75f) {
                val curtainTime = elapsedSec - 1.62f
                for (s in streaks) {
                    val localT = clamp01((curtainTime - s.delay) * s.speed / 0.78f)
                    if (localT <= 0f || localT >= 1f) continue
                    val fade = sin(localT * PI.toFloat())
                    val yHead = h * (1.15f - localT * 1.45f)
                    val streakH = h * (0.45f + s.speed * 0.35f)
                    val sx = s.xNorm * w

                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                s.color.copy(alpha = s.alpha * fade),
                                s.color.copy(alpha = s.alpha * 0.65f * fade),
                                Color.Transparent
                            ),
                            startY = yHead,
                            endY = yHead + streakH
                        ),
                        topLeft = Offset(sx - s.widthPx / 2f, yHead),
                        size = Size(s.widthPx, streakH),
                        blendMode = BlendMode.Plus
                    )
                }
            }
        }

        // BEAT 4 (2.2s+): Cinematic ATTENDO Wordmark Lockup
        if (elapsedSec >= 2.2f) {
            val wp = easeOutExpo(clamp01((elapsedSec - 2.2f) / 0.85f))
            val wordAlpha = clamp01((elapsedSec - 2.2f) / 0.35f)
            val wordScale = 1.24f - wp * 0.24f
            val ruleP = easeOutCubic(clamp01((elapsedSec - 2.48f) / 0.6f))
            val subAlpha = clamp01((elapsedSec - 2.65f) / 0.5f)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = wordScale
                        scaleY = wordScale
                        alpha = wordAlpha
                    }
                    .padding(horizontal = 24.dp)
            ) {
                // Mini Sculptural 'A' Badge
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xE0121118))
                        .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(30.dp)) {
                        drawSculpturalA(size.width, 1f)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "ATTENDO",
                    color = Color(0xFFF7F8FC),
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (14f - wp * 5f).sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Expanding gradient rule
                Box(
                    modifier = Modifier
                        .width((210f * ruleP).dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xFF7C5CFF),
                                    Color(0xFF2EE6A6),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "PRECISION ATTENDANCE · v13.0.0",
                    color = Color(0xFF9897A6).copy(alpha = subAlpha),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    letterSpacing = 3.sp
                )
            }
        }
    }
}

private fun DrawScope.drawSculpturalA(boxSize: Float, alpha: Float) {
    val s = boxSize / 200f
    fun pt(x: Float, y: Float) = Offset(x * s, y * s)

    // Outer orbital hairline
    drawCircle(
        color = Color.White.copy(alpha = 0.09f * alpha),
        radius = 88f * s,
        center = pt(100f, 100f),
        style = Stroke(width = 1.2f * s)
    )

    // Left Pillar: Sapphire -> Electric Violet -> Lavender
    val leftPillar = Path().apply {
        moveTo(36f * s, 166f * s)
        lineTo(84f * s, 32f * s)
        lineTo(108f * s, 32f * s)
        lineTo(62f * s, 166f * s)
        close()
    }
    drawPath(
        path = leftPillar,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF2234A8).copy(alpha = alpha),
                Color(0xFF6948F5).copy(alpha = alpha),
                Color(0xFFB49EFF).copy(alpha = alpha)
            ),
            start = pt(36f, 166f),
            end = pt(108f, 32f)
        )
    )

    // Right Pillar: Lavender -> Royal Violet -> Deep Violet
    val rightPillar = Path().apply {
        moveTo(92f * s, 32f * s)
        lineTo(116f * s, 32f * s)
        lineTo(164f * s, 166f * s)
        lineTo(138f * s, 166f * s)
        close()
    }
    drawPath(
        path = rightPillar,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF9E87FF).copy(alpha = alpha),
                Color(0xFF5A38D4).copy(alpha = alpha),
                Color(0xFF1B1447).copy(alpha = alpha)
            ),
            start = pt(92f, 32f),
            end = pt(164f, 166f)
        )
    )

    // Crossbar Checkmark Ribbon: Luminous Emerald -> Mint
    val checkRibbon = Path().apply {
        moveTo(58f * s, 108f * s)
        lineTo(74f * s, 94f * s)
        lineTo(98f * s, 118f * s)
        lineTo(148f * s, 66f * s)
        lineTo(164f * s, 82f * s)
        lineTo(98f * s, 148f * s)
        close()
    }
    drawPath(
        path = checkRibbon,
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF179C70).copy(alpha = alpha),
                Color(0xFF2EE6A6).copy(alpha = alpha),
                Color(0xFFA8FFDF).copy(alpha = alpha)
            ),
            start = pt(58f, 148f),
            end = pt(164f, 66f)
        )
    )
}
