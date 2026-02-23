package com.saymk.climate.climatecontrol.config

import jakarta.annotation.PostConstruct
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import java.util.TimeZone

@Configuration
class TimezoneConfig(
    @Value("\${settings.timezone}")
    val timezone: String
) {
    @PostConstruct
    fun init() {
        TimeZone.setDefault(TimeZone.getTimeZone(timezone))
    }
}
