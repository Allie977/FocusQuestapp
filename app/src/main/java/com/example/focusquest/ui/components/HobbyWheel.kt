package com.example.focusquest.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.focusquest.ui.theme.FocusQuestTheme
import kotlin.math.atan2
import kotlin.math.sqrt

data class HobbyOption(
    val name: String,
    val emoji: String,
    val color: Color
)

val hobbyOptions = listOf(
    HobbyOption("Soccer", "⚽", Color(0xFF4CAF50)),
    HobbyOption("Cooking", "🍳", Color(0xFFFF9800)),
    HobbyOption("Music", "🎵", Color(0xFF9C27B0)),
    HobbyOption("Art", "🎨", Color(0xFFE91E63)),
    HobbyOption("Farming", "🌾", Color(0xFF8BC34A)),
    HobbyOption("Athletics", "🏃", Color(0xFF2196F3))
)

@Composable
fun HobbyWheel(
    selectedHobby: String,
    onHobbySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val wheelRadius = 130f
    val centerX = wheelRadius + 60f
    val centerY = wheelRadius + 60f

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Pick Your Hobby",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .size(380.dp)
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val dx = tapOffset.x - centerX
                        val dy = tapOffset.y - centerY
                        val distance = sqrt(dx * dx + dy * dy)

                        if (distance in 40f..wheelRadius) {
                            val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()))
                            val normalizedAngle = ((angleDeg + 360) % 360 + 90) % 360
                            val segmentSize = 360.0 / hobbyOptions.size
                            val index = (normalizedAngle / segmentSize).toInt() % hobbyOptions.size
                            onHobbySelected(hobbyOptions[index].name)
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val segmentAngle = 360f / hobbyOptions.size

                hobbyOptions.forEachIndexed { index, hobby ->
                    val startAngle = index * segmentAngle - 90f
                    val isSelected = hobby.name == selectedHobby

                    drawArc(
                        color = if (isSelected) hobby.color else hobby.color.copy(alpha = 0.3f),
                        startAngle = startAngle,
                        sweepAngle = segmentAngle,
                        useCenter = true,
                        topLeft = Offset(centerX - wheelRadius, centerY - wheelRadius),
                        size = Size(wheelRadius * 2, wheelRadius * 2)
                    )

                    drawArc(
                        color = Color.White,
                        startAngle = startAngle,
                        sweepAngle = segmentAngle,
                        useCenter = true,
                        topLeft = Offset(centerX - wheelRadius, centerY - wheelRadius),
                        size = Size(wheelRadius * 2, wheelRadius * 2),
                        style = Stroke(width = 2f)
                    )
                }

                // Center circle
                drawCircle(
                    color = Color.White,
                    radius = 55f,
                    center = Offset(centerX, centerY)
                )
                drawCircle(
                    color = Color.Gray.copy(alpha = 0.3f),
                    radius = 55f,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 3f)
                )
            }

            // Show selected hobby as text overlay
            val selected = hobbyOptions.find { it.name == selectedHobby }
            if (selected != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = selected.emoji,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(
                        text = selected.name,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Tap a segment to select",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HobbyWheelPreview() {
    FocusQuestTheme {
        HobbyWheel(
            selectedHobby = "Soccer",
            onHobbySelected = {}
        )
    }
}
