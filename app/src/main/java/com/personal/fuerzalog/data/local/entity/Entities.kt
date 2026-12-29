package com.personal.fuerzalog.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercises",
    indices = [Index(value = ["muscleGroup"])]
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val rankCategory: String,
    val pinnedNote: String = "",
    val defaultRestSeconds: Int = 90,
    val isCustom: Boolean = false
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val folder: String = "General",
    val notes: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["routineId"]),
        Index(value = ["exerciseId"])
    ]
)
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val restSeconds: Int = 90,
    val supersetGroup: Int? = null
)

@Entity(
    tableName = "workout_sessions",
    indices = [Index(value = ["startedAt"])]
)
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineId: Long? = null,
    val routineName: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val durationSeconds: Int = 0,
    val notes: String = "",
    val totalVolumeKg: Double = 0.0
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["exerciseId", "completedAt"]),
        Index(value = ["sessionId"])
    ]
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: Long,
    val exerciseId: Long,
    val exerciseName: String,
    val setOrder: Int,
    val weightKg: Double,
    val reps: Int,
    val rpe: Double? = null,
    val setType: String = "NORMAL",
    val supersetGroup: Int? = null,
    val isCompleted: Boolean = true,
    val isPr: Boolean = false,
    val completedAt: Long
)

@Entity(
    tableName = "body_measurements",
    indices = [Index(value = ["recordedAt"])]
)
data class BodyMeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val recordedAt: Long,
    val bodyWeightKg: Double? = null,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val thighCm: Double? = null,
    val bodyFatPct: Double? = null,
    val notes: String = ""
)

data class RoutineExerciseWithDetails(
    val item: RoutineExerciseEntity,
    val exercise: ExerciseEntity
)

data class RoutineWithExercises(
    val routine: RoutineEntity,
    val exercises: List<RoutineExerciseWithDetails>
)

data class WorkoutWithSets(
    val session: WorkoutSessionEntity,
    val sets: List<WorkoutSetEntity>
)
