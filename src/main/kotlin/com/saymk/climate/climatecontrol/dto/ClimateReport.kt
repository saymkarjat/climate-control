package com.saymk.climate.climatecontrol.dto

import java.math.BigDecimal
import java.time.ZonedDateTime

data class ClimateReport(
    val deviceId: String,
    val periodStart: ZonedDateTime,
    val periodEnd: ZonedDateTime,
    val totalReadings: Int,
    val co2: MetricReport,
    val temperature: MetricReport,
    val humidity: MetricReport,
    val events: List<AnomalyEvent>
)

data class AnomalyEvent(
    val metric: String,
    val startTime: ZonedDateTime,
    val endTime: ZonedDateTime,
    val startValue: BigDecimal,
    val endValue: BigDecimal,
    val delta: BigDecimal
)

data class MetricReport(
    val stats: MetricStats,
    val trend: Trend
)

data class MetricStats(
    val min: BigDecimal,
    val max: BigDecimal,
    val avg: BigDecimal
)

enum class Trend {
    RISING,
    FALLING,
    STABLE
}