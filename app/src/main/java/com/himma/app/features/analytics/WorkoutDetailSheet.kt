package com.himma.app.features.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.ExerciseType
import com.himma.app.domain.model.SetType
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WeightUnitMode
import com.himma.app.domain.model.WorkoutMath
import com.himma.app.domain.model.WorkoutSession

@Composable
internal fun WorkoutDetailSheetContent(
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
                        group.exercise.exerciseType == ExerciseType.TIME -> {
                            val sec = set.durationSeconds ?: 0
                            "#${idx + 1}  •  ${WorkoutMath.formatTimer(sec)}"
                        }
                        set.weightUnitMode == WeightUnitMode.STACK_PLATES -> {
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
                        if (set.setType != SetType.NORMAL) {
                            val typeRes = when (set.setType) {
                                SetType.NORMAL -> R.string.set_type_normal
                                SetType.WARMUP -> R.string.set_type_warmup
                                SetType.DROP_SET -> R.string.set_type_drop_set
                                SetType.FAILURE -> R.string.set_type_failure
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
                imageVector = HimmaIcons.Outlined.DeleteOutline,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp),
            )
            Text(stringResource(id = R.string.analytics_delete_workout_action))
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
