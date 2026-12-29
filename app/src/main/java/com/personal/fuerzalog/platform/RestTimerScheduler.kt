package com.personal.fuerzalog.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock

/**
 * Programa y cancela alarmas locales para el temporizador de descanso
 * utilizando `AlarmManager` y tiempo monotónico (`elapsedRealtime`).
 */
object RestTimerScheduler {

    private const val REQUEST_CODE = 2001

    /**
     * Programa una alarma para dentro de `durationSeconds` segundos.
     *
     * Intenta usar `setExactAndAllowWhileIdle` y, si no cuenta con el permiso
     * `SCHEDULE_EXACT_ALARM` en Android 12+, hace fallback automático a `setAndAllowWhileIdle`.
     *
     * @return Instante monotónico (`elapsedRealtime`) en ms en el que finalizará el descanso.
     */
    fun schedule(
        context: Context,
        durationSeconds: Int,
        exerciseName: String
    ): Long {
        val safeDurationMs = durationSeconds.coerceAtLeast(1) * 1000L
        val triggerAtElapsedMs = SystemClock.elapsedRealtime() + safeDurationMs

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return triggerAtElapsedMs

        NotificationHelper.ensureChannel(context)
        val pendingIntent = buildPendingIntent(context, exerciseName)

        try {
            val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }

            if (canScheduleExact) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAtElapsedMs,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAtElapsedMs,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            // Fallback seguro si el sistema restringe alarmas exactas.
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                triggerAtElapsedMs,
                pendingIntent
            )
        }

        return triggerAtElapsedMs
    }

    /**
     * Cancela la alarma pendiente del temporizador de descanso y su notificación.
     */
    fun cancel(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val pendingIntent = buildPendingIntent(context, exerciseName = "")
        alarmManager?.cancel(pendingIntent)
        pendingIntent.cancel()
        NotificationHelper.cancelRestNotification(context)
    }

    private fun buildPendingIntent(
        context: Context,
        exerciseName: String
    ): PendingIntent {
        val intent = Intent(context, RestTimerReceiver::class.java).apply {
            action = RestTimerReceiver.ACTION_REST_FINISHED
            putExtra(RestTimerReceiver.EXTRA_EXERCISE_NAME, exerciseName)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
