package com.himma.app.features.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WorkoutHistorySummary
import com.himma.app.domain.model.WorkoutMath

@Composable
internal fun HistoryTabContent(
    history: List<WorkoutHistorySummary>,
    unit: WeightUnit,
    unitLabel: String,
    onWorkoutClick: (String) -> Unit,
    onDeleteWorkoutClick: (WorkoutHistorySummary) -> Unit,
) {
    if (history.isEmpty()) {
        EmptyAnalyticsState(
            icon = HimmaIcons.Outlined.History,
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
                                    imageVector = HimmaIcons.Outlined.DeleteOutline,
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
