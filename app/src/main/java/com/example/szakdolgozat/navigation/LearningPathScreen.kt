package com.example.szakdolgozat.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.szakdolgozat.model.CourseProgress
import com.example.szakdolgozat.model.Lesson
import com.example.szakdolgozat.viewmodel.LearningViewModel
import com.example.szakdolgozat.viewmodel.UserViewModel

@Composable
fun LearningPathScreen(
    navController: NavController,
    viewModel: LearningViewModel,
    userViewModel: UserViewModel
) {
    val lessons by viewModel.lessons.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val user by userViewModel.user.collectAsState()
    val currentProgress = user.courses[user.selectedLanguage] ?: CourseProgress()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(lessons, key = { _, lesson -> lesson.id }) { index, lesson ->

                    val isCompleted = currentProgress.completedLessons.contains(lesson.id)

                    LessonNode(
                        lesson = lesson,
                        isFirst = index == 0,
                        isLast = index == lessons.lastIndex,
                        isCompleted = isCompleted,
                        onClick = {
                            navController.navigate(
                                BottomNavRoutes.lessonDetailRoute(lesson.id)
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonNode(
    lesson: Lesson,
    isFirst: Boolean,
    isLast: Boolean,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    val circleColor = if (isCompleted) Color(0xFF58CC02) else MaterialTheme.colorScheme.primary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (!isFirst) {
            ConnectingLine()
        }

        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(circleColor)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = lesson.order.toString(),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = lesson.title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp)
        )

        if (!isLast) {
            ConnectingLine()
        }
    }
}

@Composable
private fun ConnectingLine() {
    Box(
        modifier = Modifier
            .width(4.dp)
            .height(32.dp)
            .background(Color.LightGray)
    )
}