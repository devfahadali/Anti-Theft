package com.example.anti_theft.services.pocket

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import com.example.anti_theft.statemange.ServiceStateManager
import com.example.anti_theft.services.base.BaseAntiTheftService

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */

class PocketRemovalService : BaseAntiTheftService(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var proximitySensor: Sensor? = null
    private var lightSensor: Sensor? = null
    private var accelerometer: Sensor? = null

    private var wasInPocket = false
    private var isLightDark = true
    private var isProximityNear = true
    private var serviceStartTime = 0L
    private var initialStabilizationDone = false

    // Motion detection variables
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var lastUpdate = 0L

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_USER_PRESENT -> stopAlarm()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        serviceStartTime = System.currentTimeMillis()

        // Register screen receiver
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(screenReceiver, filter)

        ServiceStateManager.setPocketServiceRunning(true)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID, createNotification(getServiceName(), getServiceDescription()))

        proximitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        // Give 3 seconds for initial stabilization
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            initialStabilizationDone = true
        }, 3000)

        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent) {
        // Skip processing during initial stabilization period
        if (!initialStabilizationDone) {
            // Just update initial values without triggering alarms
            when (event.sensor.type) {
                Sensor.TYPE_PROXIMITY -> {
                    val distance = event.values[0]
                    val maxRange = event.sensor.maximumRange
                    isProximityNear = distance < maxRange / 2
                }
                Sensor.TYPE_LIGHT -> {
                    val lightLevel = event.values[0]
                    isLightDark = lightLevel < 10
                }
                Sensor.TYPE_ACCELEROMETER -> {
                    lastX = event.values[0]
                    lastY = event.values[1]
                    lastZ = event.values[2]
                    lastUpdate = System.currentTimeMillis()
                }
            }
            wasInPocket = isProximityNear && isLightDark
            return
        }

        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val distance = event.values[0]
                val maxRange = event.sensor.maximumRange
                isProximityNear = distance < maxRange / 2
                checkPocketStatus()
            }

            Sensor.TYPE_LIGHT -> {
                val lightLevel = event.values[0]
                isLightDark = lightLevel < 10 // Threshold for darkness
                checkPocketStatus()
            }

            Sensor.TYPE_ACCELEROMETER -> {
                detectMotion(event)
            }
        }
    }

    private fun detectMotion(event: SensorEvent) {
        val currentTime = System.currentTimeMillis()

        if (currentTime - lastUpdate > 100) { // Check every 100ms
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            if (lastUpdate != 0L && (currentTime - serviceStartTime) > 5000) {
                val timeDiff = currentTime - lastUpdate
                val speed = kotlin.math.sqrt(((x - lastX) * (x - lastX) +
                        (y - lastY) * (y - lastY) +
                        (z - lastZ) * (z - lastZ)).toDouble()) / timeDiff * 10000

                // If phone was in pocket/stable and now there's significant movement
                if (wasInPocket && speed > 15.0) { // Higher threshold for more reliable detection
                    startAlarm()
                }
            }

            lastX = x
            lastY = y
            lastZ = z
            lastUpdate = currentTime
        }
    }

    private fun checkPocketStatus() {
        val currentlyInPocket = isProximityNear && isLightDark

        // Only trigger alarm if phone was in pocket and is now removed
        // AND enough time has passed since service started (to avoid false triggers)
        if (wasInPocket && !currentlyInPocket &&
            (System.currentTimeMillis() - serviceStartTime) > 5000) {
            startAlarm()
        }

        wasInPocket = currentlyInPocket
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        try {
            unregisterReceiver(screenReceiver)
        } catch (e: Exception) {
            // Receiver might not be registered
        }
        ServiceStateManager.setPocketServiceRunning(false)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun getServiceName() = "Pocket Protection"
    override fun getServiceDescription() = "Monitoring pocket removal"
}
