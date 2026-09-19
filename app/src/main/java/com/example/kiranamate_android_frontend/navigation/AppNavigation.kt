package com.example.kiranamate_android_frontend.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kiranamate_android_frontend.auth.ui.AuthScreen
import com.example.kiranamate_android_frontend.auth.ui.KiranamateSplashScreen
import com.example.kiranamate_android_frontend.auth.ui.SplashScreen
import com.example.kiranamate_android_frontend.auth.viewmodel.SplashState
import com.example.kiranamate_android_frontend.auth.viewmodel.SplashViewModel
import com.example.kiranamate_android_frontend.home.ui.HomeScreen

// ─────────────────────────────────────────────────────────────────────────────
// Routes
// ─────────────────────────────────────────────────────────────────────────────

object Routes {
    const val SPLASH = "splash"
    const val AUTH   = "auth"
    const val HOME   = "home"
    // Add / Edit are now ModalBottomSheets inside HomeScreen — no nav routes needed
}

// ─────────────────────────────────────────────────────────────────────────────
// Navigation graph
// ─────────────────────────────────────────────────────────────────────────────

/**
 * Root NavHost.
 *
 * Startup : SPLASH → [verify-token] → HOME or AUTH
 * Sign-in : AUTH   → [Google sign-in] → HOME
 * Logout  : HOME   → [Sign Out] → AUTH (full back-stack cleared)
 *
 * Item CRUD (Add / Edit / Delete) are handled via ModalBottomSheet
 * inside [HomeScreen] — no navigation destinations required.
 */
@Composable
fun AppNavigation(
    splashViewModel: SplashViewModel,
    navController: NavHostController = rememberNavController()
) {

    val state by splashViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        when (state) {
            is SplashState.NavigateToHome -> {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
            is SplashState.NavigateToAuth -> {
                navController.navigate(Routes.AUTH) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
            SplashState.Checking -> {
                // Do nothing, keep holding the OS splash screen
            }
        }
    }

    NavHost(
        navController    = navController,
        startDestination = Routes.SPLASH,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None }
    ) {

        // ── Splash ────────────────────────────────────────────────────────────
        composable(
            Routes.SPLASH,
//            exitTransition = { ExitTransition.None},
//            popExitTransition = { ExitTransition.None}
        ) {
            SplashScreen()
        }

        // ── Auth ──────────────────────────────────────────────────────────────
        composable(Routes.AUTH , enterTransition = { EnterTransition.None }) {
            AuthScreen(
                onNavigateToHome = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.AUTH) { inclusive = true }
                    }
                }
            )
        }

        // ── Home ──────────────────────────────────────────────────────────────
        composable(Routes.HOME , enterTransition = { EnterTransition.None }) {
            HomeScreen(
                onNavigateToAuth = {
                    navController.navigate(Routes.AUTH) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
