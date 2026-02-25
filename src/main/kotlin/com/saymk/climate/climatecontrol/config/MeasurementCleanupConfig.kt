package com.saymk.climate.climatecontrol.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "application.measurement-cleanup")
data class MeasurementCleanupConfig(
    val enabled: Boolean = false,
    val cron: String,
    val retentionDays: Int
)
