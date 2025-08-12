package com.example.anti_theft.broadcast

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */

class PowerConnectionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // This receiver is registered in manifest for system-wide power events
        // Individual services handle their own power change logic
    }
}