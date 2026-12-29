package com.personal.fuerzalog.ui.screens.calculators

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.personal.fuerzalog.domain.model.PlateResult
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.domain.platecalc.PlateCalculator
import com.personal.fuerzalog.domain.progression.StrengthCalculations
import com.personal.fuerzalog.domain.warmup.WarmupCalculator
import java.util.Locale
import kotlin.math.abs

@Composable
fun CalculatorsScreen(
    settings: UserSettingsData,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Discos", "Calentamiento", "1RM y %")

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Calculadoras",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Herramientas rápidas en ${settings.unit.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> PlateCalculatorSection(settings = settings)
                1 -> WarmupCalculatorSection(settings = settings)
                else -> OneRmCalculatorSection(settings = settings)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PlateCalculatorSection(settings: UserSettingsData) {
    val unit = settings.unit
    val defaultTargetDisplay = remember(unit) { formatNumber(unit.kgToDisplay(100.0)) }
    val defaultBarDisplay = remember(settings.defaultBarWeightKg, unit) {
        formatNumber(unit.kgToDisplay(settings.defaultBarWeightKg))
    }

    var targetText by remember { mutableStateOf(defaultTargetDisplay) }
    var barText by remember { mutableStateOf(defaultBarDisplay) }

    val targetDisplay = parseDecimal(targetText) ?: 0.0
    val barDisplay = parseDecimal(barText) ?: 0.0

    val targetKg = unit.displayToKg(targetDisplay)
    val barKg = unit.displayToKg(barDisplay)

    val result = remember(targetKg, barKg, settings.plateInventory) {
        PlateCalculator.calculate(
            targetWeightKg = targetKg,
            barWeightKg = barKg,
            inventory = settings.plateInventory
        )
    }

    val barPresetsKg = listOf(20.0, 15.0, 10.0, 0.0)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it },
                label = { Text("Peso objetivo total (${unit.displayName})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = barText,
                onValueChange = { barText = it },
                label = { Text("Peso de barra o máquina vacía (${unit.displayName})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Presets rápidos de barra",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                barPresetsKg.forEach { presetKg ->
                    val label = if (presetKg == 0.0) "0 kg" else "${presetKg.toInt()} kg"
                    val isSelected = abs(barKg - presetKg) < 0.2
                    FilterChip(
                        selected = isSelected,
                        onClick = { barText = formatNumber(unit.kgToDisplay(presetKg)) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Carga por lado",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            PlateBarbellGraphic(result = result, modifier = Modifier.fillMaxWidth())

            Text(
                text = PlateCalculator.formatPerSide(result, unit),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricPill(
                    label = "Logrado",
                    value = "${formatNumber(unit.kgToDisplay(result.achievedWeightKg))} ${unit.displayName}"
                )
                MetricPill(
                    label = "Por lado",
                    value = "${formatNumber(unit.kgToDisplay((result.achievedWeightKg - result.barWeightKg) / 2.0))} ${unit.displayName}"
                )
            }

            if (abs(result.remainderKg) > 0.01) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val diff = unit.kgToDisplay(abs(result.remainderKg))
                    val diffText = if (result.remainderKg > 0) {
                        "Faltan ${formatNumber(diff)} ${unit.displayName} con tu inventario actual de discos."
                    } else {
                        "Sobran ${formatNumber(diff)} ${unit.displayName} respecto al objetivo."
                    }
                    Text(
                        text = diffText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else if (targetDisplay > 0.0) {
                Text(
                    text = "Exacto con tu inventario de discos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun PlateBarbellGraphic(
    result: PlateResult,
    modifier: Modifier = Modifier
) {
    val barColor = MaterialTheme.colorScheme.outline
    val collarColor = MaterialTheme.colorScheme.onSurfaceVariant

    val expandedPlates = remember(result.perSide) {
        buildList {
            for ((weightKg, count) in result.perSide) {
                repeat(count) { add(weightKg) }
            }
        }
    }

    Canvas(
        modifier = modifier.height(92.dp)
    ) {
        val centerY = size.height / 2f
        val barHeight = 14.dp.toPx()
        val sleeveStart = 32.dp.toPx()

        // Barra principal
        drawRoundRect(
            color = barColor,
            topLeft = Offset(0f, centerY - barHeight / 2f),
            size = Size(size.width, barHeight),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        )

        // Tope interior
        drawRoundRect(
            color = collarColor,
            topLeft = Offset(sleeveStart - 10.dp.toPx(), centerY - 22.dp.toPx()),
            size = Size(10.dp.toPx(), 44.dp.toPx()),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
        )

        // Discos por lado
        var cursorX = sleeveStart + 4.dp.toPx()
        val gap = 3.dp.toPx()
        val maxAvailable = (size.width - cursorX - 8.dp.toPx()).coerceAtLeast(1f)
        val rawTotalWidth = expandedPlates.sumOf { plateWidthPx(it).toDouble() }.toFloat() +
            (expandedPlates.size * gap)
        val scale = if (rawTotalWidth > maxAvailable) maxAvailable / rawTotalWidth else 1f

        for (weightKg in expandedPlates) {
            val width = plateWidthPx(weightKg) * scale
            val height = plateHeightPx(weightKg)
            val color = plateColor(weightKg)

            drawRoundRect(
                color = color,
                topLeft = Offset(cursorX, centerY - height / 2f),
                size = Size(width, height),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            cursorX += width + gap * scale
        }
    }
}

private fun plateWidthPx(weightKg: Double): Float = when {
    weightKg >= 25.0 -> 26f
    weightKg >= 20.0 -> 24f
    weightKg >= 15.0 -> 21f
    weightKg >= 10.0 -> 18f
    weightKg >= 5.0 -> 15f
    weightKg >= 2.5 -> 13f
    else -> 11f
}

private fun plateHeightPx(weightKg: Double): Float = when {
    weightKg >= 25.0 -> 196f
    weightKg >= 20.0 -> 190f
    weightKg >= 15.0 -> 168f
    weightKg >= 10.0 -> 142f
    weightKg >= 5.0 -> 114f
    weightKg >= 2.5 -> 92f
    else -> 74f
}

private fun plateColor(weightKg: Double): Color = when {
    weightKg >= 25.0 -> Color(0xFFD32F2F)
    weightKg >= 20.0 -> Color(0xFF1976D2)
    weightKg >= 15.0 -> Color(0xFFFBC02D)
    weightKg >= 10.0 -> Color(0xFF388E3C)
    weightKg >= 5.0 -> Color(0xFF757575)
    weightKg >= 2.5 -> Color(0xFF424242)
    else -> Color(0xFF9E9E9E)
}

@Composable
private fun WarmupCalculatorSection(settings: UserSettingsData) {
    val unit = settings.unit
    val defaultWorking = remember(unit) { formatNumber(unit.kgToDisplay(100.0)) }
    val defaultBar = remember(settings.defaultBarWeightKg, unit) {
        formatNumber(unit.kgToDisplay(settings.defaultBarWeightKg))
    }

    var workingText by remember { mutableStateOf(defaultWorking) }
    var barText by remember { mutableStateOf(defaultBar) }

    val workingKg = unit.displayToKg(parseDecimal(workingText) ?: 0.0)
    val barKg = unit.displayToKg(parseDecimal(barText) ?: 0.0)
    val roundStepKg = if (unit == WeightUnit.KG) 2.5 else unit.displayToKg(5.0)

    val suggestions = remember(workingKg, barKg, roundStepKg) {
        WarmupCalculator.generate(
            workingWeightKg = workingKg,
            barWeightKg = barKg,
            roundToKg = roundStepKg
        )
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = workingText,
                onValueChange = { workingText = it },
                label = { Text("Peso efectivo de trabajo (${unit.displayName})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = barText,
                onValueChange = { barText = it },
                label = { Text("Peso de la barra (${unit.displayName})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Rampa sugerida de calentamiento",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (suggestions.isEmpty()) {
                Text(
                    text = "Ingresa un peso efectivo mayor a 0 para generar la tabla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Serie", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Text("Peso", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.3f))
                    Text("Reps", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.9f))
                    Text("%", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(0.8f))
                }
                HorizontalDivider()

                suggestions.forEach { set ->
                    val displayW = unit.kgToDisplay(set.weightKg)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "C${set.setNumber}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${formatNumber(displayW)} ${unit.displayName}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "${set.reps}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = "${set.percentage}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OneRmCalculatorSection(settings: UserSettingsData) {
    val unit = settings.unit
    val defaultWeight = remember(unit) { formatNumber(unit.kgToDisplay(80.0)) }

    var weightText by remember { mutableStateOf(defaultWeight) }
    var repsText by remember { mutableStateOf("8") }

    val weightKg = unit.displayToKg(parseDecimal(weightText) ?: 0.0)
    val reps = repsText.toIntOrNull() ?: 0

    val brzyckiKg = remember(weightKg, reps) {
        StrengthCalculations.estimate1RmBrzycki(weightKg, reps)
    }
    val epleyKg = remember(weightKg, reps) {
        StrengthCalculations.estimate1RmEpley(weightKg, reps)
    }

    val percentages = remember { listOf(95, 90, 85, 80, 75, 70, 65, 60, 50) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("Peso (${unit.displayName})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = repsText,
                onValueChange = { input ->
                    if (input.all { it.isDigit() } && input.length <= 2) {
                        repsText = input
                    }
                },
                label = { Text("Repeticiones") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "1RM Brzycki",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${formatNumber(unit.kgToDisplay(brzyckiKg))} ${unit.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "1RM Epley",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${formatNumber(unit.kgToDisplay(epleyKg))} ${unit.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Tabla de porcentajes (base Brzycki)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            HorizontalDivider()
            percentages.forEach { pct ->
                val pctWeightDisplay = unit.kgToDisplay(brzyckiKg * (pct / 100.0))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${formatNumber(pctWeightDisplay)} ${unit.displayName}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricPill(
    label: String,
    value: String
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$label: ",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun parseDecimal(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()

private fun formatNumber(value: Double): String {
    if (value <= 0.0) return "0"
    return if (abs(value - value.toInt()) < 0.05) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
