package com.example.utils.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import org.jetbrains.exposed.sql.Database

object DatabaseConfig {

    private fun env(key: String): String =
        System.getenv(key) ?: System.getProperty(key) ?: error("缺少环境变量或系统属性: $key")

    // 改为 lazy 加载（确保在 .env 加载后才读取）
    private val jdbcUrl1: String by lazy { env("JDBC_URL") }
    private val username1: String by lazy { env("DB_USER") }
    private val password1: String by lazy { env("DB_PASSWORD") }

    fun init() {
        println("初始化数据库连接配置...")

        val config = HikariConfig().apply {
            driverClassName = "org.postgresql.Driver"
            this.jdbcUrl = jdbcUrl1
            this.username = username1
            this.password = password1
            maximumPoolSize = 10
            isAutoCommit = true
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        }

        val dataSource = HikariDataSource(config)
        Database.connect(dataSource)

        println("数据库连接成功：$jdbcUrl1")
    }
}
