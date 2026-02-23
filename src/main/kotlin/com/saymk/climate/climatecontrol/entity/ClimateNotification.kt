package com.saymk.climate.climatecontrol.entity

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes

@Entity
class ClimateNotification(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override val id: Int = 0,

    val deviceId: String,

    @JdbcTypeCode(SqlTypes.JSON)
    val reportData: String,

    @Enumerated(EnumType.STRING)
    var status: ClimateNotificationStatus = ClimateNotificationStatus.REPORT_CREATED
) : BaseEntity<Int>() {
    var aiResponse: String? = null
}

enum class ClimateNotificationStatus {
    REPORT_CREATED,
    AI_PROCESSED,
    DELIVERED
}