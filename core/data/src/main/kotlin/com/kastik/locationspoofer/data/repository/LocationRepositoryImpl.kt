package com.kastik.locationspoofer.data.repository

import com.kastik.locationspoofer.data.mappers.toAndroidLocation
import com.kastik.locationspoofer.data.mappers.toLocation
import com.kastik.locationspoofer.domain.model.AppError
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.model.SpoofError
import com.kastik.locationspoofer.domain.model.SpoofServiceState
import com.kastik.locationspoofer.domain.repository.LocationRepository
import com.kastik.locationspoofer.location.LocationDataSource
import com.kastik.locationspoofer.spoofer.SpoofDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocationRepositoryImpl @Inject constructor(
    private val locationDataSource: LocationDataSource,
    private val spoofDataSource: SpoofDataSource,
) : LocationRepository {

    override fun getUserLocation(): Flow<Location?> =
        locationDataSource.getUserLocation().map { it?.toLocation() }

    override fun getSpoofedLocation(): Flow<Location?> =
        spoofDataSource.getSpoofedLocation().map { it?.toLocation() }

    override fun startSpoofing(location: List<Location>) = try {
            spoofDataSource.startSpoofing(location.map { it.toAndroidLocation() })
            Result.Success(Unit)
        }catch (e: SecurityException){
            Result.Error(SpoofError.SecurityError)
        }

    override fun startSpoofing(location: Location) = try {
        spoofDataSource.startSpoofing(location.toAndroidLocation())
        Result.Success(Unit)
    }catch (e: SecurityException){
        Result.Error(SpoofError.SecurityError)
    }

    override fun stopSpoofing() {
        spoofDataSource.stopSpoofing()
    }
}
