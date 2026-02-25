package com.saymk.climate.climatecontrol.bot.command

import com.saymk.climate.climatecontrol.service.ReportTriggerService
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update
import org.telegram.telegrambots.meta.generics.TelegramClient

@Component
class HourlyReportBotCommand(
    private val reportTriggerService: ReportTriggerService,
    private val telegramClient: TelegramClient
) : BotCommand {

    override fun canHandle(update: Update): Boolean =
        update.hasMessage() && update.message.hasText() && update.message.text == "/hour"

    override fun handle(update: Update) {
        val chatId = update.message.chatId.toString()

        val notificationId = reportTriggerService.triggerHourlyReport()
        val text = if (notificationId != null) "Отчёт за час формируется..." else "Нет данных за последний час."

        telegramClient.execute(
            SendMessage.builder().chatId(chatId).text(text).build()
        )
    }
}