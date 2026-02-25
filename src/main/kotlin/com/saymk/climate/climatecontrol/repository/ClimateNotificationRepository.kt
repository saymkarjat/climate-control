package com.saymk.climate.climatecontrol.repository

import com.saymk.climate.climatecontrol.entity.ClimateNotification
import com.saymk.climate.climatecontrol.entity.ClimateNotificationStatus
import com.saymk.climate.climatecontrol.entity.NotificationType
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Slice
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.ZonedDateTime

interface ClimateNotificationRepository : JpaRepository<ClimateNotification, Int> {

    @Query("from ClimateNotification where status = :status order by id")
    fun findByStatus(
        status: ClimateNotificationStatus,
        pageable: Pageable
    ): Slice<ClimateNotification>

    fun findByStatusAndNotificationTypeAndCreatedDatetimeBetween(
        status: ClimateNotificationStatus,
        notificationType: NotificationType,
        from: ZonedDateTime,
        to: ZonedDateTime
    ): List<ClimateNotification>
}
