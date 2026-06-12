package com.kastik.locationspoofer.ui.components.mappers

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.google.android.gms.maps.model.MapStyleOptions
import com.kastik.locationspoofer.designsystem.theme.DarkMapTheme
import com.kastik.locationspoofer.designsystem.theme.LightMapTheme
import com.kastik.locationspoofer.domain.model.Theme

@Composable
fun Theme.toMapStyle() = MapStyleOptions(
    when (this) {
        Theme.LIGHT -> LightMapTheme
        Theme.DARK -> DarkMapTheme
        Theme.SYSTEM -> {
            if (isSystemInDarkTheme()) {
                DarkMapTheme
            } else {
                LightMapTheme
            }
        }
    }
)