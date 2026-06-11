package com.kastik.locationspoofer.data.mappers

import com.google.maps.places.v1.AutocompletePlacesResponse as PlaceSuggestionResponse
import com.google.maps.places.v1.Place as PlaceResponse
import com.kastik.locationspoofer.datastore.proto.LatLngProto
import com.kastik.locationspoofer.datastore.proto.SavedPlaceProto
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.PlaceSearchResult


// RemoteDataSource -> Domain -> UI
fun PlaceSuggestionResponse.toPlacesDomain(): List<PlaceSearchResult> =
    suggestionsList.map {
        PlaceSearchResult(
            id = it.placePrediction.placeId,
            name = it.placePrediction.text.text,
            type = it.placePrediction.typesList.first()
        )
    }

// RemoteDataSource -> Domain -> UI
fun PlaceResponse.toPlace(): Place = Place(
    id = id,
    name = displayName.text,
    location = location.toDomainLatLng(),
    viewport = viewport.toViewport()
)

// LocalDataSource -> Domain -> UI
fun SavedPlaceProto.toPlace(): Place = Place(
    id = "${location.latitude},${location.longitude}",
    name = name,
    location = location.toLocation()
)

// UI -> Domain -> LocalDataSource
fun Place.toSavedPlaceProto(): SavedPlaceProto =
    SavedPlaceProto.newBuilder()
        .setName(name)
        .setLocation(
            LatLngProto.newBuilder()
                .setLatitude(location.latitude)
                .setLongitude(location.longitude)
        )
        .build()
