package com.kastik.locationspoofer.network.datasource

import com.google.maps.places.v1.AutocompletePlacesRequest
import com.google.maps.places.v1.AutocompletePlacesResponse
import com.google.maps.places.v1.GetPlaceRequest
import com.google.maps.places.v1.Place
import com.google.maps.places.v1.PlacesGrpcKt
import com.kastik.locationspoofer.common.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton


interface PlacesRemoteDataSource{
    suspend fun searchPlaces(query: String): AutocompletePlacesResponse
    suspend fun getPlaceDetailsWithId(id: String): Place
}

@Singleton
internal class PlacesRemoteDataSourceImpl @Inject constructor(
    private val placesStub: PlacesGrpcKt.PlacesCoroutineStub,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
):PlacesRemoteDataSource {

    override suspend fun searchPlaces(query: String) = withContext(ioDispatcher) {
        val request = AutocompletePlacesRequest
            .newBuilder()
            .setInput(query)
            .build()

        placesStub.autocompletePlaces(request)
    }

    override suspend fun getPlaceDetailsWithId(id: String) = withContext(ioDispatcher){
        val request = GetPlaceRequest
            .newBuilder()
            .setName("places/$id")
            .build()

        placesStub.getPlace(request)
    }
}