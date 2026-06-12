package com.kastik.locationspoofer.data.repository

import com.kastik.locationspoofer.data.mappers.toLatLngProto
import com.kastik.locationspoofer.data.mappers.toRouteDomain
import com.kastik.locationspoofer.data.mappers.toRouteProto
import com.kastik.locationspoofer.data.mappers.toRouteSuggestion
import com.kastik.locationspoofer.data.mappers.toWayPoints
import com.kastik.locationspoofer.datastore.datasource.RoutesLocalDataSource
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.domain.model.RouteSearchError
import com.kastik.locationspoofer.domain.model.RouteSuggestion
import com.kastik.locationspoofer.domain.repository.RoutesRepository
import com.kastik.locationspoofer.network.datasource.RoutesRemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoutesRepositoryImpl @Inject constructor(
    private val routesLocalDataSource: RoutesLocalDataSource,
    private val routesRemoteDataSource: RoutesRemoteDataSource
) : RoutesRepository {

    override fun getSavedRoutes(): Flow<List<Route>> =
        routesLocalDataSource.getSavedRoutes().map { protoRoutes ->
            protoRoutes.routesList.map { saved ->
                saved.toRouteDomain()
            }
        }

    override suspend fun saveRoute(route: Route) {
        routesLocalDataSource.saveRoute(route.toRouteProto())
    }

    override suspend fun computeRoute(waypoints: List<Location>) = try {
        Result.Success(
            routesRemoteDataSource.computeRoute(waypoints.map { it.toWayPoints() }).toRouteSuggestion()
        ).takeIf { it.data.polylines.isNotEmpty() }?: throw Exception("TODO")
    } catch (e: Exception) {
        //TODO Do a proper mapping of errors
        Result.Error(RouteSearchError.GoogleCloudError)
    }

    override suspend fun deleteRoute(route: Route) {
        routesLocalDataSource.deleteRoute(route.toRouteProto())
    }

    override suspend fun checkIfRouteIsSaved(locations: List<Location>): Boolean {
        return routesLocalDataSource.isRouteSaved(locations.map { it.toLatLngProto() })
    }

    override suspend fun updateRoute(route: Route) {
        routesLocalDataSource.updateRoute(route.toRouteProto())
    }
}