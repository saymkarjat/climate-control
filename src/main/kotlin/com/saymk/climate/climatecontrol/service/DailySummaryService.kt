package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.config.DailySummaryConfig
import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.util.ZonedDateTimeProvider
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper

@Service
class DailySummaryService(
    private val climateNotificationService: ClimateNotificationService,
    private val objectMapper: ObjectMapper,
    private val zonedDateTimeProvider: ZonedDateTimeProvider,
    private val config: DailySummaryConfig
) {
    fun collectDailyReports(): List<ClimateReport> {
        val now = zonedDateTimeProvider.now()
        val from = now.toLocalDate().atStartOfDay(now.zone).withHour(config.startHour)
        val to = now.toLocalDate().atStartOfDay(now.zone).withHour(config.endHour)

        val notifications = climateNotificationService
            .findDeliveredHourlyReports(from, to)

        if (notifications.isEmpty()) return emptyList()

        return notifications.map {
            objectMapper.readValue(it.reportData, ClimateReport::class.java)
        }
    }
}
