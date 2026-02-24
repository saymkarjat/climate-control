package com.saymk.climate.climatecontrol.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.math.BigDecimal

@ConfigurationProperties(prefix = "application.climate-report")
data class ClimateReportConfig(
    val enabled : Boolean = false,
    val cron: String,
    val lastHours: Int,
    val thresholds: Thresholds,
    val trendThresholdPercent: Int
)

data class Thresholds(
    val co2Ppm: Int,
    val temperature: BigDecimal,
    val humidity: BigDecimal
)
