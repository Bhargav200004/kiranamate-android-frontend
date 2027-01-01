package com.kiranamate.app.network

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.PortUnreachableException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Passive OkHttp interceptor that observes every API call to distinguish
 * between device network loss and backend server unavailability.
 *
 * It never swallows exceptions or alters responses, preserving all existing
 * repository and ViewModel behaviour.
 */
@Singleton
class ServerStatusInterceptor @Inject constructor(
    private val serverStatusTracker: ServerStatusTracker
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        return try {
            val response = chain.proceed(chain.request())
            serverStatusTracker.markNetworkOnline()
            if (response.code in ServerStatusTracker.SERVER_UNAVAILABLE_CODES) {
                serverStatusTracker.markServerOffline()
            } else {
                serverStatusTracker.markServerOnline()
            }
            response
        } catch (e: IOException) {
            if (e.isConnectionFailure()) {
                if (!serverStatusTracker.isNetworkConnected()) {
                    serverStatusTracker.markNetworkOffline()
                } else {
                    serverStatusTracker.markNetworkOnline()
                    serverStatusTracker.markServerOffline()
                }
            }
            throw e
        }
    }

    private fun Throwable.isConnectionFailure(): Boolean {
        var current: Throwable? = this
        while (current != null) {
            when (current) {
                is ConnectException,
                is SocketTimeoutException,
                is UnknownHostException,
                is NoRouteToHostException,
                is PortUnreachableException -> return true
            }
            current = current.cause
        }
        return false
    }
}
