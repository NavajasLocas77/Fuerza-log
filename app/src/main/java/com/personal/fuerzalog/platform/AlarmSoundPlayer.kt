package com.personal.fuerzalog.platform

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.personal.fuerzalog.R
import com.personal.fuerzalog.domain.model.AlarmSoundMode

/**
 * Reproductor de alarma de fin de descanso configurable:
 * - DEFAULT_FUERZALOG: melodía ligera en res/raw/default_rest_alarm.mp3 (110 KB)
 * - SYSTEM_ALARM: tono de alarma predeterminado de Android
 * - VIBRATE_ONLY: solo vibración
 * - CUSTOM_URI: audio elegido por el usuario desde su celular vía SAF
 */
object AlarmSoundPlayer {
    private var activePlayer: MediaPlayer? = null
    private var activeRingtone: Ringtone? = null

    fun stop() {
        runCatching {
            activePlayer?.stop()
            activePlayer?.release()
        }
        activePlayer = null
        runCatching {
            activeRingtone?.stop()
        }
        activeRingtone = null
    }

    fun play(
        context: Context,
        mode: AlarmSoundMode,
        customUriString: String?
    ) {
        stop()
        vibrate(context, strong = mode == AlarmSoundMode.VIBRATE_ONLY)

        when (mode) {
            AlarmSoundMode.VIBRATE_ONLY -> return
            AlarmSoundMode.DEFAULT_FUERZALOG -> playDefaultRaw(context)
            AlarmSoundMode.SYSTEM_ALARM -> {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                playUri(context, uri)
            }
            AlarmSoundMode.CUSTOM_URI -> {
                val parsed = customUriString?.let { runCatching { Uri.parse(it) }.getOrNull() }
                if (parsed != null) {
                    val ok = playUri(context, parsed)
                    if (!ok) playDefaultRaw(context)
                } else {
                    playDefaultRaw(context)
                }
            }
        }
    }

    private fun playDefaultRaw(context: Context) {
        runCatching {
            val afd = context.resources.openRawResourceFd(R.raw.default_rest_alarm) ?: return
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                setOnCompletionListener {
                    it.release()
                    if (activePlayer === it) activePlayer = null
                }
                prepare()
                start()
            }
            activePlayer = player
        }
    }

    private fun playUri(context: Context, uri: Uri): Boolean {
        return runCatching {
            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return false
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone.play()
            activeRingtone = ringtone
            true
        }.getOrDefault(false)
    }

    private fun vibrate(context: Context, strong: Boolean) {
        runCatching {
            val pattern = if (strong) {
                longArrayOf(0, 260, 120, 260, 120, 260)
            } else {
                longArrayOf(0, 180, 90, 180)
            }
            val effect = VibrationEffect.createWaveform(pattern, -1)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator?.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                vibrator?.vibrate(effect)
            }
        }
    }
}
