package com.kastik.locationspoofer.ui.components.mappers

import com.google.android.gms.maps.CameraUpdate
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Viewport


fun Viewport.toCameraUpdate(): CameraUpdate {
    val bounds = LatLngBounds.Builder()
        .include(LatLng(low.latitude, low.longitude))
        .include(LatLng(high.latitude, high.longitude))
        .build()

    return CameraUpdateFactory.newLatLngBounds(bounds, 100)
}

fun Location.toCameraUpdate() = CameraUpdateFactory.newLatLngZoom(
    LatLng(latitude, longitude), 15f
)

fun List<Location>.toCameraUpdate(): CameraUpdate {
    if (this.isEmpty()) {
        throw IllegalArgumentException("List of locations cannot be empty")
    }

    if (this.size == 1) {
        val singlePoint = this.first()
        return CameraUpdateFactory.newLatLngZoom(
            LatLng(singlePoint.latitude, singlePoint.longitude),
            15f // Adjust default zoom level here
        )
    }

    val builder = LatLngBounds.Builder()
    for (location in this) {
        builder.include(LatLng(location.latitude, location.longitude))
    }

    return CameraUpdateFactory.newLatLngBounds(builder.build(), 80)
}