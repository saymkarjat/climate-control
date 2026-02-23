package com.saymk.climate.climatecontrol.controller

import com.saymk.climate.climatecontrol.dto.request.MeasurementRequest
import com.saymk.climate.climatecontrol.service.MeasurementService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/measurements")
class MeasurementController(
    private val measurementService: MeasurementService
) {
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: MeasurementRequest) {
        measurementService.save(request)
    }
}
