package com.saymk.climate.climatecontrol.dto

import java.math.BigDecimal

data class MeasurementRequest(
    val deviceId: String,
    val co2Ppm: Int,
    val temperatureC: BigDecimal,
    val humidityPercent: BigDecimal
)
