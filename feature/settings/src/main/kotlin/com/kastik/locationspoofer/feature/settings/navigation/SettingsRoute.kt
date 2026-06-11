package com.kastik.locationspoofer.feature.settings.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navOptions
import androidx.navigation.toRoute
import com.kastik.locationspoofer.feature.settings.SettingsScreen
import kotlinx.serialization.Serializable

@Serializable
data object SettingsRoute

fun NavController.navigateToSettings(
    navOptions: NavOptions = navOptions {
        popUpTo(SettingsRoute) {
            inclusive = false
            saveState = true
        }
        restoreState = true
        launchSingleTop = true
    },
) = navigate(route = SettingsRoute, navOptions)


fun NavGraphBuilder.settings(
) {
    composable<SettingsRoute>(
        deepLinks = listOf(),
        enterTransition = { scaleIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() }) { backStackEntry ->
        val route: SettingsRoute = backStackEntry.toRoute()
        SettingsScreen()
    }
}