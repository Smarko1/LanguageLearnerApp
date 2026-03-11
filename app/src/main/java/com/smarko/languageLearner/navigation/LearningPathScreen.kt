package com.smarko.languageLearner.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.smarko.languageLearner.viewmodel.LearningViewModel
import com.smarko.languageLearner.viewmodel.UserViewModel

@Composable
fun LearningPathScreen(
    navController: NavController,
    viewModel: LearningViewModel,
    userViewModel: UserViewModel = viewModel()
) {
    val lessons by viewModel.lessons.collectAsState()
    val user by userViewModel.user.collectAsState()

    val currentLang = user.selectedLanguage
    val completedLessons = user.courses[currentLang]?.completedLessons ?: emptyList()

    val firstUncompletedIndex = lessons.indexOfFirst { !completedLessons.contains(it.id) }
    val currentIndex = if (firstUncompletedIndex == -1) lessons.size else firstUncompletedIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 0.dp, bottom = 0.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = currentLang,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (lessons.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 80.dp, top = 32.dp),
                reverseLayout = true
            ) {
                itemsIndexed(lessons) { index, lesson ->
                    val isCompleted = completedLessons.contains(lesson.id)
                    val isCurrent = index == currentIndex
                    val isLocked = index > currentIndex

                    val currentXOffset = if (index % 2 == 0) (-30).dp else 30.dp
                    val nextXOffset = if ((index + 1) % 2 == 0) (-30).dp else 30.dp

                    val infiniteTransition = rememberInfiniteTransition(label = "")
                    val scale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = if (isCurrent) 1.15f else 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1000, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = ""
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < lessons.size - 1) {
                            val lineColor = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.surfaceVariant

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val canvasWidth = size.width
                                val canvasHeight = size.height

                                drawLine(
                                    color = lineColor,
                                    start = Offset(canvasWidth / 2 + currentXOffset.toPx(), canvasHeight / 2),
                                    end = Offset(canvasWidth / 2 + nextXOffset.toPx(), -canvasHeight / 2),
                                    strokeWidth = 12.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 16.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                if (index % 2 != 0) {
                                    MountainLessonCard(lesson.title, isCurrent, isLocked)
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .offset(x = currentXOffset)
                                    .scale(scale)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isCompleted -> Color(0xFF4CAF50)
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .clickable(enabled = !isLocked) {
                                        navController.navigate(BottomNavRoutes.lessonDetailRoute(lesson.id))
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCompleted -> Icons.Default.Check
                                        isCurrent -> Icons.Default.Star
                                        else -> Icons.Default.Lock
                                    },
                                    contentDescription = null,
                                    tint = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 16.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (index % 2 == 0) {
                                    MountainLessonCard(lesson.title, isCurrent, isLocked)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MountainLessonCard(title: String, isCurrent: Boolean, isLocked: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCurrent) 6.dp else 2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (isLocked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}