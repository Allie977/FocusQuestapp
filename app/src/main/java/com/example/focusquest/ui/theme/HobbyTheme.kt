package com.example.focusquest.ui.theme

import androidx.compose.ui.graphics.Color

data class HobbyTheme(
    val name: String,
    val emoji: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val backgroundColor: Color,
    val questionEmoji: String,
    val correctMessage: String,
    val wrongMessage: String
)

val hobbyThemes = mapOf(
    "Soccer" to HobbyTheme(
        name = "Soccer",
        emoji = "⚽",
        primaryColor = Color(0xFF4CAF50),
        secondaryColor = Color(0xFF2E7D32),
        backgroundColor = Color(0xFFE8F5E9),
        questionEmoji = "⚽",
        correctMessage = "GOAL!!! 🥅",
        wrongMessage = "Missed! Try again!"
    ),
    "Cooking" to HobbyTheme(
        name = "Cooking",
        emoji = "🍳",
        primaryColor = Color(0xFFFF9800),
        secondaryColor = Color(0xFFE65100),
        backgroundColor = Color(0xFFFFF3E0),
        questionEmoji = "🍲",
        correctMessage = "Perfect dish! ⭐",
        wrongMessage = "Burnt it! Stir again!"
    ),
    "Music" to HobbyTheme(
        name = "Music",
        emoji = "🎵",
        primaryColor = Color(0xFF9C27B0),
        secondaryColor = Color(0xFF6A1B9A),
        backgroundColor = Color(0xFFF3E5F5),
        questionEmoji = "🎸",
        correctMessage = "Perfect chord! 🎶",
        wrongMessage = "Wrong note! Try again!"
    ),
    "Art" to HobbyTheme(
        name = "Art",
        emoji = "🎨",
        primaryColor = Color(0xFFE91E63),
        secondaryColor = Color(0xFF880E4F),
        backgroundColor = Color(0xFFFCE4EC),
        questionEmoji = "🖌️",
        correctMessage = "Masterpiece! 🖼️",
        wrongMessage = "Wrong color! Mix again!"
    ),
    "Farming" to HobbyTheme(
        name = "Farming",
        emoji = "🌾",
        primaryColor = Color(0xFF8BC34A),
        secondaryColor = Color(0xFF558B2F),
        backgroundColor = Color(0xFFF1F8E9),
        questionEmoji = "🌱",
        correctMessage = "Harvested! 🌾",
        wrongMessage = "Weeds! Pull again!"
    ),
    "Athletics" to HobbyTheme(
        name = "Athletics",
        emoji = "🏃",
        primaryColor = Color(0xFF2196F3),
        secondaryColor = Color(0xFF1565C0),
        backgroundColor = Color(0xFFE3F2FD),
        questionEmoji = "🏅",
        correctMessage = "Cleared the hurdle! 🏆",
        wrongMessage = "Tripped! Get up!"
    )
)

fun getHobbyTheme(hobby: String): HobbyTheme {
    return hobbyThemes[hobby] ?: hobbyThemes["Soccer"]!!
}