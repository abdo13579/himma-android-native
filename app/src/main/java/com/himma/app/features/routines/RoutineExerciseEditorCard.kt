package com.himma.app.features.routines

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.ExerciseType
import com.himma.app.domain.model.RoutineExercise
import com.himma.app.domain.model.RoutineExerciseDraft
import com.himma.app.domain.model.WeightUnitMode
import com.himma.app.domain.model.WorkoutMath
import com.himma.app.features.exercises.icon
import com.himma.app.features.exercises.labelRes

@Composable
internal fun RoutineExerciseEditorCard(
    draft: RoutineExerciseDraft,
    language: AppLanguage,
    isDragging: Boolean,
    dragTranslationY: Float,
    onDragStart: () -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragEnd: () -> Unit,
    onRemove: () -> Unit,
    onAdjustSets: (Int) -> Unit,
    onAdjustRepsMin: (Int) -> Unit,
    onAdjustRepsMax: (Int) -> Unit,
    onAdjustDuration: (Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onWeightUnitModeChange: (WeightUnitMode) -> Unit,
    onExerciseClick: () -> Unit,
) {
    val context = LocalContext.current
    val thumbUri = draft.exercise.frameAssetUri(0)

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .zIndex(if (isDragging) 1f else 0f)
            .graphicsLayer {
                translationY = dragTranslationY
                if (isDragging) {
                    scaleX = 1.02f
                    scaleY = 1.02f
                }
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .pointerInput(draft.itemId) {
                            detectDragGestures(
                                onDragStart = { onDragStart() },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount.y)
                                },
                                onDragEnd = { onDragEnd() },
                                onDragCancel = { onDragEnd() },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = HimmaIcons.Rounded.DragHandle,
                        contentDescription = stringResource(id = R.string.routine_editor_drag_handle),
                        tint = if (isDragging) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }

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
                        )
                        .clickable { onExerciseClick() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (thumbUri != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(thumbUri)
                                .crossfade(false)
                                .build(),
                            contentDescription = draft.exercise.primaryDisplayName(language),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp),
                        )
                    } else {
                        Icon(
                            imageVector = draft.exercise.equipment.icon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = draft.exercise.primaryDisplayName(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${stringResource(id = draft.exercise.primaryMuscle.labelRes())} • ${
                            stringResource(id = draft.exercise.equipment.labelRes())
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = HimmaIcons.Rounded.DeleteOutline,
                        contentDescription = stringResource(id = R.string.routine_editor_remove_exercise),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            StepperSettingRow(
                label = stringResource(id = R.string.routine_editor_sets_label),
                valueText = draft.targetSets.toString(),
                canDecrease = draft.targetSets > RoutineExercise.MIN_SETS,
                canIncrease = draft.targetSets < RoutineExercise.MAX_SETS,
                onDecrease = { onAdjustSets(-1) },
                onIncrease = { onAdjustSets(1) },
            )

            if (draft.exercise.exerciseType == ExerciseType.TIME) {
                val duration = draft.targetDurationSeconds ?: 60
                StepperSettingRow(
                    label = stringResource(id = R.string.routine_editor_duration_label),
                    valueText = WorkoutMath.formatTimer(duration),
                    canDecrease = duration > RoutineExercise.MIN_DURATION_SECONDS,
                    canIncrease = duration < RoutineExercise.MAX_DURATION_SECONDS,
                    onDecrease = {
                        val next = when {
                            duration > 60 -> ((duration - 1) / 60) * 60
                            duration > 15 -> ((duration - 1) / 15) * 15
                            else -> RoutineExercise.MIN_DURATION_SECONDS
                        }
                        onAdjustDuration(next - duration)
                    },
                    onIncrease = {
                        val next = when {
                            duration < 15 -> 15
                            duration < 60 -> ((duration / 15) + 1) * 15
                            else -> ((duration / 60) + 1) * 60
                        }
                        onAdjustDuration(next - duration)
                    },
                )
            } else {
                StepperSettingRow(
                    label = stringResource(id = R.string.routine_editor_reps_min_label),
                    valueText = draft.targetRepsMin.toString(),
                    canDecrease = draft.targetRepsMin > RoutineExercise.MIN_REPS,
                    canIncrease = draft.targetRepsMin < RoutineExercise.MAX_REPS,
                    onDecrease = { onAdjustRepsMin(-1) },
                    onIncrease = { onAdjustRepsMin(1) },
                )

                StepperSettingRow(
                    label = stringResource(id = R.string.routine_editor_reps_max_label),
                    valueText = draft.targetRepsMax.toString(),
                    canDecrease = draft.targetRepsMax > RoutineExercise.MIN_REPS,
                    canIncrease = draft.targetRepsMax < RoutineExercise.MAX_REPS,
                    onDecrease = { onAdjustRepsMax(-1) },
                    onIncrease = { onAdjustRepsMax(1) },
                )
            }

            StepperSettingRow(
                label = stringResource(id = R.string.routine_editor_rest_label),
                valueText = stringResource(id = R.string.seconds_short, draft.targetRestSeconds),
                canDecrease = draft.targetRestSeconds > RoutineExercise.MIN_REST_SECONDS,
                canIncrease = draft.targetRestSeconds < RoutineExercise.MAX_REST_SECONDS,
                onDecrease = { onAdjustRest(-15) },
                onIncrease = { onAdjustRest(15) },
            )

            if (draft.exercise.supportsStackPlates) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.routine_editor_weight_mode_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp),
                    ) {
                        WeightUnitMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = draft.weightUnitMode == mode,
                                onClick = { onWeightUnitModeChange(mode) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = WeightUnitMode.entries.size),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = when (mode) {
                                        WeightUnitMode.WEIGHT -> stringResource(id = R.string.weight_mode_weight)
                                        WeightUnitMode.STACK_PLATES -> stringResource(id = R.string.weight_mode_plates)
                                    },
                                    style = MaterialTheme.typography.labelMedium,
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
internal fun StepperSettingRow(
    label: String,
    valueText: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalIconButton(
                onClick = onDecrease,
                enabled = canDecrease,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = HimmaIcons.Rounded.Remove,
                    contentDescription = "$label -",
                )
            }

            Text(
                text = valueText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(68.dp),
            )

            FilledTonalIconButton(
                onClick = onIncrease,
                enabled = canIncrease,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "$label +",
                )
            }
        }
    }
}
