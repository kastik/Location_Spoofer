package com.kastik.locationspoofer.ui.components.dialog

import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import com.kastik.locationspoofer.designsystem.components.LocationSpooferDialogImpl
import com.kastik.locationspoofer.domain.model.Location

@Composable
internal fun LocationSpooferSavePlaceDialog(
    modifier: Modifier = Modifier,
    initialName: String = "",
    point: Location,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(TextFieldValue(initialName)) }

    LocationSpooferDialogImpl(
        modifier = modifier,
        title = { Text("Saving Place") },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(name.text)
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
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}


@Composable
internal fun LocationSpooferSaveRouteDialog(
    modifier: Modifier = Modifier,
    initialOriginName: String = "",
    initialDestinationName: String = "",
    points: List<Location>,
    polyline: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var origin by remember { mutableStateOf(TextFieldValue(initialOriginName)) }
    var destination by remember { mutableStateOf(TextFieldValue(initialDestinationName)) }

    LocationSpooferDialogImpl(
        modifier = modifier,
        title = {
            Text(
                text = "Saving Route",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(origin.text, destination.text)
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
        }
    ) {
        Column() {
            OutlinedTextField(
                value = origin,
                onValueChange = { origin = it },
                label = { Text("Origin") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Destination") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
