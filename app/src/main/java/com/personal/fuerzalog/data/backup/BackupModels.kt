package com.personal.fuerzalog.data.backup

import com.personal.fuerzalog.data.local.entity.BodyMeasurementEntity
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineEntity
import com.personal.fuerzalog.data.local.entity.RoutineExerciseEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSessionEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSetEntity
import kotlinx.serialization.Serializable

@Serializable
data class FullBackupPayload(
    val version: Int = 1,
    val exportedAt: Long,
    val exercises: List<ExerciseBackupDto> = emptyList(),
    val routines: List<RoutineBackupDto> = emptyList(),
    val routineExercises: List<RoutineExerciseBackupDto> = emptyList(),
    val sessions: List<WorkoutSessionBackupDto> = emptyList(),
    val sets: List<WorkoutSetBackupDto> = emptyList(),
    val measurements: List<BodyMeasurementBackupDto> = emptyList()
)

@Serializable
data class ExerciseBackupDto(
    val id: Long,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val rankCategory: String,
    val pinnedNote: String = "",
    val defaultRestSeconds: Int = 90,
    val isCustom: Boolean = false
)

@Serializable
data class RoutineBackupDto(
    val id: Long,
    val name: String,
    val folder: String = "General",
    val notes: String = "",
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class RoutineExerciseBackupDto(
    val id: Long,
    val routineId: Long,
    val exerciseId: Long,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val restSeconds: Int = 90,
    val supersetGroup: Int? = null
)

@Serializable
data class WorkoutSessionBackupDto(
    val id: Long,
    val routineId: Long? = null,
    val routineName: String,
    val startedAt: Long,
    val finishedAt: Long? = null,
    val durationSeconds: Int = 0,
    val notes: String = "",
    val totalVolumeKg: Double = 0.0
)

@Serializable
data class WorkoutSetBackupDto(
    val id: Long,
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

@Serializable
data class BodyMeasurementBackupDto(
    val id: Long,
    val recordedAt: Long,
    val bodyWeightKg: Double? = null,
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val armCm: Double? = null,
    val thighCm: Double? = null,
    val bodyFatPct: Double? = null,
    val notes: String = ""
)

internal fun ExerciseEntity.toBackupDto() = ExerciseBackupDto(
    id = id,
    name = name,
    muscleGroup = muscleGroup,
    equipment = equipment,
    rankCategory = rankCategory,
    pinnedNote = pinnedNote,
    defaultRestSeconds = defaultRestSeconds,
    isCustom = isCustom
)

internal fun ExerciseBackupDto.toEntity(overrideId: Long = id) = ExerciseEntity(
    id = overrideId,
    name = name,
    muscleGroup = muscleGroup,
    equipment = equipment,
    rankCategory = rankCategory,
    pinnedNote = pinnedNote,
    defaultRestSeconds = defaultRestSeconds,
    isCustom = isCustom
)

internal fun RoutineEntity.toBackupDto() = RoutineBackupDto(
    id = id,
    name = name,
    folder = folder,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

internal fun RoutineBackupDto.toEntity(overrideId: Long = id) = RoutineEntity(
    id = overrideId,
    name = name,
    folder = folder,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt
)

internal fun RoutineExerciseEntity.toBackupDto() = RoutineExerciseBackupDto(
    id = id,
    routineId = routineId,
    exerciseId = exerciseId,
    orderIndex = orderIndex,
    targetSets = targetSets,
    targetRepsMin = targetRepsMin,
    targetRepsMax = targetRepsMax,
    restSeconds = restSeconds,
    supersetGroup = supersetGroup
)

internal fun RoutineExerciseBackupDto.toEntity(
    overrideId: Long = id,
    overrideRoutineId: Long = routineId,
    overrideExerciseId: Long = exerciseId
) = RoutineExerciseEntity(
    id = overrideId,
    routineId = overrideRoutineId,
    exerciseId = overrideExerciseId,
    orderIndex = orderIndex,
    targetSets = targetSets,
    targetRepsMin = targetRepsMin,
    targetRepsMax = targetRepsMax,
    restSeconds = restSeconds,
    supersetGroup = supersetGroup
)

internal fun WorkoutSessionEntity.toBackupDto() = WorkoutSessionBackupDto(
    id = id,
    routineId = routineId,
    routineName = routineName,
    startedAt = startedAt,
    finishedAt = finishedAt,
    durationSeconds = durationSeconds,
    notes = notes,
    totalVolumeKg = totalVolumeKg
)

internal fun WorkoutSessionBackupDto.toEntity(
    overrideId: Long = id,
    overrideRoutineId: Long? = routineId
) = WorkoutSessionEntity(
    id = overrideId,
    routineId = overrideRoutineId,
    routineName = routineName,
    startedAt = startedAt,
    finishedAt = finishedAt,
    durationSeconds = durationSeconds,
    notes = notes,
    totalVolumeKg = totalVolumeKg
)

internal fun WorkoutSetEntity.toBackupDto() = WorkoutSetBackupDto(
    id = id,
    sessionId = sessionId,
    exerciseId = exerciseId,
    exerciseName = exerciseName,
    setOrder = setOrder,
    weightKg = weightKg,
    reps = reps,
    rpe = rpe,
    setType = setType,
    supersetGroup = supersetGroup,
    isCompleted = isCompleted,
    isPr = isPr,
    completedAt = completedAt
)

internal fun WorkoutSetBackupDto.toEntity(
    overrideId: Long = id,
    overrideSessionId: Long = sessionId,
    overrideExerciseId: Long = exerciseId
) = WorkoutSetEntity(
    id = overrideId,
    sessionId = overrideSessionId,
    exerciseId = overrideExerciseId,
    exerciseName = exerciseName,
    setOrder = setOrder,
    weightKg = weightKg,
    reps = reps,
    rpe = rpe,
    setType = setType,
    supersetGroup = supersetGroup,
    isCompleted = isCompleted,
    isPr = isPr,
    completedAt = completedAt
)

internal fun BodyMeasurementEntity.toBackupDto() = BodyMeasurementBackupDto(
    id = id,
    recordedAt = recordedAt,
    bodyWeightKg = bodyWeightKg,
    waistCm = waistCm,
    chestCm = chestCm,
    armCm = armCm,
    thighCm = thighCm,
    bodyFatPct = bodyFatPct,
    notes = notes
)

internal fun BodyMeasurementBackupDto.toEntity(overrideId: Long = id) = BodyMeasurementEntity(
    id = overrideId,
    recordedAt = recordedAt,
    bodyWeightKg = bodyWeightKg,
    waistCm = waistCm,
    chestCm = chestCm,
    armCm = armCm,
    thighCm = thighCm,
    bodyFatPct = bodyFatPct,
    notes = notes
)
