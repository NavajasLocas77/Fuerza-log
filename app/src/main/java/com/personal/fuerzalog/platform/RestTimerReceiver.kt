package com.personal.fuerzalog.platform

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * Recibe la alarma programada al terminar un descanso, muestra la notificación
 * y dispara una vibración corta compatible con API 26–35.
 */
class RestTimerReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        val exerciseName = intent?.getStringExtra(EXTRA_EXERCISE_NAME).orEmpty()
        NotificationHelper.showRestFinishedNotification(context, exerciseName)
        vibrateShort(context)
    }

    private fun vibrateShort(context: Context) {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }

            if (vibrator == null || !vibrator.hasVibrator()) return

            val effect = VibrationEffect.createWaveform(
                longArrayOf(0L, 250L, 120L, 250L),
                -1
            )
            vibrator.vibrate(effect)
        } catch (_: SecurityException) {
            // Si falta permiso de vibración, la notificación igualmente se muestra.
        }
    }

    companion object {
        const val ACTION_REST_FINISHED = "com.personal.fuerzalog.ACTION_REST_FINISHED"
        const val EXTRA_EXERCISE_NAME = "extra_exercise_name"
    }
}
