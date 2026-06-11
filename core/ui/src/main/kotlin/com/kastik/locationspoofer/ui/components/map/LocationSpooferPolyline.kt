package com.kastik.locationspoofer.ui.components.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.google.android.gms.maps.model.ButtCap
import com.google.android.gms.maps.model.JointType
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.PatternItem
import com.google.maps.android.compose.GoogleMapComposable
import com.google.maps.android.compose.Polyline

@Composable
fun LocationSpooferPolyline(
    points: List<LatLng>,
    width: Float = 15f,
    pattern: List<PatternItem>? = null,
    color: Color = Color(0xFF0E4DEC),
) {
    Polyline(
        points = points,
        visible = true,
        endCap = ButtCap(),
        startCap = ButtCap(),
        jointType = JointType.ROUND,
        color = color,
        zIndex = 5f,
        width = width,
        pattern = pattern
    )
}