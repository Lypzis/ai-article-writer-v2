package com.lypzis.aiarticlewriter.features.articles

import kotlinx.serialization.Serializable

@Serializable
data class ArticleResponse(
    val id: Long,
    val title: String,
    val body: String,
    val description: String,
    val createdAt: String,
    val tags: List<String>,
    val link: String?,
)

@Serializable
data class PaginationResponse(
    val page: Int,
    val limit: Int,
    val totalPages: Int,
    val totalArticles: Long,
)

@Serializable
data class PaginatedArticlesResponse(
    val success: Boolean,
    val data: List<ArticleResponse>,
    val pagination: PaginationResponse,
)

@Serializable
data class ArticleGeneratedResponse(
    val success: Boolean,
    val data: ArticleResponse,
    val created: Boolean,
    val message: String,
)

@Serializable
data class HealthResponse(
    val success: Boolean,
    val status: String,
)

@Serializable
data class ErrorResponse(
    val success: Boolean,
    val message: String,
)
