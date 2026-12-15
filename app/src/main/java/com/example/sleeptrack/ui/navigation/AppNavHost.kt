package com.example.sleeptrack.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.screens.AuthScreen
import com.example.sleeptrack.ui.screens.CatchUpScreen
import com.example.sleeptrack.ui.screens.DetailScreen
import com.example.sleeptrack.ui.screens.FormScreen
import com.example.sleeptrack.ui.screens.GoodMorningScreen
import com.example.sleeptrack.ui.screens.GoodNightScreen
import com.example.sleeptrack.ui.screens.HistoryScreen
import com.example.sleeptrack.ui.screens.HomeScreen
import com.example.sleeptrack.ui.screens.InsightsScreen
import com.example.sleeptrack.ui.screens.AboutScreen
import com.example.sleeptrack.ui.screens.OnboardingScreen
import com.example.sleeptrack.ui.screens.PamitTidurScreen
import com.example.sleeptrack.ui.screens.ProfileScreen
import com.example.sleeptrack.ui.screens.PamitTidurScreen
import com.example.sleeptrack.ui.screens.ProfileScreen
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: SleepViewModel,
    modifier: Modifier = Modifier
) {
    val rawProfiles by viewModel.allProfiles.collectAsState()

    var initialCheckDone by remember { mutableStateOf(false) }

    LaunchedEffect(rawProfiles) {
        val list = rawProfiles
        if (!initialCheckDone && list != null) {
            initialCheckDone = true
            if (list.isEmpty()) {
                navController.navigate(Screen.Onboarding.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            } else {
                navController.navigate(Screen.Auth.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            }
        }
    }

    if (!initialCheckDone && rawProfiles == null) {
        SoftGradientBackground(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                MimpyImage(pose = MimpyPose.HAPPY, size = 100.dp)
                Text(
                    text = "Memuat Mimpy...",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }
        }
        return
    }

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
                onNavigateToAuth = { navController.navigate(Screen.Auth.route) },
                onNavigateToGoodNight = { navController.navigate(Screen.GoodNight.route) },
                onNavigateToGoodMorning = { navController.navigate(Screen.GoodMorning.route) },
                onNavigateToCatchUp = { navController.navigate(Screen.CatchUp.route) },
                onNavigateToPamit = { navController.navigate(Screen.PamitTidur.route) }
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
                onNavigateToAbout = { navController.navigate(Screen.About.route) },
                onNavigateToAuth = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        // About Screen
        composable(Screen.About.route) {
            AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // Hidden Screen: Onboarding
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                viewModel = viewModel,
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
                navController = navController,
                onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.route) },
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

        // Ritual Selamat Malam
        composable(Screen.GoodNight.route) {
            GoodNightScreen(
                viewModel = viewModel,
                onNavigateToPamit = { navController.navigate(Screen.PamitTidur.route) },
                onNavigateToGoodMorning = { navController.navigate(Screen.GoodMorning.route) },
                onBack = { navController.popBackStack() }
            )
        }

        // Ritual Selamat Pagi
        composable(Screen.GoodMorning.route) {
            GoodMorningScreen(
                viewModel = viewModel,
                onCompleteSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Isi Susulan
        composable(Screen.CatchUp.route) {
            CatchUpScreen(
                viewModel = viewModel,
                onSaveSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        // Pamit Tidur
        composable(Screen.PamitTidur.route) {
            PamitTidurScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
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
