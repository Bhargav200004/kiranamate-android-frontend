package com.example.kiranamate_android_frontend.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kiranamate_android_frontend.auth.viewmodel.SplashState
import com.example.kiranamate_android_frontend.auth.viewmodel.SplashViewModel
import com.example.kiranamate_android_frontend.ui.theme.DarkBackground

/**
 * Transparent router composable for the Splash destination.
 *
 * The [viewModel] is passed in from [MainActivity] (via AppNavigation) so that
 * both [MainActivity.setKeepOnScreenCondition] and this composable share the
 * EXACT same instance — preventing the double-call bug that occurred when
 * hiltViewModel() created a second instance scoped to the NavBackStackEntry.
 */
@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.Yellow)
    )


}
