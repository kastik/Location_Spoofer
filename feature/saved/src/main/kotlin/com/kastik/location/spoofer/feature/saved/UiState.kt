package com.kastik.location.spoofer.feature.saved

import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

sealed class UiState {
    data object Loading : UiState()
    data object Empty : UiState()
    data class Success(
        val savedPlaces: ImmutableList<Place> = persistentListOf(),
        val savedRoutes: ImmutableList<Route> = persistentListOf(),
        val dialogState: LocationSpooferDialogState = LocationSpooferDialogState.Hidden,
    ) : UiState()
}
