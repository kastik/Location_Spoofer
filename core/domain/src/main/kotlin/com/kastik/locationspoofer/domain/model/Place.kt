package com.kastik.locationspoofer.domain.model

data class PlaceSearchResult(
    val id: String,
    val name: String,
    val type: String,
)

data class Place(
    val id: String = "",
    val name: String = "",
    val location: Location,
    val viewport: Viewport? = null
)