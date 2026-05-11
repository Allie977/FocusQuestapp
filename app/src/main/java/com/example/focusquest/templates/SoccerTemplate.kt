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
import kotlin.math.*

// ─── Shared Colors ────────────────────────────────────────────────────────

private val GrassLight = Color(0xFF3D9142)
private val GrassDark  = Color(0xFF2E7A34)
private val FieldLine  = Color(0xCCFFFFFF)
private val GoalWhite  = Color(0xFFF0F0F0)
private val NetGray    = Color(0x55FFFFFF)

// ─── Template ─────────────────────────────────────────────────────────────────

class SoccerTemplate : GameTemplate {
    override val name = "Soccer"

    // ── Background: full stadium pitch ────────────────────────────────────────
    @Composable
    override fun RenderBackground() {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawStadiumField(netShakeOffset = 0f)
        }
    }

    // ── Correct: ball flies into net, net shakes ──────────────────────────────
    @Composable
    override fun RenderCorrectAnimation(ballPosition: Offset) {

        // Net shake spring
        val netShake = remember { Animatable(0f) }
        LaunchedEffect(ballPosition) {
            netShake.snapTo(10f)
            netShake.animateTo(
                targetValue   = 0f,
                animationSpec = spring(dampingRatio = 0.2f, stiffness = 600f)
            )
        }

        // Ball spin
        val spin = remember { Animatable(0f) }
        LaunchedEffect(ballPosition) {
            spin.animateTo(
                targetValue   = 360f,
                animationSpec = tween(durationMillis = 400, easing = LinearEasing)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawStadiumField(netShakeOffset = netShake.value)
            drawBall(
                center   = ballPosition,
                radius   = 18f,
                rotation = spin.value,
                scale    = 1f
            )
            // Gold goal flash ring
            drawCircle(
                color  = Color(0x88FFD700),
                radius = 48f,
                center = ballPosition,
                style  = Stroke(width = 4f)
            )
            drawCircle(
                color  = Color(0x44FFD700),
                radius = 70f,
                center = ballPosition,
                style  = Stroke(width = 2f)
            )
        }
    }

    // ── Wrong: ball veers wide, red X ring ────────────────────────────────────
    @Composable
    override fun RenderWrongAnimation(ballPosition: Offset) {

        val wobble = rememberInfiniteTransition(label = "wrongWobble")
        val wobbleX by wobble.animateFloat(
            initialValue  = -4f,
            targetValue   = 4f,
            animationSpec = infiniteRepeatable(tween(120), RepeatMode.Reverse),
            label         = "wobbleX"
        )

        val spin = remember { Animatable(0f) }
        LaunchedEffect(ballPosition) {
            spin.animateTo(
                targetValue   = -180f,
                animationSpec = tween(350, easing = EaseOutCubic)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawStadiumField(netShakeOffset = 0f)
            val wobblyCenter = Offset(ballPosition.x + wobbleX, ballPosition.y)
            drawBall(
                center   = wobblyCenter,
                radius   = 18f,
                rotation = spin.value,
                scale    = 1f
            )
            // Red miss rings
            drawCircle(
                color  = Color(0x99FF3333),
                radius = 48f,
                center = wobblyCenter,
                style  = Stroke(width = 4f)
            )
            // X mark
            val xr = 16f
            drawLine(
                color       = Color(0xFFFF4444),
                start       = Offset(wobblyCenter.x - xr, wobblyCenter.y - xr),
                end         = Offset(wobblyCenter.x + xr, wobblyCenter.y + xr),
                strokeWidth = 4f,
                cap         = StrokeCap.Round
            )
            drawLine(
                color       = Color(0xFFFF4444),
                start       = Offset(wobblyCenter.x + xr, wobblyCenter.y - xr),
                end         = Offset(wobblyCenter.x - xr, wobblyCenter.y + xr),
                strokeWidth = 4f,
                cap         = StrokeCap.Round
            )
        }
    }
}

// ─── Shared Field Drawing ─────────────────────────────────────────────────────

private fun DrawScope.drawStadiumField(netShakeOffset: Float) {
    val w = size.width
    val h = size.height

    // ── Striped grass ──────────────────────────────────────────────────────
    val stripeCount = 8
    val stripeH = h / stripeCount
    for (i in 0 until stripeCount) {
        drawRect(
            color   = if (i % 2 == 0) GrassDark else GrassLight,
            topLeft = Offset(0f, i * stripeH),
            size    = Size(w, stripeH)
        )
    }

    // ── Floodlight glow from above ─────────────────────────────────────────
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0x33FFFFCC), Color.Transparent),
            startY = 0f,
            endY   = h * 0.45f
        ),
        size = Size(w, h)
    )

    // ── Field boundary ─────────────────────────────────────────────────────
    val margin = 18f
    drawRoundRect(
        color        = FieldLine,
        topLeft      = Offset(margin, margin),
        size         = Size(w - margin * 2, h - margin * 2),
        cornerRadius = CornerRadius(4f),
        style        = Stroke(width = 3f)
    )

    // ── Centre line ────────────────────────────────────────────────────────
    drawLine(
        color       = FieldLine,
        start       = Offset(margin, h / 2),
        end         = Offset(w - margin, h / 2),
        strokeWidth = 2.5f
    )

    // ── Centre circle + spot ───────────────────────────────────────────────
    drawCircle(
        color  = FieldLine,
        radius = w * 0.14f,
        center = Offset(w / 2, h / 2),
        style  = Stroke(width = 2.5f)
    )
    drawCircle(color = FieldLine, radius = 7f, center = Offset(w / 2, h / 2))

    // ── Penalty areas ──────────────────────────────────────────────────────
    val penW = w * 0.50f
    val penH = h * 0.15f
    // top
    drawRect(
        color   = FieldLine,
        topLeft = Offset((w - penW) / 2, margin),
        size    = Size(penW, penH),
        style   = Stroke(width = 2f)
    )
    // bottom
    drawRect(
        color   = FieldLine,
        topLeft = Offset((w - penW) / 2, h - margin - penH),
        size    = Size(penW, penH),
        style   = Stroke(width = 2f)
    )

    // ── Penalty spots ──────────────────────────────────────────────────────
    drawCircle(color = FieldLine, radius = 5f, center = Offset(w / 2, margin + penH + 20f))
    drawCircle(color = FieldLine, radius = 5f, center = Offset(w / 2, h - margin - penH - 20f))

    // ── Corner arcs ────────────────────────────────────────────────────────
    val corners = listOf(
        Triple(margin, margin, 0f),
        Triple(w - margin - 30f, margin, 90f),
        Triple(margin, h - margin - 30f, 270f),
        Triple(w - margin - 30f, h - margin - 30f, 180f)
    )
    corners.forEach { (x, y, angle) ->
        drawArc(
            color      = FieldLine,
            startAngle = angle,
            sweepAngle = 90f,
            useCenter  = false,
            topLeft    = Offset(x, y),
            size       = Size(30f, 30f),
            style      = Stroke(width = 2f)
        )
    }

    // ── Goal + net (top) ───────────────────────────────────────────────────
    val goalW = w * 0.28f
    val goalH = h * 0.09f
    val goalX = (w - goalW) / 2
    val goalY = netShakeOffset

    // Post drop shadow
    drawRoundRect(
        color        = Color(0x33000000),
        topLeft      = Offset(goalX + 5f, goalY + 7f),
        size         = Size(goalW, goalH),
        cornerRadius = CornerRadius(3f)
    )
    // Net mesh
    val netCols = 7
    val netRows = 4
    for (c in 0..netCols) {
        drawLine(
            color       = NetGray,
            start       = Offset(goalX + goalW * c / netCols, goalY),
            end         = Offset(goalX + goalW * c / netCols, goalY + goalH),
            strokeWidth = 1.5f
        )
    }
    for (r in 0..netRows) {
        drawLine(
            color       = NetGray,
            start       = Offset(goalX, goalY + goalH * r / netRows),
            end         = Offset(goalX + goalW, goalY + goalH * r / netRows),
            strokeWidth = 1.5f
        )
    }
    // Goal frame
    drawRoundRect(
        color        = GoalWhite,
        topLeft      = Offset(goalX, goalY),
        size         = Size(goalW, goalH),
        cornerRadius = CornerRadius(3f),
        style        = Stroke(width = 5f)
    )
}

// ─── Shared Ball Drawing ──────────────────────────────────────────────────────

private fun DrawScope.drawBall(
    center:   Offset,
    radius:   Float,
    rotation: Float,
    scale:    Float
) {
    val r = radius * scale

    // Shadow
    drawOval(
        color   = Color(0x55000000),
        topLeft = Offset(center.x - r * 1.2f, center.y + r * 0.7f),
        size    = Size(r * 2.4f, r * 0.6f)
    )

    rotate(degrees = rotation, pivot = center) {
        // Sphere gradient
        drawCircle(
            brush = Brush.radialGradient(
                colors  = listOf(Color.White, Color(0xFFCCCCCC)),
                center  = Offset(center.x - r * 0.3f, center.y - r * 0.3f),
                radius  = r * 1.4f
            ),
            radius = r,
            center = center
        )
        // Pentagon patches
        listOf(0f, 72f, 144f, 216f, 288f).forEach { angle ->
            val rad = Math.toRadians(angle.toDouble())
            drawCircle(
                color  = Color(0xFF111111),
                radius = r * 0.28f,
                center = Offset(
                    center.x + (r * 0.5f * cos(rad)).toFloat(),
                    center.y + (r * 0.5f * sin(rad)).toFloat()
                )
            )
        }
        // Specular highlight
        drawCircle(
            color  = Color(0x99FFFFFF),
            radius = r * 0.25f,
            center = Offset(center.x - r * 0.3f, center.y - r * 0.32f)
        )
        // Outline
        drawCircle(
            color  = Color(0xFF333333),
            radius = r,
            center = center,
            style  = Stroke(width = 1.5f)
        )
    }
}