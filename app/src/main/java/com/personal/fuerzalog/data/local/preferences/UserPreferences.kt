package com.personal.fuerzalog.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.personal.fuerzalog.domain.model.AlarmSoundMode
import com.personal.fuerzalog.domain.model.AppThemeMode
import com.personal.fuerzalog.domain.model.DifficultyLevel
import com.personal.fuerzalog.domain.model.EquipmentAccess
import com.personal.fuerzalog.domain.model.PlateInventoryItem
import com.personal.fuerzalog.domain.model.TrainingGoal
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.model.UserSex
import com.personal.fuerzalog.domain.model.WeightUnit
import com.personal.fuerzalog.domain.model.defaultPlateInventory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fuerzalog_prefs")

data class RestTimerPrefData(
    val isRunning: Boolean = false,
    val endElapsedRealtimeMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val exerciseName: String = ""
)

@Serializable
private data class PlateInventoryDto(
    val weightKg: Double,
    val pairs: Int
)

class UserPreferences(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val settingsFlow: Flow<UserSettingsData> = context.dataStore.data.map { prefs ->
        val unitName = prefs[KEY_UNIT] ?: WeightUnit.KG.name
        val unit = runCatching { WeightUnit.valueOf(unitName) }.getOrDefault(WeightUnit.KG)

        val sexName = prefs[KEY_USER_SEX] ?: UserSex.MALE.name
        val sex = runCatching { UserSex.valueOf(sexName) }.getOrDefault(UserSex.MALE)

        val themeModeName = prefs[KEY_THEME_MODE] ?: AppThemeMode.P5_CRIMSON.name
        val themeMode = runCatching { AppThemeMode.valueOf(themeModeName) }
            .getOrDefault(AppThemeMode.P5_CRIMSON)

        val difficulty = runCatching {
            DifficultyLevel.valueOf(prefs[KEY_DIFFICULTY] ?: DifficultyLevel.INTERMEDIATE.name)
        }.getOrDefault(DifficultyLevel.INTERMEDIATE)

        val goal = runCatching {
            TrainingGoal.valueOf(prefs[KEY_GOAL] ?: TrainingGoal.HYPERTROPHY.name)
        }.getOrDefault(TrainingGoal.HYPERTROPHY)

        val equipRaw = prefs[KEY_EQUIPMENT_ACCESS]
        val equipSet = if (equipRaw.isNullOrBlank()) {
            setOf(EquipmentAccess.FULL_GYM)
        } else {
            equipRaw.split(",")
                .mapNotNull { runCatching { EquipmentAccess.valueOf(it.trim()) }.getOrNull() }
                .toSet()
                .ifEmpty { setOf(EquipmentAccess.FULL_GYM) }
        }

        val alarmMode = runCatching {
            AlarmSoundMode.valueOf(prefs[KEY_ALARM_MODE] ?: AlarmSoundMode.DEFAULT_FUERZALOG.name)
        }.getOrDefault(AlarmSoundMode.DEFAULT_FUERZALOG)

        val plateJson = prefs[KEY_PLATE_INVENTORY]
        val plateInventory = if (plateJson.isNullOrBlank()) {
            defaultPlateInventory()
        } else {
            runCatching {
                json.decodeFromString<List<PlateInventoryDto>>(plateJson)
                    .map { PlateInventoryItem(weightKg = it.weightKg, pairs = it.pairs) }
            }.getOrDefault(defaultPlateInventory())
        }

        UserSettingsData(
            unit = unit,
            defaultRestSeconds = prefs[KEY_DEFAULT_REST_SECONDS] ?: 90,
            defaultBarWeightKg = prefs[KEY_DEFAULT_BAR_WEIGHT_KG] ?: 20.0,
            keepScreenOn = prefs[KEY_KEEP_SCREEN_ON] ?: false,
            showRpe = prefs[KEY_SHOW_RPE] ?: true,
            bodyWeightKg = prefs[KEY_BODY_WEIGHT_KG] ?: 75.0,
            userSex = sex,
            plateInventory = plateInventory,
            themeMode = themeMode,
            onboardingCompleted = prefs[KEY_ONBOARDING_COMPLETED] ?: false,
            difficultyLevel = difficulty,
            trainingGoal = goal,
            equipmentAccess = equipSet,
            trainingDaysPerWeek = (prefs[KEY_TRAINING_DAYS] ?: 4).coerceIn(2, 6),
            alarmSoundMode = alarmMode,
            customAlarmUri = prefs[KEY_CUSTOM_ALARM_URI]?.takeIf { it.isNotBlank() }
        )
    }

    val restTimerFlow: Flow<RestTimerPrefData> = context.dataStore.data.map { prefs ->
        RestTimerPrefData(
            isRunning = prefs[KEY_TIMER_IS_RUNNING] ?: false,
            endElapsedRealtimeMs = prefs[KEY_TIMER_END_ELAPSED_MS] ?: 0L,
            totalDurationMs = prefs[KEY_TIMER_TOTAL_DURATION_MS] ?: 0L,
            exerciseName = prefs[KEY_TIMER_EXERCISE_NAME] ?: ""
        )
    }

    val activeWorkoutJsonFlow: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[KEY_ACTIVE_WORKOUT_JSON]?.takeIf { it.isNotBlank() }
    }

    suspend fun saveActiveWorkoutJson(value: String?) {
        context.dataStore.edit { prefs ->
            if (value.isNullOrBlank()) {
                prefs.remove(KEY_ACTIVE_WORKOUT_JSON)
            } else {
                prefs[KEY_ACTIVE_WORKOUT_JSON] = value
            }
        }
    }

    suspend fun updateUnit(unit: WeightUnit) {
        context.dataStore.edit { prefs ->
            prefs[KEY_UNIT] = unit.name
        }
    }

    suspend fun updateDefaultRestSeconds(seconds: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_REST_SECONDS] = seconds.coerceIn(0, 600)
        }
    }

    suspend fun updateDefaultBarWeightKg(weightKg: Double) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_BAR_WEIGHT_KG] = weightKg.coerceAtLeast(0.0)
        }
    }

    suspend fun updateKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_KEEP_SCREEN_ON] = enabled
        }
    }

    suspend fun updateShowRpe(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_SHOW_RPE] = enabled
        }
    }

    suspend fun updateBodyWeightKg(weightKg: Double) {
        context.dataStore.edit { prefs ->
            prefs[KEY_BODY_WEIGHT_KG] = weightKg.coerceAtLeast(0.0)
        }
    }

    suspend fun updateUserSex(sex: UserSex) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USER_SEX] = sex.name
        }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode.name
        }
    }

    suspend fun updateTrainingProfile(
        difficulty: DifficultyLevel,
        goal: TrainingGoal,
        equipmentAccess: Set<EquipmentAccess>,
        daysPerWeek: Int,
        markOnboardingDone: Boolean = true
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_DIFFICULTY] = difficulty.name
            prefs[KEY_GOAL] = goal.name
            prefs[KEY_EQUIPMENT_ACCESS] = equipmentAccess
                .ifEmpty { setOf(EquipmentAccess.FULL_GYM) }
                .joinToString(",") { it.name }
            prefs[KEY_TRAINING_DAYS] = daysPerWeek.coerceIn(2, 6)
            if (markOnboardingDone) {
                prefs[KEY_ONBOARDING_COMPLETED] = true
            }
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun updateAlarmSound(mode: AlarmSoundMode, customUri: String? = null) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ALARM_MODE] = mode.name
            if (customUri != null) {
                prefs[KEY_CUSTOM_ALARM_URI] = customUri
            } else if (mode != AlarmSoundMode.CUSTOM_URI) {
                // Conserva el último URI guardado por si vuelve a seleccionarlo
            }
        }
    }

    suspend fun updatePlateInventory(items: List<PlateInventoryItem>) {
        val dtos = items.map { PlateInventoryDto(weightKg = it.weightKg, pairs = it.pairs) }
        val encoded = json.encodeToString(dtos)
        context.dataStore.edit { prefs ->
            prefs[KEY_PLATE_INVENTORY] = encoded
        }
    }

    suspend fun saveRestTimerState(
        isRunning: Boolean,
        endElapsedRealtimeMs: Long,
        totalDurationMs: Long,
        exerciseName: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TIMER_IS_RUNNING] = isRunning
            prefs[KEY_TIMER_END_ELAPSED_MS] = endElapsedRealtimeMs
            prefs[KEY_TIMER_TOTAL_DURATION_MS] = totalDurationMs
            prefs[KEY_TIMER_EXERCISE_NAME] = exerciseName
        }
    }

    companion object {
        private val KEY_UNIT = stringPreferencesKey("unit")
        private val KEY_DEFAULT_REST_SECONDS = intPreferencesKey("default_rest_seconds")
        private val KEY_DEFAULT_BAR_WEIGHT_KG = doublePreferencesKey("default_bar_weight_kg")
        private val KEY_KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        private val KEY_SHOW_RPE = booleanPreferencesKey("show_rpe")
        private val KEY_BODY_WEIGHT_KG = doublePreferencesKey("body_weight_kg")
        private val KEY_USER_SEX = stringPreferencesKey("user_sex")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_PLATE_INVENTORY = stringPreferencesKey("plate_inventory_json")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_DIFFICULTY = stringPreferencesKey("difficulty_level")
        private val KEY_GOAL = stringPreferencesKey("training_goal")
        private val KEY_EQUIPMENT_ACCESS = stringPreferencesKey("equipment_access")
        private val KEY_TRAINING_DAYS = intPreferencesKey("training_days_per_week")
        private val KEY_ALARM_MODE = stringPreferencesKey("alarm_sound_mode")
        private val KEY_CUSTOM_ALARM_URI = stringPreferencesKey("custom_alarm_uri")

        private val KEY_TIMER_IS_RUNNING = booleanPreferencesKey("timer_is_running")
        private val KEY_TIMER_END_ELAPSED_MS = longPreferencesKey("timer_end_elapsed_ms")
        private val KEY_TIMER_TOTAL_DURATION_MS = longPreferencesKey("timer_total_duration_ms")
        private val KEY_TIMER_EXERCISE_NAME = stringPreferencesKey("timer_exercise_name")
        private val KEY_ACTIVE_WORKOUT_JSON = stringPreferencesKey("active_workout_json")
    }
}
