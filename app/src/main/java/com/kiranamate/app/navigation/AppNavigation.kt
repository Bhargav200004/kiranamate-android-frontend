package com.kiranamate.app.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kiranamate.app.auth.ui.AuthScreen
import com.kiranamate.app.auth.ui.SplashScreen
import com.kiranamate.app.auth.viewmodel.SplashState
import com.kiranamate.app.auth.viewmodel.SplashViewModel
import com.kiranamate.app.groupItemList.ui.GroupDetailsScreen
import com.kiranamate.app.home.ui.HomeScreen
import com.kiranamate.app.network.ServerStatusViewModel
import com.kiranamate.app.network.ui.ServerOfflineOverlay


object Routes {
    const val SPLASH = "splash"
    const val AUTH   = "auth"
    const val HOME   = "home/{userName}"
    const val GROUP_DETAILS = "group_details/{groupId}/{groupName}"


    fun createHomeRoute(userName: String) = "home/$userName"
    fun createGroupDetailsRoute(groupId : String , groupName: String) = "group_details/$groupId/$groupName"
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
    navController: NavHostController = rememberNavController(),
    serverStatusViewModel: ServerStatusViewModel = hiltViewModel()
) {

    val state by splashViewModel.state.collectAsStateWithLifecycle()
    val isNetworkOffline by serverStatusViewModel.isNetworkOffline.collectAsStateWithLifecycle()
    val isServerOffline by serverStatusViewModel.isServerOffline.collectAsStateWithLifecycle()
    val isCheckingServer by serverStatusViewModel.isChecking.collectAsStateWithLifecycle()

    LaunchedEffect(state) {
        when (state) {
            is SplashState.NavigateToHome -> {
                val userName = (state as SplashState.NavigateToHome).userName
                navController.navigate(Routes.createHomeRoute(userName = userName)) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
            is SplashState.NavigateToAuth -> {
                navController.navigate(Routes.AUTH) {
                    popUpTo(Routes.SPLASH) { inclusive = true }
                }
            }
            SplashState.Checking -> {

            }
        }
    }


    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController    = navController,
            startDestination = Routes.SPLASH,
            enterTransition = { EnterTransition.None },
            exitTransition = { ExitTransition.None }
        ) {

            composable(
                Routes.SPLASH,
            ) {
                SplashScreen()
            }

            composable(Routes.AUTH , enterTransition = { EnterTransition.None }) {
                AuthScreen(
                    onNavigateToHome = {userName ->
                        navController.navigate(Routes.createHomeRoute(userName = userName)) {
                            popUpTo(Routes.AUTH) { inclusive = true }
                        }
                    }
                )
            }

            composable(
                Routes.HOME,
               arguments = listOf(
                    navArgument("userName") { type = NavType.StringType },
                ),
                enterTransition = { EnterTransition.None }
            )
            { backStackEntry ->
                val userName = backStackEntry.arguments?.getString("userName") ?: "Guest"
                HomeScreen(
                    userName = userName,
                    isServerOffline = isNetworkOffline || isServerOffline,
                    onNavigateToAuth = {
                        navController.navigate(Routes.AUTH) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onNavigateToGroupDetails = { groupId, groupName ->
                        navController.navigate(Routes.createGroupDetailsRoute(groupId = groupId , groupName = groupName)
                        )
                    }
                )
            }

            composable(
                route = Routes.GROUP_DETAILS,
                arguments = listOf(
                    navArgument("groupId") { type = NavType.StringType },
                    navArgument("groupName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val groupName = backStackEntry.arguments?.getString("groupName") ?: "Group List"

                GroupDetailsScreen(
                    groupName = groupName,
                    onNavigateBack = { navController.popBackStack() }
                )

            }


        }

        ServerOfflineOverlay(
            isNetworkOffline = isNetworkOffline,
            isServerOffline = isServerOffline,
            isChecking = isCheckingServer,
            onRetry = serverStatusViewModel::retryConnection
        )
    }
}


