package com.himma.app.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.domain.model.AppLanguage
import com.himma.app.domain.model.EquipmentType
import com.himma.app.domain.model.Exercise
import com.himma.app.domain.model.MuscleGroup
import com.himma.app.features.exercises.icon
import com.himma.app.features.exercises.labelRes

/**
 * Unified exercise picker bottom sheet shared across Routine Editor (multi-select),
 * Active Workout (single-select), and Analytics (single-select).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerBottomSheet(
    exercises: List<Exercise>,
    language: AppLanguage,
    query: String,
    onQueryChange: (String) -> Unit,
    onExerciseSelect: (Exercise) -> Unit,
    onDismiss: () -> Unit,
    title: String = stringResource(id = R.string.routine_picker_title),
    selectedMuscle: MuscleGroup? = null,
    onSelectMuscle: ((MuscleGroup?) -> Unit)? = null,
    selectedEquipment: EquipmentType? = null,
    onSelectEquipment: ((EquipmentType?) -> Unit)? = null,
    onClearFilters: (() -> Unit)? = null,
    selectedExerciseIds: Set<String>? = null,
    onExerciseThumbnailClick: ((Exercise) -> Unit)? = null,
    onCreateCustomExercise: ((String) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val isMultiSelect = selectedExerciseIds != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                if (isMultiSelect) {
                    FilledTonalButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(
                            text = stringResource(
                                id = R.string.routine_picker_done,
                                selectedExerciseIds.size,
                            ),
                        )
                    }
                } else {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(id = R.string.action_close),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(id = R.string.exercises_search_placeholder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = stringResource(id = R.string.exercises_clear_search),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            if (onSelectMuscle != null) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = selectedMuscle == null,
                            onClick = { onSelectMuscle(null) },
                            label = { Text(stringResource(id = R.string.exercises_filter_all)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                    items(MuscleGroup.entries) { muscle ->
                        FilterChip(
                            selected = selectedMuscle == muscle,
                            onClick = { onSelectMuscle(muscle) },
                            label = { Text(stringResource(id = muscle.labelRes())) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }

            if (onSelectEquipment != null) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        FilterChip(
                            selected = selectedEquipment == null,
                            onClick = { onSelectEquipment(null) },
                            label = { Text(stringResource(id = R.string.exercises_filter_all)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                    items(EquipmentType.coreTypes) { equipment ->
                        FilterChip(
                            selected = selectedEquipment == equipment,
                            onClick = { onSelectEquipment(equipment) },
                            label = { Text(stringResource(id = equipment.labelRes())) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }

            if (exercises.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (onCreateCustomExercise != null && query.isNotBlank()) {
                            stringResource(id = R.string.routine_picker_empty_with_custom)
                        } else {
                            stringResource(id = R.string.exercises_empty_title)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                    )
                    if (onCreateCustomExercise != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { onCreateCustomExercise(query) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (query.isNotBlank()) {
                                    stringResource(id = R.string.routine_picker_create_named_custom, query)
                                } else {
                                    stringResource(id = R.string.routine_picker_create_custom)
                                },
                            )
                        }
                    }
                    if (onClearFilters != null && (selectedMuscle != null || selectedEquipment != null || query.isNotEmpty())) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onClearFilters,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(id = R.string.exercises_reset_filters))
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (onCreateCustomExercise != null) {
                        item(key = "create_custom_action_card") {
                            Surface(
                                onClick = { onCreateCustomExercise(query) },
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (query.isNotBlank()) {
                                                stringResource(id = R.string.routine_picker_create_named_custom, query)
                                            } else {
                                                stringResource(id = R.string.routine_picker_create_custom)
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = stringResource(id = R.string.routine_picker_create_custom_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(
                        items = exercises,
                        key = { it.id },
                    ) { exercise ->
                        val isSelected = selectedExerciseIds?.contains(exercise.id) == true
                        val thumbUri = exercise.frameAssetUri(0)
                        Surface(
                            onClick = { onExerciseSelect(exercise) },
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val thumbModifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (thumbUri != null) {
                                            Color(0xFF0A110E)
                                        } else {
                                            MaterialTheme.colorScheme.primaryContainer
                                        },
                                    )
                                    .let { mod ->
                                        if (onExerciseThumbnailClick != null) {
                                            mod.clickable { onExerciseThumbnailClick(exercise) }
                                        } else {
                                            mod
                                        }
                                    }
                                Box(
                                    modifier = thumbModifier,
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (thumbUri != null) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(thumbUri)
                                                .crossfade(false)
                                                .build(),
                                            contentDescription = exercise.primaryDisplayName(language),
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(2.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = exercise.equipment.icon(),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exercise.primaryDisplayName(language),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${stringResource(id = exercise.primaryMuscle.labelRes())} • ${
                                            stringResource(id = exercise.equipment.labelRes())
                                        }",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                if (isMultiSelect) {
                                    Icon(
                                        imageVector = if (isSelected) {
                                            Icons.Rounded.CheckCircle
                                        } else {
                                            HimmaIcons.Rounded.AddCircleOutline
                                        },
                                        contentDescription = if (isSelected) {
                                            stringResource(id = R.string.routine_picker_added)
                                        } else {
                                            stringResource(id = R.string.routine_editor_add_exercise)
                                        },
                                        tint = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(id = R.string.routine_editor_add_exercise),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
