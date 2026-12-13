# ==============================================================================
# Himma (هِمّة) — R8 / ProGuard Rules
# ==============================================================================

# Preserve line numbers for readable crash stack traces without leaking source paths
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# ------------------------------------------------------------------------------
# Kotlinx Serialization (@Serializable DTOs & Backup/Update models)
# ------------------------------------------------------------------------------
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keep,includedescriptorclasses class com.himma.app.domain.model.**$$serializer { *; }
-keepclassmembers class com.himma.app.domain.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.himma.app.domain.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.himma.app.core.updater.**$$serializer { *; }
-keepclassmembers class com.himma.app.core.updater.** {
    *** Companion;
}
-keepclasseswithmembers class com.himma.app.core.updater.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.himma.app.core.database.SeedExerciseDto$$serializer { *; }
-keepclassmembers class com.himma.app.core.database.SeedExerciseDto {
    *** Companion;
}
-keepclasseswithmembers class com.himma.app.core.database.SeedExerciseDto {
    kotlinx.serialization.KSerializer serializer(...);
}

# ------------------------------------------------------------------------------
# Hilt + WorkManager (@HiltWorker)
# ------------------------------------------------------------------------------
-keep class com.himma.app.core.backup.AutoBackupWorker {
    <init>(...);
}

# ------------------------------------------------------------------------------
# Room Database Projections & Entities
# ------------------------------------------------------------------------------
-keep class com.himma.app.core.database.dao.** { *; }
-keep class com.himma.app.core.database.entity.** { *; }
