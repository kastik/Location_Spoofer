package com.kastik.locationspoofer.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kastik.locationspoofer.designsystem.theme.LocationSpooferTheme
import com.kastik.locationspoofer.domain.model.Theme
import com.kastik.locationspoofer.settings.R


@Composable
fun SettingsScreen() {
    val viewModel = hiltViewModel<SettingsScreenViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreenContent(
        theme = uiState.userPreferences.theme,
        statusBarSavedRoutesEnabled = uiState.userPreferences.enableStatusBarSavedRoutes,
        onThemeChange = viewModel::onThemeChange,
        onStatusBarSavedChange = viewModel::onStatusBarSavedChange,
    )

}

@Composable
fun SettingsScreenContent(
    theme: Theme,
    statusBarSavedRoutesEnabled: Boolean,
    onThemeChange: (Theme) -> Unit,
    onStatusBarSavedChange: (Boolean) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier.padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SettingsSwitchItem(
                title = stringResource(R.string.enable_search_bar_items),
                checked = statusBarSavedRoutesEnabled,
                onCheckedChange = onStatusBarSavedChange
            )
            SettingsDropDownMenu(
                title = stringResource(R.string.theme_title),
                selected = theme,
                options = listOf(
                    Theme.SYSTEM to stringResource(R.string.theme_system),
                    Theme.DARK to stringResource(R.string.theme_dark),
                    Theme.LIGHT to stringResource(R.string.theme_light)
                ),
                onSelectedChange = { newMode -> onThemeChange(newMode) }
            )
        }
    }
}

@Composable
fun SettingsSwitchItem(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SettingsDropDownMenu(
    title: String,
    selected: T,
    options: List<Pair<T, String>>,
    onSelectedChange: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ListItem(
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        trailingContent = {
            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        options.first { it.first == selected }.second,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    options.forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                expanded = false
                                onSelectedChange(value)
                            }
                        )
                    }
                }
            }
        }
    )
}


@Preview
@Composable
fun SettingsScreenPreview() {
    LocationSpooferTheme {
        SettingsScreenContent(
            statusBarSavedRoutesEnabled = false,
            theme = Theme.SYSTEM,
            onStatusBarSavedChange = {},
            onThemeChange = {},
        )
    }
}
