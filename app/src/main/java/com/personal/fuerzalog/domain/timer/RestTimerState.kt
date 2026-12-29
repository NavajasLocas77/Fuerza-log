package com.personal.fuerzalog.domain.timer

import androidx.compose.runtime.Immutable
import kotlin.math.ceil

/**
 * Estado inmutable del temporizador de descanso entre series.
 * Usa tiempo monotónico (`elapsedRealtime`) para mantenerse exacto
 * incluso si el usuario apaga la pantalla o cambia de app.
 */
@Immutable
data class RestTimerState(
    val isRunning: Boolean = false,
    val endElapsedRealtimeMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val exerciseName: String = ""
) {
    /**
     * Segundos restantes respecto al instante monotónico actual.
     */
    fun remainingSeconds(nowElapsedMs: Long): Int {
        if (!isRunning) return 0
        val remainingMs = (endElapsedRealtimeMs - nowElapsedMs).coerceAtLeast(0L)
        return ceil(remainingMs / 1000.0).toInt()
    }

    /**
     * Progreso transcurrido entre `0f` (recién iniciado) y `1f` (finalizado).
     */
    fun progress(nowElapsedMs: Long): Float {
        if (!isRunning || totalDurationMs <= 0L) return 0f
        val remainingMs = (endElapsedRealtimeMs - nowElapsedMs).coerceIn(0L, totalDurationMs)
        val elapsedMs = totalDurationMs - remainingMs
        return (elapsedMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    }
}
