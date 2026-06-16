package com.lypzis.aiarticlewriter.plugins

import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respondText
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.plugins.swagger.swaggerUI

fun Route.configureApiDocs() {
    swaggerUI(
        path = "swagger",
        swaggerFile = "openapi/documentation.yaml",
    )

    get("/openapi.yaml") {
        val spec = this::class.java.classLoader
            .getResource("openapi/documentation.yaml")
            ?.readText()

        if (spec == null) {
            call.respondText(
                text = "OpenAPI specification was not found.",
                status = HttpStatusCode.NotFound,
            )
        } else {
            call.respondText(
                text = spec,
                contentType = ContentType.parse("application/yaml"),
            )
        }
    }
}

