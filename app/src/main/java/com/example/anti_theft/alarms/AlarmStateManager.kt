package com.example.anti_theft.alarms

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */
object AlarmStateManager {
    private var isPlaying = false

    fun setAlarmPlaying(playing: Boolean) {
        isPlaying = playing
    }

    fun isAlarmPlaying(): Boolean = isPlaying
}