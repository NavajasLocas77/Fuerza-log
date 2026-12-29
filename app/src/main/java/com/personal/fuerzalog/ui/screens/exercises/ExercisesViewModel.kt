package com.personal.fuerzalog.ui.screens.exercises

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personal.fuerzalog.data.local.entity.ExerciseEntity
import com.personal.fuerzalog.data.repository.GymRepository
import com.personal.fuerzalog.domain.model.Equipment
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

@Immutable
data class ExerciseUiItem(
    val entity: ExerciseEntity,
    val best1RmKg: Double,
    val rank: StrengthRank?,
    val totalSetsLogged: Int
) {
    val id: Long get() = entity.id
}

@Immutable
data class ExercisesUiState(
    val searchQuery: String = "",
    val selectedMuscle: MuscleGroup? = null,
    val items: List<ExerciseUiItem> = emptyList(),
    val totalCount: Int = 0,
    val customCount: Int = 0,
    val settings: UserSettingsData = UserSettingsData(),
    val isLoading: Boolean = true
)

class ExercisesViewModel(
    private val repo: GymRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedMuscle = MutableStateFlow<MuscleGroup?>(null)

    val uiState: StateFlow<ExercisesUiState> = combine(
        repo.observeExercises(),
        repo.observeWorkoutsWithSets(),
        repo.settingsFlow,
        searchQuery,
        selectedMuscle
    ) { exercises, workouts, settings, query, muscleFilter ->
        val best1RmByExercise = mutableMapOf<Long, Double>()
        val setCountByExercise = mutableMapOf<Long, Int>()

        for (workout in workouts) {
            for (set in workout.sets) {
                if (!set.isCompleted) continue
                val setType = runCatching { SetType.valueOf(set.setType) }.getOrDefault(SetType.NORMAL)
                if (setType == SetType.WARMUP) continue

                setCountByExercise[set.exerciseId] = (setCountByExercise[set.exerciseId] ?: 0) + 1
                val est = StrengthCalculations.estimate1RmBrzycki(set.weightKg, set.reps)
                val currentBest = best1RmByExercise[set.exerciseId] ?: 0.0
                if (est > currentBest) {
                    best1RmByExercise[set.exerciseId] = est
                }
            }
        }

        val allItems = exercises.map { entity ->
            val best1Rm = best1RmByExercise[entity.id] ?: 0.0
            val count = setCountByExercise[entity.id] ?: 0
            val rank = if (best1Rm > 0.0 && settings.bodyWeightKg > 0.0) {
                StrengthCalculations.calculateRank(
                    estimated1RmKg = best1Rm,
                    bodyWeightKg = settings.bodyWeightKg,
                    sex = settings.userSex,
                    exerciseRankCategory = entity.rankCategory
                )
            } else {
                null
            }
            ExerciseUiItem(
                entity = entity,
                best1RmKg = best1Rm,
                rank = rank,
                totalSetsLogged = count
            )
        }

        fun normalize(s: String): String {
            val n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD)
            return n.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase().trim()
        }

        val queryTokens = normalize(query).split(Regex("\\s+")).filter { it.isNotBlank() }
        val filtered = allItems.filter { item ->
            val matchesMuscle = muscleFilter == null || item.entity.muscleGroup.equals(muscleFilter.name, ignoreCase = true)
            val searchable = normalize(
                "${item.entity.name} ${item.entity.pinnedNote} ${muscleDisplayName(item.entity.muscleGroup)} ${equipmentDisplayName(item.entity.equipment)}"
            )
            val matchesQuery = queryTokens.isEmpty() || queryTokens.all { searchable.contains(it) }
            matchesMuscle && matchesQuery
        }.sortedWith(
            compareByDescending<ExerciseUiItem> { it.entity.isCustom }
                .thenBy { it.entity.name.lowercase() }
        )

        ExercisesUiState(
            searchQuery = query,
            selectedMuscle = muscleFilter,
            items = filtered,
            totalCount = exercises.size,
            customCount = exercises.count { it.isCustom },
            settings = settings,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ExercisesUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onSelectMuscle(muscle: MuscleGroup?) {
        selectedMuscle.value = if (selectedMuscle.value == muscle) null else muscle
    }

    fun createExercise(
        name: String,
        muscleGroup: MuscleGroup,
        equipment: Equipment,
        rankCategory: String,
        defaultRestSeconds: Int,
        pinnedNote: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            repo.saveExercise(
                ExerciseEntity(
                    name = cleanName,
                    muscleGroup = muscleGroup.name,
                    equipment = equipment.name,
                    rankCategory = rankCategory,
                    pinnedNote = pinnedNote.trim(),
                    defaultRestSeconds = defaultRestSeconds.coerceIn(15, 600),
                    isCustom = true
                )
            )
        }
    }

    fun updateExercise(
        original: ExerciseEntity,
        name: String,
        muscleGroup: MuscleGroup,
        equipment: Equipment,
        rankCategory: String,
        defaultRestSeconds: Int,
        pinnedNote: String
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            repo.updateExercise(
                original.copy(
                    name = cleanName,
                    muscleGroup = muscleGroup.name,
                    equipment = equipment.name,
                    rankCategory = rankCategory,
                    pinnedNote = pinnedNote.trim(),
                    defaultRestSeconds = defaultRestSeconds.coerceIn(15, 600)
                )
            )
        }
    }

    fun updatePinnedNote(id: Long, note: String) {
        viewModelScope.launch {
            repo.updateExercisePinnedNote(id, note.trim())
        }
    }

    fun deleteExercise(entity: ExerciseEntity) {
        if (!entity.isCustom) return
        viewModelScope.launch {
            repo.deleteExercise(entity)
        }
    }

    companion object {
        fun factory(repo: GymRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ExercisesViewModel(repo) as T
                }
            }
    }
}

internal fun muscleDisplayName(raw: String): String =
    runCatching { MuscleGroup.valueOf(raw.uppercase()).displayName }.getOrDefault(raw)

internal fun equipmentDisplayName(raw: String): String =
    runCatching { Equipment.valueOf(raw.uppercase()).displayName }.getOrDefault(raw)

internal fun rankCategoryDisplayName(raw: String): String = when (raw.uppercase()) {
    "PUSH" -> "Empuje"
    "PULL" -> "Tracción"
    "LEGS" -> "Pierna"
    "ISOLATION" -> "Aislamiento"
    else -> raw
}
