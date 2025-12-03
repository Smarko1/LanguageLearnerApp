package com.example.szakdolgozat.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.szakdolgozat.viewmodel.AuthViewModel
import com.example.szakdolgozat.viewmodel.LearningViewModel
import com.example.szakdolgozat.viewmodel.UserViewModel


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
            NavigationBar {
                val navBackStackEntry by internalNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                navItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Box(modifier = Modifier.size(0.dp)) },
                        label = {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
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
@Composable
fun ProfileScreen(authViewModel: AuthViewModel, userViewModel: UserViewModel) {
    val user by userViewModel.user.collectAsState()
    val authUser by authViewModel.user.collectAsState()

    val currentProgress = userViewModel.getCurrentProgress()

    val level = (currentProgress.xp / 100) + 1
    val progressInLevel = (currentProgress.xp % 100).toFloat() / 100f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Profil", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Bejelentkezve mint:", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        Text(
            text = authUser?.email ?: "Betöltés...",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(text = "Válassz nyelvet:", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            LanguageButton(
                flagEmoji = "🇬🇧",
                languageName = "Angol",
                isSelected = user.selectedLanguage == "Angol",
                onClick = { userViewModel.changeLanguage("Angol") }
            )

            LanguageButton(
                flagEmoji = "🇫🇷",
                languageName = "Francia",
                isSelected = user.selectedLanguage == "Francia",
                onClick = { userViewModel.changeLanguage("Francia") }
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "${user.selectedLanguage} szint: $level",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Összes XP: ${currentProgress.xp}",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Következő szint:", style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { progressInLevel },
            modifier = Modifier.fillMaxWidth().height(12.dp),
        )
        Text(
            text = "${currentProgress.xp % 100} / 100 XP",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(onClick = { authViewModel.signOut() }) {
            Text("Kijelentkezés")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun LanguageButton(
    flagEmoji: String,
    languageName: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
            ),
            modifier = Modifier.size(64.dp),
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(text = flagEmoji, style = androidx.compose.ui.text.TextStyle(fontSize = 32.sp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = languageName,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}