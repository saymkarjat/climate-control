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
    val notificationType: NotificationType = NotificationType.HOURLY_REPORT,

    @Enumerated(EnumType.STRING)
    var status: ClimateNotificationStatus = ClimateNotificationStatus.REPORT_CREATED
) : BaseEntity<Int>() {
    var aiResponse: String? = null

    fun markAiProcessed(response: String) {
        transitionTo(ClimateNotificationStatus.AI_PROCESSED)
        this.aiResponse = response
    }

    fun markDelivered() {
        transitionTo(ClimateNotificationStatus.DELIVERED)
    }

    private fun transitionTo(target: ClimateNotificationStatus) {
        check(target in status.allowedTransitions()) {
            "Cannot transition from $status to $target"
        }
        this.status = target
    }
}

enum class ClimateNotificationStatus {
    REPORT_CREATED,
    AI_PROCESSED,
    DELIVERED;

    fun allowedTransitions(): Set<ClimateNotificationStatus> = when (this) {
        REPORT_CREATED -> setOf(AI_PROCESSED)
        AI_PROCESSED -> setOf(DELIVERED)
        DELIVERED -> emptySet()
    }
}

enum class NotificationType {
    HOURLY_REPORT,
    DAILY_SUMMARY
}