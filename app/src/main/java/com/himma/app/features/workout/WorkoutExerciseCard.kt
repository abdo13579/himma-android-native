package com.himma.app.features.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.PreviousSetHint
import com.himma.app.domain.model.SetType
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WeightUnitMode
import com.himma.app.domain.model.WorkoutExerciseGroup
import com.himma.app.domain.model.WorkoutSet
import com.himma.app.features.exercises.icon

@Composable
internal fun WorkoutExerciseCard(
    group: WorkoutExerciseGroup,
    language: AppLanguage,
    weightUnit: WeightUnit,
    unitLabel: String,
    previousHints: Map<Pair<String, Int>, PreviousSetHint>,
    onWeightChange: (WorkoutSet, String) -> Unit,
    onRepsChange: (WorkoutSet, String) -> Unit,
    onDurationChange: (WorkoutSet, Int?) -> Unit,
    onSetTypeChange: (WorkoutSet, SetType) -> Unit,
    onRpeChange: (WorkoutSet, Double?) -> Unit = { _, _ -> },
    onToggleComplete: (WorkoutSet) -> Unit,
    onWeightUnitModeChange: (WeightUnitMode) -> Unit = {},
    onRemoveSet: (WorkoutSet) -> Unit,
    onAddSet: () -> Unit,
    onRemoveExercise: () -> Unit,
) {
    val context = LocalContext.current
    val thumbUri = group.exercise.frameAssetUri(0)

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (thumbUri != null) {
                                Color(0xFF0A110E)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (thumbUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(thumbUri)
                                .crossfade(false)
                                .build(),
                            contentDescription = group.exercise.primaryDisplayName(language),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp),
                        )
                    } else {
                        Icon(
                            imageVector = group.exercise.equipment.icon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = group.exercise.primaryDisplayName(language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(id = R.string.seconds_short, group.restSeconds),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (group.exercise.supportsStackPlates) {
                            val isPlates = group.sets.firstOrNull()?.weightUnitMode == WeightUnitMode.STACK_PLATES
                            Box(
                                modifier = Modifier
                                    .widthIn(min = 48.dp)
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        val nextMode = if (isPlates) WeightUnitMode.WEIGHT else WeightUnitMode.STACK_PLATES
                                        onWeightUnitModeChange(nextMode)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = if (isPlates) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                ) {
                                    Text(
                                        text = if (isPlates) {
                                            stringResource(id = R.string.weight_mode_plates)
                                        } else {
                                            stringResource(id = R.string.weight_mode_weight)
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isPlates) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onRemoveExercise,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = HimmaIcons.Rounded.DeleteOutline,
                        contentDescription = stringResource(id = R.string.workout_remove_exercise),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            group.sets.forEach { set ->
                key(set.id) {
                    val prevHint = previousHints[set.exerciseId to set.setIndex]
                    WorkoutSetRow(
                        set = set,
                        exerciseType = group.exercise.exerciseType,
                        weightUnit = weightUnit,
                        unitLabel = unitLabel,
                        previousHint = prevHint,
                        canRemove = true,
                        onWeightChange = { onWeightChange(set, it) },
                        onRepsChange = { onRepsChange(set, it) },
                        onDurationChange = { onDurationChange(set, it) },
                        onSetTypeChange = { onSetTypeChange(set, it) },
                        onRpeChange = { onRpeChange(set, it) },
                        onToggleComplete = { onToggleComplete(set) },
                        onRemoveSet = {
                            if (group.sets.size > 1) {
                                onRemoveSet(set)
                            } else {
                                onRemoveExercise()
                            }
                        },
                    )
                }
            }

            OutlinedButton(
                onClick = onAddSet,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(id = R.string.workout_add_set))
            }
        }
    }
}
