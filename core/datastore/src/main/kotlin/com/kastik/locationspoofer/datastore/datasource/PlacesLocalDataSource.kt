package com.kastik.locationspoofer.datastore.datasource

import androidx.datastore.core.DataStore
import com.kastik.locationspoofer.datastore.proto.LatLngProto
import com.kastik.locationspoofer.datastore.proto.SavedPlaceProto
import com.kastik.locationspoofer.datastore.proto.SavedPlacesProto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

interface PlacesLocalDataSource {
    fun getSavedPlaces(): Flow<SavedPlacesProto>
    suspend fun savePlace(place: SavedPlaceProto)
    suspend fun deletePlace(place: SavedPlaceProto)
    suspend fun isLocationSaved(location: LatLngProto): Boolean
    suspend fun updatePlace(place: SavedPlaceProto)
}

@Singleton
internal class PlacesLocalDataSourceImpl @Inject constructor(
    private val placesDataStore: DataStore<SavedPlacesProto>
):PlacesLocalDataSource {

    override fun getSavedPlaces(): Flow<SavedPlacesProto> = placesDataStore.data

    override suspend fun savePlace(place: SavedPlaceProto) {
        placesDataStore.updateData { currentData ->
            currentData.toBuilder()
                .addPlace(place)
                .build()
        }
    }

    override suspend fun deletePlace(place: SavedPlaceProto) {
        placesDataStore.updateData { currentData ->
            val filteredPlaces = currentData.placeList
                .filter { it.location != place.location }
            currentData.toBuilder()
                .clearPlace()
                .addAllPlace(filteredPlaces)
                .build()
        }
    }

    override suspend fun isLocationSaved(location: LatLngProto): Boolean {
        val currentData = placesDataStore.data.first()
        return currentData.placeList.any { it.location == location }
    }

    override suspend fun updatePlace(place: SavedPlaceProto) {
        placesDataStore.updateData { currentData ->
            val updatedPlaces = currentData.placeList.map { existing ->
                if (existing.location == place.location) {
                    place
                } else {
                    existing
                }
            }
            currentData.toBuilder()
                .clearPlace()
                .addAllPlace(updatedPlaces)
                .build()
        }
    }
}