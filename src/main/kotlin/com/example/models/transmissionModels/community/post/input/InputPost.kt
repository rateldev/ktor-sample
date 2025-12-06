package com.example.models.transmissionModels.community.post.input

import com.example.models.transmissionModels.community.content.Content
import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class InputPost(
    @Serializable(with = UUIDSerializer::class)
    val postId: UUID,
    val userId: String,
    val title: String,
    val description: String,
    val categories: List<String>, // 分类
    val tags: List<String>, // 标签
    val contents: List<Content>, // 使用多态序列化
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeSerializer::class)
    val updatedAt: LocalDateTime,
)