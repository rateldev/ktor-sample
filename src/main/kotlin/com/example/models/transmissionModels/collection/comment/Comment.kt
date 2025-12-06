package com.example.models.transmissionModels.collection.comment

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class Comment(
    @Serializable(with = UUIDSerializer::class)
    val commentId: UUID,
    val username: String,
    val userId: String,
    @Serializable(with = UUIDSerializer::class)
    val workId: UUID,
    val content: String,
    @Serializable(with = LocalDateTimeSerializer::class)
    val commentDate: LocalDateTime // ISO 8601 日期时间格式
)