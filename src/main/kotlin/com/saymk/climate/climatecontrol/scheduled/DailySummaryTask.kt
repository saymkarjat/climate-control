package com.saymk.climate.climatecontrol.scheduled

import com.saymk.climate.climatecontrol.event.NotificationCreatedEvent
import com.saymk.climate.climatecontrol.service.ClimateNotificationService
import com.saymk.climate.climatecontrol.service.DailySummaryService
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate

@Component
@ConditionalOnProperty(
    value = ["application.daily-summary.enabled"],
    havingValue = "true",
    matchIfMissing = false
)
class DailySummaryTask(
    private val dailySummaryService: DailySummaryService,
    private val climateNotificationService: ClimateNotificationService,
    private val eventPublisher: ApplicationEventPublisher,
    private val transactionTemplate: TransactionTemplate
) {
    companion object {
        private val log = LoggerFactory.getLogger(DailySummaryTask::class.java)
    }

    @Scheduled(cron = "\${application.daily-summary.cron}")
    fun createDailySummary() {
        val reports = dailySummaryService.collectDailyReports()
        if (reports.isEmpty()) return
        val deviceId = reports.first().deviceId

        transactionTemplate.executeWithoutResult {
            val notificationId = climateNotificationService.createDailySummary(reports, deviceId)
            eventPublisher.publishEvent(NotificationCreatedEvent(notificationId))
        }
        log.info("Created daily summary from {} hourly reports", reports.size)
    }
}
