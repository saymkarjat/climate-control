package com.saymk.climate.climatecontrol.bot.command

import org.telegram.telegrambots.meta.api.objects.Update

interface BotCommand {
    fun canHandle(update: Update): Boolean
    fun handle(update: Update)
}
