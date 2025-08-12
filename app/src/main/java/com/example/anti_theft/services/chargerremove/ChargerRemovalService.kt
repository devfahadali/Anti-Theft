package com.example.anti_theft.services.chargerremove

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.IBinder
import com.example.anti_theft.statemange.ServiceStateManager
import com.example.anti_theft.services.base.BaseAntiTheftService

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */

class ChargerRemovalService : BaseAntiTheftService() {

    private var wasCharging = false

    private val powerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_POWER_CONNECTED -> handlePowerChange(true)
                Intent.ACTION_POWER_DISCONNECTED -> handlePowerChange(false)
                Intent.ACTION_USER_PRESENT -> stopAlarm()
            }
        }
    }

    override fun onCreate() {
        super.onCreate()

        val batteryStatus = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        wasCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        ServiceStateManager.setChargerServiceRunning(true)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIFICATION_ID + 1, createNotification(getServiceName(), getServiceDescription()))

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        registerReceiver(powerReceiver, filter)

        return START_STICKY
    }

    private fun handlePowerChange(isConnected: Boolean) {
        if (wasCharging && !isConnected) {
            startAlarm()
        } else if (!wasCharging && isConnected) {
            stopAlarm()
        }
        wasCharging = isConnected
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            unregisterReceiver(powerReceiver)
        } catch (e: Exception) {
            // Receiver might not be registered
        }
        ServiceStateManager.setChargerServiceRunning(false)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun getServiceName() = "Charger Protection"
    override fun getServiceDescription() = "Monitoring charger connection"
}