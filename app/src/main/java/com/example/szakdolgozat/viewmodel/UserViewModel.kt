package com.example.szakdolgozat.viewmodel

import androidx.lifecycle.ViewModel
import com.example.szakdolgozat.model.CourseProgress
import com.example.szakdolgozat.model.User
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
        val userId = auth.currentUser?.uid ?: return
        db.collection("users").document(userId)
            .update("selectedLanguage", language)
    }
    fun completeLesson(lessonId: String, xpEarned: Int) {
        val userId = auth.currentUser?.uid ?: return
        val currentLang = _user.value.selectedLanguage
        val currentProgress = getCurrentProgress()
        val newXp = currentProgress.xp + xpEarned
        val newCompletedList = if (currentProgress.completedLessons.contains(lessonId)) {
            currentProgress.completedLessons
        } else {
            currentProgress.completedLessons + lessonId
        }

        val updatedProgress = CourseProgress(newXp, newCompletedList)
        db.collection("users").document(userId)
            .update("courses.$currentLang", updatedProgress)
            .addOnFailureListener {
                val updatedCourses = _user.value.courses.toMutableMap()
                updatedCourses[currentLang] = updatedProgress

                db.collection("users").document(userId)
                    .set(mapOf("courses" to updatedCourses), SetOptions.merge())
            }
    }
}