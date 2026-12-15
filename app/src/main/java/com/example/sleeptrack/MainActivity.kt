package com.example.sleeptrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.navigation.AppBottomBar
import com.example.sleeptrack.ui.navigation.AppNavHost
import com.example.sleeptrack.ui.navigation.Screen
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SleepTrackTheme {
                MainAppScreen()
            }
        }
    }
}

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    val viewModel: SleepViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    val isBottomBarVisible = when {
        currentRoute == Screen.Onboarding.route -> false
        currentRoute == Screen.Auth.route -> false
        currentRoute?.startsWith("form") == true -> false
        currentRoute?.startsWith("detail") == true -> false
        else -> Screen.bottomBarScreens.any { it.route == currentRoute }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MimpyTheme.colors.background,
        bottomBar = {
            if (isBottomBarVisible) {
                AppBottomBar(
                    currentDestination = currentDestination,
                    onNavigateToRoute = { screen ->
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        SoftGradientBackground(
            modifier = Modifier.padding(innerPadding)
        ) {
            AppNavHost(
                navController = navController,
                viewModel = viewModel
            )
        }
    }
}
