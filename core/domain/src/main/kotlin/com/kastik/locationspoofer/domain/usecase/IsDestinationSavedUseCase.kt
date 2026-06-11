package com.kastik.locationspoofer.domain.usecase

import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.repository.PlacesRepository
import com.kastik.locationspoofer.domain.repository.RoutesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class IsDestinationSavedUseCase @Inject constructor(
    private val routesRepository: RoutesRepository,
    private val placesRepository: PlacesRepository,
) {
    suspend operator fun invoke(locations: List<Location>) =
        if (locations.size == 1) {
            placesRepository.getSavedPlaces().map { places ->
                places.any { it.location == locations.first() }
            }.first()
        } else {
            routesRepository.getSavedRoutes().map { routes ->
                routes.any { it.points == locations }
            }.first()
        }
}
