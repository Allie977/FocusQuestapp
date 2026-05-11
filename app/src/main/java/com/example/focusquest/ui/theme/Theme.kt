package com.example.focusquest.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Custom colors for FocusQuest
private val FocusQuestGreen = Color(0xFF4CAF50)
private val FocusQuestOrange = Color(0xFFFF9800)
private val FocusQuestPurple = Color(0xFF9C27B0)
private val FocusQuestDark = Color(0xFF1C1B1F)

private val DarkColorScheme = darkColorScheme(
    primary = FocusQuestGreen,
    secondary = FocusQuestOrange,
    tertiary = FocusQuestPurple
)

private val LightColorScheme = lightColorScheme(
    primary = FocusQuestGreen,
    secondary = FocusQuestOrange,
    tertiary = FocusQuestPurple,
    background = Color(0xFFF5F5F5),
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = FocusQuestDark,
    onSurface = FocusQuestDark
)

@Composable
fun FocusQuestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,  // Set to false for consistent branding
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}