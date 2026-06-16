package com.lypzis.aiarticlewriter.scheduling

import com.lypzis.aiarticlewriter.features.generation.ArticleGenerationService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.slf4j.Logger
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class ArticleScheduler(
    private val generationService: ArticleGenerationService,
    private val zoneId: ZoneId,
    private val scope: CoroutineScope,
) {
    fun start(log: Logger) {
        scope.launch {
            var nextRun = nextMidnight(zoneId)
            while (true) {
                delay(Duration.between(Instant.now(), nextRun.toInstant()).toMillis().coerceAtLeast(0))

                runCatching {
                    val result = generationService.generateAndPersistArticle()
                    if (result.created) {
                        log.info("Scheduled article generated: {}", result.article.title)
                    } else {
                        log.info("Scheduled article skipped because it already exists: {}", result.article.title)
                    }
                }.onFailure { error ->
                    log.error("Scheduled article generation failed", error)
                }

                nextRun = nextRun.plusDays(2)
            }
        }
    }

    private fun nextMidnight(zoneId: ZoneId): ZonedDateTime {
        val now = ZonedDateTime.now(zoneId)
        val todayMidnight = now.toLocalDate().atTime(LocalTime.MIDNIGHT).atZone(zoneId)
        return if (now.isBefore(todayMidnight)) todayMidnight else todayMidnight.plusDays(1)
    }
}
