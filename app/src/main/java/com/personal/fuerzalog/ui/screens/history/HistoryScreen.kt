package com.personal.fuerzalog.ui.screens.history

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.fuerzalog.data.local.entity.BodyMeasurementEntity
import com.personal.fuerzalog.domain.model.SetType
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.ui.components.PersonaRankBadge
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val dateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM yyyy · HH:mm", Locale("es", "419"))
private val shortDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd MMM", Locale("es", "419"))

@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalPersonaPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Sesiones", "Progreso", "Medidas")

    var selectedSession by remember { mutableStateOf<SessionSummaryUi?>(null) }
    var sessionToDelete by remember { mutableStateOf<SessionSummaryUi?>(null) }
    var showAddMeasurementDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = palette.background,
        floatingActionButton = {
            if (selectedTab == 2) {
                FloatingActionButton(
                    onClick = { showAddMeasurementDialog = true },
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.hardShadow(palette.secondaryGold, 3.dp, 3.dp, 4.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar medición")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "HISTORIAL Y PROGRESO",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Todo tu historial completo, sin límite de tiempo",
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
                                letterSpacing = 0.5.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.primary)
                }
            } else {
                when (selectedTab) {
                    0 -> SessionsTab(
                        sessions = state.sessions,
                        unit = state.settings.unit,
                        onSelectSession = { selectedSession = it }
                    )

                    1 -> ProgressTab(
                        state = state,
                        onSelectExercise = viewModel::selectExercise,
                        onSelectMetric = viewModel::selectMetric
                    )

                    else -> MeasurementsTab(
                        measurements = state.measurements,
                        unit = state.settings.unit,
                        onDelete = viewModel::deleteMeasurement
                    )
                }
            }
        }
    }

    selectedSession?.let { summary ->
        SessionDetailDialog(
            summary = summary,
            unit = state.settings.unit,
            onDismiss = { selectedSession = null },
            onRequestDelete = {
                selectedSession = null
                sessionToDelete = summary
            }
        )
    }

    sessionToDelete?.let { summary ->
        AlertDialog(
            onDismissRequest = { sessionToDelete = null },
            containerColor = palette.card,
            shape = RoundedCornerShape(4.dp),
            title = { Text("Eliminar sesión", color = palette.textPrimary, fontWeight = FontWeight.Black) },
            text = {
                Text(
                    "¿Seguro que deseas eliminar \"${summary.workout.session.routineName}\"? Esta acción no se puede deshacer.",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteSession(summary.id)
                        sessionToDelete = null
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.error,
                        contentColor = Color.White
                    )
                ) {
                    Text("Eliminar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { sessionToDelete = null }) {
                    Text("Cancelar", color = palette.textSecondary)
                }
            }
        )
    }

    if (showAddMeasurementDialog) {
        AddMeasurementDialog(
            unit = state.settings.unit,
            onDismiss = { showAddMeasurementDialog = false },
            onSave = { bw, waist, chest, arm, thigh, bf, notes ->
                viewModel.addMeasurement(bw, waist, chest, arm, thigh, bf, notes)
                showAddMeasurementDialog = false
            }
        )
    }
}

@Composable
private fun SessionsTab(
    sessions: List<SessionSummaryUi>,
    unit: WeightUnit,
    onSelectSession: (SessionSummaryUi) -> Unit
) {
    val palette = LocalPersonaPalette.current
    if (sessions.isEmpty()) {
        EmptyStateBox(
            icon = Icons.Default.History,
            title = "Aún no tienes sesiones",
            subtitle = "Cuando completes un entrenamiento aparecerá aquí con todas sus series y récords."
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(items = sessions, key = { _, it -> it.id }) { index, summary ->
            val s = summary.workout.session
            val volumeDisplay = unit.kgToDisplay(summary.computedVolumeKg)
            val isFirst = index == 0

            val cardModifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isFirst) Modifier.hardShadow(palette.primary, 3.dp, 3.dp, 4.dp)
                    else Modifier
                )
                .clickable { onSelectSession(summary) }

            Card(
                modifier = cardModifier,
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, if (isFirst) palette.primary else palette.border)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.routineName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (summary.prCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = palette.secondaryGold,
                                border = BorderStroke(1.dp, Color.Black)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = Color.Black
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "${summary.prCount} PR",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatTimestamp(s.startedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            CompactStat(label = "Duración", value = formatDuration(s.durationSeconds))
                            CompactStat(
                                label = "Volumen",
                                value = "${formatNumber(volumeDisplay)} ${unit.displayName}"
                            )
                            CompactStat(label = "Series", value = "${summary.effectiveSets}")
                        }
                        Text(
                            text = "VER DETALLE >",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = palette.secondaryGold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressTab(
    state: HistoryUiState,
    onSelectExercise: (Long) -> Unit,
    onSelectMetric: (ProgressMetric) -> Unit
) {
    val palette = LocalPersonaPalette.current
    val unit = state.settings.unit

    if (state.exercisesWithHistory.isEmpty()) {
        EmptyStateBox(
            icon = Icons.Default.TrendingUp,
            title = "Sin datos de progreso todavía",
            subtitle = "Registra series efectivas en tus entrenamientos para ver gráficas de 1RM, volumen semanal y rangos."
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "exercise_selector") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "EVOLUCIÓN POR EJERCICIO",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.exercisesWithHistory, key = { it.id }) { ex ->
                        val selected = ex.id == state.selectedExerciseId
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onSelectExercise(ex.id) },
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) palette.primary else palette.card,
                            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border)
                        ) {
                            Text(
                                text = ex.name.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (selected) palette.onPrimary else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProgressMetric.entries.forEach { metric ->
                        val selected = state.selectedMetric == metric
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onSelectMetric(metric) },
                            shape = RoundedCornerShape(4.dp),
                            color = if (selected) palette.primary else palette.card,
                            border = BorderStroke(1.dp, if (selected) palette.primary else palette.border)
                        ) {
                            Text(
                                text = metric.label.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Black else FontWeight.SemiBold,
                                color = if (selected) palette.onPrimary else palette.textSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        item(key = "progress_chart") {
            Card(
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CompactStat(
                            label = "Mejor 1RM est.",
                            value = "${formatNumber(unit.kgToDisplay(state.best1RmForSelectedKg))} ${unit.displayName}"
                        )
                        CompactStat(
                            label = "Peso máximo",
                            value = "${formatNumber(unit.kgToDisplay(state.maxWeightForSelectedKg))} ${unit.displayName}"
                        )
                        CompactStat(
                            label = "Sesiones",
                            value = "${state.progressPoints.size}"
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LineProgressChart(
                        points = state.progressPoints,
                        unit = unit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                    )
                }
            }
        }

        item(key = "weekly_volume_header") {
            Text(
                text = "SERIES SEMANALES EFECTIVAS POR MÚSCULO",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
            )
        }

        item(key = "weekly_volume_card") {
            Card(
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    state.weeklyMuscleVolume.forEach { vol ->
                        val progress = (vol.setsThisWeek.toFloat() / vol.targetMaxSets.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = vol.muscle.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = "${vol.setsThisWeek} series",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.primary,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                color = palette.primary,
                                trackColor = palette.elevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                            )
                        }
                    }
                }
            }
        }

        if (state.exerciseRanks.isNotEmpty()) {
            item(key = "ranks_header") {
                Text(
                    text = "RANGOS DE FUERZA ACTUALES",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = palette.textPrimary
                )
            }
            items(state.exerciseRanks, key = { "rank_${it.id}" }) { rankItem ->
                Card(
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = palette.card),
                    border = BorderStroke(1.dp, palette.border)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rankItem.exercise.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "1RM est.: ${formatNumber(unit.kgToDisplay(rankItem.best1RmKg))} ${unit.displayName} · Ratio ${String.format(Locale.US, "%.2f", rankItem.rank.ratio)}×",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        PersonaRankBadge(
                            label = rankItem.rank.displayLabel,
                            badgeColor = Color(rankItem.rank.tier.colorHex)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LineProgressChart(
    points: List<ProgressPointUi>,
    unit: WeightUnit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Sin puntos registrados",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary
            )
        }
        return
    }

    val lineColor = palette.primary
    val gridColor = palette.border
    val values = points.map { unit.kgToDisplay(it.valueKg) }
    val minVal = values.minOrNull() ?: 0.0
    val maxVal = values.maxOrNull() ?: 1.0
    val range = (maxVal - minVal).takeIf { it > 0.001 } ?: 1.0
    val paddedMin = (minVal - range * 0.15).coerceAtLeast(0.0)
    val paddedMax = maxVal + range * 0.15
    val paddedRange = (paddedMax - paddedMin).coerceAtLeast(0.1)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Máx: ${formatNumber(maxVal)} ${unit.displayName}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            Text(
                text = "Mín: ${formatNumber(minVal)} ${unit.displayName}",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val w = size.width
            val h = size.height
            val padX = 14.dp.toPx()
            val padY = 12.dp.toPx()
            val chartW = (w - padX * 2).coerceAtLeast(1f)
            val chartH = (h - padY * 2).coerceAtLeast(1f)

            // Líneas horizontales guía
            for (i in 0..3) {
                val y = padY + chartH * (i / 3f)
                drawLine(
                    color = gridColor.copy(alpha = 0.7f),
                    start = Offset(padX, y),
                    end = Offset(w - padX, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val coords = values.mapIndexed { idx, v ->
                val x = if (values.size == 1) {
                    w / 2f
                } else {
                    padX + chartW * (idx.toFloat() / (values.size - 1).toFloat())
                }
                val normalized = ((v - paddedMin) / paddedRange).toFloat().coerceIn(0f, 1f)
                val y = padY + chartH * (1f - normalized)
                Offset(x, y)
            }

            if (coords.size >= 2) {
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(linePath)
                    lineTo(coords.last().x, padY + chartH)
                    lineTo(coords.first().x, padY + chartH)
                    close()
                }
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineColor.copy(alpha = 0.25f), Color.Transparent),
                        startY = padY,
                        endY = padY + chartH
                    )
                )
                drawPath(
                    path = linePath,
                    color = lineColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            coords.forEach { pt ->
                drawCircle(color = lineColor, radius = 5.dp.toPx(), center = pt)
                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = pt)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatShortDate(points.first().timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
            if (points.size > 1) {
                Text(
                    text = formatShortDate(points.last().timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun MeasurementsTab(
    measurements: List<BodyMeasurementEntity>,
    unit: WeightUnit,
    onDelete: (Long) -> Unit
) {
    val palette = LocalPersonaPalette.current
    if (measurements.isEmpty()) {
        EmptyStateBox(
            icon = Icons.Default.MonitorWeight,
            title = "Sin mediciones corporales",
            subtitle = "Toca + para registrar peso corporal, cintura, pecho, brazo, muslo o porcentaje de grasa."
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(measurements, key = { it.id }) { m ->
            Card(
                shape = RoundedCornerShape(4.dp),
                colors = CardDefaults.cardColors(containerColor = palette.card),
                border = BorderStroke(1.dp, palette.border)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = formatTimestamp(m.recordedAt),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary
                        )
                        IconButton(onClick = { onDelete(m.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Eliminar medición",
                                modifier = Modifier.size(18.dp),
                                tint = palette.error
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val itemsList = buildList {
                        m.bodyWeightKg?.let { add("Peso" to "${formatNumber(unit.kgToDisplay(it))} ${unit.displayName}") }
                        m.bodyFatPct?.let { add("Grasa" to "${formatNumber(it)}%") }
                        m.waistCm?.let { add("Cintura" to "${formatNumber(it)} cm") }
                        m.chestCm?.let { add("Pecho" to "${formatNumber(it)} cm") }
                        m.armCm?.let { add("Brazo" to "${formatNumber(it)} cm") }
                        m.thighCm?.let { add("Muslo" to "${formatNumber(it)} cm") }
                    }

                    itemsList.chunked(3).forEach { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            rowItems.forEach { (label, valText) ->
                                CompactStat(label = label, value = valText)
                            }
                        }
                    }

                    if (m.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = m.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SessionDetailDialog(
    summary: SessionSummaryUi,
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val palette = LocalPersonaPalette.current
    val grouped = remember(summary.workout.sets) {
        summary.workout.sets.groupBy { it.exerciseName }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(4.dp),
        title = {
            Column {
                Text(
                    summary.workout.session.routineName,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = formatTimestamp(summary.workout.session.startedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CompactStat("Duración", formatDuration(summary.workout.session.durationSeconds))
                    CompactStat("Volumen", "${formatNumber(unit.kgToDisplay(summary.computedVolumeKg))} ${unit.displayName}")
                    CompactStat("PRs", "${summary.prCount}")
                }
                HorizontalDivider(color = palette.border)

                grouped.forEach { (exerciseName, sets) ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = exerciseName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Black,
                            color = palette.primary
                        )
                        sets.forEachIndexed { idx, set ->
                            val typeBadge = runCatching { SetType.valueOf(set.setType).displayName }.getOrDefault("N")
                            val rpeText = set.rpe?.let { " · RPE ${formatNumber(it)}" } ?: ""
                            val prTag = if (set.isPr) "  ★ PR" else ""
                            Text(
                                text = "${idx + 1} ($typeBadge): ${formatNumber(unit.kgToDisplay(set.weightKg))} ${unit.displayName} × ${set.reps}$rpeText$prTag",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (set.isPr) Color.Black else palette.textPrimary,
                                fontWeight = if (set.isPr) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (set.isPr) palette.secondaryGold
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = palette.secondaryGold, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onRequestDelete,
                colors = ButtonDefaults.textButtonColors(contentColor = palette.error)
            ) {
                Text("Eliminar sesión")
            }
        }
    )
}

@Composable
private fun AddMeasurementDialog(
    unit: WeightUnit,
    onDismiss: () -> Unit,
    onSave: (
        bodyWeightDisplay: Double?,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        thighCm: Double?,
        bodyFatPct: Double?,
        notes: String
    ) -> Unit
) {
    val palette = LocalPersonaPalette.current
    var weight by remember { mutableStateOf("") }
    var bodyFat by remember { mutableStateOf("") }
    var waist by remember { mutableStateOf("") }
    var chest by remember { mutableStateOf("") }
    var arm by remember { mutableStateOf("") }
    var thigh by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        shape = RoundedCornerShape(4.dp),
        title = { Text("Nueva medición", color = palette.textPrimary, fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weight,
                        onValueChange = { weight = it },
                        label = { Text("Peso (${unit.displayName})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bodyFat,
                        onValueChange = { bodyFat = it },
                        label = { Text("% grasa") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = waist,
                        onValueChange = { waist = it },
                        label = { Text("Cintura (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = chest,
                        onValueChange = { chest = it },
                        label = { Text("Pecho (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = arm,
                        onValueChange = { arm = it },
                        label = { Text("Brazo (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thigh,
                        onValueChange = { thigh = it },
                        label = { Text("Muslo (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas (opcional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        parseOptDouble(weight),
                        parseOptDouble(waist),
                        parseOptDouble(chest),
                        parseOptDouble(arm),
                        parseOptDouble(thigh),
                        parseOptDouble(bodyFat),
                        notes
                    )
                },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary
                )
            ) {
                Text("Guardar", fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = palette.textSecondary)
            }
        }
    )
}

@Composable
private fun CompactStat(label: String, value: String) {
    val palette = LocalPersonaPalette.current
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary,
            fontSize = 10.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Black,
            color = palette.textPrimary
        )
    }
}

@Composable
private fun EmptyStateBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    val palette = LocalPersonaPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = palette.textSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
        }
    }
}

private fun parseOptDouble(raw: String): Double? =
    raw.trim().replace(',', '.').toDoubleOrNull()

private fun formatTimestamp(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(dateFormatter)

private fun formatShortDate(ms: Long): String =
    Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(shortDateFormatter)

private fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val hrs = mins / 60
    return if (hrs > 0) "${hrs}h ${mins % 60}m" else "${mins} min"
}

private fun formatNumber(value: Double): String {
    return if (abs(value - value.toInt()) < 0.05) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
