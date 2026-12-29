package com.personal.fuerzalog.platform

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Gestiona el canal y las notificaciones locales de fin de descanso.
 * No requiere red ni lanza excepciones si faltan permisos en Android 13+.
 */
object NotificationHelper {

    const val CHANNEL_ID = "rest_timer_channel"
    const val NOTIFICATION_ID = 1001

    private const val CHANNEL_NAME = "Temporizador de descanso"
    private const val CHANNEL_DESCRIPTION = "Avisa cuando termina el descanso entre series."

    /**
     * Crea el canal de notificación con prioridad alta y vibración (API 26+).
     */
    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return

        val existing = manager.getNotificationChannel(CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
            enableVibration(true)
            vibrationPattern = longArrayOf(0L, 250L, 120L, 250L)
        }
        manager.createNotificationChannel(channel)
    }

    /**
     * Muestra la notificación avisando que terminó el descanso.
     * Comprueba el permiso `POST_NOTIFICATIONS` en Android 13+ antes de publicar.
     */
    fun showRestFinishedNotification(context: Context, exerciseName: String) {
        ensureChannel(context)

        if (!canPostNotifications(context)) return

        val contentText = if (exerciseName.isNotBlank()) {
            "Siguiente serie de $exerciseName"
        } else {
            "Ya puedes comenzar tu siguiente serie"
        }

        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = launchIntent?.let {
            android.app.PendingIntent.getActivity(
                context,
                NOTIFICATION_ID,
                it,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("¡Descanso terminado!")
            .setContentText(contentText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // El usuario revocó el permiso de notificaciones en tiempo de ejecución.
        }
    }

    /**
     * Cancela la notificación activa del temporizador de descanso si existe.
     */
    fun cancelRestNotification(context: Context) {
        try {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        } catch (_: SecurityException) {
            // Ignorado de forma segura si el sistema deniega el acceso.
        }
    }

    private fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }
}
