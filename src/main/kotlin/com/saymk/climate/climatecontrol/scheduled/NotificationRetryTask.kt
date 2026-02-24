package com.saymk.climate.climatecontrol.scheduled

import com.saymk.climate.climatecontrol.entity.ClimateNotificationStatus
import com.saymk.climate.climatecontrol.event.NotificationCreatedEvent
import com.saymk.climate.climatecontrol.service.ClimateNotificationService
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.PageRequest
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate

@Component
@ConditionalOnProperty(
    value = ["application.notification-retry.enabled"],
    havingValue = "true",
    matchIfMissing = false
)
class NotificationRetryTask(
    private val climateNotificationService: ClimateNotificationService,
    private val eventPublisher: ApplicationEventPublisher,
    private val transactionTemplate: TransactionTemplate
) {
    companion object {
        private val log = LoggerFactory.getLogger(NotificationRetryTask::class.java)
        private const val BATCH_SIZE = 20
    }

    @Scheduled(cron = "\${application.notification-retry.cron}")
    fun retryStuckNotifications() {
        val stuck = climateNotificationService.findByStatus(
            ClimateNotificationStatus.REPORT_CREATED,
            PageRequest.of(0, BATCH_SIZE)
        )

        stuck.content.forEach { notification ->
            log.warn("Retrying stuck notification id={}, device={}",
                notification.id, notification.deviceId)
            transactionTemplate.executeWithoutResult {
                eventPublisher.publishEvent(NotificationCreatedEvent(notification.id))
            }
        }
    }
}