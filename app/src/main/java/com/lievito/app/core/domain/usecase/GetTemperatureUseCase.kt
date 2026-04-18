package com.lievito.app.core.domain.usecase

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.util.Log
import com.lievito.app.core.domain.model.TemperatureResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

class GetTemperatureUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke(): Flow<TemperatureResult> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

        val deviceSensors: List<Sensor> = sensorManager.getSensorList(Sensor.TYPE_ALL)
        Log.d("GetTemperatureUseCase", "Device Sensors: $deviceSensors")
        
        // 1. Try Ambient Temperature Sensor
        val ambientSensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_TEMPERATURE)

        if (ambientSensor != null) {
            var lastTemperature: Float? = null
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    if (event != null && event.values.isNotEmpty()) {
                        lastTemperature = event.values[0]
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }

            sensorManager.registerListener(listener, ambientSensor, SensorManager.SENSOR_DELAY_UI)

            val pollingJob = launch {
                while (isActive) {
                    lastTemperature?.let { trySend(TemperatureResult.Success(it)) }
                    delay(1000L)
                }
            }

            awaitClose {
                pollingJob.cancel()
                sensorManager.unregisterListener(listener)
            }
        } else {
            // 2. Fallback to Battery Temperature (Real Hardware on Pixel 8)
            Log.d("GetTemperatureUseCase", "Ambient Temperature Sensor not available, falling back to Battery Temperature")
            val pollingJob = launch {
                while (isActive) {
                    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                    val temp = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1
                    if (temp != -1) {
                        // Battery temp is in tenths of a degree Celsius (e.g., 305 = 30.5°C)
                        trySend(TemperatureResult.Battery(temp / 10f))
                    } else {
                        trySend(TemperatureResult.SensorNotAvailable)
                    }
                    delay(1000L)
                }
            }
            awaitClose { pollingJob.cancel() }
        }
    }
}
