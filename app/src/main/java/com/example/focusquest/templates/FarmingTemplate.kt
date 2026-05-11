package com.example.focusquest.game.templates

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.*

// ─── Shared Colors ────────────────────────────────────────────────────────────

private val SkyDawn    = Color(0xFF0A1628)
private val SkyMid     = Color(0xFF1A2A4A)
private val SkyHorizon = Color(0xFF2A3A5A)
private val GroundDark = Color(0xFF1A1208)
private val GroundMid  = Color(0xFF2A1E0A)
private val CropGreen  = Color(0xFF00FF88)
private val CropDark   = Color(0xFF00AA44)
private val NeonGold   = Color(0xFFFFD700)
private val NeonOrange = Color(0xFFFF8800)
private val NeonGreen  = Color(0xFF44FF44)
private val SunGlow    = Color(0xFFFFAA00)
private val FenceWood  = Color(0xFF5C3A1A)
private val FenceLight = Color(0xFF8B5E2A)

// ─── Template ─────────────────────────────────────────────────────────────────

class FarmingTemplate : GameTemplate {
    override val name = "Farming"

    @Composable
    override fun RenderBackground() {
        val pulse = rememberInfiniteTransition(label = "bgPulse")

        val sunPulse by pulse.animateFloat(
            initialValue  = 0.6f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(1800, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "sun"
        )
        val windPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart),
            label         = "wind"
        )
        val starPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
            label         = "star"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawFarm(sunPulse = sunPulse, windPhase = windPhase, starPhase = starPhase)
        }
    }

    @Composable
    override fun RenderCorrectAnimation(ballPosition: Offset) {
        val burst = remember { Animatable(0f) }
        val ring2 = remember { Animatable(0f) }

        LaunchedEffect(ballPosition) {
            burst.snapTo(0f)
            ring2.snapTo(0f)
            burst.animateTo(1f, tween(350, easing = EaseOutCubic))
            ring2.animateTo(1f, tween(520, easing = EaseOutCubic))
        }

        val pulse = rememberInfiniteTransition(label = "correctPulse")
        val sunPulse by pulse.animateFloat(
            initialValue  = 0.7f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(1800, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "sun"
        )
        val windPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart),
            label         = "wind"
        )
        val starPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
            label         = "star"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawFarm(sunPulse = sunPulse, windPhase = windPhase, starPhase = starPhase)

            val r1 = burst.value * 88f
            val r2 = ring2.value * 128f
            if (r1 > 0f) {
                drawCircle(
                    color  = NeonGold.copy(alpha = (1f - burst.value) * 0.95f),
                    radius = r1,
                    center = ballPosition,
                    style  = Stroke(width = 5f)
                )
            }
            if (r2 > 0f) {
                drawCircle(
                    color  = NeonGreen.copy(alpha = (1f - ring2.value) * 0.6f),
                    radius = r2,
                    center = ballPosition,
                    style  = Stroke(width = 3f)
                )
            }

            val rayCount = 10
            for (i in 0 until rayCount) {
                val angle = (i * 36f) * (PI / 180f)
                val inner = burst.value * 26f
                val outer = burst.value * 68f
                drawLine(
                    color       = NeonGold.copy(alpha = (1f - burst.value) * 0.9f),
                    start       = Offset(
                        ballPosition.x + (inner * cos(angle)).toFloat(),
                        ballPosition.y + (inner * sin(angle)).toFloat()
                    ),
                    end         = Offset(
                        ballPosition.x + (outer * cos(angle)).toFloat(),
                        ballPosition.y + (outer * sin(angle)).toFloat()
                    ),
                    strokeWidth = 3f,
                    cap         = StrokeCap.Round
                )
            }

            for (i in 0..5) {
                val angle = (i * 60f + burst.value * 180f) * (PI / 180f)
                val dist  = burst.value * 55f
                val leafX = ballPosition.x + (dist * cos(angle)).toFloat()
                val leafY = ballPosition.y + (dist * sin(angle)).toFloat() - burst.value * 15f
                val leafA = (1f - burst.value) * 0.85f
                if (leafA > 0f) {
                    drawCircle(
                        color  = CropGreen.copy(alpha = leafA),
                        radius = 6f + i * 1.5f,
                        center = Offset(leafX, leafY)
                    )
                }
            }

            drawCircle(
                color  = NeonGold.copy(alpha = 0.28f * (1f - burst.value)),
                radius = 58f * burst.value,
                center = ballPosition
            )

            drawSeedOrb(center = ballPosition, radius = 22f, color = NeonGold)
        }
    }

    @Composable
    override fun RenderWrongAnimation(ballPosition: Offset) {
        val wobble = rememberInfiniteTransition(label = "wobble")
        val wobbleX by wobble.animateFloat(
            initialValue  = -4f,
            targetValue   = 4f,
            animationSpec = infiniteRepeatable(tween(85), RepeatMode.Reverse),
            label         = "wx"
        )

        val fade = remember { Animatable(1f) }
        LaunchedEffect(ballPosition) {
            fade.snapTo(1f)
            fade.animateTo(0.25f, tween(440, easing = EaseOutCubic))
        }

        val pulse = rememberInfiniteTransition(label = "wrongPulse")
        val sunPulse by pulse.animateFloat(
            initialValue  = 0.6f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(1800, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "sun"
        )
        val windPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2500, easing = LinearEasing), RepeatMode.Restart),
            label         = "wind"
        )
        val starPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Restart),
            label         = "star"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawFarm(sunPulse = sunPulse, windPhase = windPhase, starPhase = starPhase)

            val c = Offset(ballPosition.x + wobbleX, ballPosition.y)

            drawCircle(
                color  = Color(0xFF8B4513).copy(alpha = fade.value * 0.38f),
                radius = 62f,
                center = c
            )
            drawCircle(
                color  = Color(0xFFFF4444).copy(alpha = fade.value * 0.75f),
                radius = 45f,
                center = c,
                style  = Stroke(width = 4f)
            )

            val weedAngles = listOf(-60f, -30f, 0f, 30f, 60f, 90f, 120f, 150f)
            weedAngles.forEachIndexed { idx, angleDeg ->
                val angle = angleDeg * (PI / 180f)
                val len   = 28f + idx * 3f
                drawLine(
                    color       = Color(0xFF8B4513).copy(alpha = fade.value * 0.8f),
                    start       = c,
                    end         = Offset(
                        c.x + (len * cos(angle)).toFloat(),
                        c.y + (len * sin(angle)).toFloat()
                    ),
                    strokeWidth = 2.5f,
                    cap         = StrokeCap.Round
                )
                drawCircle(
                    color  = Color(0xFF556B2F).copy(alpha = fade.value * 0.7f),
                    radius = 4f,
                    center = Offset(
                        c.x + (len * cos(angle)).toFloat(),
                        c.y + (len * sin(angle)).toFloat()
                    )
                )
            }

            val xr = 18f
            listOf(
                Offset(c.x - xr, c.y - xr) to Offset(c.x + xr, c.y + xr),
                Offset(c.x + xr, c.y - xr) to Offset(c.x - xr, c.y + xr)
            ).forEach { (s, e) ->
                drawLine(
                    color       = Color(0xFFFF3333).copy(alpha = fade.value),
                    start       = s,
                    end         = e,
                    strokeWidth = 5f,
                    cap         = StrokeCap.Round
                )
            }

            drawSeedOrb(center = c, radius = 22f, color = Color(0xFFFF4444))
        }
    }
}

// ─── Farm Drawing ─────────────────────────────────────────────────────────────

private fun DrawScope.drawFarm(
    sunPulse:  Float,
    windPhase: Float,
    starPhase: Float
) {
    val w      = size.width
    val h      = size.height
    val horizY = h * 0.48f

    // Sky
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(SkyDawn, SkyMid, SkyHorizon),
            startY = 0f,
            endY   = horizY
        ),
        size = Size(w, horizY)
    )

    // Stars
    val starPositions = listOf(
        Offset(w * 0.10f, h * 0.05f), Offset(w * 0.25f, h * 0.12f),
        Offset(w * 0.40f, h * 0.04f), Offset(w * 0.55f, h * 0.09f),
        Offset(w * 0.65f, h * 0.03f), Offset(w * 0.30f, h * 0.18f),
        Offset(w * 0.75f, h * 0.14f), Offset(w * 0.88f, h * 0.06f)
    )
    starPositions.forEachIndexed { i, pos ->
        val twinkle = 0.4f + 0.6f * ((sin(starPhase + i * 1.3f) + 1f) / 2f)
        drawCircle(
            color  = Color.White.copy(alpha = twinkle * 0.8f),
            radius = 2f + (i % 3) * 1f,
            center = pos
        )
    }

    // Sun
    val sunX = w * 0.82f
    val sunY = h * 0.12f
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(SunGlow.copy(alpha = sunPulse * 0.4f), Color.Transparent),
            center = Offset(sunX, sunY),
            radius = 80f
        ),
        radius = 80f,
        center = Offset(sunX, sunY)
    )
    drawCircle(color = SunGlow.copy(alpha = 0.9f), radius = 32f, center = Offset(sunX, sunY))
    for (i in 0..7) {
        val angle = (i * 45f + sunPulse * 10f) * (PI / 180f)
        drawLine(
            color       = SunGlow.copy(alpha = sunPulse * 0.6f),
            start       = Offset((sunX + 40f * cos(angle)).toFloat(), (sunY + 40f * sin(angle)).toFloat()),
            end         = Offset((sunX + 55f * cos(angle)).toFloat(), (sunY + 55f * sin(angle)).toFloat()),
            strokeWidth = 3f,
            cap         = StrokeCap.Round
        )
    }

    // Horizon glow
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(Color.Transparent, SunGlow.copy(alpha = 0.18f * sunPulse)),
            startY = horizY * 0.6f,
            endY   = horizY
        ),
        size    = Size(w, horizY)
    )

    // Ground
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(GroundMid, GroundDark),
            startY = horizY,
            endY   = h
        ),
        topLeft = Offset(0f, horizY),
        size    = Size(w, h - horizY)
    )
    drawLine(
        color       = NeonGold.copy(alpha = 0.35f),
        start       = Offset(0f, horizY),
        end         = Offset(w, horizY),
        strokeWidth = 2.5f
    )

    // Crop rows
    val rowCount   = 5
    val rowStart   = horizY + 20f
    val rowSpacing = (h - rowStart - 30f) / rowCount
    for (row in 0 until rowCount) {
        val rowY     = rowStart + row * rowSpacing
        val rowDepth = row.toFloat() / rowCount

        drawLine(
            color       = Color(0xFF3A2A10).copy(alpha = 0.7f),
            start       = Offset(10f, rowY + 10f),
            end         = Offset(w - 10f, rowY + 10f),
            strokeWidth = 3f
        )

        val plantCount = 9
        for (col in 0 until plantCount) {
            val px       = w * (col + 0.5f) / plantCount
            val windSway = sin(windPhase + col * 0.6f + row * 0.8f).toFloat() * 3f
            val plantH   = 14f + rowDepth * 8f
            val leafColor = CropGreen.copy(alpha = 0.6f + rowDepth * 0.3f)
            val stemColor = CropDark.copy(alpha = 0.8f + rowDepth * 0.2f)

            drawLine(
                color       = stemColor,
                start       = Offset(px + windSway, rowY + 10f),
                end         = Offset(px + windSway * 0.3f, rowY + 10f - plantH),
                strokeWidth = 2.5f,
                cap         = StrokeCap.Round
            )
            drawLine(
                color       = leafColor,
                start       = Offset(px + windSway * 0.6f, rowY + 10f - plantH * 0.5f),
                end         = Offset(px - 8f + windSway, rowY + 10f - plantH * 0.7f),
                strokeWidth = 3f,
                cap         = StrokeCap.Round
            )
            drawLine(
                color       = leafColor,
                start       = Offset(px + windSway * 0.6f, rowY + 10f - plantH * 0.6f),
                end         = Offset(px + 8f + windSway, rowY + 10f - plantH * 0.8f),
                strokeWidth = 3f,
                cap         = StrokeCap.Round
            )
            drawCircle(
                color  = leafColor,
                radius = 5f + rowDepth * 3f,
                center = Offset(px + windSway * 0.2f, rowY + 10f - plantH)
            )
            drawCircle(
                brush  = Brush.radialGradient(
                    colors = listOf(CropGreen.copy(alpha = 0.15f + rowDepth * 0.2f), Color.Transparent),
                    center = Offset(px + windSway * 0.2f, rowY + 10f - plantH),
                    radius = 14f
                ),
                radius = 14f,
                center = Offset(px + windSway * 0.2f, rowY + 10f - plantH)
            )
        }
    }

    // Fence
    val postCount   = 10
    val postSpacing = w / postCount
    listOf(horizY - 18f, horizY - 4f).forEach { railY ->
        drawLine(color = FenceLight, start = Offset(0f, railY), end = Offset(w, railY), strokeWidth = 4f)
    }
    for (i in 0..postCount) {
        val px = i * postSpacing
        drawRoundRect(
            color        = FenceWood,
            topLeft      = Offset(px - 4f, horizY - 30f),
            size         = Size(8f, 36f),
            cornerRadius = CornerRadius(2f)
        )
        drawLine(
            color       = FenceLight,
            start       = Offset(px, horizY - 30f),
            end         = Offset(px, horizY - 38f),
            strokeWidth = 5f,
            cap         = StrokeCap.Round
        )
    }

    // Barn silhouette
    val barnX = w * 0.05f
    val barnY = horizY - 90f
    val barnW = 90f
    val barnH = 70f
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(Color(0xFF2A0A0A), Color(0xFF1A0505)),
            startY = barnY,
            endY   = barnY + barnH
        ),
        topLeft = Offset(barnX, barnY),
        size    = Size(barnW, barnH)
    )
    val roofPath = Path().apply {
        moveTo(barnX - 8f, barnY)
        lineTo(barnX + barnW / 2f, barnY - 40f)
        lineTo(barnX + barnW + 8f, barnY)
        close()
    }
    drawPath(path = roofPath, color = Color(0xFF1A0505))
    drawRoundRect(
        color        = Color(0xFF3A1010),
        topLeft      = Offset(barnX + barnW * 0.3f, barnY + barnH * 0.45f),
        size         = Size(barnW * 0.4f, barnH * 0.55f),
        cornerRadius = CornerRadius(3f)
    )
    drawCircle(
        color  = NeonOrange.copy(alpha = 0.5f),
        radius = 8f,
        center = Offset(barnX + barnW * 0.5f, barnY + barnH * 0.28f)
    )

    // Ambient glow
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(NeonGreen.copy(alpha = 0.06f), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.75f),
            radius = w * 0.5f
        ),
        radius = w * 0.5f,
        center = Offset(w * 0.5f, h * 0.75f)
    )
}

// ─── Seed Orb ─────────────────────────────────────────────────────────────────

private fun DrawScope.drawSeedOrb(center: Offset, radius: Float, color: Color) {
    drawOval(
        color   = Color(0x55000000),
        topLeft = Offset(center.x - radius * 1.2f, center.y + radius * 0.75f),
        size    = Size(radius * 2.4f, radius * 0.55f)
    )
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.95f), color, color.copy(alpha = 0.4f)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.5f
        ),
        radius = radius,
        center = center
    )
    // Sprout stem
    drawLine(
        color       = GroundDark.copy(alpha = 0.85f),
        start       = Offset(center.x, center.y + radius * 0.25f),
        end         = Offset(center.x, center.y - radius * 0.55f),
        strokeWidth = radius * 0.14f,
        cap         = StrokeCap.Round
    )
    // Left leaf
    drawLine(
        color       = GroundDark.copy(alpha = 0.85f),
        start       = Offset(center.x, center.y - radius * 0.25f),
        end         = Offset(center.x - radius * 0.42f, center.y - radius * 0.48f),
        strokeWidth = radius * 0.18f,
        cap         = StrokeCap.Round
    )
    // Right leaf
    drawLine(
        color       = GroundDark.copy(alpha = 0.85f),
        start       = Offset(center.x, center.y - radius * 0.38f),
        end         = Offset(center.x + radius * 0.42f, center.y - radius * 0.55f),
        strokeWidth = radius * 0.18f,
        cap         = StrokeCap.Round
    )
    drawCircle(
        color  = Color.White.copy(alpha = 0.55f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f)
    )
    drawCircle(
        color  = color.copy(alpha = 0.8f),
        radius = radius,
        center = center,
        style  = Stroke(width = 2f)
    )
}