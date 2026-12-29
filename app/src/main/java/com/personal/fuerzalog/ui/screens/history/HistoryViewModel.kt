package com.personal.fuerzalog.ui.screens.history

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personal.fuerzalog.data.local.entity.BodyMeasurementEntity
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.WorkoutWithSets
import com.personal.fuerzalog.data.repository.GymRepository
import com.personal.fuerzalog.domain.model.MuscleGroup
import com.personal.fuerzalog.domain.model.SetType
import com.personal.fuerzalog.domain.model.StrengthRank
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.progression.StrengthCalculations
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ProgressMetric(val label: String) {
    EST_1RM("1RM est."),
    MAX_WEIGHT("Peso máx.")
}

@Immutable
data class SessionSummaryUi(
    val workout: WorkoutWithSets,
    val totalSets: Int,
    val effectiveSets: Int,
    val prCount: Int,
    val computedVolumeKg: Double
) {
    val id: Long get() = workout.session.id
}

@Immutable
data class ProgressPointUi(
    val timestamp: Long,
    val valueKg: Double
)

@Immutable
data class WeeklyMuscleVolumeUi(
    val muscle: MuscleGroup,
    val setsThisWeek: Int,
    val targetMaxSets: Int = 20
) {
    val id: String get() = muscle.name
}

@Immutable
data class ExerciseRankUi(
    val exercise: ExerciseEntity,
    val best1RmKg: Double,
    val rank: StrengthRank
) {
    val id: Long get() = exercise.id
}

@Immutable
data class HistoryUiState(
    val sessions: List<SessionSummaryUi> = emptyList(),
    val exercisesWithHistory: List<ExerciseEntity> = emptyList(),
    val selectedExerciseId: Long? = null,
    val selectedMetric: ProgressMetric = ProgressMetric.EST_1RM,
    val progressPoints: List<ProgressPointUi> = emptyList(),
    val best1RmForSelectedKg: Double = 0.0,
    val maxWeightForSelectedKg: Double = 0.0,
    val weeklyMuscleVolume: List<WeeklyMuscleVolumeUi> = emptyList(),
    val exerciseRanks: List<ExerciseRankUi> = emptyList(),
    val measurements: List<BodyMeasurementEntity> = emptyList(),
    val settings: UserSettingsData = UserSettingsData(),
    val isLoading: Boolean = true
)

class HistoryViewModel(
    private val repo: GymRepository
) : ViewModel() {

    private val selectedExerciseId = MutableStateFlow<Long?>(null)
    private val selectedMetric = MutableStateFlow(ProgressMetric.EST_1RM)

    val uiState: StateFlow<HistoryUiState> = combine(
        repo.observeWorkoutsWithSets(),
        repo.observeExercises(),
        repo.observeMeasurements(),
        repo.settingsFlow,
        combine(selectedExerciseId, selectedMetric) { exId, metric -> exId to metric }
    ) { workouts, exercises, measurements, settings, (chosenExId, metric) ->
        val exercisesById = exercises.associateBy { it.id }

        // 1. Sesiones (sin límite de tiempo)
        val sessionSummaries = workouts.map { w ->
            val completedSets = w.sets.filter { it.isCompleted }
            val effective = completedSets.filter { set ->
                runCatching { SetType.valueOf(set.setType) }.getOrDefault(SetType.NORMAL) != SetType.WARMUP
            }
            val volume = if (w.session.totalVolumeKg > 0.0) {
                w.session.totalVolumeKg
            } else {
                effective.sumOf { set ->
                    val type = runCatching { SetType.valueOf(set.setType) }.getOrDefault(SetType.NORMAL)
                    StrengthCalculations.calculateSetVolume(set.weightKg, set.reps, type, excludeWarmup = true)
                }
            }
            SessionSummaryUi(
                workout = w,
                totalSets = completedSets.size,
                effectiveSets = effective.size,
                prCount = completedSets.count { it.isPr },
                computedVolumeKg = volume
            )
        }.sortedByDescending { it.workout.session.startedAt }

        // 2. Ejercicios con historial completo
        val allEffectiveSets = workouts
            .flatMap { w ->
                w.sets.map { set -> w.session.startedAt to set }
            }
            .filter { (_, set) ->
                set.isCompleted &&
                    set.weightKg > 0.0 &&
                    set.reps > 0 &&
                    runCatching { SetType.valueOf(set.setType) }.getOrDefault(SetType.NORMAL) != SetType.WARMUP
            }

        val setsByExercise = allEffectiveSets.groupBy { (_, set) -> set.exerciseId }
        val exercisesWithHistory = setsByExercise.keys
            .mapNotNull { id -> exercisesById[id] }
            .sortedBy { it.name.lowercase() }

        val activeExId = when {
            chosenExId != null && setsByExercise.containsKey(chosenExId) -> chosenExId
            else -> exercisesWithHistory.firstOrNull()?.id
        }

        val selectedSets = if (activeExId != null) setsByExercise[activeExId].orEmpty() else emptyList()

        // Agrupar por sesión/día (usando startedAt) en orden cronológico
        val points = selectedSets
            .groupBy { (sessionTs, _) -> sessionTs }
            .mapNotNull { (sessionTs, entries) ->
                val value = when (metric) {
                    ProgressMetric.EST_1RM -> entries.maxOfOrNull { (_, s) ->
                        StrengthCalculations.estimate1RmBrzycki(s.weightKg, s.reps)
                    } ?: 0.0
                    ProgressMetric.MAX_WEIGHT -> entries.maxOfOrNull { (_, s) -> s.weightKg } ?: 0.0
                }
                if (value > 0.0) ProgressPointUi(timestamp = sessionTs, valueKg = value) else null
            }
            .sortedBy { it.timestamp }

        val best1RmSelected = selectedSets.maxOfOrNull { (_, s) ->
            StrengthCalculations.estimate1RmBrzycki(s.weightKg, s.reps)
        } ?: 0.0
        val maxWeightSelected = selectedSets.maxOfOrNull { (_, s) -> s.weightKg } ?: 0.0

        // 3. Series semanales efectivas por grupo muscular (últimos 7 días)
        val weekAgoMs = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L
        val weeklySetsByMuscle = mutableMapOf<MuscleGroup, Int>()
        for ((sessionTs, set) in allEffectiveSets) {
            if (sessionTs < weekAgoMs) continue
            val ex = exercisesById[set.exerciseId] ?: continue
            val muscle = runCatching { MuscleGroup.valueOf(ex.muscleGroup.uppercase()) }.getOrNull() ?: continue
            weeklySetsByMuscle[muscle] = (weeklySetsByMuscle[muscle] ?: 0) + 1
        }
        val weeklyVolumeList = MuscleGroup.entries
            .map { muscle ->
                WeeklyMuscleVolumeUi(
                    muscle = muscle,
                    setsThisWeek = weeklySetsByMuscle[muscle] ?: 0
                )
            }
            .filter { it.setsThisWeek > 0 || it.muscle in setOf(MuscleGroup.CHEST, MuscleGroup.BACK, MuscleGroup.QUADS, MuscleGroup.SHOULDERS) }
            .sortedByDescending { it.setsThisWeek }

        // 4. Rango de fuerza por ejercicio con historial
        val ranks = exercisesWithHistory.mapNotNull { ex ->
            val best = setsByExercise[ex.id].orEmpty().maxOfOrNull { (_, s) ->
                StrengthCalculations.estimate1RmBrzycki(s.weightKg, s.reps)
            } ?: 0.0
            if (best <= 0.0 || settings.bodyWeightKg <= 0.0) return@mapNotNull null
            val rank = StrengthCalculations.calculateRank(
                estimated1RmKg = best,
                bodyWeightKg = settings.bodyWeightKg,
                sex = settings.userSex,
                exerciseRankCategory = ex.rankCategory
            )
            ExerciseRankUi(
                exercise = ex,
                best1RmKg = best,
                rank = rank
            )
        }.sortedByDescending { it.rank.tier.ordinal }

        HistoryUiState(
            sessions = sessionSummaries,
            exercisesWithHistory = exercisesWithHistory,
            selectedExerciseId = activeExId,
            selectedMetric = metric,
            progressPoints = points,
            best1RmForSelectedKg = best1RmSelected,
            maxWeightForSelectedKg = maxWeightSelected,
            weeklyMuscleVolume = weeklyVolumeList,
            exerciseRanks = ranks,
            measurements = measurements.sortedByDescending { it.recordedAt },
            settings = settings,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState()
    )

    fun selectExercise(exerciseId: Long) {
        selectedExerciseId.value = exerciseId
    }

    fun selectMetric(metric: ProgressMetric) {
        selectedMetric.value = metric
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            repo.deleteSession(sessionId)
        }
    }

    fun addMeasurement(
        bodyWeightDisplay: Double?,
        waistCm: Double?,
        chestCm: Double?,
        armCm: Double?,
        thighCm: Double?,
        bodyFatPct: Double?,
        notes: String
    ) {
        val unit = uiState.value.settings.unit
        val bodyWeightKg = bodyWeightDisplay?.let { unit.displayToKg(it) }
        if (bodyWeightKg == null && waistCm == null && chestCm == null && armCm == null && thighCm == null && bodyFatPct == null) {
            return
        }
        viewModelScope.launch {
            repo.saveMeasurement(
                BodyMeasurementEntity(
                    recordedAt = System.currentTimeMillis(),
                    bodyWeightKg = bodyWeightKg,
                    waistCm = waistCm,
                    chestCm = chestCm,
                    armCm = armCm,
                    thighCm = thighCm,
                    bodyFatPct = bodyFatPct,
                    notes = notes.trim()
                )
            )
            if (bodyWeightKg != null && bodyWeightKg > 0.0) {
                repo.updateBodyWeightKg(bodyWeightKg)
            }
        }
    }

    fun deleteMeasurement(id: Long) {
        viewModelScope.launch {
            repo.deleteMeasurement(id)
        }
    }

    companion object {
        fun factory(repo: GymRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HistoryViewModel(repo) as T
                }
            }
    }
}
