package com.saymk.climate.climatecontrol.util

import org.springframework.stereotype.Component
import java.time.ZonedDateTime

@Component
class ZonedDateTimeProviderImpl : ZonedDateTimeProvider {
    override fun now(): ZonedDateTime = ZonedDateTime.now()
}
