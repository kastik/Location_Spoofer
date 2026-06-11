package com.kastik.locationspoofer.feature.map

import android.util.Log
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PointOfInterest
import com.google.maps.android.PolyUtil
import com.kastik.locationspoofer.common.extensions.combine
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.PlaceSearchResult
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.domain.usecase.ComputeRoutePolylinesUseCase
import com.kastik.locationspoofer.domain.usecase.DeletePlaceUseCase
import com.kastik.locationspoofer.domain.usecase.DeleteRouteUseCase
import com.kastik.locationspoofer.domain.usecase.GetIsSpoofingUseCase
import com.kastik.locationspoofer.domain.usecase.GetPlaceByResultIdUseCase
import com.kastik.locationspoofer.domain.usecase.GetSavedPlacesUseCase
import com.kastik.locationspoofer.domain.usecase.GetSavedRoutesUseCase
import com.kastik.locationspoofer.domain.usecase.GetUserLocationUseCase
import com.kastik.locationspoofer.domain.usecase.GetUserPreferencesUseCase
import com.kastik.locationspoofer.domain.usecase.IsDestinationSavedUseCase
import com.kastik.locationspoofer.domain.usecase.IsSavedDestinationFeatureEnabledUseCase
import com.kastik.locationspoofer.domain.usecase.SavePlaceUseCase
import com.kastik.locationspoofer.domain.usecase.SaveRouteUseCase
import com.kastik.locationspoofer.domain.usecase.SearchPlacesUseCase
import com.kastik.locationspoofer.domain.usecase.StartSpoofingUseCase
import com.kastik.locationspoofer.domain.usecase.StopSpoofingUseCase
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState.DeletePlace
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState.DeleteRoute
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState.Error
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState.Hidden
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState.SavePlace
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogState.SaveRoute
import com.kastik.locationspoofer.ui.components.fab.LocationSpooferFabState
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMapState
import com.kastik.locationspoofer.ui.components.map.PolylineState
import com.kastik.locationspoofer.ui.components.mappers.toCameraUpdate
import com.kastik.locationspoofer.ui.components.searchbar.LocationSpooferSavedDestinationsRowState
import com.kastik.locationspoofer.ui.components.searchbar.LocationSpooferSearchBarState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class MapScreenViewModel @Inject constructor(
    getSavedPlacesUseCase: GetSavedPlacesUseCase,
    getSavedRoutesUseCase: GetSavedRoutesUseCase,
    private val searchPlacesUseCase: SearchPlacesUseCase,
    private val computeRoutePolylinesUseCase: ComputeRoutePolylinesUseCase,
    getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val saveRouteUseCase: SaveRouteUseCase,
    private val savePlaceUseCase: SavePlaceUseCase,
    private val getPlaceByResultIdUseCase: GetPlaceByResultIdUseCase,
    private val deleteRouteUseCase: DeleteRouteUseCase,
    private val deletePlaceUseCase: DeletePlaceUseCase,
    getIsSpoofingUseCase: GetIsSpoofingUseCase,
    private val stopSpoofingUseCase: StopSpoofingUseCase,
    private val startSpoofingUseCase: StartSpoofingUseCase,
    getUserLocationUseCase: GetUserLocationUseCase,
    private val isSavedDestinationAvailableUseCase: IsSavedDestinationFeatureEnabledUseCase,
    private val isDestinationSavedUseCase: IsDestinationSavedUseCase,
) : ViewModel() {

    private val _dialogState = MutableStateFlow<LocationSpooferDialogState>(Hidden)
    private val _cameraState = MutableStateFlow(LocationSpooferCameraState(null))
    private val _activeMarkers = MutableStateFlow<List<Location>>(emptyList())
    private val _activeQuery = TextFieldState()

    private val _mapState: Flow<LocationSpooferMapState> =
        _activeMarkers.transformLatest { markers ->
            when (markers.size) {
                0 -> emit(LocationSpooferMapState.Empty)
                1 -> emit(LocationSpooferMapState.SingleLocation(markers.first()))
                else -> {
                    emit(LocationSpooferMapState.MultiLocation(markers, PolylineState.Computing))
                    when (val polyline = computeRoutePolylinesUseCase(markers)) {
                        is Result.Success -> {
                            val computedState = PolylineState.Computed(polyline.data.polylines.first())
                            emit(LocationSpooferMapState.MultiLocation(markers, computedState))
                        }
                        is Result.Error -> {
                            emit(LocationSpooferMapState.MultiLocation(markers, PolylineState.ComputationError))
                            _dialogState.update { Error("No route found") }
                        }
                    }
                }
            }
        }

    private val searchQueryFlow = snapshotFlow { _activeQuery.text }

    private val _searchBarState = searchQueryFlow.map { query ->
        val searchResults = (searchPlacesUseCase(query.toString()) as? Result.Success)?.data
        LocationSpooferSearchBarState(
            isError = searchResults == null,
            searchBarTextFieldState = _activeQuery,
            searchResults = searchResults ?: emptyList()
        )
    }

    private val _fabState = combine(
        getIsSpoofingUseCase(),
        getUserLocationUseCase(),
        _activeMarkers,
        isSavedDestinationAvailableUseCase(),
    ) { isSpoofing, userLocation, activeMarkers, isSavedDestinationsAvailable ->
        val isActiveSaved = isDestinationSavedUseCase(activeMarkers)
        LocationSpooferFabState(
            isSpoofButtonVisible = activeMarkers.isNotEmpty() || isSpoofing,
            isSpoofButtonActiveSpoofing = isSpoofing,
            isSaveButtonVisible = activeMarkers.isNotEmpty(),
            isSaveButtonSaved = isActiveSaved,
            isSavedButtonVisible = isSavedDestinationsAvailable,
            isMyLocationButtonVisible = userLocation != null,
            isActiveRouteButtonVisible = activeMarkers.isNotEmpty()
        )
    }

    private val _savedDestinationsState = combine(
        getSavedPlacesUseCase(),
        getSavedRoutesUseCase(),
        getUserPreferencesUseCase(),
    ) { savedPlaces, savedRoutes, userPreferences ->
        if (userPreferences.enableStatusBarSavedRoutes) {
            LocationSpooferSavedDestinationsRowState(places = savedPlaces, routes = savedRoutes)
        } else {
            LocationSpooferSavedDestinationsRowState()
        }
    }

    val uiState = combine(
        _searchBarState,
        _fabState,
        _savedDestinationsState,
        _mapState,
        _dialogState,
        _cameraState,
        getUserLocationUseCase(),
    ) { searchBar, fab, savedDestinations, map, dialog, camera, userLocation ->
        UiState(
            userLocation = userLocation,
            locationSpooferCameraState = camera,
            locationSpooferDialogState = dialog,
            locationSpooferMapState = map,
            locationSpooferFabState = fab,
            locationSpooferSearchBarState = searchBar,
            locationSpooferSavedDestinationsRowState = savedDestinations,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UiState()
    )

    fun onStartSpoofClick() {
        //TODO Check SpoofState for error and show dialog (Mock Provider except)
        val uiState = uiState.value

        when (val state = uiState.locationSpooferMapState) {
            LocationSpooferMapState.Empty -> Unit

            is LocationSpooferMapState.SingleLocation -> {
                val spoofResult = startSpoofingUseCase(state.point)
                if (spoofResult is Result.Error) {
                    _dialogState.update {
                        Error("Please select this app as a mock provider in developer options")
                    }
                }
            }

            is LocationSpooferMapState.MultiLocation -> {
                when (state.polylineState) {
                    is PolylineState.Computed -> {
                        val spoofResult = startSpoofingUseCase(state.points)
                        if (spoofResult is Result.Error) {
                            _dialogState.update {
                                Error("Please select this app as a mock provider in developer options")
                            }
                        }
                    }

                    PolylineState.Computing -> {
                        _dialogState.update {
                            Error("Please wait for the route to resolve")
                        }
                    }

                    PolylineState.ComputationError -> Error("Please select this app as a mock provider in developer options")

                }
            }
        }
    }

    fun onStopSpoofingClick() {
        stopSpoofingUseCase()
    }


    fun onSaveClick() {
        val state = uiState.value
        _dialogState.update {
            when (val state = state.locationSpooferMapState) {

                LocationSpooferMapState.Empty -> throw IllegalStateException()

                is LocationSpooferMapState.SingleLocation -> {
                    SavePlace(state.point)
                }

                is LocationSpooferMapState.MultiLocation -> {

                    when (state.polylineState) {

                        PolylineState.Computing -> {
                            Error("Please wait until the route has finished computing")
                        }

                        is PolylineState.Computed -> {
                            val polylineState = state.polylineState as PolylineState.Computed

                            SaveRoute(
                                PolyUtil.decode(polylineState.encodedPolyline)
                                    .map { it.toLocation() },
                                polyline = polylineState.encodedPolyline
                            )
                        }

                        PolylineState.ComputationError -> {
                            Error("Please wait until the route has finished computing")
                        }
                    }
                }

            }
        }
    }

    fun onConfirmSaveRouteClick(originName: String, destinationName: String) {
        val state = uiState.value
        val mapState = state.locationSpooferMapState as? LocationSpooferMapState.MultiLocation

        when (val state = mapState?.polylineState) {
            PolylineState.Computing -> {
                _dialogState.update {
                    Error("Please wait until the route has finished computing")
                }
            }

            is PolylineState.Computed -> {
                viewModelScope.launch {
                    saveRouteUseCase(
                        Route(
                            originName = originName,
                            destinationName = destinationName,
                            points = mapState.points,
                            encodedPolyline = state.encodedPolyline,
                        )
                    )
                }
            }

            else -> throw IllegalStateException()
        }

        _dialogState.update {
            Hidden
        }
    }

    fun onConfirmSavePlace(name: String) {
        val state = uiState.value
        val mapState = state.locationSpooferMapState as? LocationSpooferMapState.SingleLocation

        viewModelScope.launch {
            savePlaceUseCase(
                Place(
                    name = name,
                    location = mapState!!.point
                )
            )
        }

        _dialogState.update {
            Hidden
        }
    }

    fun onDeleteClick() {
        val uiState = uiState.value
        val mapState = uiState.locationSpooferMapState
        val savedDestinations = uiState.locationSpooferSavedDestinationsRowState

        _dialogState.update { currentDialogState ->
            when (mapState) {
                LocationSpooferMapState.Empty -> currentDialogState // Do nothing instead of crashing

                is LocationSpooferMapState.SingleLocation -> {
                    val place = savedDestinations.places.find { it.location == mapState.point }

                    if (place != null) {
                        DeletePlace(place)
                    } else {
                        Error("Could not find this place in saved destinations.")
                    }
                }

                is LocationSpooferMapState.MultiLocation -> {
                    when (mapState.polylineState) {
                        PolylineState.Computing -> {
                            Error("Please wait until the route has finished computing.")
                        }

                        is PolylineState.Computed -> {
                            val route =
                                savedDestinations.routes.find { it.points == mapState.points }

                            if (route != null) {
                                DeleteRoute(route)
                            } else {
                                Error("Could not find this route in saved destinations.")
                            }
                        }

                        PolylineState.ComputationError -> {
                            Error("Please wait until the route has finished computing.")
                        }
                    }
                }
            }
        }
    }


    fun onConfirmDeletePlaceClick(place: Place) {
        val uiState = uiState.value
        val deletePlaceDialogState =
            uiState.locationSpooferDialogState as? DeletePlace

        deletePlaceDialogState?.let {
            viewModelScope.launch {
                deletePlaceUseCase(place)
            }
        }

        _dialogState.update {
            Hidden
        }
    }

    fun onConfirmDeleteRouteClick(route: Route) {
        val uiState = uiState.value
        val deleteRouteDialogState = uiState.locationSpooferDialogState as? DeleteRoute

        deleteRouteDialogState?.let {
            viewModelScope.launch {
                deleteRouteUseCase(route)
            }
        }
        _dialogState.update {
            Hidden
        }
    }

    fun onSearchResultClick(suggestion: PlaceSearchResult) {
        viewModelScope.launch {
            val place = getPlaceByResultIdUseCase(suggestion.id)
            if (place is Result.Success) {

                _activeMarkers.update {
                    listOf(place.data.location)
                }

                _cameraState.update {
                    LocationSpooferCameraState(place.data.viewport?.toCameraUpdate())
                }
            }
        }
    }

    fun onDismissDialog() {
        _dialogState.update {
            Hidden
        }
    }

    fun onMapClick(location: Location) {
        _activeMarkers.update {
            emptyList()
        }
    }

    fun onMapLongClick(location: Location) {
        _activeMarkers.update {
            it + location
        }
    }

    fun onPoiClick(pointOfInterest: PointOfInterest) {
        _activeMarkers.update {
            it + pointOfInterest.latLng.toLocation()
        }
    }

    fun onMarkerClick(latLng: LatLng): Boolean {
        _activeMarkers.update {
            it - latLng.toLocation()
        }
        return true
    }

    fun onMyLocationClick() {
        uiState.value.userLocation?.let { location ->
            _cameraState.update {
                LocationSpooferCameraState(location.toCameraUpdate())
            }
        }
    }

    fun onRouteClick(route: Route) {
        //TODO This will re-calculate the poly, we need to get it from local storage instead
        _activeMarkers.update {
            route.points
        }
        _cameraState.update {
            LocationSpooferCameraState(route.points.toCameraUpdate())
        }
    }

    fun onPlaceClick(place: Place) {
        _activeMarkers.update {
            listOf(place.location)
        }
        _cameraState.update {
            LocationSpooferCameraState(place.location.toCameraUpdate())
        }
    }

    fun onActiveRouteClick() {
        val state = uiState.value
        when (val mapState = state.locationSpooferMapState) {
            is LocationSpooferMapState.MultiLocation -> {
                _cameraState.update {
                    LocationSpooferCameraState(mapState.points.toCameraUpdate())
                }
            }

            is LocationSpooferMapState.SingleLocation -> {
                _cameraState.update {
                    LocationSpooferCameraState(mapState.point.toCameraUpdate())
                }
            }

            else -> {
                Log.d("MyLog", "Moving Unit")
            }
        }

    }

    fun onCameraUpdateEnd() {
        _cameraState.update {
            LocationSpooferCameraState(null)
        }
    }
}


private fun LatLng.toLocation() = Location(
    latitude = latitude,
    longitude = longitude
)