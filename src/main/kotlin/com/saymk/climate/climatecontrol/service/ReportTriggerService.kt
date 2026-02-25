package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.event.NotificationCreatedEvent
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.support.TransactionTemplate

@Service
class ReportTriggerService(
    private val climateReportService: ClimateReportService,
    private val dailySummaryService: DailySummaryService,
    private val climateNotificationService: ClimateNotificationService,
    private val eventPublisher: ApplicationEventPublisher,
    private val transactionTemplate: TransactionTemplate
) {
    fun triggerHourlyReport(): Int? {
        val report = climateReportService.createReport() ?: return null
        return transactionTemplate.execute {
            val id = climateNotificationService.create(report)
            eventPublisher.publishEvent(NotificationCreatedEvent(id))
            id
        }
    }

    fun triggerDailySummary(): Int? {
        val reports = dailySummaryService.collectDailyReports()
        if (reports.isEmpty()) return null
        val deviceId = reports.first().deviceId
        return transactionTemplate.execute {
            val id = climateNotificationService.createDailySummary(reports, deviceId)
            eventPublisher.publishEvent(NotificationCreatedEvent(id))
            id
        }
    }
}