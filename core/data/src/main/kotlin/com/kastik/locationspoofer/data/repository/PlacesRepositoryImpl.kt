package com.kastik.locationspoofer.data.repository

import com.kastik.locationspoofer.data.mappers.toLatLngProto
import com.kastik.locationspoofer.data.mappers.toPlace
import com.kastik.locationspoofer.data.mappers.toPlacesDomain
import com.kastik.locationspoofer.data.mappers.toSavedPlaceProto
import com.kastik.locationspoofer.datastore.datasource.PlacesLocalDataSource
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.PlaceSearchError
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.repository.PlacesRepository
import com.kastik.locationspoofer.network.datasource.PlacesRemoteDataSource
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlacesRepositoryImpl @Inject constructor(
    private val placesLocalDataSource: PlacesLocalDataSource,
    private val placesRemoteDataSource: PlacesRemoteDataSource
) : PlacesRepository {

    override fun getSavedPlaces() = placesLocalDataSource.getSavedPlaces().map {
        it.placeList.mapNotNull { place -> place.toPlace() }
    }

    override suspend fun savePlace(place: Place) =
        placesLocalDataSource.savePlace(place.toSavedPlaceProto())

    override suspend fun deletePlace(place: Place) {
        placesLocalDataSource.deletePlace(place.toSavedPlaceProto())
    }

    override suspend fun checkIfLocationIsStored(location: Location): Boolean {
        return placesLocalDataSource.isLocationSaved(location.toLatLngProto())
    }

    override suspend fun updatePlace(place: Place) {
        placesLocalDataSource.updatePlace(place.toSavedPlaceProto())
    }

    override suspend fun searchPlaces(query: String) = try {
        Result.Success(placesRemoteDataSource.searchPlaces(query).toPlacesDomain())
    }catch (e: Exception){
        //TODO Do a proper mapping of errors
        Result.Error(PlaceSearchError.NoNetworkError)
    }

    override suspend fun getPlaceDetailsWithId(id: String) = try {
        Result.Success(placesRemoteDataSource.getPlaceDetailsWithId(id).toPlace())
    }catch (e: Exception){
        //TODO Do a proper mapping of errors
        Result.Error(PlaceSearchError.NoNetworkError)
    }
}
