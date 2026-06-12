package com.kastik.locationspoofer.data.mappers

import com.kastik.locationspoofer.datastore.proto.ThemeProto
import com.kastik.locationspoofer.datastore.proto.UserPreferencesProto
import com.kastik.locationspoofer.domain.model.Theme
import com.kastik.locationspoofer.domain.model.UserPreferences

fun UserPreferencesProto.toUserPreferences() = UserPreferences(
    theme = theme.toTheme(),
    enableStatusBarSavedRoutes = enableStatusBarSavedRoutes,
)

fun ThemeProto.toTheme() = when (this) {
    ThemeProto.SYSTEM -> Theme.SYSTEM
    ThemeProto.DARK -> Theme.DARK
    ThemeProto.LIGHT -> Theme.LIGHT
    ThemeProto.UNRECOGNIZED -> Theme.SYSTEM
}

fun Theme.toThemeProto() = when (this) {
    Theme.LIGHT -> ThemeProto.LIGHT
    Theme.DARK -> ThemeProto.DARK
    Theme.SYSTEM -> ThemeProto.SYSTEM
}
