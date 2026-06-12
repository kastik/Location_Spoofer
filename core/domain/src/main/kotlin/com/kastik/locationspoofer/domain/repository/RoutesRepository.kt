package com.kastik.locationspoofer.domain.repository

import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.domain.model.RouteSearchError
import com.kastik.locationspoofer.domain.model.RouteSuggestion
import kotlinx.coroutines.flow.Flow

interface RoutesRepository {
    fun getSavedRoutes(): Flow<List<Route>>
    suspend fun saveRoute(route: Route)
    suspend fun deleteRoute(route: Route)
    suspend fun checkIfRouteIsSaved(locations: List<Location>): Boolean
    suspend fun updateRoute(route: Route)
    suspend fun computeRoute(waypoints: List<Location>): Result<RouteSuggestion, RouteSearchError>
}
