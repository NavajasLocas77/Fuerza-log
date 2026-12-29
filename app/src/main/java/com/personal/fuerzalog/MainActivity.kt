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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.ui.components.PersonaExpoIn
import com.personal.fuerzalog.ui.components.PersonaExpoOut
import com.personal.fuerzalog.ui.components.PersonaHeaderBadge
import com.personal.fuerzalog.ui.components.subtleHalftoneHeader
import com.personal.fuerzalog.ui.screens.calculators.CalculatorsScreen
import com.personal.fuerzalog.ui.screens.exercises.ExercisesScreen
import com.personal.fuerzalog.ui.screens.exercises.ExercisesViewModel
import com.personal.fuerzalog.ui.screens.history.HistoryScreen
import com.personal.fuerzalog.ui.screens.history.HistoryViewModel
import com.personal.fuerzalog.ui.screens.routines.RoutinesScreen
import com.personal.fuerzalog.ui.screens.routines.RoutinesViewModel
import com.personal.fuerzalog.ui.screens.settings.SettingsScreen
import com.personal.fuerzalog.ui.screens.settings.SettingsViewModel
import com.personal.fuerzalog.ui.screens.workout.WorkoutScreen
import com.personal.fuerzalog.ui.screens.workout.WorkoutViewModel
import com.personal.fuerzalog.ui.theme.AccentGreen
import com.personal.fuerzalog.ui.theme.FuerzaLogTheme
import com.personal.fuerzalog.ui.theme.LocalPersonaPalette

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
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {}
    )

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
    }

    val routinesVm: RoutinesViewModel = viewModel(factory = RoutinesViewModel.factory(repository))
    val workoutVm: WorkoutViewModel = viewModel(factory = WorkoutViewModel.factory(repository))
    val exercisesVm: ExercisesViewModel = viewModel(factory = ExercisesViewModel.factory(repository))
    val historyVm: HistoryViewModel = viewModel(factory = HistoryViewModel.factory(repository))
    val settingsVm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(repository))

    val workoutState by workoutVm.uiState.collectAsStateWithLifecycle()
    val hasActiveWorkout = workoutState.isActive

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.ROUTINES) }

    val bottomTabs = listOf(
        AppDestination.ROUTINES,
        AppDestination.WORKOUT,
        AppDestination.EXERCISES,
        AppDestination.HISTORY,
        AppDestination.SETTINGS
    )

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
                        IconButton(
                            onClick = {
                                currentDestination = if (calcSelected) {
                                    AppDestination.ROUTINES
                                } else {
                                    AppDestination.CALCULATORS
                                }
                            },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(40.dp)
                                .background(
                                    color = if (calcSelected) palette.primary else palette.elevated,
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (calcSelected) palette.primary else palette.border,
                                    shape = RoundedCornerShape(4.dp)
                                )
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
                // Línea de acento nítida estilo Persona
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
                onSelect = { currentDestination = it }
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentDestination,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                (slideInHorizontally(
                    animationSpec = tween(180, easing = PersonaExpoOut),
                    initialOffsetX = { width -> if (forward) width / 12 else -width / 12 }
                ) + fadeIn(tween(120))) togetherWith (slideOutHorizontally(
                    animationSpec = tween(120, easing = PersonaExpoIn),
                    targetOffsetX = { width -> if (forward) -width / 16 else width / 16 }
                ) + fadeOut(tween(90)))
            },
            label = "nav_transition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { destination ->
            when (destination) {
                AppDestination.ROUTINES -> RoutinesScreen(
                    viewModel = routinesVm,
                    onStartEmptyWorkout = {
                        workoutVm.startEmptyWorkout()
                        currentDestination = AppDestination.WORKOUT
                    },
                    onStartRoutine = { routine ->
                        workoutVm.startFromRoutine(routine)
                        currentDestination = AppDestination.WORKOUT
                    }
                )

                AppDestination.WORKOUT -> WorkoutScreen(
                    viewModel = workoutVm,
                    onWorkoutFinished = {
                        currentDestination = AppDestination.HISTORY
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
}

@Composable
private fun PersonaBottomBar(
    tabs: List<AppDestination>,
    selectedTab: AppDestination,
    hasActiveWorkout: Boolean,
    onSelect: (AppDestination) -> Unit
) {
    val palette = LocalPersonaPalette.current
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
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp, vertical = 4.dp)
                        .graphicsLayer {
                            rotationZ = if (selected) -3f else 0f
                        }
                        .background(
                            color = if (selected) palette.primary else Color.Transparent,
                            shape = RoundedCornerShape(3.dp)
                        )
                        .clickable { onSelect(destination) },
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
                                tint = if (selected) palette.onPrimary else palette.textSecondary,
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
                            color = if (selected) palette.onPrimary else palette.textSecondary,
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
