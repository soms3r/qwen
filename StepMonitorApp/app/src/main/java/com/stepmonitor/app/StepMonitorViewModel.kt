package com.stepmonitor.app

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class StepMonitorViewModel : Application(), SensorEventListener {

    private val _currentSteps = MutableLiveData<Int>()
    val currentSteps: LiveData<Int> = _currentSteps

    private var stepGoal = 10000
    private var initialOffset = 0
    private var sensorRegistered = false

    private lateinit var sensorManager: SensorManager
    private var stepCounterSensor: Sensor? = null
    private var stepDetectorSensor: Sensor? = null

    fun setStepGoal(goal: Int) {
        stepGoal = goal
    }

    fun getStepGoal(): Int = stepGoal

    fun resetSteps() {
        _currentSteps.postValue(0)
        unregisterSensors()
    }

    fun refreshStepCount(context: Context) {
        initializeSensors(context)
    }

    private fun initializeSensors(context: Context) {
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        stepDetectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR)

        if (stepCounterSensor != null) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_UI)
            sensorRegistered = true
        } else {
            // Fallback: no step counter sensor available
            _currentSteps.postValue(0)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_STEP_COUNTER -> {
                // STEP_COUNTER returns total steps since boot
                // We need to calculate steps for today's session
                val totalSteps = event.values[0].toInt()
                
                if (initialOffset == 0) {
                    // First reading - set as baseline
                    initialOffset = totalSteps
                    _currentSteps.postValue(0)
                } else {
                    // Calculate steps since monitoring started
                    val sessionSteps = totalSteps - initialOffset
                    _currentSteps.postValue(maxOf(0, sessionSteps))
                }
            }
            
            Sensor.TYPE_STEP_DETECTOR -> {
                // STEP_DETECTOR triggers on each step (value = 1.0 when step detected)
                if (event.values[0] == 1.0f) {
                    val current = _currentSteps.value ?: 0
                    _currentSteps.postValue(current + 1)
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not needed for this implementation
    }

    private fun unregisterSensors() {
        if (sensorRegistered) {
            sensorManager.unregisterListener(this)
            sensorRegistered = false
            initialOffset = 0
        }
    }

    override fun onTerminate() {
        super.onTerminate()
        unregisterSensors()
    }
}
