package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.dto.request.MeasurementRequest
import com.saymk.climate.climatecontrol.entity.Measurement
import com.saymk.climate.climatecontrol.repository.MeasurementRepository
import com.saymk.climate.climatecontrol.util.ZonedDateTimeProvider
import org.springframework.stereotype.Service

@Service
class MeasurementService(
    private val measurementRepository: MeasurementRepository,
    private val zonedDateTimeProvider: ZonedDateTimeProvider
) {
    fun save(request: MeasurementRequest) {
        Measurement(
            deviceId = request.deviceId,
            co2Ppm = request.co2Ppm,
            temperature = request.temperatureC,
            humidity = request.humidityPercent
        ).also {
            measurementRepository.save(it)
        }
    }

    fun findRecentMeasurements(lastHours: Int): List<Measurement> {
        val now = zonedDateTimeProvider.now()
        val from = now.minusHours(lastHours.toLong())
        return measurementRepository.findByCreatedDatetimeBetween(from, now)
            .sortedBy { it.id }
    }
}
