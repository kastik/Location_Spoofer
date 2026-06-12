package com.kastik.locationspoofer.feature.map

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.rememberCameraPositionState
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogs
import com.kastik.locationspoofer.ui.components.fab.LocationSpooferFloatingActionButtons
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMap
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMapState
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMarker
import com.kastik.locationspoofer.ui.components.map.LocationSpooferPolyline
import com.kastik.locationspoofer.ui.components.map.PolylineState
import com.kastik.locationspoofer.ui.components.map.toMapLatLng
import com.kastik.locationspoofer.ui.components.searchbar.LocationSpooferSearchBar
import com.kastik.locationspoofer.ui.components.searchbar.LocationSpooferSavedDestinationsRow

//TODO OnStartSpoof or OnStopSpoof animate camera to the user


@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalPermissionsApi::class, MapsComposeExperimentalApi::class)
@Composable
fun MapScreen(
    navigateToSettings: () -> Unit,
    navigateToSavedRoutes: () -> Unit,
) {
    val viewModel = hiltViewModel<MapScreenViewModel>()
    val cameraState = rememberCameraPositionState()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchPermissionRequest()

    LaunchedEffect(uiState.locationSpooferCameraState) {
        uiState.locationSpooferCameraState.cameraUpdate?.let {
            cameraState.animate(it)
            viewModel.onCameraUpdateEnd()
        }
    }

    Scaffold(
        topBar = {
            LocationSpooferSearchBar(
                searchBarTextFieldState = uiState.locationSpooferSearchBarState.searchBarTextFieldState,
                searchResults = uiState.locationSpooferSearchBarState.searchResults,
                onSearchResultClick = viewModel::onSearchResultClick,
                navigateToSettings = navigateToSettings,
            ) {
                LocationSpooferSavedDestinationsRow(
                    locationSpooferSavedDestinationsRowState = uiState.locationSpooferSavedDestinationsRowState,
                    onPlaceClicked = viewModel::onPlaceClick,
                    onRouteClicked = viewModel::onRouteClick
                )
            }
        }, floatingActionButton = {
            LocationSpooferFloatingActionButtons(
                locationSpooferFabState = uiState.locationSpooferFabState,
                onStartStopSpoof = {
                    if (uiState.locationSpooferFabState.isSpoofButtonActiveSpoofing) {
                        viewModel.onStopSpoofingClick()
                    } else {
                        viewModel.onStartSpoofClick()
                    }
                },
                onSaveDeleteClick = {
                    if (uiState.locationSpooferFabState.isSaveButtonSaved) {
                        viewModel.onDeleteClick()
                    } else {
                        viewModel.onSaveClick()
                    }
                },
                onSavedClick = { navigateToSavedRoutes() },
                onMyLocationClick = viewModel::onMyLocationClick,
                onActiveRouteClick = viewModel::onActiveRouteClick,
            )
        }) { _ ->

        LocationSpooferDialogs(
            dialogState = uiState.locationSpooferDialogState,
            onConfirmSaveRoute = viewModel::onConfirmSaveRouteClick,
            onConfirmDeleteRoute = viewModel::onConfirmDeleteRouteClick,
            onConfirmEditRoute = { _, _, _ -> },
            onConfirmSavePlace = viewModel::onConfirmSavePlace,
            onConfirmDeletePlace = viewModel::onConfirmDeletePlaceClick,
            onConfirmEditPlace = { _, _ -> },
            onDismiss = viewModel::onDismissDialog
        )

        LocationSpooferMap(
            cameraState = cameraState,
            userLocation = uiState.userLocation,
            onPoiClick = viewModel::onPoiClick,
            onMapClick = viewModel::onMapClick,
            onMapLongClick = viewModel::onMapLongClick,
        ) {
            when (val mapState = uiState.locationSpooferMapState) {
                LocationSpooferMapState.Empty -> Unit
                is LocationSpooferMapState.SingleLocation -> {
                    LocationSpooferMarker(
                        marker = mapState.point.toMapLatLng(),
                        onMarkerClick = viewModel::onMarkerClick
                    )
                }

                is LocationSpooferMapState.MultiLocation -> {
                    when (mapState.polylineState) {
                        PolylineState.Computing -> {
                            // 1. Create a pulsing alpha animation
                            val infiniteTransition = rememberInfiniteTransition(label = "LinePulse")
                            val lineAlpha by infiniteTransition.animateFloat(
                                initialValue = 0.2f,
                                targetValue = 1.0f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(800, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "AlphaAnimation"
                            )

                            // 2. Draw the animated dashed line (requires at least 2 points)
                            if (mapState.points.size > 1) {
                                LocationSpooferPolyline(
                                    points = mapState.points.map { it.toMapLatLng() },
                                    color = Color.Blue.copy(alpha = lineAlpha),
                                    pattern = listOf(Dash(20f), Gap(20f)), // Adjust dash/gap length
                                    width = 8f
                                )
                            }

                            // 3. Draw the markers
                            mapState.points.forEach {
                                LocationSpooferMarker(
                                    marker = it.toMapLatLng(),
                                    onMarkerClick = viewModel::onMarkerClick
                                )
                            }
                        }

                        is PolylineState.Computed -> {
                            val polylineState = mapState.polylineState as PolylineState.Computed

                            mapState.points.forEach {
                                LocationSpooferMarker(
                                    marker = it.toMapLatLng(),
                                    onMarkerClick = viewModel::onMarkerClick
                                )
                            }
                            LocationSpooferPolyline(PolyUtil.decode(polylineState.encodedPolyline))
                        }

                        PolylineState.ComputationError -> Unit
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LaunchPermissionRequest() {
    val locationPermissionState = rememberMultiplePermissionsState(
        arrayListOf(
            Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION
        )
    )

    val notificationPermissionState = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberPermissionState(Manifest.permission.POST_NOTIFICATIONS)
    } else {
        null
    }


    LaunchedEffect(Unit) {
        locationPermissionState.launchMultiplePermissionRequest()
        notificationPermissionState?.launchPermissionRequest()
    }
}