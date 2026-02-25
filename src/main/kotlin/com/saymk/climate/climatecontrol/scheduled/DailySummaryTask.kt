package com.saymk.climate.climatecontrol.scheduled

import com.saymk.climate.climatecontrol.service.ReportTriggerService
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
@ConditionalOnProperty(
    value = ["application.daily-summary.enabled"],
    havingValue = "true",
    matchIfMissing = false
)
class DailySummaryTask(
    private val reportTriggerService: ReportTriggerService
) {
    @Scheduled(cron = "\${application.daily-summary.cron}")
    fun createDailySummary() {
        reportTriggerService.triggerDailySummary()
    }
}