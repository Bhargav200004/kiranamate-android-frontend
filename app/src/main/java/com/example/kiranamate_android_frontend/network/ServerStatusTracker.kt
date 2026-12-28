package com.example.kiranamate_android_frontend.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Tracks whether the backend server is reachable across the entire app.
 *
 * Updated automatically by [ServerStatusInterceptor] on every outgoing
 * Retrofit/OkHttp call without altering any existing request or response
 * behaviour. Also provides [checkServerAvailability] for manual/periodic
 * recovery checks.
 */
@Singleton
class ServerStatusTracker @Inject constructor(
    @Named("baseUrl") private val baseUrl: String
) {
    private val _isServerOffline = MutableStateFlow(false)
    val isServerOffline: StateFlow<Boolean> = _isServerOffline.asStateFlow()

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private val healthCheckClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(3, TimeUnit.SECONDS)
            .writeTimeout(3, TimeUnit.SECONDS)
            .build()
    }

    fun markServerOffline() {
        _isServerOffline.value = true
    }

    fun markServerOnline() {
        _isServerOffline.value = false
    }

    /**
     * Probes [baseUrl] with a lightweight HEAD request to determine whether the
     * server is back online. Any HTTP response other than 502/503/504 proves
     * the server process is running and reachable.
     */
    suspend fun checkServerAvailability(): Boolean {
        if (_isChecking.value) return !_isServerOffline.value
        _isChecking.value = true
        return try {
            withContext(Dispatchers.IO) {
                val request = Request.Builder()
                    .url(baseUrl)
                    .head()
                    .build()

                healthCheckClient.newCall(request).execute().use { response ->
                    val reachable = response.code !in SERVER_UNAVAILABLE_CODES
                    if (reachable) {
                        markServerOnline()
                    } else {
                        markServerOffline()
                    }
                    reachable
                }
            }
        } catch (_: IOException) {
            markServerOffline()
            false
        } finally {
            _isChecking.value = false
        }
    }

    companion object {
        val SERVER_UNAVAILABLE_CODES = setOf(502, 503, 504)
    }
}

