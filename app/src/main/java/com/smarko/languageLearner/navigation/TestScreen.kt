package com.smarko.languageLearner.navigation

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.smarko.languageLearner.model.CourseProgress
import com.smarko.languageLearner.model.TestQuestion
import com.smarko.languageLearner.viewmodel.LearningViewModel
import com.smarko.languageLearner.viewmodel.UserViewModel
import java.util.Locale
@Composable
fun TestScreen(
    lessonId: String,
    navController: NavController,
    viewModel: LearningViewModel,
    userViewModel: UserViewModel
) {
    val lessons by viewModel.lessons.collectAsState()
    val lesson = lessons.find { it.id == lessonId }
    val questions = lesson?.tests ?: emptyList()

    val user by userViewModel.user.collectAsState()
    val currentProgress = user.courses[user.selectedLanguage] ?: CourseProgress()
    val wasAlreadyCompletedAtStart = remember { currentProgress.completedLessons.contains(lessonId) }

    var currentQuestionIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var isTestFinished by remember { mutableStateOf(false) }
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var isAnswerChecked by remember { mutableStateOf(false) }
    var xpEarnedNow by remember { mutableStateOf(false) }

    val context = LocalContext.current
    var tts: TextToSpeech? by remember { mutableStateOf(null) }

    DisposableEffect(Unit) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) { tts?.language = Locale.ENGLISH }
        }
        onDispose { tts?.stop(); tts?.shutdown() }
    }

    LaunchedEffect(isTestFinished) {
        if (isTestFinished) {
            val isPerfectScore = score == questions.size
            if (isPerfectScore && !wasAlreadyCompletedAtStart) {
                val xpEarned = score * 10
                userViewModel.completeLesson(lessonId, xpEarned)
                xpEarnedNow = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 0.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-8).dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.offset(x = (-12).dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Vissza",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = if (!isTestFinished && questions.isNotEmpty()) "Teszt: ${currentQuestionIndex + 1}/${questions.size}" else "Eredmény",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.offset(x = (-8).dp)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (wasAlreadyCompletedAtStart && !isTestFinished && questions.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
                ) {
                    Text(
                        text = "Ezt a tesztet már teljesítetted.",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (questions.isEmpty()) {
                Spacer(modifier = Modifier.height(32.dp))
                Text("Ebben a leckében még nincsenek tesztek.")
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack() }) { Text("Vissza") }

            } else if (isTestFinished) {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = if (score == questions.size) "Tökéletes!" else "Teszt vége",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Pontszám: $score / ${questions.size}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFF58CC02)
                )

                Spacer(modifier = Modifier.height(8.dp))
                if (xpEarnedNow) {
                    val xpEarned = score * 10
                    Text("+$xpEarned XP", style = MaterialTheme.typography.titleLarge, color = Color(0xFF58CC02), fontWeight = FontWeight.Bold)
                } else if (wasAlreadyCompletedAtStart) {
                    Text("Már teljesítve (0 XP)", color = Color.Gray)
                } else {
                    Text("Nem tökéletes (0 XP)", color = MaterialTheme.colorScheme.error)
                }

                Spacer(modifier = Modifier.height(48.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Vissza a leckéhez", fontSize = 16.sp)
                }

            } else {
                Spacer(modifier = Modifier.height(16.dp))
                val currentQuestion = questions[currentQuestionIndex]

                when (currentQuestion.type) {
                    "fill_blank" -> FillBlankQuestion(currentQuestion)
                    "listening" -> ListeningQuestion(currentQuestion, tts)
                    "dialogue" -> DialogueQuestion(currentQuestion)
                    else -> Text("Ismeretlen kérdés típus")
                }

                Spacer(modifier = Modifier.height(32.dp))

                currentQuestion.options.forEach { option ->
                    val isSelected = selectedAnswer == option
                    val isCorrect = option == currentQuestion.correctAnswer

                    val buttonContainerColor = when {
                        isAnswerChecked && isCorrect -> Color(0xFF4CAF50)
                        isAnswerChecked && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val hasBorder = !isSelected && !isAnswerChecked

                    Button(
                        onClick = { if (!isAnswerChecked) selectedAnswer = option },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = buttonContainerColor,
                            contentColor = if (isSelected || isAnswerChecked) Color.White else MaterialTheme.colorScheme.onSurface
                        ),
                        border = if (hasBorder) BorderStroke(1.dp, MaterialTheme.colorScheme.outline) else null,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(text = option, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (!isAnswerChecked) {
                            isAnswerChecked = true
                            if (selectedAnswer == currentQuestion.correctAnswer) score++
                        } else {
                            if (currentQuestionIndex < questions.size - 1) {
                                currentQuestionIndex++
                                selectedAnswer = null
                                isAnswerChecked = false
                            } else {
                                isTestFinished = true
                            }
                        }
                    },
                    enabled = selectedAnswer != null,
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text(
                        text = if (!isAnswerChecked) "Ellenőrzés" else if (currentQuestionIndex < questions.size - 1) "Következő" else "Befejezés",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun FillBlankQuestion(question: TestQuestion) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Egészítsd ki a mondatot!", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = question.question.replace("___", "________"),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ListeningQuestion(question: TestQuestion, tts: TextToSpeech?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Hallgasd meg és válaszolj!", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { tts?.speak(question.audioText, TextToSpeech.QUEUE_FLUSH, null, null) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1CB0F6)),
            modifier = Modifier.height(50.dp)
        ) {
            Text("▶ Lejátszás", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DialogueQuestion(question: TestQuestion) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Párbeszéd - Válaszd ki a helyes választ!", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = question.question,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}