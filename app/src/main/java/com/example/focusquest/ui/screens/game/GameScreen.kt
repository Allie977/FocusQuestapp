package com.example.focusquest.ui.screens.game

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import com.example.focusquest.GroqQuestionGenerator
import com.example.focusquest.game.templates.GameTemplate
import com.example.focusquest.game.templates.TemplateFactory
import com.example.focusquest.ui.theme.getHobbyTheme
import kotlinx.coroutines.delay
import kotlin.math.sin

data class Question(
    val text: String,
    val correctAnswer: String,
    val wrongAnswers: List<String>,
    val difficulty: String = "Easy"
)

@Composable
fun GameScreen(
    extractedText: String,
    hobby: String = "Soccer",
    onGameFinished: (score: Int, total: Int) -> Unit
) {
    val theme           = getHobbyTheme(hobby)
    val templateFactory = remember { TemplateFactory() }
    val template: GameTemplate = remember(hobby) { templateFactory.getTemplate(hobby) }

    var questions    by remember { mutableStateOf<List<Question>>(emptyList()) }
    var isLoading    by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentIndex by remember { mutableStateOf(0) }
    var score        by remember { mutableStateOf(0) }
    var timeLeft     by remember { mutableStateOf(120) }
    var showFeedback by remember { mutableStateOf(false) }
    var isCorrect    by remember { mutableStateOf(false) }
    var gameStarted  by remember { mutableStateOf(false) }

    var ballPosition by remember { mutableStateOf(Offset.Zero) }
    var ballVisible  by remember { mutableStateOf(false) }
    var isAnimating  by remember { mutableStateOf(false) }
    var kickProgress by remember { mutableStateOf(0f) }

    var canvasSize by remember { mutableStateOf(Size.Zero) }

    val generator = remember { GroqQuestionGenerator() }

    LaunchedEffect(extractedText) {
        isLoading    = true
        errorMessage = null
        generator.generate(extractedText, hobby)
            .onSuccess { generated ->
                questions = generated
                isLoading = false
            }
            .onFailure { error ->
                errorMessage = error.message
                isLoading    = false
            }
    }

    LaunchedEffect(gameStarted) {
        if (gameStarted) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
            onGameFinished(score, questions.size)
        }
    }

    LaunchedEffect(isAnimating) {
        if (isAnimating) {
            val startPos = Offset(canvasSize.width / 2f, canvasSize.height * 0.85f)
            val endPos = if (isCorrect) {
                // Target top of canvas so ball never dips into bottom panel
                Offset(canvasSize.width / 2f, canvasSize.height * 0.15f)
            } else {
                Offset(canvasSize.width * 0.2f, canvasSize.height * 0.4f)
            }

            for (i in 0..30) {
                kickProgress = i / 30f
                val x = startPos.x + (endPos.x - startPos.x) * kickProgress
                val y = startPos.y + (endPos.y - startPos.y) * kickProgress -
                        sin(kickProgress * Math.PI.toFloat()) * 200f   // reduced arc height
                ballPosition = Offset(x, y)
                ballVisible  = true
                delay(16L)
            }
            delay(500L)
            ballVisible  = false
            isAnimating  = false
            kickProgress = 0f
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = Size(it.width.toFloat(), it.height.toFloat()) }
    ) {
        when {
            // ── Loading ───────────────────────────────────────────────────
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = theme.primaryColor)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Generating questions for ${template.name}...")
                    }
                }
            }

            // ── Empty / Error ─────────────────────────────────────────────
            questions.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier            = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text  = if (errorMessage != null) "Couldn't generate questions"
                            else "No questions found",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (errorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text  = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { onGameFinished(0, 0) }) { Text("Go Back") }
                    }
                }
            }

            // ── Game ──────────────────────────────────────────────────────
            else -> {
                val currentQuestion = questions[currentIndex]
                if (!gameStarted) gameStarted = true

                val allAnswers = remember(currentIndex) {
                    (currentQuestion.wrongAnswers + currentQuestion.correctAnswer).shuffled()
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                ) {

                    // ── Top bar ───────────────────────────────────────────
                    Surface(
                        tonalElevation  = 3.dp,
                        shadowElevation = 2.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                        ) {
                            LinearProgressIndicator(
                                progress = { timeLeft / 120f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp),
                                color = theme.primaryColor
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Text("⏱ ${timeLeft}s", style = MaterialTheme.typography.titleMedium)
                                Text("${currentIndex + 1} / ${questions.size}",
                                    style = MaterialTheme.typography.titleMedium)
                                Text("${theme.emoji} $score",
                                    style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }

                    // ── Animated template scene ───────────────────────────
                    // clipToBounds() prevents ball from ever rendering
                    // outside this box into the bottom panel
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clipToBounds()
                    ) {
                        template.RenderBackground()

                        if (ballVisible) {
                            if (isCorrect) template.RenderCorrectAnimation(ballPosition)
                            else           template.RenderWrongAnimation(ballPosition)
                        }
                    }

                    // ── Bottom panel ──────────────────────────────────────
                    Surface(
                        tonalElevation  = 4.dp,
                        shadowElevation = 6.dp,
                        shape           = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        modifier        = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp)
                                .padding(top = 16.dp, bottom = 20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {

                            // Question card
                            Card(
                                modifier  = Modifier.fillMaxWidth(),
                                shape     = RoundedCornerShape(12.dp),
                                colors    = CardDefaults.cardColors(
                                    containerColor = theme.backgroundColor
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Text(
                                    text     = "${theme.questionEmoji} ${currentQuestion.text}",
                                    modifier = Modifier.padding(
                                        horizontal = 14.dp, vertical = 12.dp
                                    ),
                                    style    = MaterialTheme.typography.bodyLarge
                                )
                            }

                            // Answer buttons — 2 per row
                            allAnswers.chunked(2).forEach { row ->
                                Row(
                                    modifier              = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    row.forEach { answer ->
                                        Button(
                                            onClick = {
                                                isCorrect    = answer == currentQuestion.correctAnswer
                                                if (isCorrect) score++
                                                isAnimating  = true
                                                showFeedback = true
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 52.dp),
                                            enabled = !showFeedback,
                                            shape   = RoundedCornerShape(10.dp),
                                            colors  = ButtonDefaults.buttonColors(
                                                containerColor = theme.secondaryColor
                                            )
                                        ) {
                                            Text(answer,
                                                style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                            }

                            // Feedback + Next / Results
                            if (showFeedback) {
                                Surface(
                                    shape    = RoundedCornerShape(12.dp),
                                    color    = if (isCorrect)
                                        theme.primaryColor.copy(alpha = 0.12f)
                                    else
                                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment     = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text     = if (isCorrect) theme.correctMessage
                                            else theme.wrongMessage,
                                            style    = MaterialTheme.typography.titleSmall,
                                            color    = if (isCorrect) theme.primaryColor
                                            else MaterialTheme.colorScheme.error,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Button(
                                            onClick = {
                                                showFeedback = false
                                                if (currentIndex + 1 >= questions.size) {
                                                    onGameFinished(score, questions.size)
                                                } else {
                                                    currentIndex++
                                                }
                                            },
                                            shape    = RoundedCornerShape(10.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                if (currentIndex + 1 >= questions.size)
                                                    "Results 🏆"
                                                else
                                                    "Next →"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}