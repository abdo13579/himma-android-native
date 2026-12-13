package com.himma.app.features.analytics

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.core.ui.ExercisePickerBottomSheet
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WorkoutHistorySummary
import com.himma.app.domain.text.ArabicTextNormalizer
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AnalyticsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val isArabic = state.preferences.language == AppLanguage.ARABIC
    val unit = state.preferences.weightUnit
    val unitLabel = when (unit) {
        WeightUnit.KG -> stringResource(id = R.string.unit_kg)
        WeightUnit.LBS -> stringResource(id = R.string.unit_lbs)
    }

    var showExercisePicker by remember { mutableStateOf(false) }
    var workoutPendingDelete by remember { mutableStateOf<WorkoutHistorySummary?>(null) }
    var workoutDetailPendingDeleteId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(viewModel, context) {
        viewModel.events.collect { event ->
            when (event) {
                AnalyticsEvent.BodyWeightLogged -> {
                    onShowMessage(context.getString(R.string.analytics_weight_logged_msg))
                }
                AnalyticsEvent.BodyWeightDeleted -> {
                    onShowMessage(context.getString(R.string.analytics_weight_deleted_msg))
                }
                AnalyticsEvent.WorkoutDeleted -> {
                    onShowMessage(context.getString(R.string.analytics_workout_deleted_msg))
                }
            }
        }
    }

    if (workoutPendingDelete != null || workoutDetailPendingDeleteId != null) {
        val targetId = workoutPendingDelete?.id ?: workoutDetailPendingDeleteId
        AlertDialog(
            onDismissRequest = {
                workoutPendingDelete = null
                workoutDetailPendingDeleteId = null
            },
            icon = {
                Icon(
                    imageVector = HimmaIcons.Outlined.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            title = {
                Text(
                    text = stringResource(id = R.string.analytics_delete_workout_dialog_title),
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(stringResource(id = R.string.analytics_delete_workout_dialog_desc))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (targetId != null) {
                            viewModel.deleteWorkout(targetId)
                        }
                        workoutPendingDelete = null
                        workoutDetailPendingDeleteId = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(
                        text = stringResource(id = R.string.dialog_confirm_delete),
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        workoutPendingDelete = null
                        workoutDetailPendingDeleteId = null
                    },
                ) {
                    Text(stringResource(id = R.string.dialog_cancel))
                }
            },
        )
    }

    state.selectedWorkoutDetail?.let { detailSession ->
        ModalBottomSheet(
            onDismissRequest = viewModel::closeWorkoutDetail,
        ) {
            WorkoutDetailSheetContent(
                session = detailSession,
                unit = unit,
                unitLabel = unitLabel,
                isArabic = isArabic,
                onDeleteWorkout = { workoutDetailPendingDeleteId = it },
            )
        }
    }

    if (showExercisePicker) {
        var pickerQuery by remember { mutableStateOf("") }
        val normalizedQuery = remember(pickerQuery) { ArabicTextNormalizer.normalize(pickerQuery) }
        val filteredExercises = remember(state.allExercises, pickerQuery, normalizedQuery) {
            if (pickerQuery.isBlank()) {
                state.allExercises
            } else {
                state.allExercises.filter { ex ->
                    ex.nameEn.contains(pickerQuery, ignoreCase = true) ||
                        ex.nameAr.contains(pickerQuery) ||
                        (normalizedQuery.isNotEmpty() && ArabicTextNormalizer.normalize(ex.nameAr).contains(normalizedQuery))
                }
            }
        }
        ExercisePickerBottomSheet(
            exercises = filteredExercises,
            language = state.preferences.language,
            query = pickerQuery,
            onQueryChange = { pickerQuery = it },
            onExerciseSelect = { exercise ->
                viewModel.selectExerciseForProgression(exercise.id)
                showExercisePicker = false
            },
            onDismiss = { showExercisePicker = false },
            title = stringResource(id = R.string.analytics_select_exercise),
            onClearFilters = { pickerQuery = "" },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = state.selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            indicator = { tabPositions ->
                if (state.selectedTab.ordinal in tabPositions.indices) {
                    val currentTab = tabPositions[state.selectedTab.ordinal]
                    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                    val contentWidth = if (currentTab.contentWidth > 0.dp) currentTab.contentWidth else (currentTab.width * 0.6f)
                    val wordOffset = ((currentTab.width - contentWidth) / 2).coerceAtLeast(0.dp)

                    val animatedOffset by animateDpAsState(
                        targetValue = currentTab.left + wordOffset,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "tabIndicatorOffset",
                    )
                    val animatedWidth by animateDpAsState(
                        targetValue = contentWidth,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "tabIndicatorWidth",
                    )
                    val primaryColor = MaterialTheme.colorScheme.primary

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                    ) {
                        val widthPx = animatedWidth.toPx()
                        val offsetPx = animatedOffset.toPx()
                        val drawX = if (isRtl) {
                            size.width - offsetPx - widthPx
                        } else {
                            offsetPx
                        }
                        val lineHeightPx = 3.dp.toPx()
                        val lineY = size.height - lineHeightPx
                        drawRoundRect(
                            color = primaryColor,
                            topLeft = Offset(x = drawX, y = lineY),
                            size = Size(width = widthPx, height = lineHeightPx),
                            cornerRadius = CornerRadius(x = 1.5.dp.toPx(), y = 1.5.dp.toPx()),
                        )
                    }
                }
            },
            divider = {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            },
        ) {
            AnalyticsTab.entries.forEach { tab ->
                val labelRes = when (tab) {
                    AnalyticsTab.HISTORY -> R.string.analytics_tab_history
                    AnalyticsTab.PR_LEDGER -> R.string.analytics_tab_prs
                    AnalyticsTab.PROGRESSION -> R.string.analytics_tab_progression
                    AnalyticsTab.BODY_WEIGHT -> R.string.analytics_tab_body_weight
                }
                Tab(
                    selected = state.selectedTab == tab,
                    onClick = { viewModel.selectTab(tab) },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    text = {
                        Text(
                            text = stringResource(id = labelRes),
                            maxLines = 2,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Medium,
                            ),
                        )
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        when (state.selectedTab) {
            AnalyticsTab.HISTORY -> HistoryTabContent(
                history = state.workoutHistory,
                unit = unit,
                unitLabel = unitLabel,
                onWorkoutClick = viewModel::openWorkoutDetail,
                onDeleteWorkoutClick = { workoutPendingDelete = it },
            )

            AnalyticsTab.PR_LEDGER -> PrLedgerTabContent(
                records = state.personalRecords,
                unit = unit,
                unitLabel = unitLabel,
                isArabic = isArabic,
                onPrClick = { pr ->
                    viewModel.selectExerciseForProgression(pr.exerciseId)
                },
            )

            AnalyticsTab.PROGRESSION -> ProgressionTabContent(
                state = state,
                unit = unit,
                unitLabel = unitLabel,
                isArabic = isArabic,
                onPickExercise = { showExercisePicker = true },
                onModeChange = viewModel::setProgressionMode,
            )

            AnalyticsTab.BODY_WEIGHT -> BodyWeightTabContent(
                state = state,
                unit = unit,
                unitLabel = unitLabel,
                onInputChange = viewModel::updateBodyWeightInput,
                onLogWeight = viewModel::logBodyWeight,
                onRangeChange = viewModel::setBodyWeightDays,
                onDeleteEntry = viewModel::deleteBodyWeight,
            )
        }
    }
}

@Composable
internal fun MetricColumn(
    label: String,
    value: String,
) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
internal fun EmptyAnalyticsState(
    icon: ImageVector,
    message: String,
    compact: Boolean = false,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (compact) Modifier.padding(vertical = 24.dp) else Modifier.fillMaxSize().padding(32.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.height(44.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

internal fun formatShortDateTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return "—"
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
}

internal fun formatShortDate(epochMillis: Long): String {
    if (epochMillis <= 0L) return "—"
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
}
