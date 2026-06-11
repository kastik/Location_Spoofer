package com.kastik.locationspoofer.spoofer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Criteria
import android.location.Location
import android.location.LocationManager
import android.location.provider.ProviderProperties
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.SphericalUtil
import com.kastik.locationspoofer.domain.model.Result
import com.kastik.locationspoofer.domain.model.SpoofServiceState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.kastik.locationspoofer.domain.model.Location as DomainLocation

@AndroidEntryPoint
class SpoofService @Inject constructor() : Service() {

    private var locationJob: Job? = null
    private val _currentLocation = MutableStateFlow<Location?>(null)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val spoofServiceBinder = UpdateLocationBinder()
    private val updateIntervalMs = 1000L
    private val locationManager by lazy { getSystemService(LOCATION_SERVICE) as LocationManager }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onBind(intent: Intent): IBinder = spoofServiceBinder

    inner class UpdateLocationBinder : Binder() {
        fun getSpoofedLocation() = _currentLocation.asStateFlow()
        fun startSpoofing(location: List<Location>) = startSpoofingRoute(location)
        fun startSpoofing(location: Location) = startSpoofingLatLng(location)
        fun stopSpoofing() = this@SpoofService.stopSpoofing()
    }

    override fun onDestroy() {
        stopSpoofing()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun startSpoofingRoute(location: List<Location>) {
        setupTestProvider()
        createNotification()

        locationJob?.cancel()
        locationJob = serviceScope.launch {
            emulateRoute(location, updateIntervalMs).collect { loc ->
                locationManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc)
                _currentLocation.value = loc
            }
        }
    }

    private fun startSpoofingLatLng(spoofLocation: Location) {
        setupTestProvider()
        createNotification()

        locationJob?.cancel()
        locationJob = serviceScope.launch {
            emulateLatLng(spoofLocation, updateIntervalMs).collect { loc ->
                locationManager.setTestProviderLocation(LocationManager.GPS_PROVIDER, loc)
                _currentLocation.value = loc
            }
        }
    }

    private fun setupTestProvider() {
        locationManager.removeTestProvider(LocationManager.GPS_PROVIDER)
        createTestProvider(locationManager)
        locationManager.setTestProviderEnabled(LocationManager.GPS_PROVIDER, true)
    }

    private fun stopSpoofing() {
        locationJob?.cancel()
        _currentLocation.value = null
        locationManager.removeTestProvider(LocationManager.GPS_PROVIDER)
        dismissNotification()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun createNotification() {
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, "running_channel")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("Location spoofing in progress")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        startForeground(1, notification)
    }

    private fun dismissNotification() {
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(1)
    }

    @Suppress("DEPRECATION")
    private fun createTestProvider(locationManager: LocationManager) {
        val provider = LocationManager.GPS_PROVIDER
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            locationManager.addTestProvider(
                provider, false, false, false, false,
                true, true, true,
                ProviderProperties.POWER_USAGE_LOW,
                ProviderProperties.ACCURACY_FINE
            )
        } else {
            locationManager.addTestProvider(
                provider, false, false, false, false,
                true, true, true,
                Criteria.POWER_LOW,
                Criteria.ACCURACY_FINE
            )
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "running_channel", "Running Service", NotificationManager.IMPORTANCE_HIGH
            )
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}

// --- Helpers & Math ---

private fun emulateRoute(
    route: List<Location>,
    updateIntervalMs: Long,
    loopOnFinish: Boolean = false,
    resetOnFinish: Boolean = false
): Flow<Location> = flow {
    if (route.isEmpty()) return@flow

    val reusable = Location(LocationManager.GPS_PROVIDER).apply { accuracy = 1f }
    var currentIndex = 0
    var currentPoint = route[0]
    val speedMps = 10.0

    while (true) {
        val nextIndex = currentIndex + 1

        if (nextIndex >= route.size) {
            when {
                loopOnFinish -> {
                    currentIndex = 0
                    currentPoint = route[0]
                }
                resetOnFinish -> {
                    emit(reusable.updateWith(route.first()))
                    break
                }
                else -> {
                    emit(reusable.updateWith(currentPoint))
                }
            }
            delay(updateIntervalMs)
            continue
        }

        val nextPoint = route[nextIndex]

        // Native distance calculation
        val segmentDistance = currentPoint.distanceTo(nextPoint).toDouble()
        val distanceToTravel = speedMps * (updateIntervalMs / 1000.0)

        val newPoint = if (segmentDistance <= distanceToTravel) {
            nextPoint
        } else {
            // SPHERICAL INTERPOLATION: Replaces manual math
            val fraction = distanceToTravel / segmentDistance
            val interpolatedLatLng = SphericalUtil.interpolate(
                LatLng(currentPoint.latitude, currentPoint.longitude),
                LatLng(nextPoint.latitude, nextPoint.longitude),
                fraction
            )

            Location(LocationManager.GPS_PROVIDER).apply {
                latitude = interpolatedLatLng.latitude
                longitude = interpolatedLatLng.longitude
                if (currentPoint.hasAltitude() && nextPoint.hasAltitude()) {
                    altitude = currentPoint.altitude + (nextPoint.altitude - currentPoint.altitude) * fraction
                }
                time = (currentPoint.time + (nextPoint.time - currentPoint.time) * fraction).toLong()
            }
        }

        emit(reusable.updateWith(newPoint))

        currentPoint = if (newPoint === nextPoint) {
            currentIndex++
            nextPoint
        } else {
            newPoint
        }
        delay(updateIntervalMs)
    }
}

private fun emulateLatLng(location: Location, updateIntervalMs: Long): Flow<Location> = flow {
    val reusable = Location(LocationManager.GPS_PROVIDER).apply {
        accuracy = 1f
        speed = 0f
    }
    while (true) {
        emit(reusable.updateWith(location))
        delay(updateIntervalMs)
    }
}

private fun Location.updateWith(source: Location): Location = this.apply {
    latitude = source.latitude
    longitude = source.longitude
    altitude = source.altitude // Make sure to copy altitude if you are using it!
    time = System.currentTimeMillis()
    elapsedRealtimeNanos = SystemClock.elapsedRealtimeNanos()
}