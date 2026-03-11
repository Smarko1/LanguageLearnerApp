package com.smarko.languageLearner.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.smarko.languageLearner.viewmodel.AuthViewModel
import com.smarko.languageLearner.viewmodel.LearningViewModel
import com.smarko.languageLearner.viewmodel.UserViewModel

object BottomNavRoutes {
    const val FLASHCARDS = "bottom_flashcards"
    const val LEARNING_PATH = "bottom_learning_path"
    const val PROFILE = "bottom_profile"
    const val LESSON_DETAIL = "lesson_detail/{lessonId}"
    fun lessonDetailRoute(lessonId: String) = "lesson_detail/$lessonId"
    const val FLASHCARD_PRACTICE = "flashcard_practice/{lessonId}"
    fun flashcardPracticeRoute(lessonId: String) = "flashcard_practice/$lessonId"
    const val TEST_SCREEN = "test_screen/{lessonId}"
    fun testScreenRoute(lessonId: String) = "test_screen/$lessonId"
}

data class BottomNavItem(
    val route: String,
    val label: String
)

@Composable
fun MainAppContainer(authViewModel: AuthViewModel) {
    val internalNavController = rememberNavController()
    val learningViewModel: LearningViewModel = viewModel()
    val userViewModel: UserViewModel = viewModel()

    val user by userViewModel.user.collectAsState()

    LaunchedEffect(user.selectedLanguage) {
        if (user.selectedLanguage.isNotEmpty()) {
            learningViewModel.loadLessons(user.selectedLanguage)
        }
    }

    val navItems = listOf(
        BottomNavItem(BottomNavRoutes.FLASHCARDS, "SZÓKÁRTYÁK"),
        BottomNavItem(BottomNavRoutes.LEARNING_PATH, "TANULÁS"),
        BottomNavItem(BottomNavRoutes.PROFILE, "PROFIL")
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                modifier = Modifier.height(60.dp),
                windowInsets = WindowInsets(0.dp),
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                val navBackStackEntry by internalNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                navItems.forEach { item ->
                    NavigationBarItem(
                        icon = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        onClick = {
                            internalNavController.navigate(item.route) {
                                popUpTo(internalNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = internalNavController,
            startDestination = BottomNavRoutes.LEARNING_PATH,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None }
        ) {
            composable(BottomNavRoutes.FLASHCARDS) {
                FlashcardsScreen(
                    navController = internalNavController,
                    viewModel = learningViewModel
                )
            }
            composable(BottomNavRoutes.LEARNING_PATH) {
                LearningPathScreen(
                    navController = internalNavController,
                    viewModel = learningViewModel,
                    userViewModel = userViewModel
                )
            }
            composable(BottomNavRoutes.PROFILE) {
                ProfileScreen(
                    authViewModel = authViewModel,
                    userViewModel = userViewModel
                )
            }

            composable(
                route = BottomNavRoutes.LESSON_DETAIL,
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
            ) { backStackEntry ->
                val lessonId = backStackEntry.arguments?.getString("lessonId")
                if (lessonId != null) {
                    LessonDetailScreen(
                        lessonId = lessonId,
                        navController = internalNavController,
                        viewModel = learningViewModel
                    )
                }
            }

            composable(
                route = BottomNavRoutes.FLASHCARD_PRACTICE,
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
            ) { backStackEntry ->
                val lessonId = backStackEntry.arguments?.getString("lessonId")
                if (lessonId != null) {
                    FlashcardPracticeScreen(
                        lessonId = lessonId,
                        navController = internalNavController,
                        viewModel = learningViewModel
                    )
                }
            }

            composable(
                route = BottomNavRoutes.TEST_SCREEN,
                arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
            ) { backStackEntry ->
                val lessonId = backStackEntry.arguments?.getString("lessonId")
                if (lessonId != null) {
                    TestScreen(
                        lessonId = lessonId,
                        navController = internalNavController,
                        viewModel = learningViewModel,
                        userViewModel = userViewModel
                    )
                }
            }
        }
    }
}