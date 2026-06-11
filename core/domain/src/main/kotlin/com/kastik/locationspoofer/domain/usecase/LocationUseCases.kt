package com.kastik.locationspoofer.domain.usecase

import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.SpoofError
import com.kastik.locationspoofer.domain.model.SpoofServiceState
import com.kastik.locationspoofer.domain.repository.LocationRepository
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetUserLocationUseCase @Inject constructor(
    private val locationRepository: LocationRepository
) {
    operator fun invoke() = combine(
        locationRepository.getUserLocation(),
        locationRepository.getSpoofedLocation()
    ) { userLocation, spoofLocation ->
        spoofLocation ?: userLocation
    }
}

class StartSpoofingUseCase @Inject constructor(
    private val repo: LocationRepository
) {
    operator fun invoke(location: Location) =
        repo.startSpoofing(location)


    operator fun invoke(location: List<Location>) =
        repo.startSpoofing(location)

}

class StopSpoofingUseCase @Inject constructor(
    private val repo: LocationRepository
) {
    operator fun invoke() {
        repo.stopSpoofing()
    }
}

class GetIsSpoofingUseCase @Inject constructor(
    private val repo: LocationRepository
) {
    operator fun invoke() = repo.getSpoofedLocation().map { it != null }
}