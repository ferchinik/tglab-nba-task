package com.fernanda.nbaapp.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fernanda.nbaapp.viewmodel.TeamDetailsViewModel

object AppRoutes {
    const val MAIN = "main"
    const val TEAM_DETAILS = "team_details/{teamId}"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = AppRoutes.MAIN) {
        composable(AppRoutes.MAIN) {
            MainScreen(mainNavController = navController)
        }

        composable(
            route = AppRoutes.TEAM_DETAILS,
            arguments = listOf(navArgument("teamId") { type = NavType.IntType })
        ) {
            val viewModel: TeamDetailsViewModel = viewModel()

            TeamDetailsScreen(
                viewModel = viewModel,
                onDismiss = {
                    navController.popBackStack()
                }
            )
        }
    }
}