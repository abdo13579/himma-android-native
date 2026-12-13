package com.himma.app.features.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.himma.app.core.database.AnalyticsRepository
import com.himma.app.core.database.ExerciseRepository
import com.himma.app.core.database.UserProfileRepository
import com.himma.app.core.datastore.UserPreferences
import com.himma.app.core.datastore.UserPreferencesRepository
import com.himma.app.domain.model.BodyWeightEntry
import com.himma.app.domain.model.Exercise
import com.himma.app.domain.model.MuscleVolumeDistribution
import com.himma.app.domain.model.PersonalRecord
import com.himma.app.domain.model.ProgressionPoint
import com.himma.app.domain.model.ProgressiveInsight
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WorkoutHistorySummary
import com.himma.app.domain.model.WorkoutSession
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AnalyticsTab {
    HISTORY,
    PR_LEDGER,
    PROGRESSION,
    BODY_WEIGHT,
}

enum class ProgressionChartMode {
    ESTIMATED_1RM,
    MAX_WEIGHT,
}

data class AnalyticsUiState(
    val selectedTab: AnalyticsTab = AnalyticsTab.HISTORY,
    val preferences: UserPreferences = UserPreferences(),
    val workoutHistory: List<WorkoutHistorySummary> = emptyList(),
    val personalRecords: List<PersonalRecord> = emptyList(),
    val muscleDistributions: List<MuscleVolumeDistribution> = emptyList(),
    val insights: List<ProgressiveInsight> = emptyList(),
    val allExercises: List<Exercise> = emptyList(),
    val selectedExercise: Exercise? = null,
    val progressionMode: ProgressionChartMode = ProgressionChartMode.ESTIMATED_1RM,
    val progressionPoints: List<ProgressionPoint> = emptyList(),
    val bodyWeightDays: Int = 30,
    val bodyWeightEntries: List<BodyWeightEntry> = emptyList(),
    val latestBodyWeightKg: Double? = null,
    val bodyWeightInput: String = "",
    val bodyWeightError: Boolean = false,
    val selectedWorkoutDetail: WorkoutSession? = null,
)

sealed interface AnalyticsEvent {
    data object BodyWeightLogged : AnalyticsEvent
    data object BodyWeightDeleted : AnalyticsEvent
    data object WorkoutDeleted : AnalyticsEvent
}

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository,
    exerciseRepository: ExerciseRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val profileRepository: UserProfileRepository,
) : ViewModel() {

    private data class SelectionState(
        val tab: AnalyticsTab = AnalyticsTab.HISTORY,
        val selectedExerciseId: String? = null,
        val progressionMode: ProgressionChartMode = ProgressionChartMode.ESTIMATED_1RM,
        val bodyWeightDays: Int = 30,
        val selectedWorkoutId: String? = null,
        val bodyWeightInput: String = "",
        val bodyWeightError: Boolean = false,
    )

    private val selection = MutableStateFlow(SelectionState())
    private val _events = MutableSharedFlow<AnalyticsEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<AnalyticsEvent> = _events.asSharedFlow()

    private val sharedSharing = SharingStarted.WhileSubscribed(5_000)

    private val preferencesFlow = preferencesRepository.preferences
        .shareIn(viewModelScope, sharedSharing, replay = 1)
    private val allExercisesFlow = exerciseRepository.observeExercises(
        query = "",
        muscleFilter = null,
        equipmentFilter = null,
    ).shareIn(viewModelScope, sharedSharing, replay = 1)
    private val personalRecordsFlow = analyticsRepository.observeAllPersonalRecords()
        .shareIn(viewModelScope, sharedSharing, replay = 1)
    private val historyFlow = analyticsRepository.observeWorkoutHistory()
        .shareIn(viewModelScope, sharedSharing, replay = 1)
    private val muscleDistFlow = analyticsRepository.observeMuscleVolumeDistribution(days = 7)
        .shareIn(viewModelScope, sharedSharing, replay = 1)

    private val insightsFlow: Flow<List<ProgressiveInsight>> = combine(
        muscleDistFlow,
        personalRecordsFlow,
        historyFlow.map { it.isNotEmpty() }.distinctUntilChanged(),
        preferencesFlow.map { it.weightUnit }.distinctUntilChanged(),
    ) { dists, prs, hasHistory, unit ->
        analyticsRepository.computeInsights(
            distributions = dists,
            recentPrs = prs,
            hasHistory = hasHistory,
            weightUnit = unit,
        )
    }

    private val activeExerciseIdFlow: Flow<String?> = combine(
        selection.map { it.selectedExerciseId }.distinctUntilChanged(),
        personalRecordsFlow,
        allExercisesFlow,
    ) { selectedId, prs, exercises ->
        selectedId
            ?: prs.firstOrNull()?.exerciseId
            ?: exercises.firstOrNull()?.id
    }.distinctUntilChanged().shareIn(viewModelScope, sharedSharing, replay = 1)

    private val progressionPointsFlow: Flow<List<ProgressionPoint>> = combine(
        activeExerciseIdFlow,
        selection.map { it.progressionMode }.distinctUntilChanged(),
    ) { exId, mode ->
        exId to mode
    }.distinctUntilChanged().flatMapLatest { (exId, mode) ->
        if (exId == null) {
            flowOf(emptyList())
        } else {
            when (mode) {
                ProgressionChartMode.ESTIMATED_1RM -> analyticsRepository.observeExercise1RmProgression(exId)
                ProgressionChartMode.MAX_WEIGHT -> analyticsRepository.observeExerciseWeightProgression(exId)
            }
        }
    }

    private val allBodyWeightsFlow: Flow<List<BodyWeightEntry>> =
        analyticsRepository.observeBodyWeightTrend(days = 0)

    private val selectedWorkoutDetailFlow: Flow<WorkoutSession?> = selection
        .map { it.selectedWorkoutId }
        .distinctUntilChanged()
        .flatMapLatest { wId ->
            if (wId == null) flowOf(null) else analyticsRepository.observeWorkoutDetail(wId)
        }

    val uiState: StateFlow<AnalyticsUiState> = combine(
        selection,
        preferencesFlow,
        historyFlow,
        personalRecordsFlow,
        muscleDistFlow,
        insightsFlow,
        allExercisesFlow,
        activeExerciseIdFlow,
        progressionPointsFlow,
        allBodyWeightsFlow,
        selectedWorkoutDetailFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val sel = values[0] as SelectionState
        val prefs = values[1] as UserPreferences
        val history = values[2] as List<WorkoutHistorySummary>
        val prs = values[3] as List<PersonalRecord>
        val dist = values[4] as List<MuscleVolumeDistribution>
        val insights = values[5] as List<ProgressiveInsight>
        val exercises = values[6] as List<Exercise>
        val resolvedExId = values[7] as String?
        val progression = values[8] as List<ProgressionPoint>
        val allBodyWeights = values[9] as List<BodyWeightEntry>
        val detail = values[10] as WorkoutSession?

        val latestWeightKg = allBodyWeights.maxByOrNull { it.recordedAt }?.weightKg
        val filteredBodyWeights = if (sel.bodyWeightDays <= 0) {
            allBodyWeights
        } else {
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(sel.bodyWeightDays.toLong())
            allBodyWeights.filter { it.recordedAt >= cutoff }
        }

        val selectedEx = exercises.firstOrNull { it.id == resolvedExId }

        AnalyticsUiState(
            selectedTab = sel.tab,
            preferences = prefs,
            workoutHistory = history,
            personalRecords = prs,
            muscleDistributions = dist,
            insights = insights,
            allExercises = exercises,
            selectedExercise = selectedEx,
            progressionMode = sel.progressionMode,
            progressionPoints = progression,
            bodyWeightDays = sel.bodyWeightDays,
            bodyWeightEntries = filteredBodyWeights,
            latestBodyWeightKg = latestWeightKg,
            bodyWeightInput = sel.bodyWeightInput,
            bodyWeightError = sel.bodyWeightError,
            selectedWorkoutDetail = detail,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState(),
    )

    fun selectTab(tab: AnalyticsTab) {
        selection.update { it.copy(tab = tab) }
    }

    fun selectExerciseForProgression(exerciseId: String) {
        selection.update {
            it.copy(
                selectedExerciseId = exerciseId,
                tab = AnalyticsTab.PROGRESSION,
            )
        }
    }

    fun setProgressionMode(mode: ProgressionChartMode) {
        selection.update { it.copy(progressionMode = mode) }
    }

    fun setBodyWeightDays(days: Int) {
        selection.update { it.copy(bodyWeightDays = days) }
    }

    fun updateBodyWeightInput(input: String) {
        selection.update { it.copy(bodyWeightInput = input, bodyWeightError = false) }
    }

    fun logBodyWeight() {
        val input = selection.value.bodyWeightInput
        val parsed = WeightUnit.parseOptionalPositiveWeight(input)
        val value = parsed.getOrNull()
        if (parsed.isFailure || value == null || value <= 0.0) {
            selection.update { it.copy(bodyWeightError = true) }
            return
        }

        viewModelScope.launch {
            val unit = preferencesRepository.preferences.first().weightUnit
            val weightKg = WeightUnit.toStorageKg(value, unit)
            analyticsRepository.logBodyWeight(weightKg)
            val currentName = profileRepository.profile.first()?.displayName.orEmpty()
            profileRepository.saveProfile(displayName = currentName, bodyWeightKg = weightKg)
            selection.update { it.copy(bodyWeightInput = "", bodyWeightError = false) }
            _events.emit(AnalyticsEvent.BodyWeightLogged)
        }
    }

    fun deleteBodyWeight(id: String) {
        viewModelScope.launch {
            analyticsRepository.deleteBodyWeight(id)
            val latestKg = analyticsRepository.getLatestBodyWeightKg()
            val currentName = profileRepository.profile.first()?.displayName.orEmpty()
            profileRepository.saveProfile(displayName = currentName, bodyWeightKg = latestKg)
            _events.emit(AnalyticsEvent.BodyWeightDeleted)
        }
    }

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            analyticsRepository.deleteWorkout(workoutId)
            if (selection.value.selectedWorkoutId == workoutId) {
                closeWorkoutDetail()
            }
            _events.emit(AnalyticsEvent.WorkoutDeleted)
        }
    }

    fun openWorkoutDetail(workoutId: String) {
        selection.update { it.copy(selectedWorkoutId = workoutId) }
    }

    fun closeWorkoutDetail() {
        selection.update { it.copy(selectedWorkoutId = null) }
    }
}
