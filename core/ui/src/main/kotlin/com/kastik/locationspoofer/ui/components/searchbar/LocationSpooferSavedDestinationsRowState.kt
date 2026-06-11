package com.kastik.locationspoofer.ui.components.searchbar

import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route

data class LocationSpooferSavedDestinationsRowState(
    val places: List<Place> = emptyList(),
    val routes: List<Route> = emptyList(),
)