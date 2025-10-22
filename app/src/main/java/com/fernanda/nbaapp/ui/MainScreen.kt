package com.fernanda.nbaapp.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

sealed class BottomBarScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : BottomBarScreen("home_tab", "Home", Icons.Default.Home)
    object Players : BottomBarScreen("players_tab", "Players", Icons.Default.Person)
}

@Composable
fun MainScreen(mainNavController: NavHostController) {
    val bottomBarNavController = rememberNavController()

    AppBackground {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            bottomBar = { BottomBar(navController = bottomBarNavController) }
        ) { innerPadding ->
            NavHost(
                navController = bottomBarNavController,
                startDestination = BottomBarScreen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(BottomBarScreen.Home.route) {
                    HomeScreen(
                        onTeamClick = { teamId ->
                            mainNavController.navigate("team_details/$teamId")
                        }
                    )
                }
                composable(BottomBarScreen.Players.route) {
                    PlayersScreen(
                        onPlayerClick = { teamId ->
                            mainNavController.navigate("team_details/$teamId")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val screens = listOf(
        BottomBarScreen.Home,
        BottomBarScreen.Players
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        screens.forEach { screen ->
            NavigationBarItem(
                label = { Text(screen.title) },
                icon = { Icon(screen.icon, contentDescription = screen.title) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}