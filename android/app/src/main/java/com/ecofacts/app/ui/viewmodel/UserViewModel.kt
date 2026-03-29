package com.ecofacts.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ecofacts.app.data.model.User
import com.ecofacts.app.data.repository.FirebaseUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for user session management and authentication.
 * @author Irtiza Aziz
 */
@HiltViewModel
class UserViewModel @Inject constructor(
    private val firebaseRepository: FirebaseUserRepository
) : ViewModel() {

    // Current user as StateFlow
    val currentUser: StateFlow<User?> = firebaseRepository.getCurrentUserFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    /**
     * Sign In with Email/Password
     */
    fun signIn(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = firebaseRepository.signIn(email, password)
            if (result.isSuccess) {
                onResult(true, null)
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    /**
     * Sign Up
     */
    fun signUp(name: String, email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = firebaseRepository.signUp(name, email, password)
            if (result.isSuccess) {
                onResult(true, null)
            } else {
                onResult(false, result.exceptionOrNull()?.message ?: "Sign up failed")
            }
        }
    }

    /**
     * Guest Login
     */
    fun continueAsGuest(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = firebaseRepository.signInGuest()
            onResult(result.isSuccess)
        }
    }

    /**
     * Update user data
     */
    fun updateUser(user: User) {
        viewModelScope.launch {
            firebaseRepository.updateUser(user)
        }
    }

    /**
     * Add points and XP to user
     */
    fun addPointsAndXP(points: Int, xp: Int) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            firebaseRepository.addPoints(user.id, points, xp)
        }
    }

    /**
     * Update streak
     */
    fun updateStreak(newStreak: Int) {
        viewModelScope.launch {
            val user = currentUser.value ?: return@launch
            firebaseRepository.updateStreak(user.id, newStreak)
        }
    }

    /**
     * Sign out
     */
    fun signOut() {
        viewModelScope.launch {
            firebaseRepository.signOut()
        }
    }
}
