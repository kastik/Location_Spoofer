package com.kastik.locationspoofer.ui.components.map

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberUpdatedMarkerState

@Composable
fun LocationSpooferMarker(
    marker: LatLng,
    markerSize: Dp = 42.dp,
    markerTint: Color = MaterialTheme.colorScheme.primary,
    onMarkerClick: ((LatLng) -> Boolean)? = null,
) {
    val markerState = rememberUpdatedMarkerState(position = marker)

    MarkerComposable(
        state = markerState,
        onClick = { marker ->
            onMarkerClick?.let {
                it(marker.position)
            }
            false
        }
    ) {
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Marker",
            tint = markerTint,
            modifier = Modifier.size(markerSize)
        )
    }
}