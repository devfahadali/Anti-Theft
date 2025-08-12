package com.example.anti_theft.ui.main.activity.extensions

import com.example.anti_theft.ui.main.activity.MainActivity

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 12/08/2025
 */

fun MainActivity.setupClickListeners(){
    binding.pocketButton.setOnClickListener { togglePocketService() }
    binding.chargerButton.setOnClickListener { toggleChargerService() }
    binding.motionButton.setOnClickListener { toggleMotionService() }
}