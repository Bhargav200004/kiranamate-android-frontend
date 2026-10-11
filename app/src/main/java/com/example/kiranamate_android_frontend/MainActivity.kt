package com.example.kiranamate_android_frontend

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.example.kiranamate_android_frontend.auth.viewmodel.SplashViewModel
import com.example.kiranamate_android_frontend.groupItemList.ui.GroupDetailsScreen
import com.example.kiranamate_android_frontend.navigation.AppNavigation
import com.example.kiranamate_android_frontend.ui.theme.Kiranamate_android_frontendTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Single SplashViewModel instance for the entire app startup flow.
    // This same reference is passed to AppNavigation → SplashScreen so that
    // setKeepOnScreenCondition and the composable observe the same object —
    // guaranteeing /verify-token is called exactly ONCE per launch.
    private val splashViewModel: SplashViewModel by viewModels()

    private var isComposeReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            Kiranamate_android_frontendTheme {
                AppNavigation(splashViewModel = splashViewModel)
//                SplashScreen()
//                HomeScreen(
//                    onNavigateToAuth = {}
//                )

//                GroupDetailsScreen(
//                    groupName = "groupName",
//                    onNavigateBack = {  }
//                )

            }
        }
    }
}