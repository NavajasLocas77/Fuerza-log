package com.personal.fuerzalog.ui.screens.routines

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineEntity
import com.personal.fuerzalog.data.local.entity.RoutineExerciseEntity
import com.personal.fuerzalog.data.local.entity.RoutineWithExercises
import com.personal.fuerzalog.data.repository.GymRepository
import com.personal.fuerzalog.domain.recommendation.ExerciseRecommender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class EditableRoutineExercise(
    val localId: Long,
    val exercise: ExerciseEntity,
    val targetSets: Int = 3,
    val targetRepsMin: Int = 8,
    val targetRepsMax: Int = 12,
    val restSeconds: Int = 90,
    val supersetGroup: Int? = null
)

@Immutable
data class RoutineEditorState(
    val routineId: Long = 0L,
    val name: String = "",
    val folder: String = "General",
    val notes: String = "",
    val exercises: List<EditableRoutineExercise> = emptyList(),
    val showExercisePicker: Boolean = false
)

@Immutable
data class RoutinesUiState(
    val routines: List<RoutineWithExercises> = emptyList(),
    val allExercises: List<ExerciseEntity> = emptyList(),
    val folders: List<String> = emptyList(),
    val streakDays: Int = 0,
    val editor: RoutineEditorState? = null,
    val deleteCandidate: RoutineWithExercises? = null
)

class RoutinesViewModel(
    private val repository: GymRepository
) : ViewModel() {

    private var nextLocalId = 1L
    private val editorFlow = MutableStateFlow<RoutineEditorState?>(null)
    private val deleteCandidateFlow = MutableStateFlow<RoutineWithExercises?>(null)

    val uiState: StateFlow<RoutinesUiState> = combine(
        repository.observeRoutinesWithExercises(),
        repository.observeExercises(),
        repository.observeCompletedSessions(),
        editorFlow,
        deleteCandidateFlow
    ) { routines, exercises, sessions, editor, deleteCandidate ->
        val folders = routines
            .map { it.routine.folder.ifBlank { "General" } }
            .distinct()
            .sorted()
        val streak = ExerciseRecommender.calculateStreakDays(sessions)
        RoutinesUiState(
            routines = routines,
            allExercises = exercises,
            folders = folders,
            streakDays = streak,
            editor = editor,
            deleteCandidate = deleteCandidate
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RoutinesUiState()
    )

    fun openNewRoutineEditor(defaultFolder: String = "General") {
        editorFlow.value = RoutineEditorState(
            routineId = 0L,
            name = "",
            folder = defaultFolder.ifBlank { "General" },
            notes = "",
            exercises = emptyList()
        )
    }

    fun openEditRoutineEditor(routineWithExercises: RoutineWithExercises) {
        val items = routineWithExercises.exercises.map { detail ->
            EditableRoutineExercise(
                localId = nextLocalId++,
                exercise = detail.exercise,
                targetSets = detail.item.targetSets,
                targetRepsMin = detail.item.targetRepsMin,
                targetRepsMax = detail.item.targetRepsMax,
                restSeconds = detail.item.restSeconds,
                supersetGroup = detail.item.supersetGroup
            )
        }
        editorFlow.value = RoutineEditorState(
            routineId = routineWithExercises.routine.id,
            name = routineWithExercises.routine.name,
            folder = routineWithExercises.routine.folder.ifBlank { "General" },
            notes = routineWithExercises.routine.notes,
            exercises = items
        )
    }

    fun closeEditor() {
        editorFlow.value = null
    }

    fun updateEditorName(value: String) {
        editorFlow.value = editorFlow.value?.copy(name = value)
    }

    fun updateEditorFolder(value: String) {
        editorFlow.value = editorFlow.value?.copy(folder = value)
    }

    fun updateEditorNotes(value: String) {
        editorFlow.value = editorFlow.value?.copy(notes = value)
    }

    fun setExercisePickerVisible(visible: Boolean) {
        editorFlow.value = editorFlow.value?.copy(showExercisePicker = visible)
    }

    fun addExerciseToEditor(exercise: ExerciseEntity) {
        val current = editorFlow.value ?: return
        val newItem = EditableRoutineExercise(
            localId = nextLocalId++,
            exercise = exercise,
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = exercise.defaultRestSeconds.coerceAtLeast(15),
            supersetGroup = null
        )
        editorFlow.value = current.copy(
            exercises = current.exercises + newItem,
            showExercisePicker = false
        )
    }

    fun removeExerciseFromEditor(localId: Long) {
        val current = editorFlow.value ?: return
        editorFlow.value = current.copy(
            exercises = current.exercises.filterNot { it.localId == localId }
        )
    }

    fun moveExercise(index: Int, delta: Int) {
        val current = editorFlow.value ?: return
        val target = index + delta
        if (index !in current.exercises.indices || target !in current.exercises.indices) return
        val mutable = current.exercises.toMutableList()
        val item = mutable.removeAt(index)
        mutable.add(target, item)
        editorFlow.value = current.copy(exercises = mutable)
    }

    fun updateExerciseItem(
        localId: Long,
        transform: (EditableRoutineExercise) -> EditableRoutineExercise
    ) {
        val current = editorFlow.value ?: return
        editorFlow.value = current.copy(
            exercises = current.exercises.map { item ->
                if (item.localId == localId) transform(item) else item
            }
        )
    }

    fun saveEditorRoutine() {
        val current = editorFlow.value ?: return
        val trimmedName = current.name.trim()
        if (trimmedName.isEmpty()) return
        val trimmedFolder = current.folder.trim().ifBlank { "General" }
        val now = System.currentTimeMillis()
        val routine = RoutineEntity(
            id = current.routineId,
            name = trimmedName,
            folder = trimmedFolder,
            notes = current.notes.trim(),
            createdAt = now,
            updatedAt = now
        )
        val items = current.exercises.mapIndexed { idx, ex ->
            val minReps = ex.targetRepsMin.coerceAtLeast(1)
            val maxReps = ex.targetRepsMax.coerceAtLeast(minReps)
            RoutineExerciseEntity(
                id = 0L,
                routineId = current.routineId,
                exerciseId = ex.exercise.id,
                orderIndex = idx,
                targetSets = ex.targetSets.coerceIn(1, 20),
                targetRepsMin = minReps,
                targetRepsMax = maxReps,
                restSeconds = ex.restSeconds.coerceIn(0, 600),
                supersetGroup = ex.supersetGroup
            )
        }
        viewModelScope.launch {
            repository.saveRoutine(routine, items)
            editorFlow.value = null
        }
    }

    fun duplicateRoutine(source: RoutineWithExercises) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val copy = RoutineEntity(
                id = 0L,
                name = "${source.routine.name} (copia)",
                folder = source.routine.folder.ifBlank { "General" },
                notes = source.routine.notes,
                createdAt = now,
                updatedAt = now
            )
            val items = source.exercises.mapIndexed { idx, detail ->
                detail.item.copy(
                    id = 0L,
                    routineId = 0L,
                    orderIndex = idx
                )
            }
            repository.saveRoutine(copy, items)
        }
    }

    fun requestDeleteRoutine(routine: RoutineWithExercises) {
        deleteCandidateFlow.value = routine
    }

    fun dismissDeleteDialog() {
        deleteCandidateFlow.value = null
    }

    fun confirmDeleteRoutine() {
        val candidate = deleteCandidateFlow.value ?: return
        viewModelScope.launch {
            repository.deleteRoutine(candidate.routine.id)
            deleteCandidateFlow.value = null
        }
    }

    companion object {
        fun factory(repo: GymRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RoutinesViewModel(repo) as T
                }
            }
        }
    }
}
