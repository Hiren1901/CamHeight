package com.example.camheight.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.camheight.screens.CameraWithGridScreen
import com.example.camheight.screens.onBoardingScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.OnBoarding.route
    ) {
        composable(Screen.OnBoarding.route) {
            onBoardingScreen(
                openCamera = { navController.navigate(Screen.MainScreen.route) },
                events = {}
            )
        }
        composable(Screen.MainScreen.route) {
            CameraWithGridScreen()
        }
    }
}
