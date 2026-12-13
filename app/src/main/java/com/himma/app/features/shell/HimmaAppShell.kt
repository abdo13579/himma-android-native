package com.himma.app.features.shell

import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.himma.app.R
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WorkoutMath
import com.himma.app.features.ai.AiAssistantScreen
import com.himma.app.features.analytics.AnalyticsScreen
import com.himma.app.features.exercises.CustomExerciseScreen
import com.himma.app.features.exercises.ExerciseDetailScreen
import com.himma.app.features.exercises.ExerciseLibraryScreen
import com.himma.app.features.onboarding.OnboardingScreen
import com.himma.app.features.routines.RoutineEditorScreen
import com.himma.app.features.routines.RoutinesScreen
import com.himma.app.features.settings.SettingsScreen
import com.himma.app.features.workout.ActiveWorkoutScreen
import com.himma.app.features.workout.WorkoutLauncherViewModel
import kotlinx.coroutines.launch

private object ExerciseRoutes {
    const val DETAIL = "exercise_detail/{exerciseId}"
    const val CUSTOM_FORM = "custom_exercise?exerciseId={exerciseId}"

    fun detail(exerciseId: String): String = "exercise_detail/${Uri.encode(exerciseId)}"
    fun createCustom(): String = "custom_exercise"
    fun editCustom(exerciseId: String): String = "custom_exercise?exerciseId=${Uri.encode(exerciseId)}"
}

private object RoutineRoutes {
    const val EDITOR = "routine_editor?routineId={routineId}"

    fun create(): String = "routine_editor"
    fun edit(routineId: String): String = "routine_editor?routineId=${Uri.encode(routineId)}"
}

private object WorkoutRoutes {
    const val ACTIVE = "active_workout/{workoutId}"

    fun active(workoutId: String): String = "active_workout/${Uri.encode(workoutId)}"
}

private val TopLevelRoutes = setOf(
    HimmaDestination.TODAY.route,
    HimmaDestination.ROUTINES.route,
    HimmaDestination.EXERCISES.route,
    HimmaDestination.ANALYTICS.route,
    HimmaDestination.AI.route,
    HimmaDestination.SETTINGS.route,
)

@Composable
fun HimmaRootNavHost(
    onboardingCompleted: Boolean,
    animationsEnabled: Boolean = false,
    openActiveWorkoutSignal: Int = 0,
    onActiveWorkoutIntentHandled: () -> Unit = {},
) {
    CompositionLocalProvider(LocalAnimationsEnabled provides animationsEnabled) {
        Crossfade(
            targetState = onboardingCompleted,
            animationSpec = if (animationsEnabled) tween(durationMillis = 250) else snap(),
            label = "RootOnboardingTransition",
        ) { isCompleted ->
            if (!isCompleted) {
                OnboardingScreen()
            } else {
                HimmaAppShell(
                    animationsEnabled = animationsEnabled,
                    openActiveWorkoutSignal = openActiveWorkoutSignal,
                    onActiveWorkoutIntentHandled = onActiveWorkoutIntentHandled,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HimmaAppShell(
    animationsEnabled: Boolean = false,
    openActiveWorkoutSignal: Int = 0,
    onActiveWorkoutIntentHandled: () -> Unit = {},
    workoutLauncherViewModel: WorkoutLauncherViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    val activeDraft by workoutLauncherViewModel.activeDraft.collectAsStateWithLifecycle()
    val pendingConflict by workoutLauncherViewModel.pendingConflict.collectAsStateWithLifecycle()
    val preferredUnit by workoutLauncherViewModel.weightUnit.collectAsStateWithLifecycle()

    LaunchedEffect(openActiveWorkoutSignal, activeDraft?.id) {
        val draftId = activeDraft?.id
        if (openActiveWorkoutSignal > 0 && draftId != null) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != WorkoutRoutes.ACTIVE) {
                navController.navigate(WorkoutRoutes.active(draftId)) {
                    launchSingleTop = true
                }
            }
            onActiveWorkoutIntentHandled()
        }
    }

    val savedExerciseMsg = stringResource(id = R.string.custom_exercise_saved_msg)
    val deletedExerciseMsg = stringResource(id = R.string.custom_exercise_deleted_msg)
    val savedRoutineMsg = stringResource(id = R.string.routine_editor_saved_msg)
    val duplicatedRoutineMsg = stringResource(id = R.string.routines_duplicated_msg)
    val undoLabel = stringResource(id = R.string.routines_undo)
    val freeWorkoutDefaultTitle = stringResource(id = R.string.workout_free_title)

    val activeTab = HimmaDestination.entries.firstOrNull { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }
    val showShellChrome = activeTab != null || currentDestination == null

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (showShellChrome) {
                val topTab = activeTab ?: HimmaDestination.TODAY
                CenterAlignedTopAppBar(
                    title = {
                        if (animationsEnabled) {
                            AnimatedContent(
                                targetState = topTab,
                                transitionSpec = {
                                    (fadeIn(animationSpec = tween(durationMillis = 200, delayMillis = 50, easing = LinearOutSlowInEasing)) +
                                        scaleIn(initialScale = 0.94f, animationSpec = tween(durationMillis = 200, delayMillis = 50, easing = LinearOutSlowInEasing)))
                                        .togetherWith(
                                            fadeOut(animationSpec = tween(durationMillis = 80, easing = FastOutLinearInEasing)) +
                                                scaleOut(targetScale = 0.96f, animationSpec = tween(durationMillis = 80, easing = FastOutLinearInEasing))
                                        )
                                },
                                label = "TopAppBarTitleAnimation",
                            ) { currentTab ->
                                Text(
                                    text = stringResource(id = currentTab.titleRes),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(id = topTab.titleRes),
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                )
            }
        },
        bottomBar = {
            if (showShellChrome) {
                HimmaFloatingNavigationBar(
                    destinations = HimmaDestination.entries,
                    currentDestination = currentDestination,
                    onNavigate = { destination ->
                        if (currentDestination?.hierarchy?.any { it.route == destination.route } == true) {
                            return@HimmaFloatingNavigationBar
                        }
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HimmaDestination.TODAY.route,
            modifier = if (showShellChrome) {
                Modifier
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            } else {
                Modifier
            },
            enterTransition = {
                if (!animationsEnabled) return@NavHost EnterTransition.None
                val target = targetState.destination.route
                val initial = initialState.destination.route
                if (target == WorkoutRoutes.ACTIVE) {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Up,
                        animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
                    ) + fadeIn(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing))
                } else if (initial in TopLevelRoutes && target in TopLevelRoutes) {
                    fadeIn(
                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    )
                } else {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                    ) + fadeIn(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing))
                }
            },
            exitTransition = {
                if (!animationsEnabled) return@NavHost ExitTransition.None
                val target = targetState.destination.route
                val initial = initialState.destination.route
                if (initial == WorkoutRoutes.ACTIVE) {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
                } else if (target == WorkoutRoutes.ACTIVE) {
                    scaleOut(
                        targetScale = 0.94f,
                        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
                } else if (initial in TopLevelRoutes && target in TopLevelRoutes) {
                    fadeOut(
                        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                    )
                } else {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        targetOffset = { it / 4 },
                        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing))
                }
            },
            popEnterTransition = {
                if (!animationsEnabled) return@NavHost EnterTransition.None
                val target = targetState.destination.route
                val initial = initialState.destination.route
                if (initial == WorkoutRoutes.ACTIVE) {
                    scaleIn(
                        initialScale = 0.94f,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    ) + fadeIn(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing))
                } else if (initial in TopLevelRoutes && target in TopLevelRoutes) {
                    fadeIn(
                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    )
                } else {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        initialOffset = { -it / 4 },
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    ) + fadeIn(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing))
                }
            },
            popExitTransition = {
                if (!animationsEnabled) return@NavHost ExitTransition.None
                val target = targetState.destination.route
                val initial = initialState.destination.route
                if (initial == WorkoutRoutes.ACTIVE) {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Down,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
                } else if (initial in TopLevelRoutes && target in TopLevelRoutes) {
                    fadeOut(
                        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                    )
                } else {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                    ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing))
                }
            },
        ) {
            composable(HimmaDestination.TODAY.route) {
                PageContentEntrance(enabled = animationsEnabled) {
                    TodayFoundationScreen(
                        onResumeActiveWorkout = { workoutId ->
                            navController.navigate(WorkoutRoutes.active(workoutId))
                        },
                        onStartFreeWorkout = {
                            workoutLauncherViewModel.requestStartFreeWorkout(freeWorkoutDefaultTitle) { id ->
                                navController.navigate(WorkoutRoutes.active(id))
                            }
                        },
                        onStartRoutine = { routine ->
                            workoutLauncherViewModel.requestStartFromRoutine(routine) { id ->
                                navController.navigate(WorkoutRoutes.active(id))
                            }
                        },
                        onNavigateToSettings = {
                            navController.navigate(HimmaDestination.SETTINGS.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToRoutines = {
                            navController.navigate(HimmaDestination.ROUTINES.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
            composable(HimmaDestination.ROUTINES.route) {
                PageContentEntrance(enabled = animationsEnabled) {
                    RoutinesScreen(
                        onCreateRoutineClick = {
                            navController.navigate(RoutineRoutes.create())
                        },
                        onEditRoutineClick = { routineId ->
                            navController.navigate(RoutineRoutes.edit(routineId))
                        },
                        onStartRoutineClick = { routine ->
                            workoutLauncherViewModel.requestStartFromRoutine(routine) { id ->
                                navController.navigate(WorkoutRoutes.active(id))
                            }
                        },
                        onShowDuplicatedMessage = {
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(duplicatedRoutineMsg)
                            }
                        },
                        onShowDeletedUndo = { routine, onUndo ->
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = context.getString(
                                        R.string.routines_deleted_msg,
                                        routine.title,
                                    ),
                                    actionLabel = undoLabel,
                                    duration = SnackbarDuration.Short,
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    onUndo()
                                }
                            }
                        },
                    )
                }
            }
            composable(HimmaDestination.EXERCISES.route) {
                PageContentEntrance(enabled = animationsEnabled) {
                    ExerciseLibraryScreen(
                        onExerciseClick = { exerciseId ->
                            navController.navigate(ExerciseRoutes.detail(exerciseId))
                        },
                        onCreateCustomClick = {
                            navController.navigate(ExerciseRoutes.createCustom())
                        },
                    )
                }
            }
            composable(HimmaDestination.ANALYTICS.route) {
                PageContentEntrance(enabled = animationsEnabled) {
                    AnalyticsScreen(
                        onShowMessage = { msg ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(msg)
                            }
                        },
                    )
                }
            }
            composable(HimmaDestination.AI.route) {
                PageContentEntrance(enabled = animationsEnabled) {
                    AiAssistantScreen(
                        onOpenSettings = {
                            navController.navigate(HimmaDestination.SETTINGS.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
            composable(HimmaDestination.SETTINGS.route) {
                PageContentEntrance(enabled = animationsEnabled) {
                    SettingsScreen(
                        onShowMessage = { msg ->
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(msg)
                            }
                        },
                    )
                }
            }

            composable(
                route = ExerciseRoutes.DETAIL,
                arguments = listOf(
                    navArgument("exerciseId") { type = NavType.StringType },
                ),
            ) {
                PageContentEntrance(enabled = animationsEnabled, delayMillis = 150) {
                    ExerciseDetailScreen(
                        onBackClick = { navController.popBackStack() },
                        onEditCustomClick = { id ->
                            navController.navigate(ExerciseRoutes.editCustom(id))
                        },
                        onDeleted = {
                            navController.popBackStack()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(deletedExerciseMsg)
                            }
                        },
                    )
                }
            }

            composable(
                route = ExerciseRoutes.CUSTOM_FORM,
                arguments = listOf(
                    navArgument("exerciseId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) {
                PageContentEntrance(enabled = animationsEnabled, delayMillis = 150) {
                    CustomExerciseScreen(
                        onBackClick = { navController.popBackStack() },
                        onSaved = {
                            navController.popBackStack()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(savedExerciseMsg)
                            }
                        },
                    )
                }
            }

            composable(
                route = RoutineRoutes.EDITOR,
                arguments = listOf(
                    navArgument("routineId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) {
                PageContentEntrance(enabled = animationsEnabled, delayMillis = 150) {
                    RoutineEditorScreen(
                        onBackClick = { navController.popBackStack() },
                        onSaved = {
                            navController.popBackStack()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(savedRoutineMsg)
                            }
                        },
                    )
                }
            }

            composable(
                route = WorkoutRoutes.ACTIVE,
                arguments = listOf(
                    navArgument("workoutId") { type = NavType.StringType },
                ),
            ) {
                PageContentEntrance(enabled = animationsEnabled, delayMillis = 150) {
                    ActiveWorkoutScreen(
                        onBackClick = { navController.popBackStack() },
                        onWorkoutFinished = { summary ->
                            navController.popBackStack()
                            val displayVolume = WeightUnit.toDisplayWeight(summary.totalVolumeKg, preferredUnit)
                            val volStr = if (displayVolume % 1.0 == 0.0) {
                                displayVolume.toInt().toString()
                            } else {
                                "%.1f".format(java.util.Locale.US, displayVolume)
                            }
                            val unitStr = context.getString(
                                if (preferredUnit == WeightUnit.KG) R.string.unit_kg else R.string.unit_lbs,
                            )
                            val durStr = WorkoutMath.formatTimer(summary.durationSeconds)
                            val baseMsg = context.getString(R.string.workout_finished_msg, volStr, unitStr, durStr)
                            val finalMsg = if (summary.newPrCount > 0) {
                                "$baseMsg • ${context.getString(R.string.analytics_pr_badge, summary.newPrCount)}"
                            } else {
                                baseMsg
                            }
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(finalMsg)
                            }
                        },
                        onWorkoutDiscarded = {
                            navController.popBackStack()
                        },
                    )
                }
            }
        }
    }

    pendingConflict?.let { conflict ->
        AlertDialog(
            onDismissRequest = workoutLauncherViewModel::dismissConflict,
            title = { Text(stringResource(id = R.string.workout_replace_dialog_title)) },
            text = {
                Text(
                    text = stringResource(
                        id = R.string.workout_replace_dialog_body,
                        conflict.activeDraft.title,
                    ),
                )
            },
            confirmButton = {
                FilledTonalButton(
                    onClick = {
                        workoutLauncherViewModel.resumeConflictingDraft { id ->
                            navController.navigate(WorkoutRoutes.active(id))
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.workout_resume_action))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        workoutLauncherViewModel.discardAndStartPending { id ->
                            navController.navigate(WorkoutRoutes.active(id))
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(id = R.string.workout_start_new_action))
                }
            },
        )
    }
}
