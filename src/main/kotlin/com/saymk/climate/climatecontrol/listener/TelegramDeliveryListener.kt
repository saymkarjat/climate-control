package com.saymk.climate.climatecontrol.listener

import com.saymk.climate.climatecontrol.config.TelegramProperties
import com.saymk.climate.climatecontrol.event.AiProcessingCompletedEvent
import com.saymk.climate.climatecontrol.service.ClimateNotificationService
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.transaction.support.TransactionTemplate
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.generics.TelegramClient

@Component
class TelegramDeliveryListener(
    private val telegramClient: TelegramClient,
    private val telegramProperties: TelegramProperties,
    private val climateNotificationService: ClimateNotificationService,
    private val transactionTemplate: TransactionTemplate
) {
    companion object {
        private val log = LoggerFactory.getLogger(TelegramDeliveryListener::class.java)
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handle(event: AiProcessingCompletedEvent) {
        runCatching {
            val notification = climateNotificationService.findById(
                event.notificationId
            )
            val message = SendMessage.builder()
                .chatId(telegramProperties.chatId)
                .text(notification.aiResponse!!)
                .parseMode("HTML")
                .build()

            telegramClient.execute(message)

            transactionTemplate.executeWithoutResult {
                climateNotificationService.handleDelivery(notification.id)
            }
            log.info("Delivered notification id={} to Telegram", notification.id)
        }.onFailure { ex ->
            log.warn("Failed to deliver notification id={} to Telegram",
                event.notificationId, ex)
        }
    }
}
