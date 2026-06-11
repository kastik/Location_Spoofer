package com.kastik.locationspoofer.ui.components.searchbar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kastik.locationspoofer.designsystem.components.LocationSpooferChip
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route

@Composable
fun LocationSpooferSavedDestinationsRow(
    modifier: Modifier = Modifier,
    locationSpooferSavedDestinationsRowState: LocationSpooferSavedDestinationsRowState = LocationSpooferSavedDestinationsRowState(),
    onPlaceClicked: (Place) -> Unit,
    onRouteClicked: (Route) -> Unit,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        items(locationSpooferSavedDestinationsRowState.routes) { route ->
            LocationSpooferChip(
                label = "${route.originName} - ${route.destinationName}",
                onClick = { onRouteClicked(route) })
        }
        items(locationSpooferSavedDestinationsRowState.places) { place ->
            LocationSpooferChip(
                label = place.name, onClick = { onPlaceClicked(place) })
        }
    }
}