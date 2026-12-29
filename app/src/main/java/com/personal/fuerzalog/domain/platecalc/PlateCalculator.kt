package com.personal.fuerzalog.domain.platecalc

import com.personal.fuerzalog.domain.model.PlateInventoryItem
import com.personal.fuerzalog.domain.model.PlateResult
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.domain.model.defaultPlateInventory
import java.util.Locale
import kotlin.math.abs

/**
 * Calculadora de discos por lado para barras, prensas, hack squat, remo en T o lastre.
 * Usa un algoritmo greedy respetando la cantidad real de pares disponibles en el inventario.
 */
object PlateCalculator {

    private const val WEIGHT_EPSILON = 0.0001

    /**
     * Calcula qué discos colocar en cada lado para alcanzar `targetWeightKg`.
     *
     * @param targetWeightKg Peso total deseado (barra/carro + discos).
     * @param barWeightKg Peso base de la barra o carro vacío.
     * @param inventory Inventario de discos en kg con cantidad de pares disponibles.
     */
    fun calculate(
        targetWeightKg: Double,
        barWeightKg: Double = 20.0,
        inventory: List<PlateInventoryItem> = defaultPlateInventory()
    ): PlateResult {
        val safeBar = barWeightKg.coerceAtLeast(0.0)
        val safeTarget = targetWeightKg.coerceAtLeast(0.0)

        if (safeTarget <= safeBar + WEIGHT_EPSILON) {
            return PlateResult(
                barWeightKg = safeBar,
                targetWeightKg = safeTarget,
                achievedWeightKg = safeBar,
                perSide = emptyList(),
                remainderKg = 0.0
            )
        }

        val sortedInventory = inventory
            .filter { it.weightKg > 0.0 && it.pairs > 0 }
            .sortedByDescending { it.weightKg }

        var remainingPerSide = (safeTarget - safeBar) / 2.0
        val selectedPerSide = mutableListOf<Pair<Double, Int>>()

        for (item in sortedInventory) {
            if (remainingPerSide + WEIGHT_EPSILON < item.weightKg) continue

            val neededCount = ((remainingPerSide + WEIGHT_EPSILON) / item.weightKg).toInt()
            val usedCount = neededCount.coerceAtMost(item.pairs)

            if (usedCount > 0) {
                selectedPerSide.add(item.weightKg to usedCount)
                remainingPerSide = (remainingPerSide - item.weightKg * usedCount)
                    .coerceAtLeast(0.0)
            }
        }

        val loadedPerSide = selectedPerSide.sumOf { (weight, count) -> weight * count }
        val achievedWeightKg = safeBar + loadedPerSide * 2.0
        val remainderKg = (safeTarget - achievedWeightKg).let {
            if (abs(it) < WEIGHT_EPSILON) 0.0 else it
        }

        return PlateResult(
            barWeightKg = safeBar,
            targetWeightKg = safeTarget,
            achievedWeightKg = achievedWeightKg,
            perSide = selectedPerSide,
            remainderKg = remainderKg
        )
    }

    /**
     * Formatea la lista de discos por lado en un texto legible para el usuario.
     * Ejemplo: `"20×1 + 5×1 + 1.25×1 por lado"` o `"Solo barra"`.
     */
    fun formatPerSide(result: PlateResult, unit: WeightUnit): String {
        if (result.perSide.isEmpty()) {
            return "Solo barra"
        }

        val platesText = result.perSide.joinToString(separator = " + ") { (weightKg, count) ->
            val displayWeight = unit.kgToDisplay(weightKg)
            "${formatWeight(displayWeight)}×$count"
        }
        return "$platesText por lado (${unit.displayName})"
    }

    private fun formatWeight(value: Double): String {
        val rounded = if (abs(value - value.toInt()) < 0.01) {
            value.toInt().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
        return rounded
    }
}
