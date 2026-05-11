package com.example.focusquest.ui.screens.game

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.focusquest.ui.theme.FocusQuestTheme
import com.example.focusquest.ui.viewmodels.GameViewModel

// ─── Hobby helpers ────────────────────────────────────────────────────────────

fun hobbyIcon(hobby: String): String = when (hobby.lowercase()) {
    "soccer"     -> "⚽"
    "athletics"  -> "🏃"
    "swimming"   -> "🏊"
    "basketball" -> "🏀"
    "tennis"     -> "🎾"
    "cricket"    -> "🏏"
    "rugby"      -> "🏉"
    "volleyball" -> "🏐"
    else         -> "🌟"
}

fun hobbyFirstLabel(hobby: String): String = when (hobby.lowercase()) {
    "soccer"     -> "First Kick"
    "athletics"  -> "First Sprint"
    "swimming"   -> "First Lap"
    "basketball" -> "First Basket"
    "tennis"     -> "First Ace"
    "cricket"    -> "First Hit"
    "rugby"      -> "First Try"
    "volleyball" -> "First Spike"
    else         -> "First Step"
}

// ─── XP & Level system ───────────────────────────────────────────────────────

data class PlayerLevel(
    val level: Int,
    val title: String,
    val badge: String,
    val color: Color
)

fun xpToLevel(xp: Int): Int = (xp / 1000) + 1

fun getPlayerLevel(xp: Int): PlayerLevel {
    val level = xpToLevel(xp)
    return when {
        level >= 20 -> PlayerLevel(level, "Legend",       "🏆", Color(0xFFFFD700))
        level >= 15 -> PlayerLevel(level, "Elite",        "💎", Color(0xFF00E5FF))
        level >= 10 -> PlayerLevel(level, "Expert",       "🥇", Color(0xFFFF9800))
        level >= 7  -> PlayerLevel(level, "Veteran",      "🥈", Color(0xFFB0BEC5))
        level >= 5  -> PlayerLevel(level, "Pro",          "⚡", Color(0xFF7C4DFF))
        level >= 3  -> PlayerLevel(level, "Intermediate", "🌟", Color(0xFF26C6DA))
        level >= 2  -> PlayerLevel(level, "Rookie",       "🥉", Color(0xFF8D6E63))
        else        -> PlayerLevel(level, "Beginner",     "🎯", Color(0xFF4CAF50))
    }
}

fun getEarnedBadges(xp: Int, hobby: String = "Soccer"): List<Pair<String, String>> {
    val badges = mutableListOf<Pair<String, String>>()
    if (xp >= 50)    badges.add(hobbyIcon(hobby) to hobbyFirstLabel(hobby))
    if (xp >= 200)   badges.add("🌟" to "Rising Star")
    if (xp >= 500)   badges.add("🔥" to "On Fire")
    if (xp >= 1000)  badges.add("🥉" to "Level 2")
    if (xp >= 2000)  badges.add("🥈" to "Level 3")
    if (xp >= 5000)  badges.add("🥇" to "Level 6")
    if (xp >= 10000) badges.add("💎" to "Elite")
    if (xp >= 20000) badges.add("🏆" to "Legend")
    return badges
}

// ─── Screen ──────────────────────────────────────────────────────────────────

@Composable
fun GameResultScreen(
    score:           Int,
    total:           Int,
    totalXp:         Int,
    hobby:           String,
    userId:          String,          // ← real Firebase UID
    onPlayAgain:     () -> Unit,
    onViewDashboard: () -> Unit
) {
    val gameViewModel: GameViewModel = viewModel()
    val xpEarned    = score * 50
    var saved       by remember { mutableStateOf(false) }

    val playerLevel = getPlayerLevel(totalXp)
    val xpIntoLevel = totalXp % 1000
    val xpForNext   = 1000 - xpIntoLevel
    val percentage  = score.toFloat() / total.coerceAtLeast(1)

    val bounce = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) {
        bounce.animateTo(1f, animationSpec = spring(dampingRatio = 0.4f, stiffness = 300f))
        gameViewModel.saveGameResult(
            userId         = userId,   // ← real Firebase UID
            subject        = hobby,
            topic          = hobby,
            score          = score,
            totalQuestions = total,
            hobby          = hobby
        )
        saved = true
    }

    val animatedXp by animateIntAsState(
        targetValue   = totalXp,
        animationSpec = tween(durationMillis = 1200, easing = EaseOutCubic),
        label         = "xpAnim"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0E1A), Color(0xFF141828), Color(0xFF0A0E1A))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text       = if (percentage == 1f) "Perfect Round! 🎉" else "Game Over!",
                fontSize   = 28.sp,
                fontWeight = FontWeight.Black,
                color      = Color(0xFFF0F0FF),
                textAlign  = TextAlign.Center
            )

            Text(
                text     = "${hobbyIcon(hobby)} $hobby Challenge",
                fontSize = 15.sp,
                color    = Color(0xFF888899)
            )

            Box(
                modifier         = Modifier
                    .size(140.dp)
                    .scale(bounce.value)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(playerLevel.color.copy(alpha = 0.25f), Color(0xFF1E2340))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = playerLevel.badge, fontSize = 36.sp)
                    Text(
                        text       = "$score/$total",
                        fontSize   = 22.sp,
                        fontWeight = FontWeight.Black,
                        color      = Color.White
                    )
                }
            }

            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                colors    = CardDefaults.cardColors(containerColor = Color(0xFF141828)),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text       = "Level ${playerLevel.level}",
                                color      = playerLevel.color,
                                fontWeight = FontWeight.Black,
                                fontSize   = 20.sp
                            )
                            Text(
                                text     = playerLevel.title,
                                color    = Color(0xFFBBBBCC),
                                fontSize = 13.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1E2340))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text       = "⭐ +$xpEarned XP",
                                color      = Color(0xFFFFD700),
                                fontWeight = FontWeight.Bold,
                                fontSize   = 15.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text     = "Total XP: $animatedXp  •  $xpForNext XP to next level",
                        color    = Color(0xFF888899),
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF1E2340))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(xpIntoLevel / 1000f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(playerLevel.color, playerLevel.color.copy(alpha = 0.5f))
                                    )
                                )
                        )
                    }
                }
            }

            val badges = getEarnedBadges(totalXp, hobby)
            if (badges.isNotEmpty()) {
                Card(
                    modifier  = Modifier.fillMaxWidth(),
                    shape     = RoundedCornerShape(16.dp),
                    colors    = CardDefaults.cardColors(containerColor = Color(0xFF141828)),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "🏅 Badges Unlocked",
                            color      = Color(0xFFF0F0FF),
                            fontWeight = FontWeight.Bold,
                            fontSize   = 14.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            badges.takeLast(4).forEach { (emoji, label) ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier            = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF1E2340))
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(emoji, fontSize = 22.sp)
                                    Text(
                                        label,
                                        fontSize  = 10.sp,
                                        color     = Color(0xFFBBBBCC),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (saved) {
                Text("✅ Result saved!", color = Color(0xFF4CAF50), fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick  = onViewDashboard,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E3A6E))
            ) {
                Text("📊 View Dashboard", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }

            OutlinedButton(
                onClick  = onPlayAgain,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                border   = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF3D4470))
            ) {
                Text("📸 Play Again", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFBBBBCC))
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GameResultScreenPreview() {
    FocusQuestTheme {
        GameResultScreen(
            score           = 4,
            total           = 5,
            totalXp         = 1750,
            hobby           = "Athletics",
            userId          = "preview_user",
            onPlayAgain     = {},
            onViewDashboard = {}
        )
    }
}