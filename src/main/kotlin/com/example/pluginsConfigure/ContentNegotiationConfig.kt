package com.example.pluginsConfigure

import com.example.models.transmissionModels.community.content.Content
import com.example.models.transmissionModels.community.content.ImageContent
import com.example.models.transmissionModels.community.content.TextContent
import com.example.models.transmissionModels.community.content.VideoContent
import com.example.utils.serializer.SingletonMapSerializer
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
import org.apache.commons.collections4.map.SingletonMap


fun Application.configureContentNegotiation() {
    // 配置JSON序列化
    val module = SerializersModule {
        polymorphic(Content::class) {
            subclass(TextContent::class)
            subclass(ImageContent::class)
            subclass(VideoContent::class)
        }
        polymorphic(Map::class) {
            subclass(SingletonMap::class, SingletonMapSerializer)
        }
        polymorphic(Any::class) {
            subclass(SingletonMap::class, SingletonMapSerializer)
        }
    }

    // 配置内容协商
    install(ContentNegotiation) {
        json(
            Json {
                prettyPrint = true
                coerceInputValues = true  // 尝试转换不匹配的值而不是抛出异常
                useArrayPolymorphism = false // 启用数组多态性
                serializersModule = module
                classDiscriminator = "contentClass" // 更改鉴别器字段名，避免与数据类字段冲突
                ignoreUnknownKeys = true  // 忽略多余的未知字段
                isLenient = true          // 容忍非标准 JSON
            }
        )
    }
}