package com.example.sleeptrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.sleeptrack.ui.screens.AuthScreen
import com.example.sleeptrack.ui.screens.DetailScreen
import com.example.sleeptrack.ui.screens.FormScreen
import com.example.sleeptrack.ui.screens.HistoryScreen
import com.example.sleeptrack.ui.screens.HomeScreen
import com.example.sleeptrack.ui.screens.InsightsScreen
import com.example.sleeptrack.ui.screens.OnboardingScreen
import com.example.sleeptrack.ui.screens.ProfileScreen
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: SleepViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        // Tab 1: Home
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigateToForm = { navController.navigate(Screen.Form.createRoute()) },
                onNavigateToAuth = { navController.navigate(Screen.Auth.route) }
            )
        }

        // Tab 2: History
        composable(Screen.History.route) {
            HistoryScreen(
                viewModel = viewModel,
                onNavigateToDetail = { recordId ->
                    navController.navigate(Screen.Detail.createRoute(recordId))
                },
                onNavigateToForm = { navController.navigate(Screen.Form.createRoute()) }
            )
        }

        // Tab 3: Insights
        composable(Screen.Insights.route) {
            InsightsScreen(viewModel = viewModel)
        }

        // Tab 4: Profile
        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = viewModel,
                onNavigateToAuth = { navController.navigate(Screen.Auth.route) }
            )
        }

        // Hidden Screen: Onboarding
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onNavigateToAuth = { navController.navigate(Screen.Auth.route) },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Hidden Screen: Auth
        composable(Screen.Auth.route) {
            AuthScreen(
                viewModel = viewModel,
                onAuthSuccess = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Auth.route) { inclusive = true }
                        }
                    }
                },
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }

        // Hidden Screen: Form
        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument("recordId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val recordIdStr = backStackEntry.arguments?.getString("recordId")
            val recordId = recordIdStr?.toLongOrNull()

            FormScreen(
                recordId = recordId,
                viewModel = viewModel,
                onSaveComplete = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // Hidden Screen: Detail
        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("recordId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val recordId = backStackEntry.arguments?.getLong("recordId") ?: 0L

            DetailScreen(
                recordId = recordId,
                viewModel = viewModel,
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.Form.createRoute(id))
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
