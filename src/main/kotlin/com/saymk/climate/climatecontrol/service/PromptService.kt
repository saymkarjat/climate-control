package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.dto.AnomalyEvent
import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.dto.MetricReport
import com.saymk.climate.climatecontrol.dto.Trend
import com.saymk.climate.climatecontrol.entity.ClimateNotification
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.math.BigDecimal
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Service
class PromptService(
    private val objectMapper: ObjectMapper
) {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        .withZone(ZoneId.systemDefault())

    fun buildPrompt(notification: ClimateNotification): String {
        val report = objectMapper.readValue(notification.reportData, ClimateReport::class.java)
        return buildPrompt(report)
    }

    fun buildPrompt(report: ClimateReport): String = buildString {
        appendLine("You are an indoor climate expert.")
        appendLine("Analyze the sensor data below and provide a brief assessment with actionable recommendations.")
        appendLine()
        appendLine("Device: ${report.deviceId}")
        appendLine("Period: ${report.periodStart.format(timeFormatter)} — ${report.periodEnd.format(timeFormatter)}")
        appendLine("Total readings: ${report.totalReadings}")
        appendLine()
        appendLine("== CO2 (ppm) ==")
        appendMetricReport(report.co2)
        appendLine()
        appendLine("== Temperature (C) ==")
        appendMetricReport(report.temperature)
        appendLine()
        appendLine("== Humidity (%) ==")
        appendMetricReport(report.humidity)

        if (report.events.isNotEmpty()) {
            appendLine()
            appendLine("== Anomalies ==")
            report.events.forEach { appendAnomalyEvent(it) }
        }

        appendLine()
        appendLine("Respond in Russian. Be concise — 2-4 sentences max.")
        appendLine("Format using Telegram HTML only: <b> for bold. Do not use Markdown (no #, *, ` symbols).")
    }

    private fun StringBuilder.appendMetricReport(metric: MetricReport) {
        appendLine("  Min: ${metric.stats.min}, Max: ${metric.stats.max}, Avg: ${metric.stats.avg}")
        appendLine("  Trend: ${formatTrend(metric.trend)}")
    }

    private fun StringBuilder.appendAnomalyEvent(event: AnomalyEvent) {
        val direction = if (event.delta > BigDecimal.ZERO) "+" else ""
        appendLine("  ${event.metric}: ${event.startValue} -> ${event.endValue} (${direction}${event.delta}) " +
                "at ${event.startTime.format(timeFormatter)}—${event.endTime.format(timeFormatter)}")
    }

    private fun formatTrend(trend: Trend): String = when (trend) {
        Trend.RISING -> "rising"
        Trend.FALLING -> "falling"
        Trend.STABLE -> "stable"
    }
}
