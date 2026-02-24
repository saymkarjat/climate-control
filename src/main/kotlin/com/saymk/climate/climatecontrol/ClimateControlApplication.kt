package com.saymk.climate.climatecontrol

import com.saymk.climate.climatecontrol.client.AiClient
import com.saymk.climate.climatecontrol.service.PromptService
import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.dto.MetricReport
import com.saymk.climate.climatecontrol.dto.MetricStats
import com.saymk.climate.climatecontrol.dto.Trend
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.annotation.EnableScheduling
import java.math.BigDecimal
import java.time.ZonedDateTime

@SpringBootApplication
@ConfigurationPropertiesScan
@EnableAsync
@EnableScheduling
class ClimateControlApplication {

    @Bean
    fun testAi(aiClient: AiClient, promptService: PromptService) = CommandLineRunner {
        val report = ClimateReport(
            deviceId = "test",
            periodStart = ZonedDateTime.now().minusHours(1),
            periodEnd = ZonedDateTime.now(),
            totalReadings = 6,
            co2 = MetricReport(MetricStats(BigDecimal(420), BigDecimal(580), BigDecimal("490.5")), Trend.RISING),
            temperature = MetricReport(MetricStats(BigDecimal("22.1"), BigDecimal("23.5"), BigDecimal("22.8")), Trend.STABLE),
            humidity = MetricReport(MetricStats(BigDecimal("45.0"), BigDecimal("52.0"), BigDecimal("48.5")), Trend.STABLE),
            events = emptyList()
        )
        val prompt = promptService.buildPrompt(report)
        println(prompt)
        println(aiClient.ask(prompt))
    }
}

fun main(args: Array<String>) {
    runApplication<ClimateControlApplication>(*args)
}
