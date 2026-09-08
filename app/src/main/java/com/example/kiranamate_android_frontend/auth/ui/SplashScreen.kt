package com.example.kiranamate_android_frontend.auth.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
fun SplashScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToAuth: () -> Unit,
    viewModel: SplashViewModel      // injected from parent, not created here
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        when (state) {
            is SplashState.NavigateToHome -> onNavigateToHome()
            is SplashState.NavigateToAuth -> onNavigateToAuth()
            SplashState.Checking          -> Unit
        }
    }

    // Seamless background — matches the system splash colour exactly so there
    // is no colour flash during the handoff from system splash → Compose.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    )
}
