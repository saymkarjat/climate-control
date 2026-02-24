package com.saymk.climate.climatecontrol.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "application.notification-retry")
data class NotificationRetryConfig(
    val enabled: Boolean = false,
    val cron: String
)