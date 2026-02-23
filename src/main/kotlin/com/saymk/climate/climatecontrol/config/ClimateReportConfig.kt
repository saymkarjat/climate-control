package com.saymk.climate.climatecontrol.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "spring.application.climate-report")
data class ClimateReportConfig(
    val cron: String,
    val lastHours: Int
)
