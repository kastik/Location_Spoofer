package com.kastik.locationspoofer.designsystem.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically


val LocationSpooferFabIconAnimation = ContentTransform(
    targetContentEnter = slideInVertically(
        animationSpec = spring(
            stiffness = Spring.StiffnessLow,
            dampingRatio = Spring.DampingRatioHighBouncy
        ),
        initialOffsetY = { -it }),
    initialContentExit = fadeOut(
        animationSpec = tween(100)
    )
)