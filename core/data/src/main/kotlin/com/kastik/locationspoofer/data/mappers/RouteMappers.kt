package com.kastik.locationspoofer.data.mappers

import com.kastik.locationspoofer.datastore.proto.SavedRouteProto
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.domain.model.RouteSuggestion
import com.google.maps.routing.v2.ComputeRoutesResponse as RouteResponse

// RemoteDataSource -> Domain -> UI
fun RouteResponse.toRouteSuggestion() =
    RouteSuggestion(
        polylines = routesList.map { it.polyline.encodedPolyline }
    )

// LocalDataSource -> Domain -> UI
fun SavedRouteProto.toRouteDomain(): Route = Route(
    id = encodedPolyline,
    originName = originName,
    destinationName = destinationName,
    encodedPolyline = encodedPolyline,
    points = intermediatesList.map { it.toLocation() },
)

// Domain -> LocalDataSource
fun Route.toRouteProto(): SavedRouteProto = SavedRouteProto.newBuilder()
    .setOriginName(originName)
    .setDestinationName(destinationName)
    .addAllIntermediates(points.map { it.toLatLngProto() })
    .setEncodedPolyline(encodedPolyline)
    .build()
