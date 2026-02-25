package com.saymk.climate.climatecontrol.listener

import com.saymk.climate.climatecontrol.client.AiClient
import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.entity.ClimateNotification
import com.saymk.climate.climatecontrol.entity.NotificationType
import com.saymk.climate.climatecontrol.event.AiProcessingCompletedEvent
import com.saymk.climate.climatecontrol.event.NotificationCreatedEvent
import com.saymk.climate.climatecontrol.service.ClimateNotificationService
import com.saymk.climate.climatecontrol.service.PromptService
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.transaction.support.TransactionTemplate
import tools.jackson.databind.ObjectMapper

@Component
class AiProcessingListener(
    private val climateNotificationService: ClimateNotificationService,
    private val promptService: PromptService,
    private val aiClient: AiClient,
    private val eventPublisher: ApplicationEventPublisher,
    private val transactionTemplate: TransactionTemplate,
    private val objectMapper: ObjectMapper
) {
    companion object {
        private val log = LoggerFactory.getLogger(AiProcessingListener::class.java)
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handle(event: NotificationCreatedEvent) {
        runCatching {
            val notification = climateNotificationService.findById(
                event.notificationId
            )
            val prompt = buildPrompt(notification)
            val aiResponse = aiClient.ask(prompt)
            transactionTemplate.executeWithoutResult {
                climateNotificationService.handleAiResponse(
                    notification.id, aiResponse
                )
                eventPublisher.publishEvent(
                    AiProcessingCompletedEvent(notification.id)
                )
            }
            log.info("AI processed notification id={}", notification.id)
        }.onFailure { ex ->
            log.warn(
                "Failed AI processing for notification id={}",
                event.notificationId, ex
            )
        }
    }

    private fun buildPrompt(notification: ClimateNotification): String =
        when (notification.notificationType) {
            NotificationType.HOURLY_REPORT -> {
                val report = objectMapper.readValue(
                    notification.reportData,
                    ClimateReport::class.java
                )
                promptService.buildHourlyPrompt(report)
            }
            NotificationType.DAILY_SUMMARY -> {
                val type = objectMapper.typeFactory
                    .constructCollectionType(
                        List::class.java,
                        ClimateReport::class.java
                    )
                val reports = objectMapper.readValue<List<ClimateReport>>(notification.reportData, type)
                promptService.buildDailySummaryPrompt(reports)
            }
        }
}