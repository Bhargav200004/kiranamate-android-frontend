package com.kiranamate.app.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Exposes global network & server availability state to the root navigation
 * host and triggers manual or automatic reconnection checks.
 */
@HiltViewModel
class ServerStatusViewModel @Inject constructor(
    private val serverStatusTracker: ServerStatusTracker
) : ViewModel() {

    val isNetworkOffline: StateFlow<Boolean> = serverStatusTracker.isNetworkOffline
    val isServerOffline: StateFlow<Boolean> = serverStatusTracker.isServerOffline
    val isChecking: StateFlow<Boolean> = serverStatusTracker.isChecking

    init {
        viewModelScope.launch {
            var wasNetworkOffline = isNetworkOffline.value
            isNetworkOffline.collect { offline ->
                if (wasNetworkOffline && !offline && isServerOffline.value) {
                    serverStatusTracker.checkServerAvailability()
                }
                wasNetworkOffline = offline
            }
        }
    }

    fun retryConnection() {
        viewModelScope.launch {
            serverStatusTracker.checkServerAvailability()
        }
    }
}
