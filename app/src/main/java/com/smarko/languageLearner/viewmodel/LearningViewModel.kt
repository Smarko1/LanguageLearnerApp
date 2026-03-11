package com.smarko.languageLearner.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarko.languageLearner.model.Lesson
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LearningViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _lessons = MutableStateFlow<List<Lesson>>(emptyList())
    val lessons: StateFlow<List<Lesson>> = _lessons

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading
    private var currentLoadedLanguage = ""
    fun loadLessons(languageCollection: String) {
        if (currentLoadedLanguage == languageCollection) return

        currentLoadedLanguage = languageCollection
        fetchLessons(languageCollection)
    }

    private fun fetchLessons(collectionName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _lessons.value = emptyList()

            db.collection(collectionName)
                .orderBy("order", Query.Direction.ASCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w("LearningViewModel", "Listen failed.", error)
                        _isLoading.value = false
                        return@addSnapshotListener
                    }

                    if (snapshot != null) {
                        val lessonList = snapshot.documents.mapNotNull { doc ->
                            try {
                                doc.toObject(Lesson::class.java)?.copy(id = doc.id)
                            } catch (e: Exception) {
                                null
                            }
                        }
                        _lessons.value = lessonList
                        _isLoading.value = false
                    } else {
                        _isLoading.value = false
                    }
                }
        }
    }
}