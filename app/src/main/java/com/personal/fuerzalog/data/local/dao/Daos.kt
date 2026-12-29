package com.personal.fuerzalog.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.personal.fuerzalog.data.local.entity.BodyMeasurementEntity
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineEntity
import com.personal.fuerzalog.data.local.entity.RoutineExerciseEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSessionEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExerciseDao {

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    fun observeAll(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises ORDER BY name ASC")
    suspend fun getAll(): List<ExerciseEntity>

    @Query("SELECT * FROM exercises WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): ExerciseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<ExerciseEntity>)

    @Update
    suspend fun update(entity: ExerciseEntity)

    @Query("UPDATE exercises SET pinnedNote = :note WHERE id = :id")
    suspend fun updatePinnedNote(id: Long, note: String)

    @Delete
    suspend fun delete(entity: ExerciseEntity)

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    @Query("DELETE FROM exercises")
    suspend fun deleteAll()
}

@Dao
interface RoutineDao {

    @Query("SELECT * FROM routines ORDER BY updatedAt DESC, name ASC")
    fun observeAllRoutines(): Flow<List<RoutineEntity>>

    @Query("SELECT * FROM routines ORDER BY updatedAt DESC, name ASC")
    suspend fun getAllRoutines(): List<RoutineEntity>

    @Query("SELECT * FROM routines WHERE id = :id LIMIT 1")
    suspend fun getRoutineById(id: Long): RoutineEntity?

    @Query("SELECT * FROM routine_exercises WHERE routineId = :routineId ORDER BY orderIndex ASC")
    suspend fun getRoutineExercises(routineId: Long): List<RoutineExerciseEntity>

    @Query("SELECT * FROM routine_exercises ORDER BY routineId ASC, orderIndex ASC")
    suspend fun getAllRoutineExercises(): List<RoutineExerciseEntity>

    @Query("SELECT * FROM routine_exercises ORDER BY routineId ASC, orderIndex ASC")
    fun observeAllRoutineExercises(): Flow<List<RoutineExerciseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: RoutineEntity): Long

    @Update
    suspend fun updateRoutine(routine: RoutineEntity)

    @Query("DELETE FROM routines WHERE id = :routineId")
    suspend fun deleteRoutine(routineId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercise(item: RoutineExerciseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    suspend fun deleteRoutineExercisesFor(routineId: Long)

    @Query("DELETE FROM routine_exercises")
    suspend fun deleteAllRoutineExercises()

    @Query("DELETE FROM routines")
    suspend fun deleteAllRoutines()

    @Transaction
    suspend fun replaceRoutineExercises(routineId: Long, items: List<RoutineExerciseEntity>) {
        deleteRoutineExercisesFor(routineId)
        if (items.isNotEmpty()) {
            insertRoutineExercises(
                items.mapIndexed { index, item ->
                    item.copy(
                        id = 0,
                        routineId = routineId,
                        orderIndex = index
                    )
                }
            )
        }
    }
}

@Dao
interface WorkoutDao {

    @Query("SELECT * FROM workout_sessions WHERE finishedAt IS NOT NULL ORDER BY startedAt DESC")
    fun observeCompletedSessions(): Flow<List<WorkoutSessionEntity>>

    @Query("SELECT * FROM workout_sessions ORDER BY startedAt DESC")
    suspend fun getAllSessions(): List<WorkoutSessionEntity>

    @Query("SELECT * FROM workout_sessions WHERE id = :id LIMIT 1")
    suspend fun getSessionById(id: Long): WorkoutSessionEntity?

    @Query("SELECT * FROM workout_sets WHERE sessionId = :sessionId ORDER BY setOrder ASC, id ASC")
    suspend fun getSetsForSession(sessionId: Long): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets ORDER BY completedAt ASC, setOrder ASC, id ASC")
    suspend fun getAllSets(): List<WorkoutSetEntity>

    @Query("SELECT * FROM workout_sets ORDER BY completedAt ASC, setOrder ASC, id ASC")
    fun observeAllSets(): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY completedAt DESC, setOrder ASC")
    fun observeSetsForExercise(exerciseId: Long): Flow<List<WorkoutSetEntity>>

    @Query("SELECT * FROM workout_sets WHERE exerciseId = :exerciseId ORDER BY completedAt DESC, setOrder ASC LIMIT :limit")
    suspend fun getLastSetsForExercise(exerciseId: Long, limit: Int = 20): List<WorkoutSetEntity>

    @Query(
        """
        SELECT ws.* FROM workout_sets ws
        INNER JOIN workout_sessions s ON s.id = ws.sessionId
        WHERE ws.exerciseId = :exerciseId
          AND ws.isCompleted = 1
          AND s.finishedAt IS NOT NULL
          AND ws.sessionId = (
              SELECT ws2.sessionId FROM workout_sets ws2
              INNER JOIN workout_sessions s2 ON s2.id = ws2.sessionId
              WHERE ws2.exerciseId = :exerciseId
                AND ws2.isCompleted = 1
                AND s2.finishedAt IS NOT NULL
              ORDER BY s2.startedAt DESC, ws2.completedAt DESC
              LIMIT 1
          )
        ORDER BY ws.setOrder ASC, ws.id ASC
        """
    )
    suspend fun getPreviousSessionSetsForExercise(exerciseId: Long): List<WorkoutSetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: WorkoutSessionEntity): Long

    @Update
    suspend fun updateSession(session: WorkoutSessionEntity)

    @Query("DELETE FROM workout_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSets(sets: List<WorkoutSetEntity>)

    @Query("DELETE FROM workout_sets")
    suspend fun deleteAllSets()

    @Query("DELETE FROM workout_sessions")
    suspend fun deleteAllSessions()

    @Transaction
    suspend fun saveCompletedWorkout(
        session: WorkoutSessionEntity,
        sets: List<WorkoutSetEntity>
    ): Long {
        val sessionId = insertSession(session)
        if (sets.isNotEmpty()) {
            insertSets(sets.map { it.copy(id = 0, sessionId = sessionId) })
        }
        return sessionId
    }
}

@Dao
interface MeasurementDao {

    @Query("SELECT * FROM body_measurements ORDER BY recordedAt DESC")
    fun observeAll(): Flow<List<BodyMeasurementEntity>>

    @Query("SELECT * FROM body_measurements ORDER BY recordedAt DESC")
    suspend fun getAll(): List<BodyMeasurementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BodyMeasurementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<BodyMeasurementEntity>)

    @Query("DELETE FROM body_measurements WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM body_measurements")
    suspend fun deleteAll()
}
