package com.smarko.languageLearner.model

data class User(
    val username: String = "",
    val selectedLanguage: String = "Angol",
    val courses: Map<String, CourseProgress> = emptyMap()
)

data class CourseProgress(
    val xp: Int = 0,
    val completedLessons: List<String> = emptyList(),
    val completedFlashcards: List<String> = emptyList()
)