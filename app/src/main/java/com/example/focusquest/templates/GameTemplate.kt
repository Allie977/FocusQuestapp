package com.example.focusquest.game.templates

import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset

interface GameTemplate {
    val name: String

    @Composable
    fun RenderBackground()

    @Composable
    fun RenderCorrectAnimation(ballPosition: Offset)

    @Composable
    fun RenderWrongAnimation(ballPosition: Offset)
}