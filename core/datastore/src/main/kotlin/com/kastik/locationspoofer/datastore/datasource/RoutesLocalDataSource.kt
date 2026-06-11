package com.kastik.locationspoofer.datastore.datasource

import androidx.datastore.core.DataStore
import com.kastik.locationspoofer.datastore.proto.LatLngProto
import com.kastik.locationspoofer.datastore.proto.SavedRouteProto
import com.kastik.locationspoofer.datastore.proto.SavedRoutesProto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

interface RoutesLocalDataSource {
    fun getSavedRoutes(): Flow<SavedRoutesProto>
    suspend fun saveRoute(route: SavedRouteProto)
    suspend fun deleteRoute(route: SavedRouteProto)
    suspend fun updateRoute(route: SavedRouteProto)
    suspend fun isRouteSaved(locations: List<LatLngProto>): Boolean
}

@Singleton
internal class RoutesLocalDataSourceImpl @Inject constructor(
    private val routesDataStore: DataStore<SavedRoutesProto>
) : RoutesLocalDataSource {
    override fun getSavedRoutes(): Flow<SavedRoutesProto> = routesDataStore.data

    override suspend fun saveRoute(route: SavedRouteProto) {
        routesDataStore.updateData { currentData ->
            currentData.toBuilder()
                .addRoutes(route)
                .build()
        }
    }

    override suspend fun deleteRoute(route: SavedRouteProto) {
        routesDataStore.updateData { currentData ->
            val updatedRoutes = currentData.routesList.filter {
                it.encodedPolyline != route.encodedPolyline
            }
            currentData.toBuilder()
                .clearRoutes()
                .addAllRoutes(updatedRoutes)
                .build()
        }
    }

    override suspend fun updateRoute(
        route: SavedRouteProto
    ) {
        routesDataStore.updateData { currentData ->
            val updatedRoutes = currentData.routesList.map { existing ->
                if (existing.encodedPolyline == route.encodedPolyline) {
                    route
                } else {
                    existing
                }
            }
            currentData.toBuilder()
                .clearRoutes()
                .addAllRoutes(updatedRoutes)
                .build()
        }
    }

    override suspend fun isRouteSaved(locations: List<LatLngProto>): Boolean {
        val currentData = routesDataStore.data.first()
        return currentData.routesList.any { it.intermediatesList == locations }

    }
}