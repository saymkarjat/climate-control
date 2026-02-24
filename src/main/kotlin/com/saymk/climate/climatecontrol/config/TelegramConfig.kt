package com.saymk.climate.climatecontrol.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient
import org.telegram.telegrambots.meta.generics.TelegramClient

@ConfigurationProperties(prefix = "application.telegram")
data class TelegramProperties(
    val token: String,
    val chatId: String
)

@Configuration
class TelegramConfig {
    @Bean
    fun telegramClient(properties: TelegramProperties): TelegramClient =
        OkHttpTelegramClient(properties.token)
}