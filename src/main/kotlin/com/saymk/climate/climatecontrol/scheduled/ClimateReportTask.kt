package com.saymk.climate.climatecontrol.scheduled

import com.saymk.climate.climatecontrol.service.ClimateNotificationService
import com.saymk.climate.climatecontrol.service.ClimateReportService
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(
    value = ["application.climate-report.enabled"],
    havingValue = "true",
    matchIfMissing = false
)
class ClimateReportTask(
    private val climateReportService: ClimateReportService,
    private val climateNotificationService: ClimateNotificationService
) {

    @Scheduled(cron = "\${application.climate-report.cron}")
    fun createReport() {
        val report = climateReportService.createReport()
        climateNotificationService.create(report)
    }
}
