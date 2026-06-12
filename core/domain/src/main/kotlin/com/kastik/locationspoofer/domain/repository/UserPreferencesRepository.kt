package com.kastik.locationspoofer.domain.repository

import com.kastik.locationspoofer.domain.model.Theme
import com.kastik.locationspoofer.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun setTheme(theme: Theme)
    suspend fun setStatusBarSavedRoutes(value: Boolean)

}
