package com.personal.fuerzalog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.personal.fuerzalog.data.local.dao.ExerciseDao
import com.personal.fuerzalog.data.local.dao.MeasurementDao
import com.personal.fuerzalog.data.local.dao.RoutineDao
import com.personal.fuerzalog.data.local.dao.WorkoutDao
import com.personal.fuerzalog.data.local.entity.BodyMeasurementEntity
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineEntity
import com.personal.fuerzalog.data.local.entity.RoutineExerciseEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSessionEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        BodyMeasurementEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun exerciseDao(): ExerciseDao
    abstract fun routineDao(): RoutineDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun measurementDao(): MeasurementDao

    /**
     * Sincronización segura y atómica de la biblioteca de ejercicios:
     * 1) Limpia duplicados heredados (sin borrar ejercicios usados en rutinas).
     * 2) Agrega cualquier ejercicio nuevo de ExerciseSeedData (253 ejercicios) sin borrar los personalizados.
     */
    suspend fun seedIfEmpty() = seedMutex.withLock {
        val dao = exerciseDao()
        val existing = dao.getAll()

        // 1. Deduplicar por nombre normalizado manteniendo el id más bajo
        val keptByName = mutableMapOf<String, ExerciseEntity>()
        val duplicates = mutableListOf<ExerciseEntity>()
        for (ex in existing.sortedBy { it.id }) {
            val key = ex.name.trim().lowercase()
            if (key in keptByName) {
                duplicates.add(ex)
            } else {
                keptByName[key] = ex
            }
        }
        for (dup in duplicates) {
            runCatching { dao.delete(dup) }
        }

        // 2. Insertar únicamente los ejercicios que aún no existen
        val missing = defaultExercises().filter { seed ->
            seed.name.trim().lowercase() !in keptByName
        }
        if (missing.isNotEmpty()) {
            dao.insertAll(missing)
        }
    }

    companion object {
        private const val DATABASE_NAME = "fuerzalog.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val seedMutex = Mutex()

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                DATABASE_NAME
            ).build()
        }

        fun defaultExercises(): List<ExerciseEntity> = ExerciseSeedData.allExercises
    }
}
