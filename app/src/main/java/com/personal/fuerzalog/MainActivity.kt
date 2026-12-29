package com.personal.fuerzalog

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.recommendation.ExerciseRecommender
import com.personal.fuerzalog.platform.AppUpdater
import com.personal.fuerzalog.platform.UpdateInfo
import com.personal.fuerzalog.ui.components.PersonaHeaderBadge
import com.personal.fuerzalog.ui.components.PersonaUpdateDialog
import com.personal.fuerzalog.ui.components.subtleHalftoneHeader
import com.personal.fuerzalog.ui.screens.calculators.CalculatorsScreen
import com.personal.fuerzalog.ui.screens.exercises.ExercisesScreen
import com.personal.fuerzalog.ui.screens.exercises.ExercisesViewModel
import com.personal.fuerzalog.ui.screens.history.HistoryScreen
import com.personal.fuerzalog.ui.screens.history.HistoryViewModel
import com.personal.fuerzalog.ui.screens.intro.IntroAction
import com.personal.fuerzalog.ui.screens.intro.PersonaIntroScreen
import com.personal.fuerzalog.ui.screens.onboarding.OnboardingScreen
import com.personal.fuerzalog.ui.screens.routines.RoutinesScreen
import com.personal.fuerzalog.ui.screens.routines.RoutinesViewModel
import com.personal.fuerzalog.ui.screens.settings.SettingsScreen
import com.personal.fuerzalog.ui.screens.settings.SettingsViewModel
import com.personal.fuerzalog.ui.screens.workout.WorkoutScreen
import com.personal.fuerzalog.ui.screens.workout.WorkoutViewModel
import com.personal.fuerzalog.ui.theme.AccentGreen
import com.personal.fuerzalog.ui.theme.AtlusDiagonalWipeOverlay
import com.personal.fuerzalog.ui.theme.FuerzaLogTheme
import com.personal.fuerzalog.ui.theme.LocalFuerzaMotion
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette
import com.personal.fuerzalog.ui.theme.atlusPress
import com.personal.fuerzalog.ui.theme.rememberAtlusWipeController
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.File

private enum class AppDestination(
    val label: String,
    val title: String,
    val icon: ImageVector
) {
    ROUTINES("Rutinas", "Rutinas", Icons.AutoMirrored.Filled.List),
    WORKOUT("Entreno", "Entreno", Icons.Default.PlayArrow),
    EXERCISES("Ejercicios", "Ejercicios", Icons.Default.FitnessCenter),
    HISTORY("Historial", "Historial", Icons.Default.BarChart),
    SETTINGS("Ajustes", "Ajustes", Icons.Default.Settings),
    CALCULATORS("Calculadoras", "Calculadoras", Icons.Default.Calculate)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = (application as FuerzaLogApp).container.repository

        setContent {
            val settings by repo.settingsFlow.collectAsStateWithLifecycle(
                initialValue = UserSettingsData()
            )
            FuerzaLogTheme(themeMode = settings.themeMode) {
                FuerzaLogRoot(
                    repository = repo,
                    settings = settings
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FuerzaLogRoot(
    repository: com.personal.fuerzalog.data.repository.GymRepository,
    settings: UserSettingsData
) {
    val palette = LocalPersonaPalette.current
    val tokens = LocalFuerzaMotion.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val wipeController = rememberAtlusWipeController()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

    // Estado del auto-actualizador (GitHub Releases)
    var availableUpdate by remember { mutableStateOf<UpdateInfo?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0f) }
    var updateError by remember { mutableStateOf<String?>(null) }
    var pendingApkFile by remember { mutableStateOf<File?>(null) }

    val installPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val file = pendingApkFile
        if (file != null && AppUpdater.canInstallPackages(context)) {
            pendingApkFile = null
            AppUpdater.launchInstaller(context, file)
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        // Revisión silenciosa de actualización al abrir la app
        AppUpdater.checkForUpdate(context).onSuccess { info ->
            if (info != null) {
                availableUpdate = info
            }
        }
    }

    val routinesVm: RoutinesViewModel = viewModel(factory = RoutinesViewModel.factory(repository))
    val workoutVm: WorkoutViewModel = viewModel(factory = WorkoutViewModel.factory(repository))
    val exercisesVm: ExercisesViewModel = viewModel(factory = ExercisesViewModel.factory(repository))
    val historyVm: HistoryViewModel = viewModel(factory = HistoryViewModel.factory(repository))
    val settingsVm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(repository))

    // Evita recomponer la raíz completa en cada edición de peso/reps/timer
    val hasActiveWorkoutFlow = remember(workoutVm) {
        workoutVm.uiState.map { it.isActive }.distinctUntilChanged()
    }
    val hasActiveWorkout by hasActiveWorkoutFlow.collectAsStateWithLifecycle(initialValue = false)

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.ROUTINES) }
    var showIntroMenu by rememberSaveable { mutableStateOf(true) }

    fun navigateWithWipe(target: AppDestination) {
        if (target == currentDestination) return
        if (wipeController.isRunning) {
            currentDestination = target
            return
        }
        scope.launch {
            wipeController.trigger(
                tokens = tokens,
                onMidpoint = { currentDestination = target }
            )
        }
    }

    val bottomTabs = listOf(
        AppDestination.ROUTINES,
        AppDestination.WORKOUT,
        AppDestination.EXERCISES,
        AppDestination.HISTORY,
        AppDestination.SETTINGS
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background),
            containerColor = palette.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.background)
                        .subtleHalftoneHeader(dotColor = Color.White, alpha = 0.045f)
                ) {
                    TopAppBar(
                        title = {
                            PersonaHeaderBadge(
                                text = currentDestination.title,
                                showDot = currentDestination == AppDestination.WORKOUT && hasActiveWorkout,
                                dotColor = palette.secondaryGold
                            )
                        },
                        actions = {
                            val calcSelected = currentDestination == AppDestination.CALCULATORS
                            Box(
                                modifier = Modifier
                                    .padding(end = 10.dp)
                                    .size(40.dp)
                                    .atlusPress(
                                        haptic = true,
                                        onClick = {
                                            navigateWithWipe(
                                                if (calcSelected) AppDestination.ROUTINES else AppDestination.CALCULATORS
                                            )
                                        }
                                    )
                                    .background(
                                        color = if (calcSelected) palette.primary else palette.elevated,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (calcSelected) palette.primary else palette.border,
                                        shape = RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Calculate,
                                    contentDescription = "Calculadoras",
                                    tint = if (calcSelected) palette.onPrimary else palette.textPrimary
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = palette.textPrimary
                        )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.border)
                    )
                }
            },
            bottomBar = {
                PersonaBottomBar(
                    tabs = bottomTabs,
                    selectedTab = currentDestination,
                    hasActiveWorkout = hasActiveWorkout,
                    onSelect = { navigateWithWipe(it) }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentDestination) {
                    AppDestination.ROUTINES -> RoutinesScreen(
                        viewModel = routinesVm,
                        onStartEmptyWorkout = {
                            workoutVm.startEmptyWorkout()
                            navigateWithWipe(AppDestination.WORKOUT)
                        },
                        onStartRoutine = { routine ->
                            workoutVm.startFromRoutine(routine)
                            navigateWithWipe(AppDestination.WORKOUT)
                        }
                    )

                    AppDestination.WORKOUT -> WorkoutScreen(
                        viewModel = workoutVm,
                        onWorkoutFinished = {
                            navigateWithWipe(AppDestination.HISTORY)
                        }
                    )

                    AppDestination.EXERCISES -> ExercisesScreen(
                        viewModel = exercisesVm
                    )

                    AppDestination.HISTORY -> HistoryScreen(
                        viewModel = historyVm
                    )

                    AppDestination.SETTINGS -> SettingsScreen(
                        viewModel = settingsVm
                    )

                    AppDestination.CALCULATORS -> CalculatorsScreen(
                        settings = settings
                    )
                }
            }
        }

        // Intro animada estilo menú principal de Persona al abrir la app
        if (settings.onboardingCompleted && showIntroMenu) {
            val routinesState by routinesVm.uiState.collectAsStateWithLifecycle()
            PersonaIntroScreen(
                streakDays = routinesState.streakDays,
                onSelectAction = { action ->
                    val target = when (action) {
                        IntroAction.ROUTINES -> AppDestination.ROUTINES
                        IntroAction.QUICK_WORKOUT -> {
                            workoutVm.startEmptyWorkout()
                            AppDestination.WORKOUT
                        }
                        IntroAction.EXERCISES -> AppDestination.EXERCISES
                        IntroAction.HISTORY -> AppDestination.HISTORY
                    }
                    scope.launch {
                        wipeController.trigger(
                            tokens = tokens,
                            onMidpoint = {
                                showIntroMenu = false
                                currentDestination = target
                            }
                        )
                    }
                }
            )
        }

        // Barrido diagonal de 3 cuchillas estilo Atlus (siempre encima de la intro y pantallas)
        AtlusDiagonalWipeOverlay(controller = wipeController)

        // Onboarding rápido al abrir por primera vez (o al reabrir desde Ajustes)
        if (!settings.onboardingCompleted) {
            OnboardingScreen(
                initialSettings = settings,
                onSkip = {
                    scope.launch {
                        repository.setOnboardingCompleted(true)
                    }
                },
                onFinish = { difficulty, goal, equipment, days, generateRoutines ->
                    scope.launch {
                        repository.updateTrainingProfile(
                            difficulty = difficulty,
                            goal = goal,
                            equipmentAccess = equipment,
                            daysPerWeek = days,
                            markOnboardingDone = true
                        )
                        if (generateRoutines) {
                            val exercises = repository.getExercises()
                            val updatedSettings = settings.copy(
                                difficultyLevel = difficulty,
                                trainingGoal = goal,
                                equipmentAccess = equipment,
                                trainingDaysPerWeek = days,
                                onboardingCompleted = true
                            )
                            val plans = ExerciseRecommender.generateSuggestedRoutines(
                                exercises = exercises,
                                settings = updatedSettings
                            )
                            plans.forEach { plan ->
                                repository.saveRoutine(plan.routine, plan.items)
                            }
                        }
                    }
                }
            )
        }

        // Modal de actualización disponible (GitHub Releases)
        val update = availableUpdate
        if (update != null) {
            PersonaUpdateDialog(
                updateInfo = update,
                currentVersion = AppUpdater.getCurrentVersionName(context),
                isDownloading = isDownloadingUpdate,
                downloadProgress = downloadProgress,
                errorMessage = updateError,
                onDismiss = {
                    availableUpdate = null
                    updateError = null
                },
                onUpdateClick = {
                    isDownloadingUpdate = true
                    updateError = null
                    downloadProgress = 0f
                    scope.launch {
                        AppUpdater.downloadApk(
                            context = context,
                            updateInfo = update,
                            onProgress = { p -> downloadProgress = p }
                        ).onSuccess { file ->
                            isDownloadingUpdate = false
                            if (AppUpdater.canInstallPackages(context)) {
                                availableUpdate = null
                                AppUpdater.launchInstaller(context, file)
                            } else {
                                pendingApkFile = file
                                installPermissionLauncher.launch(
                                    AppUpdater.createInstallPermissionIntent(context)
                                )
                            }
                        }.onFailure { err ->
                            isDownloadingUpdate = false
                            updateError = err.message ?: "No se pudo descargar la actualización."
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun PersonaBottomBar(
    tabs: List<AppDestination>,
    selectedTab: AppDestination,
    hasActiveWorkout: Boolean,
    onSelect: (AppDestination) -> Unit
) {
    val palette = LocalPersonaPalette.current
    val tokens = LocalFuerzaMotion.current
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.elevated)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(palette.primary)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { destination ->
                val selected = selectedTab == destination

                val tilt by animateFloatAsState(
                    targetValue = if (selected && !tokens.reduceMotion) tokens.tiltRestDeg else 0f,
                    animationSpec = if (tokens.reduceMotion) tween(0) else tokens.floatSpring,
                    label = "tab_tilt"
                )
                val popScale by animateFloatAsState(
                    targetValue = if (selected && !tokens.reduceMotion) 1.06f else 1f,
                    animationSpec = if (tokens.reduceMotion) tween(0) else tokens.pressSpring,
                    label = "tab_scale"
                )
                val bgColor by animateColorAsState(
                    targetValue = if (selected) palette.primary else Color.Transparent,
                    animationSpec = if (tokens.reduceMotion) tween(0) else tween(70),
                    label = "tab_bg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (selected) palette.onPrimary else palette.textSecondary,
                    animationSpec = if (tokens.reduceMotion) tween(0) else tween(70),
                    label = "tab_fg"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                        .graphicsLayer {
                            rotationZ = tilt
                            scaleX = popScale
                            scaleY = popScale
                        }
                        .background(color = bgColor, shape = RoundedCornerShape(3.dp))
                        .clickable {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelect(destination)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label,
                                tint = fgColor,
                                modifier = Modifier.size(21.dp)
                            )
                            if (destination == AppDestination.WORKOUT && hasActiveWorkout) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .align(Alignment.TopEnd)
                                        .clip(CircleShape)
                                        .background(AccentGreen)
                                )
                            }
                        }
                        Text(
                            text = destination.label.uppercase(),
                            color = fgColor,
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Black else FontWeight.Bold,
                            letterSpacing = 0.4.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
