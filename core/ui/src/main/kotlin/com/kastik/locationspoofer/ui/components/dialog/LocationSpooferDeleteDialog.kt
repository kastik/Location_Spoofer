package com.kastik.locationspoofer.ui.components.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.rememberCameraPositionState
import com.kastik.locationspoofer.designsystem.components.LocationSpooferDialogImpl
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMap
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMarker
import com.kastik.locationspoofer.ui.components.map.LocationSpooferPolyline
import com.kastik.locationspoofer.ui.components.map.toMapLatLng
import com.kastik.locationspoofer.ui.components.mappers.toCameraUpdate

@Composable
internal fun LocationSpooferDeleteRouteDialog(
    route: Route,
    onConfirm: (Route) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {


    LocationSpooferDialogImpl(
        modifier = modifier,
        title = {
            Text("Delete this route?")
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(route) },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        onDismissRequest = onDismiss,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("This action cannot be undone")
        }

    }
}


@Composable
internal fun LocationSpooferDeletePlaceDialog(
    modifier: Modifier = Modifier,
    place: Place,
    onConfirm: (Place) -> Unit,
    onDismiss: () -> Unit,
) {
    LocationSpooferDialogImpl(
        modifier = modifier,
        title = { Text("Delete this place?") },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(place) },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        onDismissRequest = onDismiss,
    ) {
        Text("This action cannot be undone")
    }
}
