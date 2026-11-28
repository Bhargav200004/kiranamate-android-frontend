package com.example.kiranamate_android_frontend.auth.repository

import com.example.kiranamate_android_frontend.auth.data.local.TokenDataStore
import com.example.kiranamate_android_frontend.auth.data.remote.KiranaAuthApi
import com.example.kiranamate_android_frontend.auth.data.remote.dto.GoogleTokenRequest
import com.example.kiranamate_android_frontend.auth.data.remote.dto.JWTPayloadResponse
import com.example.kiranamate_android_frontend.auth.data.remote.dto.JWTVerifyRequest
import com.example.kiranamate_android_frontend.auth.data.remote.dto.PoolNotificationResponse
import com.example.kiranamate_android_frontend.auth.model.AuthResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Production implementation of [AuthRepository].
 *
 * Dependencies injected by Hilt:
 *  - [api]        → Retrofit service (via [NetworkModule])
 *  - [tokenStore] → DataStore wrapper (via [TokenDataStore] @Singleton)
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: KiranaAuthApi,
    private val tokenStore: TokenDataStore
) : AuthRepository {

    override suspend fun verifyGoogleToken(googleToken: String , fmcId : String?): Result<AuthResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = api.authenticateWithGoogle(GoogleTokenRequest(googleToken , fmcId = fmcId))
                AuthResponse(
                    accessToken     = response.accessToken,
                    isNewUser       = response.isNewUser,
                    profileImageUrl = response.profileImageUrl,
                    tokenType       = response.tokenType,
                    userEmail       = response.userEmail,
                    userId          = response.userId,
                    userName        = response.userName
                )
            }
        }

    override suspend fun verifyToken(jwt: String): Result<JWTPayloadResponse> =
        withContext(Dispatchers.IO) {
            runCatching {
                api.verifyToken(JWTVerifyRequest(accessToken = jwt))
            }
        }

    override suspend fun saveJwt(jwt: String) {
        tokenStore.saveJwt(jwt)
    }

    override val jwtFlow: Flow<String?> = tokenStore.jwtFlow

    override suspend fun clearJwt() {
        tokenStore.clearJwt()
    }
}
