package com.smarko.languageLearner.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val _user = MutableStateFlow<FirebaseUser?>(null)
    val user: StateFlow<FirebaseUser?> = _user
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        _user.value = auth.currentUser
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                _user.value = result.user
                _error.value = null
                Log.d("AuthViewModel", "Sikeres bejelentkezés: ${result.user?.uid}")
            } catch (e: FirebaseAuthException) {
                _error.value = mapFirebaseError(e)
                Log.w("AuthViewModel", "Bejelentkezési hiba: ${e.errorCode}", e)
            } catch (e: Exception) {
                _error.value = "Ismeretlen hiba történt."
                Log.w("AuthViewModel", "Bejelentkezési hiba", e)
            }
        }
    }

    fun register(email: String, password: String, username: String) {
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val userId = result.user?.uid
                if (userId != null) {
                    val db = FirebaseFirestore.getInstance()
                    val newUser = hashMapOf(
                        "username" to username,
                        "selectedLanguage" to "Angol",
                        "courses" to emptyMap<String, Any>()
                    )
                    db.collection("users").document(userId).set(newUser).await()
                }

                _user.value = result.user
                _error.value = null
                Log.d("AuthViewModel", "Sikeres regisztráció: $userId")
            } catch (e: FirebaseAuthException) {
                _error.value = mapFirebaseError(e)
                Log.w("AuthViewModel", "Regisztrációs hiba: ${e.errorCode}", e)
            } catch (e: Exception) {
                _error.value = "Ismeretlen hiba történt."
                Log.w("AuthViewModel", "Regisztrációs hiba", e)
            }
        }
    }

    fun signOut() {
        auth.signOut()
        _user.value = null
        Log.d("AuthViewModel", "Kijelentkezve")
    }

    private fun mapFirebaseError(e: FirebaseAuthException): String {
        return when (e.errorCode) {
            "ERROR_INVALID_EMAIL" -> "Érvénytelen e-mail cím formátum."
            "ERROR_WEAK_PASSWORD" -> "A jelszó túl gyenge (minimum 6 karakter)."
            "ERROR_EMAIL_ALREADY_IN_USE" -> "Ez az e-mail cím már regisztrálva van."
            "ERROR_WRONG_PASSWORD" -> "Helytelen jelszó."
            "ERROR_USER_NOT_FOUND" -> "Nincs ilyen e-mail címmel regisztrált felhasználó."
            else -> "Hiba történt: ${e.message}"
        }
    }

    fun clearError() {
        _error.value = null
    }
}