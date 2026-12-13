package com.himma.app.features.analytics

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabPosition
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himma.app.R
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.Exercise
import com.himma.app.domain.model.InsightType
import com.himma.app.domain.model.MuscleGroup
import com.himma.app.domain.model.PersonalRecord
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WorkoutHistorySummary
import com.himma.app.domain.model.WorkoutMath
import com.himma.app.domain.model.WorkoutSession
import com.himma.app.domain.text.ArabicTextNormalizer
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
                    imageVector = Icons.Outlined.DeleteOutline,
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
        ModalBottomSheet(
            onDismissRequest = { showExercisePicker = false },
        ) {
            ExercisePickerSheetContent(
                exercises = state.allExercises,
                isArabic = isArabic,
                onSelect = { exercise ->
                    viewModel.selectExerciseForProgression(exercise.id)
                    showExercisePicker = false
                },
            )
        }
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
                            .height(3.dp)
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
private fun HistoryTabContent(
    history: List<WorkoutHistorySummary>,
    unit: WeightUnit,
    unitLabel: String,
    onWorkoutClick: (String) -> Unit,
    onDeleteWorkoutClick: (WorkoutHistorySummary) -> Unit,
) {
    if (history.isEmpty()) {
        EmptyAnalyticsState(
            icon = Icons.Outlined.History,
            message = stringResource(id = R.string.analytics_history_empty),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(history, key = { it.id }) { workout ->
            ElevatedCard(
                onClick = { onWorkoutClick(workout.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = workout.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatShortDateTime(workout.startTime),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (workout.prCount > 0) {
                                AssistChip(
                                    onClick = { onWorkoutClick(workout.id) },
                                    label = {
                                        Text(
                                            text = stringResource(
                                                id = R.string.analytics_pr_badge,
                                                workout.prCount,
                                            ),
                                            fontWeight = FontWeight.Bold,
                                        )
                                    },
                                )
                            }
                            IconButton(
                                onClick = { onDeleteWorkoutClick(workout) },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(id = R.string.analytics_delete_workout_action),
                                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val displayVol = WeightUnit.toDisplayWeight(workout.totalVolumeKg, unit)
                        Text(
                            text = "${WorkoutMath.formatTimer(workout.durationSeconds)} • $displayVol $unitLabel",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = stringResource(id = R.string.analytics_sets_count, workout.completedSetsCount),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PrLedgerTabContent(
    records: List<PersonalRecord>,
    unit: WeightUnit,
    unitLabel: String,
    isArabic: Boolean,
    onPrClick: (PersonalRecord) -> Unit,
) {
    if (records.isEmpty()) {
        EmptyAnalyticsState(
            icon = Icons.Rounded.EmojiEvents,
            message = stringResource(id = R.string.analytics_prs_empty),
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(records, key = { it.id }) { pr ->
            val name = if (isArabic) {
                pr.exerciseNameAr.ifBlank { pr.exerciseNameEn }
            } else {
                pr.exerciseNameEn.ifBlank { pr.exerciseNameAr }
            }

            ElevatedCard(
                onClick = { onPrClick(pr) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = formatShortDate(pr.achievedAt),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MetricColumn(
                            label = stringResource(id = R.string.analytics_metric_max_weight),
                            value = pr.maxWeightKg?.let {
                                "${WeightUnit.toDisplayWeight(it, unit)} $unitLabel"
                            } ?: "—",
                        )
                        MetricColumn(
                            label = stringResource(id = R.string.analytics_metric_estimated_1rm),
                            value = pr.estimated1rmKg?.let {
                                "${WeightUnit.toDisplayWeight(it, unit)} $unitLabel"
                            } ?: "—",
                        )
                        MetricColumn(
                            label = stringResource(id = R.string.analytics_metric_max_volume),
                            value = pr.maxVolumeSetKg?.let {
                                "${WeightUnit.toDisplayWeight(it, unit)} $unitLabel"
                            } ?: "—",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressionTabContent(
    state: AnalyticsUiState,
    unit: WeightUnit,
    unitLabel: String,
    isArabic: Boolean,
    onPickExercise: () -> Unit,
    onModeChange: (ProgressionChartMode) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Exercise Progression Curve Card
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val exName = state.selectedExercise?.let {
                    if (isArabic) it.nameAr else it.nameEn
                } ?: stringResource(id = R.string.analytics_select_exercise)

                FilledTonalButton(
                    onClick = onPickExercise,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Outlined.FitnessCenter, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = exName,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                }

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    ProgressionChartMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = state.progressionMode == mode,
                            onClick = { onModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = idx,
                                count = ProgressionChartMode.entries.size,
                            ),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            val labelRes = when (mode) {
                                ProgressionChartMode.ESTIMATED_1RM -> R.string.analytics_chart_1rm_mode
                                ProgressionChartMode.MAX_WEIGHT -> R.string.analytics_chart_weight_mode
                            }
                            Text(stringResource(id = labelRes))
                        }
                    }
                }

                val chartPoints = state.progressionPoints.map { pt ->
                    ChartDataPoint(
                        timestamp = pt.timestamp,
                        displayValue = WeightUnit.toDisplayWeight(pt.value, unit),
                    )
                }

                if (chartPoints.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.analytics_history_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                } else {
                    TrendLineChart(
                        points = chartPoints,
                        unitSuffix = unitLabel,
                    )
                }
            }
        }

        // Weekly Muscle Volume Distribution Card
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(id = R.string.analytics_weekly_muscle_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                HorizontalDivider()
                if (state.muscleDistributions.isEmpty()) {
                    Text(
                        text = stringResource(id = R.string.analytics_history_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    MuscleVolumeBarList(
                        distributions = state.muscleDistributions,
                        isArabic = isArabic,
                    )
                }
            }
        }

        // Local Progression & Balance Insights
        if (state.insights.isNotEmpty()) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.analytics_insights_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    HorizontalDivider()
                    state.insights.forEach { insight ->
                        val title = if (isArabic) insight.titleAr else insight.titleEn
                        val desc = if (isArabic) insight.descriptionAr else insight.descriptionEn
                        val tint = when (insight.type) {
                            InsightType.MILESTONE -> MaterialTheme.colorScheme.primary
                            InsightType.MUSCLE_IMBALANCE -> MaterialTheme.colorScheme.tertiary
                            InsightType.PROGRESSIVE_OVERLOAD -> MaterialTheme.colorScheme.secondary
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = tint,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BodyWeightTabContent(
    state: AnalyticsUiState,
    unit: WeightUnit,
    unitLabel: String,
    onInputChange: (String) -> Unit,
    onLogWeight: () -> Unit,
    onRangeChange: (Int) -> Unit,
    onDeleteEntry: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Log Body Weight Card
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                state.latestBodyWeightKg?.let { latestKg ->
                    val display = WeightUnit.toDisplayWeight(latestKg, unit)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(id = R.string.analytics_body_weight_current),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "$display $unitLabel",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                var pendingDeleteEntryId by remember { mutableStateOf<String?>(null) }
                if (pendingDeleteEntryId != null) {
                    val targetId = pendingDeleteEntryId!!
                    AlertDialog(
                        onDismissRequest = { pendingDeleteEntryId = null },
                        title = { Text(stringResource(id = R.string.analytics_body_weight_delete_title)) },
                        text = { Text(stringResource(id = R.string.analytics_body_weight_delete_body)) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    pendingDeleteEntryId = null
                                    onDeleteEntry(targetId)
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = stringResource(id = R.string.analytics_delete_workout_confirm),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = { pendingDeleteEntryId = null },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(id = R.string.exercise_cancel))
                            }
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    OutlinedTextField(
                        value = state.bodyWeightInput,
                        onValueChange = onInputChange,
                        label = {
                            Text("${stringResource(id = R.string.onboarding_body_weight_label)} ($unitLabel)")
                        },
                        isError = state.bodyWeightError,
                        supportingText = if (state.bodyWeightError) {
                            { Text(stringResource(id = R.string.validation_invalid_weight)) }
                        } else {
                            null
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Done,
                        ),
                        modifier = Modifier.weight(1f),
                    )

                    FilledTonalButton(
                        onClick = onLogWeight,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .heightIn(min = 52.dp),
                    ) {
                        Text(stringResource(id = R.string.analytics_log_weight_cta))
                    }
                }
            }
        }

        // Body Weight Trend Chart Card
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val ranges = listOf(
                    7 to R.string.analytics_range_7d,
                    30 to R.string.analytics_range_30d,
                    90 to R.string.analytics_range_90d,
                    0 to R.string.analytics_range_all,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ranges.forEach { (days, resId) ->
                        FilterChip(
                            selected = state.bodyWeightDays == days,
                            onClick = { onRangeChange(days) },
                            label = { Text(stringResource(id = resId)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }

                val points = state.bodyWeightEntries.map {
                    ChartDataPoint(
                        timestamp = it.recordedAt,
                        displayValue = WeightUnit.toDisplayWeight(it.weightKg, unit),
                    )
                }

                if (points.isEmpty()) {
                    EmptyAnalyticsState(
                        icon = Icons.Outlined.MonitorWeight,
                        message = stringResource(id = R.string.analytics_body_weight_empty),
                        compact = true,
                    )
                } else {
                    TrendLineChart(
                        points = points,
                        unitSuffix = unitLabel,
                    )
                }
            }
        }

        // Recent Entries List
        if (state.bodyWeightEntries.isNotEmpty()) {
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.bodyWeightEntries.reversed().forEach { entry ->
                        val display = WeightUnit.toDisplayWeight(entry.weightKg, unit)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "$display $unitLabel",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = formatShortDateTime(entry.recordedAt),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { pendingDeleteEntryId = entry.id },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(id = R.string.analytics_body_weight_delete_cd),
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutDetailSheetContent(
    session: WorkoutSession,
    unit: WeightUnit,
    unitLabel: String,
    isArabic: Boolean,
    onDeleteWorkout: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = session.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        val vol = WeightUnit.toDisplayWeight(session.totalVolumeKg, unit)
        Text(
            text = "${formatShortDateTime(session.startTime)} • ${WorkoutMath.formatTimer(session.durationSeconds)} • $vol $unitLabel",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (session.notes.isNotBlank()) {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = session.notes,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }

        HorizontalDivider()

        session.exercises.forEach { group ->
            val exName = if (isArabic) group.exercise.nameAr else group.exercise.nameEn
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = exName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                group.sets.filter { it.isCompleted }.forEachIndexed { idx, set ->
                    val summaryText = when {
                        group.exercise.exerciseType == com.himma.app.domain.model.ExerciseType.TIME -> {
                            val sec = set.durationSeconds ?: 0
                            "#${idx + 1}  •  ${com.himma.app.domain.model.WorkoutMath.formatTimer(sec)}"
                        }
                        set.weightUnitMode == com.himma.app.domain.model.WeightUnitMode.STACK_PLATES -> {
                            val platesVal = set.weightKg ?: 0.0
                            val platesStr = if (platesVal % 1.0 == 0.0) platesVal.toInt().toString() else platesVal.toString()
                            val r = set.reps?.toString() ?: "0"
                            val platesLabel = stringResource(id = R.string.analytics_plates_suffix, platesStr)
                            "#${idx + 1}  •  $platesLabel × $r"
                        }
                        else -> {
                            val wVal = set.weightKg?.let { WeightUnit.toDisplayWeight(it, unit) } ?: 0.0
                            val w = if (wVal % 1.0 == 0.0) wVal.toInt().toString() else wVal.toString()
                            val r = set.reps?.toString() ?: "0"
                            "#${idx + 1}  •  $w $unitLabel × $r"
                        }
                    }
                    val extras = buildList {
                        if (set.setType != com.himma.app.domain.model.SetType.NORMAL) {
                            val typeRes = when (set.setType) {
                                com.himma.app.domain.model.SetType.NORMAL -> R.string.set_type_normal
                                com.himma.app.domain.model.SetType.WARMUP -> R.string.set_type_warmup
                                com.himma.app.domain.model.SetType.DROP_SET -> R.string.set_type_drop_set
                                com.himma.app.domain.model.SetType.FAILURE -> R.string.set_type_failure
                            }
                            add(stringResource(id = typeRes))
                        }
                        set.rpe?.let { rpeVal ->
                            val rpeStr = if (rpeVal % 1.0 == 0.0) rpeVal.toInt().toString() else rpeVal.toString()
                            add(stringResource(id = R.string.workout_rpe_chip_value, rpeStr))
                        }
                    }.joinToString(" • ")
                    val lineText = if (extras.isNotEmpty()) "$summaryText ($extras)" else summaryText
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = lineText,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (set.isPr) {
                            Text(
                                text = stringResource(id = R.string.workout_pr_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            HorizontalDivider()
        }

        OutlinedButton(
            onClick = { onDeleteWorkout(session.id) },
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error,
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp),
            )
            Text(stringResource(id = R.string.analytics_delete_workout_action))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ExercisePickerSheetContent(
    exercises: List<Exercise>,
    isArabic: Boolean,
    onSelect: (Exercise) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val normalizedQuery = remember(query) { ArabicTextNormalizer.normalize(query) }
    val filtered = remember(exercises, query, normalizedQuery) {
        if (query.isBlank()) {
            exercises
        } else {
            exercises.filter { ex ->
                ex.nameEn.contains(query, ignoreCase = true) ||
                    ex.nameAr.contains(query) ||
                    (normalizedQuery.isNotEmpty() && ArabicTextNormalizer.normalize(ex.nameAr).contains(normalizedQuery))
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(480.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(id = R.string.exercises_search_placeholder)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(filtered, key = { it.id }) { ex ->
                val title = if (isArabic) ex.nameAr else ex.nameEn
                val muscleLabelRes = when (ex.primaryMuscle) {
                    MuscleGroup.CHEST -> R.string.muscle_chest
                    MuscleGroup.BACK -> R.string.muscle_back
                    MuscleGroup.LEGS -> R.string.muscle_legs
                    MuscleGroup.SHOULDERS -> R.string.muscle_shoulders
                    MuscleGroup.ARMS -> R.string.muscle_arms
                    MuscleGroup.CORE -> R.string.muscle_core
                }
                val subtitle = stringResource(id = muscleLabelRes)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable { onSelect(ex) }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun MetricColumn(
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
private fun EmptyAnalyticsState(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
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

private fun formatShortDateTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return "—"
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT))
}

private fun formatShortDate(epochMillis: Long): String {
    if (epochMillis <= 0L) return "—"
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
}
