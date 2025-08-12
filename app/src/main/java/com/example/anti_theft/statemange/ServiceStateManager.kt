package com.example.anti_theft.statemange

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */

object ServiceStateManager {
    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.getSharedPreferences("service_states", Context.MODE_PRIVATE)
    }

    fun setPocketServiceRunning(running: Boolean) {
        prefs.edit { putBoolean("pocket_service", running) }
    }

    fun setChargerServiceRunning(running: Boolean) {
        prefs.edit { putBoolean("charger_service", running) }
    }

    fun setMotionServiceRunning(running: Boolean) {
        prefs.edit { putBoolean("motion_service", running) }
    }

    fun isPocketServiceRunning() = prefs.getBoolean("pocket_service", false)
    fun isChargerServiceRunning() = prefs.getBoolean("charger_service", false)
    fun isMotionServiceRunning() = prefs.getBoolean("motion_service", false)
}