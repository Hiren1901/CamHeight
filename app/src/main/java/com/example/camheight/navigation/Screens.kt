package com.example.camheight.navigation

sealed class Screen(route:String){
    val route=route
    object OnBoarding: Screen("onBoarding")
    object MainScreen: Screen("mainScreen")
}
