package com.kastik.locationspoofer.ui.components.searchbar

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarState
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import com.kastik.locationspoofer.domain.model.PlaceSearchResult
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSpooferSearchBar(
    modifier: Modifier = Modifier,
    searchBarTextFieldState: TextFieldState,
    searchResults: List<PlaceSearchResult>,
    onSearchResultClick: (PlaceSearchResult) -> Unit,
    navigateToSettings: () -> Unit,
    collapsedSuggestions: @Composable () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val searchBarState = rememberSearchBarState()
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {


            SearchBar(
                modifier = Modifier.statusBarsPadding(),
                state = searchBarState,
                inputField = {
                    LocationSpooferInputField(
                        textFieldState = searchBarTextFieldState,
                        searchBarState = searchBarState,
                        navigateToSettings = navigateToSettings,
                    )
                },
            )
        if(searchBarState.currentValue == SearchBarValue.Collapsed) {
            collapsedSuggestions()
        }


    }

    ExpandedFullScreenSearchBar(
        state = searchBarState,
        inputField = {
            LocationSpooferInputField(
                textFieldState = searchBarTextFieldState,
                searchBarState = searchBarState,
                navigateToSettings = navigateToSettings,
            )
        }) {
        LocationSpooferSearchBarResults(
            searchResults = searchResults.toImmutableList(),
            onSearchResultClick = { result ->
                scope.launch {
                    onSearchResultClick(result)
                    searchBarTextFieldState.clearText()
                    searchBarState.animateToCollapsed()
                    focusManager.clearFocus()
                }
            })
    }


}


//TODO Further customize this look of this
@Composable
private fun LocationSpooferSearchBarResults(
    modifier: Modifier = Modifier,
    searchResults: ImmutableList<PlaceSearchResult>,
    onSearchResultClick: (PlaceSearchResult) -> Unit,
) {
    LazyColumn(
        modifier = modifier,
    ) {
        items(
            items = searchResults,
            key = { result -> result.id }) { result ->
            ListItem(
                headlineContent = { Text(result.name) },
                leadingContent = { Icon(result.type.toImageVector(), null) },
                modifier = Modifier
                    .clickable {
                        onSearchResultClick(result)
                    }
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSpooferInputField(
    modifier: Modifier = Modifier,
    textFieldState: TextFieldState,
    searchBarState: SearchBarState,
    navigateToSettings: () -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    SearchBarDefaults.InputField(
        modifier = modifier,
        textFieldState = textFieldState,
        searchBarState = searchBarState,
        onSearch = {

        },
        placeholder = { Text("Search..") },
        trailingIcon = {
            AnimatedVisibility(
                visible = searchBarState.currentValue == SearchBarValue.Expanded,
                enter = scaleIn(),
                exit = scaleOut(),
            ) {
                IconButton(
                    onClick = {
                        scope.launch {
                            textFieldState.clearText()
                            focusManager.clearFocus()
                            searchBarState.animateToCollapsed()
                        }
                    }) {
                    Icon(Icons.Default.Close, "Delete All Text")
                }
            }
        },
        leadingIcon = {
            AnimatedVisibility(
                visible = searchBarState.currentValue == SearchBarValue.Collapsed,
                enter = scaleIn(),
                exit = scaleOut(),
            ) {
                IconButton(onClick = navigateToSettings) {
                    Icon(Icons.Default.Settings, "Settings")
                }
            }
        },
    )
}


fun String.toImageVector(): ImageVector {
    Log.d("MyLog", "The string was $this")
    return when {
        "restaurant" in this -> Icons.Filled.Restaurant
        "cafe" in this -> Icons.Filled.LocalCafe
        "bar" in this -> Icons.Filled.LocalBar
        "park" in this -> Icons.Filled.Park
        "hotel" in this || "lodging" in this -> Icons.Filled.Hotel
        "airport" in this -> Icons.Filled.Flight
        "train_station" in this -> Icons.Filled.Train
        "bus_station" in this -> Icons.Filled.DirectionsBus
        "shopping_mall" in this || "store" in this -> Icons.Filled.ShoppingCart
        "school" in this || "university" in this -> Icons.Filled.School
        "hospital" in this || "doctor" in this -> Icons.Filled.LocalHospital
        "locality" in this || "political" in this || "geocode" in this -> Icons.Filled.LocationCity
        else -> Icons.Filled.Place
    }
}