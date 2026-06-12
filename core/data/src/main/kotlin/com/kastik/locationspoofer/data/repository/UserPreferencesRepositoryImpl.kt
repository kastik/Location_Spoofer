package com.kastik.locationspoofer.data.repository

import com.kastik.locationspoofer.data.mappers.toThemeProto
import com.kastik.locationspoofer.data.mappers.toUserPreferences
import com.kastik.locationspoofer.datastore.datasource.UserPreferencesLocalDataSource
import com.kastik.locationspoofer.domain.model.Theme
import com.kastik.locationspoofer.domain.model.UserPreferences
import com.kastik.locationspoofer.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesRepositoryImpl @Inject constructor(
    private val userPreferencesLocalDataSource: UserPreferencesLocalDataSource
) : UserPreferencesRepository {

    override fun getUserPreferences(): Flow<UserPreferences> =
        userPreferencesLocalDataSource.getUserPreferences().map { it.toUserPreferences() }

    override suspend fun setTheme(theme: Theme) {
        userPreferencesLocalDataSource.setTheme(theme.toThemeProto())
    }

    override suspend fun setStatusBarSavedRoutes(value: Boolean) {
        userPreferencesLocalDataSource.setEnableStatusBarSavedRoutes(value)
    }
}
