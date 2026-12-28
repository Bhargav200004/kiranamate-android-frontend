package com.example.kiranamate_android_frontend.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Exposes global server availability state to the root navigation host
 * and triggers manual or automatic reconnection checks.
 */
@HiltViewModel
class ServerStatusViewModel @Inject constructor(
    private val serverStatusTracker: ServerStatusTracker
) : ViewModel() {

    val isServerOffline: StateFlow<Boolean> = serverStatusTracker.isServerOffline
    val isChecking: StateFlow<Boolean> = serverStatusTracker.isChecking

    fun retryConnection() {
        viewModelScope.launch {
            serverStatusTracker.checkServerAvailability()
        }
    }
}

