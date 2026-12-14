package com.himma.app.features.workout

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.ExerciseType
import com.himma.app.domain.model.PreviousSetHint
import com.himma.app.domain.model.SetType
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WeightUnitMode
import com.himma.app.domain.model.WorkoutMath
import com.himma.app.domain.model.WorkoutSet
import com.himma.app.domain.text.StackPlatesFormatter

@Composable
internal fun WorkoutSetRow(
    set: WorkoutSet,
    exerciseType: ExerciseType = ExerciseType.REPS,
    weightUnit: WeightUnit,
    unitLabel: String,
    previousHint: PreviousSetHint?,
    canRemove: Boolean,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onDurationChange: (Int?) -> Unit,
    onSetTypeChange: (SetType) -> Unit,
    onRpeChange: (Double?) -> Unit = {},
    onToggleComplete: () -> Unit,
    onRemoveSet: () -> Unit,
) {
    var isWeightFocused by remember(set.id) { mutableStateOf(false) }
    var isRepsFocused by remember(set.id) { mutableStateOf(false) }
    var isMinFocused by remember(set.id) { mutableStateOf(false) }
    var isSecFocused by remember(set.id) { mutableStateOf(false) }

    val isStackPlates = set.weightUnitMode == WeightUnitMode.STACK_PLATES
    val formattedExternalWeight = remember(set.weightKg, weightUnit, isStackPlates) {
        if (isStackPlates) {
            set.weightKg?.let { formatCleanNumber(it) }.orEmpty()
        } else {
            set.weightKg?.let { kg ->
                formatCleanNumber(WeightUnit.toDisplayWeight(kg, weightUnit))
            }.orEmpty()
        }
    }
    var weightText by remember(set.id, weightUnit, isStackPlates) { mutableStateOf(formattedExternalWeight) }

    LaunchedEffect(formattedExternalWeight, isWeightFocused) {
        if (!isWeightFocused && weightText != formattedExternalWeight) {
            weightText = formattedExternalWeight
        }
    }

    val formattedExternalReps = set.reps?.toString().orEmpty()
    var repsText by remember(set.id) { mutableStateOf(formattedExternalReps) }

    LaunchedEffect(formattedExternalReps, isRepsFocused) {
        if (!isRepsFocused && repsText != formattedExternalReps) {
            repsText = formattedExternalReps
        }
    }

    val formattedMin = set.durationSeconds?.let { (it / 60).toString() }.orEmpty()
    val formattedSec = set.durationSeconds?.let { (it % 60).toString() }.orEmpty()

    var minText by remember(set.id) { mutableStateOf(formattedMin) }
    var secText by remember(set.id) { mutableStateOf(formattedSec) }

    LaunchedEffect(formattedMin, isMinFocused, isSecFocused) {
        if (!isMinFocused && !isSecFocused && minText != formattedMin) {
            minText = formattedMin
        }
    }
    LaunchedEffect(formattedSec, isMinFocused, isSecFocused) {
        if (!isSecFocused && !isMinFocused && secText != formattedSec) {
            secText = formattedSec
        }
    }

    var typeMenuExpanded by remember(set.id) { mutableStateOf(false) }
    var rpeMenuExpanded by remember(set.id) { mutableStateOf(false) }

    Surface(
        color = if (set.isCompleted) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val prevText = if (exerciseType == ExerciseType.TIME) {
                if (previousHint?.durationSeconds != null) {
                    stringResource(
                        id = R.string.workout_previous_time_hint,
                        WorkoutMath.formatTimer(previousHint.durationSeconds),
                    )
                } else {
                    stringResource(id = R.string.workout_previous_none)
                }
            } else if (previousHint?.weightUnitMode == WeightUnitMode.STACK_PLATES) {
                if (previousHint.weightKg != null || previousHint.reps != null) {
                    val isArabic = LocalLayoutDirection.current == LayoutDirection.Rtl
                    val platesText = StackPlatesFormatter.format(previousHint.weightKg ?: 0.0, isArabic)
                    val prevReps = previousHint.reps?.toString() ?: "0"
                    stringResource(
                        id = R.string.workout_previous_hint,
                        "$platesText × $prevReps",
                    )
                } else {
                    stringResource(id = R.string.workout_previous_none)
                }
            } else {
                if (previousHint?.weightKg != null || previousHint?.reps != null) {
                    val prevWeight = previousHint.weightKg?.let {
                        formatCleanNumber(WeightUnit.toDisplayWeight(it, weightUnit))
                    } ?: "0"
                    val prevReps = previousHint.reps?.toString() ?: "0"
                    stringResource(
                        id = R.string.workout_previous_hint,
                        "$prevWeight $unitLabel × $prevReps",
                    )
                } else {
                    stringResource(id = R.string.workout_previous_none)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "#${set.setIndex + 1}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )

                    if (set.isPr) {
                        Text(
                            text = stringResource(id = R.string.workout_pr_badge),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Box {
                        Box(
                            modifier = Modifier
                                .widthIn(min = 48.dp)
                                .heightIn(min = 48.dp)
                                .clickable { typeMenuExpanded = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = setTypeBadgeContainerColor(set.setType),
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Text(
                                    text = stringResource(id = set.setType.labelRes()),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = setTypeBadgeContentColor(set.setType),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = typeMenuExpanded,
                            onDismissRequest = { typeMenuExpanded = false },
                        ) {
                            SetType.entries.forEach { candidate ->
                                DropdownMenuItem(
                                    text = { Text(stringResource(id = candidate.labelRes())) },
                                    onClick = {
                                        typeMenuExpanded = false
                                        onSetTypeChange(candidate)
                                    },
                                )
                            }
                        }
                    }

                    if (exerciseType != ExerciseType.TIME) {
                        Box {
                            Box(
                                modifier = Modifier
                                    .widthIn(min = 48.dp)
                                    .heightIn(min = 48.dp)
                                    .clickable { rpeMenuExpanded = true },
                                contentAlignment = Alignment.Center,
                            ) {
                                val rpeLabel = set.rpe?.let { rpeValue ->
                                    stringResource(
                                        id = R.string.workout_rpe_chip_value,
                                        formatCleanNumber(rpeValue),
                                    )
                                } ?: stringResource(id = R.string.workout_rpe_chip_empty)
                                Surface(
                                    color = if (set.rpe != null) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f)
                                    },
                                    shape = MaterialTheme.shapes.small,
                                ) {
                                    Text(
                                        text = rpeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (set.rpe != null) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = rpeMenuExpanded,
                                onDismissRequest = { rpeMenuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(id = R.string.workout_rpe_select_title),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    },
                                    enabled = false,
                                    onClick = {},
                                )
                                if (set.rpe != null) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(id = R.string.workout_rpe_clear)) },
                                        onClick = {
                                            rpeMenuExpanded = false
                                            onRpeChange(null)
                                        },
                                    )
                                }
                                listOf(6.0, 6.5, 7.0, 7.5, 8.0, 8.5, 9.0, 9.5, 10.0).forEach { value ->
                                    DropdownMenuItem(
                                        text = { Text("RPE ${formatCleanNumber(value)}") },
                                        onClick = {
                                            rpeMenuExpanded = false
                                            onRpeChange(value)
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (prevText.isNotBlank()) {
                        Text(
                            text = prevText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (canRemove) {
                    IconButton(
                        onClick = onRemoveSet,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = HimmaIcons.Rounded.DeleteOutline,
                            contentDescription = stringResource(id = R.string.workout_remove_set),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (exerciseType == ExerciseType.TIME) {
                    OutlinedTextField(
                        value = minText,
                        onValueChange = {
                            minText = it
                            if (it.isBlank() && secText.isBlank()) {
                                onDurationChange(null)
                            } else {
                                val m = it.trim().toIntOrNull()
                                val s = secText.trim().toIntOrNull()
                                if (m == null && s == null) {
                                    onDurationChange(null)
                                } else {
                                    onDurationChange(((m ?: 0) * 60 + (s ?: 0)).coerceIn(0, 86400))
                                }
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.workout_minutes_label),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { focusState ->
                                isMinFocused = focusState.isFocused
                            },
                    )

                    OutlinedTextField(
                        value = secText,
                        onValueChange = {
                            secText = it
                            if (minText.isBlank() && it.isBlank()) {
                                onDurationChange(null)
                            } else {
                                val m = minText.trim().toIntOrNull()
                                val s = it.trim().toIntOrNull()
                                if (m == null && s == null) {
                                    onDurationChange(null)
                                } else {
                                    onDurationChange(((m ?: 0) * 60 + (s ?: 0)).coerceIn(0, 86400))
                                }
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.workout_seconds_label),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { focusState ->
                                isSecFocused = focusState.isFocused
                            },
                    )
                } else {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = {
                            weightText = it
                            onWeightChange(it)
                        },
                        label = {
                            Text(
                                text = if (isStackPlates) {
                                    stringResource(id = R.string.workout_plates_label)
                                } else {
                                    stringResource(id = R.string.workout_weight_label, unitLabel)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { focusState ->
                                isWeightFocused = focusState.isFocused
                            },
                    )

                    OutlinedTextField(
                        value = repsText,
                        onValueChange = {
                            repsText = it
                            onRepsChange(it)
                        },
                        label = {
                            Text(
                                text = stringResource(id = R.string.workout_reps_label),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.85f)
                            .onFocusChanged { focusState ->
                                isRepsFocused = focusState.isFocused
                            },
                    )
                }

                FilledTonalIconToggleButton(
                    checked = set.isCompleted,
                    onCheckedChange = { onToggleComplete() },
                    colors = IconButtonDefaults.filledTonalIconToggleButtonColors(
                        checkedContainerColor = MaterialTheme.colorScheme.primary,
                        checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.size(52.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(id = R.string.workout_mark_done),
                    )
                }
            }
        }
    }
}

internal fun SetType.labelRes(): Int = when (this) {
    SetType.NORMAL -> R.string.set_type_normal
    SetType.WARMUP -> R.string.set_type_warmup
    SetType.DROP_SET -> R.string.set_type_drop_set
    SetType.FAILURE -> R.string.set_type_failure
}

@Composable
internal fun setTypeBadgeContainerColor(setType: SetType): Color = when (setType) {
    SetType.NORMAL -> MaterialTheme.colorScheme.surfaceContainerHighest
    SetType.WARMUP -> MaterialTheme.colorScheme.tertiaryContainer
    SetType.DROP_SET -> MaterialTheme.colorScheme.secondaryContainer
    SetType.FAILURE -> MaterialTheme.colorScheme.errorContainer
}

@Composable
internal fun setTypeBadgeContentColor(setType: SetType): Color = when (setType) {
    SetType.NORMAL -> MaterialTheme.colorScheme.onSurfaceVariant
    SetType.WARMUP -> MaterialTheme.colorScheme.onTertiaryContainer
    SetType.DROP_SET -> MaterialTheme.colorScheme.onSecondaryContainer
    SetType.FAILURE -> MaterialTheme.colorScheme.onErrorContainer
}

internal fun formatCleanNumber(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        "%.1f".format(java.util.Locale.US, value)
    }
}
