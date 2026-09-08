package com.example.kiranamate_android_frontend.auth.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Response from the Kiranamate backend after verifying the Google ID token.
 *
 * @param jwt       The JWT to store and use for all subsequent authenticated API calls.
 * @param isNewUser True if the backend created a new user account during this sign-in.
 */


data class AuthResponse(
    val accessToken: String,
    val isNewUser: Boolean,
    val profileImageUrl: String,
    val tokenType: String,
    val userEmail: String,
    val userId: String,
    val userName: String
)
