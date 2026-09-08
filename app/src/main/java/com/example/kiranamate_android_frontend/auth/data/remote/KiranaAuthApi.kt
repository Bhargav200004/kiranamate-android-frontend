package com.example.kiranamate_android_frontend.auth.data.remote

import com.example.kiranamate_android_frontend.auth.data.remote.dto.BackendAuthResponse
import com.example.kiranamate_android_frontend.auth.data.remote.dto.GoogleTokenRequest
import com.example.kiranamate_android_frontend.auth.data.remote.dto.JWTPayloadResponse
import com.example.kiranamate_android_frontend.auth.data.remote.dto.JWTVerifyRequest
import retrofit2.http.Body
import retrofit2.http.POST

interface KiranaAuthApi {

    /** Exchange a Google ID token for a Kiranamate JWT. */
    @POST("auth/google")
    suspend fun authenticateWithGoogle(
        @Body body: GoogleTokenRequest
    ): BackendAuthResponse

    /**
     * Validate an existing JWT and return its claims.
     * Returns 401 if the token is expired or invalid.
     */
    @POST("auth/verify-token")
    suspend fun verifyToken(
        @Body body: JWTVerifyRequest
    ): JWTPayloadResponse
}
