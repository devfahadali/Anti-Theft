package com.example.anti_theft.ui.main.activity.extensions

import android.content.Intent
import android.widget.Toast
import com.example.anti_theft.statemange.ServiceStateManager
import com.example.anti_theft.services.chargerremove.ChargerRemovalService
import com.example.anti_theft.services.motion.MotionDetectionService
import com.example.anti_theft.services.pocket.PocketRemovalService
import com.example.anti_theft.ui.main.activity.MainActivity

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 12/08/2025
 */

//fun MainActivity.togglePocketService() {
//    val intent = Intent(this, PocketRemovalService::class.java)
//    if (ServiceStateManager.isPocketServiceRunning()) {
//        stopService(intent)
//        Toast.makeText(this, "Pocket protection stopped", Toast.LENGTH_SHORT).show()
//    } else {
//        startForegroundService(intent)
//        Toast.makeText(this, "Pocket protection started", Toast.LENGTH_SHORT).show()
//    }
//}

fun MainActivity.toggleChargerService() {
    val intent = Intent(this, ChargerRemovalService::class.java)
    if (ServiceStateManager.isChargerServiceRunning()) {
        stopService(intent)
        Toast.makeText(this, "Charger protection stopped", Toast.LENGTH_SHORT).show()
    } else {
        startForegroundService(intent)
        Toast.makeText(this, "Charger protection started", Toast.LENGTH_SHORT).show()
    }
}

fun MainActivity.toggleMotionService() {
    val intent = Intent(this, MotionDetectionService::class.java)
    if (ServiceStateManager.isMotionServiceRunning()) {
        stopService(intent)
        Toast.makeText(this, "Motion protection stopped", Toast.LENGTH_SHORT).show()
    } else {
        startForegroundService(intent)
        Toast.makeText(this, "Motion protection started", Toast.LENGTH_SHORT).show()
    }
}
