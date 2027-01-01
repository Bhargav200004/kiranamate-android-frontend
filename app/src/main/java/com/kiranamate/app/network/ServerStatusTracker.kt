package com.kiranamate.app.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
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
 * Tracks both device network connectivity and backend server reachability
 * across the entire app.
 *
 * - Network connectivity is monitored live via [ConnectivityManager].
 * - Server reachability is updated automatically by [ServerStatusInterceptor]
 *   on every outgoing Retrofit/OkHttp call, and via [checkServerAvailability].
 */
@Singleton
class ServerStatusTracker @Inject constructor(
    @ApplicationContext context: Context,
    @Named("baseUrl") private val baseUrl: String
) {
    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val _isNetworkOffline = MutableStateFlow(!isNetworkConnected())
    val isNetworkOffline: StateFlow<Boolean> = _isNetworkOffline.asStateFlow()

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

    init {
        runCatching {
            connectivityManager.registerDefaultNetworkCallback(
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        _isNetworkOffline.value = false
                    }

                    override fun onCapabilitiesChanged(
                        network: Network,
                        networkCapabilities: NetworkCapabilities
                    ) {
                        val hasInternet =
                            networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        _isNetworkOffline.value = !hasInternet
                    }

                    override fun onLost(network: Network) {
                        _isNetworkOffline.value = !isNetworkConnected()
                    }

                    override fun onUnavailable() {
                        _isNetworkOffline.value = true
                    }
                }
            )
        }
    }

    fun isNetworkConnected(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun markNetworkOffline() {
        _isNetworkOffline.value = true
    }

    fun markNetworkOnline() {
        _isNetworkOffline.value = false
    }

    fun markServerOffline() {
        _isServerOffline.value = true
    }

    fun markServerOnline() {
        _isServerOffline.value = false
    }

    /**
     * Checks device network first, then probes [baseUrl] with a lightweight HEAD
     * request to determine whether the server is back online.
     */
    suspend fun checkServerAvailability(): Boolean {
        if (!isNetworkConnected()) {
            markNetworkOffline()
            return false
        }
        markNetworkOnline()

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
            if (!isNetworkConnected()) {
                markNetworkOffline()
            } else {
                markServerOffline()
            }
            false
        } finally {
            _isChecking.value = false
        }
    }

    companion object {
        val SERVER_UNAVAILABLE_CODES = setOf(502, 503, 504)
    }
}
