package com.example.kiranamate_android_frontend.di

import com.example.kiranamate_android_frontend.auth.data.local.TokenDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * OkHttp interceptor that automatically attaches the stored JWT as a
 * `Authorization: Bearer <token>` header on every outgoing request.
 *
 * If no token is stored the request is sent unauthenticated — the backend
 * will respond with 401 which the calling ViewModel can handle.
 *
 * [runBlocking] is intentional here: OkHttp interceptors run on background
 * threads so blocking them is safe and avoids turning the entire OkHttp call
 * chain into a coroutine context.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenDataStore.jwtFlow.first() }

        val request = if (token != null) {
            chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }

        return chain.proceed(request)
    }
}
