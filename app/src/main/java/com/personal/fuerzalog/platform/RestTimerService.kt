package com.personal.fuerzalog.platform

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.personal.fuerzalog.data.local.preferences.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Foreground Service ultraligero para el temporizador de descanso:
 * - Muestra cuenta regresiva viva en la barra de notificaciones (nativa del sistema = 0 CPU por segundo).
 * - Garantiza que la alarma y la notificación suenen SIEMPRE, incluso si sales de la app o bloqueas el celular.
 */
class RestTimerService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                timerJob?.cancel()
                NotificationHelper.cancelOngoingNotification(this)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val durationSeconds = intent.getIntExtra(EXTRA_DURATION_SECONDS, 90).coerceAtLeast(1)
                val exerciseName = intent.getStringExtra(EXTRA_EXERCISE_NAME).orEmpty()
                val endWallTimeMs = System.currentTimeMillis() + (durationSeconds * 1000L)

                val notification = NotificationHelper.buildOngoingRestNotification(
                    context = this,
                    endWallTimeMs = endWallTimeMs,
                    exerciseName = exerciseName
                )

                val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                } else {
                    0
                }
                ServiceCompat.startForeground(
                    this,
                    NotificationHelper.ONGOING_NOTIFICATION_ID,
                    notification,
                    type
                )

                timerJob?.cancel()
                timerJob = serviceScope.launch {
                    delay(durationSeconds * 1000L)
                    // Al terminar, dispara notificación + sonido/vibración desde contexto foreground
                    NotificationHelper.showRestFinishedNotification(this@RestTimerService, exerciseName)
                    val settings = UserPreferences(applicationContext).settingsFlow.first()
                    AlarmSoundPlayer.play(
                        context = applicationContext,
                        mode = settings.alarmSoundMode,
                        customUriString = settings.customAlarmUri
                    )
                    // Cancela el backup de AlarmManager si ya sonó desde el servicio
                    RestTimerScheduler.cancelAlarmOnly(applicationContext)
                    stopForeground(STOP_FOREGROUND_DETACH)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        timerJob?.cancel()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.personal.fuerzalog.REST_SERVICE_START"
        const val ACTION_STOP = "com.personal.fuerzalog.REST_SERVICE_STOP"
        const val EXTRA_DURATION_SECONDS = "extra_duration_seconds"
        const val EXTRA_EXERCISE_NAME = "extra_exercise_name"
    }
}
