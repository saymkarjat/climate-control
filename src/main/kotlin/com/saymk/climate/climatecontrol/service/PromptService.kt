package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.dto.AnomalyEvent
import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.dto.MetricReport
import com.saymk.climate.climatecontrol.dto.Trend
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Service
class PromptService {
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        .withZone(ZoneId.systemDefault())

    fun buildHourlyPrompt(report: ClimateReport): String = buildString {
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

    fun buildDailySummaryPrompt(reports: List<ClimateReport>): String = buildString {
        appendLine("You are an indoor climate expert.")
        appendLine("Below is hourly sensor data for the entire day. Provide a comprehensive daily summary:")
        appendLine("- Overall air quality assessment")
        appendLine("- Key patterns and trends throughout the day")
        appendLine("- Notable anomalies and their likely causes")
        appendLine("- Actionable recommendations for tomorrow")
        appendLine()

        reports.sortedBy { it.periodStart }.forEachIndexed { index, report ->
            appendLine("== Hour ${index + 1}: ${report.periodStart.format(timeFormatter)} — ${report.periodEnd.format(timeFormatter)} ==")
            appendLine("  CO2 (ppm)     — Min: ${report.co2.stats.min}, Max: ${report.co2.stats.max}, Avg: ${report.co2.stats.avg}, Trend: ${formatTrend(report.co2.trend)}")
            appendLine("  Temperature (C) — Min: ${report.temperature.stats.min}, Max: ${report.temperature.stats.max}, Avg: ${report.temperature.stats.avg}, Trend: ${formatTrend(report.temperature.trend)}")
            appendLine("  Humidity (%)   — Min: ${report.humidity.stats.min}, Max: ${report.humidity.stats.max}, Avg: ${report.humidity.stats.avg}, Trend: ${formatTrend(report.humidity.trend)}")
            if (report.events.isNotEmpty()) {
                report.events.forEach { appendAnomalyEvent(it) }
            }
            appendLine()
        }

        appendLine("Respond in Russian. 5-8 sentences.")
        appendLine("Format using Telegram HTML only: <b> for bold. Do not use Markdown (no #, *, ` symbols).")
    }
}
