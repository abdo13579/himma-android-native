package com.himma.app.core.database

import androidx.room.withTransaction
import com.himma.app.core.database.dao.AnalyticsDao
import com.himma.app.core.database.dao.ExerciseDao
import com.himma.app.core.database.dao.WorkoutDao
import com.himma.app.core.database.entity.BodyWeightEntity
import com.himma.app.core.database.entity.PersonalRecordEntity
import com.himma.app.domain.model.BodyWeightEntry
import com.himma.app.domain.model.BrzyckiMath
import com.himma.app.domain.model.Exercise
import com.himma.app.domain.model.MuscleGroup
import com.himma.app.domain.model.MuscleVolumeDistribution
import com.himma.app.domain.model.PersonalRecord
import com.himma.app.domain.model.ProgressionPoint
import com.himma.app.domain.model.ProgressiveInsight
import com.himma.app.domain.model.WeightUnit
import com.himma.app.domain.model.WeightUnitMode
import com.himma.app.domain.model.WorkoutHistorySummary
import com.himma.app.domain.model.WorkoutSession
import com.himma.app.domain.model.WorkoutSet
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface AnalyticsRepository {
    fun observeWorkoutHistory(): Flow<List<WorkoutHistorySummary>>

    fun observeWorkoutDetail(workoutId: String): Flow<WorkoutSession?>

    fun observeAllPersonalRecords(): Flow<List<PersonalRecord>>

    fun observeMuscleVolumeDistribution(days: Int): Flow<List<MuscleVolumeDistribution>>

    fun observeExercise1RmProgression(exerciseId: String): Flow<List<ProgressionPoint>>

    fun observeExerciseWeightProgression(exerciseId: String): Flow<List<ProgressionPoint>>

    fun observeBodyWeightTrend(days: Int): Flow<List<BodyWeightEntry>>

    fun observeInsights(): Flow<List<ProgressiveInsight>>

    fun observeInsights(weightUnit: WeightUnit): Flow<List<ProgressiveInsight>>

    suspend fun computeInsights(
        distributions: List<MuscleVolumeDistribution>,
        recentPrs: List<PersonalRecord>,
        hasHistory: Boolean,
        weightUnit: WeightUnit,
    ): List<ProgressiveInsight> = observeInsights(weightUnit).first()

    suspend fun getLatestBodyWeightKg(): Double? =
        observeBodyWeightTrend(days = 0).first().maxByOrNull { it.recordedAt }?.weightKg

    suspend fun logBodyWeight(weightKg: Double, recordedAt: Long = System.currentTimeMillis())

    suspend fun deleteBodyWeight(id: String)

    suspend fun deleteWorkout(workoutId: String)

    suspend fun evaluateAndPersistWorkoutPrs(workoutId: String): Int
}

@Singleton
class RoomAnalyticsRepository @Inject constructor(
    private val database: HimmaDatabase,
    private val analyticsDao: AnalyticsDao,
    private val workoutDao: WorkoutDao,
    private val exerciseDao: ExerciseDao,
) : AnalyticsRepository {

    override fun observeWorkoutHistory(): Flow<List<WorkoutHistorySummary>> {
        return analyticsDao.observeWorkoutHistorySummaries()
    }

    override fun observeWorkoutDetail(workoutId: String): Flow<WorkoutSession?> {
        return workoutDao.observeWorkoutById(workoutId).map { it?.toDomain() }
    }

    override fun observeAllPersonalRecords(): Flow<List<PersonalRecord>> {
        return analyticsDao.observeAllPersonalRecordsWithExercise().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeMuscleVolumeDistribution(days: Int): Flow<List<MuscleVolumeDistribution>> {
        val since = if (days <= 0) 0L else System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
        return analyticsDao.observeMuscleVolumeDistribution(since).map { rows ->
            val totalSets = rows.sumOf { it.completedSetsCount }.coerceAtLeast(1)
            val byGroup = rows.mapNotNull { row ->
                val group = MuscleGroup.fromNameOrNull(row.primaryMuscle) ?: return@mapNotNull null
                MuscleVolumeDistribution(
                    muscleGroup = group,
                    completedSets = row.completedSetsCount,
                    totalVolumeKg = row.totalVolumeKg,
                    percentageOfSets = (row.completedSetsCount.toDouble() / totalSets) * 100.0,
                )
            }
            byGroup.sortedByDescending { it.completedSets }
        }
    }

    override fun observeExercise1RmProgression(exerciseId: String): Flow<List<ProgressionPoint>> {
        return analyticsDao.observeExerciseProgressionSets(exerciseId).map { rows ->
            // Group by workout start time and pick max estimated 1RM per workout session
            rows.groupBy { it.startTime }
                .entries
                .sortedBy { it.key }
                .mapNotNull { (startTime, sessionSets) ->
                    val bestPair = sessionSets
                        .map { it to BrzyckiMath.calculateEstimated1Rm(it.weightKg, it.reps) }
                        .maxByOrNull { it.second }
                        ?: return@mapNotNull null
                    val (bestSet, value) = bestPair
                    if (value <= 0.0) return@mapNotNull null
                    ProgressionPoint(
                        timestamp = startTime,
                        value = value,
                        reps = bestSet.reps,
                        workoutTitle = bestSet.workoutTitle,
                    )
                }
        }
    }

    override fun observeExerciseWeightProgression(exerciseId: String): Flow<List<ProgressionPoint>> {
        return analyticsDao.observeExerciseProgressionSets(exerciseId).map { rows ->
            rows.groupBy { it.startTime }
                .entries
                .sortedBy { it.key }
                .mapNotNull { (startTime, sessionSets) ->
                    val bestSet = sessionSets.maxByOrNull { it.weightKg ?: 0.0 } ?: return@mapNotNull null
                    val weight = bestSet.weightKg ?: return@mapNotNull null
                    if (weight <= 0.0) return@mapNotNull null
                    ProgressionPoint(
                        timestamp = startTime,
                        value = weight,
                        reps = bestSet.reps,
                        workoutTitle = bestSet.workoutTitle,
                    )
                }
        }
    }

    override fun observeBodyWeightTrend(days: Int): Flow<List<BodyWeightEntry>> {
        val since = if (days <= 0) 0L else System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
        return analyticsDao.observeBodyWeights(since).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeInsights(): Flow<List<ProgressiveInsight>> = observeInsights(WeightUnit.KG)

    override fun observeInsights(weightUnit: WeightUnit): Flow<List<ProgressiveInsight>> {
        val weeklyDistributionFlow = observeMuscleVolumeDistribution(days = 7)
        val prsFlow = observeAllPersonalRecords()
        val historyFlow = observeWorkoutHistory()

        return combine(weeklyDistributionFlow, prsFlow, historyFlow) { dists, prs, history ->
            computeInsights(
                distributions = dists,
                recentPrs = prs,
                hasHistory = history.isNotEmpty(),
                weightUnit = weightUnit,
            )
        }
    }

    override suspend fun computeInsights(
        distributions: List<MuscleVolumeDistribution>,
        recentPrs: List<PersonalRecord>,
        hasHistory: Boolean,
        weightUnit: WeightUnit,
    ): List<ProgressiveInsight> {
        if (!hasHistory && recentPrs.isEmpty()) return emptyList()
        return withContext(Dispatchers.IO) {
            val topPrExerciseIds = recentPrs.take(2).map { it.exerciseId }.distinct()
            val topExercisesMap = mutableMapOf<Exercise, List<WorkoutSet>>()
            if (topPrExerciseIds.isNotEmpty()) {
                val exercisesById = exerciseDao.getByIdsOnce(topPrExerciseIds).associateBy { it.id }
                val recentSetsByExercise = workoutDao.getRecentCompletedSetsForExercises(topPrExerciseIds)
                    .groupBy { it.exerciseId }
                topPrExerciseIds.forEach { exerciseId ->
                    val exEntity = exercisesById[exerciseId] ?: return@forEach
                    val recentSets = recentSetsByExercise[exerciseId].orEmpty()
                        .take(20)
                        .map { it.toDomain() }
                        .filter {
                            it.weightUnitMode != WeightUnitMode.STACK_PLATES &&
                                it.setType != com.himma.app.domain.model.SetType.WARMUP
                        }
                        .sortedWith(compareBy({ it.completedAt ?: 0L }, { it.setIndex }))
                    topExercisesMap[exEntity.toDomain()] = recentSets
                }
            }
            BrzyckiMath.generateInsights(
                distributions = distributions,
                recentPrs = recentPrs,
                topExercisesWithSets = topExercisesMap,
                weightUnit = weightUnit,
            )
        }
    }

    override suspend fun getLatestBodyWeightKg(): Double? = withContext(Dispatchers.IO) {
        analyticsDao.getLatestBodyWeight()?.weightKg
    }

    override suspend fun logBodyWeight(weightKg: Double, recordedAt: Long) {
        withContext(Dispatchers.IO) {
            if (weightKg <= 0.0) return@withContext
            analyticsDao.insertBodyWeight(
                BodyWeightEntity(
                    id = UUID.randomUUID().toString(),
                    weightKg = weightKg,
                    recordedAt = recordedAt,
                ),
            )
        }
    }

    override suspend fun deleteBodyWeight(id: String) {
        withContext(Dispatchers.IO) {
            analyticsDao.deleteBodyWeightById(id)
        }
    }

    override suspend fun deleteWorkout(workoutId: String) {
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val relation = workoutDao.getWorkoutByIdOnce(workoutId)
                val affectedExerciseIds = relation?.sets
                    ?.map { it.set.exerciseId }
                    ?.distinct()
                    .orEmpty()
                workoutDao.deleteWorkoutById(workoutId)
                if (affectedExerciseIds.isEmpty()) return@withTransaction

                val setsByExercise = workoutDao.getCompletedWeightSetsForExercisesAsc(affectedExerciseIds)
                    .groupBy { it.exerciseId }
                val setsToUpdate = mutableListOf<com.himma.app.core.database.entity.WorkoutSetEntity>()
                val prsToUpsert = mutableListOf<PersonalRecordEntity>()

                affectedExerciseIds.forEach { exerciseId ->
                    val remainingSets = setsByExercise[exerciseId].orEmpty()
                    if (remainingSets.isNotEmpty()) {
                        var recomputed: PersonalRecord? = null
                        remainingSets.forEach { setEntity ->
                            if (com.himma.app.domain.model.SetType.fromNameOrDefault(setEntity.setType) ==
                                com.himma.app.domain.model.SetType.WARMUP
                            ) {
                                if (setEntity.isPr) {
                                    setsToUpdate += setEntity.copy(isPr = false)
                                }
                                return@forEach
                            }
                            val weight = setEntity.weightKg ?: return@forEach
                            val reps = setEntity.reps ?: return@forEach
                            if (weight > 0.0 && reps > 0) {
                                val broke = BrzyckiMath.isSetPersonalRecord(weight, reps, recomputed)
                                if (setEntity.isPr != broke) {
                                    setsToUpdate += setEntity.copy(isPr = broke)
                                }
                                if (broke) {
                                    recomputed = BrzyckiMath.updateRecord(
                                        existing = recomputed,
                                        exerciseId = exerciseId,
                                        weightKg = weight,
                                        reps = reps,
                                        achievedAt = setEntity.completedAt ?: System.currentTimeMillis(),
                                        workoutId = setEntity.workoutId,
                                    )
                                }
                            }
                        }
                        recomputed?.let { finalRecord ->
                            prsToUpsert += PersonalRecordEntity(
                                id = finalRecord.id,
                                exerciseId = finalRecord.exerciseId,
                                maxWeightKg = finalRecord.maxWeightKg,
                                maxVolumeSetKg = finalRecord.maxVolumeSetKg,
                                estimated1rmKg = finalRecord.estimated1rmKg,
                                achievedAt = finalRecord.achievedAt,
                                workoutId = finalRecord.workoutId,
                            )
                        }
                    }
                }

                if (setsToUpdate.isNotEmpty()) {
                    workoutDao.upsertSets(setsToUpdate)
                }
                analyticsDao.deletePersonalRecordsForExercises(affectedExerciseIds)
                if (prsToUpsert.isNotEmpty()) {
                    analyticsDao.upsertPersonalRecords(prsToUpsert)
                }
            }
        }
    }

    override suspend fun evaluateAndPersistWorkoutPrs(workoutId: String): Int =
        withContext(Dispatchers.IO) {
            database.withTransaction {
                val relation = workoutDao.getWorkoutByIdOnce(workoutId) ?: return@withTransaction 0
                val allSets = relation.sets.map { it.set }
                val completedWorkingSets = allSets
                    .filter {
                        it.isCompleted &&
                            com.himma.app.domain.model.SetType.fromNameOrDefault(it.setType) !=
                            com.himma.app.domain.model.SetType.WARMUP &&
                            WeightUnitMode.fromNameOrDefault(it.weightUnitMode) != WeightUnitMode.STACK_PLATES &&
                            (it.weightKg ?: 0.0) > 0.0 &&
                            (it.reps ?: 0) > 0
                    }
                    .sortedWith(compareBy({ it.exerciseOrder }, { it.setIndex }))

                // Clear stale isPr flags on sets that are no longer eligible (e.g., WARMUP, uncompleted, or stack plates)
                val eligibleIds = completedWorkingSets.map { it.id }.toSet()
                val setsToUpdate = mutableListOf<com.himma.app.core.database.entity.WorkoutSetEntity>()
                allSets.forEach { setEntity ->
                    if (setEntity.isPr && setEntity.id !in eligibleIds) {
                        setsToUpdate += setEntity.copy(isPr = false)
                    }
                }

                if (completedWorkingSets.isEmpty()) {
                    if (setsToUpdate.isNotEmpty()) {
                        workoutDao.upsertSets(setsToUpdate)
                    }
                    return@withTransaction 0
                }

                var totalNewPrSets = 0
                val setsByExercise = completedWorkingSets.groupBy { it.exerciseId }
                val existingPrByExercise = analyticsDao
                    .getPersonalRecordsForExercises(setsByExercise.keys.toList())
                    .associateBy { it.exerciseId }
                val prsToUpsert = mutableListOf<PersonalRecordEntity>()

                setsByExercise.forEach { (exerciseId, exerciseSets) ->
                    val existingEntity = existingPrByExercise[exerciseId]
                    var currentRecord = existingEntity?.let {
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

                    var updatedInWorkout = false
                    exerciseSets.forEach { setEntity ->
                        val w = setEntity.weightKg ?: return@forEach
                        val r = setEntity.reps ?: return@forEach
                        val brokePr = BrzyckiMath.isSetPersonalRecord(
                            weightKg = w,
                            reps = r,
                            existingPr = currentRecord,
                        )
                        if (brokePr) {
                            totalNewPrSets++
                            updatedInWorkout = true
                            if (!setEntity.isPr) {
                                setsToUpdate += setEntity.copy(isPr = true)
                            }
                            currentRecord = BrzyckiMath.updateRecord(
                                existing = currentRecord,
                                exerciseId = exerciseId,
                                weightKg = w,
                                reps = r,
                                achievedAt = setEntity.completedAt ?: System.currentTimeMillis(),
                                workoutId = workoutId,
                            )
                        } else if (setEntity.isPr) {
                            setsToUpdate += setEntity.copy(isPr = false)
                        }
                    }

                    if (updatedInWorkout && currentRecord != null) {
                        val rec = currentRecord!!
                        prsToUpsert += PersonalRecordEntity(
                            id = rec.id,
                            exerciseId = rec.exerciseId,
                            maxWeightKg = rec.maxWeightKg,
                            maxVolumeSetKg = rec.maxVolumeSetKg,
                            estimated1rmKg = rec.estimated1rmKg,
                            achievedAt = rec.achievedAt,
                            workoutId = rec.workoutId,
                        )
                    }
                }

                if (setsToUpdate.isNotEmpty()) {
                    workoutDao.upsertSets(setsToUpdate)
                }
                if (prsToUpsert.isNotEmpty()) {
                    analyticsDao.upsertPersonalRecords(prsToUpsert)
                }

                totalNewPrSets
            }
        }
}
