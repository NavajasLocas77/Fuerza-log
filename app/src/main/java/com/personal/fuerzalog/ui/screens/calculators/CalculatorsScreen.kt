package com.personal.fuerzalog.ui.screens.calculators

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.fuerzalog.domain.model.PlateResult
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.domain.platecalc.PlateCalculator
import com.personal.fuerzalog.domain.progression.StrengthCalculations
import com.personal.fuerzalog.domain.warmup.WarmupCalculator
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import java.util.Locale
import kotlin.math.abs

@Composable
fun CalculatorsScreen(
    settings: UserSettingsData,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Discos", "Calentamiento", "1RM y %")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "CALCULADORAS",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary,
                letterSpacing = 1.sp
            )
            Text(
                text = "Herramientas rápidas en ${settings.unit.displayName}",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }

        // Pestañas nítidas estilo Persona
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { selectedTab = index },
                    shape = RoundedCornerShape(4.dp),
                    color = if (isSelected) palette.primary else palette.card,
                    border = BorderStroke(1.dp, if (isSelected) palette.primary else palette.border)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                            color = if (isSelected) palette.onPrimary else palette.textSecondary,
                            letterSpacing = 0.4.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> PlateCalculatorSection(settings = settings)
                1 -> WarmupCalculatorSection(settings = settings)
                else -> OneRmCalculatorSection(settings = settings)
            }
        }
    }
}

@Composable
private fun PlateCalculatorSection(settings: UserSettingsData) {
    val palette = LocalPersonaPalette.current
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
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.border,
        focusedContainerColor = palette.elevated,
        unfocusedContainerColor = palette.elevated,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = palette.primary,
        unfocusedLabelColor = palette.textSecondary,
        cursorColor = palette.primary
    )

    Card(
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border)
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
                shape = RoundedCornerShape(4.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = barText,
                onValueChange = { barText = it },
                label = { Text("Peso de barra o máquina vacía (${unit.displayName})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "PRESETS RÁPIDOS DE BARRA",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                barPresetsKg.forEach { presetKg ->
                    val label = if (presetKg == 0.0) "0 kg" else "${presetKg.toInt()} kg"
                    val isSelected = abs(barKg - presetKg) < 0.2
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { barText = formatNumber(unit.kgToDisplay(presetKg)) },
                        shape = RoundedCornerShape(4.dp),
                        color = if (isSelected) palette.primary else palette.elevated,
                        border = BorderStroke(1.dp, if (isSelected) palette.primary else palette.border)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (isSelected) palette.onPrimary else palette.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .hardShadow(palette.primary, 3.dp, 3.dp, 4.dp),
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.primary)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "CARGA POR LADO",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary,
                letterSpacing = 0.8.sp
            )

            PlateBarbellGraphic(result = result, modifier = Modifier.fillMaxWidth())

            if (result.perSide.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    result.perSide.forEach { (weightKg, count) ->
                        val chipBg = plateTagColor(weightKg)
                        val chipFg = if (weightKg >= 15.0 && weightKg < 20.0) Color.Black else Color.White
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = chipBg,
                            border = BorderStroke(1.dp, Color.Black)
                        ) {
                            Text(
                                text = "${count}×${formatNumber(unit.kgToDisplay(weightKg))}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Black,
                                color = chipFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = PlateCalculator.formatPerSide(result, unit),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = palette.secondaryGold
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
                    shape = RoundedCornerShape(4.dp),
                    color = palette.error.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, palette.error),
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
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            } else if (targetDisplay > 0.0) {
                Text(
                    text = "Exacto con tu inventario de discos.",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.success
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
    val palette = LocalPersonaPalette.current
    val barColor = palette.textSecondary.copy(alpha = 0.7f)
    val collarColor = palette.textPrimary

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
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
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
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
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
    weightKg >= 25.0 -> Color(0xFFE30220) // Carmesí
    weightKg >= 20.0 -> Color(0xFF00B8D4) // Cian contraste alto
    weightKg >= 15.0 -> Color(0xFFFFD700) // Dorado
    weightKg >= 10.0 -> Color(0xFF22C55E) // Verde
    weightKg >= 5.0 -> Color(0xFF757575)
    weightKg >= 2.5 -> Color(0xFF424242)
    else -> Color(0xFF9E9E9E)
}

private fun plateTagColor(weightKg: Double): Color = when {
    weightKg >= 25.0 -> Color(0xFFE30220) // Carmesí
    weightKg >= 20.0 -> Color(0xFFC0001A) // Carmesí denso
    weightKg >= 15.0 -> Color(0xFFFFD700) // Dorado
    weightKg >= 10.0 -> Color(0xFF22C55E) // Verde
    else -> Color(0xFF424242)
}

@Composable
private fun WarmupCalculatorSection(settings: UserSettingsData) {
    val palette = LocalPersonaPalette.current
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

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.border,
        focusedContainerColor = palette.elevated,
        unfocusedContainerColor = palette.elevated,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = palette.primary,
        unfocusedLabelColor = palette.textSecondary,
        cursorColor = palette.primary
    )

    Card(
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border)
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
                shape = RoundedCornerShape(4.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = barText,
                onValueChange = { barText = it },
                label = { Text("Peso de la barra (${unit.displayName})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(4.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Card(
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "RAMPA SUGERIDA DE CALENTAMIENTO",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
            )

            if (suggestions.isEmpty()) {
                Text(
                    text = "Ingresa un peso efectivo mayor a 0 para generar la tabla.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("SERIE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.textSecondary, modifier = Modifier.weight(1f))
                    Text("PESO", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.textSecondary, modifier = Modifier.weight(1.3f))
                    Text("REPS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.textSecondary, modifier = Modifier.weight(0.9f))
                    Text("%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.textSecondary, modifier = Modifier.weight(0.8f))
                }
                HorizontalDivider(color = palette.border)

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
                            fontWeight = FontWeight.Black,
                            color = palette.secondaryGold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${formatNumber(displayW)} ${unit.displayName}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "${set.reps}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = "${set.percentage}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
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
    val palette = LocalPersonaPalette.current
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
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = palette.primary,
        unfocusedBorderColor = palette.border,
        focusedContainerColor = palette.elevated,
        unfocusedContainerColor = palette.elevated,
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        focusedLabelColor = palette.primary,
        unfocusedLabelColor = palette.textSecondary,
        cursorColor = palette.primary
    )

    Card(
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border)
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
                shape = RoundedCornerShape(4.dp),
                colors = fieldColors,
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
                shape = RoundedCornerShape(4.dp),
                colors = fieldColors,
                modifier = Modifier.weight(1f)
            )
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier
                .weight(1f)
                .hardShadow(palette.primary, 3.dp, 3.dp, 4.dp),
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = palette.primary)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "1RM BRZYCKI",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.onPrimary.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${formatNumber(unit.kgToDisplay(brzyckiKg))} ${unit.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = palette.onPrimary
                )
            }
        }
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = palette.card),
            border = BorderStroke(1.dp, palette.secondaryGold)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "1RM EPLEY",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.secondaryGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${formatNumber(unit.kgToDisplay(epleyKg))} ${unit.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
            }
        }
    }

    Card(
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = palette.card),
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "TABLA DE PORCENTAJES (BASE BRZYCKI)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
            )
            HorizontalDivider(color = palette.border)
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
                        fontWeight = FontWeight.Black,
                        color = palette.primary
                    )
                    Text(
                        text = "${formatNumber(pctWeightDisplay)} ${unit.displayName}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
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
    val palette = LocalPersonaPalette.current
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = palette.elevated,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${label.uppercase()}: ",
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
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
