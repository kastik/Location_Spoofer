package com.kastik.locationspoofer.network.datasource

import com.google.maps.routing.v2.ComputeRoutesRequest
import com.google.maps.routing.v2.ComputeRoutesResponse
import com.google.maps.routing.v2.RoutesGrpc
import com.google.maps.routing.v2.RoutesGrpcKt
import com.google.maps.routing.v2.Waypoint
import com.kastik.locationspoofer.common.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton


interface RoutesRemoteDataSource {
    suspend fun computeRoute(waypoints: List<Waypoint>): ComputeRoutesResponse
}

@Singleton
internal class RoutesRemoteDataSourceImpl @Inject constructor(
    private val routesStub: RoutesGrpcKt.RoutesCoroutineStub,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : RoutesRemoteDataSource {
    override suspend fun computeRoute(waypoints: List<Waypoint>) = withContext(ioDispatcher) {
        val request = ComputeRoutesRequest
            .newBuilder()
            .setOrigin(waypoints.first())
            .setDestination(waypoints.last())
            .addAllIntermediates(waypoints.drop(1).dropLast(1))
            .build()

        routesStub.computeRoutes(request)
    }
}