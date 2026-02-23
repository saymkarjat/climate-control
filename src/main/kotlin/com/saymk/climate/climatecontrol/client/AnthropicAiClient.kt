package com.saymk.climate.climatecontrol.client

import org.springframework.ai.chat.client.ChatClient
import org.springframework.stereotype.Component

@Component
class AnthropicAiClient(
    chatClientBuilder: ChatClient.Builder
) : AiClient {

    private val chatClient = chatClientBuilder.build()

    override fun ask(prompt: String): String =
        chatClient.prompt(prompt).call().content() ?: error("Empty AI response")
}
