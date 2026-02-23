package com.saymk.climate.climatecontrol.scheduled

import com.saymk.climate.climatecontrol.service.ClimateReportService
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class ClimateReportTask(
   private val climateReportService: ClimateReportService
) {

    @Scheduled(cron = "\${application.climate-report.cron}")
    fun createReport() {
        climateReportService.createReport()
    }
}
