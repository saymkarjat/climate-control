package com.saymk.climate.climatecontrol.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "application.daily-summary")
data class DailySummaryConfig(
    val enabled: Boolean = false,
    val cron: String,
    val startHour: Int,
    val endHour: Int
)
