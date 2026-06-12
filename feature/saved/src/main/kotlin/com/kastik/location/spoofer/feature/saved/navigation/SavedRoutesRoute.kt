package com.kastik.location.spoofer.feature.saved.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import androidx.navigation.navOptions
import androidx.navigation.toRoute
import com.kastik.location.spoofer.feature.saved.SavedRoutesScreen
import kotlinx.serialization.Serializable

@Serializable
data object SavedRoutesRoute

fun NavController.navigateToSavedRoutes(
    navOptions: NavOptions = navOptions {
        popUpTo(SavedRoutesRoute) {
            inclusive = false
            saveState = true
        }
        restoreState = true
        launchSingleTop = true
    },
) = navigate(route = SavedRoutesRoute, navOptions)


fun NavGraphBuilder.savedRoutes(
    navigateToMapScreen: () -> Unit,
) {
    composable<SavedRoutesRoute>(
        deepLinks = listOf(),
        enterTransition = { scaleIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() }) { backStackEntry ->
        val route: SavedRoutesRoute = backStackEntry.toRoute()
        SavedRoutesScreen(
            navigateToMapScreen = navigateToMapScreen,
        )
    }
}