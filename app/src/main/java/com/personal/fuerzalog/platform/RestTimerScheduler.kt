package com.personal.fuerzalog.platform

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat
import com.personal.fuerzalog.MainActivity

/**
 * Programa y cancela el temporizador de descanso con DOBLE garantía:
 * 1) `RestTimerService` (Foreground Service con cuenta regresiva viva en barra de notificaciones).
 * 2) `AlarmManager.setAlarmClock` / `setExactAndAllowWhileIdle` como respaldo ante Doze Mode.
 */
object RestTimerScheduler {

    private const val REQUEST_CODE = 2001

    fun schedule(
        context: Context,
        durationSeconds: Int,
        exerciseName: String
    ): Long {
        val safeSeconds = durationSeconds.coerceAtLeast(1)
        val safeDurationMs = safeSeconds * 1000L
        val triggerAtElapsedMs = SystemClock.elapsedRealtime() + safeDurationMs
        val triggerAtWallMs = System.currentTimeMillis() + safeDurationMs

        NotificationHelper.ensureChannel(context)
        NotificationHelper.cancelRestNotification(context)

        // 1. Iniciar Foreground Service con notificación de cuenta regresiva en vivo
        runCatching {
            val serviceIntent = Intent(context, RestTimerService::class.java).apply {
                action = RestTimerService.ACTION_START
                putExtra(RestTimerService.EXTRA_DURATION_SECONDS, safeSeconds)
                putExtra(RestTimerService.EXTRA_EXERCISE_NAME, exerciseName)
            }
            ContextCompat.startForegroundService(context, serviceIntent)
        }

        // 2. Respaldo con AlarmManager.setAlarmClock (máxima prioridad contra Doze)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return triggerAtElapsedMs
        val pendingIntent = buildPendingIntent(context, exerciseName)
        val showIntent = PendingIntent.getActivity(
            context,
            2004,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            val clockInfo = AlarmManager.AlarmClockInfo(triggerAtWallMs, showIntent)
            alarmManager.setAlarmClock(clockInfo, pendingIntent)
        } catch (_: SecurityException) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && alarmManager.canScheduleExactAlarms()) {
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
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    triggerAtElapsedMs,
                    pendingIntent
                )
            }
        }

        return triggerAtElapsedMs
    }

    fun cancelAlarmOnly(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        val pendingIntent = buildPendingIntent(context, exerciseName = "")
        alarmManager?.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun cancel(context: Context) {
        cancelAlarmOnly(context)
        runCatching {
            val stopIntent = Intent(context, RestTimerService::class.java).apply {
                action = RestTimerService.ACTION_STOP
            }
            context.startService(stopIntent)
        }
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
