package com.lypzis.aiarticlewriter.features.generation

import com.lypzis.aiarticlewriter.features.articles.NewArticle
import com.lypzis.aiarticlewriter.features.articles.ArticleRepository

interface ArticleGenerator {
    suspend fun generateArticle(): NewArticle
}

class ArticleGenerationService(
    private val generator: ArticleGenerator,
    private val repository: ArticleRepository,
) {
    suspend fun generateAndPersistArticle(): GeneratedArticleResult {
        val generated = generator.generateArticle()
        val existing = repository.findByTitle(generated.title)

        return if (existing == null) {
            GeneratedArticleResult(
                article = repository.create(generated.copy(title = generated.title.trim())),
                created = true,
            )
        } else {
            GeneratedArticleResult(
                article = existing,
                created = false,
            )
        }
    }
}

data class GeneratedArticleResult(
    val article: com.lypzis.aiarticlewriter.features.articles.Article,
    val created: Boolean,
)
