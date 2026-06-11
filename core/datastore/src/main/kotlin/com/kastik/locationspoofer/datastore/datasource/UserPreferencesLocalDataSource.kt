package com.kastik.locationspoofer.datastore.datasource

import androidx.datastore.core.DataStore
import com.kastik.locationspoofer.datastore.proto.ThemeProto
import com.kastik.locationspoofer.datastore.proto.UserPreferencesProto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface UserPreferencesLocalDataSource {
    fun getUserPreferences(): Flow<UserPreferencesProto>
    suspend fun setTheme(value: ThemeProto)
    suspend fun setEnableStatusBarSavedRoutes(value: Boolean)

}

@Singleton
internal class UserPreferencesLocalDataSourceImpl @Inject constructor(
    private val userPreferencesRepo: DataStore<UserPreferencesProto>
) : UserPreferencesLocalDataSource {

    override fun getUserPreferences(): Flow<UserPreferencesProto> = userPreferencesRepo.data

    override suspend fun setTheme(value: ThemeProto) {
        userPreferencesRepo.updateData { it.toBuilder().setTheme(value).build() }
    }

    override suspend fun setEnableStatusBarSavedRoutes(value: Boolean) {
        userPreferencesRepo.updateData { it.toBuilder().setEnableStatusBarSavedRoutes(value).build() }
    }
}
