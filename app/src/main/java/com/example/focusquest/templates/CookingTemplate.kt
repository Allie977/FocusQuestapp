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

private val KitchenWall   = Color(0xFF1A1A2E)
private val KitchenWall2  = Color(0xFF16213E)
private val CounterTop    = Color(0xFF2A1A0E)
private val CounterFace   = Color(0xFF1A0E08)
private val NeonOrange    = Color(0xFFFF6B00)
private val NeonYellow    = Color(0xFFFFD700)
private val NeonRed       = Color(0xFFFF2244)
private val NeonCyan      = Color(0xFF00FFEE)
private val SteamWhite    = Color(0xAAFFFFFF)
private val PotDark       = Color(0xFF1A1A1A)
private val PotMid        = Color(0xFF333333)
private val BurnerGlow    = Color(0xFFFF4400)

// ─── Template ─────────────────────────────────────────────────────────────────

class CookingTemplate : GameTemplate {
    override val name = "Cooking"

    // ── Background: animated pro kitchen ─────────────────────────────────────
    @Composable
    override fun RenderBackground() {
        val pulse = rememberInfiniteTransition(label = "bgPulse")

        val burnerPulse by pulse.animateFloat(
            initialValue  = 0.5f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(600, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "burner"
        )
        val steamPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
            label         = "steam"
        )
        val flickerAlpha by pulse.animateFloat(
            initialValue  = 0.7f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(150, easing = LinearEasing), RepeatMode.Reverse),
            label         = "flicker"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawKitchen(
                burnerPulse  = burnerPulse,
                steamPhase   = steamPhase,
                flickerAlpha = flickerAlpha,
                shakeOffset  = 0f
            )
        }
    }

    // ── Correct: golden sparkle burst + steam explosion ───────────────────────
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
        val burnerPulse by pulse.animateFloat(
            initialValue  = 0.6f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(600, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "burner"
        )
        val steamPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
            label         = "steam"
        )
        val flickerAlpha by pulse.animateFloat(
            initialValue  = 0.7f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(150, easing = LinearEasing), RepeatMode.Reverse),
            label         = "flicker"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawKitchen(
                burnerPulse  = burnerPulse,
                steamPhase   = steamPhase,
                flickerAlpha = flickerAlpha,
                shakeOffset  = 0f
            )

            // Gold expanding rings
            val r1 = burst.value * 88f
            val r2 = ring2.value * 130f
            if (r1 > 0f) {
                drawCircle(
                    color  = NeonYellow.copy(alpha = (1f - burst.value) * 0.95f),
                    radius = r1,
                    center = ballPosition,
                    style  = Stroke(width = 5f)
                )
            }
            if (r2 > 0f) {
                drawCircle(
                    color  = NeonOrange.copy(alpha = (1f - ring2.value) * 0.6f),
                    radius = r2,
                    center = ballPosition,
                    style  = Stroke(width = 3f)
                )
            }

            // Sparkle rays
            val rayCount = 12
            for (i in 0 until rayCount) {
                val angle = (i * 360f / rayCount) * (PI / 180f)
                val inner = burst.value * 26f
                val outer = burst.value * 65f
                drawLine(
                    color       = NeonYellow.copy(alpha = (1f - burst.value) * 0.9f),
                    start       = Offset(
                        ballPosition.x + (inner * cos(angle)).toFloat(),
                        ballPosition.y + (inner * sin(angle)).toFloat()
                    ),
                    end         = Offset(
                        ballPosition.x + (outer * cos(angle)).toFloat(),
                        ballPosition.y + (outer * sin(angle)).toFloat()
                    ),
                    strokeWidth = 2.5f,
                    cap         = StrokeCap.Round
                )
            }

            // Rising steam puffs from burst point
            for (i in 0..4) {
                val puffY  = ballPosition.y - burst.value * (30f + i * 18f)
                val puffX  = ballPosition.x + sin(burst.value * PI + i).toFloat() * 12f
                val puffA  = (1f - burst.value) * (0.5f - i * 0.08f)
                if (puffA > 0f) {
                    drawCircle(
                        color  = SteamWhite.copy(alpha = puffA),
                        radius = 10f + i * 5f + burst.value * 8f,
                        center = Offset(puffX, puffY)
                    )
                }
            }

            // Core glow
            drawCircle(
                color  = NeonYellow.copy(alpha = 0.28f * (1f - burst.value)),
                radius = 58f * burst.value,
                center = ballPosition
            )

            drawChefOrb(center = ballPosition, radius = 22f, color = NeonYellow)
        }
    }

    // ── Wrong: red splatter burst ─────────────────────────────────────────────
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
        val burnerPulse by pulse.animateFloat(
            initialValue  = 0.5f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(600, easing = EaseInOutSine), RepeatMode.Reverse),
            label         = "burner"
        )
        val steamPhase by pulse.animateFloat(
            initialValue  = 0f,
            targetValue   = (2 * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2000, easing = LinearEasing), RepeatMode.Restart),
            label         = "steam"
        )
        val flickerAlpha by pulse.animateFloat(
            initialValue  = 0.7f,
            targetValue   = 1.0f,
            animationSpec = infiniteRepeatable(tween(150, easing = LinearEasing), RepeatMode.Reverse),
            label         = "flicker"
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawKitchen(
                burnerPulse  = burnerPulse,
                steamPhase   = steamPhase,
                flickerAlpha = flickerAlpha,
                shakeOffset  = 0f
            )

            val c = Offset(ballPosition.x + wobbleX, ballPosition.y)

            // Red glow
            drawCircle(
                color  = NeonRed.copy(alpha = fade.value * 0.38f),
                radius = 62f,
                center = c
            )
            drawCircle(
                color  = NeonRed.copy(alpha = fade.value * 0.75f),
                radius = 45f,
                center = c,
                style  = Stroke(width = 4f)
            )

            // Splatter drops
            val splatAngles = listOf(30f, 80f, 130f, 200f, 260f, 320f)
            splatAngles.forEachIndexed { idx, angleDeg ->
                val angle  = angleDeg * (PI / 180f)
                val dist   = 35f + idx * 6f
                val dropX  = c.x + (dist * cos(angle)).toFloat() + wobbleX * 0.5f
                val dropY  = c.y + (dist * sin(angle)).toFloat()
                drawCircle(
                    color  = NeonRed.copy(alpha = fade.value * 0.65f),
                    radius = 5f + idx * 1.5f,
                    center = Offset(dropX, dropY)
                )
                // Splat tail
                drawLine(
                    color       = NeonRed.copy(alpha = fade.value * 0.4f),
                    start       = c,
                    end         = Offset(dropX, dropY),
                    strokeWidth = 2f
                )
            }

            // X mark
            val xr = 18f
            listOf(
                Offset(c.x - xr, c.y - xr) to Offset(c.x + xr, c.y + xr),
                Offset(c.x + xr, c.y - xr) to Offset(c.x - xr, c.y + xr)
            ).forEach { (s, e) ->
                drawLine(
                    color       = NeonRed.copy(alpha = fade.value),
                    start       = s,
                    end         = e,
                    strokeWidth = 5f,
                    cap         = StrokeCap.Round
                )
            }

            drawChefOrb(center = c, radius = 22f, color = NeonRed)
        }
    }
}

// ─── Kitchen Drawing ──────────────────────────────────────────────────────────

private fun DrawScope.drawKitchen(
    burnerPulse:  Float,
    steamPhase:   Float,
    flickerAlpha: Float,
    shakeOffset:  Float
) {
    val w = size.width
    val h = size.height
    val counterY = h * 0.58f

    // ── Wall background ────────────────────────────────────────────────────
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(KitchenWall, KitchenWall2),
            startY = 0f,
            endY   = counterY
        ),
        size = Size(w, counterY)
    )

    // ── Wall tiles ─────────────────────────────────────────────────────────
    val tileSize = 48f
    val tileCols = (w / tileSize).toInt() + 1
    val tileRows = (counterY / tileSize).toInt() + 1
    for (row in 0 until tileRows) {
        for (col in 0 until tileCols) {
            val tx = col * tileSize
            val ty = row * tileSize
            drawRoundRect(
                color        = Color.White.copy(alpha = 0.04f),
                topLeft      = Offset(tx + 1f, ty + 1f),
                size         = Size(tileSize - 2f, tileSize - 2f),
                cornerRadius = CornerRadius(2f),
                style        = Stroke(width = 1f)
            )
        }
    }

    // ── Overhead lights ────────────────────────────────────────────────────
    val lightPositions = listOf(w * 0.25f, w * 0.5f, w * 0.75f)
    lightPositions.forEach { lx ->
        drawLine(
            color       = Color(0xFF888888),
            start       = Offset(lx, 0f),
            end         = Offset(lx, 28f),
            strokeWidth = 3f
        )
        drawRoundRect(
            color        = Color(0xFFCCCCAA).copy(alpha = flickerAlpha),
            topLeft      = Offset(lx - 20f, 28f),
            size         = Size(40f, 14f),
            cornerRadius = CornerRadius(4f)
        )
        // Light cone
        val lightPath = Path().apply {
            moveTo(lx - 20f, 42f)
            lineTo(lx + 20f, 42f)
            lineTo(lx + 70f, counterY)
            lineTo(lx - 70f, counterY)
            close()
        }
        drawPath(
            path  = lightPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFFCC).copy(alpha = flickerAlpha * 0.15f),
                    Color.Transparent
                ),
                startY = 42f,
                endY   = counterY
            )
        )
    }

    // ── Counter surface ────────────────────────────────────────────────────
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(CounterTop, CounterFace),
            startY = counterY,
            endY   = h
        ),
        topLeft = Offset(0f, counterY),
        size    = Size(w, h - counterY)
    )

    // Counter edge highlight
    drawLine(
        color       = NeonOrange.copy(alpha = 0.5f),
        start       = Offset(0f, counterY),
        end         = Offset(w, counterY),
        strokeWidth = 2.5f
    )

    // Counter surface sheen
    drawRect(
        brush   = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.06f), Color.Transparent),
            startY = counterY,
            endY   = counterY + 30f
        ),
        topLeft = Offset(0f, counterY),
        size    = Size(w, 30f)
    )

    // ── Stove / burners ────────────────────────────────────────────────────
    val burnerCount = 4
    val stoveY = counterY - 10f + shakeOffset
    for (i in 0 until burnerCount) {
        val bx = w * (i + 1f) / (burnerCount + 1f)

        // Burner glow (animated)
        drawCircle(
            brush  = Brush.radialGradient(
                colors = listOf(
                    BurnerGlow.copy(alpha = burnerPulse * 0.7f),
                    Color(0xFFFF2200).copy(alpha = burnerPulse * 0.3f),
                    Color.Transparent
                ),
                center = Offset(bx, stoveY),
                radius = 55f
            ),
            radius = 55f,
            center = Offset(bx, stoveY)
        )

        // Burner ring outer
        drawCircle(
            color  = PotMid,
            radius = 40f,
            center = Offset(bx, stoveY)
        )
        // Burner ring inner glow
        drawCircle(
            brush  = Brush.radialGradient(
                colors = listOf(
                    BurnerGlow.copy(alpha = burnerPulse * 0.9f),
                    Color(0xFFFF6600).copy(alpha = burnerPulse * 0.5f),
                    Color.Transparent
                ),
                center = Offset(bx, stoveY),
                radius = 30f
            ),
            radius = 30f,
            center = Offset(bx, stoveY)
        )
        drawCircle(
            color  = PotDark,
            radius = 20f,
            center = Offset(bx, stoveY)
        )
        // Burner coil lines
        for (j in 0..3) {
            val coilAngle = j * 90f * (PI / 180f)
            drawArc(
                color      = BurnerGlow.copy(alpha = burnerPulse * 0.8f),
                startAngle = j * 90f,
                sweepAngle = 70f,
                useCenter  = false,
                topLeft    = Offset(bx - 28f, stoveY - 28f),
                size       = Size(56f, 56f),
                style      = Stroke(width = 3f)
            )
        }

        // ── Pot on burner ──────────────────────────────────────────────────
        val potBottom = stoveY - 36f
        val potW      = 72f
        val potH      = 48f

        // Pot shadow
        drawOval(
            color   = Color(0x33000000),
            topLeft = Offset(bx - potW * 0.5f + 4f, stoveY - 6f),
            size    = Size(potW, 12f)
        )

        // Pot body gradient
        drawRoundRect(
            brush        = Brush.verticalGradient(
                colors = listOf(PotMid, PotDark),
                startY = potBottom - potH,
                endY   = potBottom
            ),
            topLeft      = Offset(bx - potW * 0.5f, potBottom - potH),
            size         = Size(potW, potH),
            cornerRadius = CornerRadius(8f)
        )

        // Pot rim
        drawRoundRect(
            color        = Color(0xFF555555),
            topLeft      = Offset(bx - potW * 0.5f, potBottom - potH - 6f),
            size         = Size(potW, 10f),
            cornerRadius = CornerRadius(5f)
        )

        // Pot handles
        listOf(-1f, 1f).forEach { side ->
            drawRoundRect(
                color        = PotMid,
                topLeft      = Offset(
                    bx + side * (potW * 0.5f + 2f),
                    potBottom - potH * 0.65f
                ),
                size         = Size(side * 14f, 10f).let {
                    Size(14f, 10f)
                },
                cornerRadius = CornerRadius(3f)
            )
        }

        // Pot shine
        drawLine(
            color       = Color.White.copy(alpha = 0.15f),
            start       = Offset(bx - potW * 0.3f, potBottom - potH + 8f),
            end         = Offset(bx - potW * 0.3f, potBottom - 10f),
            strokeWidth = 4f,
            cap         = StrokeCap.Round
        )

        // ── Steam from pot ─────────────────────────────────────────────────
        for (s in 0..2) {
            val steamOffset = (steamPhase + s * 2.1f) % (2 * PI)
            val steamProgress = steamOffset.toFloat() / (2 * PI).toFloat()
            val steamY  = potBottom - potH - steamProgress * 55f - 5f
            val steamX  = bx + sin(steamOffset * 2 + s).toFloat() * 8f
            val steamA  = (0.6f - steamProgress * 0.6f).coerceAtLeast(0f)
            val steamR  = 6f + steamProgress * 10f
            if (steamA > 0f) {
                drawCircle(
                    color  = SteamWhite.copy(alpha = steamA),
                    radius = steamR,
                    center = Offset(steamX, steamY)
                )
            }
        }
    }

    // ── Ambient kitchen glow ───────────────────────────────────────────────
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(NeonOrange.copy(alpha = 0.07f), Color.Transparent),
            center = Offset(w * 0.5f, counterY),
            radius = w * 0.6f
        ),
        radius = w * 0.6f,
        center = Offset(w * 0.5f, counterY)
    )
}

// ─── Chef Orb (replaces plain ball) ──────────────────────────────────────────

private fun DrawScope.drawChefOrb(
    center: Offset,
    radius: Float,
    color:  Color
) {
    // Shadow
    drawOval(
        color   = Color(0x55000000),
        topLeft = Offset(center.x - radius * 1.2f, center.y + radius * 0.75f),
        size    = Size(radius * 2.4f, radius * 0.55f)
    )

    // Orb body
    drawCircle(
        brush  = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.95f), color, color.copy(alpha = 0.4f)),
            center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
            radius = radius * 1.5f
        ),
        radius = radius,
        center = center
    )

    // Chef hat
    val hatBaseY = center.y - radius * 0.25f
    val hatW     = radius * 0.9f
    // Hat brim
    drawRoundRect(
        color        = KitchenWall.copy(alpha = 0.85f),
        topLeft      = Offset(center.x - hatW * 0.6f, hatBaseY),
        size         = Size(hatW * 1.2f, radius * 0.22f),
        cornerRadius = CornerRadius(3f)
    )
    // Hat top
    drawRoundRect(
        color        = KitchenWall.copy(alpha = 0.85f),
        topLeft      = Offset(center.x - hatW * 0.38f, hatBaseY - radius * 0.55f),
        size         = Size(hatW * 0.76f, radius * 0.58f),
        cornerRadius = CornerRadius(4f)
    )

    // Specular
    drawCircle(
        color  = Color.White.copy(alpha = 0.55f),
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