package com.himma.app.features.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.InsightType
import com.himma.app.domain.model.WeightUnit

@Composable
internal fun ProgressionTabContent(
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
                    Icon(HimmaIcons.Outlined.FitnessCenter, contentDescription = null)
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
                                imageVector = HimmaIcons.Outlined.Lightbulb,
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
