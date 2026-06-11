package com.kastik.locationspoofer.domain.model

data class UserPreferences(
    val theme: Theme = Theme.SYSTEM,
    val enableStatusBarSavedRoutes: Boolean = false,
)
