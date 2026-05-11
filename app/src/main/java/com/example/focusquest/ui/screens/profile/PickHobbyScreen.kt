package com.example.focusquest.ui.screens.profile

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusquest.ui.theme.FocusQuestTheme
import com.example.focusquest.ui.theme.hobbyThemes

// ── Palette ───────────────────────────────────────────────────────────────────
private val Navy900   = Color(0xFF0B1120)
private val Navy800   = Color(0xFF121C30)
private val CardBg    = Color(0xFF162035)
private val StrokeCol = Color(0xFF2A3F60)
private val Gold400   = Color(0xFFFBBF24)
private val Gold300   = Color(0xFFFCD34D)
private val TextMuted = Color(0xFF7B93B8)

@Composable
fun PickHobbyScreen(
    onHobbySelected: (hobby: String) -> Unit
) {
    var selectedHobby by remember { mutableStateOf("Soccer") }

    // Pulse animation for the confirm button glow
    val pulse = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by pulse.animateFloat(
        initialValue  = 0.4f, targetValue = 0.9f, label = "glow",
        animationSpec = infiniteRepeatable(
            animation  = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )
    val floatY by pulse.animateFloat(
        initialValue  = 0f, targetValue = -6f, label = "float",
        animationSpec = infiniteRepeatable(
            animation  = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    val theme = hobbyThemes[selectedHobby] ?: hobbyThemes["Soccer"]!!

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Navy800, Color(0xFF0D1829))))
    ) {
        // Glow blob tinted by selected hobby
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-60).dp)
                .background(
                    Brush.radialGradient(
                        listOf(theme.primaryColor.copy(alpha = 0.10f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(50)
                )
        )

        // Floating star decorations
        Text("✦", color = Gold300.copy(alpha = glowAlpha * 0.6f), fontSize = 20.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 70.dp, end = 24.dp).offset(y = floatY.dp))
        Text("✦", color = theme.primaryColor.copy(alpha = glowAlpha * 0.5f), fontSize = 13.sp,
            modifier = Modifier.align(Alignment.TopStart).padding(top = 120.dp, start = 18.dp).offset(y = (-floatY).dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 56.dp, bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // ── Header ────────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .shadow(20.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(theme.primaryColor, theme.secondaryColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(theme.emoji, fontSize = 34.sp)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(theme.primaryColor.copy(alpha = 0.12f))
                    .border(1.dp, theme.primaryColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    "PICK YOUR SPORT",
                    color         = theme.primaryColor,
                    fontSize      = 11.sp,
                    fontWeight    = FontWeight.ExtraBold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text  = "Choose Your\nArena",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize   = 38.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 42.sp,
                    color      = Color.White
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                "Your hobby shapes your game world",
                color     = TextMuted,
                fontSize  = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Hobby grid ────────────────────────────────────────────────────
            val hobbies = hobbyThemes.values.toList()

            hobbies.chunked(2).forEach { row ->
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { hobbyTheme ->
                        HobbyCard(
                            emoji       = hobbyTheme.emoji,
                            name        = hobbyTheme.name,
                            color       = hobbyTheme.primaryColor,
                            secondColor = hobbyTheme.secondaryColor,
                            isSelected  = selectedHobby == hobbyTheme.name,
                            modifier    = Modifier.weight(1f),
                            onClick     = { selectedHobby = hobbyTheme.name }
                        )
                    }
                    // fill gap if odd number
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Selected preview strip ────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardBg)
                    .border(1.dp, theme.primaryColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(theme.primaryColor.copy(0.3f), Color.Transparent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(theme.emoji, fontSize = 26.sp)
                    }
                    Column {
                        Text(
                            theme.name,
                            color      = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize   = 18.sp
                        )
                        Text(
                            "\"${theme.correctMessage}\"",
                            color    = theme.primaryColor,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Confirm button ────────────────────────────────────────────────
            Button(
                onClick        = { onHobbySelected(selectedHobby) },
                modifier       = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .shadow(
                        elevation    = 18.dp,
                        shape        = RoundedCornerShape(16.dp),
                        ambientColor = theme.primaryColor.copy(alpha = glowAlpha * 0.5f),
                        spotColor    = theme.primaryColor.copy(alpha = glowAlpha * 0.6f)
                    ),
                shape          = RoundedCornerShape(16.dp),
                colors         = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues(0.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                listOf(theme.primaryColor, theme.secondaryColor)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Enter the Arena",
                            fontSize      = 17.sp,
                            fontWeight    = FontWeight.ExtraBold,
                            color         = Color.White,
                            letterSpacing = 0.5.sp
                        )
                        Text(theme.emoji, fontSize = 17.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "You can change this anytime in settings",
                color     = TextMuted.copy(alpha = 0.6f),
                fontSize  = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─── Hobby Card ───────────────────────────────────────────────────────────────

@Composable
private fun HobbyCard(
    emoji:       String,
    name:        String,
    color:       Color,
    secondColor: Color,
    isSelected:  Boolean,
    modifier:    Modifier = Modifier,
    onClick:     () -> Unit
) {
    // Scale spring on select
    val scale by animateFloatAsState(
        targetValue   = if (isSelected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.4f, stiffness = 400f),
        label         = "cardScale"
    )

    // Emoji bounce on select
    val emojiScale by animateFloatAsState(
        targetValue   = if (isSelected) 1.25f else 1f,
        animationSpec = spring(dampingRatio = 0.3f, stiffness = 500f),
        label         = "emojiScale"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .aspectRatio(1f)
            .shadow(
                elevation    = if (isSelected) 16.dp else 4.dp,
                shape        = RoundedCornerShape(20.dp),
                ambientColor = color.copy(alpha = if (isSelected) 0.4f else 0.1f),
                spotColor    = color.copy(alpha = if (isSelected) 0.5f else 0.1f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (isSelected)
                    Brush.linearGradient(listOf(color.copy(alpha = 0.25f), secondColor.copy(alpha = 0.15f)))
                else
                    Brush.linearGradient(listOf(CardBg, CardBg))
            )
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) color else StrokeCol,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text     = emoji,
                fontSize = 38.sp,
                modifier = Modifier.scale(emojiScale)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text       = name,
                color      = if (isSelected) color else TextMuted,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                fontSize   = 13.sp,
                textAlign  = TextAlign.Center
            )
            if (isSelected) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

// ─── Preview ──────────────────────────────────────────────────────────────────

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PickHobbyScreenPreview() {
    FocusQuestTheme {
        PickHobbyScreen(onHobbySelected = {})
    }
}
