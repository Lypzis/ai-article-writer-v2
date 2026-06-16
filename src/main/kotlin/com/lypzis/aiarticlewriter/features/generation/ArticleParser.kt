package com.lypzis.aiarticlewriter.features.generation

import com.lypzis.aiarticlewriter.features.articles.NewArticle

object ArticleParser {
    fun parse(lines: List<String>): NewArticle {
        val normalized = lines.map { it.trimEnd() }
        val firstContentLine = normalized.firstOrNull { it.isNotBlank() }
            ?: throw IllegalArgumentException("Generated article did not include a title")

        val title = firstContentLine
            .removePrefix("Title:")
            .trim()
            .ifBlank { throw IllegalArgumentException("Generated article title was blank") }

        val tagsLineIndex = normalized.indexOfLast { it.trimStart().startsWith("Tags:", ignoreCase = true) }
        val tags = if (tagsLineIndex >= 0) {
            normalized[tagsLineIndex]
                .substringAfter(":", missingDelimiterValue = "")
                .split(",")
                .map { it.trim().trimEnd('.') }
                .filter { it.isNotEmpty() }
        } else {
            emptyList()
        }

        val bodyLines = normalized
            .drop(1)
            .let { if (tagsLineIndex > 0) normalized.subList(1, tagsLineIndex) else it }
            .dropWhile { it.isBlank() }

        val body = bodyLines
            .joinToString("\n")
            .trim()
            .ifBlank { throw IllegalArgumentException("Generated article body was blank") }

        val description = bodyLines
            .firstOrNull { line ->
                val trimmed = line.trim()
                trimmed.isNotBlank() && !trimmed.endsWith(":") && trimmed.length > 40
            }
            ?.trim()
            ?: body.take(240)

        return NewArticle(
            title = title,
            body = body,
            description = description,
            tags = tags,
        )
    }

    fun parse(content: String): NewArticle =
        parse(content.lines())
}

