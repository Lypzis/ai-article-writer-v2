package com.lypzis.aiarticlewriter.features.generation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleParserTest {
    @Test
    fun `parses legacy generated article format`() {
        val article = ArticleParser.parse(
            listOf(
                "Title: Mastering Kotlin for Backend Development",
                "",
                "Introduction:",
                "Kotlin is a modern language for backend services with strong type safety and concise syntax.",
                "",
                "Main Content:",
                "Ktor is a lightweight framework for building APIs.",
                "",
                "Tags: Kotlin, Ktor, Backend.",
            ),
        )

        assertEquals("Mastering Kotlin for Backend Development", article.title)
        assertTrue(article.body.contains("Ktor is a lightweight framework"))
        assertEquals("Kotlin is a modern language for backend services with strong type safety and concise syntax.", article.description)
        assertEquals(listOf("Kotlin", "Ktor", "Backend"), article.tags)
    }
}

