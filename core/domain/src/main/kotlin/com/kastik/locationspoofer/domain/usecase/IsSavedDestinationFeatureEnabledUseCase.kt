package com.kastik.locationspoofer.domain.usecase

import com.kastik.locationspoofer.domain.repository.PlacesRepository
import com.kastik.locationspoofer.domain.repository.RoutesRepository
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class IsSavedDestinationFeatureEnabledUseCase @Inject constructor(
    private val routesRepository: RoutesRepository,
    private val placesRepository: PlacesRepository,
) {
    operator fun invoke() = combine(
        routesRepository.getSavedRoutes(),
        placesRepository.getSavedPlaces(),
    ){ routes, places ->
        routes.isNotEmpty() || places.isNotEmpty()
    }
}