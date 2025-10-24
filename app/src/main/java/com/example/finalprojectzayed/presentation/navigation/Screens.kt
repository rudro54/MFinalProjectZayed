package com.example.finalprojectzayed.presentation.navigation

sealed class Screen(val route: String) {
    object SignIn : Screen("sign_in")
    object SignUp : Screen("sign_up")
    object Home : Screen("home")
    object Timer : Screen("timer/{type}/{duration}") {
        fun createRoute(type: String, duration: Int) = "timer/$type/$duration"
    }
    object History : Screen("history")
}

