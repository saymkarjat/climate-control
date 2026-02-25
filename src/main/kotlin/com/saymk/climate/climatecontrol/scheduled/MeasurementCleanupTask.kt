package com.saymk.climate.climatecontrol.scheduled

import com.saymk.climate.climatecontrol.config.MeasurementCleanupConfig
import com.saymk.climate.climatecontrol.repository.MeasurementRepository
import com.saymk.climate.climatecontrol.util.ZonedDateTimeProvider
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate

@Component
@ConditionalOnProperty(
    value = ["application.measurement-cleanup.enabled"],
    havingValue = "true",
    matchIfMissing = false
)
class MeasurementCleanupTask(
    private val measurementRepository: MeasurementRepository,
    private val config: MeasurementCleanupConfig,
    private val zonedDateTimeProvider: ZonedDateTimeProvider,
    private val transactionTemplate: TransactionTemplate
) {
    companion object {
        private val log = LoggerFactory.getLogger(MeasurementCleanupTask::class.java)
    }

    @Scheduled(cron = "\${application.measurement-cleanup.cron}")
    fun cleanup() {
        val cutoff = zonedDateTimeProvider.now().minusDays(
            config.retentionDays.toLong()
        )
        val deleted = transactionTemplate.execute {
            measurementRepository.deleteByCreatedDatetimeBefore(cutoff)
        }
        log.info("Measurement cleanup: deleted {} records older than {}", deleted, cutoff)
    }
}
