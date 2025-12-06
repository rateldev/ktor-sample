package com.example.models.transmissionModels.community.interaction.output

import com.example.utils.serializer.LocalDateTimeSerializer
import com.example.utils.serializer.UUIDSerializer
import kotlinx.serialization.Serializable
import java.time.LocalDateTime
import java.util.UUID

@Serializable
data class UserLike(
    val likeId: String,
    val userId: String, // 进行点赞的用户ID
    @Serializable(with = UUIDSerializer::class)
    val targetId: UUID, // 被点赞的目标对象ID，可以是帖子或商品ID
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime // 点赞发生的时间，便于分析用户行为模式
)