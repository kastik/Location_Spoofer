package com.kastik.locationspoofer.domain.model

sealed class SpoofServiceState {
    data object Idle : SpoofServiceState()
    data class Error(val exception: Exception) : SpoofServiceState()
    data class Emulating(val location: Location) : SpoofServiceState()
}