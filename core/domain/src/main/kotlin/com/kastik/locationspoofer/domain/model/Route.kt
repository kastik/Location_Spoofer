package com.kastik.locationspoofer.domain.model

data class RouteSuggestion(
    val polylines: List<String>
)

data class Route(
    val id: String = "",
    val originName: String = "",
    val destinationName: String = "",
    val encodedPolyline: String,
    val points: List<Location> = emptyList(),
)