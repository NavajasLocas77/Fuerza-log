package com.personal.fuerzalog.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.fuerzalog.domain.model.AlarmSoundMode
import com.personal.fuerzalog.domain.model.AppThemeMode
import com.personal.fuerzalog.platform.AlarmSoundPlayer
import com.personal.fuerzalog.domain.model.UserSex
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.ui.components.P3ReloadPreviewCard
import com.personal.fuerzalog.ui.components.PersonaCtaButton
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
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
    val palette = LocalPersonaPalette.current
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "AJUSTES Y RESPALDO",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary,
                letterSpacing = 1.sp
            )

            // 1. Privacidad (estilo banner verde de alto contraste como en el diseño)
            Card(
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.5.dp, palette.success)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = null,
                        tint = palette.success,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "100% LOCAL, SIN CUENTA, SIN ANUNCIOS",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Todos tus datos viven en tu celular. No pide cuenta ni envía telemetría; internet solo se usa si buscas actualizaciones en GitHub Releases.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }

            // 2. TEMA VISUAL (P5 Crimson / P3 Cyber Cyan)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TEMA VISUAL",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary,
                    letterSpacing = 0.8.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ThemeOptionCard(
                        title = "P5 CRIMSON",
                        selected = settings.themeMode == AppThemeMode.P5_CRIMSON,
                        accentColor = Color(0xFFE30220),
                        swatches = listOf(Color(0xFF000000), Color(0xFFE30220), Color(0xFFFFD700)),
                        onClick = { viewModel.updateThemeMode(AppThemeMode.P5_CRIMSON) },
                        modifier = Modifier.weight(1f)
                    )
                    ThemeOptionCard(
                        title = "P3 CYAN",
                        selected = settings.themeMode == AppThemeMode.P3_CYAN,
                        accentColor = Color(0xFF00E4FF),
                        swatches = listOf(Color(0xFF031927), Color(0xFF00E4FF), Color(0xFFFFFFFF)),
                        onClick = { viewModel.updateThemeMode(AppThemeMode.P3_CYAN) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (settings.themeMode == AppThemeMode.P3_CYAN) {
                    P3ReloadPreviewCard()
                }
            }

            // 2b. SONIDO DE ALARMA Y PERFIL DE ENTRENO
            SectionCard(title = "Alarma de descanso") {
                val audioPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.OpenDocument()
                ) { uri ->
                    if (uri != null) {
                        runCatching {
                            context.contentResolver.takePersistableUriPermission(
                                uri,
                                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                            )
                        }
                        viewModel.updateAlarmSound(AlarmSoundMode.CUSTOM_URI, uri.toString())
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AlarmSoundMode.entries.forEach { mode ->
                        val selected = settings.alarmSoundMode == mode
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    if (mode == AlarmSoundMode.CUSTOM_URI) {
                                        audioPickerLauncher.launch(arrayOf("audio/*"))
                                    } else {
                                        viewModel.updateAlarmSound(mode)
                                    }
                                },
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) palette.primary else palette.elevated,
                            border = BorderStroke(1.dp, if (selected) palette.secondaryGold else palette.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = mode.displayName.uppercase(),
                                    color = if (selected) palette.onPrimary else palette.textPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.Bold
                                )
                                if (selected) {
                                    Text(
                                        text = "ACTIVA",
                                        color = if (selected) palette.onPrimary else palette.secondaryGold,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                AlarmSoundPlayer.play(
                                    context = context,
                                    mode = settings.alarmSoundMode,
                                    customUriString = settings.customAlarmUri
                                )
                            },
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.secondaryGold,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("PROBAR ALARMA", fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { AlarmSoundPlayer.stop() },
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.elevated,
                                contentColor = palette.textPrimary
                            ),
                            modifier = Modifier.weight(0.6f)
                        ) {
                            Text("DETENER", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    HorizontalDivider(color = palette.border)
                    Text(
                        text = "Perfil: ${settings.difficultyLevel.displayName} · ${settings.trainingGoal.displayName} · ${settings.trainingDaysPerWeek} días/sem",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Button(
                        onClick = { viewModel.reopenOnboarding() },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.elevated,
                            contentColor = palette.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("REABRIR GUÍA INICIAL / GENERAR RUTINAS", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }
            }

            // 3. Ajustes generales / Entrenamiento
            SectionCard(title = "Preferencias generales") {
                Text(
                    text = "Unidad de peso",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeightUnit.entries.forEach { u ->
                        val selected = settings.unit == u
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { viewModel.updateUnit(u) },
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) palette.primary else palette.elevated,
                            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border)
                        ) {
                            Text(
                                text = if (u == WeightUnit.KG) "KILOGRAMOS (KG)" else "LIBRAS (LB)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (selected) palette.onPrimary else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.border)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Descanso por defecto", style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                    Text(
                        text = "${settings.defaultRestSeconds} s",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = palette.primary
                    )
                }
                Slider(
                    value = settings.defaultRestSeconds.toFloat(),
                    onValueChange = { viewModel.updateDefaultRestSeconds((it / 15f).roundToInt() * 15) },
                    valueRange = 30f..300f,
                    colors = SliderDefaults.colors(
                        thumbColor = palette.primary,
                        activeTrackColor = palette.primary,
                        inactiveTrackColor = palette.elevated
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(45, 60, 90, 120, 180).forEach { sec ->
                        val selected = settings.defaultRestSeconds == sec
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { viewModel.updateDefaultRestSeconds(sec) },
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) palette.primary else palette.elevated,
                            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${sec}S",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                    color = if (selected) palette.onPrimary else palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.updateDefaultRestSeconds((settings.defaultRestSeconds - 15).coerceAtLeast(30)) },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.elevated,
                            contentColor = palette.textPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("-15 SEG", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { viewModel.updateDefaultRestSeconds((settings.defaultRestSeconds + 15).coerceAtMost(300)) },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.elevated,
                            contentColor = palette.textPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+15 SEG", fontWeight = FontWeight.Black, fontSize = 11.sp)
                    }
                }

                HorizontalDivider(color = palette.border)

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
                        shape = RoundedCornerShape(4.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = barWeightText.trim().replace(',', '.').toDoubleOrNull()
                            if (parsed != null && parsed >= 0.0) {
                                viewModel.updateDefaultBarWeightKg(settings.unit.displayToKg(parsed))
                            }
                        },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary
                        )
                    ) {
                        Text("FIJAR", fontWeight = FontWeight.Black)
                    }
                }

                HorizontalDivider(color = palette.border)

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

            // 4. Perfil para rangos de fuerza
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
                        shape = RoundedCornerShape(4.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val parsed = bodyWeightText.trim().replace(',', '.').toDoubleOrNull()
                            if (parsed != null && parsed > 0.0) {
                                viewModel.updateBodyWeightKg(settings.unit.displayToKg(parsed))
                            }
                        },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary
                        )
                    ) {
                        Text("GUARDAR", fontWeight = FontWeight.Black)
                    }
                }

                Text(
                    text = "Sexo de referencia",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserSex.entries.forEach { sex ->
                        val selected = settings.userSex == sex
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { viewModel.updateUserSex(sex) },
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) palette.primary else palette.elevated,
                            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border)
                        ) {
                            Text(
                                text = sex.displayName.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (selected) palette.onPrimary else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // 5. Inventario real de discos
            SectionCard(title = "Inventario real de discos (pares)") {
                Text(
                    text = "Indica cuántos pares de cada disco tienes en tu gimnasio para la calculadora automática.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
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
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable(enabled = currentPairs > 0) {
                                        viewModel.updatePlatePairs(weightKg, currentPairs - 1)
                                    },
                                shape = RoundedCornerShape(4.dp),
                                color = palette.elevated,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Remove,
                                        contentDescription = "Quitar par",
                                        tint = if (currentPairs > 0) palette.textPrimary else palette.textSecondary.copy(alpha = 0.4f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier.width(34.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$currentPairs",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Black,
                                    color = palette.textPrimary
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable {
                                        viewModel.updatePlatePairs(weightKg, currentPairs + 1)
                                    },
                                shape = RoundedCornerShape(4.dp),
                                color = palette.elevated,
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = "Agregar par",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Respaldo y portabilidad (SAF)
            SectionCard(title = "Respaldo y portabilidad") {
                Text(
                    text = "Exporta o restaura tus datos usando el selector nativo de archivos de Android.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )

                val today = remember { LocalDate.now().toString() }

                PersonaCtaButton(
                    text = "Exportar respaldo JSON",
                    onClick = { exportJsonLauncher.launch("fuerzalog_respaldo_$today.json") },
                    icon = Icons.Default.Download,
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shadowColor = palette.secondaryGold,
                    skewDegrees = 0f,
                    height = 50.dp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showImportJsonModeDialog = true },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "IMPORTAR JSON",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = { exportCsvLauncher.launch("fuerzalog_historial_$today.csv") },
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = palette.textPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "EXPORTAR CSV",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }
                }

                OutlinedButton(
                    onClick = { importCsvLauncher.launch(arrayOf("text/*", "text/csv", "application/octet-stream")) },
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        Icons.Default.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = palette.textPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "IMPORTAR CSV (FUERZALOG / HEVY / STRONG)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }

    if (showImportJsonModeDialog) {
        AlertDialog(
            onDismissRequest = { showImportJsonModeDialog = false },
            containerColor = palette.card,
            shape = RoundedCornerShape(4.dp),
            title = { Text("Importar respaldo JSON", color = palette.textPrimary, fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "¿Quieres combinar el respaldo con tus datos actuales o reemplazar todo el historial existente?",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showImportJsonModeDialog = false
                        pendingImportJsonReplace = false
                        importJsonLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    )
                ) {
                    Text("Combinar", fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showImportJsonModeDialog = false }) {
                        Text("Cancelar", color = palette.textSecondary)
                    }
                    Button(
                        onClick = {
                            showImportJsonModeDialog = false
                            pendingImportJsonReplace = true
                            importJsonLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                        },
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.error,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Reemplazar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
    }
}

@Composable
private fun ThemeOptionCard(
    title: String,
    selected: Boolean,
    accentColor: Color,
    swatches: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    val baseModifier = modifier
        .then(
            if (selected) Modifier.hardShadow(accentColor, 3.dp, 3.dp, 4.dp)
            else Modifier
        )
        .clip(RoundedCornerShape(4.dp))
        .background(palette.card)
        .border(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accentColor else palette.border,
            shape = RoundedCornerShape(4.dp)
        )
        .clickable(onClick = onClick)
        .padding(12.dp)

    Column(
        modifier = baseModifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (selected) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    modifier = Modifier.graphicsLayer { rotationZ = -4f },
                    color = accentColor,
                    shape = RoundedCornerShape(2.dp),
                    border = BorderStroke(1.dp, Color.Black)
                ) {
                    val textColor = if (accentColor.red * 0.299f + accentColor.green * 0.587f + accentColor.blue * 0.114f > 0.55f) {
                        Color.Black
                    } else {
                        Color.White
                    }
                    Text(
                        text = "ACTIVO",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        color = textColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            swatches.forEach { swatch ->
                Box(
                    modifier = Modifier
                        .size(width = 24.dp, height = 14.dp)
                        .background(swatch, RoundedCornerShape(2.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val palette = LocalPersonaPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = palette.textPrimary,
            letterSpacing = 0.8.sp
        )
        Card(
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = palette.card),
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                content()
            }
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
    val palette = LocalPersonaPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onPrimary,
                checkedTrackColor = palette.primary,
                uncheckedThumbColor = palette.textSecondary,
                uncheckedTrackColor = palette.elevated,
                uncheckedBorderColor = palette.border
            )
        )
    }
}

private fun formatNumber(value: Double): String {
    return if (abs(value - value.toInt()) < 0.05) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
