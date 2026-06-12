package com.kastik.locationspoofer.domain.usecase

import com.kastik.locationspoofer.domain.model.Theme
import com.kastik.locationspoofer.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class GetUserPreferencesUseCase @Inject constructor(
    private val repo: UserPreferencesRepository
) {
    operator fun invoke() = repo.getUserPreferences()
}

class SetThemeUseCase @Inject constructor(
    private val repo: UserPreferencesRepository
) {
    suspend operator fun invoke(theme: Theme) = repo.setTheme(theme)
}

class SetEnableStatusBarSavedRoutesUseCase @Inject constructor(
    private val repo: UserPreferencesRepository
) {
    suspend operator fun invoke(value: Boolean) = repo.setStatusBarSavedRoutes(value)
}