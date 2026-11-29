package com.himma.app.core.ai

import com.himma.app.core.database.AnalyticsRepository
import com.himma.app.core.database.ExerciseRepository
import com.himma.app.core.database.RoutineRepository
import com.himma.app.core.database.UserProfileRepository
import com.himma.app.core.database.WeeklyScheduleRepository
import com.himma.app.core.database.WorkoutRepository
import com.himma.app.core.datastore.UserPreferencesRepository
import com.himma.app.domain.model.AiPermissions
import com.himma.app.domain.model.PendingAiConfirmation
import com.himma.app.domain.model.RoutineExerciseDraft
import com.himma.app.domain.model.ScheduleDayStatus
import com.himma.app.domain.model.WeightUnitMode
import java.time.DayOfWeek
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

sealed interface ToolExecutionOutcome {
    data class Completed(
        val resultJson: String,
        val actionSummary: String? = null,
    ) : ToolExecutionOutcome

    data class NeedsConfirmation(
        val confirmation: PendingAiConfirmation,
    ) : ToolExecutionOutcome
}

@Singleton
class AiWorkoutToolExecutor @Inject constructor(
    private val exerciseRepository: ExerciseRepository,
    private val routineRepository: RoutineRepository,
    private val workoutRepository: WorkoutRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val weeklyScheduleRepository: WeeklyScheduleRepository,
    private val userProfileRepository: UserProfileRepository,
    private val preferencesRepository: UserPreferencesRepository,
) {
    private val json = Json { ignoreUnknownKeys = true }

    fun availableTools(permissions: AiPermissions): List<AiToolDefinition> {
        val list = mutableListOf<AiToolDefinition>()
        if (permissions.allowReadWorkoutData) {
            list += readTools()
        }
        if (permissions.allowCreate) {
            list += createTools()
        }
        if (permissions.allowEdit) {
            list += editTools()
        }
        if (permissions.allowDelete) {
            list += deleteTools()
        }
        return list
    }

    suspend fun executeTool(
        call: AiToolCall,
        permissions: AiPermissions,
        isArabic: Boolean,
    ): ToolExecutionOutcome {
        val args = runCatching { json.parseToJsonElement(call.argumentsJson).jsonObject }
            .getOrDefault(buildJsonObject {})

        return when (call.name) {
            "get_user_context" -> {
                if (!permissions.allowReadWorkoutData) return permissionDenied("allowReadWorkoutData")
                ToolExecutionOutcome.Completed(getUserContextJson())
            }
            "search_exercises" -> {
                if (!permissions.allowReadWorkoutData) return permissionDenied("allowReadWorkoutData")
                ToolExecutionOutcome.Completed(searchExercisesJson(args))
            }
            "get_workout_history" -> {
                if (!permissions.allowReadWorkoutData) return permissionDenied("allowReadWorkoutData")
                ToolExecutionOutcome.Completed(getWorkoutHistoryJson(args))
            }
            "create_routine" -> {
                if (!permissions.allowCreate) return permissionDenied("allowCreate")
                createRoutine(args, isArabic)
            }
            "create_workout" -> {
                if (!permissions.allowCreate) return permissionDenied("allowCreate")
                createWorkout(args, isArabic)
            }
            "update_routine" -> {
                if (!permissions.allowEdit) return permissionDenied("allowEdit")
                updateRoutine(args, isArabic)
            }
            "update_active_workout" -> {
                if (!permissions.allowEdit) return permissionDenied("allowEdit")
                updateActiveWorkout(args, isArabic)
            }
            "update_weekly_schedule" -> {
                if (!permissions.allowEdit) return permissionDenied("allowEdit")
                updateWeeklySchedule(args, isArabic)
            }
            "delete_routine" -> {
                if (!permissions.allowDelete) return permissionDenied("allowDelete")
                val routineId = args["routineId"]?.jsonPrimitive?.contentOrNull.orEmpty()
                if (routineId.isBlank()) return errorOutcome("routineId is required")
                val routine = routineRepository.getRoutineById(routineId)
                    ?: return errorOutcome("Routine not found: $routineId")
                val title = if (isArabic) "حذف روتين: ${routine.title}" else "Delete routine: ${routine.title}"
                val desc = if (isArabic) {
                    "سيتم حذف الروتين «${routine.title}» (${routine.exercises.size} تمارين)."
                } else {
                    "Routine \"${routine.title}\" (${routine.exercises.size} exercises) will be deleted."
                }
                ToolExecutionOutcome.NeedsConfirmation(
                    PendingAiConfirmation(
                        id = call.id,
                        toolName = call.name,
                        title = title,
                        description = desc,
                        argumentsJson = call.argumentsJson,
                    ),
                )
            }
            "delete_workout" -> {
                if (!permissions.allowDelete) return permissionDenied("allowDelete")
                val workoutId = args["workoutId"]?.jsonPrimitive?.contentOrNull.orEmpty()
                if (workoutId.isBlank()) return errorOutcome("workoutId is required")
                val workout = analyticsRepository.observeWorkoutDetail(workoutId).first()
                    ?: workoutRepository.observeWorkoutById(workoutId).first()
                    ?: return errorOutcome("Workout not found: $workoutId")
                val title = if (isArabic) "حذف تمرين: ${workout.title}" else "Delete workout: ${workout.title}"
                val desc = if (isArabic) {
                    "سيتم حذف جلسة التمرين «${workout.title}» نهائياً."
                } else {
                    "Workout \"${workout.title}\" will be permanently deleted."
                }
                ToolExecutionOutcome.NeedsConfirmation(
                    PendingAiConfirmation(
                        id = call.id,
                        toolName = call.name,
                        title = title,
                        description = desc,
                        argumentsJson = call.argumentsJson,
                    ),
                )
            }
            else -> errorOutcome("Unknown tool: ${call.name}")
        }
    }

    suspend fun executeConfirmedDelete(
        confirmation: PendingAiConfirmation,
        permissions: AiPermissions,
        isArabic: Boolean,
    ): ToolExecutionOutcome.Completed {
        if (!permissions.allowDelete) {
            return permissionDenied("allowDelete")
        }
        val args = runCatching { json.parseToJsonElement(confirmation.argumentsJson).jsonObject }
            .getOrDefault(buildJsonObject {})

        return when (confirmation.toolName) {
            "delete_routine" -> {
                val routineId = args["routineId"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val routine = routineRepository.getRoutineById(routineId)
                    ?: return errorOutcome("Routine not found")
                routineRepository.softDeleteRoutine(routineId)
                val summary = if (isArabic) "تم حذف الروتين: ${routine.title}" else "Deleted routine: ${routine.title}"
                ToolExecutionOutcome.Completed(
                    resultJson = buildJsonObject {
                        put("status", "deleted")
                        put("routineId", routineId)
                        put("title", routine.title)
                    }.toString(),
                    actionSummary = summary,
                )
            }
            "delete_workout" -> {
                val workoutId = args["workoutId"]?.jsonPrimitive?.contentOrNull.orEmpty()
                val draft = workoutRepository.getActiveDraftOnce()
                if (draft?.id == workoutId) {
                    workoutRepository.discardWorkout(workoutId)
                } else {
                    analyticsRepository.deleteWorkout(workoutId)
                }
                val summary = if (isArabic) "تم حذف التمرين" else "Deleted workout"
                ToolExecutionOutcome.Completed(
                    resultJson = buildJsonObject {
                        put("status", "deleted")
                        put("workoutId", workoutId)
                    }.toString(),
                    actionSummary = summary,
                )
            }
            else -> errorOutcome("Unsupported confirmation tool")
        }
    }

    private suspend fun getUserContextJson(): String {
        val prefs = preferencesRepository.preferences.first()
        val profile = userProfileRepository.profile.first()
        val routines = routineRepository.observeActiveRoutines().first()
        val schedule = weeklyScheduleRepository.observeWeeklySchedule().first()
        val activeDraft = workoutRepository.getActiveDraftOnce()

        return buildJsonObject {
            put("language", prefs.language.tag)
            put("weightUnit", prefs.weightUnit.code)
            put("defaultRestSeconds", prefs.defaultRestSeconds)
            put("displayName", profile?.displayName.orEmpty())
            profile?.bodyWeightKg?.let { put("bodyWeightKg", it) }
            put(
                "routines",
                buildJsonArray {
                    routines.forEach { r ->
                        add(
                            buildJsonObject {
                                put("id", r.id)
                                put("title", r.title)
                                put("notes", r.notes)
                                put(
                                    "exercises",
                                    buildJsonArray {
                                        r.exercises.forEach { ex ->
                                            add(
                                                buildJsonObject {
                                                    put("exerciseId", ex.exercise.id)
                                                    put("nameAr", ex.exercise.nameAr)
                                                    put("nameEn", ex.exercise.nameEn)
                                                    put("sets", ex.targetSets)
                                                    put("repsMin", ex.targetRepsMin)
                                                    put("repsMax", ex.targetRepsMax)
                                                    put("restSeconds", ex.targetRestSeconds)
                                                },
                                            )
                                        }
                                    },
                                )
                            },
                        )
                    }
                },
            )
            put(
                "weeklySchedule",
                buildJsonArray {
                    DayOfWeek.entries.forEach { day ->
                        val entry = schedule[day]
                        add(
                            buildJsonObject {
                                put("day", day.name)
                                put("status", entry?.status?.name ?: ScheduleDayStatus.UNSET.name)
                                entry?.routineId?.let { put("routineId", it) }
                            },
                        )
                    }
                },
            )
            activeDraft?.let { draft ->
                put(
                    "activeWorkout",
                    buildJsonObject {
                        put("id", draft.id)
                        put("title", draft.title)
                        put("exerciseCount", draft.exercises.size)
                    },
                )
            }
        }.toString()
    }

    private suspend fun searchExercisesJson(args: JsonObject): String {
        val query = args["query"]?.jsonPrimitive?.contentOrNull.orEmpty()
        val limit = (args["limit"]?.jsonPrimitive?.intOrNull ?: 15).coerceIn(1, 30)
        val matches = exerciseRepository.observeExercises(
            query = query,
            muscleFilter = null,
            equipmentFilter = null,
        ).first().take(limit)

        return buildJsonObject {
            put(
                "exercises",
                buildJsonArray {
                    matches.forEach { ex ->
                        add(
                            buildJsonObject {
                                put("id", ex.id)
                                put("nameAr", ex.nameAr)
                                put("nameEn", ex.nameEn)
                                put("primaryMuscle", ex.primaryMuscle.name)
                                put("equipment", ex.equipment.name)
                                put("type", ex.exerciseType.name)
                            },
                        )
                    }
                },
            )
        }.toString()
    }

    private suspend fun getWorkoutHistoryJson(args: JsonObject): String {
        val limit = (args["limit"]?.jsonPrimitive?.intOrNull ?: 10).coerceIn(1, 25)
        val history = analyticsRepository.observeWorkoutHistory().first().take(limit)
        val prs = analyticsRepository.observeAllPersonalRecords().first().take(15)
        return buildJsonObject {
            put(
                "recentWorkouts",
                buildJsonArray {
                    history.forEach { w ->
                        add(
                            buildJsonObject {
                                put("id", w.id)
                                put("title", w.title)
                                put("startTime", w.startTime)
                                put("durationSeconds", w.durationSeconds)
                                put("totalVolumeKg", w.totalVolumeKg)
                                put("completedSets", w.completedSetsCount)
                            },
                        )
                    }
                },
            )
            put(
                "personalRecords",
                buildJsonArray {
                    prs.forEach { pr ->
                        add(
                            buildJsonObject {
                                put("exerciseId", pr.exerciseId)
                                put("exerciseNameAr", pr.exerciseNameAr)
                                put("exerciseNameEn", pr.exerciseNameEn)
                                pr.maxWeightKg?.let { put("maxWeightKg", it) }
                                pr.estimated1rmKg?.let { put("estimated1rmKg", it) }
                            },
                        )
                    }
                },
            )
        }.toString()
    }

    private suspend fun createRoutine(args: JsonObject, isArabic: Boolean): ToolExecutionOutcome.Completed {
        val title = args["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        if (title.isEmpty()) return errorOutcome("title is required")
        val notes = args["notes"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        val exercisesArr = args["exercises"]?.jsonArray ?: return errorOutcome("exercises array is required")
        val drafts = parseRoutineExerciseDrafts(exercisesArr)
        if (drafts.isEmpty()) return errorOutcome("At least one valid exerciseId is required")

        val routineId = routineRepository.saveRoutine(
            existingId = null,
            title = title,
            notes = notes,
            exercises = drafts,
        )
        val summary = if (isArabic) "تم إنشاء روتين: $title" else "Created routine: $title"
        return ToolExecutionOutcome.Completed(
            resultJson = buildJsonObject {
                put("status", "created")
                put("routineId", routineId)
                put("title", title)
                put("exerciseCount", drafts.size)
            }.toString(),
            actionSummary = summary,
        )
    }

    private suspend fun updateRoutine(args: JsonObject, isArabic: Boolean): ToolExecutionOutcome.Completed {
        val routineId = args["routineId"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
        if (routineId.isEmpty()) return errorOutcome("routineId is required")
        val existing = routineRepository.getRoutineById(routineId)
            ?: return errorOutcome("Routine not found: $routineId")

        val title = args["title"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() } ?: existing.title
        val notes = args["notes"]?.jsonPrimitive?.contentOrNull?.trim() ?: existing.notes
        val exercisesArr = args["exercises"]?.jsonArray
        val drafts = if (exercisesArr != null) {
            parseRoutineExerciseDrafts(exercisesArr).ifEmpty {
                return errorOutcome("No valid exerciseIds provided")
            }
        } else {
            existing.exercises.map {
                RoutineExerciseDraft(
                    itemId = it.id,
                    exercise = it.exercise,
                    targetSets = it.targetSets,
                    targetRepsMin = it.targetRepsMin,
                    targetRepsMax = it.targetRepsMax,
                    targetRestSeconds = it.targetRestSeconds,
                    targetDurationSeconds = it.targetDurationSeconds,
                    weightUnitMode = it.weightUnitMode,
                )
            }
        }

        routineRepository.saveRoutine(
            existingId = routineId,
            title = title,
            notes = notes,
            exercises = drafts,
        )
        val summary = if (isArabic) "تم تعديل روتين: $title" else "Updated routine: $title"
        return ToolExecutionOutcome.Completed(
            resultJson = buildJsonObject {
                put("status", "updated")
                put("routineId", routineId)
                put("title", title)
                put("exerciseCount", drafts.size)
            }.toString(),
            actionSummary = summary,
        )
    }

    private suspend fun createWorkout(args: JsonObject, isArabic: Boolean): ToolExecutionOutcome.Completed {
        val routineId = args["routineId"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
        val title = args["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            .ifEmpty { if (isArabic) "تمرين ذكي" else "AI Workout" }

        val existingDraft = workoutRepository.getActiveDraftOnce()
        if (existingDraft != null) {
            return errorOutcome("An active workout draft already exists (${existingDraft.title}). Finish or discard it first.")
        }

        val prefs = preferencesRepository.preferences.first()
        val workoutId = if (routineId != null) {
            if (routineRepository.getRoutineById(routineId) == null) {
                return errorOutcome("Routine not found: $routineId")
            }
            workoutRepository.startWorkoutFromRoutine(
                routineId = routineId,
                userDefaultRestSeconds = prefs.defaultRestSeconds,
            )
        } else {
            val rawExerciseIds = args["exerciseIds"]?.jsonArray
                ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                ?.take(MAX_EXERCISES_PER_TOOL_CALL)
                .orEmpty()
            val resolvedExercises = rawExerciseIds.mapNotNull { exId ->
                exerciseRepository.getExerciseById(exId)
            }
            if (rawExerciseIds.isNotEmpty() && resolvedExercises.isEmpty()) {
                return errorOutcome("No valid exerciseIds provided")
            }
            val id = workoutRepository.startFreeWorkout(title)
            for (ex in resolvedExercises) {
                workoutRepository.addExerciseToWorkout(
                    workoutId = id,
                    exercise = ex,
                    targetSets = 3,
                    restSeconds = ex.defaultRestSeconds,
                )
            }
            id
        }

        val summary = if (isArabic) "تم بدء تمرين: $title" else "Started workout: $title"
        return ToolExecutionOutcome.Completed(
            resultJson = buildJsonObject {
                put("status", "created")
                put("workoutId", workoutId)
                put("title", title)
            }.toString(),
            actionSummary = summary,
        )
    }

    private suspend fun updateActiveWorkout(args: JsonObject, isArabic: Boolean): ToolExecutionOutcome.Completed {
        val draft = workoutRepository.getActiveDraftOnce()
            ?: return errorOutcome("No active workout draft found.")
        val notes = args["notes"]?.jsonPrimitive?.contentOrNull
        if (notes != null) {
            workoutRepository.updateWorkoutNotes(draft.id, notes)
        }
        val addExerciseIds = args["addExerciseIds"]?.jsonArray
            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
            ?.take(MAX_EXERCISES_PER_TOOL_CALL)
            .orEmpty()
        var added = 0
        for (exId in addExerciseIds) {
            val ex = exerciseRepository.getExerciseById(exId)
            if (ex != null) {
                workoutRepository.addExerciseToWorkout(
                    workoutId = draft.id,
                    exercise = ex,
                    targetSets = 3,
                    restSeconds = ex.defaultRestSeconds,
                )
                added++
            }
        }
        val summary = if (isArabic) "تم تحديث التمرين النشط" else "Updated active workout"
        return ToolExecutionOutcome.Completed(
            resultJson = buildJsonObject {
                put("status", "updated")
                put("workoutId", draft.id)
                put("addedExercises", added)
            }.toString(),
            actionSummary = summary,
        )
    }

    private suspend fun updateWeeklySchedule(args: JsonObject, isArabic: Boolean): ToolExecutionOutcome.Completed {
        val dayName = args["dayOfWeek"]?.jsonPrimitive?.contentOrNull?.uppercase().orEmpty()
        val day = runCatching { DayOfWeek.valueOf(dayName) }.getOrNull()
            ?: return errorOutcome("Invalid dayOfWeek: $dayName")
        val statusName = args["status"]?.jsonPrimitive?.contentOrNull?.uppercase().orEmpty()
        when (statusName) {
            "REST" -> weeklyScheduleRepository.setDayRest(day)
            "UNSET" -> weeklyScheduleRepository.clearDay(day)
            "ROUTINE" -> {
                val routineId = args["routineId"]?.jsonPrimitive?.contentOrNull.orEmpty()
                if (routineRepository.getRoutineById(routineId) == null) {
                    return errorOutcome("Routine not found: $routineId")
                }
                weeklyScheduleRepository.setDayRoutine(day, routineId)
            }
            else -> return errorOutcome("status must be ROUTINE, REST, or UNSET")
        }
        val summary = if (isArabic) "تم تحديث الجدول ليوم $dayName" else "Updated schedule for $dayName"
        return ToolExecutionOutcome.Completed(
            resultJson = buildJsonObject {
                put("status", "updated")
                put("dayOfWeek", day.name)
            }.toString(),
            actionSummary = summary,
        )
    }

    private suspend fun parseRoutineExerciseDrafts(arr: JsonArray): List<RoutineExerciseDraft> {
        val result = mutableListOf<RoutineExerciseDraft>()
        for (item in arr.take(MAX_EXERCISES_PER_TOOL_CALL)) {
            val obj = item.jsonObject
            val exId = obj["exerciseId"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
            val exercise = if (exId.isNotEmpty()) exerciseRepository.getExerciseById(exId) else null
            if (exercise == null) continue
            val sets = (obj["targetSets"]?.jsonPrimitive?.intOrNull ?: 3).coerceIn(1, 20)
            val repsMin = (obj["targetRepsMin"]?.jsonPrimitive?.intOrNull ?: 8).coerceIn(1, 100)
            val repsMax = (obj["targetRepsMax"]?.jsonPrimitive?.intOrNull ?: 12).coerceIn(repsMin, 100)
            val rest = (obj["targetRestSeconds"]?.jsonPrimitive?.intOrNull ?: 90).coerceIn(15, 600)
            val duration = obj["targetDurationSeconds"]?.jsonPrimitive?.intOrNull?.coerceIn(5, 3600)
            val useStack = obj["useStackPlates"]?.jsonPrimitive?.booleanOrNull == true
            result.add(
                RoutineExerciseDraft(
                    itemId = UUID.randomUUID().toString(),
                    exercise = exercise,
                    targetSets = sets,
                    targetRepsMin = repsMin,
                    targetRepsMax = repsMax,
                    targetRestSeconds = rest,
                    targetDurationSeconds = duration,
                    weightUnitMode = if (useStack) WeightUnitMode.STACK_PLATES else WeightUnitMode.WEIGHT,
                ),
            )
        }
        return result
    }

    private fun permissionDenied(permissionName: String): ToolExecutionOutcome.Completed =
        errorOutcome("Permission denied: $permissionName is disabled in Settings.")

    private fun errorOutcome(message: String): ToolExecutionOutcome.Completed =
        ToolExecutionOutcome.Completed(
            resultJson = buildJsonObject { put("error", message) }.toString(),
        )

    private fun readTools(): List<AiToolDefinition> = listOf(
        AiToolDefinition(
            name = "get_user_context",
            description = "Get user profile, weight unit, active routines, weekly schedule, and active workout draft.",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put("properties", buildJsonObject {})
            },
        ),
        AiToolDefinition(
            name = "search_exercises",
            description = "Search built-in and custom exercises by name (Arabic or English) to obtain valid exerciseId values.",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("query", buildJsonObject { put("type", "string"); put("description", "Search text") })
                        put("limit", buildJsonObject { put("type", "integer"); put("description", "Max results (1-30)") })
                    },
                )
                put("required", buildJsonArray { add(JsonPrimitive("query")) })
            },
        ),
        AiToolDefinition(
            name = "get_workout_history",
            description = "Get recent completed workouts and personal records (PRs).",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("limit", buildJsonObject { put("type", "integer"); put("description", "Max workouts (1-25)") })
                    },
                )
            },
        ),
    )

    private fun createTools(): List<AiToolDefinition> = listOf(
        AiToolDefinition(
            name = "create_routine",
            description = "Create a new workout routine with exercises. Always search_exercises first to get valid exerciseId values.",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("title", buildJsonObject { put("type", "string") })
                        put("notes", buildJsonObject { put("type", "string") })
                        put(
                            "exercises",
                            buildJsonObject {
                                put("type", "array")
                                put(
                                    "items",
                                    buildJsonObject {
                                        put("type", "object")
                                        put(
                                            "properties",
                                            buildJsonObject {
                                                put("exerciseId", buildJsonObject { put("type", "string") })
                                                put("targetSets", buildJsonObject { put("type", "integer") })
                                                put("targetRepsMin", buildJsonObject { put("type", "integer") })
                                                put("targetRepsMax", buildJsonObject { put("type", "integer") })
                                                put("targetRestSeconds", buildJsonObject { put("type", "integer") })
                                            },
                                        )
                                        put("required", buildJsonArray { add(JsonPrimitive("exerciseId")) })
                                    },
                                )
                            },
                        )
                    },
                )
                put("required", buildJsonArray { add(JsonPrimitive("title")); add(JsonPrimitive("exercises")) })
            },
        ),
        AiToolDefinition(
            name = "create_workout",
            description = "Start a new active workout session (either from routineId or free workout with exerciseIds).",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("title", buildJsonObject { put("type", "string") })
                        put("routineId", buildJsonObject { put("type", "string") })
                        put(
                            "exerciseIds",
                            buildJsonObject {
                                put("type", "array")
                                put("items", buildJsonObject { put("type", "string") })
                            },
                        )
                    },
                )
            },
        ),
    )

    private fun editTools(): List<AiToolDefinition> = listOf(
        AiToolDefinition(
            name = "update_routine",
            description = "Update an existing routine's title, notes, or exercises.",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("routineId", buildJsonObject { put("type", "string") })
                        put("title", buildJsonObject { put("type", "string") })
                        put("notes", buildJsonObject { put("type", "string") })
                        put(
                            "exercises",
                            buildJsonObject {
                                put("type", "array")
                                put(
                                    "items",
                                    buildJsonObject {
                                        put("type", "object")
                                        put(
                                            "properties",
                                            buildJsonObject {
                                                put("exerciseId", buildJsonObject { put("type", "string") })
                                                put("targetSets", buildJsonObject { put("type", "integer") })
                                                put("targetRepsMin", buildJsonObject { put("type", "integer") })
                                                put("targetRepsMax", buildJsonObject { put("type", "integer") })
                                                put("targetRestSeconds", buildJsonObject { put("type", "integer") })
                                            },
                                        )
                                        put("required", buildJsonArray { add(JsonPrimitive("exerciseId")) })
                                    },
                                )
                            },
                        )
                    },
                )
                put("required", buildJsonArray { add(JsonPrimitive("routineId")) })
            },
        ),
        AiToolDefinition(
            name = "update_active_workout",
            description = "Update notes or add exercises to the currently active workout draft.",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("notes", buildJsonObject { put("type", "string") })
                        put(
                            "addExerciseIds",
                            buildJsonObject {
                                put("type", "array")
                                put("items", buildJsonObject { put("type", "string") })
                            },
                        )
                    },
                )
            },
        ),
        AiToolDefinition(
            name = "update_weekly_schedule",
            description = "Assign a routine, rest day, or unset a day in the weekly schedule.",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("dayOfWeek", buildJsonObject { put("type", "string"); put("description", "MONDAY..SUNDAY") })
                        put("status", buildJsonObject { put("type", "string"); put("description", "ROUTINE, REST, or UNSET") })
                        put("routineId", buildJsonObject { put("type", "string") })
                    },
                )
                put("required", buildJsonArray { add(JsonPrimitive("dayOfWeek")); add(JsonPrimitive("status")) })
            },
        ),
    )

    private fun deleteTools(): List<AiToolDefinition> = listOf(
        AiToolDefinition(
            name = "delete_routine",
            description = "Delete a routine by routineId (requires user confirmation in chat).",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("routineId", buildJsonObject { put("type", "string") })
                    },
                )
                put("required", buildJsonArray { add(JsonPrimitive("routineId")) })
            },
        ),
        AiToolDefinition(
            name = "delete_workout",
            description = "Delete a workout from history or discard active workout by workoutId (requires user confirmation).",
            parametersSchema = buildJsonObject {
                put("type", "object")
                put(
                    "properties",
                    buildJsonObject {
                        put("workoutId", buildJsonObject { put("type", "string") })
                    },
                )
                put("required", buildJsonArray { add(JsonPrimitive("workoutId")) })
            },
        ),
    )

    private companion object {
        const val MAX_EXERCISES_PER_TOOL_CALL = 30
    }
}
