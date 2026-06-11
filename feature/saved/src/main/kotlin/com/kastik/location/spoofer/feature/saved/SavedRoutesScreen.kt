package com.kastik.location.spoofer.feature.saved

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.rememberCameraPositionState
import com.kastik.location.spoofer.saved.R
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route
import com.kastik.locationspoofer.ui.components.dialog.LocationSpooferDialogs
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMap
import com.kastik.locationspoofer.ui.components.map.LocationSpooferMarker
import com.kastik.locationspoofer.ui.components.map.LocationSpooferPolyline
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SavedRoutesScreen(
    navigateToMapScreen: () -> Unit,
) {
    val viewModel = hiltViewModel<SavedRoutesScreenViewModel>()
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = uiState.value,
        contentKey = { it::class },
    ) { state ->
        when (state) {
            UiState.Loading -> {
                SavedRoutesScreenLoading()
            }

            UiState.Empty -> {
                SavedRoutesScreenEmpty(
                    navigateToMapScreen = navigateToMapScreen
                )
            }

            is UiState.Success -> {
                SavedRoutesScreenContent(
                    uiState = state,
                    onMockRoute = { route ->
                        viewModel.onMockClick(route)
                        navigateToMapScreen()
                    },
                    onMockPlace = { place ->
                        viewModel.onMockClick(place)
                        navigateToMapScreen()
                    },
                    onEditRouteClick = viewModel::onEditRouteClick,
                    onEditPlaceClick = viewModel::onEditPlaceClick,
                    onDeleteRouteClick = viewModel::onDeleteRouteClick,
                    onDeletePlaceClick = viewModel::onDeletePlaceClick,
                    onConfirmEditRouteClick = viewModel::onConfirmEditRouteClick,
                    onConfirmEditPlaceClick = viewModel::onConfirmEditPlaceClick,
                    onConfirmDeleteRouteClick = viewModel::onConfirmDeleteRouteClick,
                    onConfirmDeletePlaceClick = viewModel::onConfirmDeletePlaceClick,
                    onDismissDialogs = viewModel::onDismissDialogs
                )
            }
        }
    }
}

@Composable
fun SavedRoutesScreenLoading(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun SavedRoutesScreenEmpty(
    modifier: Modifier = Modifier,
    navigateToMapScreen: () -> Unit = {}
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Explore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(96.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.title_empty_destinations),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.body_empty_destinations),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        FilledTonalButton(
            onClick = navigateToMapScreen,
            modifier = Modifier.height(48.dp)
        ) {
            Text("Go Mark a Place")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedRoutesScreenContent(
    uiState: UiState.Success,
    onMockRoute: (Route) -> Unit,
    onMockPlace: (Place) -> Unit,
    onEditRouteClick: (Route) -> Unit,
    onConfirmEditRouteClick: (Route, String, String) -> Unit,
    onEditPlaceClick: (Place) -> Unit,
    onConfirmEditPlaceClick: (Place, String) -> Unit,
    onDeleteRouteClick: (Route) -> Unit,
    onConfirmDeleteRouteClick: (Route) -> Unit,
    onDeletePlaceClick: (Place) -> Unit,
    onConfirmDeletePlaceClick: (Place) -> Unit,
    onDismissDialogs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.title_saved_locations),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(12.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (uiState.savedRoutes.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.title_saved_routes),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(uiState.savedRoutes) { route ->
                    SavedRouteCard(
                        originName = route.originName,
                        destinationName = route.destinationName,
                        polyline = route.encodedPolyline,
                        points = route.points,
                        onEditClick = { onEditRouteClick(route) },
                        onDeleteClick = { onDeleteRouteClick(route) },
                        onMockClick = { onMockRoute(route) },
                    )
                }
            }
            if (uiState.savedPlaces.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.title_saved_places),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                items(uiState.savedPlaces) { place ->
                    SavedPlaceCard(
                        name = place.name,
                        point = place.location,
                        onEditClick = { onEditPlaceClick(place) },
                        onDeleteClick = { onDeletePlaceClick(place) },
                        onMockClick = { onMockPlace(place) },
                    )
                }
            }
        }

        LocationSpooferDialogs(
            dialogState = uiState.dialogState,
            onConfirmDeleteRoute = onConfirmDeleteRouteClick,
            onConfirmEditRoute = onConfirmEditRouteClick,
            onConfirmDeletePlace = onConfirmDeletePlaceClick,
            onConfirmEditPlace = onConfirmEditPlaceClick,
            onDismiss = onDismissDialogs
        )


    }
}

@Composable
fun SavedPlaceCard(
    modifier: Modifier = Modifier,
    name: String,
    point: Location,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMockClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val cameraPositionState = rememberCameraPositionState()

    val bounds = remember {
        val builder = LatLngBounds.Builder().include(LatLng(point.latitude, point.longitude))
        builder.build()
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LocationSpooferMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f)
                    .clip(RoundedCornerShape(12.dp)),
                cameraState = cameraPositionState,
                onMapLoaded = {
                    scope.launch {
                        delay(1000)
                        cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 40))
                    }
                },
                enableGestures = false,
            ) {
                LocationSpooferMarker(marker = LatLng(point.latitude, point.longitude))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "From",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            SavedCardActions(
                onEditClick = onEditClick,
                onMockClick = onMockClick,
                onDeleteClick = onDeleteClick
            )
        }
    }
}

@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun SavedRouteCard(
    modifier: Modifier = Modifier,
    originName: String,
    destinationName: String,
    polyline: String,
    points: List<Location>,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onMockClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val cameraPositionState = rememberCameraPositionState()

    val bounds = remember {
        val builder = LatLngBounds.Builder()
        PolyUtil.decode(polyline).forEach { builder.include(it) }
        points.forEach { builder.include(LatLng(it.latitude, it.longitude)) }
        builder.build()
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LocationSpooferMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f)
                    .clip(RoundedCornerShape(12.dp)),
                cameraState = cameraPositionState,
                onMapLoaded = {
                    scope.launch {
                        cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 40))
                    }
                },
                enableGestures = false,
            ) {
                points.forEach {
                    LocationSpooferMarker(marker = LatLng(it.latitude, it.longitude))
                }
                LocationSpooferPolyline(PolyUtil.decode(polyline))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "From",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = originName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "To",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = destinationName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            SavedCardActions(
                onEditClick = onEditClick,
                onMockClick = onMockClick,
                onDeleteClick = onDeleteClick
            )
        }
    }
}

@Composable
private fun SavedCardActions(
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit,
    onMockClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        OutlinedButton(onClick = onEditClick) {
            Icon(Icons.Default.Edit, contentDescription = "Edit")
            Text("Edit")
        }
        OutlinedButton(
            onClick = onDeleteClick,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
        ) {
            Icon(Icons.Default.Delete, contentDescription = "Delete")
            Text("Delete")
        }
        TextButton(onClick = onMockClick) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Mock")
            Text("Mock", maxLines = 1)
        }
    }
}


//@Composable
//private fun SavedRoutesDialog(dialogState: DialogState) {
//    when (dialogState) {
//        is DialogState.EditRoute -> LocationSpooferDialog(dialogState)
//        is DialogState.EditPlace -> LocationSpooferDialog(dialogState)
//        is DialogState.DeleteRoute -> LocationSpooferDialog(dialogState)
//        is DialogState.DeletePlace -> LocationSpooferDialog(dialogState)
//        else -> Unit
//    }
//}