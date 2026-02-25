package com.saymk.climate.climatecontrol.controller

import com.saymk.climate.climatecontrol.service.ReportTriggerService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/reports")
class ReportController(
    private val reportTriggerService: ReportTriggerService
) {
   /* @PostMapping("/hourly")
    fun triggerHourlyReport(): ResponseEntity<Void> {
        reportTriggerService.triggerHourlyReport()
        return ResponseEntity.ok().build()
    }

    @PostMapping("/daily-summary")
    fun triggerDailySummary(): ResponseEntity<Void> {
        reportTriggerService.triggerDailySummary()
        return ResponseEntity.ok().build()
    }*/
}