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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.personal.fuerzalog.domain.model.UserSettingsData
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
import com.personal.fuerzalog.ui.theme.AccentCyan
import com.personal.fuerzalog.ui.theme.AccentGreen
import com.personal.fuerzalog.ui.theme.BgDeep
import com.personal.fuerzalog.ui.theme.FuerzaLogTheme
import com.personal.fuerzalog.ui.theme.SurfaceCard

private enum class AppDestination(
    val label: String,
    val title: String,
    val icon: ImageVector
) {
    ROUTINES("Rutinas", "FuerzaLog", Icons.AutoMirrored.Filled.List),
    WORKOUT("Entreno", "Entreno en vivo", Icons.Default.PlayArrow),
    EXERCISES("Ejercicios", "Biblioteca", Icons.Default.FitnessCenter),
    HISTORY("Historial", "Progreso", Icons.Default.BarChart),
    SETTINGS("Ajustes", "Ajustes y respaldo", Icons.Default.Settings),
    CALCULATORS("Calculadoras", "Calculadoras", Icons.Default.Calculate)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = (application as FuerzaLogApp).container.repository

        setContent {
            FuerzaLogTheme {
                FuerzaLogRoot(repository = repo)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FuerzaLogRoot(
    repository: com.personal.fuerzalog.data.repository.GymRepository
) {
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

    val settings by repository.settingsFlow.collectAsStateWithLifecycle(
        initialValue = UserSettingsData()
    )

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
            .background(BgDeep),
        containerColor = BgDeep,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = currentDestination.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (currentDestination == AppDestination.ROUTINES) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(AccentGreen)
                            )
                        }
                    }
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
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "Calculadoras",
                            tint = if (calcSelected) AccentCyan else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BgDeep,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceCard,
                tonalElevation = 0.dp
            ) {
                bottomTabs.forEach { destination ->
                    val selected = currentDestination == destination
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentDestination = destination },
                        icon = {
                            if (destination == AppDestination.WORKOUT && hasActiveWorkout) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = AccentGreen)
                                    }
                                ) {
                                    Icon(destination.icon, contentDescription = destination.label)
                                }
                            } else {
                                Icon(destination.icon, contentDescription = destination.label)
                            }
                        },
                        label = {
                            Text(
                                text = destination.label,
                                maxLines = 1,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentCyan,
                            selectedTextColor = AccentCyan,
                            indicatorColor = AccentCyan.copy(alpha = 0.14f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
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
