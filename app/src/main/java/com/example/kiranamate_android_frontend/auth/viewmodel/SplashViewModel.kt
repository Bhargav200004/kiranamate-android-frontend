package com.example.kiranamate_android_frontend.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.auth.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// Startup navigation state
// ─────────────────────────────────────────────────────────────────────────────

sealed class SplashState {
    /** Token check in progress — keep the system splash screen alive. */
    object Checking : SplashState()

    /** Token is valid — navigate to the Home screen. */
    object NavigateToHome : SplashState()

    /** No token, or token is expired/invalid — navigate to Auth screen. */
    object NavigateToAuth : SplashState()
}

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

private const val MINIMUM_SPLASH_DURATION_MS = 1_200L   // 1.2 s branded experience

/**
 * Handles startup token validation while enforcing a minimum splash duration.
 *
 * Both coroutines run in parallel:
 *  - [minDelay]    → always waits [MINIMUM_SPLASH_DURATION_MS]
 *  - [tokenCheck]  → reads JWT → calls /verify-token (or skips if no token)
 *
 * Navigation only fires once BOTH have completed, so:
 *  - If token check is fast  → the user still sees the full branded animation.
 *  - If token check is slow  → navigation fires as soon as it finishes (no double-wait).
 */
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<SplashState>(SplashState.Checking)
    val state: StateFlow<SplashState> = _state.asStateFlow()

    init {
        checkTokenWithMinimumDelay()
    }

    private fun checkTokenWithMinimumDelay() {
        viewModelScope.launch {
            // Run both in parallel — navigation waits for the slower of the two
            val minDelay = async { delay(MINIMUM_SPLASH_DURATION_MS) }
            val tokenResult = async { resolveTokenState() }

            minDelay.await()                    // guarantee minimum branded display
            _state.value = tokenResult.await()  // then apply the navigation result
        }
    }

    /**
     * Determines the correct [SplashState] based on the stored JWT.
     * This is the pure "what should we do?" logic — no side effects on state.
     */
    private suspend fun resolveTokenState(): SplashState {
        val jwt = repository.jwtFlow.first()

        if (jwt == null) {
            return SplashState.NavigateToAuth
        }

        return repository.verifyToken(jwt).fold(
            onSuccess = { SplashState.NavigateToHome },
            onFailure = {
                // Token is stale — wipe it so the user signs in fresh
                repository.clearJwt()
                SplashState.NavigateToAuth
            }
        )
    }

    /** Exposes whether the check is still in progress (used by MainActivity to gate the system splash). */
    val isChecking: Boolean get() = _state.value is SplashState.Checking
}
