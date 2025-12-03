package com.example.szakdolgozat.model

data class User(
    val selectedLanguage: String = "Angol",
    val courses: Map<String, CourseProgress> = emptyMap()
)

data class CourseProgress(
    val xp: Int = 0,
    val completedLessons: List<String> = emptyList()
)