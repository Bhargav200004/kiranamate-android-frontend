package com.example.kiranamate_android_frontend.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kiranamate_android_frontend.auth.model.AuthResponse
import com.example.kiranamate_android_frontend.auth.repository.AuthRepository
import com.example.kiranamate_android_frontend.util.getFmcToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

// ─────────────────────────────────────────────────────────────────────────────
// ViewModel
// ─────────────────────────────────────────────────────────────────────────────

/**
 * ViewModel for the Auth screen.
 *
 * [AuthRepository] is injected by Hilt — no Application reference or
 * manual ViewModelFactory needed.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state.asStateFlow()

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Called by the UI after the Credential Manager returns a valid Google ID token.
     * Sends the token to the backend, stores the JWT, and emits [AuthState.Success].
     */
    fun onGoogleSignInResult(googleToken: String) {
        if (_state.value is AuthState.Loading) return // guard against duplicate taps

        viewModelScope.launch {
            _state.value = AuthState.Loading

            val fmcId = getFmcToken()

            repository.verifyGoogleToken(googleToken , fmcId)
                .onSuccess { authResponse: AuthResponse ->
                    repository.saveJwt(authResponse.accessToken)
                    _state.value = AuthState.Success(isNewUser = authResponse.isNewUser , userName = authResponse.userName)
                }
                .onFailure { throwable ->
                    _state.value = AuthState.Error(error = throwable.toAuthError())
                }
        }
    }

    /**
     * Called when the Credential Manager flow is cancelled or fails before
     * even getting a token (e.g. user dismissed the picker).
     */
    fun onGoogleSignInCancelled() {
        // Cancelled is silent — we just return to Idle, no error shown
        _state.value = AuthState.Idle
    }

    /**
     * Called when a credential/unexpected error occurs before token retrieval.
     */
    fun onGoogleSignInError(throwable: Throwable) {
        _state.value = AuthState.Error(error = throwable.toAuthError())
    }

    /**
     * Resets state to [AuthState.Idle] after the error UI has been acknowledged.
     */
    fun clearError() {
        if (_state.value is AuthState.Error) {
            _state.value = AuthState.Idle
        }
    }

    /**
     * Resets state to [AuthState.Idle] after the welcome dialog has been dismissed
     * (navigation is handled by the NavHost, not here).
     */
    fun clearSuccess() {
        _state.value = AuthState.Idle
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    /**
     * Maps a raw [Throwable] to a user-friendly [AuthError] category.
     */
    private fun Throwable.toAuthError(): AuthError = when (this) {
        is UnknownHostException   -> AuthError.ServerUnreachable
        is ConnectException       -> AuthError.ServerUnreachable
        is SocketTimeoutException -> AuthError.ServerUnreachable
        else -> AuthError.Unknown(
            message = localizedMessage ?: "Sign-in failed. Please try again."
        )
    }
}
