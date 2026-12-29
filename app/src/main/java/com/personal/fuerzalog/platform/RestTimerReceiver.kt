package com.personal.fuerzalog.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.personal.fuerzalog.data.local.preferences.UserPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RestTimerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            ACTION_STOP_ALARM -> {
                AlarmSoundPlayer.stop()
                NotificationHelper.cancelRestNotification(context)
                return
            }
            ACTION_CANCEL_REST -> {
                RestTimerScheduler.cancel(context)
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        UserPreferences(context.applicationContext).saveRestTimerState(
                            isRunning = false,
                            endElapsedRealtimeMs = 0L,
                            totalDurationMs = 0L,
                            exerciseName = ""
                        )
                    } finally {
                        pendingResult.finish()
                    }
                }
                return
            }
        }

        val exerciseName = intent?.getStringExtra(EXTRA_EXERCISE_NAME).orEmpty()
        NotificationHelper.showRestFinishedNotification(context, exerciseName)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Detiene el servicio foreground si seguía activo
                runCatching {
                    val stopIntent = Intent(context.applicationContext, RestTimerService::class.java).apply {
                        action = RestTimerService.ACTION_STOP
                    }
                    context.applicationContext.startService(stopIntent)
                }
                val settings = UserPreferences(context.applicationContext).settingsFlow.first()
                AlarmSoundPlayer.play(
                    context = context.applicationContext,
                    mode = settings.alarmSoundMode,
                    customUriString = settings.customAlarmUri
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_REST_FINISHED = "com.personal.fuerzalog.ACTION_REST_FINISHED"
        const val ACTION_CANCEL_REST = "com.personal.fuerzalog.ACTION_CANCEL_REST"
        const val ACTION_STOP_ALARM = "com.personal.fuerzalog.ACTION_STOP_ALARM"
        const val EXTRA_EXERCISE_NAME = "extra_exercise_name"
    }
}
