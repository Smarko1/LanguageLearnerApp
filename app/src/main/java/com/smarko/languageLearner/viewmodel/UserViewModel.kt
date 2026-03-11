package com.smarko.languageLearner.viewmodel

import androidx.lifecycle.ViewModel
import com.smarko.languageLearner.model.CourseProgress
import com.smarko.languageLearner.model.User
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UserViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _user = MutableStateFlow(User())
    val user: StateFlow<User> = _user
    fun getCurrentProgress(): CourseProgress {
        val currentLang = _user.value.selectedLanguage
        return _user.value.courses[currentLang] ?: CourseProgress()
    }

    init {
        listenToUserData()
    }

    private fun listenToUserData() {
        val userId = auth.currentUser?.uid ?: return

        db.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener

                if (snapshot != null && snapshot.exists()) {
                    val user = snapshot.toObject(User::class.java)
                    if (user != null) {
                        _user.value = user
                    }
                } else {
                    initializeUser(userId)
                }
            }
    }

    private fun initializeUser(userId: String) {
        val initialMap = mapOf("Angol" to CourseProgress(0, emptyList()))
        val newUser = User(selectedLanguage = "Angol", courses = initialMap)
        db.collection("users").document(userId).set(newUser)
    }

    fun changeLanguage(language: String) {
        _user.value = _user.value.copy(selectedLanguage = language)
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .update("selectedLanguage", language)
            .addOnSuccessListener {
            }
            .addOnFailureListener { e ->
            }
    }
    fun completeLesson(lessonId: String, xpEarned: Int) {
        val userId = auth.currentUser?.uid ?: return
        val currentLang = _user.value.selectedLanguage
        val currentProgress = getCurrentProgress()

        if (!currentProgress.completedLessons.contains(lessonId)) {
            val newXp = currentProgress.xp + xpEarned
            val newCompletedList = currentProgress.completedLessons + lessonId
            val updatedProgress = currentProgress.copy(xp = newXp, completedLessons = newCompletedList)

            val updatedCoursesLocal = _user.value.courses.toMutableMap()
            updatedCoursesLocal[currentLang] = updatedProgress
            _user.value = _user.value.copy(courses = updatedCoursesLocal)

            db.collection("users").document(userId)
                .update("courses.$currentLang", updatedProgress)
                .addOnFailureListener {
                    db.collection("users").document(userId)
                        .set(mapOf("courses" to updatedCoursesLocal), com.google.firebase.firestore.SetOptions.merge())
                }
        }
    }
    fun completeFlashcards(lessonId: String, xpEarned: Int) {
        val userId = auth.currentUser?.uid ?: return
        val currentLang = _user.value.selectedLanguage
        val currentProgress = getCurrentProgress()

        if (!currentProgress.completedFlashcards.contains(lessonId)) {
            val newXp = currentProgress.xp + xpEarned
            val newCompletedFlashcards = currentProgress.completedFlashcards + lessonId

            val updatedProgress = currentProgress.copy(xp = newXp, completedFlashcards = newCompletedFlashcards)

            val updatedCoursesLocal = _user.value.courses.toMutableMap()
            updatedCoursesLocal[currentLang] = updatedProgress
            _user.value = _user.value.copy(courses = updatedCoursesLocal)

            db.collection("users").document(userId)
                .update("courses.$currentLang", updatedProgress)
                .addOnFailureListener {
                    db.collection("users").document(userId)
                        .set(mapOf("courses" to updatedCoursesLocal), com.google.firebase.firestore.SetOptions.merge())
                }
        }
    }
}