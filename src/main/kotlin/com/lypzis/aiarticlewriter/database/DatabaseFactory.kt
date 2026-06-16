package com.lypzis.aiarticlewriter.database

import com.lypzis.aiarticlewriter.config.DatabaseConfig
import com.lypzis.aiarticlewriter.features.articles.ArticleTagsTable
import com.lypzis.aiarticlewriter.features.articles.ArticlesTable
import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

object DatabaseFactory {
    fun connect(config: DatabaseConfig): Database {
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = config.url
            username = config.user
            password = config.password
            driverClassName = config.driver
            maximumPoolSize = config.maxPoolSize
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }

        return Database.connect(HikariDataSource(hikariConfig))
    }

    fun createSchema(database: Database) {
        transaction(database) {
            SchemaUtils.createMissingTablesAndColumns(ArticlesTable, ArticleTagsTable)
        }
    }
}

