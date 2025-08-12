package com.example.anti_theft.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.anti_theft.alarms.AlarmStateManager

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */
class ScreenReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_USER_PRESENT -> {
                // User unlocked the phone - stop all alarms
                if (AlarmStateManager.isAlarmPlaying()) {
                    AlarmStateManager.setAlarmPlaying(false)
                }
            }
        }
    }
}