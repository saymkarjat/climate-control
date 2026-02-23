package com.saymk.climate.climatecontrol.repository

import com.saymk.climate.climatecontrol.entity.Measurement
import org.springframework.data.jpa.repository.JpaRepository

interface MeasurementRepository : JpaRepository<Measurement, Int>
