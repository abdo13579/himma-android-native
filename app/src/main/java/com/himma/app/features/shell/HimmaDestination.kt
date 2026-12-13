package com.himma.app.features.shell

import com.himma.app.core.theme.HimmaIcons
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.himma.app.R

enum class HimmaDestination(
    val route: String,
    @StringRes val labelRes: Int,
    @StringRes val titleRes: Int,
    val icon: ImageVector,
) {
    TODAY(
        route = "today",
        labelRes = R.string.nav_today,
        titleRes = R.string.app_name,
        icon = HimmaIcons.Rounded.Today,
    ),
    ROUTINES(
        route = "routines",
        labelRes = R.string.nav_routines,
        titleRes = R.string.routines_title,
        icon = HimmaIcons.Rounded.FitnessCenter,
    ),
    EXERCISES(
        route = "exercises",
        labelRes = R.string.nav_exercises,
        titleRes = R.string.exercises_title,
        icon = HimmaIcons.AutoMirroredRounded.ListAlt,
    ),
    ANALYTICS(
        route = "analytics",
        labelRes = R.string.nav_analytics,
        titleRes = R.string.analytics_title,
        icon = HimmaIcons.Rounded.QueryStats,
    ),
    AI(
        route = "ai",
        labelRes = R.string.nav_ai,
        titleRes = R.string.ai_title,
        icon = HimmaIcons.Rounded.AutoAwesome,
    ),
    SETTINGS(
        route = "settings",
        labelRes = R.string.nav_settings,
        titleRes = R.string.settings_title,
        icon = Icons.Rounded.Settings,
    ),
}
