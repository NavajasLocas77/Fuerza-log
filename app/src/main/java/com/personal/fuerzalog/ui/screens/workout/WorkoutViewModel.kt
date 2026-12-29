package com.personal.fuerzalog.ui.screens.workout

import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineWithExercises
import com.personal.fuerzalog.data.local.entity.WorkoutSessionEntity
import com.personal.fuerzalog.data.local.entity.WorkoutSetEntity
import com.personal.fuerzalog.data.repository.GymRepository
import com.personal.fuerzalog.domain.model.OverloadSuggestion
import com.personal.fuerzalog.domain.model.SetType
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.progression.StrengthCalculations
import com.personal.fuerzalog.domain.timer.RestTimerState
import com.personal.fuerzalog.domain.warmup.WarmupCalculator
import com.personal.fuerzalog.platform.RestTimerScheduler
import com.personal.fuerzalog.ui.components.next
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class LiveSetUi(
    val id: Long,
    val weightKg: Double = 0.0,
    val reps: Int = 0,
    val rpe: Double? = null,
    val setType: SetType = SetType.NORMAL,
    val isCompleted: Boolean = false,
    val isPr: Boolean = false,
    val previousWeightKg: Double? = null,
    val previousReps: Int? = null
)

@Immutable
data class LiveExerciseUi(
    val id: Long,
    val exercise: ExerciseEntity,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val restSeconds: Int = 90,
    val supersetGroup: Int? = null,
    val pinnedNote: String = "",
    val previousBest1RmKg: Double = 0.0,
    val overloadSuggestion: OverloadSuggestion? = null,
    val sets: List<LiveSetUi> = emptyList()
)

@Immutable
data class WorkoutUiState(
    val isActive: Boolean = false,
    val routineId: Long? = null,
    val routineName: String = "Entreno libre",
    val startedAtMs: Long = 0L,
    val notes: String = "",
    val exercises: List<LiveExerciseUi> = emptyList(),
    val settings: UserSettingsData = UserSettingsData(),
    val restTimer: RestTimerState = RestTimerState(),
    val availableRoutines: List<RoutineWithExercises> = emptyList(),
    val availableExercises: List<ExerciseEntity> = emptyList(),
    val totalVolumeKg: Double = 0.0,
    val completedSetsCount: Int = 0,
    val prCount: Int = 0
)

private data class ActiveWorkoutDraft(
    val isActive: Boolean = false,
    val routineId: Long? = null,
    val routineName: String = "Entreno libre",
    val startedAtMs: Long = 0L,
    val notes: String = "",
    val exercises: List<LiveExerciseUi> = emptyList()
)

class WorkoutViewModel(
    private val repository: GymRepository
) : ViewModel() {

    private var nextId = 1L
    private val draftFlow = MutableStateFlow(ActiveWorkoutDraft())

    val uiState: StateFlow<WorkoutUiState> = combine(
        draftFlow,
        repository.settingsFlow,
        repository.restTimerFlow,
        repository.observeRoutinesWithExercises(),
        repository.observeExercises()
    ) { draft, settings, restPref, routines, exercises ->
        val restState = RestTimerState(
            isRunning = restPref.isRunning && restPref.endElapsedRealtimeMs > SystemClock.elapsedRealtime(),
            endElapsedRealtimeMs = restPref.endElapsedRealtimeMs,
            totalDurationMs = restPref.totalDurationMs,
            exerciseName = restPref.exerciseName
        )

        var volume = 0.0
        var completed = 0
        var prs = 0
        draft.exercises.forEach { ex ->
            ex.sets.forEach { set ->
                if (set.isCompleted) {
                    completed++
                    volume += StrengthCalculations.calculateSetVolume(
                        weightKg = set.weightKg,
                        reps = set.reps,
                        setType = set.setType,
                        excludeWarmup = true
                    )
                    if (set.isPr) prs++
                }
            }
        }

        WorkoutUiState(
            isActive = draft.isActive,
            routineId = draft.routineId,
            routineName = draft.routineName,
            startedAtMs = draft.startedAtMs,
            notes = draft.notes,
            exercises = draft.exercises,
            settings = settings,
            restTimer = restState,
            availableRoutines = routines,
            availableExercises = exercises,
            totalVolumeKg = volume,
            completedSetsCount = completed,
            prCount = prs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkoutUiState()
    )

    fun startEmptyWorkout() {
        draftFlow.value = ActiveWorkoutDraft(
            isActive = true,
            routineId = null,
            routineName = "Entreno libre",
            startedAtMs = System.currentTimeMillis(),
            notes = "",
            exercises = emptyList()
        )
    }

    fun startFromRoutine(routine: RoutineWithExercises) {
        viewModelScope.launch {
            val settings = repository.settingsFlow.first()
            val liveExercises = routine.exercises.map { detail ->
                buildLiveExercise(
                    exercise = detail.exercise,
                    targetSets = detail.item.targetSets.coerceAtLeast(1),
                    targetRepsMin = detail.item.targetRepsMin,
                    targetRepsMax = detail.item.targetRepsMax,
                    restSeconds = detail.item.restSeconds.takeIf { it > 0 }
                        ?: detail.exercise.defaultRestSeconds.takeIf { it > 0 }
                        ?: settings.defaultRestSeconds,
                    supersetGroup = detail.item.supersetGroup
                )
            }
            draftFlow.value = ActiveWorkoutDraft(
                isActive = true,
                routineId = routine.routine.id,
                routineName = routine.routine.name,
                startedAtMs = System.currentTimeMillis(),
                notes = "",
                exercises = liveExercises
            )
        }
    }

    fun addExercise(exercise: ExerciseEntity) {
        viewModelScope.launch {
            val settings = repository.settingsFlow.first()
            val live = buildLiveExercise(
                exercise = exercise,
                targetSets = 3,
                targetRepsMin = 8,
                targetRepsMax = 12,
                restSeconds = exercise.defaultRestSeconds.takeIf { it > 0 }
                    ?: settings.defaultRestSeconds,
                supersetGroup = null
            )
            draftFlow.update { current ->
                current.copy(exercises = current.exercises + live)
            }
        }
    }

    fun removeExercise(index: Int) {
        draftFlow.update { current ->
            if (index !in current.exercises.indices) return@update current
            val mutable = current.exercises.toMutableList()
            mutable.removeAt(index)
            current.copy(exercises = mutable)
        }
    }

    fun addSet(exerciseIndex: Int) {
        draftFlow.update { current ->
            updateExerciseAt(current, exerciseIndex) { ex ->
                val last = ex.sets.lastOrNull()
                val newSet = LiveSetUi(
                    id = nextId++,
                    weightKg = last?.weightKg ?: 0.0,
                    reps = last?.reps ?: ex.targetRepsMin,
                    rpe = null,
                    setType = SetType.NORMAL,
                    isCompleted = false,
                    isPr = false
                )
                ex.copy(sets = ex.sets + newSet)
            }
        }
    }

    fun removeSet(exerciseIndex: Int, setIndex: Int) {
        draftFlow.update { current ->
            updateExerciseAt(current, exerciseIndex) { ex ->
                if (setIndex !in ex.sets.indices) return@updateExerciseAt ex
                val mutable = ex.sets.toMutableList()
                mutable.removeAt(setIndex)
                ex.copy(sets = mutable)
            }
        }
    }

    fun updateSetWeight(exerciseIndex: Int, setIndex: Int, weightKg: Double) {
        draftFlow.update { current ->
            updateSetAt(current, exerciseIndex, setIndex) { set ->
                set.copy(weightKg = weightKg.coerceAtLeast(0.0), isPr = false)
            }
        }
    }

    fun updateSetReps(exerciseIndex: Int, setIndex: Int, reps: Int) {
        draftFlow.update { current ->
            updateSetAt(current, exerciseIndex, setIndex) { set ->
                set.copy(reps = reps.coerceAtLeast(0), isPr = false)
            }
        }
    }

    fun updateSetRpe(exerciseIndex: Int, setIndex: Int, rpe: Double?) {
        val clamped = rpe?.coerceIn(5.0, 10.0)
        draftFlow.update { current ->
            updateSetAt(current, exerciseIndex, setIndex) { set ->
                set.copy(rpe = clamped)
            }
        }
    }

    fun cycleSetType(exerciseIndex: Int, setIndex: Int) {
        draftFlow.update { current ->
            updateSetAt(current, exerciseIndex, setIndex) { set ->
                set.copy(setType = set.setType.next())
            }
        }
    }

    fun toggleSetCompleted(context: Context, exerciseIndex: Int, setIndex: Int) {
        var timerToStart: Pair<Int, String>? = null

        draftFlow.update { current ->
            val ex = current.exercises.getOrNull(exerciseIndex) ?: return@update current
            val set = ex.sets.getOrNull(setIndex) ?: return@update current
            val nowCompleted = !set.isCompleted

            val isPr = if (nowCompleted && set.setType != SetType.WARMUP && set.weightKg > 0.0 && set.reps > 0) {
                val sessionBest = ex.sets
                    .filterIndexed { idx, s -> idx != setIndex && s.isCompleted && s.setType != SetType.WARMUP }
                    .maxOfOrNull { StrengthCalculations.estimate1RmBrzycki(it.weightKg, it.reps) }
                    ?: 0.0
                val baseline = maxOf(ex.previousBest1RmKg, sessionBest)
                StrengthCalculations.isNewPr(set.weightKg, set.reps, baseline)
            } else {
                false
            }

            if (nowCompleted && !set.setType.skipsRestTimer && ex.restSeconds > 0) {
                timerToStart = ex.restSeconds to ex.exercise.name
            }

            updateSetAt(current, exerciseIndex, setIndex) { s ->
                s.copy(isCompleted = nowCompleted, isPr = isPr)
            }
        }

        timerToStart?.let { (seconds, name) ->
            startManualRest(context, seconds, name)
        }
    }

    fun updatePinnedNote(exerciseIndex: Int, note: String) {
        val targetExerciseId = draftFlow.value.exercises.getOrNull(exerciseIndex)?.exercise?.id ?: return
        draftFlow.update { current ->
            updateExerciseAt(current, exerciseIndex) { ex ->
                ex.copy(pinnedNote = note)
            }
        }
        viewModelScope.launch {
            repository.updateExercisePinnedNote(targetExerciseId, note.trim())
        }
    }

    fun updateWorkoutNotes(notes: String) {
        draftFlow.update { it.copy(notes = notes) }
    }

    fun addWarmupSets(exerciseIndex: Int, workingWeightKg: Double, barWeightKg: Double) {
        val suggestions = WarmupCalculator.generate(
            workingWeightKg = workingWeightKg,
            barWeightKg = barWeightKg,
            roundToKg = 2.5
        )
        if (suggestions.isEmpty()) return

        draftFlow.update { current ->
            updateExerciseAt(current, exerciseIndex) { ex ->
                val warmupSets = suggestions.map { s ->
                    LiveSetUi(
                        id = nextId++,
                        weightKg = s.weightKg,
                        reps = s.reps,
                        rpe = null,
                        setType = SetType.WARMUP,
                        isCompleted = false,
                        isPr = false
                    )
                }
                ex.copy(sets = warmupSets + ex.sets)
            }
        }
    }

    fun startManualRest(context: Context, seconds: Int, exerciseName: String) {
        val safeSeconds = seconds.coerceAtLeast(1)
        val appContext = context.applicationContext
        val endElapsedMs = RestTimerScheduler.schedule(appContext, safeSeconds, exerciseName)
        val totalDurationMs = safeSeconds * 1000L
        viewModelScope.launch {
            repository.saveRestTimerState(
                isRunning = true,
                endElapsedRealtimeMs = endElapsedMs,
                totalDurationMs = totalDurationMs,
                exerciseName = exerciseName
            )
        }
    }

    fun adjustRestTimer(context: Context, deltaSeconds: Int) {
        val current = uiState.value.restTimer
        if (!current.isRunning) return
        val now = SystemClock.elapsedRealtime()
        val remaining = current.remainingSeconds(now)
        val newRemaining = remaining + deltaSeconds
        if (newRemaining <= 0) {
            stopRestTimer(context)
        } else {
            startManualRest(context, newRemaining, current.exerciseName)
        }
    }

    fun stopRestTimer(context: Context) {
        RestTimerScheduler.cancel(context.applicationContext)
        viewModelScope.launch {
            repository.saveRestTimerState(
                isRunning = false,
                endElapsedRealtimeMs = 0L,
                totalDurationMs = 0L,
                exerciseName = ""
            )
        }
    }

    fun finishWorkout(context: Context, onSaved: () -> Unit) {
        val draft = draftFlow.value
        if (!draft.isActive) return

        val finishedAt = System.currentTimeMillis()
        val durationSeconds = ((finishedAt - draft.startedAtMs) / 1000L).toInt().coerceAtLeast(1)

        val entities = mutableListOf<WorkoutSetEntity>()
        var order = 0
        var totalVolume = 0.0

        draft.exercises.forEach { ex ->
            ex.sets.forEach { s ->
                if (s.isCompleted && (s.weightKg > 0.0 || s.reps > 0)) {
                    totalVolume += StrengthCalculations.calculateSetVolume(
                        weightKg = s.weightKg,
                        reps = s.reps,
                        setType = s.setType,
                        excludeWarmup = true
                    )
                    entities.add(
                        WorkoutSetEntity(
                            sessionId = 0L,
                            exerciseId = ex.exercise.id,
                            exerciseName = ex.exercise.name,
                            setOrder = order++,
                            weightKg = s.weightKg,
                            reps = s.reps,
                            rpe = s.rpe,
                            setType = s.setType.name,
                            supersetGroup = ex.supersetGroup,
                            isCompleted = true,
                            isPr = s.isPr,
                            completedAt = finishedAt
                        )
                    )
                }
            }
        }

        val session = WorkoutSessionEntity(
            routineId = draft.routineId,
            routineName = draft.routineName,
            startedAt = draft.startedAtMs,
            finishedAt = finishedAt,
            durationSeconds = durationSeconds,
            notes = draft.notes.trim(),
            totalVolumeKg = totalVolume
        )

        stopRestTimer(context)

        viewModelScope.launch {
            repository.saveCompletedWorkout(session, entities)
            draftFlow.value = ActiveWorkoutDraft()
            onSaved()
        }
    }

    fun discardWorkout(context: Context) {
        stopRestTimer(context)
        draftFlow.value = ActiveWorkoutDraft()
    }

    private suspend fun buildLiveExercise(
        exercise: ExerciseEntity,
        targetSets: Int,
        targetRepsMin: Int,
        targetRepsMax: Int,
        restSeconds: Int,
        supersetGroup: Int?
    ): LiveExerciseUi {
        val prevSessionSets = repository.getPreviousSessionSetsForExercise(exercise.id)
        val historicalSets = repository.getLastSetsForExercise(exercise.id, limit = 50)

        val prevBest1Rm = historicalSets
            .filter { it.setType != SetType.WARMUP.name && it.weightKg > 0.0 && it.reps > 0 }
            .maxOfOrNull { StrengthCalculations.estimate1RmBrzycki(it.weightKg, it.reps) }
            ?: 0.0

        val prevWorkingSets = prevSessionSets.filter { it.setType != SetType.WARMUP.name }
        val avgRpe = prevWorkingSets.mapNotNull { it.rpe }.takeIf { it.isNotEmpty() }?.average()
        val suggestion = StrengthCalculations.suggestOverload(
            lastSets = prevWorkingSets.map { it.weightKg to it.reps },
            lastAvgRpe = avgRpe,
            targetRepMin = targetRepsMin,
            targetRepMax = targetRepsMax
        )

        val initialSets = List(targetSets) { idx ->
            val prev = prevSessionSets.getOrNull(idx)
            LiveSetUi(
                id = nextId++,
                weightKg = prev?.weightKg ?: 0.0,
                reps = prev?.reps ?: targetRepsMin,
                rpe = null,
                setType = SetType.NORMAL,
                isCompleted = false,
                isPr = false,
                previousWeightKg = prev?.weightKg,
                previousReps = prev?.reps
            )
        }

        return LiveExerciseUi(
            id = nextId++,
            exercise = exercise,
            targetRepsMin = targetRepsMin,
            targetRepsMax = targetRepsMax,
            restSeconds = restSeconds,
            supersetGroup = supersetGroup,
            pinnedNote = exercise.pinnedNote,
            previousBest1RmKg = prevBest1Rm,
            overloadSuggestion = suggestion,
            sets = initialSets
        )
    }

    private fun updateExerciseAt(
        draft: ActiveWorkoutDraft,
        exerciseIndex: Int,
        transform: (LiveExerciseUi) -> LiveExerciseUi
    ): ActiveWorkoutDraft {
        if (exerciseIndex !in draft.exercises.indices) return draft
        val mutable = draft.exercises.toMutableList()
        mutable[exerciseIndex] = transform(mutable[exerciseIndex])
        return draft.copy(exercises = mutable)
    }

    private fun updateSetAt(
        draft: ActiveWorkoutDraft,
        exerciseIndex: Int,
        setIndex: Int,
        transform: (LiveSetUi) -> LiveSetUi
    ): ActiveWorkoutDraft {
        return updateExerciseAt(draft, exerciseIndex) { ex ->
            if (setIndex !in ex.sets.indices) return@updateExerciseAt ex
            val mutableSets = ex.sets.toMutableList()
            mutableSets[setIndex] = transform(mutableSets[setIndex])
            ex.copy(sets = mutableSets)
        }
    }

    companion object {
        fun factory(repo: GymRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WorkoutViewModel(repo) as T
                }
            }
        }
    }
}
