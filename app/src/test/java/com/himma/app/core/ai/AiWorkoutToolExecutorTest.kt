package com.himma.app.core.ai

import com.himma.app.core.database.AnalyticsRepository
import com.himma.app.core.database.ExerciseRepository
import com.himma.app.core.database.RoutineRepository
import com.himma.app.core.database.UserProfileRepository
import com.himma.app.core.database.WeeklyScheduleRepository
import com.himma.app.core.database.WorkoutRepository
import com.himma.app.core.datastore.UserPreferencesRepository
import com.himma.app.domain.model.AiPermissions
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.Mockito.mock

class AiWorkoutToolExecutorTest {

    private val executor = AiWorkoutToolExecutor(
        exerciseRepository = mock(ExerciseRepository::class.java),
        routineRepository = mock(RoutineRepository::class.java),
        workoutRepository = mock(WorkoutRepository::class.java),
        analyticsRepository = mock(AnalyticsRepository::class.java),
        weeklyScheduleRepository = mock(WeeklyScheduleRepository::class.java),
        userProfileRepository = mock(UserProfileRepository::class.java),
        preferencesRepository = mock(UserPreferencesRepository::class.java),
    )

    @Test
    fun `availableTools only exposes permitted categories`() {
        val readOnly = executor.availableTools(
            AiPermissions(allowReadWorkoutData = true, allowCreate = false, allowEdit = false, allowDelete = false),
        ).map { it.name }

        assertTrue("search_exercises" in readOnly)
        assertFalse("create_routine" in readOnly)
        assertFalse("update_routine" in readOnly)
        assertFalse("delete_routine" in readOnly)

        val none = executor.availableTools(
            AiPermissions(allowReadWorkoutData = false, allowCreate = false, allowEdit = false, allowDelete = false),
        )
        assertEquals(0, none.size)
    }

    @Test
    fun `executeTool blocks create_routine when allowCreate is false`() = runTest {
        val outcome = executor.executeTool(
            call = AiToolCall(id = "1", name = "create_routine", argumentsJson = """{"title":"Test"}"""),
            permissions = AiPermissions(allowCreate = false),
            isArabic = false,
        )
        assertTrue(outcome is ToolExecutionOutcome.Completed)
        val json = (outcome as ToolExecutionOutcome.Completed).resultJson
        assertTrue(json.contains("Permission denied"))
    }

    @Test
    fun `executeTool blocks delete_routine when allowDelete is false`() = runTest {
        val outcome = executor.executeTool(
            call = AiToolCall(id = "2", name = "delete_routine", argumentsJson = """{"routineId":"r1"}"""),
            permissions = AiPermissions(allowDelete = false),
            isArabic = false,
        )
        assertTrue(outcome is ToolExecutionOutcome.Completed)
        val json = (outcome as ToolExecutionOutcome.Completed).resultJson
        assertTrue(json.contains("Permission denied"))
    }
}
