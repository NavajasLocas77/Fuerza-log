package com.personal.fuerzalog.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.personal.fuerzalog.domain.model.PlateInventoryItem
import com.personal.fuerzalog.domain.model.SetType
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.domain.platecalc.PlateCalculator
import com.personal.fuerzalog.domain.warmup.WarmupCalculator
import com.personal.fuerzalog.ui.theme.AccentAmber
import com.personal.fuerzalog.ui.theme.AccentCyan
import com.personal.fuerzalog.ui.theme.AccentGreen
import com.personal.fuerzalog.ui.theme.AccentPurple
import com.personal.fuerzalog.ui.theme.AccentRed
import com.personal.fuerzalog.ui.theme.BorderSubtle
import com.personal.fuerzalog.ui.theme.SurfaceCard
import com.personal.fuerzalog.ui.theme.SurfaceElevated
import com.personal.fuerzalog.ui.theme.TextMuted
import com.personal.fuerzalog.ui.theme.TextPrimary
import com.personal.fuerzalog.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.abs

fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val secs = safe % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, secs)
    }
}

fun formatNumberClean(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "0"
    val rounded = if (abs(value - value.toInt()) < 0.01) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
    }
    return rounded
}

fun formatWeight(weightKg: Double, unit: WeightUnit): String {
    val display = unit.kgToDisplay(weightKg)
    return "${formatNumberClean(display)} ${unit.displayName}"
}

fun SetType.badgeColor(): Color = when (this) {
    SetType.NORMAL -> AccentCyan
    SetType.WARMUP -> AccentAmber
    SetType.DROP -> AccentPurple
    SetType.FAILURE -> AccentRed
}

fun SetType.next(): SetType = when (this) {
    SetType.NORMAL -> SetType.WARMUP
    SetType.WARMUP -> SetType.DROP
    SetType.DROP -> SetType.FAILURE
    SetType.FAILURE -> SetType.NORMAL
}

@Composable
fun SetTypeBadge(
    setType: SetType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = setType.badgeColor()
    Box(
        modifier = modifier
            .size(width = 36.dp, height = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = setType.displayName,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    borderColor: Color = BorderSubtle,
    backgroundColor: Color = SurfaceCard,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun StatPill(
    label: String,
    value: String,
    accentColor: Color = AccentCyan,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlateCalculatorBottomSheet(
    initialWeightKg: Double,
    barWeightKg: Double,
    inventory: List<PlateInventoryItem>,
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onApplyWeight: ((Double) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var targetText by remember(initialWeightKg, unit) {
        val displayVal = if (initialWeightKg > 0.0) unit.kgToDisplay(initialWeightKg) else unit.kgToDisplay(barWeightKg)
        mutableStateOf(formatNumberClean(displayVal))
    }
    var barText by remember(barWeightKg, unit) {
        mutableStateOf(formatNumberClean(unit.kgToDisplay(barWeightKg)))
    }

    val targetKg = targetText.replace(',', '.').toDoubleOrNull()
        ?.let { unit.displayToKg(it) } ?: 0.0
    val currentBarKg = barText.replace(',', '.').toDoubleOrNull()
        ?.let { unit.displayToKg(it) } ?: 0.0

    val result = remember(targetKg, currentBarKg, inventory) {
        PlateCalculator.calculate(
            targetWeightKg = targetKg,
            barWeightKg = currentBarKg,
            inventory = inventory
        )
    }

    val barPresets = remember {
        listOf(
            "Barra 20 kg" to 20.0,
            "Barra 15 kg" to 15.0,
            "Z 10 kg" to 10.0,
            "Sin barra (0)" to 0.0,
            "Prensa 45 kg" to 45.0
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Calculadora de discos",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Ajusta el peso total y el peso base (barra, prensa, hack squat o lastre).",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { targetText = it },
                    label = { Text("Peso total (${unit.displayName})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = BorderSubtle,
                        focusedLabelColor = AccentCyan,
                        cursorColor = AccentCyan
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = barText,
                    onValueChange = { barText = it },
                    label = { Text("Barra/carro (${unit.displayName})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentCyan,
                        unfocusedBorderColor = BorderSubtle,
                        focusedLabelColor = AccentCyan,
                        cursorColor = AccentCyan
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                barPresets.forEach { (label, presetKg) ->
                    val selected = abs(currentBarKg - presetKg) < 0.05
                    FilterChip(
                        selected = selected,
                        onClick = { barText = formatNumberClean(unit.kgToDisplay(presetKg)) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentCyan.copy(alpha = 0.2f),
                            selectedLabelColor = AccentCyan
                        )
                    )
                }
            }

            SectionCard(backgroundColor = SurfaceElevated) {
                Text(
                    text = "Carga por lado",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = PlateCalculator.formatPerSide(result, unit),
                    style = MaterialTheme.typography.titleMedium,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold
                )
                if (result.perSide.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        result.perSide.forEach { (plateKg, count) ->
                            repeat(count) {
                                val plateColor = when {
                                    plateKg >= 25.0 -> AccentRed
                                    plateKg >= 20.0 -> AccentCyan
                                    plateKg >= 15.0 -> AccentAmber
                                    plateKg >= 10.0 -> AccentGreen
                                    plateKg >= 5.0 -> AccentPurple
                                    else -> TextSecondary
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(plateColor.copy(alpha = 0.2f))
                                        .padding(horizontal = 10.dp, vertical = 14.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = formatNumberClean(unit.kgToDisplay(plateKg)),
                                        color = plateColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = BorderSubtle)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Peso logrado: ${formatWeight(result.achievedWeightKg, unit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    if (abs(result.remainderKg) > 0.01) {
                        Text(
                            text = "Faltante: ${formatWeight(result.remainderKg, unit)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentAmber
                        )
                    } else {
                        Text(
                            text = "Exacto",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentGreen,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text("Cerrar", color = TextPrimary)
                }
                if (onApplyWeight != null) {
                    Button(
                        onClick = {
                            onApplyWeight(result.achievedWeightKg)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentCyan,
                            contentColor = Color(0xFF06131E)
                        )
                    ) {
                        Text("Usar peso", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WarmupCalculatorBottomSheet(
    initialWorkingWeightKg: Double,
    barWeightKg: Double,
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onAddWarmups: (workingWeightKg: Double, barWeightKg: Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var workingText by remember(initialWorkingWeightKg, unit) {
        val defaultKg = if (initialWorkingWeightKg > 0.0) initialWorkingWeightKg else 60.0
        mutableStateOf(formatNumberClean(unit.kgToDisplay(defaultKg)))
    }
    var barText by remember(barWeightKg, unit) {
        mutableStateOf(formatNumberClean(unit.kgToDisplay(barWeightKg)))
    }

    val workingKg = workingText.replace(',', '.').toDoubleOrNull()
        ?.let { unit.displayToKg(it) } ?: 0.0
    val currentBarKg = barText.replace(',', '.').toDoubleOrNull()
        ?.let { unit.displayToKg(it) } ?: 0.0

    val suggestions = remember(workingKg, currentBarKg) {
        WarmupCalculator.generate(
            workingWeightKg = workingKg,
            barWeightKg = currentBarKg,
            roundToKg = 2.5
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Series de calentamiento",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
            Text(
                text = "Generadas automáticamente y redondeadas a 2.5 kg para llegar listo a tu serie efectiva.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = workingText,
                    onValueChange = { workingText = it },
                    label = { Text("Peso efectivo (${unit.displayName})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentAmber,
                        unfocusedBorderColor = BorderSubtle,
                        focusedLabelColor = AccentAmber,
                        cursorColor = AccentAmber
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = barText,
                    onValueChange = { barText = it },
                    label = { Text("Barra (${unit.displayName})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentAmber,
                        unfocusedBorderColor = BorderSubtle,
                        focusedLabelColor = AccentAmber,
                        cursorColor = AccentAmber
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            if (suggestions.isEmpty()) {
                Text(
                    text = "Ingresa un peso efectivo mayor a 0 para calcular la rampa.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
            } else {
                SectionCard(backgroundColor = SurfaceElevated) {
                    suggestions.forEachIndexed { idx, s ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = BorderSubtle,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(AccentAmber.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "W${s.setNumber}",
                                        color = AccentAmber,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "${formatWeight(s.weightKg, unit)} × ${s.reps} reps",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "${s.percentage}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, BorderSubtle)
                ) {
                    Text("Cancelar", color = TextPrimary)
                }
                Button(
                    onClick = {
                        onAddWarmups(workingKg, currentBarKg)
                        onDismiss()
                    },
                    enabled = suggestions.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentAmber,
                        contentColor = Color(0xFF261602)
                    )
                ) {
                    Text("Agregar series", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
