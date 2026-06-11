package com.kastik.locationspoofer.feature.map.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navOptions
import androidx.navigation.toRoute
import com.kastik.locationspoofer.feature.map.MapScreen
import kotlinx.serialization.Serializable


@Serializable
data object MapRoute

fun NavController.navigateToMap(
    navOptions: NavOptions = navOptions {
        popUpTo(MapRoute) {
            inclusive = false
            saveState = true
        }
        restoreState = true
        launchSingleTop = true
    },
) = navigate(route = MapRoute, navOptions)


fun NavGraphBuilder.mapScreen(
    navigateToSettings: () -> Unit,
    navigateToSavedRoutes: () -> Unit,
) {
    composable<MapRoute>(
        deepLinks = listOf(),
        enterTransition = { scaleIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() }) { backStackEntry ->
        val route: MapRoute = backStackEntry.toRoute()
        MapScreen(
            navigateToSettings = navigateToSettings,
            navigateToSavedRoutes = navigateToSavedRoutes
        )
    }
}