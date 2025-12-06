package com.example.utils.etc

object Env {
    fun get(key: String): String =
        System.getenv(key)
            ?: System.getProperty(key)
            ?: error("缺少环境变量或系统属性: $key")

    fun getLong(key: String): Long =
        get(key).toLongOrNull()
            ?: error("配置项 $key 不能转换为 Long")
}
