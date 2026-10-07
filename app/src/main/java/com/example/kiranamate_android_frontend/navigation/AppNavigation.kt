package com.example.kiranamate_android_frontend.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kiranamate_android_frontend.auth.ui.AuthScreen
import com.example.kiranamate_android_frontend.auth.ui.KiranamateSplashScreen
import com.example.kiranamate_android_frontend.auth.ui.SplashScreen
import com.example.kiranamate_android_frontend.auth.viewmodel.SplashState
import com.example.kiranamate_android_frontend.auth.viewmodel.SplashViewModel
import com.example.kiranamate_android_frontend.home.ui.HomeScreen
import okhttp3.Route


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
    navController: NavHostController = rememberNavController()
) {

    val state by splashViewModel.state.collectAsStateWithLifecycle()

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
            val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
            val groupName = backStackEntry.arguments?.getString("groupName") ?: "Group List"

            GroupDetailsScreen(
                groupId = groupId,
                groupName = groupName,
                onNavigateBack = { navController.popBackStack() }
            )

        }




    }
}

@Composable
fun GroupDetailsScreen(groupId: String, groupName: String, onNavigateBack: () -> Boolean) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Group Id $groupId")
            Text("GroupName $groupName" )

            Button(onClick = {onNavigateBack()}) { }
        }

    }
}
