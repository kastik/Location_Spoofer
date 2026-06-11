package com.kastik.locationspoofer.ui.components.fab

import kotlin.Boolean

data class LocationSpooferFabState(
    val isSpoofButtonVisible: Boolean = false,
    val isSpoofButtonActiveSpoofing: Boolean = false,
    val isSaveButtonVisible: Boolean = false,
    val isSaveButtonSaved: Boolean = false,
    val isSavedButtonVisible: Boolean = false,
    val isMyLocationButtonVisible: Boolean = false,
    val isActiveRouteButtonVisible: Boolean = false,
)