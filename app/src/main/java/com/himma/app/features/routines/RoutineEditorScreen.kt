package com.himma.app.features.routines

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himma.app.R
import com.himma.app.core.ui.ExercisePickerBottomSheet
import com.himma.app.domain.model.Exercise
import com.himma.app.domain.model.RoutineExerciseDraft
import com.himma.app.features.exercises.CustomExerciseBottomSheet
import com.himma.app.features.exercises.ExerciseDetailBottomSheet

private const val HEADER_ITEMS_BEFORE_EXERCISES = 1
private val LIST_ITEM_SPACING = 12.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RoutineEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form = state.form
    val lazyListState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current
    val itemSpacingPx = with(LocalDensity.current) { LIST_ITEM_SPACING.toPx() }

    var draggingItemId by remember { mutableStateOf<String?>(null) }
    var draggingOffsetY by remember { mutableFloatStateOf(0f) }
    var inspectingExercise by remember { mutableStateOf<Exercise?>(null) }
    var showCreateCustomExercise by remember { mutableStateOf(false) }
    var customExerciseInitialName by remember { mutableStateOf("") }
    var showDiscardChangesDialog by remember { mutableStateOf(false) }
    var initialSnapshot by remember {
        mutableStateOf<Triple<String, String, List<RoutineExerciseDraft>>?>(null)
    }

    LaunchedEffect(form.isLoading, form.routineId) {
        if (!form.isLoading && initialSnapshot == null) {
            initialSnapshot = Triple(form.title, form.notes, form.exercises)
        }
    }

    val hasUnsavedChanges = initialSnapshot?.let { snap ->
        snap.first != form.title || snap.second != form.notes || snap.third != form.exercises
    } ?: (form.title.isNotBlank() || form.notes.isNotBlank() || form.exercises.isNotEmpty())

    val requestExit = {
        if (hasUnsavedChanges) {
            showDiscardChangesDialog = true
        } else {
            onBackClick()
        }
    }

    androidx.activity.compose.BackHandler(enabled = hasUnsavedChanges) {
        showDiscardChangesDialog = true
    }

    val currentExercises by rememberUpdatedState(form.exercises)
    val onMoveCallback by rememberUpdatedState(viewModel::moveExercise)

    LaunchedEffect(draggingItemId) {
        val activeId = draggingItemId ?: return@LaunchedEffect
        while (draggingItemId == activeId) {
            val layoutInfo = lazyListState.layoutInfo
            val activeItem = layoutInfo.visibleItemsInfo.firstOrNull { it.key == activeId }
            if (activeItem != null) {
                val itemTop = activeItem.offset + draggingOffsetY
                val itemBottom = itemTop + activeItem.size
                val edgeThresholdPx = 120f
                val scrollDelta = when {
                    itemBottom > layoutInfo.viewportEndOffset - edgeThresholdPx -> 18f
                    itemTop < layoutInfo.viewportStartOffset + edgeThresholdPx -> -18f
                    else -> 0f
                }
                if (scrollDelta != 0f) {
                    val consumed = lazyListState.dispatchRawDelta(scrollDelta)
                    if (consumed != 0f) {
                        val swapped = resolveSwapForActiveDrag(
                            lazyListState = lazyListState,
                            exercises = currentExercises,
                            draggingItemId = activeId,
                            currentDeltaY = draggingOffsetY,
                            itemSpacingPx = itemSpacingPx,
                            onMove = onMoveCallback,
                        )
                        if (swapped != null) {
                            draggingOffsetY = swapped
                        }
                    }
                }
            }
            kotlinx.coroutines.delay(16L)
        }
    }

    if (showDiscardChangesDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDiscardChangesDialog = false },
            title = { Text(stringResource(id = R.string.routine_unsaved_title)) },
            text = { Text(stringResource(id = R.string.routine_unsaved_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardChangesDialog = false
                        onBackClick()
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(id = R.string.routine_unsaved_discard),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardChangesDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.exercise_cancel))
                }
            },
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            id = if (form.routineId == null) {
                                R.string.routine_editor_create_title
                            } else {
                                R.string.routine_editor_edit_title
                            },
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = requestExit,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(id = R.string.exercise_detail_back),
                        )
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { viewModel.saveRoutine(onSaved) },
                        enabled = !form.isSaving && !form.isLoading,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(id = R.string.routine_editor_save))
                    }
                },
            )
        },
    ) { innerPadding ->
        if (form.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(LIST_ITEM_SPACING),
            ) {
                item(key = "routine_header") {
                    RoutineHeaderFields(
                        title = form.title,
                        notes = form.notes,
                        titleError = form.titleError,
                        exerciseCount = form.exercises.size,
                        onTitleChange = viewModel::updateTitle,
                        onNotesChange = viewModel::updateNotes,
                        onAddExerciseClick = { viewModel.setPickerOpen(true) },
                        onCreateCustomExerciseClick = {
                            customExerciseInitialName = ""
                            showCreateCustomExercise = true
                        },
                    )
                }

                if (form.exercises.isEmpty()) {
                    item(key = "routine_empty") {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(id = R.string.routine_editor_empty_exercises),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(20.dp),
                            )
                        }
                    }
                } else {
                    itemsIndexed(
                        items = form.exercises,
                        key = { _, item -> item.itemId },
                    ) { _, draft ->
                        val isDragging = draggingItemId == draft.itemId
                        RoutineExerciseEditorCard(
                            draft = draft,
                            language = state.language,
                            isDragging = isDragging,
                            dragTranslationY = if (isDragging) draggingOffsetY else 0f,
                            onDragStart = {
                                draggingItemId = draft.itemId
                                draggingOffsetY = 0f
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            onDragDelta = { deltaY ->
                                val activeId = draggingItemId ?: return@RoutineExerciseEditorCard
                                draggingOffsetY += deltaY
                                val swappedDelta = resolveSwapForActiveDrag(
                                    lazyListState = lazyListState,
                                    exercises = currentExercises,
                                    draggingItemId = activeId,
                                    currentDeltaY = draggingOffsetY,
                                    itemSpacingPx = itemSpacingPx,
                                    onMove = onMoveCallback,
                                )
                                if (swappedDelta != null) {
                                    draggingOffsetY = swappedDelta
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            },
                            onDragEnd = {
                                draggingItemId = null
                                draggingOffsetY = 0f
                            },
                            onRemove = { viewModel.removeExercise(draft.itemId) },
                            onAdjustSets = { delta -> viewModel.adjustSets(draft.itemId, delta) },
                            onAdjustRepsMin = { delta -> viewModel.adjustRepsMin(draft.itemId, delta) },
                            onAdjustRepsMax = { delta -> viewModel.adjustRepsMax(draft.itemId, delta) },
                            onAdjustDuration = { delta -> viewModel.adjustDurationSeconds(draft.itemId, delta) },
                            onAdjustRest = { delta -> viewModel.adjustRestSeconds(draft.itemId, delta) },
                            onWeightUnitModeChange = { mode -> viewModel.updateWeightUnitMode(draft.itemId, mode) },
                            onExerciseClick = { inspectingExercise = draft.exercise },
                        )
                    }
                }
            }
        }
    }

    if (form.isPickerOpen) {
        ExercisePickerBottomSheet(
            exercises = state.pickerExercises,
            language = state.language,
            query = state.pickerFilter.query,
            onQueryChange = viewModel::updatePickerQuery,
            onExerciseSelect = viewModel::toggleExerciseFromPicker,
            onDismiss = { viewModel.setPickerOpen(false) },
            selectedMuscle = state.pickerFilter.selectedMuscle,
            onSelectMuscle = viewModel::selectPickerMuscle,
            selectedEquipment = state.pickerFilter.selectedEquipment,
            onSelectEquipment = viewModel::selectPickerEquipment,
            onClearFilters = viewModel::clearPickerFilters,
            selectedExerciseIds = remember(form.exercises) {
                form.exercises.map { it.exercise.id }.toSet()
            },
            onExerciseThumbnailClick = { inspectingExercise = it },
            onCreateCustomExercise = { initialName ->
                customExerciseInitialName = initialName
                showCreateCustomExercise = true
            },
        )
    }

    inspectingExercise?.let { exercise ->
        ExerciseDetailBottomSheet(
            exercise = exercise,
            language = state.language,
            onDismiss = { inspectingExercise = null },
        )
    }

    if (showCreateCustomExercise) {
        CustomExerciseBottomSheet(
            initialName = customExerciseInitialName,
            onDismiss = {
                showCreateCustomExercise = false
                customExerciseInitialName = ""
            },
            onSaved = { newExerciseId ->
                showCreateCustomExercise = false
                customExerciseInitialName = ""
                viewModel.addCustomExerciseById(newExerciseId)
            },
        )
    }
}

private fun resolveSwapForActiveDrag(
    lazyListState: LazyListState,
    exercises: List<RoutineExerciseDraft>,
    draggingItemId: String,
    currentDeltaY: Float,
    itemSpacingPx: Float,
    onMove: (Int, Int) -> Unit,
): Float? {
    val visibleItems = lazyListState.layoutInfo.visibleItemsInfo
    val currentVisible = visibleItems.firstOrNull { it.key == draggingItemId } ?: return null
    val currentIndex = exercises.indexOfFirst { it.itemId == draggingItemId }
    if (currentIndex < 0) return null

    val draggedCenterY = currentVisible.offset + currentVisible.size / 2f + currentDeltaY

    val candidates = visibleItems.filter { candidate ->
        val candidateExIndex = candidate.index - HEADER_ITEMS_BEFORE_EXERCISES
        candidate.key != draggingItemId &&
            candidateExIndex in exercises.indices &&
            if (currentDeltaY > 0f) {
                candidate.index > currentVisible.index &&
                    draggedCenterY > (candidate.offset + candidate.size / 2f)
            } else {
                candidate.index < currentVisible.index &&
                    draggedCenterY < (candidate.offset + candidate.size / 2f)
            }
    }
    val targetNeighbor = if (currentDeltaY > 0f) {
        candidates.firstOrNull()
    } else {
        candidates.lastOrNull()
    } ?: return null

    val targetIndex = targetNeighbor.index - HEADER_ITEMS_BEFORE_EXERCISES
    if (targetIndex !in exercises.indices) return null

    onMove(currentIndex, targetIndex)
    return if (targetNeighbor.index > currentVisible.index) {
        currentDeltaY - (targetNeighbor.size + itemSpacingPx)
    } else {
        currentDeltaY + (targetNeighbor.size + itemSpacingPx)
    }
}
