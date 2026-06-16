package com.lypzis.aiarticlewriter.features.articles

import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.experimental.newSuspendedTransaction
import java.time.OffsetDateTime

data class Article(
    val id: Long,
    val title: String,
    val body: String,
    val description: String,
    val createdAt: OffsetDateTime,
    val tags: List<String>,
    val link: String?,
)

data class NewArticle(
    val title: String,
    val body: String,
    val description: String,
    val tags: List<String>,
    val link: String? = null,
)

data class PaginatedArticles(
    val articles: List<Article>,
    val totalArticles: Long,
)

interface ArticleRepository {
    suspend fun findPaginated(page: Int, limit: Int): PaginatedArticles

    suspend fun findByTitle(title: String): Article?

    suspend fun create(article: NewArticle): Article

    suspend fun isReady(): Boolean
}

class ExposedArticleRepository(
    private val database: Database,
) : ArticleRepository {
    override suspend fun findPaginated(page: Int, limit: Int): PaginatedArticles =
        dbQuery {
            val offset = ((page - 1) * limit).toLong()
            val total = ArticlesTable.selectAll().count()
            val rows = ArticlesTable
                .selectAll()
                .orderBy(ArticlesTable.createdAt to SortOrder.DESC)
                .limit(limit)
                .offset(offset)
                .toList()

            val articleIds = rows.map { it[ArticlesTable.id] }
            val tagsByArticleId = if (articleIds.isEmpty()) {
                emptyMap()
            } else {
                ArticleTagsTable
                    .selectAll()
                    .where { ArticleTagsTable.articleId.inList(articleIds) }
                    .toList()
                    .groupBy(
                        keySelector = { it[ArticleTagsTable.articleId] },
                        valueTransform = { it[ArticleTagsTable.tag] },
                    )
            }

            PaginatedArticles(
                articles = rows.map { row ->
                    Article(
                        id = row[ArticlesTable.id],
                        title = row[ArticlesTable.title],
                        body = row[ArticlesTable.body],
                        description = row[ArticlesTable.description],
                        createdAt = row[ArticlesTable.createdAt],
                        tags = tagsByArticleId[row[ArticlesTable.id]].orEmpty(),
                        link = row[ArticlesTable.link],
                    )
                },
                totalArticles = total,
            )
        }

    override suspend fun findByTitle(title: String): Article? =
        dbQuery {
            val row = ArticlesTable
                .selectAll()
                .where { ArticlesTable.title eq title.trim() }
                .limit(1)
                .singleOrNull()
                ?: return@dbQuery null

            val id = row[ArticlesTable.id]
            val tags = ArticleTagsTable
                .selectAll()
                .where { ArticleTagsTable.articleId eq id }
                .map { it[ArticleTagsTable.tag] }

            Article(
                id = id,
                title = row[ArticlesTable.title],
                body = row[ArticlesTable.body],
                description = row[ArticlesTable.description],
                createdAt = row[ArticlesTable.createdAt],
                tags = tags,
                link = row[ArticlesTable.link],
            )
        }

    override suspend fun create(article: NewArticle): Article =
        dbQuery {
            val now = OffsetDateTime.now()
            val id = ArticlesTable.insert {
                it[title] = article.title
                it[body] = article.body
                it[description] = article.description
                it[createdAt] = now
                it[link] = article.link
            }[ArticlesTable.id]

            article.tags
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinctBy { it.lowercase() }
                .forEach { tag ->
                    ArticleTagsTable.insert {
                        it[articleId] = id
                        it[ArticleTagsTable.tag] = tag
                    }
                }

            Article(
                id = id,
                title = article.title,
                body = article.body,
                description = article.description,
                createdAt = now,
                tags = article.tags,
                link = article.link,
            )
        }

    override suspend fun isReady(): Boolean =
        runCatching {
            dbQuery {
                ArticlesTable.selectAll().limit(1).toList()
                true
            }
        }.getOrDefault(false)

    private suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(db = database) {
            block()
        }
}
