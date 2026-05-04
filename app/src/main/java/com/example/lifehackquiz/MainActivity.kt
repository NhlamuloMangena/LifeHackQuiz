package com.example.lifehackquiz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                QuizApp()
            }
        }
    }
}
data class Question(
    val statement: String,
    val isHack: Boolean,
    val explanation: String
)



@Composable
fun QuizApp() {
    var currentScreen by remember { mutableStateOf("welcome") }
    var score by remember { mutableIntStateOf(0) }
    var userAnswers by remember { mutableStateOf(listOf<Boolean>()) }

    val questions = listOf(
        Question("Paint keys in different colours to quickly identify", true,
            ""),
        Question("Leave your phone on the charger for 12 hours to boost usability", false,
            ""),
        Question("Using airplane mode charges your phone faster", true,
            ""),
        Question("Leave bread in the refridgerator to preserve", true,
            ""),
        Question("Shaving makes hair grow back quickly", false,
            ""),
        Question("Put eggs in a water bowl to identify rotten eggs", true,
        ""),
        Question("Energy drink is more effective than breakfast in the morning", false,
            ""),
        Question("Using airplane mode makes the signal better", false,
            ""),
        Question("Putting the phone in the refridgerator for a few minutes cools down the temperature of the phone", true,
            ""),
        Question("Petrol is the same as diesel", false,
        "")
    )



    when (currentScreen) {
        "welcome" -> WelcomeScreen { currentScreen = "quiz" }
        "quiz" -> QuizScreen(
            questions = questions,
            onQuizFinished = { finalScore, answers ->
                score = finalScore
                userAnswers = answers
                currentScreen = "score"
            }
        )
        "score" -> ScoreScreen(
            score = score,
            total = questions.size,
            onReview = { currentScreen = "review" },
            onRestart = {
                score = 0
                userAnswers = emptyList()
                currentScreen = "welcome"
            }
        )
        "review" -> ReviewScreen(
            questions = questions,
            userAnswers = userAnswers,
            onBack = { currentScreen = "score" }
        )
    }
}


@Composable
fun WelcomeScreen(onStart: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to Life Hack And Urban Myth",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "'Life Hack And Urban Myth' is a flashcard game to help you test your common sense and learn useful, safe real-world shortcuts.",
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(40.dp))
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Start", fontSize = 18.sp)
        }
    }
}


@Composable
fun QuizScreen(
    questions: List<Question>,
    onQuizFinished: (Int, List<Boolean>) -> Unit
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var showFeedback by remember { mutableStateOf(false) }
    var selectedAnswer by remember { mutableStateOf<Boolean?>(null) }
    val userAnswers = remember { mutableStateListOf<Boolean>() }

    val question = questions[currentIndex]
    val isCorrect = selectedAnswer == question.isHack

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Question ${currentIndex + 1}/${questions.size}", fontSize = 16.sp)
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = question.statement,
                modifier = Modifier.padding(20.dp),
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    selectedAnswer = true
                    showFeedback = true
                    if (question.isHack) score++
                },
                enabled =!showFeedback,
                modifier = Modifier.weight(1f)
            ) { Text("Hack") }

            Button(
                onClick = {
                    selectedAnswer = false
                    showFeedback = true
                    if (!question.isHack) score++
                },
                enabled =!showFeedback,
                modifier = Modifier.weight(1f)
            ) { Text("Myth") }
        }

        if (showFeedback) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = if (isCorrect) "Correct! That's a real time-saver!" else "Wrong! That's just an urban myth.",
                fontWeight = FontWeight.Bold,
                color = if (isCorrect) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
            Text(
                text = question.explanation,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                userAnswers.add(selectedAnswer?: false)
                if (currentIndex < questions.lastIndex) {
                    currentIndex++
                    showFeedback = false
                    selectedAnswer = null
                } else {
                    onQuizFinished(score, userAnswers.toList())
                }
            },
            enabled = showFeedback,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (currentIndex < questions.lastIndex) "Next" else "See Score")
        }
    }
}

// 3. SCORE SCREEN
@Composable
fun ScoreScreen(
    score: Int,
    total: Int,
    onReview: () -> Unit,
    onRestart: () -> Unit
) {
    val percentage = score * 100 / total
    val feedback = when {
        percentage >= 80 -> "Master Hacker!"
        percentage >= 50 -> "Great job!"
        else -> "Keep practising!"
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Quiz Complete!", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Text("You scored", fontSize = 18.sp)
        Text("$score / $total", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Text(feedback, fontSize = 20.sp)
        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = onReview, modifier = Modifier.fillMaxWidth()) {
            Text("Review Answers")
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onRestart, modifier = Modifier.fillMaxWidth()) {
            Text("Play Again")
        }
    }
}

// 4. REVIEW SCREEN
@Composable
fun ReviewScreen(
    questions: List<Question>,
    userAnswers: List<Boolean>,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Review", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            questions.forEachIndexed { index, question ->
                val userAns = userAnswers.getOrNull(index)?: false
                val correct = userAns == question.isHack
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(question.statement, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Correct: ${if (question.isHack) "Hack" else "Myth"}")
                        Text(
                            "Your answer: ${if (userAns) "Hack" else "Myth"} ${if (correct) "✓" else "✗"}",
                            color = if (correct) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Text("Explanation: ${question.explanation}", fontSize = 12.sp)
                    }
                }
            }
        }

        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Back to Score")
        }
    }
}