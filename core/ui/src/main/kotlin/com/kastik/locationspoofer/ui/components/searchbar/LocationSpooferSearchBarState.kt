package com.kastik.locationspoofer.ui.components.searchbar

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import com.kastik.locationspoofer.domain.model.PlaceSearchResult

data class LocationSpooferSearchBarState(
    val isError: Boolean = false,
    val searchBarTextFieldState: TextFieldState = TextFieldState(),
    val searchResults: List<PlaceSearchResult> = emptyList(),
)