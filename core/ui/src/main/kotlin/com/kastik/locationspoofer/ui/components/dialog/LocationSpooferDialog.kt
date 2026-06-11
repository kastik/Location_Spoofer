package com.kastik.locationspoofer.ui.components.dialog

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route

@Composable
fun LocationSpooferDialogs(
    modifier: Modifier = Modifier,
    dialogState: LocationSpooferDialogState,
    onConfirmSavePlace: (String) -> Unit = {},
    onConfirmSaveRoute: (String, String) -> Unit = { _, _ -> },
    onConfirmEditPlace: (Place, String) -> Unit = { _, _ -> },
    onConfirmEditRoute: (Route, String, String) -> Unit = { _, _, _ -> },
    onConfirmDeletePlace: (Place) -> Unit = {},
    onConfirmDeleteRoute: (Route) -> Unit = {},
    onDismiss: () -> Unit,
) {
    AnimatedContent(
        targetState = dialogState,
        contentKey = { state -> state::class.java }
    ) { state ->
        when (state) {
            LocationSpooferDialogState.Hidden -> Unit

            is LocationSpooferDialogState.DeletePlace -> {
                LocationSpooferDeletePlaceDialog(
                    place = state.place,
                    onConfirm = onConfirmDeletePlace,
                    onDismiss = onDismiss
                )
            }

            is LocationSpooferDialogState.DeleteRoute -> {
                LocationSpooferDeleteRouteDialog(
                    route = state.route,
                    onConfirm = onConfirmDeleteRoute,
                    onDismiss = onDismiss,
                )
            }

            is LocationSpooferDialogState.SavePlace -> {
                LocationSpooferSavePlaceDialog(
                    point = state.location,
                    onConfirm = onConfirmSavePlace,
                    onDismiss = onDismiss
                )
            }

            is LocationSpooferDialogState.SaveRoute -> {
                LocationSpooferSaveRouteDialog(
                    points = state.location,
                    polyline = state.polyline,
                    onConfirm = onConfirmSaveRoute,
                    onDismiss = onDismiss
                )
            }

            is LocationSpooferDialogState.Error -> {
                LocationSpooferErrorDialog(
                    error = state.error,
                    onConfirm = onDismiss,
                    onDismiss = onDismiss
                )
            }

            is LocationSpooferDialogState.EditPlace -> {
                LocationSpooferEditPlaceDialog(
                    place = state.place,
                    onConfirm = onConfirmEditPlace,
                    onDismiss = onDismiss
                )
            }

            is LocationSpooferDialogState.EditRoute -> {
                LocationSpooferEditRouteDialog(
                    route = state.route,
                    onConfirm = onConfirmEditRoute,
                    onDismiss = onDismiss
                )
            }
        }
    }
}