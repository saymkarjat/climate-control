package com.saymk.climate.climatecontrol.event

data class NotificationCreatedEvent(val notificationId: Int)

data class AiProcessingCompletedEvent(val notificationId: Int)
