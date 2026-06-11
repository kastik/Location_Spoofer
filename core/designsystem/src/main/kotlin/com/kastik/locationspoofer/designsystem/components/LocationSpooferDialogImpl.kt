package com.kastik.locationspoofer.designsystem.components

import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun LocationSpooferDialogImpl(
    modifier: Modifier = Modifier,
    title: @Composable () -> Unit,
    confirmButton: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    AlertDialog(
        modifier = modifier,
        title = title,
        text = content,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        onDismissRequest = onDismissRequest,
    )
}