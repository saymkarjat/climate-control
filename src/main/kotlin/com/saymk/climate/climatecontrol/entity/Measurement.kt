package com.saymk.climate.climatecontrol.entity

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import java.math.BigDecimal

@Entity
class Measurement(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    override val id: Int = 0,
    val deviceId: String,
    val co2Ppm: Int,
    val temperature: BigDecimal,
    val humidity: BigDecimal,
) : BaseEntity<Int>()