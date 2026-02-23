package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.dto.MeasurementRequest
import com.saymk.climate.climatecontrol.entity.Measurement
import com.saymk.climate.climatecontrol.repository.MeasurementRepository
import org.springframework.stereotype.Service

@Service
class MeasurementService(
    private val measurementRepository: MeasurementRepository
) {
    fun save(request: MeasurementRequest): Measurement {
        val measurement = Measurement(
            deviceId = request.deviceId,
            co2Ppm = request.co2Ppm,
            temperature = request.temperatureC,
            humidity = request.humidityPercent
        )
        return measurementRepository.save(measurement)
    }
}
