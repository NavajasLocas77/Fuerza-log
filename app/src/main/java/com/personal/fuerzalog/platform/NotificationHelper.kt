package com.personal.fuerzalog.platform

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.personal.fuerzalog.MainActivity
import com.personal.fuerzalog.R

object NotificationHelper {
    const val CHANNEL_ONGOING_ID = "rest_timer_ongoing_channel"
    const val CHANNEL_ID = "rest_timer_finished_channel_v2"
    const val ONGOING_NOTIFICATION_ID = 1000
    const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        if (manager.getNotificationChannel(CHANNEL_ONGOING_ID) == null) {
            val ongoingChannel = NotificationChannel(
                CHANNEL_ONGOING_ID,
                "Descanso en curso",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Muestra la cuenta regresiva del descanso cuando sales de la app"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(ongoingChannel)
        }

        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            val finishedChannel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.rest_timer_channel_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.rest_timer_channel_desc)
                setSound(null, null) // AlarmSoundPlayer maneja el audio elegido por el usuario
                enableVibration(false)
                enableLights(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            manager.createNotificationChannel(finishedChannel)
        }
    }

    private fun launchMainPendingIntent(context: Context): PendingIntent {
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun cancelTimerPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, RestTimerReceiver::class.java).apply {
            action = RestTimerReceiver.ACTION_CANCEL_REST
        }
        return PendingIntent.getBroadcast(
            context,
            2002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun stopAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, RestTimerReceiver::class.java).apply {
            action = RestTimerReceiver.ACTION_STOP_ALARM
        }
        return PendingIntent.getBroadcast(
            context,
            2003,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun buildOngoingRestNotification(
        context: Context,
        endWallTimeMs: Long,
        exerciseName: String
    ): Notification {
        ensureChannel(context)
        val title = if (exerciseName.isNotBlank()) {
            "Descanso · $exerciseName"
        } else {
            "Descanso en curso"
        }
        return NotificationCompat.Builder(context, CHANNEL_ONGOING_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText("Volviendo a tu siguiente serie")
            .setWhen(endWallTimeMs)
            .setShowWhen(true)
            .setUsesChronometer(true)
            .setChronometerCountDown(true)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setContentIntent(launchMainPendingIntent(context))
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                "Cancelar",
                cancelTimerPendingIntent(context)
            )
            .build()
    }

    fun showRestFinishedNotification(context: Context, exerciseName: String) {
        ensureChannel(context)
        cancelOngoingNotification(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val contentText = if (exerciseName.isNotBlank()) {
            "¡Se acabó el descanso! Siguiente: $exerciseName"
        } else {
            "¡Se acabó el descanso! Es hora de tu siguiente serie."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("¡DESCANSO TERMINADO!")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSilent(true)
            .setAutoCancel(true)
            .setContentIntent(launchMainPendingIntent(context))
            .setDeleteIntent(stopAlarmPendingIntent(context))
            .addAction(
                android.R.drawable.ic_media_pause,
                "Detener alarma",
                stopAlarmPendingIntent(context)
            )
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    fun cancelOngoingNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(ONGOING_NOTIFICATION_ID)
        }
    }

    fun cancelRestNotification(context: Context) {
        cancelOngoingNotification(context)
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        }
        AlarmSoundPlayer.stop()
    }
}
