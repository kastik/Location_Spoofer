package com.kastik.locationspoofer.domain.repository

import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.PlaceSearchError
import com.kastik.locationspoofer.domain.model.PlaceSearchResult
import com.kastik.locationspoofer.domain.model.Result
import kotlinx.coroutines.flow.Flow

interface PlacesRepository {
    fun getSavedPlaces(): Flow<List<Place>>
    suspend fun savePlace(place: Place)
    suspend fun deletePlace(place: Place)
    suspend fun checkIfLocationIsStored(location: Location): Boolean
    suspend fun updatePlace(place: Place)
    suspend fun searchPlaces(query: String): Result<List<PlaceSearchResult>, PlaceSearchError>
    suspend fun getPlaceDetailsWithId(id: String): Result<Place,PlaceSearchError>
}