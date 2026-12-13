package com.himma.app.features.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.WeightUnit

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BodyWeightTabContent(
    state: AnalyticsUiState,
    unit: WeightUnit,
    unitLabel: String,
    onInputChange: (String) -> Unit,
    onLogWeight: () -> Unit,
    onRangeChange: (Int) -> Unit,
    onDeleteEntry: (String) -> Unit,
) {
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
                        text = stringResource(id = R.string.dialog_confirm_delete),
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

    val recentEntries = remember(state.bodyWeightEntries) {
        state.bodyWeightEntries.asReversed()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "bw_log_card") {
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
        }

        item(key = "bw_trend_card") {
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

                    val points = remember(state.bodyWeightEntries, unit) {
                        state.bodyWeightEntries.map {
                            ChartDataPoint(
                                timestamp = it.recordedAt,
                                displayValue = WeightUnit.toDisplayWeight(it.weightKg, unit),
                            )
                        }
                    }

                    if (points.isEmpty()) {
                        EmptyAnalyticsState(
                            icon = HimmaIcons.Outlined.MonitorWeight,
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
        }

        // Recent Entries List (virtualized via LazyColumn)
        items(items = recentEntries, key = { it.id }) { entry ->
            val display = WeightUnit.toDisplayWeight(entry.weightKg, unit)
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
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
                            imageVector = HimmaIcons.Outlined.DeleteOutline,
                            contentDescription = stringResource(id = R.string.analytics_body_weight_delete_cd),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}
