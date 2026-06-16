package com.lypzis.aiarticlewriter.config

import java.nio.file.Files
import java.nio.file.Path
import java.time.ZoneId

data class AppConfig(
    val port: Int,
    val environment: String,
    val corsAllowedOrigins: List<String>,
    val database: DatabaseConfig,
    val generation: GenerationConfig,
) {
    companion object {
        fun load(env: Env = Env.load()): AppConfig {
            val localUrl = env["LOCAL_DATABASE_URL"]
            val databaseUrl = env["DATABASE_URL"] ?: localUrl ?: "jdbc:postgresql://localhost:5432/ai_article_writer"

            return AppConfig(
                port = env.int("PORT", 8080),
                environment = env["KTOR_ENV"] ?: "development",
                corsAllowedOrigins = env.list("CORS_ALLOWED_ORIGINS"),
                database = DatabaseConfig(
                    url = databaseUrl,
                    user = env["DATABASE_USER"] ?: env["POSTGRES_USER"] ?: "ai_article_writer",
                    password = env["DATABASE_PASSWORD"] ?: env["POSTGRES_PASSWORD"] ?: "change-me-local-only",
                    driver = env["DATABASE_DRIVER"] ?: "org.postgresql.Driver",
                    maxPoolSize = env.int("DATABASE_MAX_POOL_SIZE", 10),
                ),
                generation = GenerationConfig(
                    useMockData = env.boolean("USE_MOCK_DATA", true),
                    schedulerEnabled = env.boolean("ENABLE_ARTICLE_SCHEDULER", false),
                    schedulerZone = ZoneId.of(env["ARTICLE_SCHEDULER_TIMEZONE"] ?: "America/New_York"),
                    openAi = OpenAiConfig(
                        endpointUrl = env["OPEN_AI_ENGINE_URL"] ?: "https://api.openai.com/v1/chat/completions",
                        model = env["OPEN_AI_MODEL"].orEmpty(),
                        apiKey = env["OPEN_AI_KEY"].orEmpty(),
                    ),
                ),
            )
        }
    }
}

data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
    val driver: String,
    val maxPoolSize: Int,
)

data class GenerationConfig(
    val useMockData: Boolean,
    val schedulerEnabled: Boolean,
    val schedulerZone: ZoneId,
    val openAi: OpenAiConfig,
)

data class OpenAiConfig(
    val endpointUrl: String,
    val model: String,
    val apiKey: String,
)

class Env private constructor(
    private val values: Map<String, String>,
) {
    operator fun get(key: String): String? = values[key]?.takeIf { it.isNotBlank() }

    fun int(key: String, default: Int): Int = get(key)?.toIntOrNull() ?: default

    fun boolean(key: String, default: Boolean): Boolean =
        get(key)?.equals("true", ignoreCase = true) ?: default

    fun list(key: String): List<String> =
        get(key)
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty()

    companion object {
        fun load(path: Path = Path.of(".env")): Env {
            val fileValues = if (Files.exists(path)) {
                Files.readAllLines(path)
                    .asSequence()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() && !it.startsWith("#") && it.contains("=") }
                    .map {
                        val key = it.substringBefore("=").trim()
                        val value = it.substringAfter("=").trim().trim('"')
                        key to value
                    }
                    .toMap()
            } else {
                emptyMap()
            }

            return Env(fileValues + System.getenv())
        }
    }
}

