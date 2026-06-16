package com.lypzis.aiarticlewriter.features.articles

import com.lypzis.aiarticlewriter.configureApp
import com.lypzis.aiarticlewriter.config.AppConfig
import com.lypzis.aiarticlewriter.config.DatabaseConfig
import com.lypzis.aiarticlewriter.config.GenerationConfig
import com.lypzis.aiarticlewriter.config.OpenAiConfig
import com.lypzis.aiarticlewriter.features.generation.ArticleGenerationService
import com.lypzis.aiarticlewriter.features.generation.ArticleGenerator
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import java.time.OffsetDateTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleRoutesTest {
    @Test
    fun `GET api articles returns legacy pagination envelope`() = testApplication {
        val repository = InMemoryArticleRepository(
            listOf(
                article(id = 1, title = "One"),
                article(id = 2, title = "Two"),
            ),
        )

        application {
            configureApp(
                config = testConfig(),
                articleService = ArticleService(repository),
                generationService = ArticleGenerationService(FakeGenerator(), repository),
            )
        }

        val client = createClient {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val response = client.get("/api/articles?page=1&limit=1")
        assertEquals(HttpStatusCode.OK, response.status)

        val body = response.body<PaginatedArticlesResponse>()
        assertTrue(body.success)
        assertEquals(1, body.data.size)
        assertEquals("One", body.data.first().title)
        assertEquals(1, body.pagination.page)
        assertEquals(1, body.pagination.limit)
        assertEquals(2, body.pagination.totalPages)
        assertEquals(2, body.pagination.totalArticles)
    }

    @Test
    fun `POST generate persists generated article`() = testApplication {
        val repository = InMemoryArticleRepository(emptyList())

        application {
            configureApp(
                config = testConfig(),
                articleService = ArticleService(repository),
                generationService = ArticleGenerationService(FakeGenerator(), repository),
            )
        }

        val client = createClient {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val response = client.post("/api/articles/generate")
        assertEquals(HttpStatusCode.Created, response.status)

        val body = response.body<ArticleGeneratedResponse>()
        assertTrue(body.success)
        assertTrue(body.created)
        assertEquals("Generated Kotlin Article", body.data.title)
        assertEquals(listOf("Kotlin", "Ktor"), body.data.tags)
    }

    @Test
    fun `POST generate returns existing article when generated title already exists`() = testApplication {
        val repository = InMemoryArticleRepository(emptyList())

        application {
            configureApp(
                config = testConfig(),
                articleService = ArticleService(repository),
                generationService = ArticleGenerationService(FakeGenerator(), repository),
            )
        }

        val client = createClient {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
        }

        val firstResponse = client.post("/api/articles/generate")
        assertEquals(HttpStatusCode.Created, firstResponse.status)

        val secondResponse = client.post("/api/articles/generate")
        assertEquals(HttpStatusCode.OK, secondResponse.status)

        val secondBody = secondResponse.body<ArticleGeneratedResponse>()
        assertTrue(secondBody.success)
        assertEquals(false, secondBody.created)
        assertEquals("Generated Kotlin Article", secondBody.data.title)
        assertEquals(1, repository.size)
    }
}

private class InMemoryArticleRepository(
    articles: List<Article>,
) : ArticleRepository {
    private val stored = articles.toMutableList()

    override suspend fun findPaginated(page: Int, limit: Int): PaginatedArticles {
        val start = ((page - 1) * limit).coerceAtLeast(0)
        return PaginatedArticles(
            articles = stored.drop(start).take(limit),
            totalArticles = stored.size.toLong(),
        )
    }

    override suspend fun findByTitle(title: String): Article? =
        stored.firstOrNull { it.title == title.trim() }

    override suspend fun create(article: NewArticle): Article {
        val saved = Article(
            id = (stored.maxOfOrNull { it.id } ?: 0L) + 1L,
            title = article.title,
            body = article.body,
            description = article.description,
            createdAt = OffsetDateTime.parse("2026-06-16T10:00:00Z"),
            tags = article.tags,
            link = article.link,
        )
        stored.add(saved)
        return saved
    }

    override suspend fun isReady(): Boolean = true

    val size: Int
        get() = stored.size
}

private class FakeGenerator : ArticleGenerator {
    override suspend fun generateArticle(): NewArticle =
        NewArticle(
            title = "Generated Kotlin Article",
            body = "Ktor makes HTTP services pleasant to build.",
            description = "A compact generated article for tests.",
            tags = listOf("Kotlin", "Ktor"),
        )
}

private fun article(id: Long, title: String) =
    Article(
        id = id,
        title = title,
        body = "Body $id",
        description = "Description $id",
        createdAt = OffsetDateTime.parse("2026-06-16T10:00:00Z").plusMinutes(id),
        tags = listOf("Kotlin"),
        link = null,
    )

private fun testConfig() =
    AppConfig(
        port = 8080,
        environment = "test",
        corsAllowedOrigins = emptyList(),
        database = DatabaseConfig(
            url = "jdbc:postgresql://localhost:5432/test",
            user = "test",
            password = "test",
            driver = "org.postgresql.Driver",
            maxPoolSize = 2,
        ),
        generation = GenerationConfig(
            useMockData = true,
            schedulerEnabled = false,
            schedulerZone = ZoneId.of("America/New_York"),
            openAi = OpenAiConfig(
                endpointUrl = "https://api.openai.com/v1/chat/completions",
                model = "",
                apiKey = "",
            ),
        ),
    )
