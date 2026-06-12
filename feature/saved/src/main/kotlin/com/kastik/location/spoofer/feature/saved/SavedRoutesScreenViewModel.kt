package com.kastik.location.spoofer.feature.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.domain.usecase.DeletePlaceUseCase
import com.kastik.locationspoofer.domain.usecase.DeleteRouteUseCase
import com.kastik.locationspoofer.domain.usecase.GetSavedPlacesUseCase
import com.kastik.locationspoofer.domain.usecase.GetSavedRoutesUseCase
import com.kastik.locationspoofer.domain.usecase.StartSpoofingUseCase
import com.kastik.locationspoofer.domain.usecase.UpdatePlaceUseCase
import com.kastik.locationspoofer.domain.usecase.UpdateRouteUseCase
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedRoutesScreenViewModel @Inject constructor(
    getSavedPlacesUseCase: GetSavedPlacesUseCase,
    getSavedRoutesUseCase: GetSavedRoutesUseCase,
    private val deleteRouteUseCase: DeleteRouteUseCase,
    private val deletePlaceUseCase: DeletePlaceUseCase,
    private val updateRouteUseCase: UpdateRouteUseCase,
    private val updatePlaceUseCase: UpdatePlaceUseCase,
    private val startSpoofingUseCase: StartSpoofingUseCase,
) : ViewModel() {

    private val _dialogState =
        MutableStateFlow<LocationSpooferDialogState>(LocationSpooferDialogState.Hidden)

    val uiState = combine(
        getSavedPlacesUseCase(),
        getSavedRoutesUseCase(),
        _dialogState,
    ) { places, routes, dialog ->
        if (places.isEmpty() && routes.isEmpty()) {
            UiState.Empty
        } else {
            UiState.Success(
                savedPlaces = places,
                savedRoutes = routes,
                dialogState = dialog
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState.Loading
    )

    fun onMockClick(route: Route) {
        startSpoofingUseCase(route.points)
    }

    fun onMockClick(place: Place) {
        startSpoofingUseCase(place.location)
    }

    fun onEditRouteClick(route: Route) {
        _dialogState.update {
            LocationSpooferDialogState.EditRoute(route = route)
        }
    }

    fun onEditPlaceClick(place: Place) {
        _dialogState.update {
            LocationSpooferDialogState.EditPlace(place = place)
        }
    }

    fun onDeleteRouteClick(route: Route) {
        _dialogState.update {
            LocationSpooferDialogState.DeleteRoute(route = route)
        }
    }

    fun onDeletePlaceClick(place: Place) {
        _dialogState.update {
            LocationSpooferDialogState.DeletePlace(place = place)
        }
    }

    fun onConfirmEditRouteClick(
        route: Route,
        newOriginName: String,
        newDestinationName: String
    ) {
        viewModelScope.launch {
            updateRouteUseCase(route.copy(originName = newOriginName, destinationName = newDestinationName))
            _dialogState.update { LocationSpooferDialogState.Hidden }
        }
    }

    fun onConfirmEditPlaceClick(
        place: Place,
        newName: String
    ) {
        viewModelScope.launch {
            updatePlaceUseCase(place.copy(name = newName))
            _dialogState.update { LocationSpooferDialogState.Hidden }
        }
    }


    fun onConfirmDeletePlaceClick(
        place: Place,
    ) {
        viewModelScope.launch {
            deletePlaceUseCase(place)
            _dialogState.update { LocationSpooferDialogState.Hidden }
        }
    }

    fun onConfirmDeleteRouteClick(
        route: Route,
    ) {
        viewModelScope.launch {
            deleteRouteUseCase(route)
            _dialogState.update { LocationSpooferDialogState.Hidden }
        }
    }

    fun onDismissDialogs() {
        _dialogState.update { LocationSpooferDialogState.Hidden }
    }
}
