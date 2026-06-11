package com.kastik.locationspoofer.domain.repository

import com.kastik.locationspoofer.domain.model.AppError
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.domain.model.SpoofError
import com.kastik.locationspoofer.domain.model.SpoofServiceState
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun getUserLocation(): Flow<Location?>
    fun getSpoofedLocation(): Flow<Location?>
    fun startSpoofing(location: List<Location>): Result<Unit, SpoofError>
    fun startSpoofing(location: Location): Result<Unit, SpoofError>
    fun stopSpoofing()
}

