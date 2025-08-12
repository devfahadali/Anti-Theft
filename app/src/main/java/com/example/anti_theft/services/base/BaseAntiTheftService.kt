package com.example.anti_theft.services.base

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.example.anti_theft.R
import com.example.anti_theft.alarms.AlarmStateManager
import com.example.anti_theft.ui.main.activity.MainActivity

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */
abstract class BaseAntiTheftService : Service() {

    protected lateinit var mediaPlayer: MediaPlayer
    protected lateinit var vibrator: Vibrator
    private lateinit var wakeLock: PowerManager.WakeLock

    companion object {
        const val CHANNEL_ID = "AntiTheftChannel"
        const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initializeAlarmComponents()
        acquireWakeLock()
    }

    private fun initializeAlarmComponents() {
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }

        setupMediaPlayer()
    }

    private fun setupMediaPlayer() {
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )

            try {
                setDataSource(this@BaseAntiTheftService,
                    Settings.System.DEFAULT_ALARM_ALERT_URI)
                prepareAsync()
            } catch (e: Exception) {
                e.printStackTrace()
            }

            isLooping = true
            setVolume(1.0f, 1.0f)
        }
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "${javaClass.simpleName}::WakeLock"
        )
        wakeLock.acquire(10 * 60 * 1000L) // 10 minutes max
    }

    protected fun startAlarm() {
        if (AlarmStateManager.isAlarmPlaying()) return

        try {
            AlarmStateManager.setAlarmPlaying(true)

            // Start vibration
            val vibrationEffect =
                VibrationEffect.createWaveform(longArrayOf(0, 1000, 500), 0)

            if (vibrationEffect != null) {
                vibrator.vibrate(vibrationEffect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 1000, 500), 0)
            }

            // Start audio alarm
            if (!mediaPlayer.isPlaying) {
                mediaPlayer.start()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    protected fun stopAlarm() {
        try {
            AlarmStateManager.setAlarmPlaying(false)

            if (::vibrator.isInitialized) {
                vibrator.cancel()
            }

            if (::mediaPlayer.isInitialized && mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                mediaPlayer.seekTo(0)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    protected fun createNotification(title: String, content: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Anti-Theft Protection",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Anti-theft service notifications"
            setShowBadge(false)
        }

        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()

        if (::mediaPlayer.isInitialized) {
            mediaPlayer.release()
        }

        if (::wakeLock.isInitialized && wakeLock.isHeld) {
            wakeLock.release()
        }
    }

    abstract fun getServiceName(): String
    abstract fun getServiceDescription(): String
}