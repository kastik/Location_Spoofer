package com.kastik.locationspoofer.ui.components.map

import com.kastik.locationspoofer.domain.model.Location

sealed class LocationSpooferMapState {
    data object Empty: LocationSpooferMapState()
    data class SingleLocation(val point: Location): LocationSpooferMapState()
    data class MultiLocation(val points: List<Location>, val polylineState: PolylineState): LocationSpooferMapState()

}

sealed class PolylineState {
    data object Computing: PolylineState()
    data class Computed(val encodedPolyline: String): PolylineState()
    data object ComputationError: PolylineState()
}