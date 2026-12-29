package com.personal.fuerzalog.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.fuerzalog.domain.model.UserSex
import com.personal.fuerzalog.domain.model.WeightUnit
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val standardPlateWeightsKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var bodyWeightText by remember(settings.bodyWeightKg, settings.unit) {
        mutableStateOf(formatNumber(settings.unit.kgToDisplay(settings.bodyWeightKg)))
    }
    var barWeightText by remember(settings.defaultBarWeightKg, settings.unit) {
        mutableStateOf(formatNumber(settings.unit.kgToDisplay(settings.defaultBarWeightKg)))
    }
    var pendingImportJsonReplace by remember { mutableStateOf(false) }
    var showImportJsonModeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportJson(context.contentResolver, uri)
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.exportCsv(context.contentResolver, uri)
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importJson(context.contentResolver, uri, pendingImportJsonReplace)
        }
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importCsv(context.contentResolver, uri)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Ajustes y Respaldo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            // 1. Ajustes generales
            SectionCard(title = "Preferencias generales") {
                Text(
                    text = "Unidad de peso",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightUnit.entries.forEach { u ->
                        FilterChip(
                            selected = settings.unit == u,
                            onClick = { viewModel.updateUnit(u) },
                            label = { Text(if (u == WeightUnit.KG) "Kilogramos (kg)" else "Libras (lb)") }
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Descanso por defecto", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        text = "${settings.defaultRestSeconds} s",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = settings.defaultRestSeconds.toFloat(),
                    onValueChange = { viewModel.updateDefaultRestSeconds((it / 15f).roundToInt() * 15) },
                    valueRange = 30f..300f
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(60, 90, 120, 180).forEach { sec ->
                        FilterChip(
                            selected = settings.defaultRestSeconds == sec,
                            onClick = { viewModel.updateDefaultRestSeconds(sec) },
                            label = { Text("${sec}s") }
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = barWeightText,
                        onValueChange = { barWeightText = it },
                        label = { Text("Barra por defecto (${settings.unit.displayName})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = barWeightText.trim().replace(',', '.').toDoubleOrNull()
                            if (parsed != null && parsed >= 0.0) {
                                viewModel.updateDefaultBarWeightKg(settings.unit.displayToKg(parsed))
                            }
                        }
                    ) {
                        Text("Fijar")
                    }
                }

                HorizontalDivider()

                ToggleRow(
                    title = "Mantener pantalla encendida",
                    subtitle = "Evita que el celular se apague durante un entrenamiento",
                    checked = settings.keepScreenOn,
                    onCheckedChange = viewModel::updateKeepScreenOn
                )

                ToggleRow(
                    title = "Mostrar RPE en series",
                    subtitle = "Permite registrar el nivel de esfuerzo percibido (6–10)",
                    checked = settings.showRpe,
                    onCheckedChange = viewModel::updateShowRpe
                )
            }

            // 2. Perfil para rangos de fuerza
            SectionCard(title = "Perfil para rangos de fuerza") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = bodyWeightText,
                        onValueChange = { bodyWeightText = it },
                        label = { Text("Peso corporal (${settings.unit.displayName})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = bodyWeightText.trim().replace(',', '.').toDoubleOrNull()
                            if (parsed != null && parsed > 0.0) {
                                viewModel.updateBodyWeightKg(settings.unit.displayToKg(parsed))
                            }
                        }
                    ) {
                        Text("Guardar")
                    }
                }

                Text(
                    text = "Sexo de referencia",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserSex.entries.forEach { sex ->
                        FilterChip(
                            selected = settings.userSex == sex,
                            onClick = { viewModel.updateUserSex(sex) },
                            label = { Text(sex.displayName) }
                        )
                    }
                }
            }

            // 3. Inventario real de discos
            SectionCard(title = "Inventario real de discos (pares)") {
                Text(
                    text = "Indica cuántos pares de cada disco tienes en tu gimnasio para la calculadora automática.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                standardPlateWeightsKg.forEach { weightKg ->
                    val currentPairs = settings.plateInventory
                        .firstOrNull { abs(it.weightKg - weightKg) < 0.01 }?.pairs ?: 0
                    val label = if (weightKg % 1.0 == 0.0) "${weightKg.toInt()} kg" else "$weightKg kg"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Disco $label",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { viewModel.updatePlatePairs(weightKg, currentPairs - 1) },
                                enabled = currentPairs > 0
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Quitar par")
                            }
                            Text(
                                text = "$currentPairs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(28.dp)
                            )
                            IconButton(
                                onClick = { viewModel.updatePlatePairs(weightKg, currentPairs + 1) }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Agregar par")
                            }
                        }
                    }
                }
            }

            // 4. Respaldo y portabilidad (SAF)
            SectionCard(title = "Respaldo y portabilidad") {
                Text(
                    text = "Exporta o restaura tus datos usando el selector nativo de archivos de Android.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val today = remember { LocalDate.now().toString() }

                Button(
                    onClick = { exportJsonLauncher.launch("fuerzalog_respaldo_$today.json") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar respaldo completo (JSON)")
                }

                OutlinedButton(
                    onClick = { exportCsvLauncher.launch("fuerzalog_historial_$today.csv") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Exportar historial (CSV / Excel)")
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = { showImportJsonModeDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Importar respaldo JSON")
                }

                OutlinedButton(
                    onClick = { importCsvLauncher.launch(arrayOf("text/*", "text/csv", "application/octet-stream")) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Importar CSV (FuerzaLog / Hevy / Strong)")
                }
            }

            // 5. Privacidad
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Privacidad total",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Todos tus datos viven 100% en tu celular. FuerzaLog no requiere internet, no pide cuenta, no muestra anuncios ni envía telemetría.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showImportJsonModeDialog) {
        AlertDialog(
            onDismissRequest = { showImportJsonModeDialog = false },
            title = { Text("Importar respaldo JSON") },
            text = {
                Text("¿Quieres combinar el respaldo con tus datos actuales o reemplazar todo el historial existente?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showImportJsonModeDialog = false
                        pendingImportJsonReplace = false
                        importJsonLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                    }
                ) {
                    Text("Combinar")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showImportJsonModeDialog = false }) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = {
                            showImportJsonModeDialog = false
                            pendingImportJsonReplace = true
                            importJsonLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("Reemplazar")
                    }
                }
            }
        )
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun formatNumber(value: Double): String {
    return if (abs(value - value.toInt()) < 0.05) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
