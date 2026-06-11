package com.kastik.locationspoofer.ui.components.dialog

import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route
sealed interface LocationSpooferDialogState {
    object Hidden : LocationSpooferDialogState
    data class Error(val error: String) : LocationSpooferDialogState
    data class DeleteRoute(val route: Route) : LocationSpooferDialogState
    data class SaveRoute(val location: List<Location>, val polyline: String) : LocationSpooferDialogState
    data class EditRoute(val route: Route) : LocationSpooferDialogState
    data class DeletePlace(val place: Place) : LocationSpooferDialogState
    data class SavePlace(val location: Location) : LocationSpooferDialogState

    data class EditPlace(val place: Place) : LocationSpooferDialogState
}