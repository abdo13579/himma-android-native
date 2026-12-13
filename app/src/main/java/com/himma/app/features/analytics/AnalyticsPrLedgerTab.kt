package com.himma.app.features.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import com.himma.app.domain.model.PersonalRecord
import com.himma.app.domain.model.WeightUnit

@Composable
internal fun PrLedgerTabContent(
    records: List<PersonalRecord>,
    unit: WeightUnit,
    unitLabel: String,
    isArabic: Boolean,
    onPrClick: (PersonalRecord) -> Unit,
) {
    if (records.isEmpty()) {
        EmptyAnalyticsState(
            icon = HimmaIcons.Rounded.EmojiEvents,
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
                                imageVector = HimmaIcons.Rounded.EmojiEvents,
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
