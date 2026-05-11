package com.example.focusquest.ui.screens.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Navy900 = Color(0xFF0B1120)
private val Navy800 = Color(0xFF121C30)
private val Gold400 = Color(0xFFFBBF24)
private val Gold300 = Color(0xFFFCD34D)

@Composable
fun SplashScreen(onFinished: () -> Unit) {

    // Auto-navigate after 2.5 seconds
    LaunchedEffect(Unit) {
        delay(2500)
        onFinished()
    }

    // Logo scale-in animation
    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue   = 1f,
            animationSpec = spring(dampingRatio = 0.5f, stiffness = 300f)
        )
    }

    // Subtitle fade-in
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(400)
        alpha.animateTo(1f, animationSpec = tween(800))
    }

    // Pulsing glow
    val pulse = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by pulse.animateFloat(
        initialValue = 0.3f, targetValue = 0.7f, label = "glow",
        animationSpec = infiniteRepeatable(
            animation  = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )
    val starAlpha by pulse.animateFloat(
        initialValue = 0.3f, targetValue = 1f, label = "star",
        animationSpec = infiniteRepeatable(
            animation  = tween(1400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )
    val floatY by pulse.animateFloat(
        initialValue = 0f, targetValue = -10f, label = "float",
        animationSpec = infiniteRepeatable(
            animation  = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Navy900, Navy800, Color(0xFF0D1829)))
            ),
        contentAlignment = Alignment.Center
    ) {
        // Background glow blob
        Box(
            modifier = Modifier
                .size(300.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Gold400.copy(alpha = glowAlpha * 0.15f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(50)
                )
        )

        // Floating stars
        Text("✦", color = Gold300.copy(alpha = starAlpha), fontSize = 20.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 100.dp, end = 32.dp).offset(y = floatY.dp))
        Text("✦", color = Color(0xFF34D399).copy(alpha = starAlpha * 0.6f), fontSize = 13.sp,
            modifier = Modifier.align(Alignment.TopStart).padding(top = 140.dp, start = 28.dp).offset(y = (-floatY).dp))
        Text("✦", color = Gold400.copy(alpha = starAlpha * 0.4f), fontSize = 10.sp,
            modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 160.dp, start = 40.dp).offset(y = floatY.dp))
        Text("✦", color = Color(0xFF818CF8).copy(alpha = starAlpha * 0.5f), fontSize = 16.sp,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = 200.dp, end = 36.dp).offset(y = (-floatY).dp))

        // Main content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.scale(scale.value)
        ) {
            // App icon
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .shadow(
                        elevation    = 32.dp,
                        shape        = RoundedCornerShape(28.dp),
                        ambientColor = Gold400.copy(alpha = 0.5f),
                        spotColor    = Gold400.copy(alpha = 0.6f)
                    )
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.linearGradient(listOf(Gold400, Color(0xFFF59E0B)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("⚔️", fontSize = 46.sp)
            }

            // App name
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "FocusQuest",
                    fontSize      = 38.sp,
                    fontWeight    = FontWeight.Black,
                    color         = Color.White,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Learn. Play. Level Up.",
                    fontSize  = 15.sp,
                    color     = Gold300.copy(alpha = alpha.value),
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Loading dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                repeat(3) { index ->
                    val dotAlpha by pulse.animateFloat(
                        initialValue = 0.2f, targetValue = 1f,
                        label        = "dot$index",
                        animationSpec = infiniteRepeatable(
                            animation   = tween(600, delayMillis = index * 200),
                            repeatMode  = RepeatMode.Reverse
                        )
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Gold400.copy(alpha = dotAlpha))
                    )
                }
            }
        }
    }
}