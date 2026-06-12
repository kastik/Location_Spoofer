package com.kastik.locationspoofer.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kastik.locationspoofer.domain.model.Theme
import com.kastik.locationspoofer.domain.usecase.GetUserPreferencesUseCase
import com.kastik.locationspoofer.domain.usecase.SetEnableStatusBarSavedRoutesUseCase
import com.kastik.locationspoofer.domain.usecase.SetThemeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsScreenViewModel @Inject constructor(
    getUserPreferencesUseCase: GetUserPreferencesUseCase,
    private val setThemeUseCase: SetThemeUseCase,
    private val setEnableStatusBarSavedRoutesUseCase: SetEnableStatusBarSavedRoutesUseCase,
) : ViewModel() {

    val uiState = getUserPreferencesUseCase().map { userPreferences ->
        UiState(userPreferences = userPreferences)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UiState()
    )

    fun onThemeChange(value: Theme) {
        viewModelScope.launch { setThemeUseCase(value) }
    }

    fun onStatusBarSavedChange(value: Boolean) {
        viewModelScope.launch { setEnableStatusBarSavedRoutesUseCase(value) }
    }
}
