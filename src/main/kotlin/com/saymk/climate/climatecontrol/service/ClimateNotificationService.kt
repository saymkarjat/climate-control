package com.saymk.climate.climatecontrol.service

import com.saymk.climate.climatecontrol.dto.ClimateReport
import com.saymk.climate.climatecontrol.entity.ClimateNotification
import com.saymk.climate.climatecontrol.entity.ClimateNotificationStatus
import com.saymk.climate.climatecontrol.repository.ClimateNotificationRepository
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Slice
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import tools.jackson.databind.ObjectMapper

@Service
class ClimateNotificationService(
    private val climateNotificationRepository: ClimateNotificationRepository,
    private val objectMapper: ObjectMapper
) {
    @Transactional
    fun create(report: ClimateReport): Int {
        val notification = ClimateNotification(
            deviceId = report.deviceId,
            reportData = objectMapper.writeValueAsString(report)
        )
        climateNotificationRepository.save(notification)
        return notification.id
    }

    @Transactional
    fun handleAiResponse(notificationId: Int, aiResponse: String) {
        val notification = findById(notificationId)
        notification.markAiProcessed(aiResponse)
        climateNotificationRepository.save(notification)
    }

    @Transactional
    fun handleDelivery(notificationId: Int) {
        val notification = findById(notificationId)
        notification.markDelivered()
        climateNotificationRepository.save(notification)
    }

    fun findById(id: Int): ClimateNotification =
        climateNotificationRepository.findById(id)
            .orElseThrow { NoSuchElementException("Notification $id not found") }

    fun findByStatus(
        status: ClimateNotificationStatus,
        pageable: Pageable
    ): Slice<ClimateNotification> =
        climateNotificationRepository.findByStatus(status, pageable)
}