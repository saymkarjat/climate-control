package com.saymk.climate.climatecontrol.bot

import com.saymk.climate.climatecontrol.bot.command.BotCommandHandler
import com.saymk.climate.climatecontrol.config.TelegramProperties
import org.springframework.stereotype.Component
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer
import org.telegram.telegrambots.meta.api.objects.Update

@Component
class ClimateBot(
    private val telegramProperties: TelegramProperties,
    private val commandHandler: BotCommandHandler
) : SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {

    override fun getBotToken(): String = telegramProperties.token

    override fun getUpdatesConsumer(): LongPollingUpdateConsumer = this

    override fun consume(update: Update) {
        commandHandler.handle(update)
    }
}
