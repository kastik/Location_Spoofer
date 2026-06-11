package com.kastik.locationspoofer.data.mappers


import com.kastik.locationspoofer.datastore.proto.LatLngProto
import com.kastik.locationspoofer.domain.model.Location
import com.google.type.LatLng as LatLngResponse

// NetworkDataSource -> Domain
fun LatLngResponse.toDomainLatLng() = Location(
    latitude = latitude,
    longitude = longitude
)

// SavedDataSource -> Domain
fun LatLngProto.toLocation() = Location(
    latitude = latitude,
    longitude = longitude
)

//Domain -> SavedDataSource
fun Location.toLatLngProto(): LatLngProto = LatLngProto.newBuilder()
    .setLatitude(latitude)
    .setLongitude(longitude)
    .build()

