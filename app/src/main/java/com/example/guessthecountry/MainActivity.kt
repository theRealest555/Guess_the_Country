package com.example.guessthecountry

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GuessTheCountryApp()
        }
    }
}

private enum class AppScreen {
    START,
    QUIZ,
    RESULTS,
}

private enum class Difficulty(val label: String, val secondsPerQuestion: Int) {
    EASY("Easy", 15),
    MEDIUM("Medium", 10),
    HARD("Hard", 5),
}

private data class QuizQuestion(
    val flag: String,
    val choices: List<String>,
    val correctAnswer: String,
)

private data class AnswerFeedback(
    val message: String,
    val pointsEarned: Int,
)

// The assignment's five questions and answer keys are kept together for easy review.
private val quizQuestions = listOf(
    QuizQuestion("🇲🇦", listOf("Portugal", "Morocco", "Tunisia"), "Morocco"),
    QuizQuestion("🇯🇵", listOf("Japan", "South Korea", "Bangladesh"), "Japan"),
    QuizQuestion("🇧🇷", listOf("Argentina", "Mexico", "Brazil"), "Brazil"),
    QuizQuestion("🇨🇦", listOf("Peru", "Canada", "Austria"), "Canada"),
    QuizQuestion("🇨🇭", listOf("Denmark", "Sweden", "Switzerland"), "Switzerland"),
)

private val LightQuizColors = lightColorScheme(
    primary = Color(0xFF176B4D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD8F0E4),
    onPrimaryContainer = Color(0xFF123D2C),
    secondary = Color(0xFF477963),
    background = Color(0xFFF6F8F3),
    onBackground = Color(0xFF18221C),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF18221C),
    surfaceVariant = Color(0xFFE9EFE9),
    onSurfaceVariant = Color(0xFF536158),
    outline = Color(0xFF7D8B80),
)

private val DarkQuizColors = darkColorScheme(
    primary = Color(0xFF91D7B4),
    onPrimary = Color(0xFF073B29),
    primaryContainer = Color(0xFF24583F),
    onPrimaryContainer = Color(0xFFD0F1DC),
    secondary = Color(0xFFB4D9C4),
    background = Color(0xFF101713),
    onBackground = Color(0xFFE4EEE7),
    surface = Color(0xFF19231D),
    onSurface = Color(0xFFE4EEE7),
    surfaceVariant = Color(0xFF28372E),
    onSurfaceVariant = Color(0xFFC0CEC4),
    outline = Color(0xFF87978B),
)

@Composable
private fun GuessTheCountryApp() {
    var playerName by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf(false) }
    var difficulty by remember { mutableStateOf(Difficulty.MEDIUM) }
    var darkMode by remember { mutableStateOf(false) }
    var screen by remember { mutableStateOf(AppScreen.START) }
    var questionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var remainingSeconds by remember { mutableStateOf(Difficulty.MEDIUM.secondsPerQuestion) }
    var hasAnswered by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<AnswerFeedback?>(null) }
    var timerGeneration by remember { mutableStateOf(0) }

    val currentQuestion = quizQuestions[questionIndex.coerceIn(quizQuestions.indices)]

    // A single keyed effect owns the countdown. Advancing or restarting changes its key,
    // while answering, timing out, or leaving the quiz cancels the running coroutine.
    LaunchedEffect(screen, questionIndex, difficulty, hasAnswered, timerGeneration) {
        if (screen == AppScreen.QUIZ && !hasAnswered) {
            remainingSeconds = difficulty.secondsPerQuestion
            while (remainingSeconds > 0) {
                delay(1_000L)
                remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
                if (remainingSeconds == 0) {
                    hasAnswered = true
                    feedback = AnswerFeedback("Time's Up! ⏱️", 0)
                }
            }
        }
    }

    fun startQuiz() {
        val trimmedName = playerName.trim()
        if (trimmedName.isEmpty()) {
            nameError = true
            return
        }

        playerName = trimmedName
        nameError = false
        questionIndex = 0
        score = 0
        hasAnswered = false
        feedback = null
        remainingSeconds = difficulty.secondsPerQuestion
        timerGeneration += 1
        screen = AppScreen.QUIZ
    }

    fun restartQuiz() {
        questionIndex = 0
        score = 0
        hasAnswered = false
        feedback = null
        remainingSeconds = difficulty.secondsPerQuestion
        timerGeneration += 1
    }

    fun submitAnswer(answer: String) {
        // This guard prevents both double scoring and answers arriving after a timeout.
        if (screen != AppScreen.QUIZ || hasAnswered) return

        hasAnswered = true
        val isCorrect = answer == currentQuestion.correctAnswer
        val earned = if (isCorrect) 2 else 0
        if (isCorrect) score += earned
        feedback = AnswerFeedback(
            message = if (isCorrect) "Correct! ✅" else "Not quite ❌",
            pointsEarned = earned,
        )
    }

    fun continueAfterFeedback() {
        feedback = null
        if (questionIndex == quizQuestions.lastIndex) {
            screen = AppScreen.RESULTS
        } else {
            questionIndex += 1
            hasAnswered = false
            remainingSeconds = difficulty.secondsPerQuestion
            timerGeneration += 1
        }
    }

    fun createNewProfile() {
        playerName = ""
        nameError = false
        difficulty = Difficulty.MEDIUM
        questionIndex = 0
        score = 0
        hasAnswered = false
        feedback = null
        remainingSeconds = difficulty.secondsPerQuestion
        timerGeneration += 1
        screen = AppScreen.START
    }

    MaterialTheme(colorScheme = if (darkMode) DarkQuizColors else LightQuizColors) {
        val view = LocalView.current
        val window = (view.context as? Activity)?.window
        SideEffect {
            window?.let { activityWindow ->
                WindowCompat.getInsetsController(activityWindow, view).apply {
                    isAppearanceLightStatusBars = !darkMode
                    isAppearanceLightNavigationBars = !darkMode
                }
            }
        }
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                when (screen) {
                    AppScreen.START -> StartScreen(
                        playerName = playerName,
                        onPlayerNameChange = {
                            playerName = it
                            if (it.isNotBlank()) nameError = false
                        },
                        nameError = nameError,
                        difficulty = difficulty,
                        onDifficultyChange = { difficulty = it },
                        darkMode = darkMode,
                        onDarkModeChange = { darkMode = it },
                        onStart = { startQuiz() },
                    )

                    AppScreen.QUIZ -> QuizScreen(
                        questionIndex = questionIndex,
                        question = currentQuestion,
                        score = score,
                        remainingSeconds = remainingSeconds,
                        totalSeconds = difficulty.secondsPerQuestion,
                        hasAnswered = hasAnswered,
                        darkMode = darkMode,
                        onDarkModeChange = { darkMode = it },
                        onAnswer = { submitAnswer(it) },
                        onRestart = { restartQuiz() },
                    )

                    AppScreen.RESULTS -> ResultsScreen(
                        playerName = playerName,
                        score = score,
                        darkMode = darkMode,
                        onDarkModeChange = { darkMode = it },
                        onPlayAgain = {
                            questionIndex = 0
                            score = 0
                            hasAnswered = false
                            feedback = null
                            remainingSeconds = difficulty.secondsPerQuestion
                            timerGeneration += 1
                            screen = AppScreen.QUIZ
                        },
                        onNewProfile = { createNewProfile() },
                    )
                }

                feedback?.let { answerFeedback ->
                    AlertDialog(
                        onDismissRequest = { /* The player continues with the explicit button. */ },
                        title = {
                            Text(
                                answerFeedback.message,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    "The answer is ${currentQuestion.correctAnswer} ${currentQuestion.flag}",
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                                Text(
                                    "Points earned: ${answerFeedback.pointsEarned}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = ::continueAfterFeedback) {
                                Text(if (questionIndex == quizQuestions.lastIndex) "See Results" else "Next Question")
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                    )
                }
            }
        }
    }
}

@Composable
private fun StartScreen(
    playerName: String,
    onPlayerNameChange: (String) -> Unit,
    nameError: Boolean,
    difficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onStart: () -> Unit,
) {
    ScreenScrollContainer {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            AppHeader(darkMode = darkMode, onDarkModeChange = onDarkModeChange)

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Test your geography knowledge!",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            "Five flags. Three choices. How many can you identify?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    OutlinedTextField(
                        value = playerName,
                        onValueChange = onPlayerNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Player Name") },
                        singleLine = true,
                        isError = nameError,
                        supportingText = if (nameError) {
                            { Text("Enter your name.") }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Difficulty", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Row(
                            modifier = Modifier.fillMaxWidth().selectableGroup(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Difficulty.entries.forEach { option ->
                                DifficultyOption(
                                    difficulty = option,
                                    selected = option == difficulty,
                                    onClick = { onDifficultyChange(option) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = RoundedCornerShape(18.dp),
                    ) {
                        Text("Start Quiz", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                "Correct answers earn 2 points each • Total score: 10 points",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DifficultyOption(
    difficulty: Difficulty,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(background)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = { onClick() },
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                checkmarkColor = MaterialTheme.colorScheme.onPrimary,
            ),
        )
        Text(difficulty.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        Text("${difficulty.secondsPerQuestion}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun QuizScreen(
    questionIndex: Int,
    question: QuizQuestion,
    score: Int,
    remainingSeconds: Int,
    totalSeconds: Int,
    hasAnswered: Boolean,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onAnswer: (String) -> Unit,
    onRestart: () -> Unit,
) {
    ScreenScrollContainer {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            AppHeader(darkMode = darkMode, onDarkModeChange = onDarkModeChange)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                InfoPill("Question ${questionIndex + 1} / ${quizQuestions.size}", Modifier.weight(1f))
                InfoPill("Score: $score / 10", Modifier.weight(1f), alignEnd = true)
            }

            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "⏱️  Time left: ${remainingSeconds.coerceAtLeast(0)}s",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (remainingSeconds <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "${totalSeconds}s",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (remainingSeconds.coerceAtLeast(0).toFloat() / totalSeconds).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                        color = if (remainingSeconds <= 3) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 22.dp, horizontal = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        "Which country is this?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        question.flag,
                        fontSize = 88.sp,
                        lineHeight = 100.sp,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "Choose the country that matches this flag.",
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.choices.forEach { answer ->
                    Button(
                        onClick = { onAnswer(answer) },
                        enabled = !hasAnswered,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = RoundedCornerShape(17.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                    ) {
                        Text(answer, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            OutlinedButton(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Restart Quiz", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ResultsScreen(
    playerName: String,
    score: Int,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onPlayAgain: () -> Unit,
    onNewProfile: () -> Unit,
) {
    ScreenScrollContainer {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            AppHeader(darkMode = darkMode, onDarkModeChange = onDarkModeChange)

            Card(
                shape = RoundedCornerShape(30.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("🏆", fontSize = 54.sp, lineHeight = 62.sp)
                    Text(
                        "Quiz Results",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        "$playerName, you scored $score/10!",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        performanceMessage(score),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))

                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
                        shape = RoundedCornerShape(17.dp),
                    ) {
                        Text("Play Again", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onNewProfile,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        shape = RoundedCornerShape(17.dp),
                    ) {
                        Text("New Profile", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenScrollContainer(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
        ) {
            content()
        }
    }
}

@Composable
private fun AppHeader(darkMode: Boolean, onDarkModeChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "🌍 Guess the Country",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Text("Geography quiz", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Text("Dark Mode", style = MaterialTheme.typography.labelMedium)
            Switch(
                checked = darkMode,
                onCheckedChange = onDarkModeChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

@Composable
private fun InfoPill(label: String, modifier: Modifier = Modifier, alignEnd: Boolean = false) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Text(
            text = label,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = if (alignEnd) TextAlign.End else TextAlign.Start,
            maxLines = 1,
        )
    }
}

private fun performanceMessage(score: Int): String = when {
    score == 10 -> "Perfect score! You know your flags brilliantly."
    score >= 8 -> "Excellent work! Your geography knowledge is strong."
    score >= 6 -> "Great job! You identified most of the flags."
    score >= 4 -> "Nice effort! A little more practice will help."
    else -> "Keep exploring and try again. You can do it!"
}
