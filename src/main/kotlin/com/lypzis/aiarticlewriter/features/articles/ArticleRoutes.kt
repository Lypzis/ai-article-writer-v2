package com.lypzis.aiarticlewriter.features.articles

import com.lypzis.aiarticlewriter.features.generation.ArticleGenerationService
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.configureArticleRoutes(
    articleService: ArticleService,
    generationService: ArticleGenerationService,
    readinessCheck: suspend () -> Boolean,
) {
    get("/") {
        call.respond(HealthResponse(success = true, status = "ok"))
    }

    get("/health") {
        call.respond(HealthResponse(success = true, status = "ok"))
    }

    get("/ready") {
        if (readinessCheck()) {
            call.respond(HealthResponse(success = true, status = "ready"))
        } else {
            call.respond(HttpStatusCode.ServiceUnavailable, HealthResponse(success = false, status = "not_ready"))
        }
    }

    route("/api/articles") {
        get {
            val page = call.request.queryParameters["page"]?.toIntOrNull()
            val limit = call.request.queryParameters["limit"]?.toIntOrNull()

            call.respond(articleService.getPaginatedArticles(page, limit))
        }

        post("/generate") {
            val result = generationService.generateAndPersistArticle()
            val status = if (result.created) HttpStatusCode.Created else HttpStatusCode.OK
            val message = if (result.created) {
                "Article generated and saved."
            } else {
                "An article with this title already exists."
            }

            call.respond(
                status,
                ArticleGeneratedResponse(
                    success = true,
                    data = result.article.toResponse(),
                    created = result.created,
                    message = message,
                ),
            )
        }
    }
}
