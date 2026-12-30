package com.personal.fuerzalog.data.repository

import com.personal.fuerzalog.data.backup.BackupExporter
import com.personal.fuerzalog.data.backup.BackupImporter
import com.personal.fuerzalog.data.backup.ImportSummary
import com.personal.fuerzalog.data.local.AppDatabase
import com.personal.fuerzalog.data.local.entity.BodyMeasurementEntity
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineEntity
import com.personal.fuerzalog.data.local.entity.RoutineExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineExerciseWithDetails
import com.personal.fuerzalog.data.local.entity.RoutineWithExercises
import com.personal.fuerzalog.data.local.entity.WorkoutSessionEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSetEntity
import com.personal.fuerzalog.data.local.entity.WorkoutWithSets
import com.personal.fuerzalog.data.local.preferences.RestTimerPrefData
import com.personal.fuerzalog.data.local.preferences.UserPreferences
import com.personal.fuerzalog.domain.model.AlarmSoundMode
import com.personal.fuerzalog.domain.model.AppThemeMode
import com.personal.fuerzalog.domain.model.DifficultyLevel
import com.personal.fuerzalog.domain.model.EquipmentAccess
import com.personal.fuerzalog.domain.model.PlateInventoryItem
import com.personal.fuerzalog.domain.model.TrainingGoal
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.model.UserSex
import com.personal.fuerzalog.domain.model.WeightUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.io.InputStream
import java.io.OutputStream

class GymRepository(
    private val database: AppDatabase,
    private val preferences: UserPreferences
) {
    private val exerciseDao = database.exerciseDao()
    private val routineDao = database.routineDao()
    private val workoutDao = database.workoutDao()
    private val measurementDao = database.measurementDao()

    // Preferencias y temporizador
    val settingsFlow: Flow<UserSettingsData> = preferences.settingsFlow
    val restTimerFlow: Flow<RestTimerPrefData> = preferences.restTimerFlow
    val activeWorkoutJsonFlow: Flow<String?> = preferences.activeWorkoutJsonFlow

    suspend fun saveActiveWorkoutJson(value: String?) = preferences.saveActiveWorkoutJson(value)

    suspend fun ensureSeeded() {
        database.seedIfEmpty()
    }

    // Ejercicios
    fun observeExercises(): Flow<List<ExerciseEntity>> = exerciseDao.observeAll()
    suspend fun getExercises(): List<ExerciseEntity> = exerciseDao.getAll()
    suspend fun getExerciseById(id: Long): ExerciseEntity? = exerciseDao.getById(id)
    suspend fun saveExercise(entity: ExerciseEntity): Long = exerciseDao.insert(entity)
    suspend fun updateExercise(entity: ExerciseEntity) = exerciseDao.update(entity)
    suspend fun updateExercisePinnedNote(id: Long, note: String) = exerciseDao.updatePinnedNote(id, note)
    suspend fun deleteExercise(entity: ExerciseEntity) = exerciseDao.delete(entity)

    // Rutinas
    fun observeRoutines(): Flow<List<RoutineEntity>> = routineDao.observeAllRoutines()
    suspend fun getRoutineById(id: Long): RoutineEntity? = routineDao.getRoutineById(id)
    suspend fun getRoutineExercises(routineId: Long): List<RoutineExerciseEntity> =
        routineDao.getRoutineExercises(routineId)

    fun observeRoutinesWithExercises(): Flow<List<RoutineWithExercises>> {
        return combine(
            routineDao.observeAllRoutines(),
            routineDao.observeAllRoutineExercises(),
            exerciseDao.observeAll()
        ) { routines, routineExercises, exercises ->
            val exercisesById = exercises.associateBy { it.id }
            val itemsByRoutine = routineExercises.groupBy { it.routineId }

            routines.map { routine ->
                val details = itemsByRoutine[routine.id]
                    .orEmpty()
                    .sortedBy { it.orderIndex }
                    .mapNotNull { item ->
                        val ex = exercisesById[item.exerciseId] ?: return@mapNotNull null
                        RoutineExerciseWithDetails(item = item, exercise = ex)
                    }
                RoutineWithExercises(routine = routine, exercises = details)
            }
        }
    }

    suspend fun saveRoutine(
        routine: RoutineEntity,
        items: List<RoutineExerciseEntity>
    ): Long {
        val now = System.currentTimeMillis()
        val routineId = if (routine.id == 0L) {
            routineDao.insertRoutine(routine.copy(createdAt = now, updatedAt = now))
        } else {
            routineDao.updateRoutine(routine.copy(updatedAt = now))
            routine.id
        }
        routineDao.replaceRoutineExercises(routineId, items)
        return routineId
    }

    suspend fun deleteRoutine(routineId: Long) = routineDao.deleteRoutine(routineId)

    // Sesiones e historial
    fun observeCompletedSessions(): Flow<List<WorkoutSessionEntity>> =
        workoutDao.observeCompletedSessions()

    fun observeWorkoutsWithSets(): Flow<List<WorkoutWithSets>> {
        return combine(
            workoutDao.observeCompletedSessions(),
            workoutDao.observeAllSets()
        ) { sessions, sets ->
            val setsBySession = sets.groupBy { it.sessionId }
            sessions.map { session ->
                WorkoutWithSets(
                    session = session,
                    sets = setsBySession[session.id].orEmpty().sortedBy { it.setOrder }
                )
            }
        }
    }

    suspend fun getSessionById(id: Long): WorkoutSessionEntity? = workoutDao.getSessionById(id)
    suspend fun getSetsForSession(sessionId: Long): List<WorkoutSetEntity> =
        workoutDao.getSetsForSession(sessionId)

    suspend fun getAllSets(): List<WorkoutSetEntity> = workoutDao.getAllSets()

    fun observeSetsForExercise(exerciseId: Long): Flow<List<WorkoutSetEntity>> =
        workoutDao.observeSetsForExercise(exerciseId)

    suspend fun getLastSetsForExercise(exerciseId: Long, limit: Int = 20): List<WorkoutSetEntity> =
        workoutDao.getLastSetsForExercise(exerciseId, limit)

    suspend fun getPreviousSessionSetsForExercise(exerciseId: Long): List<WorkoutSetEntity> =
        workoutDao.getPreviousSessionSetsForExercise(exerciseId)

    suspend fun saveCompletedWorkout(
        session: WorkoutSessionEntity,
        sets: List<WorkoutSetEntity>
    ): Long = workoutDao.saveCompletedWorkout(session, sets)

    suspend fun deleteSession(sessionId: Long) = workoutDao.deleteSession(sessionId)

    // Medidas corporales
    fun observeMeasurements(): Flow<List<BodyMeasurementEntity>> = measurementDao.observeAll()
    suspend fun saveMeasurement(entity: BodyMeasurementEntity): Long = measurementDao.insert(entity)
    suspend fun deleteMeasurement(id: Long) = measurementDao.delete(id)

    // Ajustes
    suspend fun updateUnit(unit: WeightUnit) = preferences.updateUnit(unit)
    suspend fun updateDefaultRestSeconds(seconds: Int) = preferences.updateDefaultRestSeconds(seconds)
    suspend fun updateDefaultBarWeightKg(weightKg: Double) = preferences.updateDefaultBarWeightKg(weightKg)
    suspend fun updateKeepScreenOn(enabled: Boolean) = preferences.updateKeepScreenOn(enabled)
    suspend fun updateShowRpe(enabled: Boolean) = preferences.updateShowRpe(enabled)
    suspend fun updateBodyWeightKg(weightKg: Double) = preferences.updateBodyWeightKg(weightKg)
    suspend fun updateUserSex(sex: UserSex) = preferences.updateUserSex(sex)
    suspend fun updateThemeMode(mode: AppThemeMode) = preferences.updateThemeMode(mode)
    suspend fun updateTrainingProfile(
        difficulty: DifficultyLevel,
        goal: TrainingGoal,
        equipmentAccess: Set<EquipmentAccess>,
        daysPerWeek: Int,
        markOnboardingDone: Boolean = true
    ) = preferences.updateTrainingProfile(difficulty, goal, equipmentAccess, daysPerWeek, markOnboardingDone)
    suspend fun setOnboardingCompleted(completed: Boolean) = preferences.setOnboardingCompleted(completed)
    suspend fun updateAlarmSound(mode: AlarmSoundMode, customUri: String? = null) =
        preferences.updateAlarmSound(mode, customUri)
    suspend fun updatePlateInventory(items: List<PlateInventoryItem>) = preferences.updatePlateInventory(items)
    suspend fun saveRestTimerState(
        isRunning: Boolean,
        endElapsedRealtimeMs: Long,
        totalDurationMs: Long,
        exerciseName: String
    ) = preferences.saveRestTimerState(isRunning, endElapsedRealtimeMs, totalDurationMs, exerciseName)

    // Respaldo (JSON y CSV)
    suspend fun exportJson(outputStream: OutputStream): Result<Int> =
        BackupExporter.exportJson(database, outputStream)

    suspend fun exportCsv(outputStream: OutputStream): Result<Int> =
        BackupExporter.exportCsv(database, outputStream)

    suspend fun importJson(
        inputStream: InputStream,
        replaceExisting: Boolean = false
    ): Result<ImportSummary> = BackupImporter.importJson(database, inputStream, replaceExisting)

    suspend fun importCsv(inputStream: InputStream): Result<ImportSummary> =
        BackupImporter.importCsv(database, inputStream)
}
