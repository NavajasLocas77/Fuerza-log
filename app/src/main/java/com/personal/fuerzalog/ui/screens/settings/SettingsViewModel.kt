package com.personal.fuerzalog.ui.screens.settings

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.personal.fuerzalog.data.repository.GymRepository
import com.personal.fuerzalog.domain.model.AlarmSoundMode
import com.personal.fuerzalog.domain.model.AppThemeMode
import com.personal.fuerzalog.domain.model.PlateInventoryItem
import com.personal.fuerzalog.domain.model.UserSettingsData
import com.personal.fuerzalog.domain.model.UserSex
import com.personal.fuerzalog.domain.model.WeightUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val repo: GymRepository
) : ViewModel() {

    val settings: StateFlow<UserSettingsData> = repo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UserSettingsData()
    )

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun updateUnit(unit: WeightUnit) {
        viewModelScope.launch {
            repo.updateUnit(unit)
        }
    }

    fun updateThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repo.updateThemeMode(mode)
        }
    }

    fun updateAlarmSound(mode: AlarmSoundMode, customUri: String? = null) {
        viewModelScope.launch {
            repo.updateAlarmSound(mode, customUri)
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch {
            repo.setOnboardingCompleted(false)
        }
    }

    fun updateDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch {
            repo.updateDefaultRestSeconds(seconds.coerceIn(30, 300))
        }
    }

    fun updateDefaultBarWeightKg(weightKg: Double) {
        if (weightKg < 0.0) return
        viewModelScope.launch {
            repo.updateDefaultBarWeightKg(weightKg)
        }
    }

    fun updateKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateKeepScreenOn(enabled)
        }
    }

    fun updateShowRpe(enabled: Boolean) {
        viewModelScope.launch {
            repo.updateShowRpe(enabled)
        }
    }

    fun updateBodyWeightKg(weightKg: Double) {
        if (weightKg <= 0.0) return
        viewModelScope.launch {
            repo.updateBodyWeightKg(weightKg)
        }
    }

    fun updateUserSex(sex: UserSex) {
        viewModelScope.launch {
            repo.updateUserSex(sex)
        }
    }

    fun updatePlatePairs(weightKg: Double, newPairs: Int) {
        val safePairs = newPairs.coerceIn(0, 20)
        val current = settings.value.plateInventory.toMutableList()
        val idx = current.indexOfFirst { kotlin.math.abs(it.weightKg - weightKg) < 0.01 }
        if (idx >= 0) {
            current[idx] = current[idx].copy(pairs = safePairs)
        } else {
            current.add(PlateInventoryItem(weightKg = weightKg, pairs = safePairs))
        }
        val sorted = current.sortedByDescending { it.weightKg }
        viewModelScope.launch {
            repo.updatePlateInventory(sorted)
        }
    }

    fun exportJson(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = contentResolver.openOutputStream(uri)
                        ?: error("No se pudo abrir el archivo destino.")
                    stream.use { repo.exportJson(it).getOrThrow() }
                }
            }
            result.onSuccess { count ->
                _messages.tryEmit("Respaldo JSON guardado ($count registros exportados).")
            }.onFailure { err ->
                _messages.tryEmit("Error al exportar JSON: ${err.message ?: "desconocido"}")
            }
        }
    }

    fun exportCsv(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = contentResolver.openOutputStream(uri)
                        ?: error("No se pudo abrir el archivo destino.")
                    stream.use { repo.exportCsv(it).getOrThrow() }
                }
            }
            result.onSuccess { count ->
                _messages.tryEmit("Historial CSV exportado ($count filas).")
            }.onFailure { err ->
                _messages.tryEmit("Error al exportar CSV: ${err.message ?: "desconocido"}")
            }
        }
    }

    fun importJson(contentResolver: ContentResolver, uri: Uri, replaceExisting: Boolean) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = contentResolver.openInputStream(uri)
                        ?: error("No se pudo leer el archivo seleccionado.")
                    stream.use { repo.importJson(it, replaceExisting).getOrThrow() }
                }
            }
            result.onSuccess { summary ->
                val modeText = if (replaceExisting) "reemplazados" else "combinados"
                _messages.tryEmit(
                    "JSON importado ($modeText): ${summary.sessionsCount} sesiones, ${summary.setsCount} series, ${summary.routinesCount} rutinas."
                )
            }.onFailure { err ->
                _messages.tryEmit("Error al importar JSON: ${err.message ?: "archivo inválido"}")
            }
        }
    }

    fun importCsv(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val stream = contentResolver.openInputStream(uri)
                        ?: error("No se pudo leer el archivo CSV.")
                    stream.use { repo.importCsv(it).getOrThrow() }
                }
            }
            result.onSuccess { summary ->
                _messages.tryEmit(
                    "CSV importado: ${summary.sessionsCount} sesiones y ${summary.setsCount} series."
                )
            }.onFailure { err ->
                _messages.tryEmit("Error al importar CSV: ${err.message ?: "formato inválido"}")
            }
        }
    }

    companion object {
        fun factory(repo: GymRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SettingsViewModel(repo) as T
                }
            }
    }
}
