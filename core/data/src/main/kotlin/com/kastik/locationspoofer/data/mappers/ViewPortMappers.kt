package com.kastik.locationspoofer.data.mappers

import com.google.geo.type.Viewport as ViewPortResponse
import com.kastik.locationspoofer.domain.model.Viewport

fun ViewPortResponse.toViewport(): Viewport =
    Viewport(
        low = low.toDomainLatLng(),
        high = high.toDomainLatLng()
    )
