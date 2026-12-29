package com.personal.fuerzalog.domain.model

enum class MovementPattern(val displayName: String) {
    HORIZONTAL_PUSH("Empuje horizontal"),
    VERTICAL_PUSH("Empuje vertical"),
    HORIZONTAL_PULL("Tirón horizontal"),
    VERTICAL_PULL("Tirón vertical"),
    SQUAT("Sentadilla"),
    HIP_HINGE("Bisagra de cadera"),
    LUNGE("Zancada / unilateral"),
    ISOLATION("Aislamiento"),
    CORE_ANTI_ROTATION("Anti-rotación / core"),
    ROTATION("Rotación"),
    CARRY("Acarreo"),
    LOCOMOTION("Locomoción / cardio")
}

enum class ForceType(val displayName: String) {
    PUSH("Empuje"),
    PULL("Tirón"),
    ISOMETRIC("Isométrico"),
    MIXED("Mixto")
}

enum class DifficultyLevel(val displayName: String) {
    BEGINNER("Principiante"),
    INTERMEDIATE("Intermedio"),
    ADVANCED("Avanzado")
}

enum class TrainingGoal(
    val displayName: String,
    val repRangeMin: Int,
    val repRangeMax: Int,
    val setsCompound: Int,
    val setsIsolation: Int,
    val restCompound: Int,
    val restIsolation: Int
) {
    HYPERTROPHY("Hipertrofia", 8, 12, 4, 3, 120, 75),
    STRENGTH("Fuerza", 3, 6, 4, 3, 180, 120),
    FAT_LOSS("Pérdida de grasa", 10, 15, 3, 3, 60, 45),
    GENERAL_FITNESS("Salud general", 8, 12, 3, 2, 90, 60)
}

enum class EquipmentAccess(val displayName: String) {
    FULL_GYM("Gimnasio completo"),
    DUMBBELLS_ONLY("Solo mancuernas"),
    BARBELL_PLATES("Barra y discos"),
    CABLES("Poleas"),
    BODYWEIGHT_HOME("Peso corporal / casa");

    fun allowedEquipment(): Set<Equipment> = when (this) {
        FULL_GYM -> Equipment.entries.toSet()
        DUMBBELLS_ONLY -> setOf(Equipment.DUMBBELL, Equipment.BODYWEIGHT)
        BARBELL_PLATES -> setOf(Equipment.BARBELL, Equipment.BODYWEIGHT)
        CABLES -> setOf(Equipment.CABLE, Equipment.BODYWEIGHT)
        BODYWEIGHT_HOME -> setOf(Equipment.BODYWEIGHT)
    }
}

enum class AlarmSoundMode(val displayName: String) {
    DEFAULT_FUERZALOG("FuerzaLog (Piano)"),
    SYSTEM_ALARM("Alarma del sistema"),
    VIBRATE_ONLY("Solo vibración"),
    CUSTOM_URI("Elegir audio propio")
}
