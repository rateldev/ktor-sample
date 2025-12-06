package com.example.utils.etc

import io.github.cdimascio.dotenv.Dotenv

object DotenvLoader {

    /**
     * 加载 .env 文件并注入系统环境变量
     *
     * @param profile 可选：例如 "dev" → 加载 ".env.dev"
     * @param silent  是否关闭加载日志（默认 false）
     */
    fun load(profile: String? = null, silent: Boolean = false) {
        val filename = profile?.let { ".env.$it" } ?: ".env"

        val dotenv = Dotenv.configure()
            .filename(filename)
            .ignoreIfMissing()
            .load()

        if (!silent) {
            println("📦 正在加载配置文件: $filename")
        }

        dotenv.entries().forEach { entry ->
            System.setProperty(entry.key, entry.value)
            if (!silent) {
                println("✅ 注入环境变量: ${entry.key}")
            }
        }
    }
}
