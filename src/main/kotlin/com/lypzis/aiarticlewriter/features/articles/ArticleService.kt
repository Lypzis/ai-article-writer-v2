package com.lypzis.aiarticlewriter.features.articles

import kotlin.math.ceil

class ArticleService(
    private val repository: ArticleRepository,
) {
    suspend fun getPaginatedArticles(page: Int?, limit: Int?): PaginatedArticlesResponse {
        val safePage = page?.takeIf { it > 0 } ?: 1
        val safeLimit = limit?.takeIf { it > 0 }?.coerceAtMost(100) ?: 10

        val result = repository.findPaginated(safePage, safeLimit)
        val totalPages = if (result.totalArticles == 0L) {
            0
        } else {
            ceil(result.totalArticles.toDouble() / safeLimit.toDouble()).toInt()
        }

        return PaginatedArticlesResponse(
            success = true,
            data = result.articles.map { it.toResponse() },
            pagination = PaginationResponse(
                page = safePage,
                limit = safeLimit,
                totalPages = totalPages,
                totalArticles = result.totalArticles,
            ),
        )
    }
}

fun Article.toResponse(): ArticleResponse =
    ArticleResponse(
        id = id,
        title = title,
        body = body,
        description = description,
        createdAt = createdAt.toString(),
        tags = tags,
        link = link,
    )

