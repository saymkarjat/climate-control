package com.saymk.climate.climatecontrol.repository

import com.saymk.climate.climatecontrol.entity.ClimateNotification
import org.springframework.data.jpa.repository.JpaRepository

interface ClimateNotificationRepository : JpaRepository<ClimateNotification, Int>
