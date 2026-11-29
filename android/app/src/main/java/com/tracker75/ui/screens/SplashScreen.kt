package com.tracker75.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker75.ui.components.ShieldALogo
import com.tracker75.ui.theme.AttendoColors
import kotlinx.coroutines.delay

@Composable
fun CyberSplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.65f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.65f, stiffness = 260f)
        )
    }
    LaunchedEffect(Unit) {
        alpha.animateTo(1f, tween(340))
        delay(850)
        onFinished()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            }
        ) {
            ShieldALogo(size = 88.dp)
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "ATTENDO",
                color = AttendoColors.TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = AttendoColors.AccentSoft,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.border(0.9.dp, AttendoColors.AccentLine, RoundedCornerShape(20.dp))
            ) {
                Text(
                    text = "v12.0.0 • FIGMA MAKE EDITION",
                    color = AttendoColors.Indigo,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}
