package com.lypzis.aiarticlewriter.features.articles

import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.timestampWithTimeZone

object ArticlesTable : Table("articles") {
    val id = long("id").autoIncrement()
    val title = text("title")
    val body = text("body")
    val description = text("description")
    val createdAt = timestampWithTimeZone("created_at")
    val link = text("link").nullable()

    override val primaryKey = PrimaryKey(id)

    init {
        uniqueIndex("idx_articles_title_unique", title)
    }
}

object ArticleTagsTable : Table("article_tags") {
    val articleId = long("article_id").references(ArticlesTable.id, onDelete = ReferenceOption.CASCADE)
    val tag = varchar("tag", 120)

    override val primaryKey = PrimaryKey(articleId, tag)
}
