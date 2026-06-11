package com.kastik.locationspoofer.ui.components.fab

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kastik.locationspoofer.designsystem.components.LocationSpooferAnimatedScale
import com.kastik.locationspoofer.designsystem.components.LocationSpooferFloatingActionButton
import com.kastik.locationspoofer.designsystem.theme.LocationSpooferFabIconAnimation


@Composable
fun LocationSpooferFloatingActionButtons(
    modifier: Modifier = Modifier,
    locationSpooferFabState: LocationSpooferFabState = LocationSpooferFabState(),
    onStartStopSpoof: () -> Unit,
    onSavedClick: () -> Unit,
    onSaveDeleteClick: () -> Unit,
    onMyLocationClick: () -> Unit,
    onActiveRouteClick: () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Bottom)
    ) {
        LocationSpooferAnimatedScale(
            locationSpooferFabState.isSpoofButtonVisible
        ) {
            LocationSpooferFloatingActionButton(
                onClick = onStartStopSpoof
            ) {
                AnimatedContent(
                    targetState = locationSpooferFabState.isSpoofButtonActiveSpoofing,
                    transitionSpec = { LocationSpooferFabIconAnimation },
                ) { state ->
                    when (state) {
                        true -> Icon(Icons.Default.Close, null)
                        false -> Icon(Icons.Default.SystemUpdate, null)
                    }
                }
            }
        }

        LocationSpooferAnimatedScale(
            locationSpooferFabState.isSaveButtonVisible
        ) {
            LocationSpooferFloatingActionButton(
                onClick = onSaveDeleteClick
            ) {
                AnimatedContent(
                    targetState = locationSpooferFabState.isSaveButtonSaved,
                    transitionSpec = { LocationSpooferFabIconAnimation },
                ) { state ->
                    when (state) {
                        true -> Icon(Icons.Default.Delete, null)
                        false -> Icon(Icons.Default.Save, null)
                    }
                }
            }
        }

        LocationSpooferAnimatedScale(
            locationSpooferFabState.isSavedButtonVisible
        ) {
            LocationSpooferFloatingActionButton(
                onClick = onSavedClick
            ) {
                Icon(Icons.Default.Route, null)
            }
        }

        LocationSpooferAnimatedScale(
            locationSpooferFabState.isActiveRouteButtonVisible
        ) {
            LocationSpooferFloatingActionButton(
                onClick = onActiveRouteClick
            ) {
                Icon(Icons.Default.Directions, null)
            }
        }

        LocationSpooferAnimatedScale(
            locationSpooferFabState.isMyLocationButtonVisible
        ) {
            LocationSpooferFloatingActionButton(
                onClick = onMyLocationClick
            ) {
                Icon(Icons.Default.MyLocation, null)
            }
        }

    }
}