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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.*

// ─── Shared Colors ────────────────────────────────────────────────────────────

private val StageDark    = Color(0xFF0D0D1A)
private val StageMid     = Color(0xFF1A1030)
private val StageFloor   = Color(0xFF120A25)
private val NeonPurple   = Color(0xFFBB44FF)
private val NeonCyan     = Color(0xFF00FFEE)
private val NeonGold     = Color(0xFFFFD700)
private val NeonPink     = Color(0xFFFF44AA)
private val SpotlightYellow = Color(0xFFFFEE88)

// ─── Template ─────────────────────────────────────────────────────────────────

class MusicTemplate : GameTemplate {
    override val name = "Music"

    // ── Background: animated concert stage ───────────────────────────────────
    @Composable
    override fun RenderBackground() {
        val pulse = rememberInfiniteTransition(label = "bgPulse")

        val lightPulse by pulse.animateFloat(
            initialValue  = 0.18f,
            targetValue   = 0.38f,
            animationSpec = infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "lightPulse"
        )
        val scanX by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = 1f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label         = "scanX"
        )
        val eqPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
            label         = "eqPhase"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawConcertStage(
                lightAlpha = lightPulse,
                scanX      = scanX,
                eqPhase    = eqPhase,
                shakeOffset = 0f
            )
        }
    }

    // ── Correct: gold burst + note explosion ──────────────────────────────────
    @Composable
    override fun RenderCorrectAnimation(ballPosition: Offset) {
        val burst = remember { Animatable(0f) }
        val ring2 = remember { Animatable(0f) }

        LaunchedEffect(ballPosition) {
            burst.snapTo(0f)
            ring2.snapTo(0f)
            burst.animateTo(1f, tween(350, easing = EaseOutCubic))
            ring2.animateTo(1f, tween(500, easing = EaseOutCubic))
        }

        val pulse = rememberInfiniteTransition(label = "correctPulse")
        val lightPulse by pulse.animateFloat(
            initialValue  = 0.25f,
            targetValue   = 0.40f,
            animationSpec = infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "lp"
        )
        val eqPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
            label         = "eq"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawConcertStage(lightAlpha = lightPulse, scanX = 0.5f, eqPhase = eqPhase, shakeOffset = 0f)

            // Expanding gold rings
            val r1 = burst.value * 90f
            val r2 = ring2.value * 130f
            if (r1 > 0f) {
                drawCircle(
                    color  = NeonGold.copy(alpha = (1f - burst.value) * 0.9f),
                    radius = r1,
                    center = ballPosition,
                    style  = Stroke(width = 5f)
                )
            }
            if (r2 > 0f) {
                drawCircle(
                    color  = NeonPurple.copy(alpha = (1f - ring2.value) * 0.6f),
                    radius = r2,
                    center = ballPosition,
                    style  = Stroke(width = 3f)
                )
            }

            // Radial note burst lines
            val lineCount = 8
            for (i in 0 until lineCount) {
                val angle = (i * 360f / lineCount) * (PI / 180f)
                val lineLen = burst.value * 55f
                drawLine(
                    color       = NeonCyan.copy(alpha = (1f - burst.value) * 0.85f),
                    start       = ballPosition,
                    end         = Offset(
                        ballPosition.x + (lineLen * cos(angle)).toFloat(),
                        ballPosition.y + (lineLen * sin(angle)).toFloat()
                    ),
                    strokeWidth = 3f,
                    cap         = StrokeCap.Round
                )
            }

            // Core glow
            drawCircle(
                color  = NeonGold.copy(alpha = 0.35f * (1f - burst.value)),
                radius = 52f * burst.value,
                center = ballPosition
            )
            drawNoteOrb(center = ballPosition, radius = 20f, color = NeonGold)
        }
    }

    // ── Wrong: red static glitch burst ───────────────────────────────────────
    @Composable
    override fun RenderWrongAnimation(ballPosition: Offset) {
        val glitch = rememberInfiniteTransition(label = "glitch")
        val glitchX by glitch.animateFloat(
            initialValue  = -5f,
            targetValue   = 5f,
            animationSpec = infiniteRepeatable(tween(80), RepeatMode.Reverse),
            label         = "gx"
        )

        val fade = remember { Animatable(1f) }
        LaunchedEffect(ballPosition) {
            fade.snapTo(1f)
            fade.animateTo(0.3f, tween(400, easing = EaseOutCubic))
        }

        val pulse = rememberInfiniteTransition(label = "wrongPulse")
        val lightPulse by pulse.animateFloat(
            initialValue  = 0.18f,
            targetValue   = 0.35f,
            animationSpec = infiniteRepeatable(tween(900, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "lp"
        )
        val eqPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
            label         = "eq"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawConcertStage(lightAlpha = lightPulse, scanX = 0.5f, eqPhase = eqPhase, shakeOffset = 0f)

            val c = Offset(ballPosition.x + glitchX, ballPosition.y)

            // Red glow
            drawCircle(
                color  = Color(0xFFFF2222).copy(alpha = fade.value * 0.4f),
                radius = 58f,
                center = c
            )
            drawCircle(
                color  = Color(0xFFFF2222).copy(alpha = fade.value * 0.7f),
                radius = 42f,
                center = c,
                style  = Stroke(width = 4f)
            )

            // X mark
            val xr = 18f
            listOf(
                Offset(c.x - xr, c.y - xr) to Offset(c.x + xr, c.y + xr),
                Offset(c.x + xr, c.y - xr) to Offset(c.x - xr, c.y + xr)
            ).forEach { (start, end) ->
                drawLine(
                    color       = Color(0xFFFF3333).copy(alpha = fade.value),
                    start       = start,
                    end         = end,
                    strokeWidth = 5f,
                    cap         = StrokeCap.Round
                )
            }

            // Glitch offset bars
            for (i in 0..2) {
                val barY = c.y - 10f + i * 10f
                drawLine(
                    color       = NeonPink.copy(alpha = fade.value * 0.5f),
                    start       = Offset(c.x - 30f + glitchX * 2, barY),
                    end         = Offset(c.x + 30f + glitchX * 2, barY),
                    strokeWidth = 2f
                )
            }

            drawNoteOrb(center = c, radius = 20f, color = Color(0xFFFF4444))
        }
    }
}

// ─── Stage Drawing ────────────────────────────────────────────────────────────

private fun DrawScope.drawConcertStage(
    lightAlpha:  Float,
    scanX:       Float,
    eqPhase:     Float,
    shakeOffset: Float
) {
    val w = size.width
    val h = size.height

    // ── Sky / backdrop gradient ────────────────────────────────────────────
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(StageDark, StageMid, StageFloor),
            startY = 0f,
            endY   = h
        ),
        size = Size(w, h)
    )

    // ── Stage floor ────────────────────────────────────────────────────────
    val floorY = h * 0.72f
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(Color(0xFF1E0A40), Color(0xFF0A0515)),
            startY = floorY,
            endY   = h
        ),
        topLeft = Offset(0f, floorY),
        size    = Size(w, h - floorY)
    )

    // Floor reflection glow
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(NeonPurple.copy(alpha = 0.18f), Color.Transparent),
            startY = floorY,
            endY   = floorY + 60f
        ),
        topLeft = Offset(0f, floorY),
        size    = Size(w, 60f)
    )

    // Stage edge highlight
    drawLine(
        color       = NeonPurple.copy(alpha = 0.7f),
        start       = Offset(0f, floorY),
        end         = Offset(w, floorY),
        strokeWidth = 3f
    )

    // ── Spotlights ────────────────────────────────────────────────────────
    val spotColors = listOf(NeonPurple, NeonCyan, NeonPink, NeonGold, NeonCyan)
    val spotCount = 5
    for (i in 0 until spotCount) {
        val sx = w * (i + 1f) / (spotCount + 1f)

        // Lamp fixture
        drawCircle(
            color  = Color(0xFFCCCCCC),
            radius = 10f,
            center = Offset(sx, shakeOffset + 18f)
        )
        drawCircle(
            color  = spotColors[i % spotColors.size].copy(alpha = lightAlpha * 1.4f),
            radius = 14f,
            center = Offset(sx, shakeOffset + 18f)
        )

        // Cone beam
        val beamPath = Path().apply {
            moveTo(sx - 8f, shakeOffset + 28f)
            lineTo(sx + 8f, shakeOffset + 28f)
            lineTo(sx + 55f, floorY)
            lineTo(sx - 55f, floorY)
            close()
        }
        drawPath(
            path  = beamPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    spotColors[i % spotColors.size].copy(alpha = lightAlpha),
                    Color.Transparent
                ),
                startY = shakeOffset + 28f,
                endY   = floorY
            )
        )
    }

    // ── Scanning laser line ────────────────────────────────────────────────
    val laserX = w * scanX
    drawLine(
        brush       = Brush.verticalGradient(
            colors = listOf(Color.Transparent, NeonCyan.copy(alpha = 0.6f), Color.Transparent),
            startY = 0f,
            endY   = floorY
        ),
        start       = Offset(laserX, 0f),
        end         = Offset(laserX, floorY),
        strokeWidth = 2f
    )

    // ── Equalizer bars at the bottom ──────────────────────────────────────
    val barCount = 14
    val barW     = w / (barCount * 2f)
    val maxBarH  = h * 0.18f
    val eqColors = listOf(NeonPurple, NeonCyan, NeonPink, NeonGold)

    for (i in 0 until barCount) {
        val phase   = eqPhase + i * 0.5f
        val barH    = maxBarH * (0.3f + 0.7f * ((sin(phase.toDouble()) + 1.0) / 2.0).toFloat())
        val bx      = (i * 2 + 1) * barW
        val by      = h - barH - 10f
        val barColor = eqColors[i % eqColors.size]

        drawRoundRect(
            brush        = Brush.verticalGradient(
                colors = listOf(barColor, barColor.copy(alpha = 0.3f)),
                startY = by,
                endY   = h
            ),
            topLeft      = Offset(bx, by),
            size         = Size(barW * 0.75f, barH),
            cornerRadius = CornerRadius(4f)
        )
        // Glow reflection below bar
        drawRoundRect(
            color        = barColor.copy(alpha = 0.15f),
            topLeft      = Offset(bx, h - 10f),
            size         = Size(barW * 0.75f, 8f),
            cornerRadius = CornerRadius(2f)
        )
    }

    // ── Musical staff lines (mid screen) ─────────────────────────────────
    val staffY = h * 0.52f
    for (i in 0..4) {
        drawLine(
            color       = Color.White.copy(alpha = 0.12f),
            start       = Offset(30f, staffY + i * 14f),
            end         = Offset(w - 30f, staffY + i * 14f),
            strokeWidth = 1.2f
        )
    }

    // ── Ambient background glow blobs ─────────────────────────────────────
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(NeonPurple.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(w * 0.2f, h * 0.3f),
            radius = w * 0.4f
        ),
        radius = w * 0.4f,
        center = Offset(w * 0.2f, h * 0.3f)
    )
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(NeonCyan.copy(alpha = 0.10f), Color.Transparent),
            center = Offset(w * 0.8f, h * 0.25f),
            radius = w * 0.35f
        ),
        radius = w * 0.35f,
        center = Offset(w * 0.8f, h * 0.25f)
    )
}

// ─── Note Orb (replaces plain ball) ──────────────────────────────────────────

private fun DrawScope.drawNoteOrb(
    center: Offset,
    radius: Float,
    color:  Color
) {
    // Shadow
    drawOval(
        color   = Color(0x55000000),
        topLeft = Offset(center.x - radius * 1.2f, center.y + radius * 0.7f),
        size    = Size(radius * 2.4f, radius * 0.55f)
    )
    // Orb body
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.9f), color, color.copy(alpha = 0.4f)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.5f
        ),
        radius = radius,
        center = center
    )
    // Music note symbol drawn as two lines + filled circles
    val noteX = center.x - radius * 0.15f
    val noteY = center.y + radius * 0.1f
    val noteR = radius * 0.22f
    // Stem
    drawLine(
        color       = StageDark.copy(alpha = 0.85f),
        start       = Offset(noteX + noteR, noteY),
        end         = Offset(noteX + noteR, noteY - radius * 0.7f),
        strokeWidth = radius * 0.14f,
        cap         = StrokeCap.Round
    )
    // Head
    drawOval(
        color   = StageDark.copy(alpha = 0.85f),
        topLeft = Offset(noteX - noteR * 0.5f, noteY - noteR * 0.7f),
        size    = Size(noteR * 1.5f, noteR)
    )
    // Specular
    drawCircle(
        color  = Color.White.copy(alpha = 0.5f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f)
    )
    // Outline
    drawCircle(
        color  = color.copy(alpha = 0.8f),
        radius = radius,
        center = center,
        style  = Stroke(width = 2f)
    )
}