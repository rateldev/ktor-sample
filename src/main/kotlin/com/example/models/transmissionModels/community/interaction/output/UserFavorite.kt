package com.example.models.transmissionModels.community.interaction.output

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class UserFavorite(
    val favoriteId: String,
    val userId: String, // 收藏操作的用户ID
    @Serializable(with = UUIDSerializer::class)
    val targetId: UUID, // 被收藏的目标对象ID
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime // 收藏操作的时间
)