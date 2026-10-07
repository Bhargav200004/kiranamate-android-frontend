package com.example.kiranamate_android_frontend.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// State — auth concern for the Home screen
// ─────────────────────────────────────────────────────────────────────────────

data class HomeAuthState(
    val navigateToAuth: Boolean = false
)

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel — ONLY AuthRepository injected
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Handles auth-scoped operations on the Home screen:
 *  - Explicit logout (user taps Sign Out)
 *  - Forced logout when [com.example.kiranamate_android_frontend.item.viewmodel.ItemListViewModel] signals a 401 session-expired
 *
 * Item operations (list, search, delete) live in [com.example.kiranamate_android_frontend.item.viewmodel.ItemListViewModel].
 * This mirrors the pattern in the auth module where [AuthViewModel] and
 * [SplashViewModel] each own a single auth concern.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeAuthState())
    val state: StateFlow<HomeAuthState> = _state.asStateFlow()

    /** User explicitly tapped Sign Out. */
    fun logout() {
        viewModelScope.launch {
            authRepository.clearJwt()
            _state.value = HomeAuthState(navigateToAuth = true)
        }
    }

    /** Called when a 401 is detected in [com.example.kiranamate_android_frontend.item.viewmodel.ItemListViewModel] — clears the stale JWT. */
    fun handleSessionExpired() {
        viewModelScope.launch {
            authRepository.clearJwt()
            _state.value = HomeAuthState(navigateToAuth = true)
        }
    }

    fun onNavigatedToAuth() {
        _state.value = HomeAuthState(navigateToAuth = false)
    }
}
