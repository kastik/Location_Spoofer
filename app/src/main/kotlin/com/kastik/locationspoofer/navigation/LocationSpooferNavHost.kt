package com.kastik.locationspoofer.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.kastik.location.spoofer.feature.saved.navigation.navigateToSavedRoutes
import com.kastik.location.spoofer.feature.saved.navigation.savedRoutes
import com.kastik.locationspoofer.feature.map.navigation.MapRoute
import com.kastik.locationspoofer.feature.map.navigation.mapScreen
import com.kastik.locationspoofer.feature.map.navigation.navigateToMap
import com.kastik.locationspoofer.feature.settings.navigation.navigateToSettings
import com.kastik.locationspoofer.feature.settings.navigation.settings


@Composable
fun LocationSpooferNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = MapRoute,
    ) {

        mapScreen(
            navigateToSettings = navController::navigateToSettings,
            navigateToSavedRoutes = navController::navigateToSavedRoutes
        )

        savedRoutes(
            navigateToMapScreen = navController::popBackStack
        )

        settings()

    }
}