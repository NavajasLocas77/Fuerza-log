package com.personal.fuerzalog.domain.model

import androidx.compose.runtime.Immutable

/**
 * Unidades de peso soportadas por la aplicación.
 * Internamente todos los pesos se almacenan en kilogramos (kg).
 */
enum class WeightUnit(val displayName: String) {
    KG("kg"),
    LB("lb");

    /**
     * Convierte un peso almacenado en kilogramos a la unidad visible.
     */
    fun kgToDisplay(kg: Double): Double = when (this) {
        KG -> kg
        LB -> kg * KG_TO_LB_FACTOR
    }

    /**
     * Convierte un peso ingresado en la unidad visible a kilogramos.
     */
    fun displayToKg(value: Double): Double = when (this) {
        KG -> value
        LB -> value / KG_TO_LB_FACTOR
    }

    companion object {
        private const val KG_TO_LB_FACTOR = 2.2046226218
    }
}

/**
 * Tipo de serie registrada durante un entrenamiento.
 */
enum class SetType(
    val displayName: String,
    val fullName: String,
    val skipsRestTimer: Boolean
) {
    NORMAL("N", "Normal", false),
    WARMUP("W", "Calentamiento", false),
    DROP("D", "Drop set", true),
    FAILURE("F", "Al fallo", false)
}

/**
 * Grupos musculares principales para clasificar ejercicios y volumen.
 */
enum class MuscleGroup(val displayName: String) {
    CHEST("Pecho"),
    BACK("Espalda"),
    QUADS("Cuádriceps"),
    HAMSTRINGS("Isquios"),
    GLUTES("Glúteos"),
    CALVES("Gemelos"),
    SHOULDERS("Hombros"),
    BICEPS("Bíceps"),
    TRICEPS("Tríceps"),
    CORE("Core"),
    CARDIO("Cardio")
}

/**
 * Equipo utilizado en un ejercicio.
 */
enum class Equipment(val displayName: String) {
    BARBELL("Barra"),
    DUMBBELL("Mancuernas"),
    MACHINE("Máquina"),
    CABLE("Polea"),
    BODYWEIGHT("Peso corporal"),
    OTHER("Otro")
}

/**
 * Sexo de referencia para las tablas de rangos de fuerza relativa.
 */
enum class UserSex(val displayName: String) {
    MALE("Hombre"),
    FEMALE("Mujer")
}

enum class AppThemeMode(val displayName: String) {
    P5_CRIMSON("P5 Crimson"),
    P3_CYAN("P3 Cyber Cyan")
}

/**
 * Niveles de rango de fuerza (de menor a mayor).
 */
enum class RankTier(
    val label: String,
    val colorHex: Long
) {
    IRON("Hierro", 0xFF6B7280L),
    BRONZE("Bronce", 0xFFB45309L),
    SILVER("Plata", 0xFF94A3B8L),
    GOLD("Oro", 0xFFEAB308L),
    RUBY("Rubí", 0xFFE11D48L),
    EMERALD("Esmeralda", 0xFF10B981L),
    DIAMOND("Diamante", 0xFF38BDF8L),
    CHAMPION("Campeón", 0xFF8B5CF6L),
    SYMMETRIC("Simétrico", 0xFFF59E0BL)
}

/**
 * Resultado del cálculo de rango de fuerza para un ejercicio.
 */
@Immutable
data class StrengthRank(
    val tier: RankTier,
    val division: Int?,
    val ratio: Double,
    val progressToNext: Float,
    val displayLabel: String
)

/**
 * Elemento del inventario de discos disponibles en el gimnasio.
 */
@Immutable
data class PlateInventoryItem(
    val weightKg: Double,
    val pairs: Int
)

/**
 * Resultado del cálculo de discos a cargar en una barra o máquina de discos.
 */
@Immutable
data class PlateResult(
    val barWeightKg: Double,
    val targetWeightKg: Double,
    val achievedWeightKg: Double,
    val perSide: List<Pair<Double, Int>>,
    val remainderKg: Double
)

/**
 * Sugerencia de serie de calentamiento previa a las series efectivas.
 */
@Immutable
data class WarmupSetSuggestion(
    val setNumber: Int,
    val weightKg: Double,
    val reps: Int,
    val percentage: Int
)

/**
 * Sugerencia de sobrecarga progresiva basada en la última sesión.
 */
@Immutable
data class OverloadSuggestion(
    val suggestedWeightKg: Double,
    val suggestedReps: Int,
    val reason: String
)

/**
 * Preferencias y configuración personal del usuario.
 */
@Immutable
data class UserSettingsData(
    val unit: WeightUnit = WeightUnit.KG,
    val defaultRestSeconds: Int = 90,
    val defaultBarWeightKg: Double = 20.0,
    val keepScreenOn: Boolean = false,
    val showRpe: Boolean = true,
    val bodyWeightKg: Double = 75.0,
    val userSex: UserSex = UserSex.MALE,
    val plateInventory: List<PlateInventoryItem> = defaultPlateInventory(),
    val themeMode: AppThemeMode = AppThemeMode.P5_CRIMSON,
    val onboardingCompleted: Boolean = false,
    val difficultyLevel: DifficultyLevel = DifficultyLevel.INTERMEDIATE,
    val trainingGoal: TrainingGoal = TrainingGoal.HYPERTROPHY,
    val equipmentAccess: Set<EquipmentAccess> = setOf(EquipmentAccess.FULL_GYM),
    val trainingDaysPerWeek: Int = 4,
    val alarmSoundMode: AlarmSoundMode = AlarmSoundMode.DEFAULT_FUERZALOG,
    val customAlarmUri: String? = null
)

/**
 * Inventario estándar de discos (en pares por peso) expresados en kilogramos.
 */
fun defaultPlateInventory(): List<PlateInventoryItem> = listOf(
    PlateInventoryItem(weightKg = 25.0, pairs = 4),
    PlateInventoryItem(weightKg = 20.0, pairs = 4),
    PlateInventoryItem(weightKg = 15.0, pairs = 2),
    PlateInventoryItem(weightKg = 10.0, pairs = 2),
    PlateInventoryItem(weightKg = 5.0, pairs = 2),
    PlateInventoryItem(weightKg = 2.5, pairs = 2),
    PlateInventoryItem(weightKg = 1.25, pairs = 2)
)
