package com.kastik.locationspoofer.ui.components.dialog

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.kastik.locationspoofer.designsystem.components.LocationSpooferDialogImpl
import com.kastik.locationspoofer.domain.model.Location
import com.kastik.locationspoofer.domain.model.Place
import com.kastik.locationspoofer.domain.model.Route

//TODO These are currently duplicates of SaveDialogs as a more advanced editing feature is planned


@Composable
internal fun LocationSpooferEditPlaceDialog(
    modifier: Modifier = Modifier,
    place: Place,
    onConfirm: (Place, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(place.name) }
    var isError by remember { mutableStateOf(false) }

    LocationSpooferDialogImpl(
        modifier = modifier,
        title = { Text("Editing Place") },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isBlank()) {
                        isError = true
                    } else {
                        onConfirm(place,name)
                    }
                }
            ) {
                Text("Save")
            }

        },
        dismissButton = {
            TextButton(
                onClick = {
                    onDismiss()
                }
            ) {
                Text("Cancel")
            }
        },
        onDismissRequest = {
            onDismiss()
        },
    ) {
        //TODO Map above this
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                isError = false
            },
            isError = isError,
            label = { Text("Name") },
            supportingText = {
                if (isError) {
                    Text(
                        text = "Name cannot be empty",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}


@Composable
internal fun LocationSpooferEditRouteDialog(
    modifier: Modifier = Modifier,
    route: Route,
    onConfirm: (Route, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var originName by remember { mutableStateOf(route.originName) }
    var destinationName by remember { mutableStateOf(route.destinationName) }
    var isOriginError by remember { mutableStateOf(false) }
    var isDestinationError by remember { mutableStateOf(false) }

    LocationSpooferDialogImpl(
        modifier = modifier,
        title = {
            Text(
                text = "Edit Saved Route",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(route, originName, destinationName)
                }
            ) {
                Text("Save")
            }
        },
        onDismissRequest = {
            onDismiss()
        }
    ) {
        //TODO Map above this
        OutlinedTextField(
            value = originName,
            onValueChange = {
                originName = it
                isOriginError = false
            },
            label = { Text("Origin") },
            supportingText = {
                if (isOriginError) {
                    Text(
                        text = "Origin cannot be empty",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = destinationName,
            onValueChange = {
                destinationName = it
                isDestinationError = false
            },
            label = { Text("Destination") },
            supportingText = {
                if (isDestinationError) {
                    Text(
                        text = "Destination cannot be empty",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}