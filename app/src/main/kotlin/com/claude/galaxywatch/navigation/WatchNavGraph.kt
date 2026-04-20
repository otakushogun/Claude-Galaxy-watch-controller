package com.claude.galaxywatch.navigation

import androidx.compose.runtime.Composable
import androidx.wear.compose.navigation.SwipeDismissableNavHost
import androidx.wear.compose.navigation.composable
import androidx.wear.compose.navigation.rememberSwipeDismissableNavController
import com.claude.galaxywatch.ui.screens.HomeScreen
import com.claude.galaxywatch.ui.screens.SettingsScreen
import com.claude.galaxywatch.ui.screens.TasksScreen

object Routes {
    const val HOME = "home"
    const val TASKS = "tasks"
    const val SETTINGS = "settings"
}

// Pebble analogy: window_stack_push/pop ↔ navController.navigate/popBackStack
// SwipeDismissableNavHost provides the Wear OS swipe-to-dismiss gesture automatically.
@Composable
fun WatchNavGraph() {
    val navController = rememberSwipeDismissableNavController()

    SwipeDismissableNavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                onNavigateToTasks = { navController.navigate(Routes.TASKS) },
                onNavigateToSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.TASKS) {
            TasksScreen(onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
