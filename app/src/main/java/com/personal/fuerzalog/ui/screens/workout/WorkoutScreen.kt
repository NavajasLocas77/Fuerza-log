package com.personal.fuerzalog.ui.screens.workout

import android.app.Activity
import android.os.SystemClock
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.personal.fuerzalog.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.key
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.personal.fuerzalog.ui.theme.atlusFlashFrame
import com.personal.fuerzalog.ui.theme.atlusImpactShake
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Flag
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.domain.progression.StrengthCalculations
import com.personal.fuerzalog.ui.components.BrokenPrItem
import com.personal.fuerzalog.ui.components.CompletedWorkoutSummary
import com.personal.fuerzalog.ui.components.DimmedLeadingZeroText
import com.personal.fuerzalog.ui.components.PersonaConfirmDialog
import com.personal.fuerzalog.ui.components.PersonaCtaButton
import com.personal.fuerzalog.ui.components.PersonaHeaderBadge
import com.personal.fuerzalog.ui.components.PersonaPrBanner
import com.personal.fuerzalog.ui.components.PersonaWorkoutSummaryOverlay
import com.personal.fuerzalog.ui.components.PlateCalculatorBottomSheet
import com.personal.fuerzalog.ui.components.SectionCard
import com.personal.fuerzalog.ui.components.SetTypeBadge
import com.personal.fuerzalog.ui.components.WarmupCalculatorBottomSheet
import com.personal.fuerzalog.ui.components.formatDuration
import com.personal.fuerzalog.ui.components.formatNumberClean
import com.personal.fuerzalog.ui.components.formatWeight
import com.personal.fuerzalog.ui.components.hardShadow
import com.personal.fuerzalog.ui.components.subtleHalftoneHeader
import com.personal.fuerzalog.ui.screens.routines.ExercisePickerSheet
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.supersetColor
import kotlinx.coroutines.delay

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel,
    onWorkoutFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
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

    // Estado local para disparar el banner "¡NUEVO PR!" cuando aumenta state.prCount
    var lastPrCount by remember(state.isActive, state.startedAtMs) { mutableIntStateOf(state.prCount) }
    var prBannerVisible by remember(state.isActive, state.startedAtMs) { mutableStateOf(false) }
    var prBannerExercise by remember(state.isActive, state.startedAtMs) { mutableStateOf("") }
    var prBannerWeightReps by remember(state.isActive, state.startedAtMs) { mutableStateOf("") }
    var prBanner1Rm by remember(state.isActive, state.startedAtMs) { mutableStateOf("") }

    LaunchedEffect(state.prCount) {
        if (state.prCount > lastPrCount) {
            val latestPr = state.exercises
                .flatMap { ex -> ex.sets.filter { it.isCompleted && it.isPr }.map { ex.exercise.name to it } }
                .maxByOrNull { (_, s) -> StrengthCalculations.estimate1RmEpley(s.weightKg, s.reps) }
            if (latestPr != null) {
                val (exName, set) = latestPr
                val est1Rm = StrengthCalculations.estimate1RmEpley(set.weightKg, set.reps)
                prBannerExercise = exName
                prBannerWeightReps = "${formatWeight(set.weightKg, state.settings.unit)} × ${set.reps}"
                prBanner1Rm = formatNumberClean(state.settings.unit.kgToDisplay(est1Rm))
                prBannerVisible = true
            }
        } else if (state.prCount == 0) {
            prBannerVisible = false
        }
        lastPrCount = state.prCount
    }

    var showExercisePicker by remember { mutableStateOf(false) }
    var showDiscardDialog by remember { mutableStateOf(false) }
    var completedSummary by remember { mutableStateOf<CompletedWorkoutSummary?>(null) }
    var plateSheetExerciseIdx by remember { mutableStateOf<Int?>(null) }
    var warmupSheetExerciseIdx by remember { mutableStateOf<Int?>(null) }

    val summaryToShow = completedSummary
    if (summaryToShow != null) {
        PersonaWorkoutSummaryOverlay(
            summary = summaryToShow,
            onDone = {
                completedSummary = null
                onWorkoutFinished()
            }
        )
        return
    }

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
        containerColor = palette.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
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
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "pr_banner") {
                    PersonaPrBanner(
                        visible = prBannerVisible,
                        exerciseName = prBannerExercise,
                        weightRepsLabel = prBannerWeightReps,
                        estimated1RmLabel = prBanner1Rm,
                        onDismiss = { prBannerVisible = false }
                    )
                }

                item(key = "workout_header") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.routineName.uppercase(),
                                color = palette.textPrimary,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.6.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { showDiscardDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "DESCARTAR",
                                    color = palette.error,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PersonaStatTile(
                                label = "DURACIÓN",
                                value = formatDuration(elapsedSeconds),
                                valueColor = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            PersonaStatTile(
                                label = "VOLUMEN",
                                value = formatWeight(state.totalVolumeKg, state.settings.unit),
                                valueColor = palette.textPrimary,
                                modifier = Modifier.weight(1.1f)
                            )
                            PersonaStatTile(
                                label = "SERIES",
                                value = state.completedSetsCount.toString(),
                                valueColor = palette.success,
                                modifier = Modifier.weight(0.75f)
                            )
                            if (state.prCount > 0) {
                                PersonaStatTile(
                                    label = "RÉCORDS",
                                    value = "${state.prCount} PR",
                                    valueColor = palette.secondaryGold,
                                    modifier = Modifier.weight(0.8f)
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
                            .height(46.dp),
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = palette.card,
                            contentColor = palette.primary
                        )
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "AGREGAR EJERCICIO",
                            color = palette.primary,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            letterSpacing = 0.6.sp
                        )
                    }
                }

                item(key = "workout_notes") {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.card,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            OutlinedTextField(
                                value = state.notes,
                                onValueChange = viewModel::updateWorkoutNotes,
                                label = { Text("Notas del entrenamiento") },
                                placeholder = { Text("Sensaciones, energía, ajustes para la próxima...") },
                                minLines = 2,
                                maxLines = 4,
                                shape = RoundedCornerShape(4.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = palette.primary,
                                    unfocusedBorderColor = palette.border,
                                    focusedLabelColor = palette.primary,
                                    cursorColor = palette.primary,
                                    focusedTextColor = palette.textPrimary,
                                    unfocusedTextColor = palette.textPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                item(key = "finish_workout_cta") {
                    Box(modifier = Modifier.padding(top = 6.dp, bottom = 6.dp)) {
                        PersonaCtaButton(
                            text = "FINALIZAR ENTRENO",
                            onClick = {
                                val prList = state.exercises.flatMap { ex ->
                                    ex.sets.filter { it.isCompleted && it.isPr }.map { set ->
                                        val est1Rm = StrengthCalculations.estimate1RmEpley(set.weightKg, set.reps)
                                        BrokenPrItem(
                                            exerciseName = ex.exercise.name,
                                            detail = "${formatWeight(set.weightKg, state.settings.unit)} × ${set.reps} · 1RM ${formatNumberClean(state.settings.unit.kgToDisplay(est1Rm))}"
                                        )
                                    }
                                }
                                val snapshot = CompletedWorkoutSummary(
                                    routineName = state.routineName,
                                    durationSeconds = elapsedSeconds,
                                    completedSets = state.completedSetsCount,
                                    totalVolumeLabel = formatWeight(state.totalVolumeKg, state.settings.unit),
                                    prItems = prList
                                )
                                completedSummary = snapshot
                                viewModel.finishWorkout(context) {}
                            },
                            icon = Icons.Rounded.Flag,
                            containerColor = palette.primary,
                            contentColor = palette.onPrimary,
                            shadowColor = palette.secondaryGold,
                            skewDegrees = -1.5f,
                            height = 54.dp
                        )
                    }
                }
            }
        }

            // Mascota asomada en el borde derecho motivándote (tocable para frases!)
            val cheerQuotes = remember {
                listOf(
                    "¡Una más!",
                    "¡Con todo!",
                    "¡Se siente el poder!",
                    "¡Hoy cae PR!",
                    "¡Buen ritmo!"
                )
            }
            var showMascotQuote by remember { mutableStateOf(false) }
            var quoteIdx by remember { mutableStateOf(0) }
            var mascotBounce by remember { mutableStateOf(0) }

            LaunchedEffect(showMascotQuote, quoteIdx) {
                if (showMascotQuote) {
                    delay(2400L)
                    showMascotQuote = false
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.End
            ) {
                if (showMascotQuote) {
                    Box(
                        modifier = Modifier
                            .padding(end = 6.dp, bottom = 2.dp)
                            .graphicsLayer { rotationZ = -3f }
                            .background(Color.White, RoundedCornerShape(3.dp))
                            .border(1.5.dp, Color.Black, RoundedCornerShape(3.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = cheerQuotes[quoteIdx % cheerQuotes.size].uppercase(),
                            color = Color.Black,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
                Image(
                    painter = painterResource(id = R.drawable.mascot_peek),
                    contentDescription = "Mascota animando",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(78.dp)
                        .atlusImpactShake(triggerCount = mascotBounce)
                        .clickable {
                            mascotBounce++
                            quoteIdx++
                            showMascotQuote = true
                        }
                )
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
        PersonaConfirmDialog(
            tag = "CONFIRMAR ACCIÓN",
            title = "¿DESCARTAR ENTRENO?",
            message = "Las series registradas en esta sesión que no se hayan guardado se perderán.",
            confirmLabel = "SÍ, DESCARTAR",
            cancelLabel = "SEGUIR ENTRENANDO",
            onConfirm = {
                showDiscardDialog = false
                viewModel.discardWorkout(context)
            },
            onDismiss = { showDiscardDialog = false }
        )
    }
}

@Composable
private fun PersonaStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                color = palette.textSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.6.sp,
                maxLines = 1
            )
            Text(
                text = value,
                color = valueColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EmptyWorkoutState(
    routines: List<com.personal.fuerzalog.data.local.entity.RoutineWithExercises>,
    onStartEmpty: () -> Unit,
    onStartRoutine: (com.personal.fuerzalog.data.local.entity.RoutineWithExercises) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPersonaPalette.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "hero") {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .hardShadow(palette.primary, 4.dp, 4.dp, 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(palette.primary.copy(alpha = 0.16f))
                            .border(1.dp, palette.primary, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "LISTO PARA ENTRENAR",
                        color = palette.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = "Inicia un entreno vacío o elige una de tus rutinas guardadas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    PersonaCtaButton(
                        text = "INICIAR ENTRENO VACÍO",
                        onClick = onStartEmpty,
                        icon = Icons.Rounded.Bolt,
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary,
                        shadowColor = palette.secondaryGold,
                        skewDegrees = -1.5f,
                        height = 50.dp
                    )
                }
            }
        }

        if (routines.isNotEmpty()) {
            item(key = "pick_header") {
                Text(
                    text = "O ELIGE UNA RUTINA",
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(
                items = routines,
                key = { it.routine.id }
            ) { routine ->
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = palette.card,
                    border = BorderStroke(1.dp, palette.border),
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
                                text = routine.routine.name.uppercase(),
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "${routine.routine.folder} · ${routine.exercises.size} ejercicios",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(palette.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Iniciar",
                                tint = palette.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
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
    val palette = LocalPersonaPalette.current
    Surface(
        color = palette.card,
        border = BorderStroke(1.5.dp, palette.primary),
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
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
                        tint = palette.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        // Tiempo grande 100% horizontal para lectura inmediata en el gym
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DimmedLeadingZeroText(
                                numberText = formatDuration(remainingSeconds),
                                color = palette.textPrimary,
                                fontSize = 26.sp
                            )
                            Text(
                                text = "DESCANSO",
                                color = palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        if (exerciseName.isNotBlank()) {
                            Text(
                                text = exerciseName,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.clickable(onClick = onMinus15)
                    ) {
                        Text(
                            text = "-15s",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier.clickable(onClick = onPlus30)
                    ) {
                        Text(
                            text = "+30s",
                            color = palette.primary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .size(30.dp)
                            .clickable(onClick = onCancel)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Cancelar descanso",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
            // Barra de progreso angular 100% GPU (scaleX sin relayout cada 250ms)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(palette.elevated)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            scaleX = progress.coerceIn(0f, 1f)
                        }
                        .background(palette.primary)
                )
            }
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
    val palette = LocalPersonaPalette.current
    val ssColor = supersetColor(item.supersetGroup).takeIf { it != Color.Transparent }
    var noteText by remember(item.id) { mutableStateOf(item.pinnedNote) }

    SectionCard(
        borderColor = ssColor?.copy(alpha = 0.85f) ?: palette.border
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
                        .clip(RoundedCornerShape(2.dp))
                        .background(ssColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (ssColor != null && item.supersetGroup != null) {
                        Box(
                            modifier = Modifier
                                .background(ssColor, RoundedCornerShape(2.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "SUPERSERIE S${item.supersetGroup}",
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                    Text(
                        text = item.exercise.name.uppercase(),
                        color = palette.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Rango: ${item.targetRepsMin}–${item.targetRepsMax} reps · Descanso: ${item.restSeconds}s",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
            IconButton(onClick = onRemoveExercise, modifier = Modifier.size(32.dp)) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Quitar ejercicio",
                    tint = palette.textSecondary.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Nota fijada editable (ej. "asiento en 4")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(palette.elevated)
                .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(14.dp)
            )
            BasicTextField(
                value = noteText,
                onValueChange = {
                    noteText = it
                    onPinnedNoteChange(it)
                },
                singleLine = true,
                textStyle = TextStyle(color = palette.textPrimary, fontSize = 12.sp),
                cursorBrush = SolidColor(palette.primary),
                decorationBox = { inner ->
                    if (noteText.isEmpty()) {
                        Text(
                            text = "Nota fija (ej. asiento en 4, agarre cerrado)...",
                            color = palette.textSecondary.copy(alpha = 0.65f),
                            fontSize = 12.sp
                        )
                    }
                    inner()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Chip de sugerencia de sobrecarga progresiva en secondaryGold con texto negro en negrita
        val suggestion = item.overloadSuggestion
        if (suggestion != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.secondaryGold)
                    .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.TrendingUp,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "SUBIR A ${formatWeight(suggestion.suggestedWeightKg, unit).uppercase()} × ${suggestion.suggestedReps}",
                    color = Color.Black,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.4.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Encabezados de tabla 100% rectos/horizontales
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SERIE",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary,
                modifier = Modifier.width(38.dp),
                textAlign = TextAlign.Center
            )
            Text(
                text = "PREV",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary,
                modifier = Modifier.weight(1.1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = unit.displayName.uppercase(),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "REPS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textSecondary,
                modifier = Modifier.weight(0.85f),
                textAlign = TextAlign.Center
            )
            if (showRpe) {
                Text(
                    text = "RPE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary,
                    modifier = Modifier.weight(0.7f),
                    textAlign = TextAlign.Center
                )
            }
            Text(
                text = "✓",
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = palette.textSecondary,
                modifier = Modifier.width(42.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        item.sets.forEachIndexed { setIndex, setUi ->
            key(setUi.id) {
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
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = palette.border)
        Spacer(modifier = Modifier.height(8.dp))

        // Botones rápidos: Discos, Calentar, + Serie
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = palette.elevated,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenPlates)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.FitnessCenter,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "DISCOS",
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = palette.elevated,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenWarmup)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = palette.warning,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "CALENTAR",
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = palette.primary,
                border = BorderStroke(1.dp, Color.Black),
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onAddSet)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        tint = palette.onPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "SERIE",
                        color = palette.onPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1
                    )
                }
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
    val palette = LocalPersonaPalette.current
    val haptics = LocalHapticFeedback.current
    var impactCount by remember(set.id) { mutableStateOf(0) }
    var lastCompleted by remember(set.id) { mutableStateOf(set.isCompleted) }

    LaunchedEffect(set.isCompleted, set.isPr) {
        if (set.isCompleted && !lastCompleted) {
            impactCount++
            haptics.performHapticFeedback(
                if (set.isPr) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
        lastCompleted = set.isCompleted
    }

    val rowBg = when {
        set.isCompleted && set.isPr -> palette.secondaryGold.copy(alpha = 0.14f)
        set.isCompleted -> palette.success.copy(alpha = 0.12f)
        else -> Color.Transparent
    }
    val rowBorderColor = when {
        set.isCompleted && set.isPr -> palette.secondaryGold.copy(alpha = 0.8f)
        set.isCompleted -> palette.success.copy(alpha = 0.7f)
        else -> palette.border.copy(alpha = 0.6f)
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

    // Fila 100% recta/horizontal para lectura inmediata en el gym
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .atlusImpactShake(triggerCount = impactCount)
            .atlusFlashFrame(
                triggerCount = impactCount,
                flashColor = if (set.isPr) palette.secondaryGold else palette.success,
                peakAlpha = if (set.isPr) 0.55f else 0.35f
            )
            .clip(RoundedCornerShape(4.dp))
            .background(rowBg)
            .border(1.dp, rowBorderColor, RoundedCornerShape(4.dp))
            .padding(vertical = 4.dp, horizontal = 4.dp),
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
            color = palette.textSecondary.copy(alpha = 0.75f),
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
                .clip(RoundedCornerShape(4.dp))
                .background(
                    when {
                        set.isCompleted && set.isPr -> palette.secondaryGold
                        set.isCompleted -> palette.success
                        else -> palette.elevated
                    }
                )
                .border(
                    width = 1.dp,
                    color = when {
                        set.isCompleted && set.isPr -> Color.Black
                        set.isCompleted -> Color.Black
                        else -> palette.border
                    },
                    shape = RoundedCornerShape(4.dp)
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
                tint = when {
                    set.isCompleted && set.isPr -> Color.Black
                    set.isCompleted -> Color(0xFF052210)
                    else -> palette.textSecondary
                },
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
    val palette = LocalPersonaPalette.current
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(palette.elevated)
            .border(1.dp, palette.border, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                color = palette.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            ),
            cursorBrush = SolidColor(palette.primary),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.Center) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = palette.textSecondary.copy(alpha = 0.55f),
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
