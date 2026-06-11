package com.kastik.locationspoofer.data.mappers


import com.google.maps.routing.v2.Waypoint
import com.google.type.LatLng
import com.kastik.locationspoofer.domain.model.Location
import android.location.Location as AndroidLocation
import com.google.maps.routing.v2.Location as LocationRequest

//Used in LocationRepository
// SpoofDataSource && LocationDataSource -> Domain
fun AndroidLocation.toLocation() = Location(
    latitude = latitude,
    longitude = longitude
)

//Used in LocationRepository
// Domain -> SpoofDataSource
fun Location.toAndroidLocation() = AndroidLocation("generated").apply {
    latitude = this@toAndroidLocation.latitude
    longitude = this@toAndroidLocation.longitude
}

fun Location.toWayPoints() =
    Waypoint.newBuilder()
        .setLocation(
            LocationRequest.newBuilder()
                .setLatLng(
                    LatLng.newBuilder()
                        .setLatitude(latitude)
                        .setLongitude(longitude)
                        .build()
                ).build()
        ).build()