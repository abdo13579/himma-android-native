package com.himma.app.features.workout

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.himma.app.R
import com.himma.app.core.theme.HimmaIcons
import com.himma.app.core.ui.ExercisePickerBottomSheet
import com.himma.app.domain.model.FinishedWorkoutSummary
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WorkoutMath
import com.himma.app.features.shell.LocalAnimationsEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    onBackClick: () -> Unit,
    onWorkoutFinished: (FinishedWorkoutSummary) -> Unit,
    onWorkoutDiscarded: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ActiveWorkoutViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var menuExpanded by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val modeClearedMessage = stringResource(id = R.string.workout_mode_switched_cleared)
    val noSetsFinishHint = stringResource(id = R.string.workout_finish_no_sets_hint)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ActiveWorkoutEvent.ModeSwitchedWeightsCleared -> {
                    snackbarHostState.showSnackbar(modeClearedMessage)
                }
            }
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val unitLabel = when (state.weightUnit) {
        WeightUnit.KG -> stringResource(id = R.string.unit_kg)
        WeightUnit.LBS -> stringResource(id = R.string.unit_lbs)
    }

    val activeSession = state.session
    val elapsedSeconds by produceState(
        initialValue = if (activeSession != null) {
            if (activeSession.isCompleted) {
                activeSession.durationSeconds
            } else {
                WorkoutMath.calculateDurationSeconds(activeSession.startTime, System.currentTimeMillis())
            }
        } else {
            0
        },
        key1 = activeSession?.id,
        key2 = activeSession?.isCompleted,
    ) {
        val session = activeSession ?: return@produceState
        if (session.isCompleted) {
            value = session.durationSeconds
        } else {
            while (true) {
                value = WorkoutMath.calculateDurationSeconds(session.startTime, System.currentTimeMillis())
                delay(1_000L)
            }
        }
    }

    val completedSets = state.session?.completedSetsCount ?: 0
    val totalSets = state.session?.totalSetsCount ?: 0
    val targetProgress = state.session?.progress ?: 0f
    val animationsEnabled = LocalAnimationsEnabled.current
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = if (animationsEnabled) tween(durationMillis = 350) else snap(),
        label = "workoutProgress",
    )
    val progressPercent = (targetProgress * 100).toInt()
    val progressDescription = stringResource(
        id = R.string.workout_progress_desc,
        progressPercent,
        completedSets,
        totalSets,
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.session?.title.orEmpty(),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = WorkoutMath.formatTimer(elapsedSeconds),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (totalSets > 0) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.outline,
                                    )
                                    Text(
                                        text = stringResource(
                                            id = R.string.workout_progress_percent,
                                            progressPercent,
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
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
                            onClick = {
                                if (completedSets == 0) {
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(noSetsFinishHint)
                                    }
                                } else {
                                    showFinishDialog = true
                                }
                            },
                            enabled = state.session != null,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(id = R.string.workout_finish_cta))
                        }
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.size(48.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = stringResource(id = R.string.routines_more_actions),
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(id = R.string.workout_discard_action),
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = HimmaIcons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showDiscardDialog = true
                                    },
                                )
                            }
                        }
                    },
                )
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .semantics {
                            contentDescription = progressDescription
                        },
                )
            }
        },
        bottomBar = {
            if (animationsEnabled) {
                AnimatedVisibility(
                    visible = state.restTimer.isRunning,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                ) {
                    RestTimerFloatingBar(
                        restTimer = state.restTimer,
                        onAdjust = viewModel::adjustRestTimer,
                        onSkip = viewModel::skipRestTimer,
                    )
                }
            } else if (state.restTimer.isRunning) {
                RestTimerFloatingBar(
                    restTimer = state.restTimer,
                    onAdjust = viewModel::adjustRestTimer,
                    onSkip = viewModel::skipRestTimer,
                )
            }
        },
    ) { innerPadding ->
        val session = state.session
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            session == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OutlinedButton(
                        onClick = onBackClick,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(id = R.string.exercise_detail_back))
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding(),
                    contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item(key = "session_notes") {
                        var notesText by remember(session.id) { mutableStateOf(session.notes) }
                        OutlinedTextField(
                            value = notesText,
                            onValueChange = {
                                notesText = it
                                viewModel.updateNotes(it)
                            },
                            label = { Text(stringResource(id = R.string.workout_notes_label)) },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    if (session.exercises.isEmpty()) {
                        item(key = "empty_workout") {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = stringResource(id = R.string.workout_empty_exercises),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(24.dp),
                                )
                            }
                        }
                    } else {
                        items(
                            items = session.exercises,
                            key = { "${it.exercise.id}_${it.exerciseOrder}" },
                        ) { group ->
                            WorkoutExerciseCard(
                                group = group,
                                language = state.language,
                                weightUnit = state.weightUnit,
                                unitLabel = unitLabel,
                                previousHints = state.previousHints,
                                onWeightChange = { set, input ->
                                    viewModel.updateWeightFromInput(set, input)
                                },
                                onRepsChange = { set, input ->
                                    viewModel.updateRepsFromInput(set, input)
                                },
                                onDurationChange = { set, seconds ->
                                    viewModel.updateDurationSeconds(set, seconds)
                                },
                                onSetTypeChange = { set, type ->
                                    viewModel.updateSetType(set, type)
                                },
                                onRpeChange = { set, rpe ->
                                    viewModel.updateRpe(set, rpe)
                                },
                                onToggleComplete = { set ->
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.toggleSetCompleted(
                                        set = set,
                                        exerciseDisplayName = group.exercise.primaryDisplayName(state.language),
                                    )
                                },
                                onWeightUnitModeChange = { mode ->
                                    viewModel.updateExerciseWeightUnitMode(group, mode)
                                },
                                onRemoveSet = { set -> viewModel.removeSet(set.id) },
                                onAddSet = { viewModel.addSet(group) },
                                onRemoveExercise = {
                                    viewModel.removeExercise(group.exercise.id, group.exerciseOrder)
                                },
                            )
                        }
                    }

                    item(key = "add_exercise_cta") {
                        FilledTonalButton(
                            onClick = { viewModel.setPickerOpen(true) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(id = R.string.workout_add_exercise))
                        }
                    }
                }
            }
        }
    }

    if (showFinishDialog && state.session != null) {
        val currentSession = state.session!!
        val allSets = currentSession.exercises.flatMap { it.sets }
        val liveVolumeKg = WorkoutMath.calculateTotalVolumeKg(allSets)
        val displayVolume = WeightUnit.toDisplayWeight(liveVolumeKg, state.weightUnit)

        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            title = { Text(stringResource(id = R.string.workout_finish_title)) },
            text = {
                Text(
                    text = stringResource(
                        id = R.string.workout_finish_body,
                        WorkoutMath.formatTimer(elapsedSeconds),
                        formatCleanNumber(displayVolume),
                        unitLabel,
                        currentSession.completedSetsCount,
                    ),
                )
            },
            confirmButton = {
                FilledTonalButton(
                    onClick = {
                        showFinishDialog = false
                        viewModel.finishWorkout(onWorkoutFinished)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.workout_finish_cta))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showFinishDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.exercise_cancel))
                }
            },
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(id = R.string.workout_discard_title)) },
            text = { Text(stringResource(id = R.string.workout_discard_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.discardWorkout(onWorkoutDiscarded)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.workout_discard_action))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDiscardDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.exercise_cancel))
                }
            },
        )
    }

    if (state.isPickerOpen) {
        ExercisePickerBottomSheet(
            exercises = state.pickerExercises,
            language = state.language,
            query = state.pickerFilter.query,
            onQueryChange = viewModel::updatePickerQuery,
            onExerciseSelect = viewModel::addExerciseFromPicker,
            onDismiss = { viewModel.setPickerOpen(false) },
            title = stringResource(id = R.string.workout_add_exercise),
            selectedMuscle = state.pickerFilter.selectedMuscle,
            onSelectMuscle = viewModel::selectPickerMuscle,
            selectedEquipment = state.pickerFilter.selectedEquipment,
            onSelectEquipment = viewModel::selectPickerEquipment,
            onClearFilters = viewModel::clearPickerFilters,
            selectedExerciseIds = null,
        )
    }
}
