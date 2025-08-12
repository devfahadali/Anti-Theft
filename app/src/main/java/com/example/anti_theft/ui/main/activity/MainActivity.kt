package com.example.anti_theft.ui.main.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.anti_theft.databinding.ActivityMainBinding
import com.example.anti_theft.services.pocket.PocketRemovalService
import com.example.anti_theft.statemange.ServiceStateManager
import com.example.anti_theft.ui.main.activity.extensions.setupClickListeners
import com.example.anti_theft.ui.main.activity.extensions.updateServiceStatus

/**
 *@Author: Fahad Ali
 *@Email:  dev.fahadshabbir@gmail.com
 *@Date: 11/08/2025
 */
class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())
    private val statusUpdateRunnable = object : Runnable {
        override fun run() {
            updateServiceStatus()
            handler.postDelayed(this, 1000)
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (!allGranted) {
            Toast.makeText(this, "Permissions are required for the app to work properly", Toast.LENGTH_LONG).show()
        }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        requestNecessaryPermissions()
        ServiceStateManager.init(this)
        setupClickListeners()
        handler.post(statusUpdateRunnable)

    }


    private fun requestNecessaryPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissions.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissions.isNotEmpty()) {
            requestPermissionLauncher.launch(permissions.toTypedArray())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(statusUpdateRunnable)
    }

   fun togglePocketService() {
        val intent = Intent(this, PocketRemovalService::class.java)
        if (ServiceStateManager.isPocketServiceRunning()) {
            stopService(intent)
            Toast.makeText(this, "Pocket protection stopped", Toast.LENGTH_SHORT).show()
        } else {
            startForegroundService(intent)
            Toast.makeText(this, "Pocket protection started", Toast.LENGTH_SHORT).show()
        }
    }




}