package com.himma.app.core.database

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HimmaDatabaseMigrationTest {

    private val testDbName = "himma-migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        HimmaDatabase::class.java,
    )

    @Test
    @Throws(IOException::class)
    fun migrate1To2() {
        helper.createDatabase(testDbName, 1).close()
        helper.runMigrationsAndValidate(testDbName, 2, true, HimmaDatabase.MIGRATION_1_2).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate2To3() {
        helper.createDatabase(testDbName, 2).apply {
            execSQL(
                """
                INSERT INTO exercises (id, name_en, name_ar, primary_muscle, secondary_muscles, equipment,
                    instructions_en, instructions_ar, local_media_key, default_rest_seconds, is_custom, created_at, updated_at)
                VALUES ('Ab_Roller', 'Ab Roller', 'عجلة البطن', 'CORE', '', 'OTHER', '', '', NULL, 60, 0, 1000, 1000)
                """.trimIndent(),
            )
            close()
        }
        val db = helper.runMigrationsAndValidate(testDbName, 3, true, HimmaDatabase.MIGRATION_2_3)
        db.query("SELECT equipment, name_ar_normalized FROM exercises WHERE id = 'Ab_Roller'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("BODYWEIGHT", cursor.getString(0))
            assertEquals("", cursor.getString(1))
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate3To4_preservesCustomExercisesAndClearsBuiltInSeed() {
        helper.createDatabase(testDbName, 3).apply {
            execSQL(
                """
                INSERT INTO exercises (id, name_en, name_ar, name_ar_normalized, primary_muscle, secondary_muscles, equipment,
                    instructions_en, instructions_ar, local_media_key, default_rest_seconds, is_custom, created_at, updated_at)
                VALUES
                    ('seed_1', 'Bench Press', 'بنش', 'بنش', 'CHEST', '', 'BARBELL', '', '', NULL, 90, 0, 1000, 1000),
                    ('custom_1', 'My Move', 'تمريني', 'تمريني', 'CHEST', '', 'DUMBBELL', '', '', NULL, 60, 1, 1000, 1000)
                """.trimIndent(),
            )
            close()
        }
        val db = helper.runMigrationsAndValidate(testDbName, 4, true, HimmaDatabase.MIGRATION_3_4)
        db.query("SELECT id FROM exercises").use { cursor ->
            assertEquals(1, cursor.count)
            assertTrue(cursor.moveToFirst())
            assertEquals("custom_1", cursor.getString(0))
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate4To5() {
        helper.createDatabase(testDbName, 4).close()
        helper.runMigrationsAndValidate(testDbName, 5, true, HimmaDatabase.MIGRATION_4_5).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate5To6() {
        helper.createDatabase(testDbName, 5).close()
        helper.runMigrationsAndValidate(testDbName, 6, true, HimmaDatabase.MIGRATION_5_6).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate6To7() {
        helper.createDatabase(testDbName, 6).close()
        helper.runMigrationsAndValidate(testDbName, 7, true, HimmaDatabase.MIGRATION_6_7).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate7To8_flagsTimeBasedExercises() {
        helper.createDatabase(testDbName, 7).apply {
            execSQL(
                """
                INSERT INTO exercises (id, name_en, name_ar, name_ar_normalized, primary_muscle, secondary_muscles, equipment,
                    instructions_en, instructions_ar, local_media_key, default_rest_seconds, is_custom, created_at, updated_at)
                VALUES
                    ('plank', 'Plank', 'بلانك', 'بلانك', 'CORE', '', 'BODYWEIGHT', '', '', NULL, 60, 0, 1000, 1000),
                    ('bench', 'Bench', 'بنش', 'بنش', 'CHEST', '', 'BARBELL', '', '', NULL, 90, 0, 1000, 1000)
                """.trimIndent(),
            )
            close()
        }
        val db = helper.runMigrationsAndValidate(testDbName, 8, true, HimmaDatabase.MIGRATION_7_8)
        db.query("SELECT id, exercise_type FROM exercises ORDER BY id ASC").use { cursor ->
            assertEquals(2, cursor.count)
            assertTrue(cursor.moveToFirst())
            assertEquals("bench", cursor.getString(0))
            assertEquals("REPS", cursor.getString(1))
            assertTrue(cursor.moveToNext())
            assertEquals("plank", cursor.getString(0))
            assertEquals("TIME", cursor.getString(1))
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate8To9() {
        helper.createDatabase(testDbName, 8).close()
        helper.runMigrationsAndValidate(testDbName, 9, true, HimmaDatabase.MIGRATION_8_9).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate9To10() {
        helper.createDatabase(testDbName, 9).close()
        helper.runMigrationsAndValidate(testDbName, 10, true, HimmaDatabase.MIGRATION_9_10).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate10To11() {
        helper.createDatabase(testDbName, 10).close()
        helper.runMigrationsAndValidate(testDbName, 11, true, HimmaDatabase.MIGRATION_10_11).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate11To12() {
        helper.createDatabase(testDbName, 11).close()
        helper.runMigrationsAndValidate(testDbName, 12, true, HimmaDatabase.MIGRATION_11_12).close()
    }

    @Test
    @Throws(IOException::class)
    fun migrate12To13_backfillsDefaultConversationWhenMessagesExist() {
        helper.createDatabase(testDbName, 12).apply {
            execSQL(
                """
                INSERT INTO ai_chat_messages (id, role, content, actions_summary_json, is_error, created_at)
                VALUES ('m1', 'USER', 'Plan my upper body day', '[]', 0, 5000)
                """.trimIndent(),
            )
            close()
        }
        val db = helper.runMigrationsAndValidate(testDbName, 13, true, HimmaDatabase.MIGRATION_12_13)
        db.query("SELECT id, title FROM ai_conversations WHERE id = 'default_conv'").use { cursor ->
            assertEquals(1, cursor.count)
            assertTrue(cursor.moveToFirst())
            assertEquals("default_conv", cursor.getString(0))
            assertEquals("Plan my upper body day", cursor.getString(1))
        }
        db.query("SELECT conversation_id FROM ai_chat_messages WHERE id = 'm1'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("default_conv", cursor.getString(0))
        }
        db.close()
    }

    @Test
    @Throws(IOException::class)
    fun migrateAll_1To13() {
        helper.createDatabase(testDbName, 1).close()
        Room.databaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            HimmaDatabase::class.java,
            testDbName,
        )
            .addMigrations(*HimmaDatabase.MIGRATIONS)
            .build()
            .apply {
                openHelper.writableDatabase.close()
                close()
            }
    }
}
