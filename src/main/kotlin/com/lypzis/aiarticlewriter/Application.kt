package com.lypzis.aiarticlewriter

import com.lypzis.aiarticlewriter.config.AppConfig
import com.lypzis.aiarticlewriter.database.DatabaseFactory
import com.lypzis.aiarticlewriter.features.articles.ArticleRepository
import com.lypzis.aiarticlewriter.features.articles.ArticleService
import com.lypzis.aiarticlewriter.features.articles.ExposedArticleRepository
import com.lypzis.aiarticlewriter.features.articles.configureArticleRoutes
import com.lypzis.aiarticlewriter.features.generation.ArticleGenerationService
import com.lypzis.aiarticlewriter.features.generation.MockArticleGenerator
import com.lypzis.aiarticlewriter.features.generation.OpenAiArticleGenerator
import com.lypzis.aiarticlewriter.plugins.configureHttp
import com.lypzis.aiarticlewriter.plugins.configureApiDocs
import com.lypzis.aiarticlewriter.plugins.configureMonitoring
import com.lypzis.aiarticlewriter.plugins.configureSerialization
import com.lypzis.aiarticlewriter.plugins.configureStatusPages
import com.lypzis.aiarticlewriter.scheduling.ArticleScheduler
import io.ktor.server.application.Application
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.routing.routing
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

fun main() {
    val config = AppConfig.load()

    embeddedServer(
        factory = Netty,
        host = "0.0.0.0",
        port = config.port,
        module = {
            module(config)
        },
    ).start(wait = true)
}

fun Application.module(config: AppConfig = AppConfig.load()) {
    val database = DatabaseFactory.connect(config.database)
    DatabaseFactory.createSchema(database)

    val repository = ExposedArticleRepository(database)
    val articleService = ArticleService(repository)
    val generator = if (config.generation.useMockData) {
        MockArticleGenerator()
    } else {
        OpenAiArticleGenerator(config.generation.openAi)
    }
    val generationService = ArticleGenerationService(generator, repository)

    configureApp(config, articleService, generationService, repository::isReady)

    if (config.generation.schedulerEnabled) {
        ArticleScheduler(
            generationService = generationService,
            zoneId = config.generation.schedulerZone,
            scope = CoroutineScope(Dispatchers.Default),
        ).start(environment.log)
    }
}

fun Application.configureApp(
    config: AppConfig,
    articleService: ArticleService,
    generationService: ArticleGenerationService,
    readinessCheck: suspend () -> Boolean = { true },
) {
    configureSerialization()
    configureHttp(config)
    configureMonitoring()
    configureStatusPages()

    routing {
        configureApiDocs()
        configureArticleRoutes(articleService, generationService, readinessCheck)
    }
}
