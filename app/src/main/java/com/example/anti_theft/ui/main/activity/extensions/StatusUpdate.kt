package com.example.anti_theft.ui.main.activity.extensions

import androidx.core.content.ContextCompat
import com.example.anti_theft.R
import com.example.anti_theft.statemange.ServiceStateManager
import com.example.anti_theft.ui.main.activity.MainActivity

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 12/08/2025
 */

 fun MainActivity.updateServiceStatus() {

    // Pocket Service
    val pocketRunning = ServiceStateManager.isPocketServiceRunning()
    binding.pocketStatusText.text = getString(
        if (pocketRunning) R.string.status_active else R.string.status_inactive
    )
    binding.pocketStatusText.setTextColor(
        ContextCompat.getColor(this, if (pocketRunning) R.color.colorActive else R.color.colorInactive)
    )
    binding.pocketButton.text = getString(if (pocketRunning) R.string.stop else R.string.start)
    binding.pocketButton.setBackgroundColor(
        ContextCompat.getColor(this, if (pocketRunning) R.color.colorInactive else R.color.colorStart)
    )

    // Charger Service
    val chargerRunning = ServiceStateManager.isChargerServiceRunning()
    binding.chargerStatusText.text = getString(
        if (chargerRunning) R.string.status_active else R.string.status_inactive
    )
    binding.chargerStatusText.setTextColor(
        ContextCompat.getColor(this, if (chargerRunning) R.color.colorActive else R.color.colorInactive)
    )
    binding.chargerButton.text = getString(if (chargerRunning) R.string.stop else R.string.start)
    binding.chargerButton.setBackgroundColor(
        ContextCompat.getColor(this, if (chargerRunning) R.color.colorInactive else R.color.colorStart)
    )

    // Motion Service
    val motionRunning = ServiceStateManager.isMotionServiceRunning()
    binding.motionStatusText.text = getString(
        if (motionRunning) R.string.status_active else R.string.status_inactive
    )
    binding.motionStatusText.setTextColor(
        ContextCompat.getColor(this, if (motionRunning) R.color.colorActive else R.color.colorInactive)
    )
    binding.motionButton.text = getString(if (motionRunning) R.string.stop else R.string.start)
    binding.motionButton.setBackgroundColor(
        ContextCompat.getColor(this, if (motionRunning) R.color.colorInactive else R.color.colorStart)
    )
}