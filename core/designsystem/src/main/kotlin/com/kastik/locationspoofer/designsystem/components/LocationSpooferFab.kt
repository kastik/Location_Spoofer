package com.kastik.locationspoofer.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.FloatingActionButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.kastik.locationspoofer.designsystem.theme.LocationSpooferFabIconAnimation


@Composable
fun LocationSpooferFloatingActionButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean = true,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = scaleIn(),
        exit = scaleOut()
    ) {
        FloatingActionButton(
            modifier = modifier,
            onClick = onClick,
        ) {
            icon()
        }
    }
}


@Composable
fun LocationSpooferFloatingActionButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
) {
    FloatingActionButton(
        modifier = modifier,
        onClick = onClick,
    ) {
        icon()
    }
}

@Composable
fun LocationSpooferFloatingActionButton(
    modifier: Modifier = Modifier,
    isVisible: Boolean = true,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    secondaryIcon: @Composable () -> Unit,
    isSecondaryActive: Boolean,
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = scaleIn(),
        exit = scaleOut()
    ) {
        FloatingActionButton(
            modifier = modifier,
            onClick = onClick,
        ) {
            AnimatedContent(
                targetState = isSecondaryActive,
                transitionSpec = { LocationSpooferFabIconAnimation },
                label = "IconTransition"
            ) { targetIcon ->
                if (targetIcon) {
                    icon()
                } else {
                    secondaryIcon()
                }
            }
        }
    }
}