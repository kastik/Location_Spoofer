package com.kastik.locationspoofer.ui.components.dialog

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.kastik.locationspoofer.designsystem.components.LocationSpooferDialogImpl


@Composable
internal fun LocationSpooferErrorDialog(
    error: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
){
    LocationSpooferDialogImpl(
        title = { Text("Error") },
        confirmButton = {
            TextButton(
                onClick = onConfirm
            ) {
                Text("Dissmis")
            }
        },
        onDismissRequest = onDismiss
    ) {
        Text(error)
    }
}