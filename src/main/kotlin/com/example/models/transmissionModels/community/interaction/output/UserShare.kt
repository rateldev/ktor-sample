package com.example.models.transmissionModels.community.interaction.output

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class UserShare (
    val shareId: String,
    val userId: String,
    @Serializable(with = UUIDSerializer::class)
    val targetId: UUID,
    val targetPlatform: String,
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime, // 点赞发生的时间，便于分析用户行为模式
)