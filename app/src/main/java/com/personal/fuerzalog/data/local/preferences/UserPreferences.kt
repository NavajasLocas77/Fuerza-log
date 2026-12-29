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
import com.personal.fuerzalog.domain.model.AppThemeMode
import com.personal.fuerzalog.domain.model.PlateInventoryItem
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
            themeMode = themeMode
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

        private val KEY_TIMER_IS_RUNNING = booleanPreferencesKey("timer_is_running")
        private val KEY_TIMER_END_ELAPSED_MS = longPreferencesKey("timer_end_elapsed_ms")
        private val KEY_TIMER_TOTAL_DURATION_MS = longPreferencesKey("timer_total_duration_ms")
        private val KEY_TIMER_EXERCISE_NAME = stringPreferencesKey("timer_exercise_name")
    }
}
