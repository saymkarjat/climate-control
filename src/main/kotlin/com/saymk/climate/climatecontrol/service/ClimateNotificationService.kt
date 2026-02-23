package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.entity.ClimateNotification
import com.saymk.climate.climatecontrol.repository.ClimateNotificationRepository
import tools.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service

@Service
class ClimateNotificationService(
    private val climateNotificationRepository: ClimateNotificationRepository,
    private val objectMapper: ObjectMapper
) {
    fun create(report: ClimateReport) {
        ClimateNotification(
            deviceId = report.deviceId,
            reportData = objectMapper.writeValueAsString(report)
        ).also {
            climateNotificationRepository.save(it)
        }
    }
}
