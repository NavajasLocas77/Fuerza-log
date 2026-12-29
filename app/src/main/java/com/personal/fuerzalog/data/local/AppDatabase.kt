package com.personal.fuerzalog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import com.personal.fuerzalog.domain.model.Equipment
import com.personal.fuerzalog.domain.model.MuscleGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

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

    suspend fun seedIfEmpty() {
        val dao = exerciseDao()
        if (dao.count() == 0) {
            dao.insertAll(defaultExercises())
        }
    }

    companion object {
        private const val DATABASE_NAME = "fuerzalog.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val databaseScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        databaseScope.launch {
                            INSTANCE?.seedIfEmpty()
                        }
                    }
                })
                .build()
        }

        fun defaultExercises(): List<ExerciseEntity> = listOf(
            // PECHO (CHEST) - 6
            ExerciseEntity(
                name = "Press de banca con barra",
                muscleGroup = MuscleGroup.CHEST.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "PUSH",
                defaultRestSeconds = 120
            ),
            ExerciseEntity(
                name = "Press inclinado con mancuernas",
                muscleGroup = MuscleGroup.CHEST.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "PUSH",
                defaultRestSeconds = 90
            ),
            ExerciseEntity(
                name = "Press de banca con mancuernas",
                muscleGroup = MuscleGroup.CHEST.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "PUSH",
                defaultRestSeconds = 90
            ),
            ExerciseEntity(
                name = "Aperturas en polea alta",
                muscleGroup = MuscleGroup.CHEST.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Press de pecho en máquina",
                muscleGroup = MuscleGroup.CHEST.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "PUSH",
                defaultRestSeconds = 90
            ),
            ExerciseEntity(
                name = "Fondos en paralelas (pecho)",
                muscleGroup = MuscleGroup.CHEST.name,
                equipment = Equipment.BODYWEIGHT.name,
                rankCategory = "PUSH",
                defaultRestSeconds = 90
            ),

            // ESPALDA (BACK) - 6
            ExerciseEntity(
                name = "Dominadas",
                muscleGroup = MuscleGroup.BACK.name,
                equipment = Equipment.BODYWEIGHT.name,
                rankCategory = "PULL",
                defaultRestSeconds = 120
            ),
            ExerciseEntity(
                name = "Remo con barra",
                muscleGroup = MuscleGroup.BACK.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "PULL",
                defaultRestSeconds = 120
            ),
            ExerciseEntity(
                name = "Jalón al pecho en polea",
                muscleGroup = MuscleGroup.BACK.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "PULL",
                defaultRestSeconds = 90
            ),
            ExerciseEntity(
                name = "Remo sentado en polea",
                muscleGroup = MuscleGroup.BACK.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "PULL",
                defaultRestSeconds = 90
            ),
            ExerciseEntity(
                name = "Remo con mancuerna a una mano",
                muscleGroup = MuscleGroup.BACK.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "PULL",
                defaultRestSeconds = 75
            ),
            ExerciseEntity(
                name = "Peso muerto convencional",
                muscleGroup = MuscleGroup.BACK.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "PULL",
                defaultRestSeconds = 150
            ),

            // CUÁDRICEPS (QUADS) - 5
            ExerciseEntity(
                name = "Sentadilla con barra",
                muscleGroup = MuscleGroup.QUADS.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "LEGS",
                defaultRestSeconds = 150
            ),
            ExerciseEntity(
                name = "Prensa de piernas",
                muscleGroup = MuscleGroup.QUADS.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "LEGS",
                defaultRestSeconds = 120
            ),
            ExerciseEntity(
                name = "Sentadilla búlgara con mancuernas",
                muscleGroup = MuscleGroup.QUADS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "LEGS",
                defaultRestSeconds = 90
            ),
            ExerciseEntity(
                name = "Extensión de cuádriceps en máquina",
                muscleGroup = MuscleGroup.QUADS.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Zancadas caminando",
                muscleGroup = MuscleGroup.QUADS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "LEGS",
                defaultRestSeconds = 90
            ),

            // ISQUIOTIBIALES (HAMSTRINGS) - 4
            ExerciseEntity(
                name = "Peso muerto rumano con barra",
                muscleGroup = MuscleGroup.HAMSTRINGS.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "LEGS",
                defaultRestSeconds = 120
            ),
            ExerciseEntity(
                name = "Curl femoral tumbado",
                muscleGroup = MuscleGroup.HAMSTRINGS.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Curl femoral sentado",
                muscleGroup = MuscleGroup.HAMSTRINGS.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Peso muerto rumano con mancuernas",
                muscleGroup = MuscleGroup.HAMSTRINGS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "LEGS",
                defaultRestSeconds = 90
            ),

            // GLÚTEOS (GLUTES) - 3
            ExerciseEntity(
                name = "Hip thrust con barra",
                muscleGroup = MuscleGroup.GLUTES.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "LEGS",
                defaultRestSeconds = 120
            ),
            ExerciseEntity(
                name = "Abducción de cadera en máquina",
                muscleGroup = MuscleGroup.GLUTES.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Patada de glúteo en polea",
                muscleGroup = MuscleGroup.GLUTES.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),

            // GEMELOS / PANTORRILLAS (CALVES) - 2
            ExerciseEntity(
                name = "Elevación de gemelos de pie",
                muscleGroup = MuscleGroup.CALVES.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Elevación de gemelos sentado",
                muscleGroup = MuscleGroup.CALVES.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),

            // HOMBROS (SHOULDERS) - 5
            ExerciseEntity(
                name = "Press militar con barra",
                muscleGroup = MuscleGroup.SHOULDERS.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "PUSH",
                defaultRestSeconds = 120
            ),
            ExerciseEntity(
                name = "Press de hombros con mancuernas",
                muscleGroup = MuscleGroup.SHOULDERS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "PUSH",
                defaultRestSeconds = 90
            ),
            ExerciseEntity(
                name = "Elevaciones laterales con mancuernas",
                muscleGroup = MuscleGroup.SHOULDERS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Elevaciones laterales en polea",
                muscleGroup = MuscleGroup.SHOULDERS.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Face pull en polea",
                muscleGroup = MuscleGroup.SHOULDERS.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),

            // BÍCEPS (BICEPS) - 4
            ExerciseEntity(
                name = "Curl de bíceps con barra",
                muscleGroup = MuscleGroup.BICEPS.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Curl alterno con mancuernas",
                muscleGroup = MuscleGroup.BICEPS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Curl martillo con mancuernas",
                muscleGroup = MuscleGroup.BICEPS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Curl de bíceps en polea",
                muscleGroup = MuscleGroup.BICEPS.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),

            // TRÍCEPS (TRICEPS) - 4
            ExerciseEntity(
                name = "Extensión de tríceps en polea con cuerda",
                muscleGroup = MuscleGroup.TRICEPS.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Press francés con barra Z",
                muscleGroup = MuscleGroup.TRICEPS.name,
                equipment = Equipment.BARBELL.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 75
            ),
            ExerciseEntity(
                name = "Extensión de tríceps sobre cabeza",
                muscleGroup = MuscleGroup.TRICEPS.name,
                equipment = Equipment.DUMBBELL.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Fondos entre bancos",
                muscleGroup = MuscleGroup.TRICEPS.name,
                equipment = Equipment.BODYWEIGHT.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),

            // CORE (CORE) - 4
            ExerciseEntity(
                name = "Plancha abdominal",
                muscleGroup = MuscleGroup.CORE.name,
                equipment = Equipment.BODYWEIGHT.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Crunch en polea alta",
                muscleGroup = MuscleGroup.CORE.name,
                equipment = Equipment.CABLE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Elevación de piernas colgado",
                muscleGroup = MuscleGroup.CORE.name,
                equipment = Equipment.BODYWEIGHT.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),
            ExerciseEntity(
                name = "Rueda abdominal",
                muscleGroup = MuscleGroup.CORE.name,
                equipment = Equipment.BODYWEIGHT.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 60
            ),

            // CARDIO (CARDIO) - 2
            ExerciseEntity(
                name = "Caminadora inclinada",
                muscleGroup = MuscleGroup.CARDIO.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 0
            ),
            ExerciseEntity(
                name = "Bicicleta estática",
                muscleGroup = MuscleGroup.CARDIO.name,
                equipment = Equipment.MACHINE.name,
                rankCategory = "ISOLATION",
                defaultRestSeconds = 0
            )
        )
    }
}
