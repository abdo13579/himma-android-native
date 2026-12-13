package com.himma.app.core.database

import androidx.room.withTransaction
import com.himma.app.core.database.dao.AnalyticsDao
import com.himma.app.core.database.dao.ExerciseDao
import com.himma.app.core.database.dao.RoutineDao
import com.himma.app.core.database.dao.WorkoutDao
import com.himma.app.core.database.entity.WorkoutEntity
import com.himma.app.core.database.entity.WorkoutSetEntity
import com.himma.app.domain.model.BrzyckiMath
import com.himma.app.domain.model.Exercise
import com.himma.app.domain.model.ExerciseType
import com.himma.app.domain.model.FinishedWorkoutSummary
import com.himma.app.domain.model.PersonalRecord
import com.himma.app.domain.model.PreviousSetHint
import com.himma.app.domain.model.SetType
import com.himma.app.domain.model.WeightUnitMode
import com.himma.app.domain.model.WorkoutMath
import com.himma.app.domain.model.WorkoutSession
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class SetCompletionResult(
    val isCompleted: Boolean,
    val shouldStartTimer: Boolean,
    val restSeconds: Int,
    val isPr: Boolean = false,
)

interface WorkoutRepository {
    fun observeActiveDraft(): Flow<WorkoutSession?>

    suspend fun getActiveDraftOnce(): WorkoutSession?

    fun observeWorkoutById(workoutId: String): Flow<WorkoutSession?>

    suspend fun startWorkoutFromRoutine(
        routineId: String,
        userDefaultRestSeconds: Int,
    ): String

    suspend fun startFreeWorkout(
        title: String,
    ): String

    suspend fun updateWorkoutNotes(workoutId: String, notes: String)

    suspend fun addExerciseToWorkout(
        workoutId: String,
        exercise: Exercise,
        targetSets: Int,
        restSeconds: Int,
    )

    suspend fun addSetToExercise(
        workoutId: String,
        exerciseId: String,
        exerciseOrder: Int,
        restSeconds: Int,
    )

    suspend fun removeSet(setId: String)

    suspend fun removeExerciseFromWorkout(workoutId: String, exerciseId: String, exerciseOrder: Int)

    suspend fun updateExerciseWeightUnitMode(
        workoutId: String,
        exerciseId: String,
        exerciseOrder: Int,
        mode: com.himma.app.domain.model.WeightUnitMode,
    )

    suspend fun updateSetValues(
        setId: String,
        weightKg: Double?,
        reps: Int?,
        durationSeconds: Int? = null,
        setType: SetType,
        rpe: Double? = null,
    )

    suspend fun toggleSetCompleted(setId: String): SetCompletionResult

    suspend fun getPreviousHintsForExercises(exerciseIds: List<String>): Map<Pair<String, Int>, PreviousSetHint>

    suspend fun finishWorkout(workoutId: String): FinishedWorkoutSummary?

    suspend fun discardWorkout(workoutId: String)
}

@Singleton
class RoomWorkoutRepository @Inject constructor(
    private val database: HimmaDatabase,
    private val workoutDao: WorkoutDao,
    private val routineDao: RoutineDao,
    private val analyticsDao: AnalyticsDao,
    private val exerciseDao: ExerciseDao,
    private val analyticsRepository: AnalyticsRepository,
) : WorkoutRepository {

    override fun observeActiveDraft(): Flow<WorkoutSession?> {
        return workoutDao.observeActiveDraftWorkout().map { it?.toDomain() }
    }

    override suspend fun getActiveDraftOnce(): WorkoutSession? = withContext(Dispatchers.IO) {
        workoutDao.getActiveDraftWorkoutOnce()?.toDomain()
    }

    override fun observeWorkoutById(workoutId: String): Flow<WorkoutSession?> {
        return workoutDao.observeWorkoutById(workoutId).map { it?.toDomain() }
    }

    override suspend fun startWorkoutFromRoutine(
        routineId: String,
        userDefaultRestSeconds: Int,
    ): String = withContext(Dispatchers.IO) {
        val routineRelation = routineDao.getRoutineWithExercisesOnce(routineId)
            ?: return@withContext startFreeWorkout("Workout")
        val routine = routineRelation.toDomain()
        val now = System.currentTimeMillis()
        val workoutId = UUID.randomUUID().toString()

        val workoutEntity = WorkoutEntity(
            id = workoutId,
            routineId = routine.id,
            title = routine.title,
            startTime = now,
            endTime = null,
            durationSeconds = 0,
            totalVolumeKg = 0.0,
            notes = routine.notes,
            isCompleted = false,
        )

        val setEntities = buildList {
            routine.exercises.forEachIndexed { exIndex, routineEx ->
                val resolvedRest = WorkoutMath.resolveRestSeconds(
                    routineRestSeconds = routineEx.targetRestSeconds,
                    exerciseDefaultRestSeconds = routineEx.exercise.defaultRestSeconds,
                    userDefaultRestSeconds = userDefaultRestSeconds,
                )
                val setsCount = routineEx.targetSets.coerceIn(1, 20)
                val initialDuration = if (routineEx.exercise.exerciseType == ExerciseType.TIME) {
                    routineEx.targetDurationSeconds ?: 60
                } else {
                    null
                }
                repeat(setsCount) { setIdx ->
                    add(
                        WorkoutSetEntity(
                            id = UUID.randomUUID().toString(),
                            workoutId = workoutId,
                            exerciseId = routineEx.exercise.id,
                            exerciseOrder = exIndex,
                            setIndex = setIdx,
                            restSeconds = resolvedRest,
                            weightKg = null,
                            reps = null,
                            durationSeconds = initialDuration,
                            rpe = null,
                            setType = SetType.NORMAL.name,
                            isCompleted = false,
                            isPr = false,
                            completedAt = null,
                            weightUnitMode = routineEx.weightUnitMode.name,
                        ),
                    )
                }
            }
        }

        workoutDao.createWorkoutWithSets(workoutEntity, setEntities)
        workoutId
    }

    override suspend fun startFreeWorkout(title: String): String = withContext(Dispatchers.IO) {
        val workoutId = UUID.randomUUID().toString()
        workoutDao.createWorkoutWithSets(
            workout = WorkoutEntity(
                id = workoutId,
                routineId = null,
                title = title.trim(),
                startTime = System.currentTimeMillis(),
                endTime = null,
                durationSeconds = 0,
                totalVolumeKg = 0.0,
                notes = "",
                isCompleted = false,
            ),
            sets = emptyList(),
        )
        workoutId
    }

    override suspend fun updateWorkoutNotes(workoutId: String, notes: String) {
        withContext(Dispatchers.IO) {
            workoutDao.updateNotes(workoutId, notes)
        }
    }

    override suspend fun addExerciseToWorkout(
        workoutId: String,
        exercise: Exercise,
        targetSets: Int,
        restSeconds: Int,
    ) {
        withContext(Dispatchers.IO) {
            val nextOrder = workoutDao.getMaxExerciseOrder(workoutId) + 1
            val duration = if (exercise.exerciseType == ExerciseType.TIME) 60 else null
            val setsCount = if (exercise.exerciseType == ExerciseType.TIME) 1 else targetSets.coerceIn(1, 10)
            val sets = (0 until setsCount).map { setIdx ->
                WorkoutSetEntity(
                    id = UUID.randomUUID().toString(),
                    workoutId = workoutId,
                    exerciseId = exercise.id,
                    exerciseOrder = nextOrder,
                    setIndex = setIdx,
                    restSeconds = restSeconds.coerceIn(15, 600),
                    weightKg = null,
                    reps = null,
                    durationSeconds = duration,
                    rpe = null,
                    setType = SetType.NORMAL.name,
                    isCompleted = false,
                    isPr = false,
                    completedAt = null,
                )
            }
            workoutDao.insertSets(sets)
        }
    }

    override suspend fun addSetToExercise(
        workoutId: String,
        exerciseId: String,
        exerciseOrder: Int,
        restSeconds: Int,
    ) {
        withContext(Dispatchers.IO) {
            val nextSetIdx = workoutDao.getMaxSetIndexForExerciseOrder(workoutId, exerciseId, exerciseOrder) + 1
            val workout = workoutDao.getWorkoutByIdOnce(workoutId)
            val prevSet = workout?.sets
                ?.map { it.set }
                ?.filter { it.exerciseId == exerciseId && it.exerciseOrder == exerciseOrder }
                ?.maxByOrNull { it.setIndex }
            workoutDao.upsertSet(
                WorkoutSetEntity(
                    id = UUID.randomUUID().toString(),
                    workoutId = workoutId,
                    exerciseId = exerciseId,
                    exerciseOrder = exerciseOrder,
                    setIndex = nextSetIdx,
                    restSeconds = restSeconds.coerceIn(15, 600),
                    weightKg = null,
                    reps = null,
                    durationSeconds = prevSet?.durationSeconds,
                    rpe = null,
                    setType = SetType.NORMAL.name,
                    isCompleted = false,
                    isPr = false,
                    completedAt = null,
                    weightUnitMode = prevSet?.weightUnitMode ?: com.himma.app.domain.model.WeightUnitMode.WEIGHT.name,
                ),
            )
        }
    }

    override suspend fun removeSet(setId: String) {
        withContext(Dispatchers.IO) {
            workoutDao.deleteSetAndReindex(setId)
        }
    }

    override suspend fun removeExerciseFromWorkout(
        workoutId: String,
        exerciseId: String,
        exerciseOrder: Int,
    ) {
        withContext(Dispatchers.IO) {
            workoutDao.deleteSetsForExerciseOrder(workoutId, exerciseId, exerciseOrder)
        }
    }

    override suspend fun updateExerciseWeightUnitMode(
        workoutId: String,
        exerciseId: String,
        exerciseOrder: Int,
        mode: com.himma.app.domain.model.WeightUnitMode,
    ) {
        withContext(Dispatchers.IO) {
            workoutDao.updateWeightUnitModeForExerciseOrder(workoutId, exerciseId, exerciseOrder, mode.name)
        }
    }

    override suspend fun updateSetValues(
        setId: String,
        weightKg: Double?,
        reps: Int?,
        durationSeconds: Int?,
        setType: SetType,
        rpe: Double?,
    ) {
        withContext(Dispatchers.IO) {
            val existing = workoutDao.getSetByIdOnce(setId) ?: return@withContext
            val nextIsPr = if (existing.isCompleted) {
                evaluateLivePrForSet(
                    set = existing.copy(
                        weightKg = weightKg,
                        reps = reps,
                        durationSeconds = durationSeconds,
                        setType = setType.name,
                    ),
                )
            } else {
                false
            }
            workoutDao.upsertSet(
                existing.copy(
                    weightKg = weightKg,
                    reps = reps,
                    durationSeconds = durationSeconds,
                    setType = setType.name,
                    rpe = rpe,
                    isPr = nextIsPr,
                ),
            )
        }
    }

    override suspend fun toggleSetCompleted(setId: String): SetCompletionResult =
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val existing = workoutDao.getSetByIdOnce(setId)
                    ?: return@withTransaction SetCompletionResult(false, false, 0)

                val nextCompleted = !existing.isCompleted
                var updatedWeight = existing.weightKg
                var updatedReps = existing.reps
                var updatedDuration = existing.durationSeconds
                val exercise = exerciseDao.getByIdOnce(existing.exerciseId)
                val isTimeBased = exercise?.exerciseType == ExerciseType.TIME.name

                // Auto-fill from previous session's completed set at the same setIndex if blank.
                val needsAutofill = nextCompleted && if (isTimeBased) {
                    updatedDuration == null
                } else {
                    updatedWeight == null || updatedReps == null
                }
                if (needsAutofill) {
                    val previous = workoutDao.getPreviousCompletedSet(
                        exerciseId = existing.exerciseId,
                        setIndex = existing.setIndex,
                    )
                    if (previous != null) {
                        if (isTimeBased) {
                            if (updatedDuration == null) updatedDuration = previous.durationSeconds
                        } else {
                            val sameUnitMode = WeightUnitMode.fromNameOrDefault(previous.weightUnitMode) ==
                                WeightUnitMode.fromNameOrDefault(existing.weightUnitMode)
                            if (updatedWeight == null && sameUnitMode) {
                                updatedWeight = previous.weightKg
                            }
                            if (updatedReps == null) updatedReps = previous.reps
                        }
                    }
                }

                val isLivePr = if (nextCompleted) {
                    evaluateLivePrForSet(
                        set = existing.copy(
                            weightKg = updatedWeight,
                            reps = updatedReps,
                            durationSeconds = updatedDuration,
                        ),
                    )
                } else {
                    false
                }

                workoutDao.upsertSet(
                    existing.copy(
                        weightKg = updatedWeight,
                        reps = updatedReps,
                        durationSeconds = updatedDuration,
                        isCompleted = nextCompleted,
                        isPr = isLivePr,
                        completedAt = if (nextCompleted) System.currentTimeMillis() else null,
                    ),
                )

                SetCompletionResult(
                    isCompleted = nextCompleted,
                    shouldStartTimer = nextCompleted,
                    restSeconds = existing.restSeconds,
                    isPr = isLivePr,
                )
            }
        }

    private suspend fun evaluateLivePrForSet(set: WorkoutSetEntity): Boolean {
        val exercise = exerciseDao.getByIdOnce(set.exerciseId)
        val isTimeBased = exercise?.exerciseType == ExerciseType.TIME.name
        val isStackPlates = WeightUnitMode.fromNameOrDefault(set.weightUnitMode) == WeightUnitMode.STACK_PLATES
        val setType = SetType.fromNameOrDefault(set.setType)
        if (isTimeBased || isStackPlates || setType == SetType.WARMUP) {
            return false
        }
        var baselinePr = analyticsDao.getPersonalRecordForExercise(set.exerciseId)?.let {
            PersonalRecord(
                id = it.id,
                exerciseId = it.exerciseId,
                maxWeightKg = it.maxWeightKg,
                maxVolumeSetKg = it.maxVolumeSetKg,
                estimated1rmKg = it.estimated1rmKg,
                achievedAt = it.achievedAt,
                workoutId = it.workoutId,
            )
        }
        val otherSessionSets = workoutDao.getWorkoutByIdOnce(set.workoutId)
            ?.sets
            ?.map { it.set }
            ?.filter {
                it.id != set.id &&
                    it.exerciseId == set.exerciseId &&
                    it.isCompleted &&
                    SetType.fromNameOrDefault(it.setType) != SetType.WARMUP &&
                    WeightUnitMode.fromNameOrDefault(it.weightUnitMode) != WeightUnitMode.STACK_PLATES &&
                    (it.weightKg ?: 0.0) > 0.0 &&
                    (it.reps ?: 0) > 0
            }
            .orEmpty()
        otherSessionSets.forEach { other ->
            baselinePr = BrzyckiMath.updateRecord(
                existing = baselinePr,
                exerciseId = set.exerciseId,
                weightKg = other.weightKg ?: return@forEach,
                reps = other.reps ?: return@forEach,
                achievedAt = other.completedAt ?: System.currentTimeMillis(),
                workoutId = set.workoutId,
            )
        }
        return BrzyckiMath.isSetPersonalRecord(
            weightKg = set.weightKg,
            reps = set.reps,
            existingPr = baselinePr,
        )
    }

    override suspend fun getPreviousHintsForExercises(
        exerciseIds: List<String>,
    ): Map<Pair<String, Int>, PreviousSetHint> = withContext(Dispatchers.IO) {
        val result = mutableMapOf<Pair<String, Int>, PreviousSetHint>()
        exerciseIds.distinct().forEach { exerciseId ->
            val recent = workoutDao.getRecentCompletedSetsForExercise(exerciseId)
            // Keep first occurrence (most recent completed workout) per setIndex
            recent.forEach { row ->
                val key = exerciseId to row.setIndex
                if (!result.containsKey(key)) {
                    result[key] = PreviousSetHint(
                        exerciseId = exerciseId,
                        setIndex = row.setIndex,
                        weightKg = row.weightKg,
                        reps = row.reps,
                        durationSeconds = row.durationSeconds,
                        weightUnitMode = com.himma.app.domain.model.WeightUnitMode.fromNameOrDefault(row.weightUnitMode),
                    )
                }
            }
        }
        result
    }

    override suspend fun finishWorkout(workoutId: String): FinishedWorkoutSummary? =
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val relation = workoutDao.getWorkoutByIdOnce(workoutId) ?: return@withTransaction null
                val domain = relation.toDomain()
                val allSets = domain.exercises.flatMap { it.sets }
                val endTime = System.currentTimeMillis()
                val durationSeconds = WorkoutMath.calculateDurationSeconds(domain.startTime, endTime)
                val totalVolumeKg = WorkoutMath.calculateTotalVolumeKg(allSets)

                workoutDao.upsertWorkout(
                    relation.workout.copy(
                        endTime = endTime,
                        durationSeconds = durationSeconds,
                        totalVolumeKg = totalVolumeKg,
                        isCompleted = true,
                    ),
                )

                val newPrCount = analyticsRepository.evaluateAndPersistWorkoutPrs(workoutId)

                FinishedWorkoutSummary(
                    workoutId = domain.id,
                    title = domain.title,
                    durationSeconds = durationSeconds,
                    totalVolumeKg = totalVolumeKg,
                    completedSets = domain.completedSetsCount,
                    newPrCount = newPrCount,
                )
            }
        }

    override suspend fun discardWorkout(workoutId: String) {
        withContext(Dispatchers.IO) {
            workoutDao.deleteWorkoutById(workoutId)
        }
    }
}
