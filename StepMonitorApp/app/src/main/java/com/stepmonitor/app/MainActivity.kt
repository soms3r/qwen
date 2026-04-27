package com.stepmonitor.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.stepmonitor.app.databinding.ActivityMainBinding
import com.stepmonitor.app.service.StepCounterService

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val stepMonitorViewModel = StepMonitorViewModel()

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val activityRecognitionGranted = permissions[Manifest.permission.ACTIVITY_RECOGNITION] == true
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.POST_NOTIFICATIONS] == true
        } else {
            true
        }

        if (activityRecognitionGranted && notificationGranted) {
            startStepCounterService()
        } else {
            Toast.makeText(this, "Permissions required for step monitoring", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        checkPermissions()
        observeStepCount()
    }

    private fun setupUI() {
        // Set default step goal
        binding.stepGoalInput.setText("10000")

        binding.startMonitoringButton.setOnClickListener {
            val stepGoal = binding.stepGoalInput.text.toString().toIntOrNull() ?: 10000
            stepMonitorViewModel.setStepGoal(stepGoal)
            checkPermissionsAndStart()
        }

        binding.stopMonitoringButton.setOnClickListener {
            stopStepCounterService()
            Toast.makeText(this, "Monitoring stopped", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkPermissions() {
        val permissionsNeeded = mutableListOf<String>()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACTIVITY_RECOGNITION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsNeeded.add(Manifest.permission.ACTIVITY_RECOGNITION)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (permissionsNeeded.isNotEmpty()) {
            permissionLauncher.launch(permissionsNeeded.toTypedArray())
        }
    }

    private fun checkPermissionsAndStart() {
        val hasActivityRecognition = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACTIVITY_RECOGNITION
        ) == PackageManager.PERMISSION_GRANTED

        val hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        if (hasActivityRecognition && hasNotificationPermission) {
            startStepCounterService()
        } else {
            checkPermissions()
        }
    }

    private fun startStepCounterService() {
        val intent = Intent(this, StepCounterService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Toast.makeText(this, "Step monitoring started", Toast.LENGTH_SHORT).show()
    }

    private fun stopStepCounterService() {
        val intent = Intent(this, StepCounterService::class.java)
        stopService(intent)
        stepMonitorViewModel.resetSteps()
    }

    private fun observeStepCount() {
        stepMonitorViewModel.currentSteps.observe(this) { steps ->
            binding.currentStepsText.text = "Steps: $steps"
            
            val goal = stepMonitorViewModel.getStepGoal()
            binding.stepsRemainingText.text = "Remaining: ${maxOf(0, goal - steps)}"
            
            if (steps >= goal) {
                binding.statusText.text = "Status: Goal Achieved! ✓"
            } else {
                binding.statusText.text = "Status: Monitoring..."
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresh step count when returning to app
        stepMonitorViewModel.refreshStepCount(this)
    }
}
