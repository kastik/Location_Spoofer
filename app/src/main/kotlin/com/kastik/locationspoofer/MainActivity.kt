package com.kastik.locationspoofer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocal
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kastik.locationspoofer.designsystem.theme.LocationSpooferTheme
import com.kastik.locationspoofer.domain.model.Theme
import com.kastik.locationspoofer.navigation.LocationSpooferNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {

            val isSystemDark = isSystemInDarkTheme()

            val viewModel = hiltViewModel<MainActivityViewModel>()
            val appState by viewModel.userPreferences.collectAsStateWithLifecycle()

            val useDarkTheme = when (appState.theme) {
                Theme.DARK -> true
                Theme.LIGHT -> false
                Theme.SYSTEM -> isSystemDark
            }

            LocationSpooferTheme(
                darkTheme = useDarkTheme
            ) {
                LocationSpooferNavHost()
            }
        }
    }
}
