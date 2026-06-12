package com.kastik.locationspoofer.feature.settings

import com.kastik.locationspoofer.domain.model.UserPreferences

data class UiState(
    val userPreferences: UserPreferences = UserPreferences()
)