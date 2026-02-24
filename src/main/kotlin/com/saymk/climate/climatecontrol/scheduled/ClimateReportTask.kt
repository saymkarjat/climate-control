package com.saymk.climate.climatecontrol.scheduled

import com.saymk.climate.climatecontrol.event.NotificationCreatedEvent
import com.saymk.climate.climatecontrol.service.ClimateNotificationService
import com.saymk.climate.climatecontrol.service.ClimateReportService
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate

@Component
@ConditionalOnProperty(
    value = ["application.climate-report.enabled"],
    havingValue = "true",
    matchIfMissing = false
)
class ClimateReportTask(
    private val climateReportService: ClimateReportService,
    private val climateNotificationService: ClimateNotificationService,
    private val eventPublisher: ApplicationEventPublisher,
    private val transactionTemplate: TransactionTemplate
) {

    @Scheduled(cron = "\${application.climate-report.cron}")
    fun createReport() {
        val report = climateReportService.createReport() ?: return
        transactionTemplate.executeWithoutResult {
            val notificationId = climateNotificationService.create(report)
            eventPublisher.publishEvent(NotificationCreatedEvent(notificationId))
        }
    }
}