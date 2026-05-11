package com.example.focusquest.ui.screens.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.focusquest.ui.screens.game.getEarnedBadges
import com.example.focusquest.ui.screens.game. getPlayerLevel
import com.example.focusquest.ui.screens.game.hobbyFirstLabel
import com.example.focusquest.ui.screens.game.hobbyIcon
import com.example.focusquest.ui.screens.game.xpToLevel
import com.example.focusquest.ui.theme.FocusQuestTheme

@Composable
fun DashboardScreen(
    userName:    String = "Student",
    totalXp:     Int    = 0,
    hobby:       String = "Soccer",   // ← new param
    onPlayAgain: () -> Unit,
    onSettings:  () -> Unit = {}
) {
    val playerLevel = getPlayerLevel(totalXp)
    val badges      = getEarnedBadges(totalXp, hobby)   // ← passes hobby
    val xpIntoLevel = totalXp % 1000
    val xpForNext   = 1000 - xpIntoLevel

    // Animated XP bar fill
    val barAnim by animateFloatAsState(
        targetValue   = xpIntoLevel / 1000f,
        animationSpec = tween(1000, easing = EaseOutCubic),
        label         = "barAnim"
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Header ─────────────────────────────────────────────────────
            Text(
                text     = "Welcome back,",
                color    = Color(0xFF888899),
                fontSize = 14.sp
            )
            Text(
                text       = userName.ifBlank { "Student" },
                color      = Color(0xFFF0F0FF),
                fontSize   = 26.sp,
                fontWeight = FontWeight.Black
            )

            // Hobby tag
            Text(
                text     = "${hobbyIcon(hobby)} $hobby Player",
                color    = Color(0xFF888899),
                fontSize = 13.sp
            )

            // ── Level avatar ───────────────────────────────────────────────
            Box(
                modifier         = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                playerLevel.color.copy(alpha = 0.30f),
                                Color(0xFF1E2340)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Show hobby icon instead of always soccer ball
                    Text(
                        text     = if (playerLevel.level == 1) hobbyIcon(hobby) else playerLevel.badge,
                        fontSize = 38.sp
                    )
                    Text(
                        "Lv. ${playerLevel.level}",
                        color      = playerLevel.color,
                        fontWeight = FontWeight.Black,
                        fontSize   = 14.sp
                    )
                }
            }

            Text(
                text          = playerLevel.title,
                color         = playerLevel.color,
                fontWeight    = FontWeight.ExtraBold,
                fontSize      = 20.sp,
                letterSpacing = 2.sp
            )

            // ── XP card ────────────────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                colors    = CardDefaults.cardColors(containerColor = Color(0xFF141828)),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "⭐ Total XP",
                            color      = Color(0xFFBBBBCC),
                            fontWeight = FontWeight.SemiBold,
                            fontSize   = 14.sp
                        )
                        Text(
                            "$totalXp XP",
                            color      = Color(0xFFFFD700),
                            fontWeight = FontWeight.Black,
                            fontSize   = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color(0xFF1E2340))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(barAnim)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(playerLevel.color, playerLevel.color.copy(alpha = 0.5f))
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "$xpForNext XP until Level ${playerLevel.level + 1}",
                        color    = Color(0xFF666677),
                        fontSize = 12.sp
                    )
                }
            }

            // ── Level roadmap ──────────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                colors    = CardDefaults.cardColors(containerColor = Color(0xFF141828)),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "🗺️ Level Roadmap",
                        color      = Color(0xFFF0F0FF),
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val milestones = listOf(
                        Triple(1,  "Beginner",     hobbyIcon(hobby)),  // ← hobby icon here
                        Triple(2,  "Rookie",       "🥉"),
                        Triple(3,  "Intermediate", "🌟"),
                        Triple(5,  "Pro",          "⚡"),
                        Triple(7,  "Veteran",      "🥈"),
                        Triple(10, "Expert",       "🥇"),
                        Triple(15, "Elite",        "💎"),
                        Triple(20, "Legend",       "🏆"),
                    )

                    milestones.forEach { (lvl, title, emoji) ->
                        val reached   = playerLevel.level >= lvl
                        val isCurrent = playerLevel.level == lvl
                        Row(
                            modifier          = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier         = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (reached) playerLevel.color.copy(alpha = 0.25f)
                                        else Color(0xFF1E2340)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (reached) emoji else "🔒", fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Level $lvl · $title",
                                    color      = if (reached) Color(0xFFF0F0FF) else Color(0xFF444455),
                                    fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Normal,
                                    fontSize   = 13.sp
                                )
                                if (isCurrent) {
                                    Text(
                                        "← You are here",
                                        color    = playerLevel.color,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            Text(
                                "${lvl * 1000} XP",
                                color    = if (reached) Color(0xFFFFD700) else Color(0xFF333344),
                                fontSize = 11.sp
                            )
                        }
                        if (lvl != 20) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 15.dp)
                                    .width(2.dp)
                                    .height(8.dp)
                                    .background(
                                        if (reached) playerLevel.color.copy(alpha = 0.4f)
                                        else Color(0xFF1E2340)
                                    )
                            )
                        }
                    }
                }
            }

            // ── Badges ─────────────────────────────────────────────────────
            Card(
                modifier  = Modifier.fillMaxWidth(),
                shape     = RoundedCornerShape(16.dp),
                colors    = CardDefaults.cardColors(containerColor = Color(0xFF141828)),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "🏅 Badges (${badges.size} / 8)",
                        color      = Color(0xFFF0F0FF),
                        fontWeight = FontWeight.Bold,
                        fontSize   = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // First badge is hobby-specific, rest are universal
                    val allBadgeDefs = listOf(
                        Triple(50,    hobbyIcon(hobby),  hobbyFirstLabel(hobby)),  // ← hobby-specific
                        Triple(200,   "🌟", "Rising Star"),
                        Triple(500,   "🔥", "On Fire"),
                        Triple(1000,  "🥉", "Level 2"),
                        Triple(2000,  "🥈", "Level 3"),
                        Triple(5000,  "🥇", "Level 6"),
                        Triple(10000, "💎", "Elite"),
                        Triple(20000, "🏆", "Legend"),
                    )

                    allBadgeDefs.chunked(4).forEach { row ->
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { (threshold, emoji, label) ->
                                val unlocked = totalXp >= threshold
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier            = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (unlocked) Color(0xFF1E2B1E) else Color(0xFF1A1A2A)
                                        )
                                        .padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Text(
                                        if (unlocked) emoji else "🔒",
                                        fontSize = 24.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        label,
                                        fontSize  = 9.sp,
                                        color     = if (unlocked) Color(0xFFBBBBCC) else Color(0xFF444455),
                                        textAlign = TextAlign.Center,
                                        maxLines  = 1
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── Buttons ────────────────────────────────────────────────────
            Button(
                onClick  = onPlayAgain,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape  = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
            ) {
                Text(
                    "📸 Play Again",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = Color.White
                )
            }

            OutlinedButton(
                onClick  = onSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape  = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF3D4470))
            ) {
                Text(
                    "⚙️ Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 16.sp,
                    color      = Color(0xFFBBBBCC)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    FocusQuestTheme {
        DashboardScreen(
            userName    = "Amina",
            totalXp     = 1750,
            hobby       = "Athletics",
            onPlayAgain = {},
            onSettings  = {}
        )
    }
}