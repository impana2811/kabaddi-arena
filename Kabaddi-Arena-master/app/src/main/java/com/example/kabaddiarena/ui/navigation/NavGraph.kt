package com.example.kabaddiarena.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.kabaddiarena.ui.logger.LiveLoggerScreen
import com.example.kabaddiarena.ui.logger.LiveLoggerViewModel
import com.example.kabaddiarena.ui.summary.PerformanceSummaryScreen
import com.example.kabaddiarena.ui.summary.PerformanceSummaryViewModel
import com.example.kabaddiarena.ui.home.HomeScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Logger : Screen("logger/{matchId}") {
        fun createRoute(matchId: Long) = "logger/$matchId"
    }
    object Summary : Screen("summary/{matchId}") {
        fun createRoute(matchId: Long) = "summary/$matchId"
    }
}

@Composable
fun KabaddiNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToLogger = { matchId ->
                    navController.navigate(Screen.Logger.createRoute(matchId))
                },
                onNavigateToSummary = { matchId ->
                    navController.navigate(Screen.Summary.createRoute(matchId))
                }
            )
        }
        composable(
            route = Screen.Logger.route,
            arguments = listOf(navArgument("matchId") { type = NavType.LongType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getLong("matchId") ?: 1L
            val viewModel: LiveLoggerViewModel = hiltViewModel()
            
            LaunchedEffect(matchId) {
                viewModel.setMatch(matchId)
            }

            LiveLoggerScreen(
                viewModel = viewModel,
                onFinishMatch = {
                    navController.navigate(Screen.Summary.createRoute(matchId))
                }
            )
        }

        composable(
            route = Screen.Summary.route,
            arguments = listOf(navArgument("matchId") { type = NavType.LongType })
        ) { backStackEntry ->
            val matchId = backStackEntry.arguments?.getLong("matchId") ?: 1L
            val viewModel: PerformanceSummaryViewModel = hiltViewModel()

            LaunchedEffect(matchId) {
                viewModel.loadSummary(matchId)
            }

            PerformanceSummaryScreen(viewModel = viewModel)
        }
    }
}
