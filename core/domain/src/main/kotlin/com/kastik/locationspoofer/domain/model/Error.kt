package com.kastik.locationspoofer.domain.model

interface AppError


sealed class SpoofError : AppError {
    data object SecurityError: SpoofError()
}

sealed class PlaceSearchError: AppError {
    data object NoNetworkError: PlaceSearchError()
    data object GoogleCloudError: PlaceSearchError()
}

sealed class RouteSearchError: AppError {
    data object NoNetworkError: RouteSearchError()
    data object GoogleCloudError: RouteSearchError()
    data object NoRouteAvailableError: RouteSearchError()
}