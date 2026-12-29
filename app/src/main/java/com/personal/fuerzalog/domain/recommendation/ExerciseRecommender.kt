package com.personal.fuerzalog.domain.recommendation

import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineEntity
import com.personal.fuerzalog.data.local.entity.RoutineExerciseEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSessionEntity
import com.personal.fuerzalog.domain.model.DifficultyLevel
import com.personal.fuerzalog.domain.model.Equipment
import com.personal.fuerzalog.domain.model.EquipmentAccess
import com.personal.fuerzalog.domain.model.ForceType
import com.personal.fuerzalog.domain.model.MovementPattern
import com.personal.fuerzalog.domain.model.MuscleGroup
import com.personal.fuerzalog.domain.model.TrainingGoal
import com.personal.fuerzalog.domain.model.UserSettingsData
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

data class ExerciseTaxonomy(
    val pattern: MovementPattern,
    val forceType: ForceType,
    val difficulty: DifficultyLevel,
    val isCompound: Boolean
)

data class GeneratedRoutinePlan(
    val routine: RoutineEntity,
    val items: List<RoutineExerciseEntity>
)

object ExerciseRecommender {

    /**
     * Calcula la racha real de días consecutivos entrenados desde el historial.
     * Permite que el usuario haya entrenado hoy o ayer para mantener la racha viva.
     */
    fun calculateStreakDays(sessions: List<WorkoutSessionEntity>): Int {
        if (sessions.isEmpty()) return 0
        val zone = ZoneId.systemDefault()
        val trainedDates = sessions.map {
            Instant.ofEpochMilli(it.startedAt).atZone(zone).toLocalDate()
        }.toSortedSet(compareByDescending { it })

        val today = LocalDate.now(zone)
        val latest = trainedDates.first()
        if (latest.isBefore(today.minusDays(1))) return 0

        var streak = 0
        var cursor = latest
        for (date in trainedDates) {
            if (date == cursor) {
                streak++
                cursor = cursor.minusDays(1)
            } else if (date.isBefore(cursor)) {
                break
            }
        }
        return streak
    }

    /**
     * Infiere patrón de movimiento, tipo de fuerza, nivel y mecánica para cualquier ejercicio
     * sin necesidad de migrar ni borrar la base de datos del usuario.
     */
    fun inferTaxonomy(exercise: ExerciseEntity): ExerciseTaxonomy {
        val name = exercise.name.lowercase()
        val muscle = runCatching { MuscleGroup.valueOf(exercise.muscleGroup) }.getOrDefault(MuscleGroup.CORE)
        val equipment = runCatching { Equipment.valueOf(exercise.equipment) }.getOrDefault(Equipment.OTHER)
        val isCompound = exercise.rankCategory in setOf("PUSH", "PULL", "LEGS")

        val pattern = when {
            muscle == MuscleGroup.CARDIO || name.contains("carrera") || name.contains("cinta") ||
                name.contains("bici") || name.contains("elíptica") || name.contains("cuerda") ||
                name.contains("burpee") || name.contains("sprint") -> MovementPattern.LOCOMOTION
            name.contains("paseo del granjero") || name.contains("carry") || name.contains("acarreo") -> MovementPattern.CARRY
            name.contains("pallof") || name.contains("plancha") || name.contains("dead bug") ||
                name.contains("hollow") || name.contains("rueda") -> MovementPattern.CORE_ANTI_ROTATION
            name.contains("twist") || name.contains("woodchopper") || name.contains("bicicleta") ||
                name.contains("rotac") -> MovementPattern.ROTATION
            name.contains("zancada") || name.contains("búlgara") || name.contains("step-up") ||
                name.contains("estocada") -> MovementPattern.LUNGE
            name.contains("peso muerto") || name.contains("hip thrust") || name.contains("puente") ||
                name.contains("buenos días") || name.contains("swing") || name.contains("hiperextensión") -> MovementPattern.HIP_HINGE
            name.contains("sentadilla") || name.contains("prensa") || name.contains("hack") ||
                name.contains("péndulo") -> MovementPattern.SQUAT
            name.contains("dominada") || name.contains("jalón") || name.contains("pull-up") ||
                name.contains("chin-up") -> MovementPattern.VERTICAL_PULL
            name.contains("remo") || name.contains("face pull") -> MovementPattern.HORIZONTAL_PULL
            (muscle == MuscleGroup.SHOULDERS && name.contains("press")) || name.contains("arnold") ||
                name.contains("pica") -> MovementPattern.VERTICAL_PUSH
            muscle == MuscleGroup.CHEST && (name.contains("press") || name.contains("flexi") ||
                name.contains("fondo")) -> MovementPattern.HORIZONTAL_PUSH
            else -> MovementPattern.ISOLATION
        }

        val forceType = when (pattern) {
            MovementPattern.HORIZONTAL_PUSH, MovementPattern.VERTICAL_PUSH -> ForceType.PUSH
            MovementPattern.HORIZONTAL_PULL, MovementPattern.VERTICAL_PULL -> ForceType.PULL
            MovementPattern.CORE_ANTI_ROTATION -> ForceType.ISOMETRIC
            MovementPattern.LOCOMOTION, MovementPattern.CARRY, MovementPattern.ROTATION -> ForceType.MIXED
            else -> if (muscle in setOf(MuscleGroup.BICEPS, MuscleGroup.BACK, MuscleGroup.HAMSTRINGS)) {
                ForceType.PULL
            } else {
                ForceType.PUSH
            }
        }

        val difficulty = when {
            name.contains("pistol") || name.contains("muscle") || name.contains("nórdico") ||
                name.contains("arrancada") || name.contains("snatch") || name.contains("clean") ||
                name.contains("zercher") || name.contains("lastrad") || name.contains("anillas") ||
                name.contains("bandera") || name.contains("sissy") -> DifficultyLevel.ADVANCED
            equipment == Equipment.MACHINE || equipment == Equipment.CABLE ||
                name.contains("asistid") || name.contains("pared") ||
                name.contains("clásica") || name.contains("puente") -> DifficultyLevel.BEGINNER
            isCompound && equipment == Equipment.BARBELL -> DifficultyLevel.INTERMEDIATE
            else -> DifficultyLevel.INTERMEDIATE
        }

        return ExerciseTaxonomy(
            pattern = pattern,
            forceType = forceType,
            difficulty = difficulty,
            isCompound = isCompound
        )
    }

    fun scoreExercise(
        exercise: ExerciseEntity,
        settings: UserSettingsData
    ): Int {
        val tax = inferTaxonomy(exercise)
        val equip = runCatching { Equipment.valueOf(exercise.equipment) }.getOrDefault(Equipment.OTHER)
        val allowed = settings.equipmentAccess.flatMap { it.allowedEquipment() }.toSet()

        if (EquipmentAccess.FULL_GYM !in settings.equipmentAccess && equip !in allowed) {
            return -1
        }

        val equipScore = when {
            EquipmentAccess.FULL_GYM in settings.equipmentAccess -> 100
            equip == Equipment.BODYWEIGHT -> 85
            equip in allowed -> 100
            else -> 40
        }

        val diffGap = abs(tax.difficulty.ordinal - settings.difficultyLevel.ordinal)
        val levelScore = when {
            diffGap == 0 -> 100
            diffGap == 1 && tax.difficulty == DifficultyLevel.ADVANCED -> 45
            diffGap == 1 -> 70
            else -> 20
        }

        val goalScore = when (settings.trainingGoal) {
            TrainingGoal.STRENGTH -> when {
                tax.isCompound -> 100
                tax.pattern == MovementPattern.LOCOMOTION -> 25
                else -> 50
            }
            TrainingGoal.HYPERTROPHY -> when {
                tax.isCompound -> 92
                tax.pattern == MovementPattern.LOCOMOTION -> 30
                else -> 88
            }
            TrainingGoal.FAT_LOSS -> when {
                tax.pattern == MovementPattern.LOCOMOTION -> 100
                tax.isCompound -> 95
                else -> 60
            }
            TrainingGoal.GENERAL_FITNESS -> when {
                tax.isCompound -> 92
                tax.pattern == MovementPattern.CORE_ANTI_ROTATION -> 88
                tax.pattern == MovementPattern.LOCOMOTION -> 85
                else -> 72
            }
        }

        val compoundScore = if (tax.isCompound) 100 else 55
        return (equipScore * 0.35 + levelScore * 0.25 + goalScore * 0.30 + compoundScore * 0.10).toInt()
    }

    fun recommendedExercises(
        exercises: List<ExerciseEntity>,
        settings: UserSettingsData,
        limit: Int = 20
    ): List<ExerciseEntity> {
        return exercises
            .mapNotNull { ex ->
                val s = scoreExercise(ex, settings)
                if (s < 0) null else ex to s
            }
            .sortedWith(compareByDescending<Pair<ExerciseEntity, Int>> { it.second }.thenBy { it.first.name })
            .take(limit)
            .map { it.first }
    }

    fun splitLabelForDays(days: Int): String = when {
        days <= 3 -> "Full Body ($days días)"
        days == 4 -> "Upper / Lower (4 días)"
        else -> "Push / Pull / Legs ($days días)"
    }

    /**
     * Genera rutinas listas para entrenar en 1 toque según nivel, objetivo, equipamiento y días/semana.
     */
    fun generateSuggestedRoutines(
        exercises: List<ExerciseEntity>,
        settings: UserSettingsData
    ): List<GeneratedRoutinePlan> {
        val pool = exercises
            .mapNotNull { ex ->
                val s = scoreExercise(ex, settings)
                if (s < 0) null else ex to s
            }
            .sortedByDescending { it.second }
            .map { it.first }
            .ifEmpty { exercises }

        val goal = settings.trainingGoal
        val folder = "Sugeridas"

        fun pickForPatterns(
            patterns: List<MovementPattern>,
            usedIds: MutableSet<Long>
        ): List<RoutineExerciseEntity> {
            val result = mutableListOf<RoutineExerciseEntity>()
            patterns.forEachIndexed { idx, pattern ->
                val candidate = pool.firstOrNull { ex ->
                    ex.id !in usedIds && inferTaxonomy(ex).pattern == pattern
                } ?: pool.firstOrNull { ex -> ex.id !in usedIds }
                    ?: return@forEachIndexed
                usedIds.add(candidate.id)
                val tax = inferTaxonomy(candidate)
                val baseSets = if (tax.isCompound) goal.setsCompound else goal.setsIsolation
                val sets = if (settings.difficultyLevel == DifficultyLevel.BEGINNER) {
                    (baseSets - 1).coerceAtLeast(2)
                } else {
                    baseSets
                }
                result.add(
                    RoutineExerciseEntity(
                        routineId = 0L,
                        exerciseId = candidate.id,
                        orderIndex = idx,
                        targetSets = sets,
                        targetRepsMin = goal.repRangeMin,
                        targetRepsMax = goal.repRangeMax,
                        restSeconds = if (tax.isCompound) goal.restCompound else goal.restIsolation
                    )
                )
            }
            return result
        }

        val now = System.currentTimeMillis()
        val templates: List<Pair<String, List<MovementPattern>>> = when {
            settings.trainingDaysPerWeek <= 3 -> listOf(
                "Full Body A" to listOf(
                    MovementPattern.SQUAT,
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.HORIZONTAL_PULL,
                    MovementPattern.HIP_HINGE,
                    MovementPattern.CORE_ANTI_ROTATION
                ),
                "Full Body B" to listOf(
                    MovementPattern.HIP_HINGE,
                    MovementPattern.VERTICAL_PUSH,
                    MovementPattern.VERTICAL_PULL,
                    MovementPattern.LUNGE,
                    MovementPattern.ISOLATION
                )
            )
            settings.trainingDaysPerWeek == 4 -> listOf(
                "Torso A" to listOf(
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.HORIZONTAL_PULL,
                    MovementPattern.VERTICAL_PUSH,
                    MovementPattern.VERTICAL_PULL,
                    MovementPattern.ISOLATION
                ),
                "Pierna A" to listOf(
                    MovementPattern.SQUAT,
                    MovementPattern.HIP_HINGE,
                    MovementPattern.LUNGE,
                    MovementPattern.CORE_ANTI_ROTATION
                ),
                "Torso B" to listOf(
                    MovementPattern.VERTICAL_PUSH,
                    MovementPattern.VERTICAL_PULL,
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.HORIZONTAL_PULL,
                    MovementPattern.ISOLATION
                ),
                "Pierna B" to listOf(
                    MovementPattern.HIP_HINGE,
                    MovementPattern.SQUAT,
                    MovementPattern.LUNGE,
                    MovementPattern.CARRY
                )
            )
            else -> listOf(
                "Empuje (Push)" to listOf(
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.VERTICAL_PUSH,
                    MovementPattern.HORIZONTAL_PUSH,
                    MovementPattern.ISOLATION,
                    MovementPattern.ISOLATION
                ),
                "Tirón (Pull)" to listOf(
                    MovementPattern.VERTICAL_PULL,
                    MovementPattern.HORIZONTAL_PULL,
                    MovementPattern.HORIZONTAL_PULL,
                    MovementPattern.ISOLATION,
                    MovementPattern.ISOLATION
                ),
                "Pierna (Legs)" to listOf(
                    MovementPattern.SQUAT,
                    MovementPattern.HIP_HINGE,
                    MovementPattern.LUNGE,
                    MovementPattern.CORE_ANTI_ROTATION,
                    MovementPattern.ISOLATION
                )
            )
        }

        val usedAcross = mutableSetOf<Long>()
        return templates.map { (name, patterns) ->
            val items = pickForPatterns(patterns, usedAcross)
            GeneratedRoutinePlan(
                routine = RoutineEntity(
                    name = name,
                    folder = folder,
                    notes = "Generada para ${settings.difficultyLevel.displayName} · ${goal.displayName}",
                    createdAt = now,
                    updatedAt = now
                ),
                items = items
            )
        }
    }
}
