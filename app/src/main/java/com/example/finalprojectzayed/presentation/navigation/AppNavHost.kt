package com.example.finalprojectzayed.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finalprojectzayed.presentation.screens.auth.SignInScreen
import com.example.finalprojectzayed.presentation.screens.auth.SignUpScreen
import com.example.finalprojectzayed.presentation.screens.home.HomeScreen
import com.example.finalprojectzayed.presentation.screens.history.HistoryScreen
import com.example.finalprojectzayed.presentation.screens.timer.TimerScreen

@Composable
fun AppNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.SignIn.route) {
        composable(Screen.SignIn.route) {
            SignInScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Screen.Home.route) {
            HomeScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Screen.Timer.route) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "MORNING"
            val duration = backStackEntry.arguments?.getString("duration")?.toIntOrNull() ?: 22
            TimerScreen(type = type, duration = duration, onDone = { navController.navigate(Screen.Home.route) })
        }
        composable(Screen.History.route) {
            HistoryScreen()
        }
    }
}

