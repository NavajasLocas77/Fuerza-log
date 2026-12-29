package com.personal.fuerzalog.ui.screens.workout

import android.app.Activity
import android.os.SystemClock
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.ui.components.PlateCalculatorBottomSheet
import com.personal.fuerzalog.ui.components.SectionCard
import com.personal.fuerzalog.ui.components.SetTypeBadge
import com.personal.fuerzalog.ui.components.StatPill
import com.personal.fuerzalog.ui.components.WarmupCalculatorBottomSheet
import com.personal.fuerzalog.ui.components.formatDuration
import com.personal.fuerzalog.ui.components.formatNumberClean
import com.personal.fuerzalog.ui.components.formatWeight
import com.personal.fuerzalog.ui.screens.routines.ExercisePickerSheet
import com.personal.fuerzalog.ui.theme.AccentAmber
import com.personal.fuerzalog.ui.theme.AccentCyan
import com.personal.fuerzalog.ui.theme.AccentGreen
import com.personal.fuerzalog.ui.theme.AccentRed
import com.personal.fuerzalog.ui.theme.BgDeep
import com.personal.fuerzalog.ui.theme.BorderSubtle
import com.personal.fuerzalog.ui.theme.SurfaceCard
import com.personal.fuerzalog.ui.theme.SurfaceElevated
import com.personal.fuerzalog.ui.theme.TextMuted
import com.personal.fuerzalog.ui.theme.TextPrimary
import com.personal.fuerzalog.ui.theme.TextSecondary
import com.personal.fuerzalog.ui.theme.supersetColor
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    onWorkoutFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current

    // Mantener pantalla encendida si está activo en ajustes y hay entreno en curso
    val keepScreenOn = state.isActive && state.settings.keepScreenOn
    DisposableEffect(keepScreenOn, view) {
        val window = (view.context as? Activity)?.window
        if (keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            if (keepScreenOn) {
                window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    // Reloj de duración de sesión
    var elapsedSeconds by remember(state.isActive, state.startedAtMs) { mutableIntStateOf(0) }
    LaunchedEffect(state.isActive, state.startedAtMs) {
        if (state.isActive && state.startedAtMs > 0L) {
            while (true) {
                elapsedSeconds = ((System.currentTimeMillis() - state.startedAtMs) / 1000L)
                    .toInt()
                    .coerceAtLeast(0)
                delay(1_000L)
            }
        }
    }

    // Reloj monotónico para el temporizador de descanso
    var nowElapsedMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(state.restTimer.isRunning, state.restTimer.endElapsedRealtimeMs) {
        if (state.restTimer.isRunning) {
            while (true) {
                nowElapsedMs = SystemClock.elapsedRealtime()
                if (nowElapsedMs >= state.restTimer.endElapsedRealtimeMs) break
                delay(250L)
            }
        }
    }

    var showExercisePicker by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var plateSheetExerciseIdx by remember { mutableStateOf<Int?>(null) }
    var warmupSheetExerciseIdx by remember { mutableStateOf<Int?>(null) }

    if (!state.isActive) {
        EmptyWorkoutState(
            routines = state.availableRoutines,
            onStartEmpty = viewModel::startEmptyWorkout,
            onStartRoutine = viewModel::startFromRoutine,
            modifier = modifier
        )
        return
    }

    val timerRemaining = state.restTimer.remainingSeconds(nowElapsedMs)
    val showTimerBanner = state.restTimer.isRunning && timerRemaining > 0

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BgDeep
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showTimerBanner) {
                RestTimerBanner(
                    exerciseName = state.restTimer.exerciseName,
                    remainingSeconds = timerRemaining,
                    progress = state.restTimer.progress(nowElapsedMs),
                    onMinus15 = { viewModel.adjustRestTimer(context, -15) },
                    onPlus30 = { viewModel.adjustRestTimer(context, 30) },
                    onCancel = { viewModel.stopRestTimer(context) }
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "workout_header") {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.routineName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "En curso",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AccentGreen
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TextButton(onClick = { showDiscardDialog = true }) {
                                    Text("Descartar", color = AccentRed)
                                }
                                Button(
                                    onClick = { viewModel.finishWorkout(context, onWorkoutFinished) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentGreen,
                                        contentColor = Color(0xFF052210)
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text("Finalizar", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatPill(
                                label = "Tiempo",
                                value = formatDuration(elapsedSeconds),
                                accentColor = AccentCyan,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Volumen",
                                value = formatWeight(state.totalVolumeKg, state.settings.unit),
                                accentColor = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            StatPill(
                                label = "Series",
                                value = state.completedSetsCount.toString(),
                                accentColor = AccentGreen,
                                modifier = Modifier.weight(0.7f)
                            )
                            if (state.prCount > 0) {
                                StatPill(
                                    label = "PRs",
                                    value = state.prCount.toString(),
                                    accentColor = AccentAmber,
                                    modifier = Modifier.weight(0.6f)
                                )
                            }
                        }
                    }
                }

                itemsIndexed(
                    items = state.exercises,
                    key = { _, ex -> ex.id }
                ) { exIndex, liveExercise ->
                    LiveExerciseCard(
                        item = liveExercise,
                        unit = state.settings.unit,
                        showRpe = state.settings.showRpe,
                        onPinnedNoteChange = { viewModel.updatePinnedNote(exIndex, it) },
                        onOpenPlates = { plateSheetExerciseIdx = exIndex },
                        onOpenWarmup = { warmupSheetExerciseIdx = exIndex },
                        onAddSet = { viewModel.addSet(exIndex) },
                        onRemoveExercise = { viewModel.removeExercise(exIndex) },
                        onRemoveSet = { setIdx -> viewModel.removeSet(exIndex, setIdx) },
                        onCycleSetType = { setIdx -> viewModel.cycleSetType(exIndex, setIdx) },
                        onWeightChange = { setIdx, kg -> viewModel.updateSetWeight(exIndex, setIdx, kg) },
                        onRepsChange = { setIdx, reps -> viewModel.updateSetReps(exIndex, setIdx, reps) },
                        onRpeChange = { setIdx, rpe -> viewModel.updateSetRpe(exIndex, setIdx, rpe) },
                        onToggleComplete = { setIdx -> viewModel.toggleSetCompleted(context, exIndex, setIdx) }
                    )
                }

                item(key = "add_exercise_btn") {
                    OutlinedButton(
                        onClick = { showExercisePicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Agregar ejercicio", color = AccentCyan, fontWeight = FontWeight.SemiBold)
                    }
                }

                item(key = "workout_notes") {
                    SectionCard {
                        OutlinedTextField(
                            value = state.notes,
                            onValueChange = viewModel::updateWorkoutNotes,
                            label = { Text("Notas del entrenamiento") },
                            placeholder = { Text("Sensaciones, energía, ajustes para la próxima...") },
                            minLines = 2,
                            maxLines = 4,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AccentCyan,
                                unfocusedBorderColor = BorderSubtle,
                                focusedLabelColor = AccentCyan,
                                cursorColor = AccentCyan
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showExercisePicker) {
        ExercisePickerSheet(
            exercises = state.availableExercises,
            onDismiss = { showExercisePicker = false },
            onSelect = { exercise ->
                viewModel.addExercise(exercise)
                showExercisePicker = false
            }
        )
    }

    val pIdx = plateSheetExerciseIdx
    if (pIdx != null) {
        val targetExercise = state.exercises.getOrNull(pIdx)
        if (targetExercise != null) {
            val initialWeight = targetExercise.sets.lastOrNull { it.weightKg > 0.0 }?.weightKg
                ?: targetExercise.overloadSuggestion?.suggestedWeightKg
                ?: 60.0
            PlateCalculatorBottomSheet(
                initialWeightKg = initialWeight,
                barWeightKg = state.settings.defaultBarWeightKg,
                inventory = state.settings.plateInventory,
                unit = state.settings.unit,
                onDismiss = { plateSheetExerciseIdx = null },
                onApplyWeight = { weightKg ->
                    val firstIncomplete = targetExercise.sets.indexOfFirst { !it.isCompleted }
                        .takeIf { it >= 0 } ?: targetExercise.sets.lastIndex
                    if (firstIncomplete >= 0) {
                        viewModel.updateSetWeight(pIdx, firstIncomplete, weightKg)
                    }
                }
            )
        }
    }

    val wIdx = warmupSheetExerciseIdx
    if (wIdx != null) {
        val targetExercise = state.exercises.getOrNull(wIdx)
        if (targetExercise != null) {
            val initialWorking = targetExercise.sets.firstOrNull { it.weightKg > 0.0 }?.weightKg
                ?: targetExercise.overloadSuggestion?.suggestedWeightKg
                ?: 60.0
            WarmupCalculatorBottomSheet(
                initialWorkingWeightKg = initialWorking,
                barWeightKg = state.settings.defaultBarWeightKg,
                unit = state.settings.unit,
                onDismiss = { warmupSheetExerciseIdx = null },
                onAddWarmups = { workingKg, barKg ->
                    viewModel.addWarmupSets(wIdx, workingKg, barKg)
                }
            )
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text("Descartar entreno") },
            text = { Text("¿Seguro que deseas descartar esta sesión? Las series no guardadas se perderán.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        viewModel.discardWorkout(context)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Descartar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Seguir entrenando", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun EmptyWorkoutState(
    routines: List<com.personal.fuerzalog.data.local.entity.RoutineWithExercises>,
    onStartEmpty: () -> Unit,
    onStartRoutine: (com.personal.fuerzalog.data.local.entity.RoutineWithExercises) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BgDeep),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "hero") {
            SectionCard {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(AccentCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "Listo para entrenar",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Inicia un entreno vacío o elige una de tus rutinas guardadas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onStartEmpty,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen,
                            contentColor = Color(0xFF052210)
                        )
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Iniciar entreno vacío", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (routines.isNotEmpty()) {
            item(key = "pick_header") {
                Text(
                    text = "O elige una rutina",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(
                items = routines,
                key = { it.routine.id }
            ) { routine ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onStartRoutine(routine) }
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
                                text = routine.routine.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "${routine.routine.folder} · ${routine.exercises.size} ejercicios",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Iniciar",
                            tint = AccentCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RestTimerBanner(
    exerciseName: String,
    remainingSeconds: Int,
    progress: Float,
    onMinus15: () -> Unit,
    onPlus30: () -> Unit,
    onCancel: () -> Unit
) {
    Surface(
        color = SurfaceElevated,
        tonalElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = AccentCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = formatDuration(remainingSeconds),
                            style = MaterialTheme.typography.titleMedium,
                            color = AccentCyan,
                            fontWeight = FontWeight.Bold
                        )
                        if (exerciseName.isNotBlank()) {
                            Text(
                                text = exerciseName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = onMinus15,
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("-15s", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(
                        onClick = onPlus30,
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text("+30s", color = AccentCyan, fontWeight = FontWeight.SemiBold)
                    }
                    IconButton(onClick = onCancel, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "Cancelar descanso",
                            tint = AccentRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp),
                color = AccentCyan,
                trackColor = BorderSubtle
            )
        }
    }
}

@Composable
private fun LiveExerciseCard(
    item: LiveExerciseUi,
    unit: WeightUnit,
    showRpe: Boolean,
    onPinnedNoteChange: (String) -> Unit,
    onOpenPlates: () -> Unit,
    onOpenWarmup: () -> Unit,
    onAddSet: () -> Unit,
    onRemoveExercise: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onCycleSetType: (Int) -> Unit,
    onWeightChange: (Int, Double) -> Unit,
    onRepsChange: (Int, Int) -> Unit,
    onRpeChange: (Int, Double?) -> Unit,
    onToggleComplete: (Int) -> Unit
) {
    val ssColor = supersetColor(item.supersetGroup)
    var noteText by remember(item.id) { mutableStateOf(item.pinnedNote) }

    SectionCard(
        borderColor = ssColor?.copy(alpha = 0.75f) ?: BorderSubtle
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (ssColor != null) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(ssColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (ssColor != null && item.supersetGroup != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ssColor.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "S${item.supersetGroup}",
                                color = ssColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = "Rango: ${item.targetRepsMin}–${item.targetRepsMax} reps · Descanso: ${item.restSeconds}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onRemoveExercise, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Quitar ejercicio",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Nota fijada editable (ej. "asiento en 4")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceElevated)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = null,
                tint = AccentAmber,
                modifier = Modifier.size(14.dp)
            )
            BasicTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    onPinnedNoteChange(it)
                },
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 12.sp),
                cursorBrush = SolidColor(AccentCyan),
                decorationBox = { inner ->
                    if (noteText.isEmpty()) {
                        Text(
                            text = "Nota fija (ej. asiento en 4, agarre cerrado)...",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    inner()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Sugerencia de sobrecarga progresiva
        val suggestion = item.overloadSuggestion
        if (suggestion != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(AccentCyan.copy(alpha = 0.1f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = AccentCyan,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Objetivo: ${formatWeight(suggestion.suggestedWeightKg, unit)} × ${suggestion.suggestedReps} — ${suggestion.reason}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentCyan,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Encabezados de tabla
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SET",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "PREV",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.weight(1.1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = unit.displayName.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "REPS",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.weight(0.85f),
                textAlign = TextAlign.Center
            )
            if (showRpe) {
                Text(
                    text = "RPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.weight(0.7f),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.width(42.dp))
        }

        Spacer(modifier = Modifier.height(6.dp))

        item.sets.forEachIndexed { setIndex, setUi ->
            if (setIndex > 0) Spacer(modifier = Modifier.height(6.dp))
            SetRow(
                set = setUi,
                unit = unit,
                showRpe = showRpe,
                onCycleType = { onCycleSetType(setIndex) },
                onWeightChange = { onWeightChange(setIndex, it) },
                onRepsChange = { onRepsChange(setIndex, it) },
                onRpeChange = { onRpeChange(setIndex, it) },
                onToggleComplete = { onToggleComplete(setIndex) },
                onRemove = { onRemoveSet(setIndex) }
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = BorderSubtle)
        Spacer(modifier = Modifier.height(8.dp))

        // Botones rápidos: Discos, Calentamiento, + Serie
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = onOpenPlates,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    tint = AccentCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Discos", color = AccentCyan, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(
                onClick = onOpenWarmup,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = AccentAmber,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Calentar", color = AccentAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(
                onClick = onAddSet,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Rounded.Add,
                    contentDescription = null,
                    tint = AccentGreen,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text("Serie", color = AccentGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SetRow(
    set: LiveSetUi,
    unit: WeightUnit,
    showRpe: Boolean,
    onCycleType: () -> Unit,
    onWeightChange: (Double) -> Unit,
    onRepsChange: (Int) -> Unit,
    onRpeChange: (Double?) -> Unit,
    onToggleComplete: () -> Unit,
    onRemove: () -> Unit
) {
    val rowBg = if (set.isCompleted) {
        if (set.isPr) AccentAmber.copy(alpha = 0.14f) else AccentGreen.copy(alpha = 0.12f)
    } else {
        Color.Transparent
    }

    var weightText by remember(set.id, set.weightKg, unit) {
        mutableStateOf(
            if (set.weightKg <= 0.0) "" else formatNumberClean(unit.kgToDisplay(set.weightKg))
        )
    }
    var repsText by remember(set.id, set.reps) {
        mutableStateOf(if (set.reps <= 0) "" else set.reps.toString())
    }
    var rpeText by remember(set.id, set.rpe) {
        mutableStateOf(set.rpe?.let { formatNumberClean(it) } ?: "")
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg)
            .padding(vertical = 3.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        SetTypeBadge(
            setType = set.setType,
            onClick = onCycleType
        )

        val prevText = if (set.previousWeightKg != null && set.previousReps != null) {
            "${formatNumberClean(unit.kgToDisplay(set.previousWeightKg))}×${set.previousReps}"
        } else {
            "—"
        }
        Text(
            text = prevText,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .weight(1.1f)
                .clickable(onClick = onRemove)
        )

        CompactNumberInput(
            value = weightText,
            placeholder = "0",
            keyboardType = KeyboardType.Decimal,
            onValueChange = { raw ->
                weightText = raw
                val parsed = raw.replace(',', '.').toDoubleOrNull()
                if (parsed != null) {
                    onWeightChange(unit.displayToKg(parsed))
                } else if (raw.isBlank()) {
                    onWeightChange(0.0)
                }
            },
            modifier = Modifier.weight(1f)
        )

        CompactNumberInput(
            value = repsText,
            placeholder = "0",
            keyboardType = KeyboardType.Number,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() }
                repsText = filtered
                onRepsChange(filtered.toIntOrNull() ?: 0)
            },
            modifier = Modifier.weight(0.85f)
        )

        if (showRpe) {
            CompactNumberInput(
                value = rpeText,
                placeholder = "-",
                keyboardType = KeyboardType.Decimal,
                onValueChange = { raw ->
                    rpeText = raw
                    onRpeChange(raw.replace(',', '.').toDoubleOrNull())
                },
                modifier = Modifier.weight(0.7f)
            )
        }

        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 34.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    when {
                        set.isCompleted && set.isPr -> AccentAmber
                        set.isCompleted -> AccentGreen
                        else -> SurfaceElevated
                    }
                )
                .clickable(onClick = onToggleComplete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (set.isCompleted && set.isPr) {
                    Icons.Rounded.EmojiEvents
                } else {
                    Icons.Rounded.Check
                },
                contentDescription = if (set.isCompleted) "Completada" else "Marcar serie",
                tint = if (set.isCompleted) Color(0xFF052210) else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun CompactNumberInput(
    value: String,
    placeholder: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(AccentCyan),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = TextMuted,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    inner()
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
