package com.example.sleeptrack.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String? = null,
    val icon: ImageVector? = null
) {
    // 4 Main Tab Routes (Bottom Bar visible)
    object Home : Screen(
        route = "home",
        title = "Beranda",
        icon = Icons.Default.Home
    )

    object History : Screen(
        route = "history",
        title = "Riwayat",
        icon = Icons.Default.DateRange
    )

    object Insights : Screen(
        route = "insights",
        title = "Wawasan",
        icon = Icons.Default.Info
    )

    object Profile : Screen(
        route = "profile",
        title = "Profil",
        icon = Icons.Default.Person
    )

    // Hidden Bottom Bar Routes
    object Onboarding : Screen(route = "onboarding")

    object Auth : Screen(route = "auth")

    object GoodNight : Screen(route = "good_night")
    object GoodMorning : Screen(route = "good_morning")
    object CatchUp : Screen(route = "catch_up")
    object PamitTidur : Screen(route = "pamit_tidur")
    object About : Screen(route = "about")

    object Form : Screen(route = "form?recordId={recordId}") {
        fun createRoute(recordId: Long? = null): String {
            return if (recordId != null) "form?recordId=$recordId" else "form"
        }
    }

    object Detail : Screen(route = "detail/{recordId}") {
        fun createRoute(recordId: Long): String {
            return "detail/$recordId"
        }
    }

    companion object {
        val bottomBarScreens = listOf(Home, History, Insights, Profile)
    }
}
