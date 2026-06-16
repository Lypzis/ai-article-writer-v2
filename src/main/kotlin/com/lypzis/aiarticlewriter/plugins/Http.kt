package com.lypzis.aiarticlewriter.plugins

import com.lypzis.aiarticlewriter.config.AppConfig
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.compression.Compression
import io.ktor.server.plugins.cors.routing.CORS
import io.ktor.server.plugins.defaultheaders.DefaultHeaders

fun Application.configureHttp(config: AppConfig) {
    install(DefaultHeaders)
    install(Compression)

    install(CORS) {
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowHeader(HttpHeaders.ContentType)
        allowHeader(HttpHeaders.Authorization)

        if (config.corsAllowedOrigins.isEmpty()) {
            anyHost()
        } else {
            config.corsAllowedOrigins.forEach { origin ->
                allowHost(origin.removePrefix("http://").removePrefix("https://"), schemes = listOf("http", "https"))
            }
        }
    }
}
