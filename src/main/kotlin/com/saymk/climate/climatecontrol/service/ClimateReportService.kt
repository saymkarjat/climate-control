package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.config.ClimateReportConfig
import com.saymk.climate.climatecontrol.dto.AnomalyEvent
import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.dto.MetricReport
import com.saymk.climate.climatecontrol.dto.MetricStats
import com.saymk.climate.climatecontrol.dto.Trend
import com.saymk.climate.climatecontrol.entity.Measurement
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode

@Service
class ClimateReportService(
    private val config: ClimateReportConfig,
    private val measurementService: MeasurementService
) {
    companion object {
        const val METRIC_CO2 = "co2"
        const val METRIC_TEMPERATURE = "temperature"
        const val METRIC_HUMIDITY = "humidity"
    }


    fun createReport(): ClimateReport? {
        val measurements = measurementService.findRecentMeasurements(config.lastHours)
        if (measurements.isEmpty()) return null

        return ClimateReport(
            deviceId = measurements.first().deviceId,
            periodStart = measurements.first().createdDatetime,
            periodEnd = measurements.last().createdDatetime,
            totalReadings = measurements.size,
            co2 = buildMetricReport(measurements) { it.co2Ppm.toBigDecimal() },
            temperature = buildMetricReport(measurements) { it.temperature },
            humidity = buildMetricReport(measurements) { it.humidity },
            events = detectSignificantChanges(measurements)
        )
    }

    private fun buildMetricReport(
        measurements: List<Measurement>,
        extractValue: (Measurement) -> BigDecimal
    ): MetricReport {
        val values = measurements.map { extractValue(it) }
        return MetricReport(
            stats = MetricStats(
                min = values.min(),
                max = values.max(),
                avg = values.sumOf { it }.divide(
                    values.size.toBigDecimal(), 1, RoundingMode.HALF_UP
                )
            ),
            trend = determineTrend(values)
        )
    }

    private fun determineTrend(values: List<BigDecimal>): Trend {
        val first = values.first()
        val last = values.last()
        val change = last - first
        val threshold = first.abs()
            .multiply(config.trendThresholdPercent.toBigDecimal())
            .divide(BigDecimal(100), 1, RoundingMode.HALF_UP)

        return when {
            first == BigDecimal.ZERO -> Trend.STABLE
            change.abs() < threshold -> Trend.STABLE
            change > BigDecimal.ZERO -> Trend.RISING
            else -> Trend.FALLING
        }
    }

    private fun detectSignificantChanges(
        measurements: List<Measurement>
    ): List<AnomalyEvent> =
        measurements.windowed(size = 2).flatMap { (previousMeasurement, currentMeasurement) ->
            listOfNotNull(
                detectAnomaly(
                    METRIC_CO2,
                    previousMeasurement,
                    currentMeasurement,
                    { it.co2Ppm.toBigDecimal() },
                    config.thresholds.co2Ppm.toBigDecimal()
                ),
                detectAnomaly(
                    METRIC_TEMPERATURE,
                    previousMeasurement,
                    currentMeasurement, { it.temperature },
                    config.thresholds.temperature
                ),
                detectAnomaly(
                    METRIC_HUMIDITY,
                    previousMeasurement,
                    currentMeasurement,
                    { it.humidity },
                    config.thresholds.humidity
                )
            )
        }

    private fun detectAnomaly(
        metricName: String,
        previousMeasurement: Measurement,
        currentMeasurement: Measurement,
        extractValue: (Measurement) -> BigDecimal,
        threshold: BigDecimal
    ): AnomalyEvent? {
        val previousValue = extractValue(previousMeasurement)
        val currentValue = extractValue(currentMeasurement)
        val delta = currentValue - previousValue

        if (delta.abs() < threshold) return null

        return AnomalyEvent(
            metric = metricName,
            startTime = previousMeasurement.createdDatetime,
            endTime = currentMeasurement.createdDatetime,
            startValue = previousValue,
            endValue = currentValue,
            delta = delta
        )
    }
}