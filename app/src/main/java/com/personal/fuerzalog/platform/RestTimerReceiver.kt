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
        val exerciseName = intent?.getStringExtra(EXTRA_EXERCISE_NAME).orEmpty()
        NotificationHelper.showRestFinishedNotification(context, exerciseName)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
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
        const val EXTRA_EXERCISE_NAME = "extra_exercise_name"
    }
}
