package com.personal.fuerzalog.domain.warmup

import com.personal.fuerzalog.domain.model.WarmupSetSuggestion
import kotlin.math.roundToInt

/**
 * Generador automático de series de calentamiento progresivas
 * previas a las series efectivas de trabajo.
 */
object WarmupCalculator {

    private data class WarmupStep(
        val percentage: Int,
        val reps: Int
    )

    private val defaultSteps = listOf(
        WarmupStep(percentage = 40, reps = 8),
        WarmupStep(percentage = 60, reps = 5),
        WarmupStep(percentage = 75, reps = 3),
        WarmupStep(percentage = 85, reps = 2)
    )

    /**
     * Genera la rampa de calentamiento:
     * 1. Barra sola × 10 reps.
     * 2. 40% × 8 reps.
     * 3. 60% × 5 reps.
     * 4. 75% × 3 reps.
     * 5. 85% × 2 reps.
     *
     * Los pesos se redondean al múltiplo más cercano de `roundToKg`
     * y nunca bajan del peso de la barra.
     */
    fun generate(
        workingWeightKg: Double,
        barWeightKg: Double = 20.0,
        roundToKg: Double = 2.5
    ): List<WarmupSetSuggestion> {
        val safeBar = barWeightKg.coerceAtLeast(0.0)
        val safeStep = roundToKg.coerceAtLeast(0.5)

        if (workingWeightKg <= 0.0) return emptyList()

        // Si el peso de trabajo no supera la barra, solo sugiere una serie ligera con la barra.
        if (workingWeightKg <= safeBar) {
            return listOf(
                WarmupSetSuggestion(
                    setNumber = 1,
                    weightKg = safeBar,
                    reps = 10,
                    percentage = 100
                )
            )
        }

        val suggestions = mutableListOf<WarmupSetSuggestion>()
        var setNumber = 1

        // Primera serie siempre con la barra sola.
        suggestions.add(
            WarmupSetSuggestion(
                setNumber = setNumber++,
                weightKg = safeBar,
                reps = 10,
                percentage = ((safeBar / workingWeightKg) * 100.0).roundToInt().coerceIn(0, 100)
            )
        )

        var lastWeight = safeBar
        for (step in defaultSteps) {
            val rawWeight = workingWeightKg * (step.percentage / 100.0)
            val roundedWeight = (rawWeight / safeStep).roundToInt() * safeStep
            val clampedWeight = roundedWeight.coerceAtLeast(safeBar)

            // Evita duplicar series con el mismo peso que la anterior o alcanzar el peso efectivo.
            if (clampedWeight <= lastWeight || clampedWeight >= workingWeightKg) {
                continue
            }

            suggestions.add(
                WarmupSetSuggestion(
                    setNumber = setNumber++,
                    weightKg = clampedWeight,
                    reps = step.reps,
                    percentage = step.percentage
                )
            )
            lastWeight = clampedWeight
        }

        return suggestions
    }
}
