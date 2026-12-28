package com.example.kiranamate_android_frontend.auth.viewmodel

// ─────────────────────────────────────────────────────────────────────────────
// Typed error domain
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Describes the category of authentication failure so the UI can render
 * a contextual error rather than a raw exception message.
 */
sealed class AuthError {
    /** Device has no active internet connection. */
    object NetworkUnavailable : AuthError()

    /** Backend is unreachable (connection refused, timeout, DNS failure, etc.). */
    object ServerUnreachable : AuthError()

    /** User dismissed the Google sign-in picker — not really an "error". */
    object Cancelled : AuthError()

    /** Any other failure; carries a human-readable message. */
    data class Unknown(val message: String) : AuthError()
}

// ─────────────────────────────────────────────────────────────────────────────
// UI State
// ─────────────────────────────────────────────────────────────────────────────

sealed class AuthState {
    /** Initial / after error cleared */
    object Idle : AuthState()

    /** Google Credential Manager flow is in progress OR backend call running */
    object Loading : AuthState()

    /**
     * Backend confirmed the token. JWT has been stored in DataStore.
     * @param isNewUser True → show "Welcome" dialog. False → show "Welcome Back" dialog.
     */
    data class Success(val isNewUser: Boolean , val userName: String) : AuthState()

    /**
     * Something went wrong. Use [error] to decide which UI to show.
     */
    data class Error(val error: AuthError) : AuthState()
}
