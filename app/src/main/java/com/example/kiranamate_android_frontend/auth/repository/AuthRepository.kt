package com.example.kiranamate_android_frontend.auth.repository

import com.example.kiranamate_android_frontend.auth.data.remote.dto.JWTPayloadResponse
import com.example.kiranamate_android_frontend.auth.data.remote.dto.PoolNotificationResponse
import com.example.kiranamate_android_frontend.auth.model.AuthResponse
import kotlinx.coroutines.flow.Flow

/**
 * Contract for authentication operations.
 */
interface AuthRepository {
    /** Send the Google ID token to the Kiranamate backend and receive a JWT. */
    suspend fun verifyGoogleToken(googleToken: String , fmcId : String?): Result<AuthResponse>

    /**
     * Validate an existing JWT against the backend.
     * Returns [Result.failure] on 401 (expired/invalid) or network error.
     */
    suspend fun verifyToken(jwt: String): Result<JWTPayloadResponse>

    /** Persist the JWT securely via DataStore. */
    suspend fun saveJwt(jwt: String)

    /** Observe the stored JWT as a Flow — emits null when no token is present. */
    val jwtFlow: Flow<String?>

    /** Clear the stored JWT (sign-out). */
    suspend fun clearJwt()
}
