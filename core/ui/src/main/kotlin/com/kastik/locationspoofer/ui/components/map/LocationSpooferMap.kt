package com.kastik.locationspoofer.ui.components.map

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.LocationSource
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.PointOfInterest
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.CameraPositionState
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.kastik.locationspoofer.designsystem.theme.LocalMapStyle
import com.kastik.locationspoofer.domain.model.Location
import android.location.Location as AndroidLocation

@Composable
fun LocationSpooferMap(
    modifier: Modifier = Modifier,
    cameraState: CameraPositionState,
    userLocation: Location? = null,
    onMapLoaded: (() -> Unit)? = null,
    onPoiClick: ((PointOfInterest) -> Unit)? = null,
    onMapClick: ((Location) -> Unit)? = null,
    onMapLongClick: ((Location) -> Unit)? = null,
    enableGestures: Boolean = true,
    content: (@Composable () -> Unit)? = null,
) {

    val mapStyle = LocalMapStyle.current

    val mapUiSettings = remember {
        MapUiSettings(
            compassEnabled = false,
            myLocationButtonEnabled = false,
            zoomControlsEnabled = false,
            mapToolbarEnabled = false,
            rotationGesturesEnabled = enableGestures,
            scrollGesturesEnabled = enableGestures,
            tiltGesturesEnabled = enableGestures,
            zoomGesturesEnabled = enableGestures,
        )
    }

    val mapProperties = remember(userLocation) {
        MapProperties(
            isMyLocationEnabled = userLocation != null,
            mapStyleOptions = MapStyleOptions(mapStyle)
        )
    }

    val locationSource = remember(userLocation) {
        userLocation?.let { SpoofedLocationSource(it.toMapLatLng()) }
    }

    GoogleMap(
        onMapLoaded = onMapLoaded,
        modifier = modifier,
        cameraPositionState = cameraState,
        locationSource = locationSource,
        properties = mapProperties,
        uiSettings = mapUiSettings,
        onPOIClick = { poi -> onPoiClick?.invoke(poi) },
        onMapClick = { latLng -> onMapClick?.invoke(latLng.toLocation()) },
        onMapLongClick = { latLng -> onMapLongClick?.invoke(latLng.toLocation()) }
    ) {
        content?.invoke()
    }
}

private class SpoofedLocationSource(private val latLng: LatLng) : LocationSource {
    private var listener: LocationSource.OnLocationChangedListener? = null

    override fun activate(listener: LocationSource.OnLocationChangedListener) {
        this.listener = listener
        val location = AndroidLocation("Custom Location Source").apply {
            latitude = latLng.latitude
            longitude = latLng.longitude
        }
        listener.onLocationChanged(location)
    }

    override fun deactivate() {
        listener = null
    }
}

fun Location.toMapLatLng() = LatLng(latitude, longitude)

private fun LatLng.toLocation() = Location(latitude = latitude, longitude = longitude)
