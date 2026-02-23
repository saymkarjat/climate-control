package com.saymk.climate.climatecontrol.util

import java.time.ZonedDateTime

interface ZonedDateTimeProvider {
    fun now(): ZonedDateTime
}
