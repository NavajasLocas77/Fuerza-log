package com.personal.fuerzalog.domain.progression

import com.personal.fuerzalog.domain.model.OverloadSuggestion
import com.personal.fuerzalog.domain.model.RankTier
import com.personal.fuerzalog.domain.model.SetType
import com.personal.fuerzalog.domain.model.StrengthRank
import com.personal.fuerzalog.domain.model.UserSex
import java.util.Locale
import kotlin.math.abs

/**
 * Funciones puras de cálculo de fuerza, 1RM, volumen, rangos y sobrecarga progresiva.
 */
object StrengthCalculations {

    private const val PR_EPSILON_KG = 0.01

    /**
     * Estima el 1RM con la fórmula de Brzycki.
     * - Si `reps <= 0` o `weightKg <= 0.0`, devuelve `0.0`.
     * - Si `reps == 1`, devuelve `weightKg`.
     * - Si `reps >= 37`, usa la fórmula de Epley para evitar división por cero.
     */
    fun estimate1RmBrzycki(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        if (reps >= 37) return estimate1RmEpley(weightKg, reps)
        return weightKg * (36.0 / (37.0 - reps))
    }

    /**
     * Estima el 1RM con la fórmula de Epley.
     * - Si `reps <= 0` o `weightKg <= 0.0`, devuelve `0.0`.
     * - Si `reps == 1`, devuelve `weightKg`.
     */
    fun estimate1RmEpley(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps / 30.0)
    }

    /**
     * Calcula el volumen de una serie (peso × repeticiones).
     * Por defecto excluye las series de calentamiento.
     */
    fun calculateSetVolume(
        weightKg: Double,
        reps: Int,
        setType: SetType,
        excludeWarmup: Boolean = true
    ): Double {
        if (excludeWarmup && setType == SetType.WARMUP) return 0.0
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        return weightKg * reps
    }

    /**
     * Calcula el rango de fuerza relativa (1RM / peso corporal) para un ejercicio.
     * Soporta categorías: `"PUSH"`, `"PULL"`, `"LEGS"` e `"ISOLATION"`.
     */
    fun calculateRank(
        estimated1RmKg: Double,
        bodyWeightKg: Double,
        sex: UserSex,
        exerciseRankCategory: String
    ): StrengthRank {
        if (estimated1RmKg <= 0.0 || bodyWeightKg <= 0.0) {
            return StrengthRank(
                tier = RankTier.IRON,
                division = 3,
                ratio = 0.0,
                progressToNext = 0f,
                displayLabel = "${RankTier.IRON.label} III"
            )
        }

        val ratio = estimated1RmKg / bodyWeightKg
        val thresholds = thresholdsFor(exerciseRankCategory, sex)
        val tiers = RankTier.entries

        // Si alcanza o supera el umbral máximo -> Simétrico (sin divisiones).
        val topThreshold = thresholds.last()
        if (ratio >= topThreshold) {
            return StrengthRank(
                tier = RankTier.SYMMETRIC,
                division = null,
                ratio = ratio,
                progressToNext = 1f,
                displayLabel = RankTier.SYMMETRIC.label
            )
        }

        // Busca en qué banda entre tiers se encuentra el ratio.
        var tierIndex = 0
        for (i in 0 until thresholds.lastIndex) {
            if (ratio >= thresholds[i]) {
                tierIndex = i
            } else {
                break
            }
        }

        val lower = thresholds[tierIndex]
        val upper = thresholds[tierIndex + 1]
        val span = (upper - lower).coerceAtLeast(0.0001)
        val normalizedProgress = ((ratio - lower) / span).coerceIn(0.0, 1.0)

        // División III (inicio), II (medio), I (avanzado dentro del tier).
        val division = when {
            normalizedProgress < 1.0 / 3.0 -> 3
            normalizedProgress < 2.0 / 3.0 -> 2
            else -> 1
        }

        val tier = tiers[tierIndex]
        val roman = divisionToRoman(division)
        return StrengthRank(
            tier = tier,
            division = division,
            ratio = ratio,
            progressToNext = normalizedProgress.toFloat(),
            displayLabel = "${tier.label} $roman"
        )
    }

    /**
     * Sugiere el objetivo de la siguiente sesión usando doble progresión transparente.
     *
     * Reglas:
     * 1. Si todas las series efectivas al peso máximo alcanzan `targetRepMax` y el RPE promedio
     *    es manejable (≤ 8.5 o no registrado), sube el peso en `incrementKg` y vuelve a `targetRepMin`.
     * 2. Si alcanzan `targetRepMax` pero con RPE muy alto (> 8.5), mantiene el peso para consolidar.
     * 3. Si aún están entre `targetRepMin` y `targetRepMax - 1`, busca sumar +1 repetición.
     * 4. Si quedaron por debajo de `targetRepMin`, mantiene el peso hasta alcanzar el mínimo.
     */
    fun suggestOverload(
        lastSets: List<Pair<Double, Int>>,
        lastAvgRpe: Double?,
        targetRepMin: Int = 8,
        targetRepMax: Int = 12,
        incrementKg: Double = 2.5
    ): OverloadSuggestion? {
        val validSets = lastSets.filter { (weight, reps) -> weight > 0.0 && reps > 0 }
        if (validSets.isEmpty()) return null

        val safeMin = targetRepMin.coerceAtLeast(1)
        val safeMax = targetRepMax.coerceAtLeast(safeMin)
        val safeIncrement = incrementKg.coerceAtLeast(0.5)

        val topWeight = validSets.maxOf { it.first }
        val topWeightSets = validSets.filter { abs(it.first - topWeight) < 0.001 }
        val minReps = topWeightSets.minOf { it.second }
        val avgReps = topWeightSets.map { it.second }.average()

        return when {
            minReps >= safeMax && (lastAvgRpe == null || lastAvgRpe <= 8.5) -> {
                val nextWeight = topWeight + safeIncrement
                OverloadSuggestion(
                    suggestedWeightKg = nextWeight,
                    suggestedReps = safeMin,
                    reason = "Completaste $safeMax reps en todas tus series efectivas. " +
                        "Sube ${formatKg(safeIncrement)} kg y busca $safeMin reps."
                )
            }

            minReps >= safeMax -> {
                OverloadSuggestion(
                    suggestedWeightKg = topWeight,
                    suggestedReps = safeMax,
                    reason = "Alcanzaste $safeMax reps pero con esfuerzo alto (RPE ${formatOneDecimal(lastAvgRpe ?: 9.0)}). " +
                        "Repite el peso y busca controlarlo mejor antes de subir."
                )
            }

            minReps >= safeMin -> {
                val nextReps = (avgReps.toInt() + 1).coerceIn(safeMin, safeMax)
                OverloadSuggestion(
                    suggestedWeightKg = topWeight,
                    suggestedReps = nextReps,
                    reason = "Mantén el peso actual e intenta subir a $nextReps reps " +
                        "para acercarte al tope de $safeMax reps."
                )
            }

            else -> {
                OverloadSuggestion(
                    suggestedWeightKg = topWeight,
                    suggestedReps = safeMin,
                    reason = "Mantén ${formatKg(topWeight)} kg y consolida al menos $safeMin reps " +
                        "en cada serie antes de aumentar la carga."
                )
            }
        }
    }

    /**
     * Determina si un levantamiento representa un nuevo récord personal (PR) de 1RM estimado.
     */
    fun isNewPr(
        candidateWeightKg: Double,
        candidateReps: Int,
        previousBest1RmKg: Double
    ): Boolean {
        val candidate1Rm = estimate1RmBrzycki(candidateWeightKg, candidateReps)
        if (candidate1Rm <= 0.0) return false
        if (previousBest1RmKg <= 0.0) return true
        return candidate1Rm > previousBest1RmKg + PR_EPSILON_KG
    }

    /**
     * Devuelve los 9 umbrales de ratio (1RM / peso corporal) para cada tier
     * desde IRON hasta SYMMETRIC.
     */
    private fun thresholdsFor(category: String, sex: UserSex): DoubleArray {
        val normalized = category.trim().uppercase(Locale.ROOT)
        // Tablas base realistas para hombre (Iron -> Symmetric).
        val maleThresholds = when (normalized) {
            "PUSH" -> doubleArrayOf(0.0, 0.45, 0.65, 0.85, 1.05, 1.25, 1.45, 1.65, 1.85)
            "PULL" -> doubleArrayOf(0.0, 0.50, 0.70, 0.90, 1.10, 1.30, 1.50, 1.75, 2.00)
            "LEGS" -> doubleArrayOf(0.0, 0.65, 0.95, 1.25, 1.50, 1.75, 2.05, 2.35, 2.65)
            "ISOLATION" -> doubleArrayOf(0.0, 0.15, 0.25, 0.35, 0.45, 0.58, 0.72, 0.88, 1.05)
            else -> doubleArrayOf(0.0, 0.15, 0.25, 0.35, 0.45, 0.58, 0.72, 0.88, 1.05)
        }

        if (sex == UserSex.MALE) return maleThresholds

        // Ajuste realista por sexo femenino.
        val femaleFactor = when (normalized) {
            "PUSH" -> 0.65
            "PULL" -> 0.70
            "LEGS" -> 0.78
            "ISOLATION" -> 0.68
            else -> 0.68
        }
        return DoubleArray(maleThresholds.size) { index -> maleThresholds[index] * femaleFactor }
    }

    private fun divisionToRoman(division: Int): String = when (division) {
        1 -> "I"
        2 -> "II"
        else -> "III"
    }

    private fun formatKg(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    private fun formatOneDecimal(value: Double): String =
        String.format(Locale.US, "%.1f", value)
}
