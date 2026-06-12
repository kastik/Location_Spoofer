package com.kastik.locationspoofer.feature.map

import com.google.android.gms.maps.CameraUpdate
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Viewport
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState
import com.kastik.locationspoofer.ui.components.fab.LocationSpooferFabState
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMapState
import com.kastik.locationspoofer.ui.components.searchbar.LocationSpooferSavedDestinationsRowState
import com.kastik.locationspoofer.ui.components.searchbar.LocationSpooferSearchBarState

data class UiState(
    val userLocation: Location? = null,
    val locationSpooferDialogState: LocationSpooferDialogState = LocationSpooferDialogState.Hidden,
    val locationSpooferFabState: LocationSpooferFabState = LocationSpooferFabState(),
    val locationSpooferMapState: LocationSpooferMapState = LocationSpooferMapState.Empty,
    val locationSpooferSearchBarState: LocationSpooferSearchBarState = LocationSpooferSearchBarState(),
    val locationSpooferSavedDestinationsRowState: LocationSpooferSavedDestinationsRowState = LocationSpooferSavedDestinationsRowState(),
    val locationSpooferCameraState: LocationSpooferCameraState = LocationSpooferCameraState(),
)

data class LocationSpooferCameraState(
    val cameraUpdate: CameraUpdate? = null
)