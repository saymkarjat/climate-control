package com.saymk.climate.climatecontrol.repository

import com.saymk.climate.climatecontrol.entity.Measurement
import org.springframework.data.jpa.repository.JpaRepository
import java.time.ZonedDateTime

interface MeasurementRepository : JpaRepository<Measurement, Int> {
    fun findByCreatedDatetimeBetween(
        from: ZonedDateTime, to: ZonedDateTime
    ): List<Measurement>

    fun deleteByCreatedDatetimeBefore(cutoff: ZonedDateTime): Int
}
