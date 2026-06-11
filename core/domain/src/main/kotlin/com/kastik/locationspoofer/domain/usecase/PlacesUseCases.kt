package com.kastik.locationspoofer.domain.usecase

import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.PlaceSearchResult
import com.kastik.locationspoofer.domain.repository.PlacesRepository
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetSavedPlacesUseCase @Inject constructor(
    private val repo: PlacesRepository
) {
    operator fun invoke() = repo.getSavedPlaces().map { it.toImmutableList() }
}

class SavePlaceUseCase @Inject constructor(
    private val repo: PlacesRepository
) {
    suspend operator fun invoke(place: Place) = repo.savePlace(place)
}

class UpdatePlaceUseCase @Inject constructor(
    private val repo: PlacesRepository
) {
    suspend operator fun invoke(place: Place) = repo.updatePlace(place)
}

class DeletePlaceUseCase @Inject constructor(
    private val repo: PlacesRepository
) {
    suspend operator fun invoke(place: Place) = repo.deletePlace(place)
}

class CheckIfLocationIsSavedUseCase @Inject constructor(
    private val repo: PlacesRepository
) {
    suspend operator fun invoke(location: Location) = repo.checkIfLocationIsStored(location)
}

class SearchPlacesUseCase @Inject constructor(
    private val repo: PlacesRepository
) {
    suspend operator fun invoke(query: String)= repo.searchPlaces(query)
}

class GetPlaceByResultIdUseCase @Inject constructor(
    private val repo: PlacesRepository
) {
    suspend operator fun invoke(id: String) = repo.getPlaceDetailsWithId(id)
}