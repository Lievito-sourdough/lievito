package com.lievito.app.core.domain.model

sealed class TemperatureResult {
    data class Success(val temperature: Float) : TemperatureResult()
    data class Battery(val temperature: Float) : TemperatureResult()
    object Cancelled : TemperatureResult()
    data class Error(val message: String) : TemperatureResult()
    object SensorNotAvailable : TemperatureResult()
}
