package com.saymk.climate.climatecontrol.bot.command

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.Update

@Component
class BotCommandHandler(
    private val commands: Collection<BotCommand>
) {
    companion object {
        private val log = LoggerFactory.getLogger(BotCommandHandler::class.java)
    }

    fun handle(update: Update) {
        for (command in commands) {
            if (command.canHandle(update)) {
                command.handle(update)
                return
            }
        }
        log.debug("No command handler found for update {}", update.updateId)
    }
}
