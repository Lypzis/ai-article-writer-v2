package com.lypzis.aiarticlewriter.features.generation

import com.lypzis.aiarticlewriter.config.OpenAiConfig
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class OpenAiArticleGenerator(
    private val config: OpenAiConfig,
    private val client: HttpClient = defaultClient(),
) : ArticleGenerator {
    override suspend fun generateArticle(): com.lypzis.aiarticlewriter.features.articles.NewArticle {
        require(config.apiKey.isNotBlank()) { "OPEN_AI_KEY is required when USE_MOCK_DATA=false" }
        require(config.model.isNotBlank()) { "OPEN_AI_MODEL is required when USE_MOCK_DATA=false" }

        val response = client.post(config.endpointUrl) {
            bearerAuth(config.apiKey)
            contentType(ContentType.Application.Json)
            setBody(
                ChatCompletionRequest(
                    model = config.model,
                    messages = listOf(
                        ChatMessage(
                            role = "system",
                            content = "You are an expert writer on programming topics.",
                        ),
                        ChatMessage(
                            role = "user",
                            content = """
                                Generate a unique and detailed programming article on JavaScript.
                                Include a title, an introduction, main content with explanations and examples,
                                a conclusion, and a final Tags line with comma-separated tags.
                            """.trimIndent(),
                        ),
                    ),
                    maxTokens = 1500,
                    n = 1,
                ),
            )
        }.body<ChatCompletionResponse>()

        val content = response.choices.firstOrNull()?.message?.content
            ?: throw IllegalStateException("OpenAI response did not include article content")

        return ArticleParser.parse(content)
    }

    companion object {
        private fun defaultClient() =
            HttpClient(CIO) {
                install(ContentNegotiation) {
                    json(
                        Json {
                            ignoreUnknownKeys = true
                            explicitNulls = false
                        },
                    )
                }
            }
    }
}

@Serializable
private data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    @SerialName("max_tokens")
    val maxTokens: Int,
    val n: Int,
)

@Serializable
private data class ChatMessage(
    val role: String,
    val content: String,
)

@Serializable
private data class ChatCompletionResponse(
    val choices: List<ChatCompletionChoice> = emptyList(),
)

@Serializable
private data class ChatCompletionChoice(
    val message: ChatMessage,
)

